package com.example.olahragakuy.pages.venuefinder

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.GeoPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VenueAdminLogicTest {

    @Test
    fun validateAdminVenueForm_acceptsCompleteValidInput() {
        val result = validateAdminVenueForm(
            name = "BolaKuy Arena",
            sportCategory = "Sepak Bola",
            description = "Lapangan sepak bola rumput rapi untuk komunitas pemula.",
            coordinate = GeoCoordinate(3.5605, 98.6584),
        )

        assertTrue(result.isValid)
        assertNull(result.firstError)
    }

    @Test
    fun validateAdminVenueForm_rejectsBlankRequiredFieldsAndMissingCoordinate() {
        val result = validateAdminVenueForm(
            name = "   ",
            sportCategory = "",
            description = "",
            coordinate = null,
        )

        assertFalse(result.isValid)
        assertNotNull(result.nameError)
        assertNotNull(result.categoryError)
        assertNotNull(result.descriptionError)
        assertNotNull(result.coordinateError)
    }

    @Test
    fun validateAdminVenueForm_rejectsOutOfRangeOrInfiniteCoordinates() {
        val outOfRange = validateAdminVenueForm(
            name = "GOR Medan",
            sportCategory = "Basket",
            description = "Lapangan basket indoor.",
            coordinate = GeoCoordinate(95.0, 98.65),
        )
        assertFalse(outOfRange.isValid)
        assertNotNull(outOfRange.coordinateError)

        val infinite = validateAdminVenueForm(
            name = "GOR Medan",
            sportCategory = "Basket",
            description = "Lapangan basket indoor.",
            coordinate = GeoCoordinate(Double.NaN, 98.65),
        )
        assertFalse(infinite.isValid)
        assertNotNull(infinite.coordinateError)
    }

    @Test
    fun validateAdminVenueForm_enforcesMaximumLengthLimits() {
        val result = validateAdminVenueForm(
            name = "A".repeat(ADMIN_VENUE_NAME_MAX_LENGTH + 1),
            sportCategory = "B".repeat(ADMIN_VENUE_CATEGORY_MAX_LENGTH + 1),
            description = "C".repeat(ADMIN_VENUE_DESCRIPTION_MAX_LENGTH + 1),
            coordinate = DefaultUsuCoordinate,
        )

        assertFalse(result.isValid)
        assertNotNull(result.nameError)
        assertNotNull(result.categoryError)
        assertNotNull(result.descriptionError)
    }

    @Test
    fun parseVenueLocationRequestFromMap_parsesCanonicalDocument() {
        val parsed = parseVenueLocationRequestFromMap(
            id = "req_1",
            data = mapOf(
                "name" to "BolaKuy",
                "sportCategory" to "Sepak Bola",
                "description" to "Ruang berkumpulnya pemain sepak bola dan futsal di Medan.",
                "imageUrl" to "https://example.com/bolakuy.jpg",
                "latitude" to 3.5605,
                "longitude" to 98.6584,
                "address" to "Jl. Dr. Mansyur, Medan",
                "requestedByUid" to "biz_uid_1",
                "requestedByName" to "Admin BolaKuy",
                "status" to "PENDING",
                "createdAt" to 1_795_900_000_000L,
            ),
        )

        assertNotNull(parsed)
        assertEquals("req_1", parsed!!.id)
        assertEquals("BolaKuy", parsed.name)
        assertEquals("Sepak Bola", parsed.sportCategory)
        assertEquals("Admin BolaKuy", parsed.requestedByName)
        assertEquals("biz_uid_1", parsed.requestedByUid)
        assertEquals(VENUE_REQUEST_STATUS_PENDING, parsed.status)
        assertEquals(3.5605, parsed.latitude, 0.0001)
        assertEquals(98.6584, parsed.longitude, 0.0001)
    }

    @Test
    fun parseVenueLocationRequestFromMap_supportsGeoPointAndAliasKeys() {
        val parsed = parseVenueLocationRequestFromMap(
            id = "req_geopoint",
            data = mapOf(
                "title" to "Shuttle Hall",
                "category" to "Badminton",
                "desc" to "Lapangan bulu tangkis indoor.",
                "photoUrl" to "https://example.com/shuttle.jpg",
                "location" to GeoPoint(3.5712, 98.6621),
                "businessUid" to "biz_2",
                "businessName" to "Owner Shuttle",
            ),
        )

        assertNotNull(parsed)
        assertEquals("Shuttle Hall", parsed!!.name)
        assertEquals("Badminton", parsed.sportCategory)
        assertEquals("Owner Shuttle", parsed.requestedByName)
        assertEquals(VENUE_REQUEST_STATUS_PENDING, parsed.status)
        assertEquals(3.5712, parsed.latitude, 0.0001)
        assertEquals(98.6621, parsed.longitude, 0.0001)
    }

    @Test
    fun parseVenueLocationRequestFromMap_returnsNullForInvalidInput() {
        assertNull(parseVenueLocationRequestFromMap("", mapOf("name" to "X", "latitude" to 3.5, "longitude" to 98.6)))
        assertNull(parseVenueLocationRequestFromMap("req_2", mapOf("latitude" to 3.5, "longitude" to 98.6)))
        assertNull(parseVenueLocationRequestFromMap("req_3", mapOf("name" to "Tanpa Koordinat")))
        assertNull(
            parseVenueLocationRequestFromMap(
                "req_4",
                mapOf("name" to "Invalid Coord", "latitude" to 120.0, "longitude" to 98.6),
            ),
        )
    }

    @Test
    fun filterPendingVenueRequests_keepsOnlyPendingAndSortsNewestFirst() {
        val olderPending = SampleVenueLocationRequests[1].copy(
            id = "req_old",
            status = VENUE_REQUEST_STATUS_PENDING,
            createdAtMillis = 1_000L,
        )
        val newerPending = SampleVenueLocationRequests[0].copy(
            id = "req_new",
            status = "pending",
            createdAtMillis = 5_000L,
        )
        val approved = SampleVenueLocationRequests[2].copy(
            id = "req_approved",
            status = VENUE_REQUEST_STATUS_APPROVED,
            createdAtMillis = 9_000L,
        )
        val rejected = SampleVenueLocationRequests[2].copy(
            id = "req_rejected",
            status = VENUE_REQUEST_STATUS_REJECTED,
            createdAtMillis = 8_000L,
        )

        val result = filterPendingVenueRequests(listOf(olderPending, approved, newerPending, rejected))

        assertEquals(listOf("req_new", "req_old"), result.map { it.id })
    }

    @Test
    fun buildNewVenuePayload_roundTripsThroughParseVenueFromMap() {
        val payload = buildNewVenuePayload(
            name = "  GOR Cikal USU  ",
            sportCategory = "Basket",
            description = "Lapangan basket terbuka di kawasan kampus USU.",
            imageUrl = "https://example.com/gor.jpg",
            coordinate = GeoCoordinate(3.5646, 98.6562),
            createdByUid = "admin_uid_1",
            address = "Jl. Universitas, Medan",
            sourceRequestId = "req_123",
            requestedByUid = "biz_uid_9",
            requestedByName = "Pengelola GOR Cikal",
        )

        assertEquals(true, payload["isActive"])
        assertEquals("admin_uid_1", payload["createdBy"])
        assertEquals("req_123", payload["sourceRequestId"])
        assertEquals("biz_uid_9", payload["requestedByUid"])
        assertEquals("Pengelola GOR Cikal", payload["requestedByName"])
        assertEquals(FieldValue.serverTimestamp(), payload["createdAt"])

        val parsedVenue = parseVenueFromMap("venue_new_1", payload)
        assertNotNull(parsedVenue)
        assertEquals("GOR Cikal USU", parsedVenue!!.name)
        assertEquals("Basket", parsedVenue.sportCategory)
        assertTrue(parsedVenue.isActive)
        assertEquals(3.5646, parsedVenue.latitude, 0.0001)
        assertEquals(98.6562, parsedVenue.longitude, 0.0001)
        assertTrue(matchesSportFilter(parsedVenue, VenueSportFilter.BASKETBALL))
    }

    @Test
    fun buildApproveAndRejectRequestUpdates_containExpectedReviewMetadata() {
        val approve = buildApproveVenueRequestUpdate(
            adminUid = "admin_1",
            adminName = "Admin Utama",
            approvedVenueId = "venue_abc",
        )
        assertEquals(VENUE_REQUEST_STATUS_APPROVED, approve["status"])
        assertEquals("admin_1", approve["reviewedByUid"])
        assertEquals("Admin Utama", approve["reviewedByName"])
        assertEquals("venue_abc", approve["approvedVenueId"])
        assertEquals(FieldValue.serverTimestamp(), approve["reviewedAt"])

        val reject = buildRejectVenueRequestUpdate(
            adminUid = "admin_1",
            adminName = "  ",
            reason = "Lokasi tidak valid",
        )
        assertEquals(VENUE_REQUEST_STATUS_REJECTED, reject["status"])
        assertEquals("admin_1", reject["reviewedByUid"])
        assertEquals("Admin", reject["reviewedByName"])
        assertEquals("Lokasi tidak valid", reject["rejectionReason"])
        assertEquals(FieldValue.serverTimestamp(), reject["reviewedAt"])
    }

    @Test
    fun parseVenueLocationRequestFromMap_parsesOperatingHoursAndLegacyEmptyFallback() {
        val withHours = parseVenueLocationRequestFromMap(
            id = "req_hours",
            data = mapOf(
                "name" to "BolaKuy Arena",
                "sportCategory" to "Sepak Bola",
                "description" to "Lapangan sepak bola ramah pemula.",
                "latitude" to 3.5605,
                "longitude" to 98.6584,
                "operatingHours" to "  08:00   -  23:00 ",
            ),
        )
        assertNotNull(withHours)
        assertEquals("08:00 - 23:00", withHours!!.operatingHours)

        val legacyWithoutHours = parseVenueLocationRequestFromMap(
            id = "req_legacy",
            data = mapOf(
                "name" to "GOR Lama",
                "sportCategory" to "Basket",
                "description" to "Lapangan basket lama.",
                "latitude" to 3.5646,
                "longitude" to 98.6562,
            ),
        )
        assertNotNull(legacyWithoutHours)
        assertEquals("", legacyWithoutHours!!.operatingHours)
    }

    @Test
    fun validateAdminVenueForm_rejectsDescriptionOver50WordsOr300Chars() {
        val exactly50Words = List(ADMIN_VENUE_DESCRIPTION_MAX_WORDS) { "kata" }.joinToString(" ")
        val valid = validateAdminVenueForm(
            name = "GOR Cikal USU",
            sportCategory = "Basket",
            description = exactly50Words,
            coordinate = DefaultUsuCoordinate,
            operatingHours = "06:00 - 22:00",
        )
        assertTrue(valid.isValid)
        assertNull(valid.descriptionError)
        assertNull(valid.operatingHoursError)

        val over50Words = List(ADMIN_VENUE_DESCRIPTION_MAX_WORDS + 1) { "a" }.joinToString(" ")
        assertTrue(over50Words.length <= ADMIN_VENUE_DESCRIPTION_MAX_LENGTH)
        val invalidWords = validateAdminVenueForm(
            name = "GOR Cikal USU",
            sportCategory = "Basket",
            description = over50Words,
            coordinate = DefaultUsuCoordinate,
        )
        assertFalse(invalidWords.isValid)
        assertNotNull(invalidWords.descriptionError)

        val over300Chars = List(10) { "x".repeat(30) }.joinToString(" ")
        assertTrue(over300Chars.length > ADMIN_VENUE_DESCRIPTION_MAX_LENGTH)
        val invalidChars = validateAdminVenueForm(
            name = "GOR Cikal USU",
            sportCategory = "Basket",
            description = over300Chars,
            coordinate = DefaultUsuCoordinate,
        )
        assertFalse(invalidChars.isValid)
        assertNotNull(invalidChars.descriptionError)

        val invalidOperatingHours = validateAdminVenueForm(
            name = "GOR Cikal USU",
            sportCategory = "Basket",
            description = "Lapangan basket terbuka di kawasan USU.",
            coordinate = DefaultUsuCoordinate,
            operatingHours = "   ",
        )
        assertFalse(invalidOperatingHours.isValid)
        assertNotNull(invalidOperatingHours.operatingHoursError)
    }

    @Test
    fun buildAdminDirectCreateVenuePayload_setsUnclaimedApprovedActiveAndNormalizedHours() {
        val payload = buildAdminDirectCreateVenuePayload(
            name = "  Stadion Mini USU  ",
            sportCategory = "Jogging",
            description = "Trek lari dan lapangan terbuka ramah pemula di kawasan USU.",
            operatingHours = "  05:30   -  21:00  WIB ",
            imageUrl = "https://example.com/stadion.jpg",
            coordinate = GeoCoordinate(3.5594, 98.6542),
            adminUid = "admin_uid_1",
            adminName = "Admin OlahragaKuy",
            address = "Jl. Almamater, Padang Bulan",
        )

        assertEquals("approved", payload["approvalStatus"])
        assertEquals(true, payload["isActive"])
        assertEquals("05:30 - 21:00 WIB", payload["operatingHours"])
        assertEquals("", payload["createdBy"])
        assertEquals("", payload["ownerName"])
        assertEquals("admin_uid_1", payload["reviewedByUid"])
        assertEquals("Admin OlahragaKuy", payload["reviewedByName"])
        assertEquals(FieldValue.serverTimestamp(), payload["createdAt"])
        assertEquals(FieldValue.serverTimestamp(), payload["approvedAt"])
        assertEquals(FieldValue.serverTimestamp(), payload["updatedAt"])

        val parsed = parseVenueFromMap("venue_admin_new", payload)
        assertNotNull(parsed)
        assertEquals("Stadion Mini USU", parsed!!.name)
        assertEquals("05:30 - 21:00 WIB", parsed.operatingHours)
        assertEquals("", parsed.createdBy)
        assertTrue(parsed.isActive)
    }

    @Test
    fun buildAdminDirectEditVenuePayload_keepsApprovedActiveUpdatesHoursAndDeletesRejectionReason() {
        val payload = buildAdminDirectEditVenuePayload(
            name = "BolaKuy Arena Update",
            sportCategory = "Sepak Bola",
            description = "Lapangan sepak bola dengan rumput baru dan lampu malam terang.",
            operatingHours = "  07:00   -  23:00 ",
            imageUrl = "https://example.com/bolakuy_new.jpg",
            coordinate = GeoCoordinate(3.5605, 98.6584),
            adminUid = "admin_uid_2",
            adminName = "Admin Utama",
            address = "Jl. Dr. Mansyur No. 18, Medan",
        )

        assertEquals("approved", payload["approvalStatus"])
        assertEquals(true, payload["isActive"])
        assertEquals("07:00 - 23:00", payload["operatingHours"])
        assertEquals("admin_uid_2", payload["reviewedByUid"])
        assertEquals("Admin Utama", payload["reviewedByName"])
        assertEquals(FieldValue.serverTimestamp(), payload["updatedAt"])
        assertEquals(FieldValue.delete(), payload["rejectionReason"])
        assertFalse("createdBy must not be overwritten on direct edit", payload.containsKey("createdBy"))
    }

    @Test
    fun buildAdminApprovePendingEditVenuePayload_appliesProposedFieldsAndClearsDraft() {
        val payload = buildAdminApprovePendingEditVenuePayload(
            name = "  BolaKuy Arena Renovasi  ",
            sportCategory = "Futsal",
            description = "Lapangan futsal indoor baru dengan fasilitas kamar ganti bersih.",
            operatingHours = "  18:00   -  02:00 ",
            imageUrl = "https://example.com/bolakuy_v2.jpg",
            coordinate = GeoCoordinate(3.5612, 98.6591),
            adminUid = "admin_uid_4",
            adminName = "Admin Moderasi",
            address = "Jl. Dr. Mansyur No. 25, Medan",
        )

        assertEquals("BolaKuy Arena Renovasi", payload["name"])
        assertEquals("Futsal", payload["sportCategory"])
        assertEquals("18:00 - 02:00", payload["operatingHours"])
        assertEquals("https://example.com/bolakuy_v2.jpg", payload["imageUrl"])
        assertEquals(3.5612, payload["latitude"])
        assertEquals(98.6591, payload["longitude"])
        assertEquals(GeoPoint(3.5612, 98.6591), payload["location"])
        assertEquals("Jl. Dr. Mansyur No. 25, Medan", payload["address"])
        assertEquals(true, payload["isActive"])
        assertEquals("approved", payload["approvalStatus"])
        assertEquals(false, payload["hasPendingEdit"])
        assertEquals(FieldValue.delete(), payload["pendingEdit"])
        assertEquals(FieldValue.delete(), payload["pendingEditStatus"])
        assertEquals(FieldValue.delete(), payload["pendingEditRejectionReason"])
        assertEquals("admin_uid_4", payload["reviewedByUid"])
        assertEquals("Admin Moderasi", payload["reviewedByName"])
        assertEquals(FieldValue.serverTimestamp(), payload["updatedAt"])
    }

    @Test
    fun buildAdminRejectPendingEditVenuePayload_marksRejectedWithoutTouchingLiveFields() {
        val payload = buildAdminRejectPendingEditVenuePayload(
            adminUid = "admin_uid_5",
            adminName = "   ",
            reason = "  Titik koordinat usulan tidak sesuai alamat.  ",
        )

        assertEquals(
            setOf(
                "hasPendingEdit",
                "pendingEditStatus",
                "pendingEditRejectionReason",
                "reviewedByUid",
                "reviewedByName",
                "updatedAt",
            ),
            payload.keys,
        )
        assertEquals(false, payload["hasPendingEdit"])
        assertEquals("rejected", payload["pendingEditStatus"])
        assertEquals("Titik koordinat usulan tidak sesuai alamat.", payload["pendingEditRejectionReason"])
        assertEquals("admin_uid_5", payload["reviewedByUid"])
        assertEquals("Admin", payload["reviewedByName"])
        assertEquals(FieldValue.serverTimestamp(), payload["updatedAt"])
        assertFalse(payload.containsKey("isActive"))
        assertFalse(payload.containsKey("name"))
        assertFalse(payload.containsKey("approvalStatus"))
    }

    @Test
    fun buildAdminSoftDeleteVenuePayload_setsInactiveDeletedClearsDraftAndReviewerMetadata() {
        val payload = buildAdminSoftDeleteVenuePayload(
            adminUid = "admin_uid_3",
            adminName = "   ",
        )

        assertEquals(false, payload["isActive"])
        assertEquals("deleted", payload["approvalStatus"])
        assertEquals(false, payload["hasPendingEdit"])
        assertEquals(FieldValue.delete(), payload["pendingEdit"])
        assertEquals(FieldValue.delete(), payload["pendingEditStatus"])
        assertEquals(FieldValue.delete(), payload["pendingEditRejectionReason"])
        assertEquals("admin_uid_3", payload["reviewedByUid"])
        assertEquals("Admin", payload["reviewedByName"])
        assertEquals(FieldValue.serverTimestamp(), payload["updatedAt"])
    }

    @Test
    fun buildAdminClaimVenueOwnershipPayload_assignsOwnerAndReviewerMetadataAccurately() {
        val payload = buildAdminClaimVenueOwnershipPayload(
            claimantUid = "  biz_uid_77  ",
            claimantBusinessName = "  Cikal Sport Management  ",
            adminUid = "  admin_uid_9  ",
            adminName = "  Admin Moderasi  ",
        )

        assertEquals(
            setOf("createdBy", "ownerName", "reviewedByUid", "reviewedByName", "updatedAt"),
            payload.keys,
        )
        assertEquals("biz_uid_77", payload["createdBy"])
        assertEquals("Cikal Sport Management", payload["ownerName"])
        assertEquals("admin_uid_9", payload["reviewedByUid"])
        assertEquals("Admin Moderasi", payload["reviewedByName"])
        assertEquals(FieldValue.serverTimestamp(), payload["updatedAt"])

        val fallbackNames = buildAdminClaimVenueOwnershipPayload(
            claimantUid = "biz_uid_88",
            claimantBusinessName = "   ",
            adminUid = "admin_uid_10",
            adminName = "   ",
        )
        assertEquals("biz_uid_88", fallbackNames["createdBy"])
        assertEquals("Pemilik Bisnis", fallbackNames["ownerName"])
        assertEquals("admin_uid_10", fallbackNames["reviewedByUid"])
        assertEquals("Admin", fallbackNames["reviewedByName"])
        assertEquals(FieldValue.serverTimestamp(), fallbackNames["updatedAt"])
    }

    @Test
    fun venueLocationRequestUiModel_preservesDefaultAndExplicitPendingEditSubmittedAtMillis() {
        val defaultModel = SampleVenueLocationRequests.first()
        assertEquals(0L, defaultModel.pendingEditSubmittedAtMillis)

        val editRequestModel = defaultModel.copy(
            isEditRequest = true,
            originalVenueName = "BolaKuy",
            pendingEditSubmittedAtMillis = 1_796_500_000_000L,
        )
        assertTrue(editRequestModel.isEditRequest)
        assertEquals("BolaKuy", editRequestModel.originalVenueName)
        assertEquals(1_796_500_000_000L, editRequestModel.pendingEditSubmittedAtMillis)
    }
}
