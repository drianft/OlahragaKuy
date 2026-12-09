package com.example.olahragakuy.pages.venuefinder

import com.example.olahragakuy.pages.business.BusinessVenueApprovalStatus
import com.example.olahragakuy.pages.business.PENDING_EDIT_STATUS_REJECTED
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.business
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.GeoPoint
import java.util.Locale

const val VENUE_REQUESTS_COLLECTION = "venue_requests"
const val VENUE_REQUEST_STATUS_PENDING = "PENDING"
const val VENUE_REQUEST_STATUS_APPROVED = "APPROVED"
const val VENUE_REQUEST_STATUS_REJECTED = "REJECTED"

const val ADMIN_VENUE_NAME_MAX_LENGTH = 100
const val ADMIN_VENUE_CATEGORY_MAX_LENGTH = 60
const val ADMIN_VENUE_DESCRIPTION_MAX_LENGTH = VENUE_DESCRIPTION_MAX_CHARS
const val ADMIN_VENUE_DESCRIPTION_MAX_WORDS = VENUE_DESCRIPTION_MAX_WORDS
const val ADMIN_VENUE_ADDRESS_MAX_LENGTH = 300
const val ADMIN_VENUE_OPERATING_HOURS_MAX_LENGTH = VENUE_OPERATING_HOURS_MAX_LENGTH
const val ADMIN_VENUE_IMAGE_URL_MAX_LENGTH = 1000
const val ADMIN_VENUE_REJECTION_REASON_MAX_LENGTH = 500

/**
 * Daftar kategori olahraga yang tersedia saat Admin menambahkan lokasi baru.
 * Diselaraskan dengan kata kunci filter pada [VenueSportFilter].
 */
val AdminVenueCategories: List<String> = listOf(
    "Sepak Bola",
    "Basket",
    "Badminton",
    "Gym",
    "Tennis",
    "Jogging",
    "Futsal",
    "Lari & Atletik",
    "Renang",
    "Olahraga Lainnya",
)

/** Tab bawah pada overlay Admin-Dashboard Lokasi. */
enum class AdminLocationDashboardTab {
    ADD_LOCATION,
    REQUESTED,
}

/**
 * Model pengajuan pendaftaran lokasi olahraga dari pemilik akun bisnis (`venue_requests`)
 * yang akan ditinjau Admin untuk diterima (masuk ke koleksi `venues`) atau ditolak.
 */
data class VenueLocationRequestUiModel(
    val id: String,
    val name: String,
    val sportCategory: String,
    val shortDescription: String,
    val description: String,
    val imageUrl: String,
    val latitude: Double,
    val longitude: Double,
    val address: String = "",
    val requestedByUid: String = "",
    val requestedByName: String = "Akun Bisnis",
    val status: String = VENUE_REQUEST_STATUS_PENDING,
    val createdAtMillis: Long = 0L,
    val reviewedByUid: String = "",
    val reviewedByName: String = "",
    val approvedVenueId: String = "",
    val operatingHours: String = "",
    val isEditRequest: Boolean = false,
    val originalVenueName: String = "",
    val pendingEditSubmittedAtMillis: Long = 0L,
) {
    val coordinate: GeoCoordinate
        get() = GeoCoordinate(latitude = latitude, longitude = longitude)
}

/** Hasil validasi form penambahan lokasi oleh Admin. */
data class AdminVenueFormValidationResult(
    val nameError: String? = null,
    val categoryError: String? = null,
    val descriptionError: String? = null,
    val coordinateError: String? = null,
    val operatingHoursError: String? = null,
) {
    val firstError: String?
        get() = nameError
            ?: categoryError
            ?: operatingHoursError
            ?: descriptionError
            ?: coordinateError

    val isValid: Boolean
        get() = firstError == null
}

/**
 * Memvalidasi input form `Add Location` sebelum foto diunggah dan data ditulis ke Firestore.
 */
