package com.example.olahragakuy.pages.venuefinder

import com.example.olahragakuy.pages.posts.CHAT_COLLECTION
import com.example.olahragakuy.pages.posts.CHAT_MESSAGES_SUBCOLLECTION
import com.example.olahragakuy.pages.posts.ChatMessageUiModel
import com.example.olahragakuy.pages.posts.ChatRoomUiModel
import com.example.olahragakuy.pages.posts.FollowingFriend
import com.example.olahragakuy.pages.posts.LocalChatMessages
import com.example.olahragakuy.pages.posts.LocalChatRooms
import com.example.olahragakuy.pages.posts.VenueInviteUiModel
import com.example.olahragakuy.pages.posts.buildChatMessageFirestorePayload
import com.example.olahragakuy.pages.posts.buildChatRoomFirestorePayload
import com.example.olahragakuy.pages.posts.buildVenueInvitePayload
import com.example.olahragakuy.pages.posts.canonicalChatRoomId
import com.example.olahragakuy.pages.posts.clearLocalChatSessionCache
import com.example.olahragakuy.pages.posts.directChatRoomId
import com.example.olahragakuy.pages.posts.filterLocalChatRoomsForUser
import com.example.olahragakuy.pages.posts.isValidChatUserUid
import com.example.olahragakuy.pages.posts.mergeChatMessages
import com.example.olahragakuy.pages.posts.parseVenueInvitePayload
import com.example.olahragakuy.pages.posts.sanitizeChatParticipantIds
import com.google.firebase.firestore.GeoPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VenueFinderLogicTest {

    // -------------------------------------------------------------------------
    // Haversine & Resolusi Koordinat Pengguna
    // -------------------------------------------------------------------------

    @Test
    fun haversineDistanceMeters_sameCoordinate_returnsZero() {
        val distance = haversineDistanceMeters(DefaultUsuCoordinate, DefaultUsuCoordinate)

        assertEquals(0.0, distance, 0.001)
    }

    @Test
    fun haversineDistanceMeters_oneDegreeLatitude_matchesExpectedMeters() {
        val distance = haversineDistanceMeters(
            from = GeoCoordinate(0.0, 0.0),
            to = GeoCoordinate(1.0, 0.0),
        )

        assertEquals(111_195.0, distance, 200.0)
    }

    @Test
    fun haversineDistanceMeters_isSymmetricAndRealisticForUsuVenues() {
        val gorCikal = DefaultUsuVenues.first { it.id == "venue_gor_cikal_usu" }.coordinate
        val lapanganMerdeka = DefaultUsuVenues.first { it.id == "venue_lapangan_merdeka" }.coordinate

        val ab = haversineDistanceMeters(DefaultUsuCoordinate, gorCikal)
        val ba = haversineDistanceMeters(gorCikal, DefaultUsuCoordinate)
        val toMerdeka = haversineDistanceMeters(DefaultUsuCoordinate, lapanganMerdeka)

        assertEquals(ab, ba, 0.0001)
        assertTrue("Jarak USU ke GOR Cikal harus < 1,5 km (actual=$ab)", ab in 150.0..500.0)
        assertTrue("Jarak USU ke Lapangan Merdeka harus >= 1,5 km (actual=$toMerdeka)", toMerdeka > 3_000.0)
    }

    @Test
    fun resolveUserCoordinate_validCoordinate_returnsOriginalWithoutFallback() {
        val gps = GeoCoordinate(3.5710, 98.6612)

        val (resolved, isFallback) = resolveUserCoordinate(gps)

        assertEquals(gps, resolved)
        assertFalse(isFallback)
    }

    @Test
    fun resolveUserCoordinate_nullZeroOrInvalid_fallsBackToDefaultUsu() {
        val invalidInputs = listOf(
            null,
            GeoCoordinate(0.0, 0.0),
            GeoCoordinate(95.0, 98.6),
            GeoCoordinate(3.5, 200.0),
            GeoCoordinate(Double.NaN, 98.6),
            GeoCoordinate(3.5, Double.POSITIVE_INFINITY),
        )

        invalidInputs.forEach { input ->
            val (resolved, isFallback) = resolveUserCoordinate(input)
            assertEquals(DefaultUsuCoordinate, resolved)
            assertTrue("Input $input harus fallback ke USU", isFallback)
        }
    }

    // -------------------------------------------------------------------------
    // Mode Rute Otomatis (< 1,5 km Jalan Kaki ~4,5 km/jam vs >= 1,5 km Berkendara)
    // -------------------------------------------------------------------------

    @Test
    fun selectTravelMode_belowThreshold_returnsWalking_andAtOrAboveReturnsDriving() {
        assertEquals(TravelMode.WALKING, selectTravelMode(0.0))
        assertEquals(TravelMode.WALKING, selectTravelMode(750.0))
        assertEquals(TravelMode.WALKING, selectTravelMode(1_499.9))
        assertEquals(TravelMode.DRIVING, selectTravelMode(WALKING_THRESHOLD_METERS))
        assertEquals(TravelMode.DRIVING, selectTravelMode(3_800.0))
    }

    @Test
    fun estimateDurationMinutes_zeroOrNegativeDistance_returnsZero() {
        assertEquals(0, estimateDurationMinutes(0.0, TravelMode.WALKING))
        assertEquals(0, estimateDurationMinutes(-50.0, TravelMode.DRIVING, osrmDurationSeconds = 120.0))
    }

    @Test
    fun estimateDurationMinutes_walking_alwaysUsesLocalWalkingSpeedAndIgnoresOsrm() {
        // 4,5 km/jam = 75 meter/menit -> 750m = 10 menit, 300m = 4 menit
        assertEquals(
            10,
            estimateDurationMinutes(
                distanceMeters = 750.0,
                travelMode = TravelMode.WALKING,
                osrmDurationSeconds = 60.0, // durasi mobil OSRM harus diabaikan
            ),
        )
        assertEquals(4, estimateDurationMinutes(distanceMeters = 300.0, travelMode = TravelMode.WALKING))
        assertEquals(1, estimateDurationMinutes(distanceMeters = 10.0, travelMode = TravelMode.WALKING))
    }

    @Test
    fun estimateDurationMinutes_driving_prefersValidOsrmAndFallsBackToLocalSpeed() {
        assertEquals(
            10,
            estimateDurationMinutes(
                distanceMeters = 4_000.0,
                travelMode = TravelMode.DRIVING,
                osrmDurationSeconds = 600.0,
            ),
        )
        assertEquals(
            2,
            estimateDurationMinutes(
                distanceMeters = 1_600.0,
                travelMode = TravelMode.DRIVING,
                osrmDurationSeconds = 61.0,
            ),
        )
        // Fallback lokal 30 km/jam = 500 meter/menit -> 2.500m = 5 menit
        assertEquals(
            5,
            estimateDurationMinutes(
                distanceMeters = 2_500.0,
                travelMode = TravelMode.DRIVING,
                osrmDurationSeconds = null,
            ),
        )
        assertEquals(
            5,
            estimateDurationMinutes(
                distanceMeters = 2_500.0,
                travelMode = TravelMode.DRIVING,
                osrmDurationSeconds = 0.0,
            ),
        )
        assertEquals(
            5,
            estimateDurationMinutes(
                distanceMeters = 2_500.0,
                travelMode = TravelMode.DRIVING,
                osrmDurationSeconds = Double.NaN,
            ),
        )
    }

    @Test
    fun buildFallbackRoute_selectsWalkingForShortAndDrivingForLongDistance() {
        val gorCikal = DefaultUsuVenues.first { it.id == "venue_gor_cikal_usu" }.coordinate
        val lapanganMerdeka = DefaultUsuVenues.first { it.id == "venue_lapangan_merdeka" }.coordinate

        val shortRoute = buildFallbackRoute(DefaultUsuCoordinate, gorCikal)
        assertTrue(shortRoute.isFallback)
        assertEquals(listOf(DefaultUsuCoordinate, gorCikal), shortRoute.points)
        assertEquals(TravelMode.WALKING, shortRoute.travelMode)
        assertEquals(
            estimateDurationMinutes(shortRoute.distanceMeters, TravelMode.WALKING),
            shortRoute.durationMinutes,
        )

        val longRoute = buildFallbackRoute(DefaultUsuCoordinate, lapanganMerdeka)
        assertTrue(longRoute.isFallback)
        assertEquals(listOf(DefaultUsuCoordinate, lapanganMerdeka), longRoute.points)
        assertEquals(TravelMode.DRIVING, longRoute.travelMode)
        assertEquals(
            estimateDurationMinutes(longRoute.distanceMeters, TravelMode.DRIVING),
            longRoute.durationMinutes,
        )
    }

    // -------------------------------------------------------------------------
    // Format Jarak, Durasi, Share Link, & Deskripsi Singkat
    // -------------------------------------------------------------------------

    @Test
    fun formatDistance_formatsMetersWholeKmAndDecimalKmWithComma() {
        assertEquals("0m", formatDistance(-15.0))
        assertEquals("0m", formatDistance(0.0))
        assertEquals("250m", formatDistance(250.4))
        assertEquals("999m", formatDistance(999.0))
        assertEquals("1 km", formatDistance(1_000.0))
        assertEquals("1,5 km", formatDistance(1_500.0))
        assertEquals("2 km", formatDistance(2_000.0))
        assertEquals("3,9 km", formatDistance(3_920.0))
    }

    @Test
    fun formatDuration_formatsMinutesHoursAndMixed() {
        assertEquals("0 menit", formatDuration(-5))
        assertEquals("0 menit", formatDuration(0))
        assertEquals("4 menit", formatDuration(4))
        assertEquals("59 menit", formatDuration(59))
        assertEquals("1 jam", formatDuration(60))
        assertEquals("1 jam 15 menit", formatDuration(75))
        assertEquals("2 jam", formatDuration(120))
        assertEquals("2 jam 5 menit", formatDuration(125))
    }

    @Test
    fun buildVenueShareLink_usesDotDecimalCoordinatesInOsmUrl() {
        val venue = DefaultUsuVenues.first { it.id == "venue_gor_cikal_usu" }

        val link = buildVenueShareLink(venue)

        assertEquals(
            "https://www.openstreetmap.org/?mlat=3.564600&mlon=98.656200#map=17/3.564600/98.656200",
            link,
        )
    }

    @Test
    fun buildShortDescription_prefersExplicitAndTruncatesLongFallbackCleanly() {
        assertEquals(
            "Lapangan basket kampus",
            buildShortDescription("  Lapangan basket kampus  ", "Deskripsi panjang lainnya"),
        )

        assertEquals(
            "Deskripsi ringkas apa adanya",
            buildShortDescription("   ", "Deskripsi   ringkas   apa adanya", maxLength = 60),
        )

        val longDesc = "GOR Cikal USU adalah lapangan basket terbuka yang luas untuk latihan pagi dan sore bersama komunitas mahasiswa Medan."
        val shortened = buildShortDescription(null, longDesc, maxLength = 50)
        assertTrue("Harus diakhiri elipsis: $shortened", shortened.endsWith("..."))
        assertTrue("Panjang sebelum elipsis harus <= 50: $shortened", shortened.length <= 53)
        assertFalse("Tidak boleh terpotong di tengah kata dengan spasi gantung", shortened.endsWith(" ..."))
    }

    // -------------------------------------------------------------------------
    // Filter Pencarian & Status isActive
    // -------------------------------------------------------------------------

    @Test
    fun filterActiveVenues_excludesInactiveVenues() {
        val active = sampleVenue(id = "v1", name = "GOR Aktif", isActive = true)
        val inactive = sampleVenue(id = "v2", name = "GOR Nonaktif", isActive = false)

        val result = filterActiveVenues(listOf(active, inactive))

        assertEquals(listOf(active), result)
    }

    @Test
    fun filterVenues_matchesAcrossFieldsMultiTokenAndIgnoresInactive() {
        val venues = listOf(
            sampleVenue(
                id = "v1",
                name = "GOR Cikal USU",
                sportCategory = "Basket",
                address = "Jl. Universitas, Padang Bulan",
                shortDescription = "Lapangan mahasiswa USU",
                isActive = true,
            ),
            sampleVenue(
                id = "v2",
                name = "BolaKuy Arena",
                sportCategory = "Sepak Bola",
                address = "Jl. Dr. Mansyur",
                shortDescription = "Mini soccer ramah pemula",
                isActive = true,
            ),
            sampleVenue(
                id = "v3",
                name = "GOR Basket Lama",
                sportCategory = "Basket",
                address = "Jl. Universitas",
                shortDescription = "Sedang renovasi",
                isActive = false,
            ),
        )

        // Query kosong -> semua venue aktif
        assertEquals(listOf("v1", "v2"), filterVenues(venues, "   ").map { it.id })
        // Cocok berdasarkan kategori, tetap membuang yang isActive = false
        assertEquals(listOf("v1"), filterVenues(venues, "basket").map { it.id })
        // Cocok multi-token lintas nama & alamat
        assertEquals(listOf("v1"), filterVenues(venues, "cikal padang").map { it.id })
        // Cocok berdasarkan deskripsi singkat
        assertEquals(listOf("v2"), filterVenues(venues, "ramah pemula").map { it.id })
        // Query cocok hanya dengan venue nonaktif -> hasil kosong
        assertTrue(filterVenues(venues, "renovasi").isEmpty())
    }

    @Test
    fun filterVenues_sportFilterMatchesCaseInsensitiveAndCommonSynonyms() {
        val venues = listOf(
            sampleVenue(id = "fb_id", name = "Arena 1", sportCategory = "Sepak Bola"),
            sampleVenue(id = "fb_futsal", name = "Arena 2", sportCategory = "FUTSAL Indoor"),
            sampleVenue(id = "fb_en", name = "Arena 3", sportCategory = "Mini Football"),
            sampleVenue(id = "bd_en", name = "Arena 4", sportCategory = "Badminton"),
            sampleVenue(id = "bd_id", name = "Arena 5", sportCategory = "Bulu Tangkis"),
            sampleVenue(id = "gym_1", name = "Arena 6", sportCategory = "GYM"),
            sampleVenue(id = "gym_fit", name = "Arena 7", sportCategory = "Fitness Center"),
            sampleVenue(id = "ten_en", name = "Arena 8", sportCategory = "Tennis Court"),
            sampleVenue(id = "ten_id", name = "Arena 9", sportCategory = "Tenis Lapangan"),
            sampleVenue(id = "bsk_id", name = "Arena 10", sportCategory = "Basket"),
            sampleVenue(id = "bsk_en", name = "Arena 11", sportCategory = "Basketball"),
            sampleVenue(id = "jog_1", name = "Arena 12", sportCategory = "Jogging"),
            sampleVenue(id = "jog_lari", name = "Arena 13", sportCategory = "Lari & Atletik"),
            sampleVenue(id = "jog_run", name = "Arena 14", sportCategory = "Running Track"),
            sampleVenue(id = "generic_futsal", name = "Lapangan Futsal Kampus", sportCategory = "Olahraga"),
            sampleVenue(id = "false_pos", name = "Arena 15", sportCategory = "Popularitas Club"),
            sampleVenue(id = "inactive_gym", name = "Gym Tutup", sportCategory = "Fitness", isActive = false),
        )

        assertEquals(
            16,
            filterVenues(venues, sportFilter = VenueSportFilter.ALL).size,
        )
        assertEquals(
            listOf("fb_id", "fb_futsal", "fb_en", "generic_futsal"),
            filterVenues(venues, sportFilter = VenueSportFilter.FOOTBALL).map { it.id },
        )
        assertEquals(
            listOf("bd_en", "bd_id"),
            filterVenues(venues, sportFilter = VenueSportFilter.BADMINTON).map { it.id },
        )
        assertEquals(
            listOf("gym_1", "gym_fit"),
            filterVenues(venues, sportFilter = VenueSportFilter.GYM).map { it.id },
        )
        assertEquals(
            listOf("ten_en", "ten_id"),
            filterVenues(venues, sportFilter = VenueSportFilter.TENNIS).map { it.id },
        )
        assertEquals(
            listOf("bsk_id", "bsk_en"),
            filterVenues(venues, sportFilter = VenueSportFilter.BASKETBALL).map { it.id },
        )
        assertEquals(
            listOf("jog_1", "jog_lari", "jog_run"),
            filterVenues(venues, sportFilter = VenueSportFilter.JOGGING).map { it.id },
        )
        // Pastikan substring "lari" di dalam "Popularitas" tidak memicu false positive
        assertFalse(
            matchesSportFilter(
                venues.first { it.id == "false_pos" },
                VenueSportFilter.JOGGING,
            ),
        )
    }

    @Test
    fun filterVenues_radiusFilterAppliesHaversineThresholdsAndFallbackLocation() {
        // 1 derajat lintang ~= 111.195 meter -> 0,009 derajat ~= 1.000 meter
        val origin = DefaultUsuCoordinate
        val v500m = sampleVenue(
            id = "r_500m",
            name = "Venue 500m",
            latitude = origin.latitude + 0.0045,
            longitude = origin.longitude,
        )
        val v2km = sampleVenue(
            id = "r_2km",
            name = "Venue 2km",
            latitude = origin.latitude + 0.018,
            longitude = origin.longitude,
        )
        val v4km = sampleVenue(
            id = "r_4km",
            name = "Venue 4km",
            latitude = origin.latitude + 0.036,
            longitude = origin.longitude,
        )
        val v8km = sampleVenue(
            id = "r_8km",
            name = "Venue 8km",
            latitude = origin.latitude + 0.072,
            longitude = origin.longitude,
        )
        val v12km = sampleVenue(
            id = "r_12km",
            name = "Venue 12km",
            latitude = origin.latitude + 0.108,
            longitude = origin.longitude,
        )
        val venues = listOf(v500m, v2km, v4km, v8km, v12km)

        assertEquals(
            listOf("r_500m"),
            filterVenues(venues, radiusFilter = VenueRadiusFilter.KM_1, userLocation = origin).map { it.id },
        )
        assertEquals(
            listOf("r_500m", "r_2km"),
            filterVenues(venues, radiusFilter = VenueRadiusFilter.KM_3, userLocation = origin).map { it.id },
        )
        assertEquals(
            listOf("r_500m", "r_2km", "r_4km"),
            filterVenues(venues, radiusFilter = VenueRadiusFilter.KM_5, userLocation = origin).map { it.id },
        )
        assertEquals(
            listOf("r_500m", "r_2km", "r_4km", "r_8km"),
            filterVenues(venues, radiusFilter = VenueRadiusFilter.KM_10, userLocation = origin).map { it.id },
        )
        assertEquals(
            listOf("r_500m", "r_2km", "r_4km", "r_8km", "r_12km"),
            filterVenues(venues, radiusFilter = VenueRadiusFilter.ALL, userLocation = origin).map { it.id },
        )

        // Lokasi pengguna aktif di dekat v12km -> hanya v12km yang masuk radius 1 km
        val nearV12km = GeoCoordinate(v12km.latitude, v12km.longitude)
        assertEquals(
            listOf("r_12km"),
            filterVenues(venues, radiusFilter = VenueRadiusFilter.KM_1, userLocation = nearV12km).map { it.id },
        )

        // Lokasi pengguna null / tidak valid -> fallback otomatis ke DefaultUsuCoordinate (USU Medan)
        assertEquals(
            listOf("r_500m", "r_2km"),
            filterVenues(venues, radiusFilter = VenueRadiusFilter.KM_3, userLocation = null).map { it.id },
        )
        assertEquals(
            listOf("r_500m", "r_2km"),
            filterVenues(
                venues,
                radiusFilter = VenueRadiusFilter.KM_3,
                userLocation = GeoCoordinate(0.0, 0.0),
            ).map { it.id },
        )
    }

    @Test
    fun filterVenues_combinesTextSportAndRadiusWithAndLogic() {
        val origin = DefaultUsuCoordinate
        val venues = listOf(
            // Cocok semua: teks "padang", olahraga Sepak Bola (sinonim Futsal), jarak ~500m (<= 3 km)
            sampleVenue(
                id = "match_all",
                name = "Futsal Padang Bulan",
                sportCategory = "Futsal",
                address = "Jl. Dr. Mansyur, Padang Bulan",
                latitude = origin.latitude + 0.0045,
                longitude = origin.longitude,
            ),
            // Gagal di radius (~6 km > 3 km)
            sampleVenue(
                id = "too_far",
                name = "Padang Futsal Center",
                sportCategory = "Sepak Bola",
                address = "Padang Bulan Utara",
                latitude = origin.latitude + 0.055,
                longitude = origin.longitude,
            ),
            // Gagal di jenis olahraga (Basket, bukan Sepak Bola)
            sampleVenue(
                id = "wrong_sport",
                name = "GOR Padang Bulan",
                sportCategory = "Basket",
                address = "Padang Bulan",
                latitude = origin.latitude + 0.004,
                longitude = origin.longitude,
            ),
            // Gagal di teks pencarian (tidak memuat "padang")
            sampleVenue(
                id = "wrong_text",
                name = "BolaKuy Arena",
                sportCategory = "Football",
                address = "Jl. Setia Budi",
                latitude = origin.latitude + 0.003,
                longitude = origin.longitude,
            ),
            // Gagal di isActive
            sampleVenue(
                id = "inactive_match",
                name = "Futsal Padang Lama",
                sportCategory = "Futsal",
                address = "Padang Bulan",
                latitude = origin.latitude + 0.002,
                longitude = origin.longitude,
                isActive = false,
            ),
        )

        val result = filterVenues(
            venues = venues,
            query = "padang",
            sportFilter = VenueSportFilter.FOOTBALL,
            radiusFilter = VenueRadiusFilter.KM_3,
            userLocation = origin,
        )

        assertEquals(listOf("match_all"), result.map { it.id })

        // Jika radius diperlonggar ke 10 km, venue "too_far" ikut masuk
        val widerRadius = filterVenues(
            venues = venues,
            query = "padang",
            sportFilter = VenueSportFilter.FOOTBALL,
            radiusFilter = VenueRadiusFilter.KM_10,
            userLocation = origin,
        )
        assertEquals(listOf("match_all", "too_far"), widerRadius.map { it.id })

        // Jika olahraga diatur ke Semua dan radius 3 km, "wrong_sport" ikut masuk
        val allSports = filterVenues(
            venues = venues,
            query = "padang",
            sportFilter = VenueSportFilter.ALL,
            radiusFilter = VenueRadiusFilter.KM_3,
            userLocation = origin,
        )
        assertEquals(listOf("match_all", "wrong_sport"), allSports.map { it.id })
    }

    // -------------------------------------------------------------------------
    // Parser Firestore Defensif (Double vs GeoPoint, Fallback & Field Opsional)
    // -------------------------------------------------------------------------

    @Test
    fun parseVenueFromMap_parsesDoubleCoordinatesAndOptionalDefaults() {
        val parsed = parseVenueFromMap(
            id = " venue_1 ",
            data = mapOf(
                "name" to "  Lapangan Basket USU  ",
                "latitude" to 3.5646,
                "longitude" to 98.6562,
                "description" to "Lapangan basket terbuka di tengah kampus USU.",
            ),
        )

        assertNotNull(parsed)
        requireNotNull(parsed)
        assertEquals("venue_1", parsed.id)
        assertEquals("Lapangan Basket USU", parsed.name)
        assertEquals("Olahraga", parsed.sportCategory)
        assertEquals("Lapangan basket terbuka di tengah kampus USU.", parsed.shortDescription)
        assertEquals("Lapangan basket terbuka di tengah kampus USU.", parsed.description)
        assertEquals("", parsed.imageUrl)
        assertEquals("", parsed.address)
        assertEquals("", parsed.createdBy)
        assertTrue(parsed.isActive)
        assertEquals(3.5646, parsed.latitude, 0.00001)
        assertEquals(98.6562, parsed.longitude, 0.00001)
    }

    @Test
    fun parseVenueFromMap_parsesGeoPointAndFallbackShortDescriptionWhenDescriptionsEmpty() {
        val parsed = parseVenueFromMap(
            id = "venue_gp",
            data = mapOf(
                "title" to "Stadion Mini USU",
                "sport" to "Lari",
                "location" to GeoPoint(3.5594, 98.6542),
                "isActive" to false,
                "alamat" to "Jl. Almamater",
                "photoUrl" to "https://example.com/stadion.jpg",
                "createdBy" to "admin_1",
            ),
        )

        assertNotNull(parsed)
        requireNotNull(parsed)
        assertEquals("Stadion Mini USU", parsed.name)
        assertEquals("Lari", parsed.sportCategory)
        assertEquals("Stadion Mini USU - Lari", parsed.shortDescription)
        assertEquals("Stadion Mini USU - Lari", parsed.description)
        assertEquals(3.5594, parsed.latitude, 0.00001)
        assertEquals(98.6542, parsed.longitude, 0.00001)
        assertEquals("Jl. Almamater", parsed.address)
        assertEquals("https://example.com/stadion.jpg", parsed.imageUrl)
        assertEquals("admin_1", parsed.createdBy)
        assertFalse(parsed.isActive)
    }

    @Test
    fun parseVenueFromMap_supportsNestedCoordinateMapAndStringNumbers() {
        val parsed = parseVenueFromMap(
            id = "venue_nested",
            data = mapOf(
                "name" to "Taman Cadika",
                "category" to "Jogging",
                "coordinate" to mapOf("lat" to "3,5342", "lng" to "98,6635"),
                "isActive" to "false",
            ),
        )

        assertNotNull(parsed)
        requireNotNull(parsed)
        assertEquals(3.5342, parsed.latitude, 0.00001)
        assertEquals(98.6635, parsed.longitude, 0.00001)
        assertFalse(parsed.isActive)
    }

    @Test
    fun parseVenueFromMap_returnsNullOnBlankIdMissingNameOrInvalidCoordinates() {
        assertNull(
            parseVenueFromMap(
                id = "   ",
                data = mapOf("name" to "GOR", "latitude" to 3.5, "longitude" to 98.6),
            ),
        )
        assertNull(
            parseVenueFromMap(
                id = "v_no_name",
                data = mapOf("latitude" to 3.5, "longitude" to 98.6),
            ),
        )
        assertNull(
            parseVenueFromMap(
                id = "v_no_coord",
                data = mapOf("name" to "GOR Tanpa Koordinat"),
            ),
        )
        assertNull(
            parseVenueFromMap(
                id = "v_bad_coord",
                data = mapOf("name" to "GOR Koordinat Salah", "latitude" to 120.0, "longitude" to 98.6),
            ),
        )
    }

    @Test
    fun parseVenueFromMap_parsesOperatingHoursAndFallsBackSafelyForLegacyDocs() {
        val withHours = parseVenueFromMap(
            id = "v_hours",
            data = mapOf(
                "name" to "BolaKuy Arena",
                "latitude" to 3.5605,
                "longitude" to 98.6584,
                "operatingHours" to "  08:00   - \n 23:00  WIB ",
            ),
        )
        assertNotNull(withHours)
        assertEquals("08:00 - 23:00 WIB", withHours!!.operatingHours)

        val withoutHours = parseVenueFromMap(
            id = "v_legacy",
            data = mapOf(
                "name" to "Lapangan Lama",
                "latitude" to 3.5646,
                "longitude" to 98.6562,
            ),
        )
        assertNotNull(withoutHours)
        assertEquals("", withoutHours!!.operatingHours)

        val nonStringHours = parseVenueFromMap(
            id = "v_bad_hours",
            data = mapOf(
                "name" to "Lapangan Format Lama",
                "latitude" to 3.5646,
                "longitude" to 98.6562,
                "operatingHours" to 24,
            ),
        )
        assertNotNull(nonStringHours)
        assertEquals("", nonStringHours!!.operatingHours)
    }

    @Test
    fun countVenueDescriptionWords_handlesBlankMultipleSpacesAndNewlines() {
        assertEquals(0, countVenueDescriptionWords(""))
        assertEquals(0, countVenueDescriptionWords("   \n\t  "))
        assertEquals(1, countVenueDescriptionWords("  Lapangan  "))
        assertEquals(6, countVenueDescriptionWords("Lapangan   basket\nramah\tpemula  di  USU"))
    }

    @Test
    fun isVenueDescriptionWithinLimit_enforces50WordsAnd300CharsBoundaries() {
        val exactly50Words = List(VENUE_DESCRIPTION_MAX_WORDS) { "kata" }.joinToString(" ")
        assertEquals(50, countVenueDescriptionWords(exactly50Words))
        assertTrue(exactly50Words.length <= VENUE_DESCRIPTION_MAX_CHARS)
        assertTrue(isVenueDescriptionWithinLimit(exactly50Words))

        val fiftyOneWordsShort = List(VENUE_DESCRIPTION_MAX_WORDS + 1) { "a" }.joinToString(" ")
        assertEquals(51, countVenueDescriptionWords(fiftyOneWordsShort))
        assertTrue(fiftyOneWordsShort.length <= VENUE_DESCRIPTION_MAX_CHARS)
        assertFalse(isVenueDescriptionWithinLimit(fiftyOneWordsShort))

        val exactly300Chars = "a".repeat(VENUE_DESCRIPTION_MAX_CHARS)
        assertTrue(isVenueDescriptionWithinLimit(exactly300Chars))

        val over300CharsFewWords = List(10) { "a".repeat(30) }.joinToString(" ")
        assertEquals(10, countVenueDescriptionWords(over300CharsFewWords))
        assertTrue(over300CharsFewWords.length > VENUE_DESCRIPTION_MAX_CHARS)
        assertFalse(isVenueDescriptionWithinLimit(over300CharsFewWords))
    }

    @Test
    fun normalizeOperatingHours_collapsesWhitespaceAndCapsAt100Chars() {
        assertEquals("", normalizeOperatingHours("   \n\t  "))
        assertEquals("06:00 - 22:00 WIB", normalizeOperatingHours("  06:00   - \n 22:00\tWIB  "))

        val overLimit = "08:00 - 22:00 " + "A".repeat(VENUE_OPERATING_HOURS_MAX_LENGTH)
        val normalized = normalizeOperatingHours(overLimit)
        assertEquals(VENUE_OPERATING_HOURS_MAX_LENGTH, normalized.length)
        assertTrue(normalized.startsWith("08:00 - 22:00 A"))
    }

    @Test
    fun isValidOperatingHoursRange_validatesNormalOvernightEqualAndOutOfRange() {
        // Rentang normal di hari yang sama
        assertTrue(isValidOperatingHoursRange(openHour = 6, openMinute = 0, closeHour = 22, closeMinute = 0))
        assertTrue(isValidOperatingHoursRange(openHour = 0, openMinute = 0, closeHour = 23, closeMinute = 59))

        // Rentang melewati tengah malam
        assertTrue(isValidOperatingHoursRange(openHour = 18, openMinute = 0, closeHour = 2, closeMinute = 0))
        assertTrue(isValidOperatingHoursRange(openHour = 22, openMinute = 30, closeHour = 5, closeMinute = 15))

        // Jam buka sama dengan jam tutup -> tidak valid (arahkan ke preset "24 Jam")
        assertFalse(isValidOperatingHoursRange(openHour = 8, openMinute = 0, closeHour = 8, closeMinute = 0))
        assertFalse(isValidOperatingHoursRange(openHour = 0, openMinute = 0, closeHour = 0, closeMinute = 0))

        // Di luar rentang 24-jam
        assertFalse(isValidOperatingHoursRange(openHour = 24, openMinute = 0, closeHour = 22, closeMinute = 0))
        assertFalse(isValidOperatingHoursRange(openHour = 8, openMinute = 60, closeHour = 22, closeMinute = 0))
        assertFalse(isValidOperatingHoursRange(openHour = 12, openMinute = 0, closeHour = 12, closeMinute = 60))
        assertFalse(isValidOperatingHoursRange(openHour = -1, openMinute = 0, closeHour = 22, closeMinute = 0))
        assertFalse(isValidOperatingHoursRange(openHour = 8, openMinute = 0, closeHour = -1, closeMinute = 0))
    }

    @Test
    fun formatOperatingHoursRange_zeroPadsTwoDigits() {
        assertEquals("06:05 - 22:00", formatOperatingHoursRange(6, 5, 22, 0))
        assertEquals("18:00 - 02:09", formatOperatingHoursRange(18, 0, 2, 9))
        assertEquals("00:00 - 23:59", formatOperatingHoursRange(0, 0, 23, 59))
    }

    @Test
    fun parseOperatingHoursRange_parsesValidRangesAndRejectsPresetsOrInvalidInput() {
        val normal = parseOperatingHoursRange("06:00 - 22:00")
        assertEquals(OperatingHoursRange(6, 0, 22, 0), normal)

        val overnight = parseOperatingHoursRange("  18:00 - 02:00  ")
        assertEquals(OperatingHoursRange(18, 0, 2, 0), overnight)

        assertNull(parseOperatingHoursRange("24 Jam"))
        assertNull(parseOperatingHoursRange("08:00 - 08:00"))
        assertNull(parseOperatingHoursRange("24:00 - 22:00"))
        assertNull(parseOperatingHoursRange("08:60 - 22:00"))
        assertNull(parseOperatingHoursRange("6:00 - 22:00"))
        assertNull(parseOperatingHoursRange("06:00 - 22:00 WIB"))
        assertNull(parseOperatingHoursRange(""))
    }

    @Test
    fun parseVenueInviteMap_parsesValidMapAndSafelyReturnsNullWhenMissingOrMalformed() {
        val parsed = parseVenueInviteMap(
            mapOf(
                "title" to "  GOR Cikal USU ",
                "sport" to "Basket",
                "description" to "Lapangan basket mahasiswa USU",
            ),
        )
        assertNotNull(parsed)
        requireNotNull(parsed)
        assertEquals("GOR Cikal USU", parsed.title)
        assertEquals("Basket", parsed.sport)
        assertEquals("Lapangan basket mahasiswa USU", parsed.description)

        val defaultSport = parseVenueInviteMap(mapOf("title" to "BolaKuy"))
        assertNotNull(defaultSport)
        assertEquals("Olahraga", defaultSport?.sport)
        assertEquals("", defaultSport?.description)

        assertNull(parseVenueInviteMap(null))
        assertNull(parseVenueInviteMap("bukan map"))
        assertNull(parseVenueInviteMap(emptyMap<String, Any>()))
        assertNull(parseVenueInviteMap(mapOf("title" to "   ", "sport" to "Basket")))
    }

    // -------------------------------------------------------------------------
    // Sinkronisasi ChatScreen <-> VenueChatBridge <-> VenueRepository
    // -------------------------------------------------------------------------

    @Test
    fun chatAndVenueBridgePayloads_alignWithCanonicalSchemaAndFirestoreRules() {
        assertEquals("chats", CHAT_COLLECTION)
        assertEquals("messages", CHAT_MESSAGES_SUBCOLLECTION)

        val allowedRoomKeys = setOf(
            "name", "isGroup", "statusOrMembers", "lastMessage",
            "dateLabel", "participantIds", "participantNames", "updatedAt",
        )
        val allowedMessageKeys = setOf(
            "senderId", "senderName", "text", "timeText", "venueInvite", "createdAt",
        )

        val roomPayload = buildChatRoomFirestorePayload(
            name = "Monster Basket",
            isGroup = false,
            statusOrMembers = "Aktif",
            lastMessage = "Anda mengirim ajakan olahraga bersama",
            dateLabel = "23/11",
            participantIds = listOf("uid_alice", "uid_bob", "dm_uid_alice_uid_bob", "group_gym", "author_x", "me"),
            participantNames = listOf("Anda", "Alice", "Monster Basket"),
            updatedAt = "SERVER_TS",
        )
        assertTrue(roomPayload.keys.all { it in allowedRoomKeys })
        assertEquals(listOf("uid_alice", "uid_bob"), roomPayload["participantIds"])
        assertEquals(listOf("Alice", "Monster Basket"), roomPayload["participantNames"])

        val plainMsgPayload = buildChatMessageFirestorePayload(
            senderId = "uid_alice",
            senderName = "Alice",
            text = "Halo!",
            timeText = "10:15",
            createdAt = "SERVER_TS",
        )
        assertEquals(
            setOf("senderId", "senderName", "text", "timeText", "createdAt"),
            plainMsgPayload.keys,
        )
        assertFalse("venueInvite" in plainMsgPayload)

        val venue = DefaultUsuVenues.first { it.id == "venue_gor_cikal_usu" }
        val expectedInviteMap = buildVenueInvitePayload(
            venueId = venue.id,
            title = venue.name,
            sport = venue.sportCategory,
            description = buildShortDescription(venue.shortDescription, venue.description),
            imageUrl = venue.imageUrl,
            latitude = venue.latitude,
            longitude = venue.longitude,
        )
        val chatScreenInvitePayload = buildChatMessageFirestorePayload(
            senderId = "uid_alice",
            senderName = "Alice",
            text = buildVenueInviteFallbackText(venue),
            timeText = "10:20",
            venueInvite = expectedInviteMap,
            createdAt = "SERVER_TS",
        )
        val bridgeInvitePayload = buildVenueInviteFirestorePayload(
            senderId = "uid_alice",
            senderName = "Alice",
            fallbackText = buildVenueInviteFallbackText(venue),
            timeText = "10:20",
            venue = venue,
            createdAt = "SERVER_TS",
        )

        assertEquals(chatScreenInvitePayload, bridgeInvitePayload)
        assertEquals(allowedMessageKeys, bridgeInvitePayload.keys)

        val parsedInvite = parseVenueInvitePayload(bridgeInvitePayload["venueInvite"])
        assertNotNull(parsedInvite)
        assertEquals(venue.name, parsedInvite?.title)
        assertEquals(venue.sportCategory, parsedInvite?.sport)
        assertEquals(
            buildShortDescription(venue.shortDescription, venue.description),
            parsedInvite?.description,
        )
    }

    @Test
    fun uidValidationAndCanonicalRoomId_rejectFakeIdsAndNormalizeDirectRooms() {
        assertTrue(isValidChatUserUid("uid_alice_123"))
        assertTrue(isValidChatUserUid("user_monster_basket"))

        assertFalse(isValidChatUserUid(null))
        assertFalse(isValidChatUserUid(""))
        assertFalse(isValidChatUserUid("   "))
        assertFalse(isValidChatUserUid("me"))
        assertFalse(isValidChatUserUid("anon"))
        assertFalse(isValidChatUserUid("dm_uidA_uidB"))
        assertFalse(isValidChatUserUid("group_gymclub"))
        assertFalse(isValidChatUserUid("author_monster"))
        assertFalse(isValidChatUserUid("Monster Basket"))
        assertFalse(isValidChatUserUid("users/uid_alice"))

        assertEquals(
            listOf("uid_alice", "uid_bob"),
            sanitizeChatParticipantIds(
                listOf("uid_alice", "dm_uid_alice_uid_bob", "group_1", "author_bob", "me", "uid_bob", "uid_alice"),
            ),
        )

        assertEquals(
            directChatRoomId("uid_alice", "uid_bob"),
            directChatRoomId("uid_bob", "uid_alice"),
        )
        assertEquals(
            "dm_uid_alice_uid_bob",
            canonicalChatRoomId(
                isGroup = false,
                currentUserId = "uid_bob",
                targetId = "uid_alice",
                existingRoomId = "dm_legacy_id",
            ),
        )
        assertEquals(
            "group_gymclub",
            canonicalChatRoomId(
                isGroup = true,
                currentUserId = "uid_bob",
                targetId = "group_gymclub",
                existingRoomId = "group_gymclub",
            ),
        )
    }

    @Test
    fun mergeShareRecipients_usesCanonicalUserUidsAndNeverFallsBackToRoomOrAuthorIds() {
        val currentUid = "uid_me_100"
        val canonicalUsers = listOf(
            FollowingFriend(uid = "uid_monster_200", displayName = "Monster Basket", photoUrl = "https://img/m.png"),
            FollowingFriend(uid = "uid_citra_300", displayName = "Citra"),
        )
        val friendsFromMixedSources = listOf(
            FollowingFriend(uid = "author_budi", displayName = "Budi"),
            FollowingFriend(uid = "author_monster", displayName = "Monster Basket"),
            FollowingFriend(uid = "dm_corrupt_room", displayName = "Room Palsu"),
        )
        val chatRooms = listOf(
            // Room DM lama tanpa participantIds -> harus teresolusi ke UID kanonis dari koleksi `users`
            ChatRoomUiModel(
                id = "dm_monster",
                name = "Monster Basket",
                isGroup = false,
                statusOrMembers = "Aktif",
                lastMessage = "Halo",
                dateLabel = "23/11",
                participantIds = listOf("dm_monster"),
                participantNames = listOf("Monster Basket"),
            ),
            // Room DM tanpa UID valid di mana pun -> wajib dibuang, jangan fallback ke room.id/nama
            ChatRoomUiModel(
                id = "dm_tanpa_uid",
                name = "Akun Hantu",
                isGroup = false,
                statusOrMembers = "Aktif",
                lastMessage = "Tes",
                dateLabel = "23/11",
                participantIds = emptyList(),
                participantNames = listOf("Akun Hantu"),
            ),
            // Room grup -> tetap dipertahankan dengan ID dokumen grup
            ChatRoomUiModel(
                id = "group_gymclub",
                name = "GymClub",
                isGroup = true,
                statusOrMembers = "Anda,Monster Basket",
                lastMessage = "Yuk gym",
                dateLabel = "23/11",
                participantIds = listOf(currentUid, "uid_monster_200", "group_gymclub"),
                participantNames = listOf("Saya", "Monster Basket"),
            ),
        )

        val recipients = mergeShareRecipients(
            chatRooms = chatRooms,
            friends = friendsFromMixedSources,
            currentUserId = currentUid,
            currentUserName = "Saya",
            canonicalUsers = canonicalUsers,
        )

        val monster = recipients.firstOrNull { !it.isGroup && it.name == "Monster Basket" }
        assertNotNull(monster)
        requireNotNull(monster)
        assertEquals("uid_monster_200", monster.id)
        assertEquals(directChatRoomId(currentUid, "uid_monster_200"), monster.roomId)
        assertEquals(listOf(currentUid, "uid_monster_200"), monster.participantIds)

        val citra = recipients.firstOrNull { !it.isGroup && it.name == "Citra" }
        assertNotNull(citra)
        requireNotNull(citra)
        assertEquals("uid_citra_300", citra.id)
        assertEquals(directChatRoomId(currentUid, "uid_citra_300"), citra.roomId)

        val group = recipients.firstOrNull { it.isGroup && it.name == "GymClub" }
        assertNotNull(group)
        requireNotNull(group)
        assertEquals("group_gymclub", group.id)
        assertEquals("group_gymclub", group.roomId)
        assertEquals(listOf(currentUid, "uid_monster_200"), group.participantIds)

        assertFalse(recipients.any { it.name == "Budi" || it.id.startsWith("author_") })
        assertFalse(recipients.any { it.name == "Akun Hantu" || it.id == "dm_tanpa_uid" })
        assertFalse(recipients.any { it.name == "Room Palsu" })
    }

    @Test
    fun sendVenueInvite_normalizesDirectRoomIdAndSanitizesParticipantIds() {
        val venue = DefaultUsuVenues.first { it.id == "venue_gor_cikal_usu" }
        val recipient = ShareRecipient(
            id = "uid_bob_99",
            name = "Bob",
            isGroup = false,
            roomId = "dm_legacy_wrong",
            participantIds = listOf("dm_legacy_wrong", "group_noise", "uid_bob_99"),
            participantNames = listOf("Bob"),
        )
        val expectedRoomId = directChatRoomId("uid_alice_11", "uid_bob_99")

        try {
            val target = VenueChatBridge.sendVenueInvite(
                venue = venue,
                recipient = recipient,
                currentUserId = "uid_alice_11",
                currentUserName = "Alice",
                syncToFirestore = false,
                nowMillis = 1_700_000_000_000L,
            )

            assertEquals(expectedRoomId, target.roomId)
            assertEquals("uid_bob_99", target.recipientId)
            assertEquals(listOf("uid_alice_11", "uid_bob_99"), target.room.participantIds)
            assertTrue(target.room.participantIds.none { it.startsWith("dm_") || it.startsWith("group_") })

            val savedMsg = LocalChatMessages[expectedRoomId]?.firstOrNull { it.id == target.messageId }
            assertNotNull(savedMsg)
            assertEquals(venue.name, savedMsg?.venueInvite?.title)
            assertEquals("uid_alice_11", savedMsg?.senderId)
        } finally {
            LocalChatRooms.removeAll { it.id == expectedRoomId }
            LocalChatMessages.remove(expectedRoomId)
            VenueChatBridge.consumePendingTarget()
        }
    }

    @Test
    fun mergeChatMessages_preservesVenueInviteAcrossLocalAndRemoteSync() {
        val invite = VenueInviteUiModel(
            title = "GOR Cikal USU",
            sport = "Basket",
            description = "Lapangan basket kampus USU",
        )
        val localMessages = listOf(
            ChatMessageUiModel(
                id = "venue_invite_1",
                senderId = "uid_alice",
                senderName = "Alice",
                text = "Yuk olahraga bareng di GOR Cikal USU (Basket)!",
                timeText = "10:20",
                isFromMe = true,
                venueInvite = invite,
                createdAtMillis = 2_000L,
            ),
            ChatMessageUiModel(
                id = "local_only_2",
                senderId = "uid_alice",
                senderName = "Alice",
                text = "Aku otw ya",
                timeText = "10:21",
                isFromMe = true,
                createdAtMillis = 3_000L,
            ),
        )
        val remoteMessages = listOf(
            ChatMessageUiModel(
                id = "remote_older_0",
                senderId = "uid_bob",
                senderName = "Bob",
                text = "Mau main di mana?",
                timeText = "10:19",
                isFromMe = false,
                createdAtMillis = 1_000L,
            ),
            // Simulasi snapshot remote dengan ID sama namun field venueInvite null
            ChatMessageUiModel(
                id = "venue_invite_1",
                senderId = "uid_alice",
                senderName = "Alice",
                text = "Yuk olahraga bareng di GOR Cikal USU (Basket)!",
                timeText = "10:20",
                isFromMe = true,
                venueInvite = null,
                createdAtMillis = 2_050L,
            ),
        )

        val merged = mergeChatMessages(
            localMessages = localMessages,
            remoteMessages = remoteMessages,
        )

        assertEquals(listOf("remote_older_0", "venue_invite_1", "local_only_2"), merged.map { it.id })
        val mergedInviteMsg = merged.first { it.id == "venue_invite_1" }
        assertEquals(invite, mergedInviteMsg.venueInvite)
        assertEquals(2_050L, mergedInviteMsg.createdAtMillis)
        assertTrue(mergedInviteMsg.isFromMe)
    }

    // -------------------------------------------------------------------------
    // Restyling Warna Vector Map Dark Navy
    // -------------------------------------------------------------------------

    @Test
    fun resolveDarkNavyFillColorArgb_mapsWaterParkAndLandCategoriesCorrectly() {
        assertEquals(0xFF0B1524.toInt(), resolveDarkNavyFillColorArgb("water"))
        assertEquals(0xFF0B1524.toInt(), resolveDarkNavyFillColorArgb("ocean_fill"))
        assertEquals(0xFF142A36.toInt(), resolveDarkNavyFillColorArgb("park"))
        assertEquals(0xFF142A36.toInt(), resolveDarkNavyFillColorArgb("landcover_wood"))
        assertEquals(0xFF142A36.toInt(), resolveDarkNavyFillColorArgb("leisure_pitch"))
        assertEquals(0xFF1A2B42.toInt(), resolveDarkNavyFillColorArgb("landuse_commercial"))
        assertEquals(0xFF17263A.toInt(), resolveDarkNavyFillColorArgb("landuse_residential"))
    }

    @Test
    fun resolveDarkNavyLineColorArgb_skipsAppRouteLayersAndPrioritizesCasing() {
        // Layer rute oranye milik aplikasi wajib dilewati (null)
        assertNull(resolveDarkNavyLineColorArgb("venue-route-casing-layer"))
        assertNull(resolveDarkNavyLineColorArgb("venue-route-solid-layer"))
        assertNull(resolveDarkNavyLineColorArgb("venue-route-dashed-layer"))

        // Casing harus menang di atas keyword motorway/primary
        assertEquals(0xFF0E1928.toInt(), resolveDarkNavyLineColorArgb("highway_motorway_casing"))
        assertEquals(0xFF0E1928.toInt(), resolveDarkNavyLineColorArgb("road_primary_outline"))

        // Air, jalan utama, batas/rel, dan jalan lokal
        assertEquals(0xFF0B1524.toInt(), resolveDarkNavyLineColorArgb("waterway_tunnel"))
        assertEquals(0xFF314B6E.toInt(), resolveDarkNavyLineColorArgb("highway_motorway_inner"))
        assertEquals(0xFF314B6E.toInt(), resolveDarkNavyLineColorArgb("road_primary"))
        assertEquals(0xFF263B57.toInt(), resolveDarkNavyLineColorArgb("boundary_country"))
        assertEquals(0xFF263B57.toInt(), resolveDarkNavyLineColorArgb("railway_tunnel"))
        assertEquals(0xFF233752.toInt(), resolveDarkNavyLineColorArgb("road_minor"))
        assertEquals(0xFF233752.toInt(), resolveDarkNavyLineColorArgb("bridge_service"))
    }

    // -------------------------------------------------------------------------
    // Isolasi Sesi Lintas Akun & Guard Keanggotaan Komunitas (Hotfix)
    // -------------------------------------------------------------------------

    @Test
    fun isVenueShareRoomEligibleForUser_enforcesStrictMembershipForGroupsAndDirectChats() {
        val uidA = "uid_user_a"
        val uidB = "uid_user_b"
        val uidC = "uid_user_c"

        // Komunitas yang memuat uidA -> sah
        assertTrue(
            isVenueShareRoomEligibleForUser(
                roomId = "group_runners_1",
                isGroup = true,
                currentUserId = uidA,
                participantIds = listOf(uidA, uidB),
            ),
        )
        // Komunitas yang tidak memuat uidC (termasuk akun luar / admin non-anggota / pasca-kick) -> ditolak
        assertFalse(
            isVenueShareRoomEligibleForUser(
                roomId = "group_runners_1",
                isGroup = true,
                currentUserId = uidC,
                participantIds = listOf(uidA, uidB),
            ),
        )
        // Komunitas dengan participantIds kosong -> ditolak
        assertFalse(
            isVenueShareRoomEligibleForUser(
                roomId = "group_empty_members",
                isGroup = true,
                currentUserId = uidA,
                participantIds = emptyList(),
            ),
        )

        val dmAB = directChatRoomId(uidA, uidB)
        // DM A-B sah untuk A & B, tetapi ditolak untuk C
        assertTrue(
            isVenueShareRoomEligibleForUser(
                roomId = dmAB,
                isGroup = false,
                currentUserId = uidA,
                participantIds = listOf(uidA, uidB),
            ),
        )
        assertTrue(
            isVenueShareRoomEligibleForUser(
                roomId = dmAB,
                isGroup = false,
                currentUserId = uidB,
                participantIds = emptyList(),
            ),
        )
        assertFalse(
            isVenueShareRoomEligibleForUser(
                roomId = dmAB,
                isGroup = false,
                currentUserId = uidC,
                participantIds = listOf(uidA, uidB),
            ),
        )
        assertFalse(
            isVenueShareRoomEligibleForUser(
                roomId = dmAB,
                isGroup = false,
                currentUserId = uidC,
                participantIds = emptyList(),
            ),
        )
    }

    @Test
    fun mergeShareRecipients_excludesForeignGroupsAndDirectRoomsFromOtherAccounts() {
        val uidA = "uid_alice_01"
        val uidB = "uid_budi_02"
        val uidC = "uid_citra_03"

        val chatRooms = listOf(
            // Komunitas milik A & B (C bukan anggota) -> wajib ditolak untuk C
            ChatRoomUiModel(
                id = "group_ab_only",
                name = "Komunitas AB",
                isGroup = true,
                statusOrMembers = "Alice,Budi",
                lastMessage = "Halo",
                dateLabel = "10/5",
                participantIds = listOf(uidA, uidB),
                participantNames = listOf("Alice", "Budi"),
            ),
            // Komunitas tanpa participantIds -> wajib ditolak
            ChatRoomUiModel(
                id = "group_empty",
                name = "Komunitas Kosong",
                isGroup = true,
                statusOrMembers = "",
                lastMessage = "Halo",
                dateLabel = "10/5",
                participantIds = emptyList(),
                participantNames = emptyList(),
            ),
            // Komunitas sah milik C -> wajib tampil
            ChatRoomUiModel(
                id = "group_c_member",
                name = "Komunitas Citra",
                isGroup = true,
                statusOrMembers = "Anda,Alice",
                lastMessage = "Ayo lari",
                dateLabel = "10/5",
                participantIds = listOf(uidA, uidC),
                participantNames = listOf("Alice", "Citra"),
            ),
            // DM antara A & B (C bukan peserta) -> wajib ditolak untuk C
            ChatRoomUiModel(
                id = directChatRoomId(uidA, uidB),
                name = "Budi",
                isGroup = false,
                statusOrMembers = "Aktif",
                lastMessage = "Pesan A ke B",
                dateLabel = "10/5",
                participantIds = listOf(uidA, uidB),
                participantNames = listOf("Alice", "Budi"),
            ),
        )

        val recipients = mergeShareRecipients(
            chatRooms = chatRooms,
            friends = emptyList(),
            currentUserId = uidC,
            currentUserName = "Citra",
            canonicalUsers = emptyList(),
        )

        assertEquals(listOf("group_c_member"), recipients.map { it.id })
        assertFalse(recipients.any { it.id == "group_ab_only" || it.id == "group_empty" })
        assertFalse(recipients.any { !it.isGroup && it.id == uidB })
    }

    @Test
    fun filterLocalChatRoomsForUser_doesNotResurrectRemovedCommunityAfterRemoteLoad() {
        val uidMe = "uid_member_01"
        val uidOther = "uid_other_02"
        val uidStranger = "uid_stranger_03"

        val activeGroup = ChatRoomUiModel(
            id = "group_active",
            name = "Komunitas Aktif",
            isGroup = true,
            statusOrMembers = "Anda,Other",
            lastMessage = "Halo",
            dateLabel = "10/5",
            participantIds = listOf(uidMe, uidOther),
            participantNames = listOf("Me", "Other"),
        )
        val kickedGroup = ChatRoomUiModel(
            id = "group_kicked",
            name = "Komunitas Terkeluar",
            isGroup = true,
            statusOrMembers = "Anda,Other",
            lastMessage = "Lama",
            dateLabel = "9/5",
            participantIds = listOf(uidMe, uidOther),
            participantNames = listOf("Me", "Other"),
        )
        val foreignDm = ChatRoomUiModel(
            id = directChatRoomId(uidOther, uidStranger),
            name = "Stranger",
            isGroup = false,
            statusOrMembers = "Aktif",
            lastMessage = "Rahasia",
            dateLabel = "10/5",
            participantIds = listOf(uidOther, uidStranger),
            participantNames = listOf("Other", "Stranger"),
        )

        val filteredAfterRemote = filterLocalChatRoomsForUser(
            localRooms = listOf(activeGroup, kickedGroup, foreignDm),
            currentUserId = uidMe,
            remoteRooms = listOf(activeGroup),
            hasLoadedRemoteRooms = true,
        )

        assertEquals(listOf("group_active"), filteredAfterRemote.map { it.id })
    }

    @Test
    fun sendVenueInvite_isolatesCrossAccountLocalCacheAndRejectsUnauthorizedCommunity() {
        val venue = DefaultUsuVenues.first { it.id == "venue_gor_cikal_usu" }
        val uidA = "uid_account_a"
        val uidB = "uid_account_b"
        val uidTarget = "uid_target_z"

        val dmAccountA = ChatRoomUiModel(
            id = directChatRoomId(uidA, uidTarget),
            name = "Zaki",
            isGroup = false,
            statusOrMembers = "Aktif",
            lastMessage = "Pesan akun A",
            dateLabel = "10/5",
            participantIds = listOf(uidA, uidTarget),
            participantNames = listOf("Akun A", "Zaki"),
        )
        val groupAccountA = ChatRoomUiModel(
            id = "group_alpha_a",
            name = "Grup Alpha",
            isGroup = true,
            statusOrMembers = "Akun A,Zaki",
            lastMessage = "Latihan",
            dateLabel = "10/5",
            participantIds = listOf(uidA, uidTarget),
            participantNames = listOf("Akun A", "Zaki"),
        )

        clearLocalChatSessionCache()
        VenueChatBridge.consumePendingTarget()

        try {
            LocalChatRooms.addAll(listOf(dmAccountA, groupAccountA))

            // 1. Akun B mengirim ajakan ke Komunitas yang tidak memuat uidB -> wajib ditolak total
            val unauthorizedGroupRecipient = ShareRecipient(
                id = groupAccountA.id,
                name = groupAccountA.name,
                isGroup = true,
                roomId = groupAccountA.id,
                participantIds = listOf(uidA, uidTarget),
                participantNames = listOf("Akun A", "Zaki"),
            )
            VenueChatBridge.sendVenueInvite(
                venue = venue,
                recipient = unauthorizedGroupRecipient,
                currentUserId = uidB,
                currentUserName = "Akun B",
                syncToFirestore = false,
                nowMillis = 1_700_000_100_000L,
            )

            assertNull(VenueChatBridge.peekPendingTarget())
            assertTrue(LocalChatMessages[groupAccountA.id].orEmpty().isEmpty())
            assertEquals("Latihan", LocalChatRooms.first { it.id == groupAccountA.id }.lastMessage)

            // 2. Akun B mengirim ajakan ke Komunitas dengan participantIds kosong -> juga ditolak
            val emptyMembersGroupRecipient = ShareRecipient(
                id = "group_unknown_empty",
                name = "Grup Asing",
                isGroup = true,
                roomId = "group_unknown_empty",
                participantIds = emptyList(),
                participantNames = emptyList(),
            )
            VenueChatBridge.sendVenueInvite(
                venue = venue,
                recipient = emptyMembersGroupRecipient,
                currentUserId = uidB,
                currentUserName = "Akun B",
                syncToFirestore = false,
                nowMillis = 1_700_000_150_000L,
            )

            assertNull(VenueChatBridge.peekPendingTarget())
            assertTrue(LocalChatMessages["group_unknown_empty"].orEmpty().isEmpty())
            assertFalse(LocalChatRooms.any { it.id == "group_unknown_empty" })

            // 3. Akun B mengirim DM ke Zaki -> harus membuat room kanonis milik B tanpa membajak DM akun A
            val dmRecipientForB = ShareRecipient(
                id = uidTarget,
                name = "Zaki",
                isGroup = false,
                roomId = dmAccountA.id,
                participantIds = listOf(uidTarget),
                participantNames = listOf("Zaki"),
            )
            val targetB = VenueChatBridge.sendVenueInvite(
                venue = venue,
                recipient = dmRecipientForB,
                currentUserId = uidB,
                currentUserName = "Akun B",
                syncToFirestore = false,
                nowMillis = 1_700_000_200_000L,
            )

            val expectedDmB = directChatRoomId(uidB, uidTarget)
            assertEquals(expectedDmB, targetB.roomId)
            assertEquals(expectedDmB, VenueChatBridge.peekPendingTarget()?.roomId)
            assertEquals(listOf(uidB, uidTarget), targetB.room.participantIds)
            assertEquals(1_700_000_200_000L, targetB.room.updatedAtMillis)
            // Room DM milik akun A tidak ikut tersentuh/terbajak
            val untouchedRoomA = LocalChatRooms.first { it.id == dmAccountA.id }
            assertEquals("Pesan akun A", untouchedRoomA.lastMessage)
            assertEquals(listOf(uidA, uidTarget), untouchedRoomA.participantIds)
            assertTrue(LocalChatMessages[dmAccountA.id].orEmpty().isEmpty())
            assertEquals(1, LocalChatMessages[expectedDmB].orEmpty().size)
        } finally {
            clearLocalChatSessionCache()
            VenueChatBridge.consumePendingTarget()
        }
    }

    @Test
    fun archivedFormerMemberCommunityIsExcludedFromVenueShareEligibilityAndRecipients() {
        val currentUid = "uid_me_123"
        val archivedGroup = ChatRoomUiModel(
            id = "group_arsip_lari",
            name = "Lari Pagi Arsip",
            isGroup = true,
            statusOrMembers = "2 anggota",
            lastMessage = "Kamu bukan lagi anggota komunitas ini",
            dateLabel = "10/5",
            participantIds = listOf("uid_admin_1", "uid_teman_2"),
            participantNames = listOf("Admin", "Teman", "Budi"),
        )
        val activeGroup = ChatRoomUiModel(
            id = "group_aktif_gym",
            name = "Gym Aktif",
            isGroup = true,
            statusOrMembers = "3 anggota",
            lastMessage = "Ayo latihan sore",
            dateLabel = "10/5",
            participantIds = listOf("uid_admin_1", currentUid, "uid_teman_2"),
            participantNames = listOf("Admin", "Budi", "Teman"),
        )

        // Mantan anggota (tidak ada di participantIds) wajib ditolak oleh isVenueShareRoomEligibleForUser
        assertFalse(
            isVenueShareRoomEligibleForUser(
                roomId = archivedGroup.id,
                isGroup = true,
                currentUserId = currentUid,
                participantIds = archivedGroup.participantIds,
            ),
        )
        // Komunitas aktif (memuat currentUid) tetap eligible
        assertTrue(
            isVenueShareRoomEligibleForUser(
                roomId = activeGroup.id,
                isGroup = true,
                currentUserId = currentUid,
                participantIds = activeGroup.participantIds,
            ),
        )

        // mergeShareRecipients wajib menyaring keluar komunitas arsip agar tidak tampil di modal "Ajak Teman"
        val recipients = mergeShareRecipients(
            chatRooms = listOf(archivedGroup, activeGroup),
            friends = emptyList(),
            currentUserId = currentUid,
            currentUserName = "Budi",
        )
        val groupRoomIds = recipients.filter { it.isGroup }.map { it.roomId }
        assertEquals(listOf(activeGroup.id), groupRoomIds)
        assertFalse(archivedGroup.id in groupRoomIds)
    }

    private fun sampleVenue(
        id: String,
        name: String,
        sportCategory: String = "Olahraga",
        address: String = "",
        shortDescription: String = "",
        latitude: Double = DefaultUsuCoordinate.latitude,
        longitude: Double = DefaultUsuCoordinate.longitude,
        isActive: Boolean = true,
    ): VenueUiModel = VenueUiModel(
        id = id,
        name = name,
        sportCategory = sportCategory,
        shortDescription = shortDescription,
        description = shortDescription,
        imageUrl = "",
        latitude = latitude,
        longitude = longitude,
        address = address,
        isActive = isActive,
    )
}
