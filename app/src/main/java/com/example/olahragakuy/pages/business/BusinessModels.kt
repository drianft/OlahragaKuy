package com.example.olahragakuy.pages.business

import com.example.olahragakuy.pages.venuefinder.DefaultUsuCoordinate
import com.example.olahragakuy.pages.venuefinder.GeoCoordinate
import com.example.olahragakuy.pages.venuefinder.VENUE_DESCRIPTION_MAX_CHARS
import com.example.olahragakuy.pages.venuefinder.VENUE_DESCRIPTION_MAX_WORDS
import com.example.olahragakuy.pages.venuefinder.VENUE_OPERATING_HOURS_MAX_LENGTH
import com.example.olahragakuy.pages.venuefinder.VenueSportFilter
import com.example.olahragakuy.pages.venuefinder.buildShortDescription
import com.example.olahragakuy.pages.venuefinder.countVenueDescriptionWords
import com.example.olahragakuy.pages.venuefinder.isVenueDescriptionWithinLimit
import com.example.olahragakuy.pages.venuefinder.normalizeOperatingHours
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.GeoPoint
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

const val BUSINESS_VENUES_COLLECTION = "venues"
const val VENUE_HISTORIES_COLLECTION = "venue_histories"

const val ACCOUNT_ROLE_MEMBER = "member"
const val ACCOUNT_ROLE_BUSINESS = "business"
const val ACCOUNT_ROLE_ADMIN = "admin"

const val BUSINESS_NAME_MAX_LENGTH = 100
const val BUSINESS_VENUE_NAME_MIN_LENGTH = 3
const val BUSINESS_VENUE_NAME_MAX_LENGTH = 100
const val BUSINESS_VENUE_CATEGORY_MAX_LENGTH = 60
const val BUSINESS_VENUE_DESC_MIN_LENGTH = 10
const val BUSINESS_VENUE_DESC_MAX_LENGTH = VENUE_DESCRIPTION_MAX_CHARS
const val BUSINESS_VENUE_DESC_MAX_WORDS = VENUE_DESCRIPTION_MAX_WORDS
const val BUSINESS_VENUE_ADDRESS_MAX_LENGTH = 200
const val BUSINESS_VENUE_OPERATING_HOURS_MAX_LENGTH = VENUE_OPERATING_HOURS_MAX_LENGTH
const val BUSINESS_VENUE_IMAGE_URL_MAX_LENGTH = 1000
const val BUSINESS_VENUE_HISTORY_NOTE_MAX_LENGTH = 500
const val ADMIN_DIRECT_EDIT_HISTORY_NOTE =
    "Data lokasi diperbarui langsung oleh Admin (tetap aktif di peta)."

/**
 * Daftar kategori olahraga untuk form Business Account, sinkron langsung
 * dengan opsi filter non-ALL pada [VenueSportFilter].
 */
val BusinessVenueCategories: List<String> = VenueSportFilter.entries
    .filter { it != VenueSportFilter.ALL }
    .map { it.label }

/**
 * Menormalkan nilai field `role` dari Firestore ke standar kanonis
 * (`"member"`, `"business"`, `"admin"`).
 * Nilai `null`, kosong, maupun nilai tak dikenal dinormalkan aman ke [ACCOUNT_ROLE_MEMBER].
 */
fun normalizeAccountRole(rawRole: String?): String = when (rawRole?.trim()?.lowercase(Locale.ROOT)) {
    ACCOUNT_ROLE_ADMIN -> ACCOUNT_ROLE_ADMIN
    ACCOUNT_ROLE_BUSINESS -> ACCOUNT_ROLE_BUSINESS
    else -> ACCOUNT_ROLE_MEMBER
}

fun isBusinessRole(rawRole: String?): Boolean =
    normalizeAccountRole(rawRole) == ACCOUNT_ROLE_BUSINESS

fun isAdminRole(rawRole: String?): Boolean =
    normalizeAccountRole(rawRole) == ACCOUNT_ROLE_ADMIN

fun isRegularUserRole(rawRole: String?): Boolean =
    normalizeAccountRole(rawRole) == ACCOUNT_ROLE_MEMBER

/** Status persetujuan & siklus hidup venue pada koleksi `venues`. */
enum class BusinessVenueApprovalStatus(val firestoreValue: String) {
    PENDING("pending"),
    APPROVED("approved"),
    REJECTED("rejected"),
    DELETED("deleted"),
    ;

    companion object {
        fun fromFirestoreValue(
            raw: String?,
            isActiveFallback: Boolean = false,
        ): BusinessVenueApprovalStatus {
            val normalized = raw?.trim()?.lowercase(Locale.ROOT).orEmpty()
            return when (normalized) {
                "pending" -> PENDING
                "approved" -> APPROVED
                "rejected" -> REJECTED
                "deleted" -> DELETED
                else -> if (isActiveFallback) APPROVED else PENDING
            }
        }
    }
}