fun validateAdminVenueForm(
    name: String,
    sportCategory: String,
    description: String,
    coordinate: GeoCoordinate?,
    operatingHours: String? = null,
    language: AppLanguage = AppLanguage.ID,
): AdminVenueFormValidationResult {
    val strings = AppStringsProvider.get(language).business
    val cleanName = name.trim()
    val cleanCategory = sportCategory.trim()
    val cleanDescription = description.trim()
    val wordCount = countVenueDescriptionWords(cleanDescription)

    val nameError = when {
        cleanName.isEmpty() -> strings.errVenueNameRequired
        cleanName.length > ADMIN_VENUE_NAME_MAX_LENGTH ->
            strings.formatVenueNameMaxLength(ADMIN_VENUE_NAME_MAX_LENGTH)
        else -> null
    }
    val categoryError = when {
        cleanCategory.isEmpty() -> strings.errCategoryRequired
        cleanCategory.length > ADMIN_VENUE_CATEGORY_MAX_LENGTH ->
            strings.formatCategoryMaxLength(ADMIN_VENUE_CATEGORY_MAX_LENGTH)
        else -> null
    }
    val descriptionError = when {
        cleanDescription.isEmpty() -> strings.errDescriptionRequired
        !isVenueDescriptionWithinLimit(cleanDescription) -> when {
            wordCount > ADMIN_VENUE_DESCRIPTION_MAX_WORDS &&
                cleanDescription.length > ADMIN_VENUE_DESCRIPTION_MAX_LENGTH ->
                strings.formatAdminDescriptionMaxWordsAndChars(
                    ADMIN_VENUE_DESCRIPTION_MAX_WORDS,
                    ADMIN_VENUE_DESCRIPTION_MAX_LENGTH,
                )
            wordCount > ADMIN_VENUE_DESCRIPTION_MAX_WORDS ->
                strings.formatAdminDescriptionMaxWords(ADMIN_VENUE_DESCRIPTION_MAX_WORDS)
            else ->
                strings.formatAdminDescriptionMaxChars(ADMIN_VENUE_DESCRIPTION_MAX_LENGTH)
        }
        else -> null
    }
    val operatingHoursError = if (operatingHours != null) {
        val collapsed = operatingHours.trim().replace(Regex("\\s+"), " ")
        when {
            collapsed.isEmpty() -> strings.errOperatingHoursRequired
            collapsed.length > ADMIN_VENUE_OPERATING_HOURS_MAX_LENGTH ->
                strings.formatOperatingHoursMaxLength(ADMIN_VENUE_OPERATING_HOURS_MAX_LENGTH)
            else -> null
        }
    } else {
        null
    }
    val coordinateError = when {
        coordinate == null -> strings.errCoordinateRequired
        !isValidVenueCoordinate(coordinate) -> strings.errCoordinateInvalid
        else -> null
    }

    return AdminVenueFormValidationResult(
        nameError = nameError,
        categoryError = categoryError,
        descriptionError = descriptionError,
        coordinateError = coordinateError,
        operatingHoursError = operatingHoursError,
    )
}

fun isValidVenueCoordinate(coordinate: GeoCoordinate): Boolean =
    coordinate.latitude.isFinite() &&
        coordinate.longitude.isFinite() &&
        coordinate.latitude in -90.0..90.0 &&
        coordinate.longitude in -180.0..180.0

fun formatCoordinateLabel(coordinate: GeoCoordinate): String =
    String.format(Locale.US, "%.5f, %.5f", coordinate.latitude, coordinate.longitude)

/**
 * Parser defensif dokumen Firestore pada koleksi `venue_requests`.
 */
