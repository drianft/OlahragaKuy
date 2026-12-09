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
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStrings
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.BusinessStringsId
import com.example.olahragakuy.ui.i18n.business
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.GeoPoint
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

const val BUSINESS_VENUES_COLLECTION = "venues"
const val VENUE_HISTORIES_COLLECTION = "venue_histories"
const val BUSINESS_NAME_REQUESTS_COLLECTION = "business_name_requests"
const val VENUE_CLAIM_REQUESTS_COLLECTION = "venue_claim_requests"

const val PENDING_EDIT_STATUS_PENDING = "pending"
const val PENDING_EDIT_STATUS_REJECTED = "rejected"

const val ACCOUNT_ROLE_MEMBER = "member"
const val ACCOUNT_ROLE_BUSINESS = "business"
const val ACCOUNT_ROLE_ADMIN = "admin"

const val BUSINESS_NAME_MAX_LENGTH = 100
const val BUSINESS_NAME_REQUEST_REASON_MAX_LENGTH = 300
const val BUSINESS_NAME_REJECTION_REASON_MAX_LENGTH = 500
const val VENUE_CLAIM_PROOF_MIN_LENGTH = 10
const val VENUE_CLAIM_PROOF_MAX_LENGTH = 500
const val VENUE_CLAIM_PROOF_IMAGE_URL_MAX_LENGTH = 1000
const val VENUE_CLAIM_REJECTION_REASON_MAX_LENGTH = 500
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

/**
 * Exception khusus yang dilempar di dalam blok `Firestore.runTransaction` saat status dokumen
 * di server sudah berubah oleh pihak lain (konflik concurrency / anti-race condition).
 */
class VenueTransactionConflictException(message: String) : IllegalStateException(message)

/**
 * Menelusuri rantai `cause` dari [error] untuk mengambil pesan ramah berbahasa Indonesia
 * dari [VenueTransactionConflictException] jika kegagalan transaksi disebabkan oleh konflik status.
 */