/** Jenis aksi kronologis pada koleksi `venue_histories`. */
enum class VenueHistoryAction(val firestoreValue: String) {
    CREATED("CREATED"),
    SUBMITTED("SUBMITTED"),
    EDITED("EDITED"),
    CANCELLED("CANCELLED"),
    DELETED("DELETED"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    ;

    companion object {
        fun fromFirestoreValue(raw: String?): VenueHistoryAction? {
            val normalized = raw?.trim()?.uppercase(Locale.ROOT).orEmpty()
            return entries.firstOrNull { it.firestoreValue == normalized }
        }
    }
}

/** Kategori filter status pada layar History Moderasi Admin. */
enum class VenueHistoryStatusFilter(val label: String) {
    ALL("Semua"),
    PENDING_ACC("Menunggu ACC"),
    APPROVED("Diterima"),
    REJECTED("Ditolak"),
}

/** Model venue milik akun bisnis dari koleksi Firestore `venues`. */
data class BusinessVenueItem(
    val id: String,
    val name: String,
    val sportCategory: String,
    val shortDescription: String,
    val description: String,
    val imageUrl: String,
    val latitude: Double,
    val longitude: Double,
    val address: String = "",
    val isActive: Boolean = false,
    val createdBy: String = "",
    val ownerName: String = "",
    val approvalStatus: BusinessVenueApprovalStatus = BusinessVenueApprovalStatus.PENDING,
    val rejectionReason: String = "",
    val createdAtMillis: Long = 0L,
    val approvedAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L,
    val operatingHours: String = "",
) {
    val coordinate: GeoCoordinate
        get() = GeoCoordinate(latitude = latitude, longitude = longitude)
}

/** Ringkasan jumlah status venue milik akun bisnis untuk ditampilkan di Profil. */
data class BusinessVenueSummary(
    val activeCount: Int = 0,
    val pendingCount: Int = 0,
    val rejectedCount: Int = 0,
) {
    val totalManagedCount: Int
        get() = activeCount + pendingCount + rejectedCount
}

/** Menghitung ringkasan jumlah venue aktif, menunggu ACC, dan ditolak secara murni. */
fun summarizeBusinessVenues(items: List<BusinessVenueItem>): BusinessVenueSummary =
    BusinessVenueSummary(
        activeCount = items.count {
            it.approvalStatus == BusinessVenueApprovalStatus.APPROVED && it.isActive
        },
        pendingCount = items.count {
            it.approvalStatus == BusinessVenueApprovalStatus.PENDING
        },
        rejectedCount = items.count {
            it.approvalStatus == BusinessVenueApprovalStatus.REJECTED
        },
    )

/** Model satu entri riwayat aktivitas & approval venue pada koleksi `venue_histories`. */
data class VenueHistoryItem(
    val id: String,
    val venueId: String,
    val venueName: String,
    val sportCategory: String,
    val ownerUid: String,
    val action: VenueHistoryAction,
    val actorUid: String,
    val actorName: String,
    val note: String = "",
    val createdAtMillis: Long = 0L,
)

/** Input form pengajuan / pengeditan lokasi oleh akun bisnis maupun Admin. */
data class BusinessVenueFormInput(
    val name: String = "",
    val sportCategory: String = "",
    val description: String = "",
    val address: String = "",
    val coordinate: GeoCoordinate? = null,
    val imageUrl: String = "",
    val hasPendingLocalPhoto: Boolean = false,
    val operatingHours: String = "",
)

/** Hasil validasi input form pengajuan / pengeditan lokasi. */
data class BusinessVenueFormValidationResult(
    val nameError: String? = null,
    val categoryError: String? = null,
    val descriptionError: String? = null,
    val addressError: String? = null,
    val coordinateError: String? = null,
    val photoError: String? = null,
    val operatingHoursError: String? = null,
) {
    val firstError: String?
        get() = nameError
            ?: categoryError
            ?: operatingHoursError
            ?: descriptionError
            ?: addressError
            ?: coordinateError
            ?: photoError

    val isValid: Boolean
        get() = firstError == null
}

fun isValidBusinessCoordinate(coordinate: GeoCoordinate): Boolean =
    coordinate.latitude.isFinite() &&
        coordinate.longitude.isFinite() &&
        coordinate.latitude in -90.0..90.0 &&
        coordinate.longitude in -180.0..180.0 &&
        !(coordinate.latitude == 0.0 && coordinate.longitude == 0.0)

fun isSupportedBusinessCategory(category: String): Boolean {
    val clean = category.trim()
    return clean.isNotEmpty() && BusinessVenueCategories.any { it.equals(clean, ignoreCase = true) }
}

fun canonicalBusinessCategory(category: String): String {
    val clean = category.trim()
    return BusinessVenueCategories.firstOrNull { it.equals(clean, ignoreCase = true) }
        ?: clean.take(BUSINESS_VENUE_CATEGORY_MAX_LENGTH)
}

fun isValidPhotoUrl(url: String): Boolean {
    val clean = url.trim()
    if (clean.isEmpty() || clean.length > BUSINESS_VENUE_IMAGE_URL_MAX_LENGTH) return false
    val lower = clean.lowercase(Locale.ROOT)
    return (lower.startsWith("https://") || lower.startsWith("http://")) &&
        !clean.any { it.isWhitespace() } &&
        clean.length > 10
}

/**
 * Memvalidasi input form Tambah / Edit Lokasi akun bisnis secara murni.
 * Setel [allowPendingLocalPhoto] = `true` saat validasi pra-upload di UI ketika foto lokal
 * sudah dipilih tetapi belum selesai diunggah ke Cloudinary.
 */
fun validateBusinessVenueForm(
    input: BusinessVenueFormInput,
    allowPendingLocalPhoto: Boolean = false,
): BusinessVenueFormValidationResult {
    val cleanName = input.name.trim()
    val cleanCategory = input.sportCategory.trim()
    val cleanDescription = input.description.trim()
    val cleanAddress = input.address.trim()
    val cleanPhotoUrl = input.imageUrl.trim()
    val collapsedOperatingHours = input.operatingHours.trim().replace(Regex("\\s+"), " ")
    val normalizedOperatingHours = normalizeOperatingHours(input.operatingHours)

    val nameError = when {
        cleanName.isEmpty() -> "Nama lokasi wajib diisi."
        cleanName.length < BUSINESS_VENUE_NAME_MIN_LENGTH ->
            "Nama lokasi minimal $BUSINESS_VENUE_NAME_MIN_LENGTH karakter."
        cleanName.length > BUSINESS_VENUE_NAME_MAX_LENGTH ->
            "Nama lokasi maksimal $BUSINESS_VENUE_NAME_MAX_LENGTH karakter."
        else -> null
    }

    val categoryError = when {
        cleanCategory.isEmpty() -> "Pilih kategori olahraga terlebih dahulu."
        !isSupportedBusinessCategory(cleanCategory) ->
            "Kategori olahraga harus dipilih dari daftar yang tersedia."
        else -> null
    }

    val wordCount = countVenueDescriptionWords(cleanDescription)
    val descriptionError = when {
        cleanDescription.isEmpty() -> "Deskripsi lokasi wajib diisi."
        cleanDescription.length < BUSINESS_VENUE_DESC_MIN_LENGTH ->
            "Deskripsi lokasi minimal $BUSINESS_VENUE_DESC_MIN_LENGTH karakter."
        !isVenueDescriptionWithinLimit(cleanDescription) -> when {
            wordCount > BUSINESS_VENUE_DESC_MAX_WORDS &&
                cleanDescription.length > BUSINESS_VENUE_DESC_MAX_LENGTH ->
                "Deskripsi lokasi maksimal $BUSINESS_VENUE_DESC_MAX_WORDS kata dan $BUSINESS_VENUE_DESC_MAX_LENGTH karakter."
            wordCount > BUSINESS_VENUE_DESC_MAX_WORDS ->
                "Deskripsi lokasi maksimal $BUSINESS_VENUE_DESC_MAX_WORDS kata."
            else ->
                "Deskripsi lokasi maksimal $BUSINESS_VENUE_DESC_MAX_LENGTH karakter."
        }
        else -> null
    }

    val operatingHoursError = when {
        normalizedOperatingHours.isEmpty() -> "Jam operasional wajib diisi."
        collapsedOperatingHours.length > BUSINESS_VENUE_OPERATING_HOURS_MAX_LENGTH ->
            "Jam operasional maksimal $BUSINESS_VENUE_OPERATING_HOURS_MAX_LENGTH karakter."
        else -> null
    }

    val addressError = if (cleanAddress.length > BUSINESS_VENUE_ADDRESS_MAX_LENGTH) {
        "Alamat maksimal $BUSINESS_VENUE_ADDRESS_MAX_LENGTH karakter."
    } else {
        null
    }

    val coordinateError = when {
        input.coordinate == null -> "Pilih titik lokasi di peta terlebih dahulu."
        !isValidBusinessCoordinate(input.coordinate) -> "Koordinat lokasi di peta tidak valid."
        else -> null
    }

    val photoError = when {
        allowPendingLocalPhoto && input.hasPendingLocalPhoto -> null
        cleanPhotoUrl.isEmpty() -> "Foto lokasi wajib dipilih terlebih dahulu."
        !isValidPhotoUrl(cleanPhotoUrl) -> "URL foto lokasi tidak valid."
        else -> null
    }

    return BusinessVenueFormValidationResult(
        nameError = nameError,
        categoryError = categoryError,
        descriptionError = descriptionError,
        addressError = addressError,
        coordinateError = coordinateError,
        photoError = photoError,
        operatingHoursError = operatingHoursError,
    )
}

/**
 * Payload pembaruan `users/{uid}` saat beralih ke Akun Bisnis (`role = "business"`).
 */
fun buildSwitchToBusinessRolePayload(
    businessName: String? = null,
): Map<String, Any> = buildMap {
    put("role", ACCOUNT_ROLE_BUSINESS)
    val cleanBusinessName = businessName?.trim()?.take(BUSINESS_NAME_MAX_LENGTH).orEmpty()
    if (cleanBusinessName.isNotEmpty()) {
        put("businessName", cleanBusinessName)
    }
    put("businessActivatedAt", FieldValue.serverTimestamp())
    put("updatedAt", FieldValue.serverTimestamp())
}

/**
 * Payload pembaruan `users/{uid}` saat kembali ke Akun Biasa (`role = "member"`).
 * Data venue & riwayat tetap aman tersimpan di Firestore.
 */
fun buildSwitchToRegularRolePayload(): Map<String, Any> = mapOf(
    "role" to ACCOUNT_ROLE_MEMBER,
    "updatedAt" to FieldValue.serverTimestamp(),
)

/**
 * Payload pembuatan dokumen baru pada `venues/{venueId}` oleh Akun Bisnis.
 * Status awal selalu `approvalStatus = "pending"` dan `isActive = false`.
 */
fun buildCreateBusinessVenuePayload(
    input: BusinessVenueFormInput,
    createdByUid: String,
    ownerName: String,
): Map<String, Any> {
    val coord = requireNotNull(input.coordinate) { "Koordinat lokasi wajib diisi." }
    val cleanName = input.name.trim().take(BUSINESS_VENUE_NAME_MAX_LENGTH)
    val cleanCategory = canonicalBusinessCategory(input.sportCategory)
    val cleanDescription = input.description.trim().take(BUSINESS_VENUE_DESC_MAX_LENGTH)
    val cleanShort = buildShortDescription(null, cleanDescription).take(300)
    val cleanAddress = input.address.trim().take(BUSINESS_VENUE_ADDRESS_MAX_LENGTH)
    val cleanOperatingHours = normalizeOperatingHours(input.operatingHours)
    val cleanImageUrl = input.imageUrl.trim().take(BUSINESS_VENUE_IMAGE_URL_MAX_LENGTH)
    val cleanCreator = createdByUid.trim().take(128)
    val cleanOwnerName = ownerName.trim().ifEmpty { "Pemilik Bisnis" }.take(BUSINESS_NAME_MAX_LENGTH)

    return mapOf(
        "name" to cleanName,
        "sportCategory" to cleanCategory,
        "shortDescription" to cleanShort,
        "description" to cleanDescription,
        "imageUrl" to cleanImageUrl,
        "latitude" to coord.latitude,
        "longitude" to coord.longitude,
        "address" to cleanAddress,
        "operatingHours" to cleanOperatingHours,
        "isActive" to false,
        "approvalStatus" to BusinessVenueApprovalStatus.PENDING.firestoreValue,
        "createdBy" to cleanCreator,
        "ownerName" to cleanOwnerName,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}

/**
 * Payload pembaruan dokumen `venues/{venueId}` saat pemilik mengedit lokasi aktif
 * atau mengajukan ulang lokasi yang ditolak.
 *
 * Selalu memindahkan status ke `pending` (`isActive = false`) dan menghapus metadata
 * persetujuan/penolakan sebelumnya melalui [FieldValue.delete].
 */
fun buildEditAndResubmitBusinessVenuePayload(
    input: BusinessVenueFormInput,
    ownerName: String? = null,
): Map<String, Any> {
    val coord = requireNotNull(input.coordinate) { "Koordinat lokasi wajib diisi." }
    val cleanName = input.name.trim().take(BUSINESS_VENUE_NAME_MAX_LENGTH)
    val cleanCategory = canonicalBusinessCategory(input.sportCategory)
    val cleanDescription = input.description.trim().take(BUSINESS_VENUE_DESC_MAX_LENGTH)
    val cleanShort = buildShortDescription(null, cleanDescription).take(300)
    val cleanAddress = input.address.trim().take(BUSINESS_VENUE_ADDRESS_MAX_LENGTH)
    val cleanOperatingHours = normalizeOperatingHours(input.operatingHours)
    val cleanImageUrl = input.imageUrl.trim().take(BUSINESS_VENUE_IMAGE_URL_MAX_LENGTH)
    val cleanOwnerName = ownerName?.trim()?.take(BUSINESS_NAME_MAX_LENGTH).orEmpty()

    return buildMap {
        put("name", cleanName)
        put("sportCategory", cleanCategory)
        put("shortDescription", cleanShort)
        put("description", cleanDescription)
        put("imageUrl", cleanImageUrl)
        put("latitude", coord.latitude)
        put("longitude", coord.longitude)
        put("address", cleanAddress)
        put("operatingHours", cleanOperatingHours)
        if (cleanOwnerName.isNotEmpty()) {
            put("ownerName", cleanOwnerName)
        }
        put("isActive", false)
        put("approvalStatus", BusinessVenueApprovalStatus.PENDING.firestoreValue)
        put("updatedAt", FieldValue.serverTimestamp())
        put("approvedAt", FieldValue.delete())
        put("reviewedByUid", FieldValue.delete())
        put("reviewedByName", FieldValue.delete())
        put("rejectionReason", FieldValue.delete())
    }
}

/**
 * Payload soft delete dokumen `venues/{venueId}` oleh pemilik bisnis.
 */
fun buildSoftDeleteBusinessVenuePayload(): Map<String, Any> = mapOf(
    "isActive" to false,
    "approvalStatus" to BusinessVenueApprovalStatus.DELETED.firestoreValue,
    "updatedAt" to FieldValue.serverTimestamp(),
)

/**
 * Payload append-only entri riwayat pada koleksi `venue_histories/{historyId}`.
 */
fun buildVenueHistoryPayload(
    venueId: String,
    venueName: String,
    sportCategory: String,
    ownerUid: String,
    action: VenueHistoryAction,
    actorUid: String,
    actorName: String,
    note: String = "",
): Map<String, Any> {
    val cleanNote = note.trim().take(BUSINESS_VENUE_HISTORY_NOTE_MAX_LENGTH)
    return buildMap {
        put("venueId", venueId.trim().take(128))
        put("venueName", venueName.trim().ifEmpty { "Lokasi" }.take(BUSINESS_VENUE_NAME_MAX_LENGTH))
        put("sportCategory", sportCategory.trim().ifEmpty { "Olahraga" }.take(BUSINESS_VENUE_CATEGORY_MAX_LENGTH))
        put("ownerUid", ownerUid.trim().take(128))
        put("action", action.firestoreValue)
        put("actorUid", actorUid.trim().take(128))
        put("actorName", actorName.trim().ifEmpty { "Pengguna" }.take(BUSINESS_NAME_MAX_LENGTH))
        if (cleanNote.isNotEmpty()) {
            put("note", cleanNote)
        }
        put("createdAt", FieldValue.serverTimestamp())
    }
}

/**
 * Parser defensif dokumen Firestore pada koleksi `venues`.
 * Backward-compatible terhadap dokumen lama yang belum memiliki field `approvalStatus`
 * dan mendukung koordinat baik `Number`/`String` maupun `GeoPoint` atau map bersarang.
 */
fun parseBusinessVenueFromMap(
    id: String,
    data: Map<String, Any?>,
): BusinessVenueItem? {
    val cleanId = id.trim()
    if (cleanId.isEmpty()) return null

    val name = firstNonBlank(data["name"], data["title"], data["venueName"]) ?: return null
    val coordinate = extractBusinessCoordinate(data) ?: return null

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
    val isActive = parseBoolean(data["isActive"], defaultValue = false)
    val approvalStatus = BusinessVenueApprovalStatus.fromFirestoreValue(
        raw = firstNonBlank(data["approvalStatus"]),
        isActiveFallback = isActive,
    )
    val createdBy = firstNonBlank(data["createdBy"], data["requestedByUid"]).orEmpty()
    val ownerName = firstNonBlank(
        data["ownerName"],
        data["businessName"],
        data["requestedByName"],
    ).orEmpty()
    val rejectionReason = firstNonBlank(data["rejectionReason"]).orEmpty()
    val createdAtMillis = parseMillis(data["createdAt"])
    val approvedAtMillis = parseMillis(data["approvedAt"] ?: data["reviewedAt"])
    val updatedAtMillis = parseMillis(data["updatedAt"]).let { updated ->
        if (updated > 0L) updated else createdAtMillis
    }

    return BusinessVenueItem(
        id = cleanId,
        name = name,
        sportCategory = sportCategory,
        shortDescription = shortDescription,
        description = description.ifEmpty { shortDescription },
        imageUrl = imageUrl,
        latitude = coordinate.latitude,
        longitude = coordinate.longitude,
        address = address,
        isActive = isActive,
        createdBy = createdBy,
        ownerName = ownerName,
        approvalStatus = approvalStatus,
        rejectionReason = rejectionReason,
        createdAtMillis = createdAtMillis,
        approvedAtMillis = approvedAtMillis,
        updatedAtMillis = updatedAtMillis,
        operatingHours = operatingHours,
    )
}

/**
 * Parser defensif dokumen Firestore pada koleksi `venue_histories`.
 */
fun parseVenueHistoryFromMap(
    id: String,
    data: Map<String, Any?>,
): VenueHistoryItem? {
    val cleanId = id.trim()
    if (cleanId.isEmpty()) return null

    val action = VenueHistoryAction.fromFirestoreValue(firstNonBlank(data["action"]))
        ?: return null
    val venueId = firstNonBlank(data["venueId"]).orEmpty()
    val venueName = firstNonBlank(data["venueName"]) ?: return null
    val sportCategory = firstNonBlank(data["sportCategory"]) ?: "Olahraga"
    val ownerUid = firstNonBlank(data["ownerUid"]).orEmpty()
    val actorUid = firstNonBlank(data["actorUid"]).orEmpty()
    val actorName = firstNonBlank(data["actorName"]) ?: "Sistem"
    val note = firstNonBlank(data["note"], data["rejectionReason"]).orEmpty()
    val createdAtMillis = parseMillis(data["createdAt"])

    return VenueHistoryItem(
        id = cleanId,
        venueId = venueId,
        venueName = venueName,
        sportCategory = sportCategory,
        ownerUid = ownerUid,
        action = action,
        actorUid = actorUid,
        actorName = actorName,
        note = note,
        createdAtMillis = createdAtMillis,
    )
}

/** Menyaring venue milik sendiri yang sudah disetujui dan aktif (untuk halaman `Atur Lokasi`). */
fun filterApprovedActiveVenues(
    items: List<BusinessVenueItem>,
): List<BusinessVenueItem> = items
    .filter { it.approvalStatus == BusinessVenueApprovalStatus.APPROVED && it.isActive }
    .sortedWith(
        compareByDescending<BusinessVenueItem> { maxOf(it.updatedAtMillis, it.approvedAtMillis, it.createdAtMillis) }
            .thenBy { it.name.lowercase(Locale.ROOT) },
    )

/** Menyaring venue milik sendiri yang berstatus `pending` atau `rejected` (untuk `Pengajuan Lokasi`). */
fun filterPendingOrRejectedVenues(
    items: List<BusinessVenueItem>,
): List<BusinessVenueItem> = items
    .filter {
        it.approvalStatus == BusinessVenueApprovalStatus.PENDING ||
            it.approvalStatus == BusinessVenueApprovalStatus.REJECTED
    }
    .sortedWith(
        compareByDescending<BusinessVenueItem> { maxOf(it.updatedAtMillis, it.createdAtMillis) }
            .thenBy { it.name.lowercase(Locale.ROOT) },
    )

/** Mengurutkan riwayat pengajuan dari yang terbaru ke terlama di sisi klien. */
fun sortHistoriesNewestFirst(
    items: List<VenueHistoryItem>,
): List<VenueHistoryItem> = items.sortedWith(
    compareByDescending<VenueHistoryItem> { it.createdAtMillis }
        .thenByDescending { it.id },
)

/**
 * Menentukan apakah entri riwayat [VenueHistoryAction.EDITED] merupakan edit langsung aktif
 * oleh Admin (bukan pengajuan ulang akun Business yang menunggu ACC).
 */
fun isAdminDirectEditHistory(item: VenueHistoryItem): Boolean {
    if (item.action != VenueHistoryAction.EDITED) return false
    val normalizedNote = item.note.trim().lowercase(Locale.ROOT)
    return normalizedNote.contains("diperbarui langsung oleh admin") ||
        normalizedNote.contains("diedit langsung oleh admin") ||
        normalizedNote.contains("tetap aktif")
}

/**
 * Memeriksa apakah satu entri [VenueHistoryItem] cocok dengan filter kategori status
 * pada layar History Moderasi Admin.
 */
fun matchesVenueHistoryStatusFilter(
    item: VenueHistoryItem,
    filter: VenueHistoryStatusFilter,
): Boolean = when (filter) {
    VenueHistoryStatusFilter.ALL -> true
    VenueHistoryStatusFilter.PENDING_ACC ->
        item.action == VenueHistoryAction.SUBMITTED ||
            (item.action == VenueHistoryAction.EDITED && !isAdminDirectEditHistory(item))
    VenueHistoryStatusFilter.APPROVED ->
        item.action == VenueHistoryAction.APPROVED ||
            item.action == VenueHistoryAction.CREATED ||
            isAdminDirectEditHistory(item)
    VenueHistoryStatusFilter.REJECTED ->
        item.action == VenueHistoryAction.REJECTED
}

/**
 * Memfilter daftar riwayat venue berdasarkan pencarian teks (nama lokasi, kategori, aktor,
 * dan catatan) serta [statusFilter], lalu mengurutkannya dari terbaru di atas di sisi klien.
 */
fun filterVenueHistories(
    items: List<VenueHistoryItem>,
    query: String = "",
    statusFilter: VenueHistoryStatusFilter = VenueHistoryStatusFilter.ALL,
): List<VenueHistoryItem> {
    val tokens = query.trim()
        .lowercase(Locale.ROOT)
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }

    val filtered = items.filter { item ->
        if (!matchesVenueHistoryStatusFilter(item, statusFilter)) {
            return@filter false
        }
        if (tokens.isEmpty()) {
            true
        } else {
            val searchable = buildString {
                append(item.venueName).append(' ')
                append(item.sportCategory).append(' ')
                append(item.actorName).append(' ')
                append(item.note)
            }.lowercase(Locale.ROOT)
            tokens.all { token -> searchable.contains(token) }
        }
    }
    return sortHistoriesNewestFirst(filtered)
}

private val IndonesianMonthNames = arrayOf(
    "Januari",
    "Februari",
    "Maret",
    "April",
    "Mei",
    "Juni",
    "Juli",
    "Agustus",
    "September",
    "Oktober",
    "November",
    "Desember",
)

/**
 * Memformat epoch millis menjadi tanggal berbahasa Indonesia, contoh `"11 November 2026"`.
 */
fun formatIndonesianDate(
    millis: Long,
    zoneId: ZoneId = ZoneId.systemDefault(),
    fallback: String = "-",
): String {
    if (millis <= 0L) return fallback
    val date = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
    val monthName = IndonesianMonthNames[date.monthValue - 1]
    return "${date.dayOfMonth} $monthName ${date.year}"
}

/**
 * Memformat epoch millis menjadi tanggal & jam berbahasa Indonesia, contoh `"11 November 2026, 14:30"`.
 */
fun formatIndonesianDateTime(
    millis: Long,
    zoneId: ZoneId = ZoneId.systemDefault(),
    fallback: String = "-",
): String {
    if (millis <= 0L) return fallback
    val dateTime = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDateTime()
    val monthName = IndonesianMonthNames[dateTime.monthValue - 1]
    val hour = dateTime.hour.toString().padStart(2, '0')
    val minute = dateTime.minute.toString().padStart(2, '0')
    return "${dateTime.dayOfMonth} $monthName ${dateTime.year}, $hour:$minute"
}

/** Data contoh khusus `@Preview` (tidak pernah ditulis ke Firestore). */
val SampleBusinessVenues: List<BusinessVenueItem> = listOf(
    BusinessVenueItem(
        id = "biz_venue_bolakuy",
        name = "BolaKuy Arena",
        sportCategory = "Sepak Bola",
        shortDescription = "Lapangan sepak bola & mini soccer ramah pemula di sekitar USU.",
        description = "BolaKuy Arena adalah lapangan sepak bola dan mini soccer yang nyaman " +
            "untuk komunitas pemula maupun sparring rutin sore hari di kawasan Medan Baru.",
        imageUrl = "https://images.unsplash.com/photo-1575361204480-aadea25e6e68?auto=format&fit=crop&w=800&q=80",
        latitude = 3.5605,
        longitude = 98.6584,
        address = "Jl. Dr. Mansyur No. 18, Medan Baru",
        isActive = true,
        createdBy = "preview_business_uid",
        ownerName = "BolaKuy Sport Club",
        approvalStatus = BusinessVenueApprovalStatus.APPROVED,
        createdAtMillis = 1_794_384_000_000L,
        approvedAtMillis = 1_794_470_400_000L,
        updatedAtMillis = 1_794_556_800_000L,
        operatingHours = "08:00 - 23:00",
    ),
    BusinessVenueItem(
        id = "biz_venue_shuttle",
        name = "Medan Shuttle Hall",
        sportCategory = "Badminton",
        shortDescription = "Arena bulu tangkis indoor 6 lapangan karpet nyaman untuk pemula.",
        description = "Medan Shuttle Hall menyediakan 6 lapangan bulu tangkis berkarpet standar " +
            "dengan pencahayaan merata dan area istirahat bersih untuk latihan bersama.",
        imageUrl = "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&w=800&q=80",
        latitude = 3.5682,
        longitude = 98.6615,
        address = "Jl. Jamin Ginting KM 4, Medan",
        isActive = false,
        createdBy = "preview_business_uid",
        ownerName = "BolaKuy Sport Club",
        approvalStatus = BusinessVenueApprovalStatus.PENDING,
        createdAtMillis = 1_795_000_000_000L,
        updatedAtMillis = 1_795_000_000_000L,
        operatingHours = "06:00 - 22:00",
    ),
    BusinessVenueItem(
        id = "biz_venue_gym",
        name = "KuyFit Studio",
        sportCategory = "Gym",
        shortDescription = "Studio kebugaran ramah pemula dengan kelas peregangan harian.",
        description = "Studio gym dengan peralatan beban dasar, treadmill, dan area stretching " +
            "khusus pemula yang ingin berlatih dengan nyaman tanpa tekanan.",
        imageUrl = "",
        latitude = DefaultUsuCoordinate.latitude,
        longitude = DefaultUsuCoordinate.longitude,
        address = "Jl. Setia Budi No. 45, Medan",
        isActive = false,
        createdBy = "preview_business_uid",
        ownerName = "BolaKuy Sport Club",
        approvalStatus = BusinessVenueApprovalStatus.REJECTED,
        rejectionReason = "Foto tampak depan lokasi kurang jelas, mohon unggah foto terbaru.",
        createdAtMillis = 1_794_800_000_000L,
        updatedAtMillis = 1_794_900_000_000L,
        operatingHours = "07:00 - 21:00",
    ),
)

/** Data riwayat contoh khusus `@Preview`. */
val SampleVenueHistories: List<VenueHistoryItem> = listOf(
    VenueHistoryItem(
        id = "hist_1",
        venueId = "biz_venue_shuttle",
        venueName = "Medan Shuttle Hall",
        sportCategory = "Badminton",
        ownerUid = "preview_business_uid",
        action = VenueHistoryAction.SUBMITTED,
        actorUid = "preview_business_uid",
        actorName = "BolaKuy Sport Club",
        note = "Pengajuan lokasi baru dikirim untuk ditinjau Admin.",
        createdAtMillis = 1_795_000_000_000L,
    ),
    VenueHistoryItem(
        id = "hist_2",
        venueId = "biz_venue_gym",
        venueName = "KuyFit Studio",
        sportCategory = "Gym",
        ownerUid = "preview_business_uid",
        action = VenueHistoryAction.REJECTED,
        actorUid = "admin_uid",
        actorName = "Admin OlahragaKuy",
        note = "Foto tampak depan lokasi kurang jelas, mohon unggah foto terbaru.",
        createdAtMillis = 1_794_900_000_000L,
    ),
    VenueHistoryItem(
        id = "hist_3",
        venueId = "biz_venue_bolakuy",
        venueName = "BolaKuy Arena",
        sportCategory = "Sepak Bola",
        ownerUid = "preview_business_uid",
        action = VenueHistoryAction.APPROVED,
        actorUid = "admin_uid",
        actorName = "Admin OlahragaKuy",
        note = "Lokasi disetujui dan tampil di peta umum.",
        createdAtMillis = 1_794_470_400_000L,
    ),
    VenueHistoryItem(
        id = "hist_4",
        venueId = "biz_venue_old_court",
        venueName = "Lapangan Basket Lama",
        sportCategory = "Basket",
        ownerUid = "preview_business_uid",
        action = VenueHistoryAction.DELETED,
        actorUid = "preview_business_uid",
        actorName = "BolaKuy Sport Club",
        note = "Lokasi dinonaktifkan oleh pemilik.",
        createdAtMillis = 1_794_200_000_000L,
    ),
)

private fun extractBusinessCoordinate(data: Map<String, Any?>): GeoCoordinate? {
    val directLat = parseDouble(data["latitude"] ?: data["lat"])
    val directLon = parseDouble(data["longitude"] ?: data["lng"] ?: data["lon"])
    if (directLat != null && directLon != null) {
        val coord = GeoCoordinate(directLat, directLon)
        if (isValidBusinessCoordinate(coord)) return coord
    }

    val nestedCandidates = listOf(data["location"], data["geoPoint"], data["coordinate"], data["coordinates"])
    for (candidate in nestedCandidates) {
        when (candidate) {
            is GeoPoint -> {
                val coord = GeoCoordinate(candidate.latitude, candidate.longitude)
                if (isValidBusinessCoordinate(coord)) return coord
            }
            is Map<*, *> -> {
                val lat = parseDouble(candidate["latitude"] ?: candidate["lat"])
                val lon = parseDouble(candidate["longitude"] ?: candidate["lng"] ?: candidate["lon"])
                if (lat != null && lon != null) {
                    val coord = GeoCoordinate(lat, lon)
                    if (isValidBusinessCoordinate(coord)) return coord
                }
            }
        }
    }
    return null
}

private fun parseDouble(value: Any?): Double? = when (value) {
    is Number -> value.toDouble()
    is String -> value.trim().replace(',', '.').toDoubleOrNull()
    else -> null
}

private fun parseBoolean(value: Any?, defaultValue: Boolean): Boolean = when (value) {
    is Boolean -> value
    is String -> when (value.trim().lowercase(Locale.ROOT)) {
        "true", "1" -> true
        "false", "0" -> false
        else -> defaultValue
    }
    else -> defaultValue
}

private fun parseMillis(value: Any?): Long = when (value) {
    is Timestamp -> value.toDate().time
    is Number -> value.toLong()
    else -> 0L
}

private fun firstNonBlank(vararg values: Any?): String? =
    values.firstNotNullOfOrNull { raw ->
        (raw as? String)?.trim()?.takeIf { it.isNotEmpty() }
    }
