package com.example.olahragakuy.pages.venuefinder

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
const val ADMIN_VENUE_DESCRIPTION_MAX_LENGTH = 1500
const val ADMIN_VENUE_ADDRESS_MAX_LENGTH = 300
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
) {
    val firstError: String?
        get() = nameError ?: categoryError ?: descriptionError ?: coordinateError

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
): AdminVenueFormValidationResult {
    val cleanName = name.trim()
    val cleanCategory = sportCategory.trim()
    val cleanDescription = description.trim()

    val nameError = when {
        cleanName.isEmpty() -> "Nama lokasi wajib diisi."
        cleanName.length > ADMIN_VENUE_NAME_MAX_LENGTH ->
            "Nama lokasi maksimal $ADMIN_VENUE_NAME_MAX_LENGTH karakter."
        else -> null
    }
    val categoryError = when {
        cleanCategory.isEmpty() -> "Pilih kategori olahraga terlebih dahulu."
        cleanCategory.length > ADMIN_VENUE_CATEGORY_MAX_LENGTH ->
            "Kategori maksimal $ADMIN_VENUE_CATEGORY_MAX_LENGTH karakter."
        else -> null
    }
    val descriptionError = when {
        cleanDescription.isEmpty() -> "Deskripsi lokasi wajib diisi."
        cleanDescription.length > ADMIN_VENUE_DESCRIPTION_MAX_LENGTH ->
            "Deskripsi maksimal $ADMIN_VENUE_DESCRIPTION_MAX_LENGTH karakter."
        else -> null
    }
    val coordinateError = when {
        coordinate == null -> "Pilih titik lokasi di peta terlebih dahulu."
        !isValidVenueCoordinate(coordinate) -> "Koordinat lokasi di peta tidak valid."
        else -> null
    }

    return AdminVenueFormValidationResult(
        nameError = nameError,
        categoryError = categoryError,
        descriptionError = descriptionError,
        coordinateError = coordinateError,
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
 * dan aturan keamanan Firestore.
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
): Map<String, Any> {
    val cleanName = name.trim().take(ADMIN_VENUE_NAME_MAX_LENGTH)
    val cleanCategory = sportCategory.trim().take(ADMIN_VENUE_CATEGORY_MAX_LENGTH)
    val cleanDescription = description.trim().take(ADMIN_VENUE_DESCRIPTION_MAX_LENGTH)
    val cleanShort = buildShortDescription(null, cleanDescription).take(300)
    val cleanImageUrl = imageUrl.trim().take(ADMIN_VENUE_IMAGE_URL_MAX_LENGTH)
    val cleanAddress = address.trim().take(ADMIN_VENUE_ADDRESS_MAX_LENGTH)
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
        put("isActive", true)
        put("createdBy", cleanCreator)
        put("createdAt", FieldValue.serverTimestamp())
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