fun parseVenueLocationRequestFromMap(
    id: String,
    data: Map<String, Any?>,
): VenueLocationRequestUiModel? {
    val cleanId = id.trim()
    if (cleanId.isEmpty()) return null

    val name = firstNonBlank(data["name"], data["title"], data["venueName"]) ?: return null
    val coordinate = extractRequestCoordinate(data) ?: return null

    val sportCategory = firstNonBlank(
        data["sportCategory"],
        data["category"],
        data["sport"],
    ) ?: "Olahraga"
    val description = firstNonBlank(data["description"], data["desc"]).orEmpty()
    val shortDescription = buildShortDescription(
        shortDescription = firstNonBlank(data["shortDescription"], data["summary"]),
        description = description.ifEmpty { "$name - $sportCategory" },
    )
    val imageUrl = firstNonBlank(
        data["imageUrl"],
        data["photoUrl"],
        data["image"],
    ).orEmpty()
    val address = firstNonBlank(data["address"], data["alamat"]).orEmpty()
    val operatingHours = normalizeOperatingHours(
        firstNonBlank(data["operatingHours"]).orEmpty(),
    )
    val requestedByUid = firstNonBlank(
        data["requestedByUid"],
        data["businessUid"],
        data["createdBy"],
    ).orEmpty()
    val requestedByName = firstNonBlank(
        data["requestedByName"],
        data["businessName"],
        data["requesterName"],
    ) ?: "Akun Bisnis"
    val status = firstNonBlank(data["status"])
        ?.uppercase(Locale.ROOT)
        ?: VENUE_REQUEST_STATUS_PENDING
    val createdAtMillis = parseTimestampMillis(data["createdAt"])
    val reviewedByUid = firstNonBlank(data["reviewedByUid"]).orEmpty()
    val reviewedByName = firstNonBlank(data["reviewedByName"]).orEmpty()
    val approvedVenueId = firstNonBlank(data["approvedVenueId"]).orEmpty()

    return VenueLocationRequestUiModel(
        id = cleanId,
        name = name,
        sportCategory = sportCategory,
        shortDescription = shortDescription,
        description = description.ifEmpty { shortDescription },
        imageUrl = imageUrl,
        latitude = coordinate.latitude,
        longitude = coordinate.longitude,
        address = address,
        requestedByUid = requestedByUid,
        requestedByName = requestedByName,
        status = status,
        createdAtMillis = createdAtMillis,
        reviewedByUid = reviewedByUid,
        reviewedByName = reviewedByName,
        approvedVenueId = approvedVenueId,
        operatingHours = operatingHours,
    )
}

/**
 * Menyaring hanya pengajuan berstatus `PENDING` dan mengurutkannya dari yang terbaru.
 */
fun filterPendingVenueRequests(
    requests: List<VenueLocationRequestUiModel>,
): List<VenueLocationRequestUiModel> = requests
    .filter { it.status.equals(VENUE_REQUEST_STATUS_PENDING, ignoreCase = true) }
    .sortedWith(
        compareByDescending<VenueLocationRequestUiModel> { it.createdAtMillis }
            .thenBy { it.name.lowercase(Locale.ROOT) },
    )

/**
 * Menyusun payload dokumen baru untuk koleksi `venues` sesuai skema [VenueUiModel]
 * dan aturan keamanan Firestore (`isValidVenueWrite`).
 */
