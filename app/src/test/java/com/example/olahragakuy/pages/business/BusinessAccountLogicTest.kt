package com.example.olahragakuy.pages.business

import com.example.olahragakuy.pages.venuefinder.DefaultUsuCoordinate
import com.example.olahragakuy.pages.venuefinder.GeoCoordinate
import com.example.olahragakuy.pages.venuefinder.VenueSportFilter
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.GeoPoint
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BusinessAccountLogicTest {

    // -------------------------------------------------------------------------
    // 1. Normalisasi & Klasifikasi Role
    // -------------------------------------------------------------------------

    @Test
    fun normalizeAccountRole_mapsMemberNullBlankAndUnknownToCanonicalMember() {
        val fallbackInputs = listOf(null, "", "   ", "member", "MEMBER", "  Member  ", "user", "guest")
        fallbackInputs.forEach { raw ->
            assertEquals("Expected canonical member for '$raw'", ACCOUNT_ROLE_MEMBER, normalizeAccountRole(raw))
            assertTrue("Expected regular role for '$raw'", isRegularUserRole(raw))
            assertFalse("Expected non-business for '$raw'", isBusinessRole(raw))
            assertFalse("Expected non-admin for '$raw'", isAdminRole(raw))
        }
    }

    @Test
    fun normalizeAccountRole_classifiesCanonicalMemberBusinessAndAdmin() {
        assertEquals("member", ACCOUNT_ROLE_MEMBER)
        assertEquals("business", ACCOUNT_ROLE_BUSINESS)
        assertEquals("admin", ACCOUNT_ROLE_ADMIN)

        listOf("business", "BUSINESS", "  Business  ").forEach { raw ->
            assertEquals(ACCOUNT_ROLE_BUSINESS, normalizeAccountRole(raw))
            assertTrue(isBusinessRole(raw))
            assertFalse(isRegularUserRole(raw))
            assertFalse(isAdminRole(raw))
        }

        listOf("admin", "ADMIN", "  Admin ").forEach { raw ->
            assertEquals(ACCOUNT_ROLE_ADMIN, normalizeAccountRole(raw))
            assertTrue(isAdminRole(raw))
            assertFalse(isBusinessRole(raw))
            assertFalse(isRegularUserRole(raw))
        }
    }

    // -------------------------------------------------------------------------
    // 2. Validasi Form Venue
    // -------------------------------------------------------------------------

    @Test
    fun validateBusinessVenueForm_acceptsCompleteValidInputWithAndWithoutAddress() {
        val withoutAddress = validateBusinessVenueForm(
            input = BusinessVenueFormInput(
                name = "BolaKuy Arena",
                sportCategory = "Sepak Bola",
                description = "Lapangan sepak bola rumput rapi dan ramah pemula.",
                address = "",
                coordinate = GeoCoordinate(3.5605, 98.6584),
                imageUrl = "https://res.cloudinary.com/demo/image/upload/v1/bolakuy.jpg",
                operatingHours = "08:00 - 23:00",
            ),
        )
        assertTrue(withoutAddress.isValid)
        assertNull(withoutAddress.firstError)

        val withAddress = validateBusinessVenueForm(
            input = BusinessVenueFormInput(
                name = "Medan Shuttle Hall",
                sportCategory = "badminton",
                description = "Arena bulu tangkis indoor dengan 6 lapangan karpet bersih.",
                address = "Jl. Jamin Ginting KM 4, Medan",
                coordinate = GeoCoordinate(3.5682, 98.6615),
                imageUrl = "https://res.cloudinary.com/demo/image/upload/v1/shuttle.jpg",
                operatingHours = "06:00 - 22:00",
            ),
        )
        assertTrue(withAddress.isValid)
        assertNull(withAddress.firstError)
    }

    @Test
    fun validateBusinessVenueForm_allowsPendingLocalPhotoOnlyWhenFlagEnabled() {
        val draftWithLocalPhoto = BusinessVenueFormInput(
            name = "GOR Cikal USU",
            sportCategory = "Basket",
            description = "Lapangan basket terbuka untuk latihan komunitas sore hari.",
            coordinate = DefaultUsuCoordinate,
            imageUrl = "",
            hasPendingLocalPhoto = true,
            operatingHours = "06:00 - 22:00",
        )

        val beforeUpload = validateBusinessVenueForm(draftWithLocalPhoto, allowPendingLocalPhoto = true)
        assertTrue(beforeUpload.isValid)

        val strictBeforeSubmit = validateBusinessVenueForm(draftWithLocalPhoto, allowPendingLocalPhoto = false)
        assertFalse(strictBeforeSubmit.isValid)
        assertNotNull(strictBeforeSubmit.photoError)
    }

    @Test
    fun validateBusinessVenueForm_rejectsInvalidNameCategoryDescriptionAndAddress() {
        val invalidShort = validateBusinessVenueForm(
            BusinessVenueFormInput(
                name = "AB",
                sportCategory = "Panahan",
                description = "Pendek",
                address = "A".repeat(BUSINESS_VENUE_ADDRESS_MAX_LENGTH + 1),
                coordinate = DefaultUsuCoordinate,
                imageUrl = "",
                operatingHours = "",
            ),
        )
        assertFalse(invalidShort.isValid)
        assertNotNull(invalidShort.nameError)
        assertNotNull(invalidShort.categoryError)
        assertNotNull(invalidShort.descriptionError)
        assertNotNull(invalidShort.addressError)
        assertNotNull(invalidShort.photoError)
        assertNotNull(invalidShort.operatingHoursError)

        val invalidBlankAndTooLong = validateBusinessVenueForm(
            BusinessVenueFormInput(
                name = "   ",
                sportCategory = "",
                description = "D".repeat(BUSINESS_VENUE_DESC_MAX_LENGTH + 1),
                coordinate = DefaultUsuCoordinate,
                imageUrl = "ftp://not-http.example/photo.jpg",
                operatingHours = "H".repeat(BUSINESS_VENUE_OPERATING_HOURS_MAX_LENGTH + 1),
            ),
        )
        assertFalse(invalidBlankAndTooLong.isValid)
        assertNotNull(invalidBlankAndTooLong.nameError)
        assertNotNull(invalidBlankAndTooLong.categoryError)
        assertNotNull(invalidBlankAndTooLong.descriptionError)
        assertNotNull(invalidBlankAndTooLong.photoError)
        assertNotNull(invalidBlankAndTooLong.operatingHoursError)

        // Pastikan seluruh kategori dari VenueSportFilter (non-ALL) diterima.
        val expectedCategories = VenueSportFilter.entries
            .filter { it != VenueSportFilter.ALL }
            .map { it.label }
        assertEquals(expectedCategories, BusinessVenueCategories)
    }

    @Test
    fun validateBusinessVenueForm_enforcesOperatingHoursRequiredAndMaxLength() {
        val baseInput = BusinessVenueFormInput(
            name = "GOR Cikal USU",
            sportCategory = "Basket",
            description = "Lapangan basket terbuka ramah pemula di kawasan kampus USU.",
            coordinate = DefaultUsuCoordinate,
            imageUrl = "https://res.cloudinary.com/demo/image/upload/v1/gor.jpg",
        )

        val blankHours = validateBusinessVenueForm(baseInput.copy(operatingHours = "   "))
        assertFalse(blankHours.isValid)
        assertNotNull(blankHours.operatingHoursError)

        val tooLongHours = validateBusinessVenueForm(
            baseInput.copy(operatingHours = "J".repeat(BUSINESS_VENUE_OPERATING_HOURS_MAX_LENGTH + 1)),
        )
        assertFalse(tooLongHours.isValid)
        assertNotNull(tooLongHours.operatingHoursError)

        val exactMaxHours = validateBusinessVenueForm(
            baseInput.copy(operatingHours = "J".repeat(BUSINESS_VENUE_OPERATING_HOURS_MAX_LENGTH)),
        )
        assertTrue(exactMaxHours.isValid)
        assertNull(exactMaxHours.operatingHoursError)

        val presetHours = validateBusinessVenueForm(baseInput.copy(operatingHours = "24 Jam"))
        assertTrue(presetHours.isValid)
        assertNull(presetHours.operatingHoursError)
    }

    @Test
    fun validateBusinessVenueForm_enforcesDescription50WordsAnd300CharsLimit() {
        val baseInput = BusinessVenueFormInput(
            name = "BolaKuy Arena",
            sportCategory = "Sepak Bola",
            coordinate = DefaultUsuCoordinate,
            imageUrl = "https://res.cloudinary.com/demo/image/upload/v1/bolakuy.jpg",
            operatingHours = "08:00 - 23:00",
        )

        val exactly50Words = List(BUSINESS_VENUE_DESC_MAX_WORDS) { "kata" }.joinToString(" ")
        val valid50Words = validateBusinessVenueForm(baseInput.copy(description = exactly50Words))
        assertTrue(valid50Words.isValid)
        assertNull(valid50Words.descriptionError)

        val over50WordsShortChars = List(BUSINESS_VENUE_DESC_MAX_WORDS + 1) { "a" }.joinToString(" ")
        assertTrue(over50WordsShortChars.length <= BUSINESS_VENUE_DESC_MAX_LENGTH)
        val invalidWords = validateBusinessVenueForm(baseInput.copy(description = over50WordsShortChars))
        assertFalse(invalidWords.isValid)
        assertNotNull(invalidWords.descriptionError)

        val over300CharsFewWords = List(10) { "b".repeat(30) }.joinToString(" ")
        assertTrue(over300CharsFewWords.length > BUSINESS_VENUE_DESC_MAX_LENGTH)
        val invalidChars = validateBusinessVenueForm(baseInput.copy(description = over300CharsFewWords))
        assertFalse(invalidChars.isValid)
        assertNotNull(invalidChars.descriptionError)
    }

    @Test
    fun validateBusinessVenueForm_rejectsNullZeroOutOfRangeAndNonFiniteCoordinates() {
        val invalidCoordinates = listOf(
            null,
            GeoCoordinate(0.0, 0.0),
            GeoCoordinate(90.5, 98.65),
            GeoCoordinate(-91.0, 98.65),
            GeoCoordinate(3.56, 180.5),
            GeoCoordinate(3.56, -181.0),
            GeoCoordinate(Double.NaN, 98.65),
            GeoCoordinate(3.56, Double.POSITIVE_INFINITY),
        )

        invalidCoordinates.forEach { coord ->
            val result = validateBusinessVenueForm(
                BusinessVenueFormInput(
                    name = "Lapangan Valid",
                    sportCategory = "Futsal",
                    description = "Lapangan futsal indoor dengan pencahayaan terang.",
                    coordinate = coord,
                    imageUrl = "https://res.cloudinary.com/demo/image/upload/v1/futsal.jpg",
                    operatingHours = "08:00 - 23:00",
                ),
            )
            assertFalse("Expected invalid coordinate for $coord", result.isValid)
            assertNotNull("Expected coordinateError for $coord", result.coordinateError)
        }
    }

    // -------------------------------------------------------------------------
    // 3. Payload Builders & Keamanan Anti Self-Approve
    // -------------------------------------------------------------------------

    @Test
    fun buildSwitchRolePayloads_switchBetweenBusinessAndMemberAndNeverSetAdmin() {
        val toBusiness = buildSwitchToBusinessRolePayload(businessName = "  BolaKuy Sport Club  ")
        assertEquals(ACCOUNT_ROLE_BUSINESS, toBusiness["role"])
        assertNotEquals(ACCOUNT_ROLE_ADMIN, toBusiness["role"])
        assertEquals("BolaKuy Sport Club", toBusiness["businessName"])
        assertEquals(FieldValue.serverTimestamp(), toBusiness["businessActivatedAt"])
        assertEquals(FieldValue.serverTimestamp(), toBusiness["updatedAt"])

        val toBusinessNoName = buildSwitchToBusinessRolePayload(businessName = "   ")
        assertEquals(ACCOUNT_ROLE_BUSINESS, toBusinessNoName["role"])
        assertFalse(toBusinessNoName.containsKey("businessName"))

        val toBusinessNullLocked = buildSwitchToBusinessRolePayload(businessName = null)
        assertEquals(ACCOUNT_ROLE_BUSINESS, toBusinessNullLocked["role"])
        assertFalse(toBusinessNullLocked.containsKey("businessName"))
        assertEquals(FieldValue.serverTimestamp(), toBusinessNullLocked["businessActivatedAt"])
        assertEquals(FieldValue.serverTimestamp(), toBusinessNullLocked["updatedAt"])

        val toRegular = buildSwitchToRegularRolePayload()
        assertEquals(ACCOUNT_ROLE_MEMBER, toRegular["role"])
        assertNotEquals(ACCOUNT_ROLE_ADMIN, toRegular["role"])
        assertEquals(FieldValue.serverTimestamp(), toRegular["updatedAt"])
    }

    @Test
    fun buildCreateBusinessVenuePayload_forcesPendingInactiveAndRoundTrips() {
        val input = BusinessVenueFormInput(
            name = "  BolaKuy Arena  ",
            sportCategory = "sepak bola",
            description = "Lapangan sepak bola ramah pemula di kawasan USU Medan.",
            address = "Jl. Dr. Mansyur No. 18, Medan",
            coordinate = GeoCoordinate(3.5605, 98.6584),
            imageUrl = "https://res.cloudinary.com/demo/image/upload/v1/bolakuy.jpg",
            operatingHours = "  08:00   -  23:00  ",
        )

        val payload = buildCreateBusinessVenuePayload(
            input = input,
            createdByUid = "biz_uid_1",
            ownerName = "BolaKuy Club",
        )

        assertEquals(false, payload["isActive"])
        assertEquals(BusinessVenueApprovalStatus.PENDING.firestoreValue, payload["approvalStatus"])
        assertEquals("biz_uid_1", payload["createdBy"])
        assertEquals("BolaKuy Club", payload["ownerName"])
        assertEquals("Sepak Bola", payload["sportCategory"])
        assertEquals("08:00 - 23:00", payload["operatingHours"])
        assertEquals(FieldValue.serverTimestamp(), payload["createdAt"])
        assertEquals(FieldValue.serverTimestamp(), payload["updatedAt"])

        val parsed = parseBusinessVenueFromMap("venue_biz_1", payload)
        assertNotNull(parsed)
        assertEquals("BolaKuy Arena", parsed!!.name)
        assertEquals("08:00 - 23:00", parsed.operatingHours)
        assertEquals(BusinessVenueApprovalStatus.PENDING, parsed.approvalStatus)
        assertFalse(parsed.isActive)
        assertEquals("biz_uid_1", parsed.createdBy)
    }

    @Test
    fun buildEditAndResubmitBusinessVenuePayload_forcesPendingAndDeletesReviewMetadata() {
        val input = BusinessVenueFormInput(
            name = "BolaKuy Arena Renovasi",
            sportCategory = "Futsal",
            description = "Lapangan futsal baru dengan rumput sintetis nyaman untuk pemula.",
            address = "Jl. Dr. Mansyur No. 20",
            coordinate = GeoCoordinate(3.5612, 98.6591),
            imageUrl = "https://res.cloudinary.com/demo/image/upload/v1/bolakuy_v2.jpg",
            operatingHours = "  06:00   -  22:00 ",
        )

        val payload = buildEditAndResubmitBusinessVenuePayload(
            input = input,
            ownerName = "BolaKuy Club",
        )

        assertEquals(false, payload["isActive"])
        assertEquals(BusinessVenueApprovalStatus.PENDING.firestoreValue, payload["approvalStatus"])
        assertEquals("06:00 - 22:00", payload["operatingHours"])
        assertEquals(FieldValue.serverTimestamp(), payload["updatedAt"])
        assertEquals(FieldValue.delete(), payload["approvedAt"])
        assertEquals(FieldValue.delete(), payload["reviewedByUid"])
        assertEquals(FieldValue.delete(), payload["reviewedByName"])
        assertEquals(FieldValue.delete(), payload["rejectionReason"])
        assertFalse("createdBy must not be altered on edit", payload.containsKey("createdBy"))
    }

    @Test
    fun buildSoftDeleteBusinessVenuePayload_setsDeletedInactiveAndClearsPendingEdit() {
        val payload = buildSoftDeleteBusinessVenuePayload()
        assertEquals(false, payload["isActive"])
        assertEquals(BusinessVenueApprovalStatus.DELETED.firestoreValue, payload["approvalStatus"])
        assertEquals(false, payload["hasPendingEdit"])
        assertEquals(FieldValue.delete(), payload["pendingEdit"])
        assertEquals(FieldValue.delete(), payload["pendingEditStatus"])
        assertEquals(FieldValue.delete(), payload["pendingEditRejectionReason"])
        assertEquals(FieldValue.serverTimestamp(), payload["updatedAt"])
    }

    @Test
    fun buildVenueHistoryPayload_supportsAllActionsAndOptionalNote() {
        VenueHistoryAction.entries.forEach { action ->
            val withNote = buildVenueHistoryPayload(
                venueId = "venue_1",
                venueName = "BolaKuy Arena",
                sportCategory = "Sepak Bola",
                ownerUid = "owner_1",
                action = action,
                actorUid = "actor_1",
                actorName = "Aktor",
                note = "Catatan untuk ${action.firestoreValue}",
            )
            assertEquals(action.firestoreValue, withNote["action"])
            assertEquals("venue_1", withNote["venueId"])
            assertEquals("owner_1", withNote["ownerUid"])
            assertEquals("actor_1", withNote["actorUid"])
            assertEquals("Catatan untuk ${action.firestoreValue}", withNote["note"])
            assertEquals(FieldValue.serverTimestamp(), withNote["createdAt"])

            val withoutNote = buildVenueHistoryPayload(
                venueId = "venue_1",
                venueName = "BolaKuy Arena",
                sportCategory = "Sepak Bola",
                ownerUid = "owner_1",
                action = action,
                actorUid = "actor_1",
                actorName = "",
                note = "   ",
            )
            assertFalse(withoutNote.containsKey("note"))
            assertEquals("Pengguna", withoutNote["actorName"])
        }
    }

    // -------------------------------------------------------------------------
    // 4. Parser Defensif, Ringkasan, Pemilahan & Format Tanggal
    // -------------------------------------------------------------------------

    @Test
    fun parseBusinessVenueFromMap_handlesLegacyVenueWithoutApprovalStatus() {
        val legacyActive = parseBusinessVenueFromMap(
            id = "legacy_active_1",
            data = mapOf(
                "name" to "Lapangan Merdeka",
                "sportCategory" to "Jogging",
                "description" to "Trek lari terbuka di pusat kota Medan.",
                "latitude" to 3.5912,
                "longitude" to 98.6781,
                "isActive" to true,
                "createdBy" to "admin_1",
            ),
        )
        assertNotNull(legacyActive)
        assertEquals(BusinessVenueApprovalStatus.APPROVED, legacyActive!!.approvalStatus)
        assertTrue(legacyActive.isActive)

        val legacyInactive = parseBusinessVenueFromMap(
            id = "legacy_inactive_1",
            data = mapOf(
                "name" to "Lapangan Baru",
                "sportCategory" to "Basket",
                "description" to "Lapangan basket belum aktif.",
                "latitude" to 3.5646,
                "longitude" to 98.6562,
                "isActive" to false,
                "createdBy" to "biz_1",
            ),
        )
        assertNotNull(legacyInactive)
        assertEquals(BusinessVenueApprovalStatus.PENDING, legacyInactive!!.approvalStatus)
        assertFalse(legacyInactive.isActive)
    }

    @Test
    fun parseBusinessVenueFromMap_parsesStatusesRejectionReasonAndGeoPoint() {
        val rejectedWithGeoPoint = parseBusinessVenueFromMap(
            id = "venue_rej_1",
            data = mapOf(
                "title" to "KuyFit Studio",
                "category" to "Gym",
                "desc" to "Studio gym ramah pemula dengan instruktur.",
                "location" to GeoPoint(3.5680, 98.6601),
                "isActive" to false,
                "approvalStatus" to "rejected",
                "rejectionReason" to "Foto tampak depan kurang jelas.",
                "createdBy" to "biz_9",
                "ownerName" to "KuyFit Official",
                "createdAt" to 1_000L,
                "updatedAt" to 2_000L,
            ),
        )
        assertNotNull(rejectedWithGeoPoint)
        assertEquals("KuyFit Studio", rejectedWithGeoPoint!!.name)
        assertEquals("Gym", rejectedWithGeoPoint.sportCategory)
        assertEquals(BusinessVenueApprovalStatus.REJECTED, rejectedWithGeoPoint.approvalStatus)
        assertEquals("Foto tampak depan kurang jelas.", rejectedWithGeoPoint.rejectionReason)
        assertEquals(3.5680, rejectedWithGeoPoint.latitude, 0.0001)
        assertEquals(98.6601, rejectedWithGeoPoint.longitude, 0.0001)
        assertEquals(2_000L, rejectedWithGeoPoint.updatedAtMillis)

        val deletedVenue = parseBusinessVenueFromMap(
            id = "venue_del_1",
            data = mapOf(
                "name" to "Lapangan Lama",
                "sportCategory" to "Tennis",
                "description" to "Lapangan tenis sudah ditutup.",
                "latitude" to 3.5610,
                "longitude" to 98.6550,
                "isActive" to false,
                "approvalStatus" to "deleted",
            ),
        )
        assertNotNull(deletedVenue)
        assertEquals(BusinessVenueApprovalStatus.DELETED, deletedVenue!!.approvalStatus)
    }

    @Test
    fun parseBusinessVenueFromMap_returnsNullForMalformedDocuments() {
        assertNull(parseBusinessVenueFromMap("", mapOf("name" to "A", "latitude" to 3.5, "longitude" to 98.6)))
        assertNull(parseBusinessVenueFromMap("v1", mapOf("latitude" to 3.5, "longitude" to 98.6)))
        assertNull(parseBusinessVenueFromMap("v2", mapOf("name" to "Tanpa Lokasi")))
        assertNull(parseBusinessVenueFromMap("v3", mapOf("name" to "Null Island", "latitude" to 0.0, "longitude" to 0.0)))
        assertNull(parseBusinessVenueFromMap("v4", mapOf("name" to "Out Of Range", "latitude" to 120.0, "longitude" to 98.6)))
    }

    @Test
    fun parseVenueHistoryFromMap_parsesAllActionsAndSkipsInvalidEntries() {
        VenueHistoryAction.entries.forEachIndexed { index, action ->
            val parsed = parseVenueHistoryFromMap(
                id = "hist_$index",
                data = mapOf(
                    "venueId" to "v_$index",
                    "venueName" to "Venue $index",
                    "sportCategory" to "Badminton",
                    "ownerUid" to "owner_1",
                    "action" to action.firestoreValue.lowercase(),
                    "actorUid" to "actor_1",
                    "actorName" to "Admin",
                    "note" to if (index % 2 == 0) "Catatan $index" else "",
                    "createdAt" to (1_000L + index),
                ),
            )
            assertNotNull(parsed)
            assertEquals(action, parsed!!.action)
            assertEquals(if (index % 2 == 0) "Catatan $index" else "", parsed.note)
        }

        assertNull(parseVenueHistoryFromMap("", mapOf("venueName" to "A", "action" to "SUBMITTED")))
        assertNull(parseVenueHistoryFromMap("h_bad_action", mapOf("venueName" to "A", "action" to "UNKNOWN")))
        assertNull(parseVenueHistoryFromMap("h_no_name", mapOf("action" to "APPROVED")))
    }

    @Test
    fun summarizeAndFilterBusinessVenues_categorizesAndSortsAccurately() {
        val activeOlder = SampleBusinessVenues[0].copy(
            id = "active_old",
            isActive = true,
            approvalStatus = BusinessVenueApprovalStatus.APPROVED,
            updatedAtMillis = 1_000L,
            approvedAtMillis = 1_000L,
            createdAtMillis = 1_000L,
        )
        val activeNewer = SampleBusinessVenues[0].copy(
            id = "active_new",
            isActive = true,
            approvalStatus = BusinessVenueApprovalStatus.APPROVED,
            updatedAtMillis = 5_000L,
            approvedAtMillis = 4_000L,
            createdAtMillis = 3_000L,
        )
        val approvedButInactive = SampleBusinessVenues[0].copy(
            id = "approved_inactive",
            isActive = false,
            approvalStatus = BusinessVenueApprovalStatus.APPROVED,
        )
        val pendingVenue = SampleBusinessVenues[1].copy(
            id = "pending_1",
            isActive = false,
            approvalStatus = BusinessVenueApprovalStatus.PENDING,
            createdAtMillis = 6_000L,
            updatedAtMillis = 7_000L,
        )
        val rejectedVenue = SampleBusinessVenues[2].copy(
            id = "rejected_1",
            isActive = false,
            approvalStatus = BusinessVenueApprovalStatus.REJECTED,
            createdAtMillis = 8_000L,
            updatedAtMillis = 9_000L,
        )
        val deletedVenue = SampleBusinessVenues[0].copy(
            id = "deleted_1",
            isActive = false,
            approvalStatus = BusinessVenueApprovalStatus.DELETED,
            createdAtMillis = 9_500L,
            updatedAtMillis = 10_000L,
        )

        val allVenues = listOf(
            activeOlder,
            deletedVenue,
            pendingVenue,
            approvedButInactive,
            activeNewer,
            rejectedVenue,
        )

        val summary = summarizeBusinessVenues(allVenues)
        assertEquals(2, summary.activeCount)
        assertEquals(1, summary.pendingCount)
        assertEquals(1, summary.rejectedCount)
        assertEquals(4, summary.totalManagedCount)

        val approvedActive = filterApprovedActiveVenues(allVenues)
        assertEquals(listOf("active_new", "active_old"), approvedActive.map { it.id })

        val pendingOrRejected = filterPendingOrRejectedVenues(allVenues)
        assertEquals(listOf("rejected_1", "pending_1"), pendingOrRejected.map { it.id })
    }

    @Test
    fun sortHistoriesNewestFirst_ordersDescendingByTimestamp() {
        val oldest = SampleVenueHistories[3].copy(id = "h_1", createdAtMillis = 1_000L)
        val middle = SampleVenueHistories[2].copy(id = "h_2", createdAtMillis = 5_000L)
        val newest = SampleVenueHistories[0].copy(id = "h_3", createdAtMillis = 9_000L)

        val sorted = sortHistoriesNewestFirst(listOf(oldest, newest, middle))
        assertEquals(listOf("h_3", "h_2", "h_1"), sorted.map { it.id })
    }

    @Test
    fun formatIndonesianDateAndDateTime_formatsConsistentlyAndHandlesFallback() {
        val utc = ZoneId.of("UTC")
        val sampleMillis = ZonedDateTime.of(2026, 11, 11, 14, 5, 0, 0, utc)
            .toInstant()
            .toEpochMilli()

        assertEquals("11 November 2026", formatIndonesianDate(sampleMillis, zoneId = utc))
        assertEquals("11 November 2026, 14:05", formatIndonesianDateTime(sampleMillis, zoneId = utc))
        assertEquals("-", formatIndonesianDate(0L, zoneId = utc))
        assertEquals("Belum ada", formatIndonesianDateTime(-1L, zoneId = utc, fallback = "Belum ada"))
    }

    @Test
    fun historyBadgeStyleFor_providesLabelsForAllHistoryActions() {
        val labels = VenueHistoryAction.entries.map { historyBadgeStyleFor(it).label }
        assertTrue(labels.all { it.isNotBlank() })
        assertEquals(VenueHistoryAction.entries.size, labels.toSet().size)
        assertEquals("Ditambahkan Admin (Aktif)", historyBadgeStyleFor(VenueHistoryAction.CREATED).label)
    }

    @Test
    fun parseBusinessVenueFromMap_parsesOperatingHoursAndLegacyEmptyFallback() {
        val withHours = parseBusinessVenueFromMap(
            id = "biz_hours_1",
            data = mapOf(
                "name" to "BolaKuy Arena",
                "sportCategory" to "Sepak Bola",
                "description" to "Lapangan sepak bola ramah pemula.",
                "latitude" to 3.5605,
                "longitude" to 98.6584,
                "operatingHours" to "  24   Jam  ",
                "isActive" to true,
                "approvalStatus" to "approved",
            ),
        )
        assertNotNull(withHours)
        assertEquals("24 Jam", withHours!!.operatingHours)

        val legacyWithoutHours = parseBusinessVenueFromMap(
            id = "biz_legacy_hours",
            data = mapOf(
                "name" to "Lapangan Lama",
                "sportCategory" to "Basket",
                "description" to "Lapangan basket tanpa field jam operasional.",
                "latitude" to 3.5646,
                "longitude" to 98.6562,
                "isActive" to true,
            ),
        )
        assertNotNull(legacyWithoutHours)
        assertEquals("", legacyWithoutHours!!.operatingHours)
    }

    @Test
    fun historyBadgeStyleForItem_distinguishesAdminDirectEditFromBusinessEdit() {
        val adminDirectEdit = VenueHistoryItem(
            id = "h_admin_edit",
            venueId = "v1",
            venueName = "BolaKuy Arena",
            sportCategory = "Sepak Bola",
            ownerUid = "biz_1",
            action = VenueHistoryAction.EDITED,
            actorUid = "admin_1",
            actorName = "Admin OlahragaKuy",
            note = ADMIN_DIRECT_EDIT_HISTORY_NOTE,
            createdAtMillis = 5_000L,
        )
        val businessEdit = adminDirectEdit.copy(
            id = "h_biz_edit",
            actorUid = "biz_1",
            actorName = "BolaKuy Sport Club",
            note = "Perubahan data lokasi diajukan kembali untuk persetujuan Admin.",
        )

        assertTrue(isAdminDirectEditHistory(adminDirectEdit))
        assertFalse(isAdminDirectEditHistory(businessEdit))
        assertEquals("Diedit Admin (Aktif)", historyBadgeStyleFor(adminDirectEdit).label)
        assertEquals("Diedit (Menunggu ACC Ulang)", historyBadgeStyleFor(businessEdit).label)
    }

    @Test
    fun matchesVenueHistoryStatusFilter_classifiesEveryActionCorrectly() {
        fun item(action: VenueHistoryAction, note: String = "") = VenueHistoryItem(
            id = "h_${action.name}",
            venueId = "v1",
            venueName = "Venue",
            sportCategory = "Basket",
            ownerUid = "owner_1",
            action = action,
            actorUid = "actor_1",
            actorName = "Aktor",
            note = note,
            createdAtMillis = 1_000L,
        )

        val created = item(VenueHistoryAction.CREATED, "Lokasi ditambahkan langsung oleh Admin.")
        val submitted = item(VenueHistoryAction.SUBMITTED, "Pengajuan baru.")
        val bizEdited = item(VenueHistoryAction.EDITED, "Pengajuan edit ulang pemilik bisnis.")
        val adminEdited = item(VenueHistoryAction.EDITED, ADMIN_DIRECT_EDIT_HISTORY_NOTE)
        val approved = item(VenueHistoryAction.APPROVED, "Disetujui Admin.")
        val rejected = item(VenueHistoryAction.REJECTED, "Foto buram.")
        val deleted = item(VenueHistoryAction.DELETED, "Lokasi dinonaktifkan.")
        val cancelled = item(VenueHistoryAction.CANCELLED, "Dibatalkan pemilik.")

        val allItems = listOf(created, submitted, bizEdited, adminEdited, approved, rejected, deleted, cancelled)

        // ALL mencakup semua aksi termasuk DELETED dan CANCELLED
        assertTrue(allItems.all { matchesVenueHistoryStatusFilter(it, VenueHistoryStatusFilter.ALL) })

        // PENDING_ACC hanya SUBMITTED & EDITED akun bisnis
        assertEquals(
            listOf(submitted, bizEdited),
            allItems.filter { matchesVenueHistoryStatusFilter(it, VenueHistoryStatusFilter.PENDING_ACC) },
        )

        // APPROVED mencakup APPROVED, CREATED, dan edit langsung Admin (bukan PENDING_ACC)
        assertEquals(
            listOf(created, adminEdited, approved),
            allItems.filter { matchesVenueHistoryStatusFilter(it, VenueHistoryStatusFilter.APPROVED) },
        )

        // REJECTED hanya REJECTED
        assertEquals(
            listOf(rejected),
            allItems.filter { matchesVenueHistoryStatusFilter(it, VenueHistoryStatusFilter.REJECTED) },
        )
    }

    @Test
    fun filterVenueHistories_combinesCaseInsensitiveSearchStatusFilterAndNewestOrder() {
        val h1OldApproved = VenueHistoryItem(
            id = "h1",
            venueId = "v1",
            venueName = "BolaKuy Arena",
            sportCategory = "Sepak Bola",
            ownerUid = "biz_1",
            action = VenueHistoryAction.APPROVED,
            actorUid = "admin_1",
            actorName = "Admin Medan",
            note = "Lokasi aktif di peta.",
            createdAtMillis = 1_000L,
        )
        val h2NewAdminEdit = VenueHistoryItem(
            id = "h2",
            venueId = "v1",
            venueName = "BolaKuy Arena",
            sportCategory = "Sepak Bola",
            ownerUid = "biz_1",
            action = VenueHistoryAction.EDITED,
            actorUid = "admin_1",
            actorName = "Admin Medan",
            note = ADMIN_DIRECT_EDIT_HISTORY_NOTE,
            createdAtMillis = 4_000L,
        )
        val h3BizSubmit = VenueHistoryItem(
            id = "h3",
            venueId = "v2",
            venueName = "Medan Shuttle Hall",
            sportCategory = "Badminton",
            ownerUid = "biz_2",
            action = VenueHistoryAction.SUBMITTED,
            actorUid = "biz_2",
            actorName = "Pengelola Shuttle",
            note = "Menunggu tinjauan jadwal baru.",
            createdAtMillis = 3_000L,
        )
        val h4Rejected = VenueHistoryItem(
            id = "h4",
            venueId = "v3",
            venueName = "KuyFit Studio",
            sportCategory = "Gym",
            ownerUid = "biz_3",
            action = VenueHistoryAction.REJECTED,
            actorUid = "admin_2",
            actorName = "Moderator Utama",
            note = "Foto depan buram, mohon ganti.",
            createdAtMillis = 2_000L,
        )

        val histories = listOf(h1OldApproved, h4Rejected, h3BizSubmit, h2NewAdminEdit)

        // Semua terurut terbaru di atas
        assertEquals(
            listOf("h2", "h3", "h4", "h1"),
            filterVenueHistories(histories).map { it.id },
        )

        // Pencarian nama + status APPROVED -> h2 lebih baru daripada h1
        assertEquals(
            listOf("h2", "h1"),
            filterVenueHistories(
                items = histories,
                query = "bolakuy",
                statusFilter = VenueHistoryStatusFilter.APPROVED,
            ).map { it.id },
        )

        // Pencarian kategori + aktor (multi-token case-insensitive) pada PENDING_ACC
        assertEquals(
            listOf("h3"),
            filterVenueHistories(
                items = histories,
                query = "BADMINTON pengelola",
                statusFilter = VenueHistoryStatusFilter.PENDING_ACC,
            ).map { it.id },
        )

        // Pencarian catatan penolakan pada REJECTED
        assertEquals(
            listOf("h4"),
            filterVenueHistories(
                items = histories,
                query = "foto buram moderator",
                statusFilter = VenueHistoryStatusFilter.REJECTED,
            ).map { it.id },
        )

        // Kombinasi tidak cocok -> kosong
        assertTrue(
            filterVenueHistories(
                items = histories,
                query = "bolakuy",
                statusFilter = VenueHistoryStatusFilter.REJECTED,
            ).isEmpty(),
        )
    }

    // -------------------------------------------------------------------------
    // 5. Draft pendingEdit pada Venue Aktif
    // -------------------------------------------------------------------------

    @Test
    fun parseBusinessVenueFromMap_parsesPendingEditAndSafelyHandlesLegacyDocs() {
        val withPendingEdit = parseBusinessVenueFromMap(
            id = "biz_active_edit",
            data = mapOf(
                "name" to "BolaKuy Arena",
                "sportCategory" to "Sepak Bola",
                "description" to "Lapangan sepak bola lama.",
                "latitude" to 3.5605,
                "longitude" to 98.6584,
                "isActive" to true,
                "approvalStatus" to "approved",
                "hasPendingEdit" to true,
                "pendingEditStatus" to "pending",
                "pendingEditRejectionReason" to "",
                "pendingEdit" to mapOf(
                    "name" to "  BolaKuy Arena Baru  ",
                    "sportCategory" to "Futsal",
                    "description" to "Lapangan rumput sintetis baru dengan lampu LED.",
                    "imageUrl" to "https://res.cloudinary.com/demo/image/upload/v2/new.jpg",
                    "latitude" to 3.5610,
                    "longitude" to 98.6590,
                    "address" to "Jl. Dr. Mansyur No. 22",
                    "operatingHours" to "18:00 - 02:00",
                    "submittedAt" to 1_796_000_000_000L,
                ),
            ),
        )
        assertNotNull(withPendingEdit)
        requireNotNull(withPendingEdit)
        assertTrue(withPendingEdit.hasPendingEdit)
        assertEquals(PENDING_EDIT_STATUS_PENDING, withPendingEdit.pendingEditStatus)
        assertTrue(withPendingEdit.isActiveWithPendingEdit)
        assertFalse(withPendingEdit.isActiveWithRejectedEdit)
        assertNotNull(withPendingEdit.pendingEdit)
        assertEquals("BolaKuy Arena Baru", withPendingEdit.pendingEdit?.name)
        assertEquals("Futsal", withPendingEdit.pendingEdit?.sportCategory)
        assertEquals("18:00 - 02:00", withPendingEdit.pendingEdit?.operatingHours)
        assertEquals(1_796_000_000_000L, withPendingEdit.pendingEdit?.submittedAtMillis)

        // Parsing langsung map pendingEdit yang tidak valid -> null
        assertNull(parseBusinessVenuePendingEditFromMap(null))
        assertNull(parseBusinessVenuePendingEditFromMap("invalid"))
        assertNull(parseBusinessVenuePendingEditFromMap(mapOf("name" to "Tanpa Koordinat")))

        // Dokumen lama tanpa field pendingEdit -> aman dengan default false/empty/null
        val legacyDoc = parseBusinessVenueFromMap(
            id = "biz_legacy_no_draft",
            data = mapOf(
                "name" to "GOR Lama",
                "sportCategory" to "Basket",
                "description" to "Lapangan basket tanpa pendingEdit.",
                "latitude" to 3.5646,
                "longitude" to 98.6562,
                "isActive" to true,
                "approvalStatus" to "approved",
            ),
        )
        assertNotNull(legacyDoc)
        requireNotNull(legacyDoc)
        assertFalse(legacyDoc.hasPendingEdit)
        assertEquals("", legacyDoc.pendingEditStatus)
        assertEquals("", legacyDoc.pendingEditRejectionReason)
        assertNull(legacyDoc.pendingEdit)
        assertFalse(legacyDoc.isActiveWithPendingEdit)
        assertFalse(legacyDoc.isActiveWithRejectedEdit)
    }

    @Test
    fun summarizeAndFilterBusinessVenues_includesActiveVenuesWithPendingOrRejectedEdit() {
        val activeClean = SampleBusinessVenues[0].copy(
            id = "active_clean",
            isActive = true,
            approvalStatus = BusinessVenueApprovalStatus.APPROVED,
            hasPendingEdit = false,
            pendingEditStatus = "",
            createdAtMillis = 1_000L,
            updatedAtMillis = 1_000L,
        )
        val activePendingEdit = SampleBusinessVenues[0].copy(
            id = "active_pending_edit",
            isActive = true,
            approvalStatus = BusinessVenueApprovalStatus.APPROVED,
            hasPendingEdit = true,
            pendingEditStatus = PENDING_EDIT_STATUS_PENDING,
            createdAtMillis = 2_000L,
            updatedAtMillis = 2_000L,
            pendingEdit = BusinessVenuePendingEdit(
                name = "BolaKuy Arena V2",
                sportCategory = "Sepak Bola",
                shortDescription = "Deskripsi singkat baru.",
                description = "Deskripsi lengkap baru untuk venue aktif.",
                imageUrl = "https://example.com/v2.jpg",
                latitude = 3.5605,
                longitude = 98.6584,
                operatingHours = "08:00 - 23:00",
                submittedAtMillis = 9_000L,
            ),
        )
        val activeRejectedEdit = SampleBusinessVenues[0].copy(
            id = "active_rejected_edit",
            isActive = true,
            approvalStatus = BusinessVenueApprovalStatus.APPROVED,
            hasPendingEdit = false,
            pendingEditStatus = PENDING_EDIT_STATUS_REJECTED,
            pendingEditRejectionReason = "Foto baru terlalu gelap.",
            createdAtMillis = 3_000L,
            updatedAtMillis = 8_000L,
        )
        val newPending = SampleBusinessVenues[1].copy(
            id = "new_pending",
            isActive = false,
            approvalStatus = BusinessVenueApprovalStatus.PENDING,
            createdAtMillis = 4_000L,
            updatedAtMillis = 7_000L,
        )

        val all = listOf(activeClean, activePendingEdit, activeRejectedEdit, newPending)

        val summary = summarizeBusinessVenues(all)
        assertEquals(3, summary.activeCount)
        assertEquals(2, summary.pendingCount)
        assertEquals(1, summary.rejectedCount)

        val submissions = filterPendingOrRejectedVenues(all)
        assertEquals(
            listOf("active_pending_edit", "active_rejected_edit", "new_pending"),
            submissions.map { it.id },
        )
    }

    @Test
    fun buildSubmitAndCancelPendingEditVenuePayloads_preserveLiveVenueFields() {
        val input = BusinessVenueFormInput(
            name = "  BolaKuy Arena V2  ",
            sportCategory = "sepak bola",
            description = "Lapangan sepak bola rumput baru dan pencahayaan malam lebih terang.",
            address = "Jl. Dr. Mansyur No. 25",
            coordinate = GeoCoordinate(3.5615, 98.6592),
            imageUrl = "https://res.cloudinary.com/demo/image/upload/v2/arena.jpg",
            operatingHours = "18:00 - 02:00",
        )

        val submitPayload = buildSubmitPendingEditVenuePayload(input)
        assertEquals(
            setOf("pendingEdit", "hasPendingEdit", "pendingEditStatus", "pendingEditRejectionReason", "updatedAt"),
            submitPayload.keys,
        )
        assertEquals(true, submitPayload["hasPendingEdit"])
        assertEquals(PENDING_EDIT_STATUS_PENDING, submitPayload["pendingEditStatus"])
        assertEquals(FieldValue.delete(), submitPayload["pendingEditRejectionReason"])
        assertEquals(FieldValue.serverTimestamp(), submitPayload["updatedAt"])
        assertFalse(submitPayload.containsKey("isActive"))
        assertFalse(submitPayload.containsKey("approvalStatus"))
        assertFalse(submitPayload.containsKey("name"))

        @Suppress("UNCHECKED_CAST")
        val draftMap = submitPayload["pendingEdit"] as Map<String, Any>
        assertEquals("BolaKuy Arena V2", draftMap["name"])
        assertEquals("Sepak Bola", draftMap["sportCategory"])
        assertEquals("18:00 - 02:00", draftMap["operatingHours"])
        assertEquals(GeoPoint(3.5615, 98.6592), draftMap["location"])
        assertEquals(FieldValue.serverTimestamp(), draftMap["submittedAt"])

        val cancelPayload = buildCancelPendingEditVenuePayload()
        assertEquals(
            setOf("hasPendingEdit", "pendingEdit", "pendingEditStatus", "pendingEditRejectionReason", "updatedAt"),
            cancelPayload.keys,
        )
        assertEquals(false, cancelPayload["hasPendingEdit"])
        assertEquals(FieldValue.delete(), cancelPayload["pendingEdit"])
        assertEquals(FieldValue.delete(), cancelPayload["pendingEditStatus"])
        assertEquals(FieldValue.delete(), cancelPayload["pendingEditRejectionReason"])
        assertEquals(FieldValue.serverTimestamp(), cancelPayload["updatedAt"])
        assertFalse(cancelPayload.containsKey("isActive"))
        assertFalse(cancelPayload.containsKey("approvalStatus"))
    }

    // -------------------------------------------------------------------------
    // 6. Pengajuan Ubah Nama Bisnis (business_name_requests)
    // -------------------------------------------------------------------------

    @Test
    fun validateBusinessNameChangeInput_validatesRequiredLengthDistinctAndReason() {
        val valid = validateBusinessNameChangeInput(
            currentName = "BolaKuy Sport Club",
            requestedName = "BolaKuy Arena Medan",
            reason = "Rebranding resmi arena.",
        )
        assertTrue(valid.isValid)
        assertNull(valid.firstError)

        val emptyRequested = validateBusinessNameChangeInput(
            currentName = "BolaKuy Sport Club",
            requestedName = "   ",
        )
        assertFalse(emptyRequested.isValid)
        assertNotNull(emptyRequested.requestedNameError)

        val tooLongRequested = validateBusinessNameChangeInput(
            currentName = "BolaKuy Sport Club",
            requestedName = "N".repeat(BUSINESS_NAME_MAX_LENGTH + 1),
        )
        assertFalse(tooLongRequested.isValid)
        assertNotNull(tooLongRequested.requestedNameError)

        val sameCaseInsensitive = validateBusinessNameChangeInput(
            currentName = "BolaKuy Sport Club",
            requestedName = "  bolakuy sport club  ",
        )
        assertFalse(sameCaseInsensitive.isValid)
        assertNotNull(sameCaseInsensitive.requestedNameError)

        val tooLongReason = validateBusinessNameChangeInput(
            currentName = "BolaKuy Sport Club",
            requestedName = "Arena Baru",
            reason = "R".repeat(BUSINESS_NAME_REQUEST_REASON_MAX_LENGTH + 1),
        )
        assertFalse(tooLongReason.isValid)
        assertNull(tooLongReason.requestedNameError)
        assertNotNull(tooLongReason.reasonError)
    }

    @Test
    fun parseAndSortBusinessNameRequests_parsesValidDocsSkipsMalformedAndSortsNewestFirst() {
        val reqOlder = parseBusinessNameRequestFromMap(
            id = "bnr_old",
            data = mapOf(
                "userId" to "uid_1",
                "userDisplayName" to "Budi",
                "currentBusinessName" to "Klub Lama",
                "requestedBusinessName" to "Klub Baru",
                "reason" to "Ganti nama usaha",
                "status" to "pending",
                "createdAt" to 1_000L,
                "updatedAt" to 1_000L,
            ),
        )
        val reqNewer = parseBusinessNameRequestFromMap(
            id = "bnr_new",
            data = mapOf(
                "userId" to "uid_2",
                "userDisplayName" to "Siti",
                "currentBusinessName" to "Shuttle A",
                "requestedBusinessName" to "Shuttle B",
                "status" to "REJECTED",
                "rejectionReason" to "Nama kurang spesifik",
                "reviewedByUid" to "admin_1",
                "reviewedByName" to "Admin Utama",
                "createdAt" to 2_000L,
                "updatedAt" to 5_000L,
            ),
        )

        assertNotNull(reqOlder)
        assertNotNull(reqNewer)
        assertEquals(BusinessNameRequestStatus.PENDING, reqOlder!!.status)
        assertEquals("Ganti nama usaha", reqOlder.reason)
        assertEquals(BusinessNameRequestStatus.REJECTED, reqNewer!!.status)
        assertEquals("Nama kurang spesifik", reqNewer.rejectionReason)
        assertEquals("admin_1", reqNewer.reviewedByUid)

        assertNull(parseBusinessNameRequestFromMap("", mapOf("userId" to "u", "currentBusinessName" to "A", "requestedBusinessName" to "B")))
        assertNull(parseBusinessNameRequestFromMap("id1", mapOf("currentBusinessName" to "A", "requestedBusinessName" to "B")))
        assertNull(parseBusinessNameRequestFromMap("id2", mapOf("userId" to "u", "requestedBusinessName" to "B")))
        assertNull(parseBusinessNameRequestFromMap("id3", mapOf("userId" to "u", "currentBusinessName" to "A")))

        val sorted = sortBusinessNameRequestsNewestFirst(listOf(reqOlder, reqNewer))
        assertEquals(listOf("bnr_new", "bnr_old"), sorted.map { it.id })
    }

    @Test
    fun buildBusinessNameRequestPayloads_createApproveAndRejectMatchFirestoreSchema() {
        val createWithReason = buildCreateBusinessNameRequestPayload(
            userId = "uid_biz_1",
            userDisplayName = "Budi Santoso",
            currentBusinessName = "  BolaKuy Sport Club  ",
            requestedBusinessName = "  BolaKuy Arena Medan  ",
            reason = "  Rebranding arena resmi  ",
        )
        assertEquals("uid_biz_1", createWithReason["userId"])
        assertEquals("Budi Santoso", createWithReason["userDisplayName"])
        assertEquals("BolaKuy Sport Club", createWithReason["currentBusinessName"])
        assertEquals("BolaKuy Arena Medan", createWithReason["requestedBusinessName"])
        assertEquals("Rebranding arena resmi", createWithReason["reason"])
        assertEquals(BusinessNameRequestStatus.PENDING.firestoreValue, createWithReason["status"])
        assertEquals(FieldValue.serverTimestamp(), createWithReason["createdAt"])
        assertEquals(FieldValue.serverTimestamp(), createWithReason["updatedAt"])

        val createNoReason = buildCreateBusinessNameRequestPayload(
            userId = "uid_biz_1",
            userDisplayName = "   ",
            currentBusinessName = "Klub A",
            requestedBusinessName = "Klub B",
            reason = "   ",
        )
        assertFalse(createNoReason.containsKey("reason"))
        assertFalse(createNoReason.containsKey("userDisplayName"))

        val approve = buildApproveBusinessNameRequestPayload(
            adminUid = "admin_1",
            adminName = "   ",
        )
        assertEquals(BusinessNameRequestStatus.APPROVED.firestoreValue, approve["status"])
        assertEquals("admin_1", approve["reviewedByUid"])
        assertEquals("Admin", approve["reviewedByName"])
        assertEquals(FieldValue.delete(), approve["rejectionReason"])
        assertEquals(FieldValue.serverTimestamp(), approve["updatedAt"])

        val reject = buildRejectBusinessNameRequestPayload(
            adminUid = "admin_1",
            adminName = "Moderator",
            rejectionReason = "  Nama tidak sesuai kebijakan  ",
        )
        assertEquals(BusinessNameRequestStatus.REJECTED.firestoreValue, reject["status"])
        assertEquals("admin_1", reject["reviewedByUid"])
        assertEquals("Moderator", reject["reviewedByName"])
        assertEquals("Nama tidak sesuai kebijakan", reject["rejectionReason"])
        assertEquals(FieldValue.serverTimestamp(), reject["updatedAt"])
    }

    // -------------------------------------------------------------------------
    // 7. Konflik Transaksi Concurrency (VenueTransactionConflictException)
    // -------------------------------------------------------------------------

    @Test
    fun extractTransactionConflictMessage_extractsDirectWrappedAndIgnoresOtherErrors() {
        val direct = VenueTransactionConflictException("  Lokasi ini sudah diklaim oleh akun bisnis lain.  ")
        assertEquals(
            "Lokasi ini sudah diklaim oleh akun bisnis lain.",
            extractTransactionConflictMessage(direct),
        )

        val wrapped = RuntimeException(
            "Firestore transaction failed",
            IllegalStateException("Inner", VenueTransactionConflictException("Pengajuan ini sudah diproses oleh Admin lain.")),
        )
        assertEquals(
            "Pengajuan ini sudah diproses oleh Admin lain.",
            extractTransactionConflictMessage(wrapped),
        )

        assertNull(extractTransactionConflictMessage(IllegalArgumentException("Error biasa")))
        assertNull(extractTransactionConflictMessage(RuntimeException("Bukan konflik")))
        assertNull(extractTransactionConflictMessage(VenueTransactionConflictException("   ")))
        assertNull(extractTransactionConflictMessage(null))
    }

    // -------------------------------------------------------------------------
    // 8. History Aksi CLAIMED & Filter/Badge
    // -------------------------------------------------------------------------

    @Test
    fun venueHistoryClaimedAction_parsesFiltersAndRendersGreenBadgeStyle() {
        val parsed = parseVenueHistoryFromMap(
            id = "hist_claim_1",
            data = mapOf(
                "venueId" to "venue_gor_cikal",
                "venueName" to "GOR Cikal USU",
                "sportCategory" to "Basket",
                "ownerUid" to "biz_uid_1",
                "action" to "CLAIMED",
                "actorUid" to "admin_uid_1",
                "actorName" to "Admin OlahragaKuy",
                "note" to "Klaim lokasi oleh Cikal Sport Management disetujui Admin.",
                "createdAt" to 1_795_300_000_000L,
            ),
        )
        assertNotNull(parsed)
        requireNotNull(parsed)
        assertEquals(VenueHistoryAction.CLAIMED, parsed.action)
        assertEquals(VenueHistoryAction.CLAIMED, VenueHistoryAction.fromFirestoreValue("claimed"))

        assertTrue(matchesVenueHistoryStatusFilter(parsed, VenueHistoryStatusFilter.ALL))
        assertTrue(matchesVenueHistoryStatusFilter(parsed, VenueHistoryStatusFilter.APPROVED))
        assertFalse(matchesVenueHistoryStatusFilter(parsed, VenueHistoryStatusFilter.PENDING_ACC))
        assertFalse(matchesVenueHistoryStatusFilter(parsed, VenueHistoryStatusFilter.REJECTED))

        val actionBadge = historyBadgeStyleFor(VenueHistoryAction.CLAIMED)
        val itemBadge = historyBadgeStyleFor(parsed)
        val approvedBadge = historyBadgeStyleFor(VenueHistoryAction.APPROVED)
        assertEquals("Lokasi Diklaim Bisnis", actionBadge.label)
        assertEquals("Lokasi Diklaim Bisnis", itemBadge.label)
        assertEquals(approvedBadge.color, actionBadge.color)
        assertEquals(approvedBadge.color, itemBadge.color)
    }

    // -------------------------------------------------------------------------
    // 9. Klaim Lokasi Unclaimed -> Business (venue_claim_requests)
    // -------------------------------------------------------------------------

    @Test
    fun validateVenueClaimInput_enforcesProofNoteLengthAndOptionalValidImageUrl() {
        val validWithoutPhoto = validateVenueClaimInput(
            proofNote = "Saya pengelola resmi GOR Cikal USU. WA: 0812-3456-7890.",
            proofImageUrl = "",
        )
        assertTrue(validWithoutPhoto.isValid)
        assertNull(validWithoutPhoto.firstError)

        val validWithPhoto = validateVenueClaimInput(
            proofNote = "1234567890",
            proofImageUrl = "https://res.cloudinary.com/demo/image/upload/v1/plang.jpg",
        )
        assertTrue(validWithPhoto.isValid)
        assertNull(validWithPhoto.firstError)

        val blankNote = validateVenueClaimInput(proofNote = "   ")
        assertFalse(blankNote.isValid)
        assertNotNull(blankNote.proofNoteError)

        val shortNote = validateVenueClaimInput(proofNote = "123456789")
        assertFalse(shortNote.isValid)
        assertNotNull(shortNote.proofNoteError)

        val tooLongNote = validateVenueClaimInput(proofNote = "A".repeat(VENUE_CLAIM_PROOF_MAX_LENGTH + 1))
        assertFalse(tooLongNote.isValid)
        assertNotNull(tooLongNote.proofNoteError)

        val invalidUrl = validateVenueClaimInput(
            proofNote = "Catatan verifikasi valid dengan nomor WA 08123456789.",
            proofImageUrl = "ftp://invalid-url",
        )
        assertFalse(invalidUrl.isValid)
        assertNull(invalidUrl.proofNoteError)
        assertNotNull(invalidUrl.proofImageUrlError)

        val tooLongUrl = validateVenueClaimInput(
            proofNote = "Catatan verifikasi valid dengan nomor WA 08123456789.",
            proofImageUrl = "https://example.com/" + "a".repeat(VENUE_CLAIM_PROOF_IMAGE_URL_MAX_LENGTH),
        )
        assertFalse(tooLongUrl.isValid)
        assertNull(tooLongUrl.proofNoteError)
        assertNotNull(tooLongUrl.proofImageUrlError)
    }

    @Test
    fun parseSortAndCountVenueClaimRequests_handlesValidMalformedOrderAndPendingOnlyCount() {
        val pendingClaim = parseVenueClaimRequestFromMap(
            id = "claim_pending",
            data = mapOf(
                "venueId" to "venue_1",
                "venueName" to "GOR Cikal USU",
                "sportCategory" to "Basket",
                "claimantUid" to "biz_1",
                "claimantName" to "Budi",
                "claimantBusinessName" to "Cikal Sport",
                "proofNote" to "Pengelola resmi GOR Cikal USU. WA 081234567890.",
                "proofImageUrl" to "https://example.com/plang.jpg",
                "status" to "pending",
                "createdAt" to 2_000L,
                "updatedAt" to 2_000L,
            ),
        )
        val rejectedClaim = parseVenueClaimRequestFromMap(
            id = "claim_rejected",
            data = mapOf(
                "venueId" to "venue_2",
                "venueName" to "Stadion Mini USU",
                "sportCategory" to "Lari",
                "claimantUid" to "biz_1",
                "claimantName" to "Budi",
                "claimantBusinessName" to "Cikal Sport",
                "proofNote" to "Pengelola lintasan atletik. WA 081234567890.",
                "status" to "REJECTED",
                "rejectionReason" to "Bukti belum lengkap",
                "reviewedByUid" to "admin_1",
                "reviewedByName" to "Admin Utama",
                "createdAt" to 1_000L,
                "updatedAt" to 5_000L,
            ),
        )
        val approvedClaim = parseVenueClaimRequestFromMap(
            id = "claim_approved",
            data = mapOf(
                "venueId" to "venue_3",
                "venueName" to "BolaKuy",
                "claimantUid" to "biz_1",
                "status" to "APPROVED",
                "createdAt" to 3_000L,
            ),
        )
        val cancelledClaim = parseVenueClaimRequestFromMap(
            id = "claim_cancelled",
            data = mapOf(
                "venueId" to "venue_4",
                "venueName" to "Shuttle Hall",
                "claimantUid" to "biz_1",
                "status" to "CANCELLED",
                "createdAt" to 4_000L,
            ),
        )

        assertNotNull(pendingClaim)
        assertNotNull(rejectedClaim)
        assertNotNull(approvedClaim)
        assertNotNull(cancelledClaim)

        assertEquals(VenueClaimRequestStatus.PENDING, pendingClaim!!.status)
        assertEquals("https://example.com/plang.jpg", pendingClaim.proofImageUrl)
        assertEquals(VenueClaimRequestStatus.REJECTED, rejectedClaim!!.status)
        assertEquals("Bukti belum lengkap", rejectedClaim.rejectionReason)
        assertEquals("admin_1", rejectedClaim.reviewedByUid)
        assertEquals(VenueClaimRequestStatus.APPROVED, approvedClaim!!.status)
        assertEquals(3_000L, approvedClaim.updatedAtMillis)
        assertEquals(VenueClaimRequestStatus.CANCELLED, cancelledClaim!!.status)

        // Dokumen cacat / field wajib kosong -> null
        assertNull(parseVenueClaimRequestFromMap("", mapOf("venueId" to "v", "venueName" to "N", "claimantUid" to "u")))
        assertNull(parseVenueClaimRequestFromMap("c1", mapOf("venueName" to "N", "claimantUid" to "u")))
        assertNull(parseVenueClaimRequestFromMap("c2", mapOf("venueId" to "v", "claimantUid" to "u")))
        assertNull(parseVenueClaimRequestFromMap("c3", mapOf("venueId" to "v", "venueName" to "N")))

        val allClaims = listOf(pendingClaim, rejectedClaim, approvedClaim, cancelledClaim)
        assertEquals(1, countPendingVenueClaims(allClaims))
        assertEquals(
            listOf("claim_rejected", "claim_cancelled", "claim_approved", "claim_pending"),
            sortVenueClaimRequestsNewestFirst(allClaims).map { it.id },
        )
    }

    @Test
    fun buildVenueClaimPayloads_createCancelApproveAndRejectMatchFirestoreRules() {
        val createWithPhoto = buildCreateVenueClaimPayload(
            venueId = "  venue_gor_cikal  ",
            venueName = "  GOR Cikal USU  ",
            sportCategory = "  Basket  ",
            claimantUid = "  biz_uid_1  ",
            claimantName = "  Budi Pengelola  ",
            claimantBusinessName = "  Cikal Sport Management  ",
            proofNote = "  Pengelola resmi GOR Cikal USU, WA: 0812-3456-7890.  ",
            proofImageUrl = "  https://res.cloudinary.com/demo/image/upload/v1/bukti.jpg  ",
        )
        assertEquals("venue_gor_cikal", createWithPhoto["venueId"])
        assertEquals("GOR Cikal USU", createWithPhoto["venueName"])
        assertEquals("Basket", createWithPhoto["sportCategory"])
        assertEquals("biz_uid_1", createWithPhoto["claimantUid"])
        assertEquals("Budi Pengelola", createWithPhoto["claimantName"])
        assertEquals("Cikal Sport Management", createWithPhoto["claimantBusinessName"])
        assertEquals("Pengelola resmi GOR Cikal USU, WA: 0812-3456-7890.", createWithPhoto["proofNote"])
        assertEquals("https://res.cloudinary.com/demo/image/upload/v1/bukti.jpg", createWithPhoto["proofImageUrl"])
        assertEquals(VenueClaimRequestStatus.PENDING.firestoreValue, createWithPhoto["status"])
        assertEquals(FieldValue.serverTimestamp(), createWithPhoto["createdAt"])
        assertEquals(FieldValue.serverTimestamp(), createWithPhoto["updatedAt"])
        assertFalse(createWithPhoto.containsKey("reviewedByUid"))
        assertFalse(createWithPhoto.containsKey("reviewedByName"))
        assertFalse(createWithPhoto.containsKey("rejectionReason"))

        val createWithoutPhoto = buildCreateVenueClaimPayload(
            venueId = "venue_2",
            venueName = "Stadion Mini",
            sportCategory = "Lari",
            claimantUid = "biz_uid_2",
            claimantName = "Siti",
            claimantBusinessName = "   ",
            proofNote = "Pengelola resmi stadion mini, WA: 0813-0000-1111.",
        )
        assertEquals("Siti", createWithoutPhoto["claimantBusinessName"])
        assertEquals("", createWithoutPhoto["proofImageUrl"])
        assertEquals(VenueClaimRequestStatus.PENDING.firestoreValue, createWithoutPhoto["status"])
        assertFalse(createWithoutPhoto.containsKey("reviewedByUid"))
        assertFalse(createWithoutPhoto.containsKey("reviewedByName"))
        assertFalse(createWithoutPhoto.containsKey("rejectionReason"))

        val cancel = buildCancelVenueClaimPayload()
        assertEquals(setOf("status", "updatedAt"), cancel.keys)
        assertEquals(VenueClaimRequestStatus.CANCELLED.firestoreValue, cancel["status"])
        assertEquals(FieldValue.serverTimestamp(), cancel["updatedAt"])

        val approve = buildApproveVenueClaimPayload(
            adminUid = "  admin_1  ",
            adminName = "   ",
        )
        assertEquals(VenueClaimRequestStatus.APPROVED.firestoreValue, approve["status"])
        assertEquals("admin_1", approve["reviewedByUid"])
        assertEquals("Admin", approve["reviewedByName"])
        assertEquals(FieldValue.delete(), approve["rejectionReason"])
        assertFalse(approve["rejectionReason"] is String)
        assertEquals(FieldValue.serverTimestamp(), approve["updatedAt"])

        val reject = buildRejectVenueClaimPayload(
            adminUid = "  admin_2  ",
            adminName = "  Moderator Utama  ",
            rejectionReason = "  Mohon lampirkan foto plang yang jelas.  ",
        )
        assertEquals(VenueClaimRequestStatus.REJECTED.firestoreValue, reject["status"])
        assertEquals("admin_2", reject["reviewedByUid"])
        assertEquals("Moderator Utama", reject["reviewedByName"])
        assertEquals("Mohon lampirkan foto plang yang jelas.", reject["rejectionReason"])
        assertEquals(FieldValue.serverTimestamp(), reject["updatedAt"])
    }

    // -------------------------------------------------------------------------
    // Fase 3.6: Filter & Perhitungan Status AdminBusinessNameModerationScreen
    // -------------------------------------------------------------------------

    @Test
    fun filterBusinessNameRequests_filtersByStatusCountsAndCaseInsensitiveQuery() {
        val sample = listOf(
            BusinessNameChangeRequest(
                id = "req_pending_1",
                userId = "u1",
                userDisplayName = "Budi Santoso",
                currentBusinessName = "BolaKuy Sport Club",
                requestedBusinessName = "BolaKuy Arena Medan",
                reason = "Rebranding resmi",
                status = BusinessNameRequestStatus.PENDING,
            ),
            BusinessNameChangeRequest(
                id = "req_pending_2",
                userId = "u2",
                userDisplayName = "Siti Rahmawati",
                currentBusinessName = "Shuttle Hall USU",
                requestedBusinessName = "Medan Shuttle Center",
                reason = "",
                status = BusinessNameRequestStatus.PENDING,
            ),
            BusinessNameChangeRequest(
                id = "req_approved_1",
                userId = "u3",
                userDisplayName = "Andi Pratama",
                currentBusinessName = "FitZone Studio",
                requestedBusinessName = "FitZone Wellness Hub",
                reason = "Penyesuaian nama usaha",
                status = BusinessNameRequestStatus.APPROVED,
                reviewedByName = "Admin Utama",
            ),
            BusinessNameChangeRequest(
                id = "req_rejected_1",
                userId = "u4",
                userDisplayName = "Rina Wijaya",
                currentBusinessName = "Court 88",
                requestedBusinessName = "Promo Gratis 100%",
                reason = "Promosi",
                rejectionReason = "Mengandung kalimat promosi",
                status = BusinessNameRequestStatus.REJECTED,
                reviewedByName = "Admin Kedua",
            ),
        )

        val counts = countBusinessNameRequestsByStatus(sample)
        assertEquals(4, counts.all)
        assertEquals(2, counts.pending)
        assertEquals(1, counts.approved)
        assertEquals(1, counts.rejected)
        assertEquals(4, counts.forFilter(BusinessNameFilterStatus.ALL))
        assertEquals(2, counts.forFilter(BusinessNameFilterStatus.PENDING))
        assertEquals(1, counts.forFilter(BusinessNameFilterStatus.APPROVED))
        assertEquals(1, counts.forFilter(BusinessNameFilterStatus.REJECTED))

        // Default statusFilter harus PENDING
        val defaultPending = filterBusinessNameRequests(sample)
        assertEquals(listOf("req_pending_1", "req_pending_2"), defaultPending.map { it.id })

        // Filter ALL / APPROVED / REJECTED
        assertEquals(4, filterBusinessNameRequests(sample, BusinessNameFilterStatus.ALL).size)
        assertEquals(
            listOf("req_approved_1"),
            filterBusinessNameRequests(sample, BusinessNameFilterStatus.APPROVED).map { it.id },
        )
        assertEquals(
            listOf("req_rejected_1"),
            filterBusinessNameRequests(sample, BusinessNameFilterStatus.REJECTED).map { it.id },
        )

        // Pencarian case-insensitive: nama lama, nama baru, pemohon, alasan/catatan
        assertEquals(
            listOf("req_pending_1"),
            filterBusinessNameRequests(sample, BusinessNameFilterStatus.PENDING, "  sport club ").map { it.id },
        )
        assertEquals(
            listOf("req_pending_2"),
            filterBusinessNameRequests(sample, BusinessNameFilterStatus.PENDING, "SHUTTLE CENTER").map { it.id },
        )
        assertEquals(
            listOf("req_approved_1"),
            filterBusinessNameRequests(sample, BusinessNameFilterStatus.ALL, "andi pratama").map { it.id },
        )
        assertEquals(
            listOf("req_rejected_1"),
            filterBusinessNameRequests(sample, BusinessNameFilterStatus.ALL, "kalimat promosi").map { it.id },
        )

        // Whitespace query mengembalikan semua item pada status aktif
        assertEquals(
            listOf("req_pending_1", "req_pending_2"),
            filterBusinessNameRequests(sample, BusinessNameFilterStatus.PENDING, "   ").map { it.id },
        )

        // Query tanpa kecocokan mengembalikan list kosong
        assertTrue(
            filterBusinessNameRequests(sample, BusinessNameFilterStatus.ALL, "tidak-ada-xyz").isEmpty(),
        )

        // Label filter dwibahasa ID <-> EN
        val idStrings = AppStringsProvider.get(AppLanguage.ID)
        val enStrings = AppStringsProvider.get(AppLanguage.EN)
        BusinessNameFilterStatus.entries.forEach { filter ->
            val idLabel = filter.localizedLabel(idStrings)
            val enLabel = filter.localizedLabel(enStrings)
            assertTrue(idLabel.isNotBlank())
            assertTrue(enLabel.isNotBlank())
            assertNotEquals(idLabel, enLabel)
        }
    }
}