fun extractTransactionConflictMessage(error: Throwable?): String? {
    var current: Throwable? = error
    var depth = 0
    while (current != null && depth < 12) {
        if (current is VenueTransactionConflictException) {
            return current.message?.trim()?.takeIf { it.isNotEmpty() }
        }
        val next = current.cause
        if (next === current) break
        current = next
        depth++
    }
    return null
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
    CLAIMED("CLAIMED"),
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

/** Label filter riwayat terlokalisasi untuk tampilan UI (nilai [VenueHistoryStatusFilter.label] tetap kanonis). */
fun VenueHistoryStatusFilter.localizedLabel(strings: AppStrings): String = when (this) {
    VenueHistoryStatusFilter.ALL -> strings.business.historyFilterAll
    VenueHistoryStatusFilter.PENDING_ACC -> strings.business.historyFilterPending
    VenueHistoryStatusFilter.APPROVED -> strings.business.historyFilterApproved
    VenueHistoryStatusFilter.REJECTED -> strings.business.historyFilterRejected
}

/** Draft perubahan lokasi aktif milik akun bisnis yang menunggu persetujuan Admin. */
data class BusinessVenuePendingEdit(
    val name: String,
    val sportCategory: String,
    val shortDescription: String,
    val description: String,
    val imageUrl: String,
    val latitude: Double,
    val longitude: Double,
    val address: String = "",
    val operatingHours: String = "",
    val submittedAtMillis: Long = 0L,
) {
    val coordinate: GeoCoordinate
        get() = GeoCoordinate(latitude = latitude, longitude = longitude)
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
    val hasPendingEdit: Boolean = false,
    val pendingEditStatus: String = "",
    val pendingEditRejectionReason: String = "",
    val pendingEdit: BusinessVenuePendingEdit? = null,
) {
    val coordinate: GeoCoordinate
        get() = GeoCoordinate(latitude = latitude, longitude = longitude)

    val isActiveWithPendingEdit: Boolean
        get() = approvalStatus == BusinessVenueApprovalStatus.APPROVED && isActive && hasPendingEdit

    val isActiveWithRejectedEdit: Boolean
        get() = approvalStatus == BusinessVenueApprovalStatus.APPROVED &&
            isActive &&
            !hasPendingEdit &&
            pendingEditStatus.equals(PENDING_EDIT_STATUS_REJECTED, ignoreCase = true)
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

/** Menghitung ringkasan jumlah venue aktif, menunggu ACC (termasuk draft edit), dan ditolak. */
fun summarizeBusinessVenues(items: List<BusinessVenueItem>): BusinessVenueSummary =
    BusinessVenueSummary(
        activeCount = items.count {
            it.approvalStatus == BusinessVenueApprovalStatus.APPROVED && it.isActive
        },
        pendingCount = items.count {
            it.approvalStatus == BusinessVenueApprovalStatus.PENDING || it.isActiveWithPendingEdit
        },
        rejectedCount = items.count {
            it.approvalStatus == BusinessVenueApprovalStatus.REJECTED || it.isActiveWithRejectedEdit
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
    language: AppLanguage = AppLanguage.ID,
): BusinessVenueFormValidationResult {
    val strings = AppStringsProvider.get(language).business
    val cleanName = input.name.trim()
    val cleanCategory = input.sportCategory.trim()
    val cleanDescription = input.description.trim()
    val cleanAddress = input.address.trim()
    val cleanPhotoUrl = input.imageUrl.trim()
    val collapsedOperatingHours = input.operatingHours.trim().replace(Regex("\\s+"), " ")
    val normalizedOperatingHours = normalizeOperatingHours(input.operatingHours)

    val nameError = when {
        cleanName.isEmpty() -> strings.errVenueNameRequired
        cleanName.length < BUSINESS_VENUE_NAME_MIN_LENGTH ->
            strings.formatVenueNameMinLength(BUSINESS_VENUE_NAME_MIN_LENGTH)
        cleanName.length > BUSINESS_VENUE_NAME_MAX_LENGTH ->
            strings.formatVenueNameMaxLength(BUSINESS_VENUE_NAME_MAX_LENGTH)
        else -> null
    }

    val categoryError = when {
        cleanCategory.isEmpty() -> strings.errCategoryRequired
        !isSupportedBusinessCategory(cleanCategory) ->
            strings.errCategoryUnsupported
        else -> null
    }

    val wordCount = countVenueDescriptionWords(cleanDescription)
    val descriptionError = when {
        cleanDescription.isEmpty() -> strings.errDescriptionRequired
        cleanDescription.length < BUSINESS_VENUE_DESC_MIN_LENGTH ->
            strings.formatDescriptionMinLength(BUSINESS_VENUE_DESC_MIN_LENGTH)
        !isVenueDescriptionWithinLimit(cleanDescription) -> when {
            wordCount > BUSINESS_VENUE_DESC_MAX_WORDS &&
                cleanDescription.length > BUSINESS_VENUE_DESC_MAX_LENGTH ->
                strings.formatDescriptionMaxWordsAndChars(
                    BUSINESS_VENUE_DESC_MAX_WORDS,
                    BUSINESS_VENUE_DESC_MAX_LENGTH,
                )
            wordCount > BUSINESS_VENUE_DESC_MAX_WORDS ->
                strings.formatDescriptionMaxWords(BUSINESS_VENUE_DESC_MAX_WORDS)
            else ->
                strings.formatDescriptionMaxChars(BUSINESS_VENUE_DESC_MAX_LENGTH)
        }
        else -> null
    }

    val operatingHoursError = when {
        normalizedOperatingHours.isEmpty() -> strings.errOperatingHoursRequired
        collapsedOperatingHours.length > BUSINESS_VENUE_OPERATING_HOURS_MAX_LENGTH ->
            strings.formatOperatingHoursMaxLength(BUSINESS_VENUE_OPERATING_HOURS_MAX_LENGTH)
        else -> null
    }

    val addressError = if (cleanAddress.length > BUSINESS_VENUE_ADDRESS_MAX_LENGTH) {
        strings.formatAddressMaxLength(BUSINESS_VENUE_ADDRESS_MAX_LENGTH)
    } else {
        null
    }

    val coordinateError = when {
        input.coordinate == null -> strings.errCoordinateRequired
        !isValidBusinessCoordinate(input.coordinate) -> strings.errCoordinateInvalid
        else -> null
    }

    val photoError = when {
        allowPendingLocalPhoto && input.hasPendingLocalPhoto -> null
        cleanPhotoUrl.isEmpty() -> strings.errPhotoRequired
        !isValidPhotoUrl(cleanPhotoUrl) -> strings.errPhotoUrlInvalid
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
 * Hanya menyertakan key `"businessName"` apabila [businessName] baru diberikan (saat aktivasi
 * pertama). Jika nama bisnis sudah terkunci sebelumnya, kirim `null`/kosong agar key
 * `"businessName"` tidak dikirim dan lolos aturan lock di `firestore.rules`.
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
 * Payload pembaruan dokumen `venues/{venueId}` saat pemilik mengedit ulang lokasi baru
 * yang berstatus `pending` atau `rejected` (`isActive = false`).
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
 * Payload pengajuan edit draft (`pendingEdit`) pada lokasi aktif (`approved`, `isActive == true`).
 * Field utama venue live tidak disentuh sama sekali agar tetap tampil di peta sambil menunggu ACC Admin.
 */
fun buildSubmitPendingEditVenuePayload(
    input: BusinessVenueFormInput,
): Map<String, Any> {
    val coord = requireNotNull(input.coordinate) { "Koordinat lokasi wajib diisi." }
    val cleanName = input.name.trim().take(BUSINESS_VENUE_NAME_MAX_LENGTH)
    val cleanCategory = canonicalBusinessCategory(input.sportCategory)
    val cleanDescription = input.description.trim().take(BUSINESS_VENUE_DESC_MAX_LENGTH)
    val cleanShort = buildShortDescription(null, cleanDescription).take(300)
    val cleanAddress = input.address.trim().take(BUSINESS_VENUE_ADDRESS_MAX_LENGTH)
    val cleanOperatingHours = normalizeOperatingHours(input.operatingHours)
    val cleanImageUrl = input.imageUrl.trim().take(BUSINESS_VENUE_IMAGE_URL_MAX_LENGTH)

    val pendingEditMap = mapOf<String, Any>(
        "name" to cleanName,
        "sportCategory" to cleanCategory,
        "shortDescription" to cleanShort,
        "description" to cleanDescription,
        "imageUrl" to cleanImageUrl,
        "latitude" to coord.latitude,
        "longitude" to coord.longitude,
        "location" to GeoPoint(coord.latitude, coord.longitude),
        "address" to cleanAddress,
        "operatingHours" to cleanOperatingHours,
        "submittedAt" to FieldValue.serverTimestamp(),
    )

    return mapOf(
        "pendingEdit" to pendingEditMap,
        "hasPendingEdit" to true,
        "pendingEditStatus" to PENDING_EDIT_STATUS_PENDING,
        "pendingEditRejectionReason" to FieldValue.delete(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}

/**
 * Payload pembatalan draft edit (`Cancel Edit`) pada lokasi aktif oleh akun bisnis.
 * Menghapus draft `pendingEdit` dan membiarkan data lokasi aktif tetap utuh.
 */
fun buildCancelPendingEditVenuePayload(): Map<String, Any> = mapOf(
    "hasPendingEdit" to false,
    "pendingEdit" to FieldValue.delete(),
    "pendingEditStatus" to FieldValue.delete(),
    "pendingEditRejectionReason" to FieldValue.delete(),
    "updatedAt" to FieldValue.serverTimestamp(),
)

/**
 * Payload soft delete dokumen `venues/{venueId}` oleh pemilik bisnis.
 * Sekaligus membersihkan draft `pendingEdit` (jika ada) agar tidak tersisa di antrean moderasi.
 */
fun buildSoftDeleteBusinessVenuePayload(): Map<String, Any> = mapOf(
    "isActive" to false,
    "approvalStatus" to BusinessVenueApprovalStatus.DELETED.firestoreValue,
    "hasPendingEdit" to false,
    "pendingEdit" to FieldValue.delete(),
    "pendingEditStatus" to FieldValue.delete(),
    "pendingEditRejectionReason" to FieldValue.delete(),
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
    val hasPendingEdit = parseBoolean(data["hasPendingEdit"], defaultValue = false)
    val pendingEditStatus = firstNonBlank(data["pendingEditStatus"])
        ?.lowercase(Locale.ROOT)
        .orEmpty()
    val pendingEditRejectionReason = firstNonBlank(data["pendingEditRejectionReason"]).orEmpty()
    val pendingEdit = parseBusinessVenuePendingEditFromMap(data["pendingEdit"])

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
        hasPendingEdit = hasPendingEdit,
        pendingEditStatus = pendingEditStatus,
        pendingEditRejectionReason = pendingEditRejectionReason,
        pendingEdit = pendingEdit,
    )
}

/**
 * Parser defensif untuk sub-map `pendingEdit` pada dokumen `venues/{venueId}`.
 */
fun parseBusinessVenuePendingEditFromMap(raw: Any?): BusinessVenuePendingEdit? {
    val rawMap = raw as? Map<*, *> ?: return null
    val data = rawMap.entries.associate { (k, v) -> k.toString() to v }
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
    val submittedAtMillis = parseMillis(data["submittedAt"])

    return BusinessVenuePendingEdit(
        name = name,
        sportCategory = sportCategory,
        shortDescription = shortDescription,
        description = description.ifEmpty { shortDescription },
        imageUrl = imageUrl,
        latitude = coordinate.latitude,
        longitude = coordinate.longitude,
        address = address,
        operatingHours = operatingHours,
        submittedAtMillis = submittedAtMillis,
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

/**
 * Menyaring venue milik sendiri yang masuk tab `Pengajuan Lokasi`:
 * - Pengajuan venue baru berstatus `pending` atau `rejected`
 * - Venue aktif (`approved` & `isActive`) yang memiliki draft edit (`hasPendingEdit == true`
 *   atau `pendingEditStatus == "rejected"`).
 */
fun filterPendingOrRejectedVenues(
    items: List<BusinessVenueItem>,
): List<BusinessVenueItem> = items
    .filter {
        it.approvalStatus == BusinessVenueApprovalStatus.PENDING ||
            it.approvalStatus == BusinessVenueApprovalStatus.REJECTED ||
            it.isActiveWithPendingEdit ||
            it.isActiveWithRejectedEdit
    }
    .sortedWith(
        compareByDescending<BusinessVenueItem> {
            maxOf(it.pendingEdit?.submittedAtMillis ?: 0L, it.updatedAtMillis, it.createdAtMillis)
        }.thenBy { it.name.lowercase(Locale.ROOT) },
    )

/** Status moderasi pengajuan ubah nama bisnis pada koleksi `business_name_requests`. */
enum class BusinessNameRequestStatus(val firestoreValue: String) {
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    ;

    companion object {
        fun fromFirestoreValue(raw: String?): BusinessNameRequestStatus? {
            val normalized = raw?.trim()?.uppercase(Locale.ROOT).orEmpty()
            return entries.firstOrNull { it.firestoreValue == normalized }
        }
    }
}

/** Label status pengajuan ubah nama bisnis terlokalisasi untuk UI. */
fun BusinessNameRequestStatus.localizedLabel(strings: AppStrings): String = when (this) {
    BusinessNameRequestStatus.PENDING -> strings.business.statusPending
    BusinessNameRequestStatus.APPROVED -> strings.business.statusApproved
    BusinessNameRequestStatus.REJECTED -> strings.business.statusRejected
}

/** Model satu dokumen pengajuan ubah nama bisnis pada koleksi `business_name_requests`. */
data class BusinessNameChangeRequest(
    val id: String,
    val userId: String,
    val userDisplayName: String = "",
    val currentBusinessName: String,
    val requestedBusinessName: String,
    val reason: String = "",
    val status: BusinessNameRequestStatus = BusinessNameRequestStatus.PENDING,
    val rejectionReason: String = "",
    val reviewedByUid: String = "",
    val reviewedByName: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L,
)

/** Hasil validasi input form pengajuan ubah nama bisnis. */
data class BusinessNameChangeValidationResult(
    val requestedNameError: String? = null,
    val reasonError: String? = null,
) {
    val firstError: String?
        get() = requestedNameError ?: reasonError

    val isValid: Boolean
        get() = firstError == null
}

/**
 * Memvalidasi input pengajuan ubah nama bisnis secara murni:
 * wajib diisi, maks 100 karakter, tidak boleh sama (case-insensitive) dengan nama saat ini,
 * dan alasan opsional maks 300 karakter.
 */
fun validateBusinessNameChangeInput(
    currentName: String,
    requestedName: String,
    reason: String = "",
    language: AppLanguage = AppLanguage.ID,
): BusinessNameChangeValidationResult {
    val strings = AppStringsProvider.get(language).business
    val cleanCurrent = currentName.trim()
    val cleanRequested = requestedName.trim()
    val cleanReason = reason.trim()

    val requestedNameError = when {
        cleanRequested.isEmpty() -> strings.errBusinessNameRequired
        cleanRequested.length > BUSINESS_NAME_MAX_LENGTH ->
            strings.formatBusinessNameMaxLength(BUSINESS_NAME_MAX_LENGTH)
        cleanCurrent.isNotEmpty() && cleanRequested.equals(cleanCurrent, ignoreCase = true) ->
            strings.errBusinessNameSameAsCurrent
        else -> null
    }

    val reasonError = if (cleanReason.length > BUSINESS_NAME_REQUEST_REASON_MAX_LENGTH) {
        strings.formatBusinessNameReasonMaxLength(BUSINESS_NAME_REQUEST_REASON_MAX_LENGTH)
    } else {
        null
    }

    return BusinessNameChangeValidationResult(
        requestedNameError = requestedNameError,
        reasonError = reasonError,
    )
}

/** Parser defensif dokumen Firestore pada koleksi `business_name_requests`. */
fun parseBusinessNameRequestFromMap(
    id: String,
    data: Map<String, Any?>,
): BusinessNameChangeRequest? {
    val cleanId = id.trim()
    if (cleanId.isEmpty()) return null

    val userId = firstNonBlank(data["userId"]).orEmpty()
    if (userId.isEmpty()) return null

    val currentBusinessName = firstNonBlank(data["currentBusinessName"]) ?: return null
    val requestedBusinessName = firstNonBlank(data["requestedBusinessName"]) ?: return null
    val status = BusinessNameRequestStatus.fromFirestoreValue(firstNonBlank(data["status"]))
        ?: BusinessNameRequestStatus.PENDING
    val userDisplayName = firstNonBlank(data["userDisplayName"]).orEmpty()
    val reason = firstNonBlank(data["reason"]).orEmpty()
    val rejectionReason = firstNonBlank(data["rejectionReason"]).orEmpty()
    val reviewedByUid = firstNonBlank(data["reviewedByUid"]).orEmpty()
    val reviewedByName = firstNonBlank(data["reviewedByName"]).orEmpty()
    val createdAtMillis = parseMillis(data["createdAt"])
    val updatedAtMillis = parseMillis(data["updatedAt"]).let { updated ->
        if (updated > 0L) updated else createdAtMillis
    }

    return BusinessNameChangeRequest(
        id = cleanId,
        userId = userId,
        userDisplayName = userDisplayName,
        currentBusinessName = currentBusinessName,
        requestedBusinessName = requestedBusinessName,
        reason = reason,
        status = status,
        rejectionReason = rejectionReason,
        reviewedByUid = reviewedByUid,
        reviewedByName = reviewedByName,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis,
    )
}

/** Mengurutkan daftar pengajuan ubah nama bisnis dari terbaru ke terlama di sisi klien. */
fun sortBusinessNameRequestsNewestFirst(
    items: List<BusinessNameChangeRequest>,
): List<BusinessNameChangeRequest> = items.sortedWith(
    compareByDescending<BusinessNameChangeRequest> { maxOf(it.createdAtMillis, it.updatedAtMillis) }
        .thenByDescending { it.id },
)

/** Payload pembuatan pengajuan baru pada `business_name_requests/{requestId}` oleh akun bisnis. */
fun buildCreateBusinessNameRequestPayload(
    userId: String,
    userDisplayName: String,
    currentBusinessName: String,
    requestedBusinessName: String,
    reason: String = "",
): Map<String, Any> {
    val cleanDisplayName = userDisplayName.trim().take(BUSINESS_NAME_MAX_LENGTH)
    val cleanReason = reason.trim().take(BUSINESS_NAME_REQUEST_REASON_MAX_LENGTH)
    return buildMap {
        put("userId", userId.trim().take(128))
        if (cleanDisplayName.isNotEmpty()) {
            put("userDisplayName", cleanDisplayName)
        }
        put("currentBusinessName", currentBusinessName.trim().take(BUSINESS_NAME_MAX_LENGTH))
        put("requestedBusinessName", requestedBusinessName.trim().take(BUSINESS_NAME_MAX_LENGTH))
        if (cleanReason.isNotEmpty()) {
            put("reason", cleanReason)
        }
        put("status", BusinessNameRequestStatus.PENDING.firestoreValue)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

/** Payload persetujuan (ACC) pengajuan ubah nama bisnis oleh Admin. */
fun buildApproveBusinessNameRequestPayload(
    adminUid: String,
    adminName: String,
): Map<String, Any> = mapOf(
    "status" to BusinessNameRequestStatus.APPROVED.firestoreValue,
    "reviewedByUid" to adminUid.trim().take(128),
    "reviewedByName" to adminName.trim().ifEmpty { "Admin" }.take(BUSINESS_NAME_MAX_LENGTH),
    "rejectionReason" to FieldValue.delete(),
    "updatedAt" to FieldValue.serverTimestamp(),
)

/** Payload penolakan pengajuan ubah nama bisnis oleh Admin dengan alasan wajib. */
fun buildRejectBusinessNameRequestPayload(
    adminUid: String,
    adminName: String,
    rejectionReason: String,
): Map<String, Any> = mapOf(
    "status" to BusinessNameRequestStatus.REJECTED.firestoreValue,
    "reviewedByUid" to adminUid.trim().take(128),
    "reviewedByName" to adminName.trim().ifEmpty { "Admin" }.take(BUSINESS_NAME_MAX_LENGTH),
    "rejectionReason" to rejectionReason.trim().take(BUSINESS_NAME_REJECTION_REASON_MAX_LENGTH),
    "updatedAt" to FieldValue.serverTimestamp(),
)

/** Status moderasi klaim kepemilikan venue pada koleksi `venue_claim_requests`. */
enum class VenueClaimRequestStatus(val firestoreValue: String) {
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    CANCELLED("CANCELLED"),
    ;

    companion object {
        fun fromFirestoreValue(raw: String?): VenueClaimRequestStatus? {
            val normalized = raw?.trim()?.uppercase(Locale.ROOT).orEmpty()
            return entries.firstOrNull { it.firestoreValue == normalized }
        }
    }
}

/** Label status pengajuan klaim lokasi terlokalisasi untuk UI. */
fun VenueClaimRequestStatus.localizedLabel(strings: AppStrings): String = when (this) {
    VenueClaimRequestStatus.PENDING -> strings.business.statusPending
    VenueClaimRequestStatus.APPROVED -> strings.business.statusApproved
    VenueClaimRequestStatus.REJECTED -> strings.business.statusRejected
    VenueClaimRequestStatus.CANCELLED -> strings.business.statusCancelled
}

/** Model satu dokumen klaim venue buatan Admin (`Unclaimed` -> `Business`). */
data class VenueClaimRequestItem(
    val id: String,
    val venueId: String,
    val venueName: String,
    val sportCategory: String,
    val claimantUid: String,
    val claimantName: String,
    val claimantBusinessName: String,
    val proofNote: String,
    val proofImageUrl: String = "",
    val status: VenueClaimRequestStatus = VenueClaimRequestStatus.PENDING,
    val rejectionReason: String = "",
    val reviewedByUid: String = "",
    val reviewedByName: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L,
)

/** Hasil validasi input form klaim lokasi oleh Akun Bisnis. */
data class VenueClaimValidationResult(
    val proofNoteError: String? = null,
    val proofImageUrlError: String? = null,
) {
    val firstError: String?
        get() = proofNoteError ?: proofImageUrlError

    val isValid: Boolean
        get() = firstError == null
}

/**
 * Memvalidasi input klaim lokasi secara murni:
 * - [proofNote] (catatan verifikasi & kontak WhatsApp) wajib 10..500 karakter.
 * - [proofImageUrl] opsional; bila diisi harus URL valid maksimal 1000 karakter.
 */
fun validateVenueClaimInput(
    proofNote: String,
    proofImageUrl: String = "",
    language: AppLanguage = AppLanguage.ID,
): VenueClaimValidationResult {
    val strings = AppStringsProvider.get(language).business
    val cleanNote = proofNote.trim()
    val cleanImageUrl = proofImageUrl.trim()

    val proofNoteError = when {
        cleanNote.isEmpty() -> strings.errClaimProofNoteRequired
        cleanNote.length < VENUE_CLAIM_PROOF_MIN_LENGTH ->
            strings.formatClaimProofNoteMinLength(VENUE_CLAIM_PROOF_MIN_LENGTH)
        cleanNote.length > VENUE_CLAIM_PROOF_MAX_LENGTH ->
            strings.formatClaimProofNoteMaxLength(VENUE_CLAIM_PROOF_MAX_LENGTH)
        else -> null
    }

    val proofImageUrlError = when {
        cleanImageUrl.isEmpty() -> null
        cleanImageUrl.length > VENUE_CLAIM_PROOF_IMAGE_URL_MAX_LENGTH ->
            strings.formatClaimProofImageMaxLength(VENUE_CLAIM_PROOF_IMAGE_URL_MAX_LENGTH)
        !isValidPhotoUrl(cleanImageUrl) -> strings.errClaimProofImageInvalid
        else -> null
    }

    return VenueClaimValidationResult(
        proofNoteError = proofNoteError,
        proofImageUrlError = proofImageUrlError,
    )
}

/** Parser defensif dokumen Firestore pada koleksi `venue_claim_requests`. */
fun parseVenueClaimRequestFromMap(
    id: String,
    data: Map<String, Any?>,
): VenueClaimRequestItem? {
    val cleanId = id.trim()
    if (cleanId.isEmpty()) return null

    val venueId = firstNonBlank(data["venueId"]) ?: return null
    val venueName = firstNonBlank(data["venueName"]) ?: return null
    val claimantUid = firstNonBlank(data["claimantUid"]) ?: return null

    val sportCategory = firstNonBlank(data["sportCategory"]) ?: "Olahraga"
    val claimantName = firstNonBlank(data["claimantName"]) ?: "Pemilik Bisnis"
    val claimantBusinessName = firstNonBlank(data["claimantBusinessName"]) ?: claimantName
    val proofNote = firstNonBlank(data["proofNote"]).orEmpty()
    val proofImageUrl = firstNonBlank(data["proofImageUrl"]).orEmpty()
    val status = VenueClaimRequestStatus.fromFirestoreValue(firstNonBlank(data["status"]))
        ?: VenueClaimRequestStatus.PENDING
    val rejectionReason = firstNonBlank(data["rejectionReason"]).orEmpty()
    val reviewedByUid = firstNonBlank(data["reviewedByUid"]).orEmpty()
    val reviewedByName = firstNonBlank(data["reviewedByName"]).orEmpty()
    val createdAtMillis = parseMillis(data["createdAt"])
    val updatedAtMillis = parseMillis(data["updatedAt"]).let { updated ->
        if (updated > 0L) updated else createdAtMillis
    }

    return VenueClaimRequestItem(
        id = cleanId,
        venueId = venueId,
        venueName = venueName,
        sportCategory = sportCategory,
        claimantUid = claimantUid,
        claimantName = claimantName,
        claimantBusinessName = claimantBusinessName,
        proofNote = proofNote,
        proofImageUrl = proofImageUrl,
        status = status,
        rejectionReason = rejectionReason,
        reviewedByUid = reviewedByUid,
        reviewedByName = reviewedByName,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis,
    )
}

/** Mengurutkan daftar klaim venue dari terbaru ke terlama di sisi klien. */
fun sortVenueClaimRequestsNewestFirst(
    items: List<VenueClaimRequestItem>,
): List<VenueClaimRequestItem> = items.sortedWith(
    compareByDescending<VenueClaimRequestItem> { maxOf(it.updatedAtMillis, it.createdAtMillis) }
        .thenByDescending { it.id },
)

/** Menghitung jumlah klaim berstatus `PENDING` untuk badge pengajuan/moderasi. */
fun countPendingVenueClaims(
    items: List<VenueClaimRequestItem>,
): Int = items.count { it.status == VenueClaimRequestStatus.PENDING }

/** Payload pembuatan pengajuan klaim baru pada `venue_claim_requests/{claimId}` oleh Akun Bisnis. */
fun buildCreateVenueClaimPayload(
    venueId: String,
    venueName: String,
    sportCategory: String,
    claimantUid: String,
    claimantName: String,
    claimantBusinessName: String,
    proofNote: String,
    proofImageUrl: String = "",
): Map<String, Any> {
    val cleanClaimantName = claimantName.trim().ifEmpty { "Pemilik Bisnis" }.take(BUSINESS_NAME_MAX_LENGTH)
    val cleanBusinessName = claimantBusinessName.trim().ifEmpty { cleanClaimantName }.take(BUSINESS_NAME_MAX_LENGTH)
    return mapOf(
        "venueId" to venueId.trim().take(128),
        "venueName" to venueName.trim().ifEmpty { "Lokasi" }.take(BUSINESS_VENUE_NAME_MAX_LENGTH),
        "sportCategory" to sportCategory.trim().ifEmpty { "Olahraga" }.take(BUSINESS_VENUE_CATEGORY_MAX_LENGTH),
        "claimantUid" to claimantUid.trim().take(128),
        "claimantName" to cleanClaimantName,
        "claimantBusinessName" to cleanBusinessName,
        "proofNote" to proofNote.trim().take(VENUE_CLAIM_PROOF_MAX_LENGTH),
        "proofImageUrl" to proofImageUrl.trim().take(VENUE_CLAIM_PROOF_IMAGE_URL_MAX_LENGTH),
        "status" to VenueClaimRequestStatus.PENDING.firestoreValue,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}

/** Payload pembatalan klaim `PENDING` -> `CANCELLED` oleh Akun Bisnis pengaju. */
fun buildCancelVenueClaimPayload(): Map<String, Any> = mapOf(
    "status" to VenueClaimRequestStatus.CANCELLED.firestoreValue,
    "updatedAt" to FieldValue.serverTimestamp(),
)

/** Payload persetujuan (ACC) klaim venue oleh Admin. */
fun buildApproveVenueClaimPayload(
    adminUid: String,
    adminName: String,
): Map<String, Any> = mapOf(
    "status" to VenueClaimRequestStatus.APPROVED.firestoreValue,
    "reviewedByUid" to adminUid.trim().take(128),
    "reviewedByName" to adminName.trim().ifEmpty { "Admin" }.take(BUSINESS_NAME_MAX_LENGTH),
    "rejectionReason" to FieldValue.delete(),
    "updatedAt" to FieldValue.serverTimestamp(),
)

/** Payload penolakan klaim venue oleh Admin dengan alasan wajib. */
fun buildRejectVenueClaimPayload(
    adminUid: String,
    adminName: String,
    rejectionReason: String,
): Map<String, Any> = mapOf(
    "status" to VenueClaimRequestStatus.REJECTED.firestoreValue,
    "reviewedByUid" to adminUid.trim().take(128),
    "reviewedByName" to adminName.trim().ifEmpty { "Admin" }.take(BUSINESS_NAME_MAX_LENGTH),
    "rejectionReason" to rejectionReason.trim().take(VENUE_CLAIM_REJECTION_REASON_MAX_LENGTH),
    "updatedAt" to FieldValue.serverTimestamp(),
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
 * Menerjemahkan catatan riwayat kanonis bawaan sistem (seperti [ADMIN_DIRECT_EDIT_HISTORY_NOTE])
 * untuk tampilan UI sesuai bahasa aktif tanpa mengubah isi dokumen Firestore.
 */
fun localizedVenueHistoryNote(
    rawNote: String,
    strings: AppStrings,
): String {
    val trimmed = rawNote.trim()
    if (trimmed.isEmpty()) return rawNote
    return when (trimmed) {
        ADMIN_DIRECT_EDIT_HISTORY_NOTE -> strings.business.adminDirectEditHistoryNote
        BusinessStringsId.historyNoteAdminDirectCreate -> strings.business.historyNoteAdminDirectCreate
        BusinessStringsId.historyNoteEditApproved -> strings.business.historyNoteEditApproved
        BusinessStringsId.historyNoteVenueApproved -> strings.business.historyNoteVenueApproved
        BusinessStringsId.historyNoteEditRejected -> strings.business.historyNoteEditRejected
        BusinessStringsId.historyNoteVenueRejected -> strings.business.historyNoteVenueRejected
        else -> rawNote
    }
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
            item.action == VenueHistoryAction.CLAIMED ||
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
 * Memformat epoch millis menjadi tanggal terlokalisasi (default Indonesia), contoh `"11 November 2026"`.
 */
fun formatIndonesianDate(
    millis: Long,
    zoneId: ZoneId = ZoneId.systemDefault(),
    fallback: String = "-",
    language: AppLanguage = AppLanguage.ID,
): String {
    if (millis <= 0L) return fallback
    val date = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
    val monthName = if (language == AppLanguage.ID) {
        IndonesianMonthNames[date.monthValue - 1]
    } else {
        AppStringsProvider.get(language).business.monthNames[date.monthValue - 1]
    }
    return "${date.dayOfMonth} $monthName ${date.year}"
}

/**
 * Memformat epoch millis menjadi tanggal & jam terlokalisasi (default Indonesia), contoh `"11 November 2026, 14:30"`.
 */
fun formatIndonesianDateTime(
    millis: Long,
    zoneId: ZoneId = ZoneId.systemDefault(),
    fallback: String = "-",
    language: AppLanguage = AppLanguage.ID,
): String {
    if (millis <= 0L) return fallback
    val dateTime = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDateTime()
    val monthName = if (language == AppLanguage.ID) {
        IndonesianMonthNames[dateTime.monthValue - 1]
    } else {
        AppStringsProvider.get(language).business.monthNames[dateTime.monthValue - 1]
    }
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

/** Data klaim contoh khusus `@Preview` (tidak pernah ditulis ke Firestore). */
val SampleVenueClaimRequests: List<VenueClaimRequestItem> = listOf(
    VenueClaimRequestItem(
        id = "claim_1",
        venueId = "venue_gor_cikal_usu",
        venueName = "GOR Cikal USU",
        sportCategory = "Basket",
        claimantUid = "preview_business_uid",
        claimantName = "Budi Pengelola",
        claimantBusinessName = "Cikal Sport Management",
        proofNote = "Saya pengelola resmi GOR Cikal USU. Kontak WA verifikasi: 0812-3456-7890.",
        proofImageUrl = "https://images.unsplash.com/photo-1546519638-68e109498ffc?auto=format&fit=crop&w=800&q=80",
        status = VenueClaimRequestStatus.PENDING,
        createdAtMillis = 1_795_100_000_000L,
        updatedAtMillis = 1_795_100_000_000L,
    ),
    VenueClaimRequestItem(
        id = "claim_2",
        venueId = "venue_stadion_mini_usu",
        venueName = "Stadion Mini USU",
        sportCategory = "Lari & Atletik",
        claimantUid = "preview_business_uid",
        claimantName = "Budi Pengelola",
        claimantBusinessName = "Cikal Sport Management",
        proofNote = "Pengajuan klaim pengelola lintasan atletik. WA: 0812-3456-7890.",
        proofImageUrl = "",
        status = VenueClaimRequestStatus.REJECTED,
        rejectionReason = "Mohon sertakan foto plang atau surat tugas pengelola yang jelas.",
        reviewedByUid = "admin_uid",
        reviewedByName = "Admin OlahragaKuy",
        createdAtMillis = 1_794_850_000_000L,
        updatedAtMillis = 1_794_900_000_000L,
    ),
    VenueClaimRequestItem(
        id = "claim_3",
        venueId = "venue_bolakuy_usu",
        venueName = "BolaKuy",
        sportCategory = "Sepak Bola",
        claimantUid = "preview_business_uid",
        claimantName = "Budi Pengelola",
        claimantBusinessName = "BolaKuy Sport Club",
        proofNote = "Pemilik resmi BolaKuy Medan Baru, WA verifikasi: 0813-9876-5432.",
        proofImageUrl = "",
        status = VenueClaimRequestStatus.APPROVED,
        reviewedByUid = "admin_uid",
        reviewedByName = "Admin OlahragaKuy",
        createdAtMillis = 1_794_300_000_000L,
        updatedAtMillis = 1_794_400_000_000L,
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
