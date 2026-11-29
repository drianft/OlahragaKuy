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
}