fun buildNewVenuePayload(
    name: String,
    sportCategory: String,
    description: String,
    imageUrl: String,
    coordinate: GeoCoordinate,
    createdByUid: String,
    address: String = "",
    sourceRequestId: String? = null,
    requestedByUid: String? = null,
    requestedByName: String? = null,
    operatingHours: String = "",
    ownerName: String? = null,
    reviewedByUid: String? = null,
    reviewedByName: String? = null,
): Map<String, Any> {
    val cleanName = name.trim().take(ADMIN_VENUE_NAME_MAX_LENGTH)
    val cleanCategory = sportCategory.trim().take(ADMIN_VENUE_CATEGORY_MAX_LENGTH)
    val cleanDescription = description.trim().take(ADMIN_VENUE_DESCRIPTION_MAX_LENGTH)
    val cleanShort = buildShortDescription(null, cleanDescription).take(300)
    val cleanImageUrl = imageUrl.trim().take(ADMIN_VENUE_IMAGE_URL_MAX_LENGTH)
    val cleanAddress = address.trim().take(ADMIN_VENUE_ADDRESS_MAX_LENGTH)
    val cleanOperatingHours = normalizeOperatingHours(operatingHours)
    val cleanCreator = createdByUid.trim().take(128)

    return buildMap {
        put("name", cleanName)
        put("sportCategory", cleanCategory)
        put("shortDescription", cleanShort)
        put("description", cleanDescription)
        put("imageUrl", cleanImageUrl)
        put("latitude", coordinate.latitude)
        put("longitude", coordinate.longitude)
        put("address", cleanAddress)
        put("operatingHours", cleanOperatingHours)
        put("isActive", true)
        put("approvalStatus", BusinessVenueApprovalStatus.APPROVED.firestoreValue)
        put("createdBy", cleanCreator)
        put("createdAt", FieldValue.serverTimestamp())
        put("approvedAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
        if (ownerName != null) {
            put("ownerName", ownerName.trim().take(100))
        }
        reviewedByUid?.trim()?.takeIf { it.isNotEmpty() }?.let {
            put("reviewedByUid", it.take(128))
        }
        reviewedByName?.trim()?.takeIf { it.isNotEmpty() }?.let {
            put("reviewedByName", it.take(100))
        }
        sourceRequestId?.trim()?.takeIf { it.isNotEmpty() }?.let {
            put("sourceRequestId", it.take(128))
        }
        requestedByUid?.trim()?.takeIf { it.isNotEmpty() }?.let {
            put("requestedByUid", it.take(128))
        }
        requestedByName?.trim()?.takeIf { it.isNotEmpty() }?.let {
            put("requestedByName", it.take(100))
        }
    }
}

/**
 * Payload pembuatan lokasi olahraga baru secara langsung oleh Admin (langsung `approved` & aktif)
 * tanpa pemilik (`createdBy = ""`, `ownerName = ""` / *unclaimed*) sambil tetap mencatat
 * jejak moderasi Admin (`reviewedByUid`, `reviewedByName`) sesuai `isValidVenueWrite`.
 */
fun buildAdminDirectCreateVenuePayload(
    name: String,
    sportCategory: String,
    description: String,
    operatingHours: String,
    imageUrl: String,
    coordinate: GeoCoordinate,
    adminUid: String,
    adminName: String,
    address: String = "",
): Map<String, Any> {
    val cleanAdminUid = adminUid.trim().take(128)
    val cleanAdminName = adminName.trim().ifEmpty { "Admin" }.take(100)
    return buildNewVenuePayload(
        name = name,
        sportCategory = sportCategory,
        description = description,
        imageUrl = imageUrl,
        coordinate = coordinate,
        createdByUid = "",
        address = address,
        operatingHours = operatingHours,
        ownerName = "",
        reviewedByUid = cleanAdminUid,
        reviewedByName = cleanAdminName,
    )
}

/**
 * Payload pembaruan lokasi olahraga secara langsung oleh Admin (tetap `approved` & aktif,
 * menghapus `rejectionReason` bila ada) yang memenuhi validasi `isValidVenueWrite`.
 */
fun buildAdminDirectEditVenuePayload(
    name: String,
    sportCategory: String,
    description: String,
    operatingHours: String,
    imageUrl: String,
    coordinate: GeoCoordinate,
    adminUid: String,
    adminName: String,
    address: String = "",
): Map<String, Any> {
    val cleanName = name.trim().take(ADMIN_VENUE_NAME_MAX_LENGTH)
    val cleanCategory = sportCategory.trim().take(ADMIN_VENUE_CATEGORY_MAX_LENGTH)
    val cleanDescription = description.trim().take(ADMIN_VENUE_DESCRIPTION_MAX_LENGTH)
    val cleanShort = buildShortDescription(null, cleanDescription).take(300)
    val cleanImageUrl = imageUrl.trim().take(ADMIN_VENUE_IMAGE_URL_MAX_LENGTH)
    val cleanAddress = address.trim().take(ADMIN_VENUE_ADDRESS_MAX_LENGTH)
    val cleanOperatingHours = normalizeOperatingHours(operatingHours)
    val cleanAdminUid = adminUid.trim().take(128)
    val cleanAdminName = adminName.trim().ifEmpty { "Admin" }.take(100)

    return mapOf(
        "name" to cleanName,
        "sportCategory" to cleanCategory,
        "shortDescription" to cleanShort,
        "description" to cleanDescription,
        "operatingHours" to cleanOperatingHours,
        "imageUrl" to cleanImageUrl,
        "latitude" to coordinate.latitude,
        "longitude" to coordinate.longitude,
        "address" to cleanAddress,
        "isActive" to true,
        "approvalStatus" to BusinessVenueApprovalStatus.APPROVED.firestoreValue,
        "reviewedByUid" to cleanAdminUid,
        "reviewedByName" to cleanAdminName,
        "updatedAt" to FieldValue.serverTimestamp(),
        "rejectionReason" to FieldValue.delete(),
    )
}

/**
 * Payload persetujuan (ACC) draft `pendingEdit` oleh Admin pada dokumen `venues/{venueId}`.
 * Menyalin seluruh field usulan ke field utama venue aktif, menghapus draft `pendingEdit`,
 * dan mematuhi validasi `isValidVenueWrite` pada `firestore.rules`.
 */
fun buildAdminApprovePendingEditVenuePayload(
    name: String,
    sportCategory: String,
    description: String,
    operatingHours: String,
    imageUrl: String,
    coordinate: GeoCoordinate,
    adminUid: String,
    adminName: String,
    address: String = "",
): Map<String, Any> {
    val cleanName = name.trim().take(ADMIN_VENUE_NAME_MAX_LENGTH)
    val cleanCategory = sportCategory.trim().take(ADMIN_VENUE_CATEGORY_MAX_LENGTH)
    val cleanDescription = description.trim().take(ADMIN_VENUE_DESCRIPTION_MAX_LENGTH)
    val cleanShort = buildShortDescription(null, cleanDescription).take(300)
    val cleanImageUrl = imageUrl.trim().take(ADMIN_VENUE_IMAGE_URL_MAX_LENGTH)
    val cleanAddress = address.trim().take(ADMIN_VENUE_ADDRESS_MAX_LENGTH)
    val cleanOperatingHours = normalizeOperatingHours(operatingHours)
    val cleanAdminUid = adminUid.trim().take(128)
    val cleanAdminName = adminName.trim().ifEmpty { "Admin" }.take(100)

    return mapOf(
        "name" to cleanName,
        "sportCategory" to cleanCategory,
        "shortDescription" to cleanShort,
        "description" to cleanDescription,
        "operatingHours" to cleanOperatingHours,
        "imageUrl" to cleanImageUrl,
        "latitude" to coordinate.latitude,
        "longitude" to coordinate.longitude,
        "location" to GeoPoint(coordinate.latitude, coordinate.longitude),
        "address" to cleanAddress,
        "isActive" to true,
        "approvalStatus" to BusinessVenueApprovalStatus.APPROVED.firestoreValue,
        "hasPendingEdit" to false,
        "pendingEdit" to FieldValue.delete(),
        "pendingEditStatus" to FieldValue.delete(),
        "pendingEditRejectionReason" to FieldValue.delete(),
        "reviewedByUid" to cleanAdminUid,
        "reviewedByName" to cleanAdminName,
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}

/**
 * Payload penolakan draft `pendingEdit` oleh Admin pada dokumen `venues/{venueId}`.
 * Menandai `hasPendingEdit = false` dan `pendingEditStatus = "rejected"` beserta alasan
 * tanpa menyentuh field utama venue yang tetap aktif di peta.
 */
fun buildAdminRejectPendingEditVenuePayload(
    adminUid: String,
    adminName: String,
    reason: String,
): Map<String, Any> = mapOf(
    "hasPendingEdit" to false,
    "pendingEditStatus" to PENDING_EDIT_STATUS_REJECTED,
    "pendingEditRejectionReason" to reason.trim().take(ADMIN_VENUE_REJECTION_REASON_MAX_LENGTH),
    "reviewedByUid" to adminUid.trim().take(128),
    "reviewedByName" to adminName.trim().ifEmpty { "Admin" }.take(100),
    "updatedAt" to FieldValue.serverTimestamp(),
)

/**
 * Payload serah terima kepemilikan venue *unclaimed* (`createdBy == ""`) ke akun bisnis
 * ketika Admin menyetujui (ACC) klaim venue pada `venues/{venueId}`.
 */
fun buildAdminClaimVenueOwnershipPayload(
    claimantUid: String,
    claimantBusinessName: String,
    adminUid: String,
    adminName: String,
): Map<String, Any> = mapOf(
    "createdBy" to claimantUid.trim().take(128),
    "ownerName" to claimantBusinessName.trim().ifEmpty { "Pemilik Bisnis" }.take(100),
    "reviewedByUid" to adminUid.trim().take(128),
    "reviewedByName" to adminName.trim().ifEmpty { "Admin" }.take(100),
    "updatedAt" to FieldValue.serverTimestamp(),
)

/**
 * Payload soft delete dokumen `venues/{venueId}` oleh Admin (`isActive = false`,
 * `approvalStatus = "deleted"`) sekaligus membersihkan draft `pendingEdit` bila ada.
 */
fun buildAdminSoftDeleteVenuePayload(
    adminUid: String,
    adminName: String,
): Map<String, Any> = mapOf(
    "isActive" to false,
    "approvalStatus" to BusinessVenueApprovalStatus.DELETED.firestoreValue,
    "hasPendingEdit" to false,
    "pendingEdit" to FieldValue.delete(),
    "pendingEditStatus" to FieldValue.delete(),
    "pendingEditRejectionReason" to FieldValue.delete(),
    "reviewedByUid" to adminUid.trim().take(128),
    "reviewedByName" to adminName.trim().ifEmpty { "Admin" }.take(100),
    "updatedAt" to FieldValue.serverTimestamp(),
)

/**
 * Payload pembaruan dokumen `venue_requests/{requestId}` ketika Admin menyetujui pengajuan.
 */
fun buildApproveVenueRequestUpdate(
    adminUid: String,
    adminName: String,
    approvedVenueId: String,
): Map<String, Any> = mapOf(
    "status" to VENUE_REQUEST_STATUS_APPROVED,
    "reviewedByUid" to adminUid.trim().take(128),
    "reviewedByName" to adminName.trim().ifEmpty { "Admin" }.take(100),
    "reviewedAt" to FieldValue.serverTimestamp(),
    "approvedVenueId" to approvedVenueId.trim().take(128),
)

/**
 * Payload pembaruan dokumen `venue_requests/{requestId}` ketika Admin menolak pengajuan.
 */
fun buildRejectVenueRequestUpdate(
    adminUid: String,
    adminName: String,
    reason: String = "",
): Map<String, Any> = buildMap {
    put("status", VENUE_REQUEST_STATUS_REJECTED)
    put("reviewedByUid", adminUid.trim().take(128))
    put("reviewedByName", adminName.trim().ifEmpty { "Admin" }.take(100))
    put("reviewedAt", FieldValue.serverTimestamp())
    val cleanReason = reason.trim().take(ADMIN_VENUE_REJECTION_REASON_MAX_LENGTH)
    if (cleanReason.isNotEmpty()) {
        put("rejectionReason", cleanReason)
    }
}

/**
 * Data contoh khusus Compose Preview (tidak pernah ditulis ke Firestore maupun dipakai saat runtime).
 */
val SampleVenueLocationRequests: List<VenueLocationRequestUiModel> = listOf(
    VenueLocationRequestUiModel(
        id = "req-bolakuy-1",
        name = "BolaKuy",
        sportCategory = "Sepak Bola",
        shortDescription = "BolaKuy adalah ruang berkumpulnya para pemain sepak bola dan futsal...",
        description = "BolaKuy adalah ruang berkumpulnya para pemain sepak bola dan futsal yang ingin menemukan teman sparring, membentuk tim, atau sekadar bermain santai. Dibuat untuk memudahkan pemain dari berbagai level—pemula hingga pro—agar bisa terhubung dengan komunitas olahraga terdekat.",
        imageUrl = "https://images.unsplash.com/photo-1575361204480-aadea25e6e68?auto=format&fit=crop&w=800&q=80",
        latitude = 3.5605,
        longitude = 98.6584,
        address = "Jl. Dr. Mansyur, Padang Bulan Selayang I, Kota Medan",
        requestedByUid = "business-bolakuy",
        requestedByName = "Admin BolaKuy",
        status = VENUE_REQUEST_STATUS_PENDING,
        createdAtMillis = 1_795_900_000_000L,
        operatingHours = "08:00 - 23:00",
    ),
    VenueLocationRequestUiModel(
        id = "req-gor-cikal-2",
        name = "GOR Cikal USU",
        sportCategory = "Basket",
        shortDescription = "Lapangan basket terbuka di area kampus USU untuk latihan santai...",
        description = "Lapangan basket ramah pemula dengan pencahayaan sore yang nyaman untuk latihan komunitas maupun sparring bersama teman.",
        imageUrl = "https://images.unsplash.com/photo-1546519638-68e109498ffc?auto=format&fit=crop&w=800&q=80",
        latitude = 3.5646,
        longitude = 98.6562,
        address = "Jl. Universitas, Padang Bulan, Kota Medan",
        requestedByUid = "business-gor-cikal",
        requestedByName = "Pengelola GOR Cikal",
        status = VENUE_REQUEST_STATUS_PENDING,
        createdAtMillis = 1_795_890_000_000L,
        operatingHours = "06:00 - 22:00",
    ),
    VenueLocationRequestUiModel(
        id = "req-shuttle-3",
        name = "Medan Shuttle Arena",
        sportCategory = "Badminton",
        shortDescription = "Arena bulu tangkis 6 lapangan karpet indoor untuk pemula dan komunitas...",
        description = "Arena bulu tangkis indoor dengan 6 lapangan berstandar nyaman, sirkulasi udara baik, dan area istirahat untuk sesi main bareng pemula.",
        imageUrl = "",
        latitude = 3.5712,
        longitude = 98.6621,
        address = "Jl. Jamin Ginting, Kota Medan",
        requestedByUid = "business-shuttle",
        requestedByName = "Admin Shuttle Arena",
        status = VENUE_REQUEST_STATUS_PENDING,
        createdAtMillis = 1_795_880_000_000L,
        operatingHours = "07:00 - 22:00",
    ),
)

private fun extractRequestCoordinate(data: Map<String, Any?>): GeoCoordinate? {
    val directLat = parseRequestDouble(data["latitude"] ?: data["lat"])
    val directLon = parseRequestDouble(data["longitude"] ?: data["lng"] ?: data["lon"])
    if (directLat != null && directLon != null) {
        val candidate = GeoCoordinate(directLat, directLon)
        if (isValidVenueCoordinate(candidate)) return candidate
    }

    val nestedCandidates = listOf(data["location"], data["geoPoint"], data["coordinate"], data["coordinates"])
    for (candidate in nestedCandidates) {
        when (candidate) {
            is GeoPoint -> {
                val parsed = GeoCoordinate(candidate.latitude, candidate.longitude)
                if (isValidVenueCoordinate(parsed)) return parsed
            }
            is Map<*, *> -> {
                val lat = parseRequestDouble(candidate["latitude"] ?: candidate["lat"])
                val lon = parseRequestDouble(candidate["longitude"] ?: candidate["lng"] ?: candidate["lon"])
                if (lat != null && lon != null) {
                    val parsed = GeoCoordinate(lat, lon)
                    if (isValidVenueCoordinate(parsed)) return parsed
                }
            }
        }
    }
    return null
}

private fun parseRequestDouble(value: Any?): Double? = when (value) {
    is Number -> value.toDouble()
    is String -> value.trim().replace(',', '.').toDoubleOrNull()
    else -> null
}

private fun parseTimestampMillis(value: Any?): Long = when (value) {
    is Timestamp -> value.toDate().time
    is Number -> value.toLong()
    else -> 0L
}

private fun firstNonBlank(vararg values: Any?): String? =
    values.firstNotNullOfOrNull { raw ->
        (raw as? String)?.trim()?.takeIf { it.isNotEmpty() }
    }
