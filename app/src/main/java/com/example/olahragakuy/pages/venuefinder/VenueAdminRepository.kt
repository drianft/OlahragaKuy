package com.example.olahragakuy.pages.venuefinder

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.olahragakuy.pages.business.ADMIN_DIRECT_EDIT_HISTORY_NOTE
import com.example.olahragakuy.pages.business.BUSINESS_NAME_MAX_LENGTH
import com.example.olahragakuy.pages.business.BUSINESS_NAME_REJECTION_REASON_MAX_LENGTH
import com.example.olahragakuy.pages.business.BUSINESS_NAME_REQUESTS_COLLECTION
import com.example.olahragakuy.pages.business.BusinessNameChangeRequest
import com.example.olahragakuy.pages.business.BusinessNameRequestStatus
import com.example.olahragakuy.pages.business.BusinessVenueApprovalStatus
import com.example.olahragakuy.pages.business.BusinessVenueFormInput
import com.example.olahragakuy.pages.business.BusinessVenueItem
import com.example.olahragakuy.pages.business.VENUE_CLAIM_REJECTION_REASON_MAX_LENGTH
import com.example.olahragakuy.pages.business.VENUE_CLAIM_REQUESTS_COLLECTION
import com.example.olahragakuy.pages.business.VENUE_HISTORIES_COLLECTION
import com.example.olahragakuy.pages.business.VenueClaimRequestItem
import com.example.olahragakuy.pages.business.VenueClaimRequestStatus
import com.example.olahragakuy.pages.business.VenueHistoryAction
import com.example.olahragakuy.pages.business.VenueHistoryItem
import com.example.olahragakuy.pages.business.VenueTransactionConflictException
import com.example.olahragakuy.pages.business.buildApproveBusinessNameRequestPayload
import com.example.olahragakuy.pages.business.buildApproveVenueClaimPayload
import com.example.olahragakuy.pages.business.buildRejectBusinessNameRequestPayload
import com.example.olahragakuy.pages.business.buildRejectVenueClaimPayload
import com.example.olahragakuy.pages.business.buildVenueHistoryPayload
import com.example.olahragakuy.pages.business.canonicalBusinessCategory
import com.example.olahragakuy.pages.business.extractTransactionConflictMessage
import com.example.olahragakuy.pages.business.filterApprovedActiveVenues
import com.example.olahragakuy.pages.business.parseBusinessNameRequestFromMap
import com.example.olahragakuy.pages.business.parseBusinessVenueFromMap
import com.example.olahragakuy.pages.business.parseBusinessVenuePendingEditFromMap
import com.example.olahragakuy.pages.business.parseVenueClaimRequestFromMap
import com.example.olahragakuy.pages.business.parseVenueHistoryFromMap
import com.example.olahragakuy.pages.business.sortBusinessNameRequestsNewestFirst
import com.example.olahragakuy.pages.business.sortHistoriesNewestFirst
import com.example.olahragakuy.pages.business.sortVenueClaimRequestsNewestFirst
import com.example.olahragakuy.pages.business.validateBusinessVenueForm
import com.example.olahragakuy.pages.posts.PostPhotoUploader
import com.example.olahragakuy.pages.posts.currentUserOrNull
import com.example.olahragakuy.pages.posts.resolveDisplayName
import com.example.olahragakuy.ui.components.RefreshRegistry
import com.example.olahragakuy.ui.components.addRefreshableSnapshotListener
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

private const val TAG_VENUE_ADMIN_REPO = "VenueAdminRepository"
private const val ADMIN_USERS_COLLECTION = "users"
private val MainThreadHandler = Handler(Looper.getMainLooper())
private val PendingBusinessVenueIds = ConcurrentHashMap.newKeySet<String>()

private fun runOnMainThread(action: () -> Unit) {
    if (Looper.myLooper() == Looper.getMainLooper()) {
        action()
    } else {
        MainThreadHandler.post(action)
    }
}

private fun BusinessVenueItem.toAdminVenueRequest(): VenueLocationRequestUiModel =
    VenueLocationRequestUiModel(
        id = id,
        name = name,
        sportCategory = sportCategory,
        shortDescription = shortDescription,
        description = description,
        imageUrl = imageUrl,
        latitude = latitude,
        longitude = longitude,
        address = address,
        requestedByUid = createdBy,
        requestedByName = ownerName.ifBlank { "Akun Bisnis" },
        status = VENUE_REQUEST_STATUS_PENDING,
        createdAtMillis = maxOf(updatedAtMillis, createdAtMillis),
        approvedVenueId = id,
        operatingHours = operatingHours,
        isEditRequest = false,
        originalVenueName = "",
    )

private fun BusinessVenueItem.toAdminPendingEditRequest(): VenueLocationRequestUiModel? {
    val draft = pendingEdit ?: return null
    return VenueLocationRequestUiModel(
        id = id,
        name = draft.name,
        sportCategory = draft.sportCategory,
        shortDescription = draft.shortDescription,
        description = draft.description,
        imageUrl = draft.imageUrl,
        latitude = draft.latitude,
        longitude = draft.longitude,
        address = draft.address,
        requestedByUid = createdBy,
        requestedByName = ownerName.ifBlank { "Akun Bisnis" },
        status = VENUE_REQUEST_STATUS_PENDING,
        createdAtMillis = maxOf(draft.submittedAtMillis, updatedAtMillis, createdAtMillis),
        approvedVenueId = id,
        operatingHours = draft.operatingHours,
        isEditRequest = true,
        originalVenueName = name,
        pendingEditSubmittedAtMillis = draft.submittedAtMillis,
    )
}

private fun isBusinessVenueSubmission(request: VenueLocationRequestUiModel): Boolean =
    (request.approvedVenueId.isNotEmpty() && request.approvedVenueId == request.id) ||
        PendingBusinessVenueIds.contains(request.id)

/**
 * Mengamati pengajuan lokasi bisnis berstatus pending secara real-time dari tiga sumber single-field:
 * 1. Koleksi utama `venues` dengan `approvalStatus == "pending"` (pengajuan lokasi baru bisnis).
 * 2. Koleksi utama `venues` dengan `hasPendingEdit == true` (pengajuan edit draft lokasi aktif).
 * 3. Koleksi lama `venue_requests` dengan `status == "PENDING"` (*backward-compatible*).
 * Penggabungan tanpa duplikat dan pengurutan dilakukan di sisi klien agar bebas composite index.
 */
fun observePendingVenueRequests(
    refreshRegistry: RefreshRegistry? = null,
    onResult: (List<VenueLocationRequestUiModel>) -> Unit,
    onError: (String) -> Unit = {},
): ListenerRegistration? {
    return try {
        val db = FirebaseFirestore.getInstance()
        val stateLock = Any()
        var legacyRequests: List<VenueLocationRequestUiModel> = emptyList()
        var businessRequests: List<VenueLocationRequestUiModel> = emptyList()
        var pendingEditRequests: List<VenueLocationRequestUiModel> = emptyList()
        var legacyError: String? = null
        var businessError: String? = null
        var pendingEditError: String? = null

        fun emitMergedLocked() {
            if (legacyError != null && businessError != null && pendingEditError != null) {
                val errorMessage = businessError
                    ?: pendingEditError
                    ?: legacyError
                    ?: "Gagal memuat daftar pengajuan lokasi."
                runOnMainThread { onError(errorMessage) }
                return
            }
            val combinedById = LinkedHashMap<String, VenueLocationRequestUiModel>()
            businessRequests.forEach { combinedById[it.id] = it }
            pendingEditRequests.forEach { combinedById.putIfAbsent(it.id, it) }
            legacyRequests.forEach { combinedById.putIfAbsent(it.id, it) }
            val merged = filterPendingVenueRequests(combinedById.values.toList())
            runOnMainThread { onResult(merged) }
        }

        val businessRegistration = db
            .collection(VENUES_COLLECTION)
            .whereEqualTo("approvalStatus", BusinessVenueApprovalStatus.PENDING.firestoreValue)
            .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                synchronized(stateLock) {
                    if (error != null) {
                        Log.e(
                            TAG_VENUE_ADMIN_REPO,
                            "Gagal mengamati pengajuan pending pada koleksi $VENUES_COLLECTION: ${error.message}",
                            error,
                        )
                        businessError = mapAdminVenueFirestoreError(
                            error = error,
                            fallbackMessage = "Gagal memuat daftar pengajuan lokasi.",
                        )
                        if (legacyRequests.isEmpty() && pendingEditRequests.isEmpty()) {
                            val msg = businessError!!
                            runOnMainThread { onError(msg) }
                        } else {
                            emitMergedLocked()
                        }
                        return@addRefreshableSnapshotListener
                    }
                    businessError = null
                    val parsedVenues = snapshot?.documents.orEmpty()
                        .mapNotNull { doc -> parseBusinessVenueFromMap(doc.id, doc.data.orEmpty()) }
                        .filter { it.approvalStatus == BusinessVenueApprovalStatus.PENDING }
                    PendingBusinessVenueIds.clear()
                    PendingBusinessVenueIds.addAll(parsedVenues.map { it.id })
                    businessRequests = parsedVenues.map { it.toAdminVenueRequest() }
                    emitMergedLocked()
                }
            }

        val pendingEditRegistration = db
            .collection(VENUES_COLLECTION)
            .whereEqualTo("hasPendingEdit", true)
            .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                synchronized(stateLock) {
                    if (error != null) {
                        Log.e(
                            TAG_VENUE_ADMIN_REPO,
                            "Gagal mengamati pengajuan edit pending pada koleksi $VENUES_COLLECTION: ${error.message}",
                            error,
                        )
                        pendingEditError = mapAdminVenueFirestoreError(
                            error = error,
                            fallbackMessage = "Gagal memuat daftar pengajuan edit lokasi.",
                        )
                        emitMergedLocked()
                        return@addRefreshableSnapshotListener
                    }
                    pendingEditError = null
                    pendingEditRequests = snapshot?.documents.orEmpty()
                        .mapNotNull { doc -> parseBusinessVenueFromMap(doc.id, doc.data.orEmpty()) }
                        .filter { it.isActiveWithPendingEdit }
                        .mapNotNull { it.toAdminPendingEditRequest() }
                    emitMergedLocked()
                }
            }

        val legacyRegistration = db
            .collection(VENUE_REQUESTS_COLLECTION)
            .whereEqualTo("status", VENUE_REQUEST_STATUS_PENDING)
            .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                synchronized(stateLock) {
                    if (error != null) {
                        Log.e(
                            TAG_VENUE_ADMIN_REPO,
                            "Gagal mengamati koleksi $VENUE_REQUESTS_COLLECTION: ${error.message}",
                            error,
                        )
                        legacyError = mapAdminVenueFirestoreError(
                            error = error,
                            fallbackMessage = "Gagal memuat daftar pengajuan lokasi.",
                        )
                        emitMergedLocked()
                        return@addRefreshableSnapshotListener
                    }
                    legacyError = null
                    legacyRequests = snapshot?.documents.orEmpty().mapNotNull { doc ->
                        parseVenueLocationRequestFromMap(doc.id, doc.data.orEmpty())
                    }
                    emitMergedLocked()
                }
            }

        ListenerRegistration {
            businessRegistration.remove()
            pendingEditRegistration.remove()
            legacyRegistration.remove()
        }
    } catch (error: Exception) {
        Log.e(
            TAG_VENUE_ADMIN_REPO,
            "Exception saat mengamati pengajuan lokasi: ${error.message}",
            error,
        )
        runOnMainThread { onError("Gagal memuat daftar pengajuan lokasi.") }
        null
    }
}

/**
 * Mengamati seluruh venue aktif (`isActive == true`) pada koleksi `venues` secara real-time
 * untuk layar `Atur & Tambah Lokasi` Admin.
 * Hanya memakai satu `.whereEqualTo("isActive", true)` agar bebas composite index;
 * penyaringan dan pengurutan dilakukan di sisi klien.
 */
fun observeAllActiveVenuesForAdmin(
    refreshRegistry: RefreshRegistry? = null,
    onUpdate: (List<BusinessVenueItem>) -> Unit,
    onError: (String) -> Unit = {},
): ListenerRegistration? {
    return try {
        FirebaseFirestore.getInstance()
            .collection(VENUES_COLLECTION)
            .whereEqualTo("isActive", true)
            .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                if (error != null) {
                    Log.e(
                        TAG_VENUE_ADMIN_REPO,
                        "Gagal mengamati seluruh venue aktif Admin: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(
                            mapAdminVenueFirestoreError(
                                error = error,
                                fallbackMessage = "Gagal memuat daftar lokasi aktif.",
                            ),
                        )
                    }
                    return@addRefreshableSnapshotListener
                }
                val parsed = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    parseBusinessVenueFromMap(doc.id, doc.data.orEmpty())
                }
                runOnMainThread { onUpdate(filterApprovedActiveVenues(parsed)) }
            }
    } catch (error: Exception) {
        Log.e(TAG_VENUE_ADMIN_REPO, "Exception mengamati venue aktif Admin: ${error.message}", error)
        runOnMainThread { onError("Gagal memuat daftar lokasi aktif.") }
        null
    }
}

/**
 * Mengamati seluruh riwayat moderasi & CRUD venue pada koleksi `venue_histories` untuk Admin.
 * Query tanpa filter/orderBy server agar bebas composite index; pengurutan dilakukan di klien.
 */
fun observeAllVenueHistoriesForAdmin(
    refreshRegistry: RefreshRegistry? = null,
    onUpdate: (List<VenueHistoryItem>) -> Unit,
    onError: (String) -> Unit = {},
): ListenerRegistration? {
    return try {
        FirebaseFirestore.getInstance()
            .collection(VENUE_HISTORIES_COLLECTION)
            .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                if (error != null) {
                    Log.e(
                        TAG_VENUE_ADMIN_REPO,
                        "Gagal mengamati seluruh riwayat venue Admin: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(
                            mapAdminVenueFirestoreError(
                                error = error,
                                fallbackMessage = "Gagal memuat riwayat moderasi lokasi.",
                            ),
                        )
                    }
                    return@addRefreshableSnapshotListener
                }
                val parsed = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    parseVenueHistoryFromMap(doc.id, doc.data.orEmpty())
                }
                runOnMainThread { onUpdate(sortHistoriesNewestFirst(parsed)) }
            }
    } catch (error: Exception) {
        Log.e(
            TAG_VENUE_ADMIN_REPO,
            "Exception mengamati riwayat venue Admin: ${error.message}",
            error,
        )
        runOnMainThread { onError("Gagal memuat riwayat moderasi lokasi.") }
        null
    }
}

/**
 * Menambahkan lokasi olahraga baru secara langsung oleh Admin ke koleksi Firestore `venues`
 * (langsung `approvalStatus = "approved"` & `isActive = true`) sekaligus mencatat log
 * `CREATED` pada `venue_histories` secara atomik.
 * Jika [photoUri] dipilih, foto diunggah lebih dahulu ke Cloudinary via [PostPhotoUploader].
 */
fun createAdminVenue(
    context: Context,
    name: String,
    sportCategory: String,
    description: String,
    coordinate: GeoCoordinate,
    photoUri: Uri?,
    address: String = "",
    operatingHours: String = "",
    onWaitingUpload: () -> Unit = {},
    onSuccess: (VenueUiModel) -> Unit,
    onError: (String) -> Unit,
) {
    val validation = validateAdminVenueForm(
        name = name,
        sportCategory = sportCategory,
        description = description,
        coordinate = coordinate,
    )
    if (!validation.isValid) {
        runOnMainThread { onError(validation.firstError ?: "Lengkapi data lokasi terlebih dahulu.") }
        return
    }

    val currentUser = currentUserOrNull()
    val adminUid = currentUser?.uid?.trim().orEmpty()
    if (adminUid.isEmpty()) {
        runOnMainThread { onError("Sesi admin tidak ditemukan. Silakan masuk kembali.") }
        return
    }
    val adminName = currentUser.resolveDisplayName("Admin")
    val normalizedHours = normalizeOperatingHours(operatingHours)

    fun writeVenueDocument(uploadedImageUrl: String) {
        try {
            val db = FirebaseFirestore.getInstance()
            val docRef = db.collection(VENUES_COLLECTION).document()
            val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()
            val payload = buildAdminDirectCreateVenuePayload(
                name = name,
                sportCategory = sportCategory,
                description = description,
                operatingHours = normalizedHours,
                imageUrl = uploadedImageUrl,
                coordinate = coordinate,
                adminUid = adminUid,
                adminName = adminName,
                address = address,
            )
            val historyPayload = buildVenueHistoryPayload(
                venueId = docRef.id,
                venueName = name,
                sportCategory = sportCategory,
                ownerUid = "",
                action = VenueHistoryAction.CREATED,
                actorUid = adminUid,
                actorName = adminName,
                note = "Lokasi ditambahkan langsung oleh Admin dan langsung aktif di peta.",
            )
            db.batch()
                .set(docRef, payload)
                .set(historyRef, historyPayload)
                .commit()
                .addOnSuccessListener {
                    val created = VenueUiModel(
                        id = docRef.id,
                        name = name.trim(),
                        sportCategory = sportCategory.trim(),
                        shortDescription = buildShortDescription(null, description.trim()),
                        description = description.trim(),
                        imageUrl = uploadedImageUrl,
                        latitude = coordinate.latitude,
                        longitude = coordinate.longitude,
                        address = address.trim(),
                        isActive = true,
                        createdBy = "",
                        operatingHours = normalizedHours,
                    )
                    runOnMainThread { onSuccess(created) }
                }
                .addOnFailureListener { error ->
                    Log.e(TAG_VENUE_ADMIN_REPO, "Gagal menyimpan venue baru Admin: ${error.message}", error)
                    runOnMainThread {
                        onError(mapAdminVenueFirestoreError(error, "Gagal menyimpan lokasi baru."))
                    }
                }
        } catch (error: Exception) {
            Log.e(TAG_VENUE_ADMIN_REPO, "Exception menyimpan venue baru Admin: ${error.message}", error)
            runOnMainThread { onError("Gagal menyimpan lokasi baru.") }
        }
    }

    if (photoUri == null) {
        writeVenueDocument("")
        return
    }

    PostPhotoUploader.upload(
        context = context.applicationContext,
        uri = photoUri,
        onSuccess = { url -> writeVenueDocument(url) },
        onError = { message -> runOnMainThread { onError(message) } },
        onWaiting = { runOnMainThread { onWaitingUpload() } },
    )
}

/**
 * Menambahkan lokasi olahraga baru secara langsung oleh Admin dari form terpadu
 * ([BusinessVenueFormInput]), langsung aktif (`approved`, `isActive = true`) sekaligus
 * menulis log `CREATED` ke `venue_histories` secara atomik via `WriteBatch`.
 */
fun createAdminVenueDirect(
    input: BusinessVenueFormInput,
    note: String = "Lokasi ditambahkan langsung oleh Admin dan langsung aktif di peta.",
    onSuccess: (venueId: String) -> Unit,
    onError: (String) -> Unit,
) {
    val validation = validateBusinessVenueForm(input = input, allowPendingLocalPhoto = false)
    if (!validation.isValid) {
        runOnMainThread { onError(validation.firstError ?: "Lengkapi data lokasi terlebih dahulu.") }
        return
    }
    val coordinate = input.coordinate
    if (coordinate == null || !isValidVenueCoordinate(coordinate)) {
        runOnMainThread { onError("Koordinat lokasi di peta tidak valid.") }
        return
    }

    val currentUser = currentUserOrNull()
    val adminUid = currentUser?.uid?.trim().orEmpty()
    if (adminUid.isEmpty()) {
        runOnMainThread { onError("Sesi admin tidak ditemukan. Silakan masuk kembali.") }
        return
    }
    val adminName = currentUser.resolveDisplayName("Admin")
    val canonicalCategory = canonicalBusinessCategory(input.sportCategory)

    try {
        val db = FirebaseFirestore.getInstance()
        val venueRef = db.collection(VENUES_COLLECTION).document()
        val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()

        val venuePayload = buildAdminDirectCreateVenuePayload(
            name = input.name,
            sportCategory = canonicalCategory,
            description = input.description,
            operatingHours = input.operatingHours,
            imageUrl = input.imageUrl,
            coordinate = coordinate,
            adminUid = adminUid,
            adminName = adminName,
            address = input.address,
        )
        val historyPayload = buildVenueHistoryPayload(
            venueId = venueRef.id,
            venueName = input.name,
            sportCategory = canonicalCategory,
            ownerUid = "",
            action = VenueHistoryAction.CREATED,
            actorUid = adminUid,
            actorName = adminName,
            note = note,
        )

        db.batch()
            .set(venueRef, venuePayload)
            .set(historyRef, historyPayload)
            .commit()
            .addOnSuccessListener {
                runOnMainThread { onSuccess(venueRef.id) }
            }
            .addOnFailureListener { error ->
                Log.e(TAG_VENUE_ADMIN_REPO, "Gagal menambah venue langsung Admin: ${error.message}", error)
                runOnMainThread {
                    onError(mapAdminVenueFirestoreError(error, "Gagal menyimpan lokasi baru."))
                }
            }
    } catch (error: Exception) {
        Log.e(TAG_VENUE_ADMIN_REPO, "Exception menambah venue langsung Admin: ${error.message}", error)
        runOnMainThread { onError("Gagal menyimpan lokasi baru.") }
    }
}

/**
 * Memperbarui data lokasi aktif secara langsung oleh Admin tanpa melewati antrean pending
 * (`approvalStatus = "approved"`, `isActive = true`) sekaligus mencatat log `EDITED`
 * pada `venue_histories` secara atomik via `WriteBatch`.
 * Venue yang belum diklaim tetap mempertahankan `createdBy == ""` & `ownerName == ""`.
 */
fun updateAdminVenueDirect(
    venueId: String,
    ownerUid: String,
    input: BusinessVenueFormInput,
    note: String = ADMIN_DIRECT_EDIT_HISTORY_NOTE,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
) {
    val cleanVenueId = venueId.trim()
    if (cleanVenueId.isEmpty()) {
        runOnMainThread { onError("ID lokasi tidak valid.") }
        return
    }
    val validation = validateBusinessVenueForm(input = input, allowPendingLocalPhoto = false)
    if (!validation.isValid) {
        runOnMainThread { onError(validation.firstError ?: "Lengkapi data lokasi terlebih dahulu.") }
        return
    }
    val coordinate = input.coordinate
    if (coordinate == null || !isValidVenueCoordinate(coordinate)) {
        runOnMainThread { onError("Koordinat lokasi di peta tidak valid.") }
        return
    }

    val currentUser = currentUserOrNull()
    val adminUid = currentUser?.uid?.trim().orEmpty()
    if (adminUid.isEmpty()) {
        runOnMainThread { onError("Sesi admin tidak ditemukan. Silakan masuk kembali.") }
        return
    }
    val adminName = currentUser.resolveDisplayName("Admin")
    val resolvedOwnerUid = ownerUid.trim()
    val canonicalCategory = canonicalBusinessCategory(input.sportCategory)

    try {
        val db = FirebaseFirestore.getInstance()
        val venueRef = db.collection(VENUES_COLLECTION).document(cleanVenueId)
        val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()

        val updatePayload = buildAdminDirectEditVenuePayload(
            name = input.name,
            sportCategory = canonicalCategory,
            description = input.description,
            operatingHours = input.operatingHours,
            imageUrl = input.imageUrl,
            coordinate = coordinate,
            adminUid = adminUid,
            adminName = adminName,
            address = input.address,
        )
        val historyPayload = buildVenueHistoryPayload(
            venueId = cleanVenueId,
            venueName = input.name,
            sportCategory = canonicalCategory,
            ownerUid = resolvedOwnerUid,
            action = VenueHistoryAction.EDITED,
            actorUid = adminUid,
            actorName = adminName,
            note = note,
        )

        db.batch()
            .update(venueRef, updatePayload)
            .set(historyRef, historyPayload)
            .commit()
            .addOnSuccessListener {
                runOnMainThread { onSuccess() }
            }
            .addOnFailureListener { error ->
                Log.e(
                    TAG_VENUE_ADMIN_REPO,
                    "Gagal memperbarui venue $cleanVenueId secara langsung: ${error.message}",
                    error,
                )
                runOnMainThread {
                    onError(mapAdminVenueFirestoreError(error, "Gagal menyimpan perubahan lokasi."))
                }
            }
    } catch (error: Exception) {
        Log.e(
            TAG_VENUE_ADMIN_REPO,
            "Exception memperbarui venue $cleanVenueId secara langsung: ${error.message}",
            error,
        )
        runOnMainThread { onError("Gagal menyimpan perubahan lokasi.") }
    }
}

/**
 * Menonaktifkan (soft delete) venue oleh Admin (`isActive = false`, `approvalStatus = "deleted"`)
 * sekaligus mencatat log `DELETED` pada `venue_histories` secara atomik via `WriteBatch`.
 * Venue yang belum diklaim tetap mempertahankan `ownerUid = ""`.
 */
fun softDeleteAdminVenue(
    venue: BusinessVenueItem,
    note: String = "Lokasi dinonaktifkan oleh Admin.",
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
) {
    val cleanVenueId = venue.id.trim()
    if (cleanVenueId.isEmpty()) {
        runOnMainThread { onError("ID lokasi tidak valid.") }
        return
    }

    val currentUser = currentUserOrNull()
    val adminUid = currentUser?.uid?.trim().orEmpty()
    if (adminUid.isEmpty()) {
        runOnMainThread { onError("Sesi admin tidak ditemukan. Silakan masuk kembali.") }
        return
    }
    val adminName = currentUser.resolveDisplayName("Admin")
    val resolvedOwnerUid = venue.createdBy.trim()

    try {
        val db = FirebaseFirestore.getInstance()
        val venueRef = db.collection(VENUES_COLLECTION).document(cleanVenueId)
        val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()

        val deletePayload = buildAdminSoftDeleteVenuePayload(
            adminUid = adminUid,
            adminName = adminName,
        )
        val historyPayload = buildVenueHistoryPayload(
            venueId = cleanVenueId,
            venueName = venue.name,
            sportCategory = venue.sportCategory,
            ownerUid = resolvedOwnerUid,
            action = VenueHistoryAction.DELETED,
            actorUid = adminUid,
            actorName = adminName,
            note = note,
        )

        db.batch()
            .update(venueRef, deletePayload)
            .set(historyRef, historyPayload)
            .commit()
            .addOnSuccessListener {
                runOnMainThread { onSuccess() }
            }
            .addOnFailureListener { error ->
                Log.e(
                    TAG_VENUE_ADMIN_REPO,
                    "Gagal menonaktifkan venue $cleanVenueId oleh Admin: ${error.message}",
                    error,
                )
                runOnMainThread {
                    onError(mapAdminVenueFirestoreError(error, "Gagal menonaktifkan lokasi."))
                }
            }
    } catch (error: Exception) {
        Log.e(
            TAG_VENUE_ADMIN_REPO,
            "Exception menonaktifkan venue $cleanVenueId oleh Admin: ${error.message}",
            error,
        )
        runOnMainThread { onError("Gagal menonaktifkan lokasi.") }
    }
}

/**
 * Menerima pengajuan lokasi dari akun bisnis secara atomik melalui `runTransaction`:
 * - Cabang Edit (`isEditRequest == true`): membaca `venues/{venueId}` di server, memverifikasi
 *   dokumen aktif + `hasPendingEdit == true` + kecocokan `submittedAt`, lalu menyalin data
 *   **langsung dari map `pendingEdit` terbaru hasil bacaan transaksi server**.
 * - Cabang Venue Bisnis (`venues`): memverifikasi dokumen masih ada & berstatus `pending`
 *   sebelum mengaktifkan dan mencatat log `APPROVED`.
 * - Cabang Legacy (`venue_requests`): memverifikasi `status == "PENDING"` sebelum menerbitkan venue.
 */
fun approveVenueLocationRequest(
    request: VenueLocationRequestUiModel,
    onSuccess: (VenueUiModel) -> Unit,
    onError: (String) -> Unit,
    onConflict: ((String) -> Unit)? = null,
) {
    val currentUser = currentUserOrNull()
    val adminUid = currentUser?.uid?.trim().orEmpty()
    if (adminUid.isEmpty()) {
        runOnMainThread { onError("Sesi admin tidak ditemukan. Silakan masuk kembali.") }
        return
    }
    if (!request.isEditRequest && !isValidVenueCoordinate(request.coordinate)) {
        runOnMainThread { onError("Koordinat lokasi pada pengajuan tidak valid.") }
        return
    }
    val adminName = currentUser.resolveDisplayName("Admin")
    val normalizedHours = normalizeOperatingHours(request.operatingHours)

    try {
        val db = FirebaseFirestore.getInstance()
        if (request.isEditRequest) {
            val venueRef = db.collection(VENUES_COLLECTION).document(request.id)
            val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()

            db.runTransaction { transaction ->
                val snap = transaction.get(venueRef)
                if (!snap.exists()) {
                    throw VenueTransactionConflictException(
                        "Lokasi tidak ditemukan atau telah dihapus.",
                    )
                }
                val serverIsActive = snap.getBoolean("isActive") == true
                val serverStatus = snap.getString("approvalStatus")?.trim()?.lowercase(Locale.ROOT).orEmpty()
                val serverHasPendingEdit = snap.getBoolean("hasPendingEdit") == true
                if (!serverIsActive ||
                    serverStatus != BusinessVenueApprovalStatus.APPROVED.firestoreValue ||
                    !serverHasPendingEdit
                ) {
                    throw VenueTransactionConflictException(
                        "Pengajuan edit sudah dibatalkan oleh pemilik atau baru saja diproses.",
                    )
                }
                val serverDraft = parseBusinessVenuePendingEditFromMap(snap.get("pendingEdit"))
                    ?: throw VenueTransactionConflictException(
                        "Draft edit lokasi tidak ditemukan atau sudah dibatalkan oleh pemilik.",
                    )
                if (request.pendingEditSubmittedAtMillis > 0L &&
                    serverDraft.submittedAtMillis > 0L &&
                    serverDraft.submittedAtMillis != request.pendingEditSubmittedAtMillis
                ) {
                    throw VenueTransactionConflictException(
                        "Usulan edit baru saja diperbarui oleh pemilik. Silakan tinjau versi terbaru.",
                    )
                }
                if (!isValidVenueCoordinate(serverDraft.coordinate)) {
                    throw VenueTransactionConflictException(
                        "Koordinat pada usulan edit terbaru tidak valid.",
                    )
                }

                val ownerUid = snap.getString("createdBy")?.trim().orEmpty()
                    .ifEmpty { request.requestedByUid.trim() }
                val draftHours = normalizeOperatingHours(serverDraft.operatingHours)
                val venueUpdatePayload = buildAdminApprovePendingEditVenuePayload(
                    name = serverDraft.name,
                    sportCategory = serverDraft.sportCategory,
                    description = serverDraft.description,
                    operatingHours = draftHours,
                    imageUrl = serverDraft.imageUrl,
                    coordinate = serverDraft.coordinate,
                    adminUid = adminUid,
                    adminName = adminName,
                    address = serverDraft.address,
                )
                val historyPayload = buildVenueHistoryPayload(
                    venueId = request.id,
                    venueName = serverDraft.name,
                    sportCategory = serverDraft.sportCategory,
                    ownerUid = ownerUid,
                    action = VenueHistoryAction.APPROVED,
                    actorUid = adminUid,
                    actorName = adminName,
                    note = "Pengajuan edit lokasi disetujui Admin dan langsung diperbarui di peta.",
                )

                transaction.update(venueRef, venueUpdatePayload)
                transaction.set(historyRef, historyPayload)
                VenueUiModel(
                    id = request.id,
                    name = serverDraft.name,
                    sportCategory = serverDraft.sportCategory,
                    shortDescription = serverDraft.shortDescription,
                    description = serverDraft.description,
                    imageUrl = serverDraft.imageUrl,
                    latitude = serverDraft.latitude,
                    longitude = serverDraft.longitude,
                    address = serverDraft.address,
                    isActive = true,
                    createdBy = ownerUid,
                    operatingHours = draftHours,
                )
            }
                .addOnSuccessListener { approvedVenue ->
                    runOnMainThread { onSuccess(approvedVenue) }
                }
                .addOnFailureListener { error ->
                    handleAdminTransactionFailure(
                        error = error,
                        logContext = "Gagal menyetujui pengajuan edit venue ${request.id}",
                        fallbackMessage = "Gagal menyetujui pengajuan edit lokasi.",
                        onError = onError,
                        onConflict = onConflict,
                    )
                }
            return
        }

        if (isBusinessVenueSubmission(request)) {
            val venueRef = db.collection(VENUES_COLLECTION).document(request.id)
            val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()

            val venueUpdatePayload = mapOf<String, Any>(
                "isActive" to true,
                "approvalStatus" to BusinessVenueApprovalStatus.APPROVED.firestoreValue,
                "approvedAt" to FieldValue.serverTimestamp(),
                "reviewedByUid" to adminUid,
                "reviewedByName" to adminName.trim().ifEmpty { "Admin" }.take(100),
                "updatedAt" to FieldValue.serverTimestamp(),
                "rejectionReason" to FieldValue.delete(),
            )

            db.runTransaction { transaction ->
                val snap = transaction.get(venueRef)
                if (!snap.exists()) {
                    throw VenueTransactionConflictException(
                        "Pengajuan sudah dibatalkan oleh pemilik.",
                    )
                }
                val serverIsActive = snap.getBoolean("isActive") == true
                val serverStatus = snap.getString("approvalStatus")?.trim()?.lowercase(Locale.ROOT).orEmpty()
                if (serverIsActive || serverStatus != BusinessVenueApprovalStatus.PENDING.firestoreValue) {
                    throw VenueTransactionConflictException(
                        "Pengajuan ini sudah diproses sebelumnya.",
                    )
                }

                val serverVenue = parseBusinessVenueFromMap(snap.id, snap.data.orEmpty())
                val resolvedName = serverVenue?.name ?: request.name
                val resolvedCategory = serverVenue?.sportCategory ?: request.sportCategory
                val resolvedShortDesc = serverVenue?.shortDescription ?: request.shortDescription
                val resolvedDesc = serverVenue?.description ?: request.description
                val resolvedImageUrl = serverVenue?.imageUrl ?: request.imageUrl
                val resolvedLat = serverVenue?.latitude ?: request.latitude
                val resolvedLng = serverVenue?.longitude ?: request.longitude
                val resolvedAddress = serverVenue?.address ?: request.address
                val resolvedHours = normalizeOperatingHours(serverVenue?.operatingHours ?: normalizedHours)
                val ownerUid = serverVenue?.createdBy?.trim().orEmpty()
                    .ifEmpty { request.requestedByUid.trim() }
                    .ifEmpty { adminUid }

                val historyPayload = buildVenueHistoryPayload(
                    venueId = request.id,
                    venueName = resolvedName,
                    sportCategory = resolvedCategory,
                    ownerUid = ownerUid,
                    action = VenueHistoryAction.APPROVED,
                    actorUid = adminUid,
                    actorName = adminName,
                    note = "Lokasi disetujui Admin dan tampil di peta umum.",
                )

                transaction.update(venueRef, venueUpdatePayload)
                transaction.set(historyRef, historyPayload)
                VenueUiModel(
                    id = request.id,
                    name = resolvedName,
                    sportCategory = resolvedCategory,
                    shortDescription = resolvedShortDesc,
                    description = resolvedDesc,
                    imageUrl = resolvedImageUrl,
                    latitude = resolvedLat,
                    longitude = resolvedLng,
                    address = resolvedAddress,
                    isActive = true,
                    createdBy = ownerUid,
                    operatingHours = resolvedHours,
                )
            }
                .addOnSuccessListener { approvedVenue ->
                    PendingBusinessVenueIds.remove(request.id)
                    runOnMainThread { onSuccess(approvedVenue) }
                }
                .addOnFailureListener { error ->
                    handleAdminTransactionFailure(
                        error = error,
                        logContext = "Gagal menyetujui pengajuan venue bisnis ${request.id}",
                        fallbackMessage = "Gagal menyetujui pengajuan lokasi.",
                        onError = onError,
                        onConflict = onConflict,
                    )
                }
            return
        }

        val newVenueRef = db.collection(VENUES_COLLECTION).document()
        val requestRef = db.collection(VENUE_REQUESTS_COLLECTION).document(request.id)
        val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()
        val ownerUid = request.requestedByUid.trim().ifEmpty { adminUid }

        val newVenuePayload = buildNewVenuePayload(
            name = request.name,
            sportCategory = request.sportCategory,
            description = request.description,
            imageUrl = request.imageUrl,
            coordinate = request.coordinate,
            createdByUid = ownerUid,
            address = request.address,
            sourceRequestId = request.id,
            requestedByUid = request.requestedByUid,
            requestedByName = request.requestedByName,
            operatingHours = normalizedHours,
            ownerName = request.requestedByName,
            reviewedByUid = adminUid,
            reviewedByName = adminName,
        )
        val requestUpdatePayload = buildApproveVenueRequestUpdate(
            adminUid = adminUid,
            adminName = adminName,
            approvedVenueId = newVenueRef.id,
        )
        val historyPayload = buildVenueHistoryPayload(
            venueId = newVenueRef.id,
            venueName = request.name,
            sportCategory = request.sportCategory,
            ownerUid = ownerUid,
            action = VenueHistoryAction.APPROVED,
            actorUid = adminUid,
            actorName = adminName,
            note = "Lokasi disetujui Admin dan tampil di peta umum.",
        )

        db.runTransaction { transaction ->
            val reqSnap = transaction.get(requestRef)
            if (!reqSnap.exists()) {
                throw VenueTransactionConflictException(
                    "Pengajuan lokasi tidak ditemukan atau sudah dihapus.",
                )
            }
            val serverStatus = reqSnap.getString("status")?.trim()?.uppercase(Locale.ROOT).orEmpty()
            if (serverStatus != VENUE_REQUEST_STATUS_PENDING) {
                throw VenueTransactionConflictException(
                    "Pengajuan ini sudah diproses sebelumnya.",
                )
            }

            transaction.set(newVenueRef, newVenuePayload)
            transaction.update(requestRef, requestUpdatePayload)
            transaction.set(historyRef, historyPayload)
            VenueUiModel(
                id = newVenueRef.id,
                name = request.name,
                sportCategory = request.sportCategory,
                shortDescription = request.shortDescription,
                description = request.description,
                imageUrl = request.imageUrl,
                latitude = request.latitude,
                longitude = request.longitude,
                address = request.address,
                isActive = true,
                createdBy = ownerUid,
                operatingHours = normalizedHours,
            )
        }
            .addOnSuccessListener { approvedVenue ->
                runOnMainThread { onSuccess(approvedVenue) }
            }
            .addOnFailureListener { error ->
                handleAdminTransactionFailure(
                    error = error,
                    logContext = "Gagal menyetujui pengajuan ${request.id}",
                    fallbackMessage = "Gagal menyetujui pengajuan lokasi.",
                    onError = onError,
                    onConflict = onConflict,
                )
            }
    } catch (error: Exception) {
        Log.e(TAG_VENUE_ADMIN_REPO, "Exception menyetujui pengajuan ${request.id}: ${error.message}", error)
        runOnMainThread { onError("Gagal menyetujui pengajuan lokasi.") }
    }
}

/**
 * Menolak pengajuan lokasi dari akun bisnis secara atomik melalui `runTransaction` pada 3 cabang
 * (draft edit, venue baru `venues`, dan koleksi legacy `venue_requests`) dengan pengecekan
 * status terbaru & versi `submittedAt` di server sebelum mengubah status + menulis log `REJECTED`.
 */
fun declineVenueLocationRequest(
    request: VenueLocationRequestUiModel,
    reason: String = "",
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    onConflict: ((String) -> Unit)? = null,
) {
    val currentUser = currentUserOrNull()
    val adminUid = currentUser?.uid?.trim().orEmpty()
    if (adminUid.isEmpty()) {
        runOnMainThread { onError("Sesi admin tidak ditemukan. Silakan masuk kembali.") }
        return
    }
    val adminName = currentUser.resolveDisplayName("Admin")
    val cleanReason = reason.trim().take(ADMIN_VENUE_REJECTION_REASON_MAX_LENGTH)

    try {
        val db = FirebaseFirestore.getInstance()
        if (request.isEditRequest) {
            val venueRef = db.collection(VENUES_COLLECTION).document(request.id)
            val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()
            val venueUpdatePayload = buildAdminRejectPendingEditVenuePayload(
                adminUid = adminUid,
                adminName = adminName,
                reason = cleanReason,
            )

            db.runTransaction { transaction ->
                val snap = transaction.get(venueRef)
                if (!snap.exists()) {
                    throw VenueTransactionConflictException(
                        "Lokasi tidak ditemukan atau telah dihapus.",
                    )
                }
                val serverIsActive = snap.getBoolean("isActive") == true
                val serverStatus = snap.getString("approvalStatus")?.trim()?.lowercase(Locale.ROOT).orEmpty()
                val serverHasPendingEdit = snap.getBoolean("hasPendingEdit") == true
                if (!serverIsActive ||
                    serverStatus != BusinessVenueApprovalStatus.APPROVED.firestoreValue ||
                    !serverHasPendingEdit
                ) {
                    throw VenueTransactionConflictException(
                        "Pengajuan edit sudah dibatalkan oleh pemilik atau baru saja diproses.",
                    )
                }
                val serverDraft = parseBusinessVenuePendingEditFromMap(snap.get("pendingEdit"))
                if (serverDraft != null &&
                    request.pendingEditSubmittedAtMillis > 0L &&
                    serverDraft.submittedAtMillis > 0L &&
                    serverDraft.submittedAtMillis != request.pendingEditSubmittedAtMillis
                ) {
                    throw VenueTransactionConflictException(
                        "Usulan edit baru saja diperbarui oleh pemilik. Silakan tinjau versi terbaru.",
                    )
                }

                val ownerUid = snap.getString("createdBy")?.trim().orEmpty()
                    .ifEmpty { request.requestedByUid.trim() }
                val resolvedVenueName = snap.getString("name")?.trim()?.takeIf { it.isNotEmpty() }
                    ?: request.originalVenueName.ifBlank { request.name }
                val resolvedCategory = serverDraft?.sportCategory?.takeIf { it.isNotBlank() }
                    ?: snap.getString("sportCategory")?.trim()?.takeIf { it.isNotEmpty() }
                    ?: request.sportCategory
                val historyPayload = buildVenueHistoryPayload(
                    venueId = request.id,
                    venueName = resolvedVenueName,
                    sportCategory = resolvedCategory,
                    ownerUid = ownerUid,
                    action = VenueHistoryAction.REJECTED,
                    actorUid = adminUid,
                    actorName = adminName,
                    note = cleanReason.ifEmpty { "Pengajuan edit lokasi ditolak oleh Admin." },
                )

                transaction.update(venueRef, venueUpdatePayload)
                transaction.set(historyRef, historyPayload)
                null
            }
                .addOnSuccessListener { runOnMainThread { onSuccess() } }
                .addOnFailureListener { error ->
                    handleAdminTransactionFailure(
                        error = error,
                        logContext = "Gagal menolak pengajuan edit venue ${request.id}",
                        fallbackMessage = "Gagal menolak pengajuan edit lokasi.",
                        onError = onError,
                        onConflict = onConflict,
                    )
                }
            return
        }

        if (isBusinessVenueSubmission(request)) {
            val venueRef = db.collection(VENUES_COLLECTION).document(request.id)
            val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()
            val venueUpdatePayload = mapOf<String, Any>(
                "isActive" to false,
                "approvalStatus" to BusinessVenueApprovalStatus.REJECTED.firestoreValue,
                "rejectionReason" to cleanReason,
                "reviewedByUid" to adminUid,
                "reviewedByName" to adminName.trim().ifEmpty { "Admin" }.take(100),
                "updatedAt" to FieldValue.serverTimestamp(),
                "approvedAt" to FieldValue.delete(),
            )

            db.runTransaction { transaction ->
                val snap = transaction.get(venueRef)
                if (!snap.exists()) {
                    throw VenueTransactionConflictException(
                        "Pengajuan sudah dibatalkan oleh pemilik.",
                    )
                }
                val serverIsActive = snap.getBoolean("isActive") == true
                val serverStatus = snap.getString("approvalStatus")?.trim()?.lowercase(Locale.ROOT).orEmpty()
                if (serverIsActive || serverStatus != BusinessVenueApprovalStatus.PENDING.firestoreValue) {
                    throw VenueTransactionConflictException(
                        "Pengajuan ini sudah diproses sebelumnya.",
                    )
                }

                val ownerUid = snap.getString("createdBy")?.trim().orEmpty()
                    .ifEmpty { request.requestedByUid.trim() }
                    .ifEmpty { adminUid }
                val resolvedName = snap.getString("name")?.trim()?.takeIf { it.isNotEmpty() }
                    ?: request.name
                val resolvedCategory = snap.getString("sportCategory")?.trim()?.takeIf { it.isNotEmpty() }
                    ?: request.sportCategory
                val historyPayload = buildVenueHistoryPayload(
                    venueId = request.id,
                    venueName = resolvedName,
                    sportCategory = resolvedCategory,
                    ownerUid = ownerUid,
                    action = VenueHistoryAction.REJECTED,
                    actorUid = adminUid,
                    actorName = adminName,
                    note = cleanReason.ifEmpty { "Pengajuan lokasi ditolak oleh Admin." },
                )

                transaction.update(venueRef, venueUpdatePayload)
                transaction.set(historyRef, historyPayload)
                null
            }
                .addOnSuccessListener {
                    PendingBusinessVenueIds.remove(request.id)
                    runOnMainThread { onSuccess() }
                }
                .addOnFailureListener { error ->
                    handleAdminTransactionFailure(
                        error = error,
                        logContext = "Gagal menolak pengajuan venue bisnis ${request.id}",
                        fallbackMessage = "Gagal menolak pengajuan lokasi.",
                        onError = onError,
                        onConflict = onConflict,
                    )
                }
            return
        }

        val requestRef = db.collection(VENUE_REQUESTS_COLLECTION).document(request.id)
        val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()
        val ownerUid = request.requestedByUid.trim().ifEmpty { adminUid }
        val updatePayload = buildRejectVenueRequestUpdate(
            adminUid = adminUid,
            adminName = adminName,
            reason = cleanReason,
        )
        val historyPayload = buildVenueHistoryPayload(
            venueId = request.id,
            venueName = request.name,
            sportCategory = request.sportCategory,
            ownerUid = ownerUid,
            action = VenueHistoryAction.REJECTED,
            actorUid = adminUid,
            actorName = adminName,
            note = cleanReason.ifEmpty { "Pengajuan lokasi ditolak oleh Admin." },
        )

        db.runTransaction { transaction ->
            val reqSnap = transaction.get(requestRef)
            if (!reqSnap.exists()) {
                throw VenueTransactionConflictException(
                    "Pengajuan lokasi tidak ditemukan atau sudah dihapus.",
                )
            }
            val serverStatus = reqSnap.getString("status")?.trim()?.uppercase(Locale.ROOT).orEmpty()
            if (serverStatus != VENUE_REQUEST_STATUS_PENDING) {
                throw VenueTransactionConflictException(
                    "Pengajuan ini sudah diproses sebelumnya.",
                )
            }

            transaction.update(requestRef, updatePayload)
            transaction.set(historyRef, historyPayload)
            null
        }
            .addOnSuccessListener { runOnMainThread { onSuccess() } }
            .addOnFailureListener { error ->
                handleAdminTransactionFailure(
                    error = error,
                    logContext = "Gagal menolak pengajuan ${request.id}",
                    fallbackMessage = "Gagal menolak pengajuan lokasi.",
                    onError = onError,
                    onConflict = onConflict,
                )
            }
    } catch (error: Exception) {
        Log.e(TAG_VENUE_ADMIN_REPO, "Exception menolak pengajuan ${request.id}: ${error.message}", error)
        runOnMainThread { onError("Gagal menolak pengajuan lokasi.") }
    }
}

/**
 * Mengamati daftar pengajuan ubah nama bisnis berstatus `PENDING` secara real-time untuk Admin.
 * Query hanya memakai single-field `.whereEqualTo("status", "PENDING")` agar bebas composite index;
 * pengurutan terbaru di atas dilakukan di sisi klien.
 */
fun observePendingBusinessNameRequests(
    refreshRegistry: RefreshRegistry? = null,
    onUpdate: (List<BusinessNameChangeRequest>) -> Unit,
    onError: (String) -> Unit = {},
): ListenerRegistration? {
    return try {
        FirebaseFirestore.getInstance()
            .collection(BUSINESS_NAME_REQUESTS_COLLECTION)
            .whereEqualTo("status", BusinessNameRequestStatus.PENDING.firestoreValue)
            .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                if (error != null) {
                    Log.e(
                        TAG_VENUE_ADMIN_REPO,
                        "Gagal mengamati pengajuan ubah nama bisnis: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(
                            mapAdminVenueFirestoreError(
                                error = error,
                                fallbackMessage = "Gagal memuat daftar pengajuan ubah nama bisnis.",
                            ),
                        )
                    }
                    return@addRefreshableSnapshotListener
                }
                val parsed = snapshot?.documents.orEmpty()
                    .mapNotNull { doc -> parseBusinessNameRequestFromMap(doc.id, doc.data.orEmpty()) }
                    .filter { it.status == BusinessNameRequestStatus.PENDING }
                runOnMainThread { onUpdate(sortBusinessNameRequestsNewestFirst(parsed)) }
            }
    } catch (error: Exception) {
        Log.e(
            TAG_VENUE_ADMIN_REPO,
            "Exception mengamati pengajuan ubah nama bisnis: ${error.message}",
            error,
        )
        runOnMainThread { onError("Gagal memuat daftar pengajuan ubah nama bisnis.") }
        null
    }
}

/**
 * Menyetujui (ACC) pengajuan ubah nama bisnis oleh Admin secara atomik via `runTransaction`:
 * 1. Mengambil daftar referensi venue milik `request.userId` sebelum transaksi.
 * 2. Di dalam transaksi: membaca `requestRef` & `userRef`, memverifikasi `status == "PENDING"`,
 *    lalu memperbarui `requestRef`, `userRef`, dan maksimal 450 venue pertama secara atomik.
 * 3. Jika venue milik user > 450, sisa venue disinkronkan via follow-up `WriteBatch` per 450 dokumen.
 */
fun approveBusinessNameChangeRequest(
    request: BusinessNameChangeRequest,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    onConflict: ((String) -> Unit)? = null,
) {
    val cleanRequestId = request.id.trim()
    val cleanUserId = request.userId.trim()
    val cleanNewName = request.requestedBusinessName.trim().take(BUSINESS_NAME_MAX_LENGTH)
    if (cleanRequestId.isEmpty() || cleanUserId.isEmpty() || cleanNewName.isEmpty()) {
        runOnMainThread { onError("Data pengajuan ubah nama bisnis tidak valid.") }
        return
    }

    val currentUser = currentUserOrNull()
    val adminUid = currentUser?.uid?.trim().orEmpty()
    if (adminUid.isEmpty()) {
        runOnMainThread { onError("Sesi admin tidak ditemukan. Silakan masuk kembali.") }
        return
    }
    val adminName = currentUser.resolveDisplayName("Admin")

    try {
        val db = FirebaseFirestore.getInstance()
        db.collection(VENUES_COLLECTION)
            .whereEqualTo("createdBy", cleanUserId)
            .get()
            .addOnSuccessListener { venuesSnapshot ->
                val requestRef = db.collection(BUSINESS_NAME_REQUESTS_COLLECTION).document(cleanRequestId)
                val userRef = db.collection(ADMIN_USERS_COLLECTION).document(cleanUserId)
                val requestPayload = buildApproveBusinessNameRequestPayload(
                    adminUid = adminUid,
                    adminName = adminName,
                )

                val venueRefs = venuesSnapshot.documents.map { it.reference }
                val firstChunk = venueRefs.take(450)
                val remaining = venueRefs.drop(450)

                db.runTransaction { transaction ->
                    val reqSnap = transaction.get(requestRef)
                    val userSnap = transaction.get(userRef)

                    if (!reqSnap.exists()) {
                        throw VenueTransactionConflictException(
                            "Pengajuan ubah nama bisnis tidak ditemukan.",
                        )
                    }
                    val serverStatus = reqSnap.getString("status")?.trim()?.uppercase(Locale.ROOT).orEmpty()
                    if (serverStatus != BusinessNameRequestStatus.PENDING.firestoreValue) {
                        throw VenueTransactionConflictException(
                            "Pengajuan ubah nama bisnis sudah diproses sebelumnya.",
                        )
                    }
                    if (!userSnap.exists()) {
                        throw VenueTransactionConflictException(
                            "Akun bisnis terkait tidak ditemukan.",
                        )
                    }

                    val serverRequestedName = reqSnap.getString("requestedBusinessName")
                        ?.trim()
                        ?.take(BUSINESS_NAME_MAX_LENGTH)
                        .orEmpty()
                        .ifEmpty { cleanNewName }
                    val userPayload = mapOf<String, Any>(
                        "businessName" to serverRequestedName,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    val venueOwnerPayload = mapOf<String, Any>(
                        "ownerName" to serverRequestedName,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )

                    transaction.update(requestRef, requestPayload)
                    transaction.update(userRef, userPayload)
                    firstChunk.forEach { venueRef ->
                        transaction.update(venueRef, venueOwnerPayload)
                    }
                    serverRequestedName
                }
                    .addOnSuccessListener { resolvedNewName ->
                        if (remaining.isEmpty()) {
                            runOnMainThread { onSuccess() }
                            return@addOnSuccessListener
                        }
                        val venueOwnerPayload = mapOf<String, Any>(
                            "ownerName" to resolvedNewName,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                        val chunks = remaining.chunked(450)
                        fun commitNextChunk(index: Int) {
                            if (index >= chunks.size) {
                                runOnMainThread { onSuccess() }
                                return
                            }
                            val nextBatch = db.batch()
                            chunks[index].forEach { venueRef ->
                                nextBatch.update(venueRef, venueOwnerPayload)
                            }
                            nextBatch.commit()
                                .addOnSuccessListener { commitNextChunk(index + 1) }
                                .addOnFailureListener { error ->
                                    Log.e(
                                        TAG_VENUE_ADMIN_REPO,
                                        "Gagal menyinkronkan sebagian ownerName venue milik $cleanUserId: ${error.message}",
                                        error,
                                    )
                                    runOnMainThread { onSuccess() }
                                }
                        }
                        commitNextChunk(0)
                    }
                    .addOnFailureListener { error ->
                        handleAdminTransactionFailure(
                            error = error,
                            logContext = "Gagal menyetujui pengajuan ubah nama bisnis $cleanRequestId",
                            fallbackMessage = "Gagal menyetujui pengajuan ubah nama bisnis.",
                            onError = onError,
                            onConflict = onConflict,
                        )
                    }
            }
            .addOnFailureListener { error ->
                Log.e(
                    TAG_VENUE_ADMIN_REPO,
                    "Gagal mengambil daftar venue milik $cleanUserId saat ACC nama bisnis: ${error.message}",
                    error,
                )
                runOnMainThread {
                    onError(
                        mapAdminVenueFirestoreError(
                            error = error,
                            fallbackMessage = "Gagal memuat lokasi milik akun bisnis untuk sinkronisasi.",
                        ),
                    )
                }
            }
    } catch (error: Exception) {
        Log.e(
            TAG_VENUE_ADMIN_REPO,
            "Exception saat menyetujui pengajuan ubah nama bisnis $cleanRequestId: ${error.message}",
            error,
        )
        runOnMainThread { onError("Gagal menyetujui pengajuan ubah nama bisnis.") }
    }
}

/**
 * Menolak pengajuan ubah nama bisnis oleh Admin via `runTransaction` (verifikasi `status == "PENDING"`
 * di server sebelum menyimpan status `REJECTED` dan alasan penolakan wajib maks 500 karakter).
 */
fun rejectBusinessNameChangeRequest(
    request: BusinessNameChangeRequest,
    rejectionReason: String,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    onConflict: ((String) -> Unit)? = null,
) {
    val cleanRequestId = request.id.trim()
    if (cleanRequestId.isEmpty()) {
        runOnMainThread { onError("ID pengajuan ubah nama bisnis tidak valid.") }
        return
    }
    val cleanReason = rejectionReason.trim()
    if (cleanReason.isEmpty()) {
        runOnMainThread { onError("Alasan penolakan wajib diisi.") }
        return
    }
    if (cleanReason.length > BUSINESS_NAME_REJECTION_REASON_MAX_LENGTH) {
        runOnMainThread {
            onError("Alasan penolakan maksimal $BUSINESS_NAME_REJECTION_REASON_MAX_LENGTH karakter.")
        }
        return
    }

    val currentUser = currentUserOrNull()
    val adminUid = currentUser?.uid?.trim().orEmpty()
    if (adminUid.isEmpty()) {
        runOnMainThread { onError("Sesi admin tidak ditemukan. Silakan masuk kembali.") }
        return
    }
    val adminName = currentUser.resolveDisplayName("Admin")

    try {
        val db = FirebaseFirestore.getInstance()
        val requestRef = db.collection(BUSINESS_NAME_REQUESTS_COLLECTION).document(cleanRequestId)
        val payload = buildRejectBusinessNameRequestPayload(
            adminUid = adminUid,
            adminName = adminName,
            rejectionReason = cleanReason,
        )

        db.runTransaction { transaction ->
            val reqSnap = transaction.get(requestRef)
            if (!reqSnap.exists()) {
                throw VenueTransactionConflictException(
                    "Pengajuan ubah nama bisnis tidak ditemukan.",
                )
            }
            val serverStatus = reqSnap.getString("status")?.trim()?.uppercase(Locale.ROOT).orEmpty()
            if (serverStatus != BusinessNameRequestStatus.PENDING.firestoreValue) {
                throw VenueTransactionConflictException(
                    "Pengajuan ubah nama bisnis sudah diproses sebelumnya.",
                )
            }

            transaction.update(requestRef, payload)
            null
        }
            .addOnSuccessListener {
                runOnMainThread { onSuccess() }
            }
            .addOnFailureListener { error ->
                handleAdminTransactionFailure(
                    error = error,
                    logContext = "Gagal menolak pengajuan ubah nama bisnis $cleanRequestId",
                    fallbackMessage = "Gagal menolak pengajuan ubah nama bisnis.",
                    onError = onError,
                    onConflict = onConflict,
                )
            }
    } catch (error: Exception) {
        Log.e(
            TAG_VENUE_ADMIN_REPO,
            "Exception saat menolak pengajuan ubah nama bisnis $cleanRequestId: ${error.message}",
            error,
        )
        runOnMainThread { onError("Gagal menolak pengajuan ubah nama bisnis.") }
    }
}

/**
 * Mengamati daftar klaim venue berstatus `PENDING` secara real-time untuk Admin.
 * Query hanya memakai single-field `.whereEqualTo("status", "PENDING")` agar 0 composite index;
 * pengurutan terbaru di atas dilakukan di sisi klien.
 */
fun observePendingVenueClaims(
    refreshRegistry: RefreshRegistry? = null,
    onUpdate: (List<VenueClaimRequestItem>) -> Unit,
    onError: (String) -> Unit = {},
): ListenerRegistration? {
    return try {
        FirebaseFirestore.getInstance()
            .collection(VENUE_CLAIM_REQUESTS_COLLECTION)
            .whereEqualTo("status", VenueClaimRequestStatus.PENDING.firestoreValue)
            .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                if (error != null) {
                    Log.e(
                        TAG_VENUE_ADMIN_REPO,
                        "Gagal mengamati daftar klaim lokasi pending: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(
                            mapAdminVenueFirestoreError(
                                error = error,
                                fallbackMessage = "Gagal memuat daftar klaim lokasi.",
                            ),
                        )
                    }
                    return@addRefreshableSnapshotListener
                }
                val parsed = snapshot?.documents.orEmpty()
                    .mapNotNull { doc -> parseVenueClaimRequestFromMap(doc.id, doc.data.orEmpty()) }
                    .filter { it.status == VenueClaimRequestStatus.PENDING }
                runOnMainThread { onUpdate(sortVenueClaimRequestsNewestFirst(parsed)) }
            }
    } catch (error: Exception) {
        Log.e(
            TAG_VENUE_ADMIN_REPO,
            "Exception mengamati daftar klaim lokasi pending: ${error.message}",
            error,
        )
        runOnMainThread { onError("Gagal memuat daftar klaim lokasi.") }
        null
    }
}

/**
 * Menyetujui (ACC) klaim venue buatan Admin secara atomik melalui `runTransaction`:
 * membaca `venue_claim_requests/{claimId}` DAN `venues/{venueId}` terlebih dahulu,
 * memverifikasi `claim.status == "PENDING"`, `venue.isActive == true`, dan `venue.createdBy == ""`,
 * lalu mengalihkan kepemilikan venue, menyetujui klaim, dan menulis log `CLAIMED` ke `venue_histories`.
 */
fun approveVenueClaimRequest(
    claim: VenueClaimRequestItem,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    onConflict: ((String) -> Unit)? = null,
) {
    val cleanClaimId = claim.id.trim()
    val cleanVenueId = claim.venueId.trim()
    if (cleanClaimId.isEmpty() || cleanVenueId.isEmpty()) {
        runOnMainThread { onError("Data pengajuan klaim lokasi tidak valid.") }
        return
    }

    val currentUser = currentUserOrNull()
    val adminUid = currentUser?.uid?.trim().orEmpty()
    if (adminUid.isEmpty()) {
        runOnMainThread { onError("Sesi admin tidak ditemukan. Silakan masuk kembali.") }
        return
    }
    val adminName = currentUser.resolveDisplayName("Admin")

    try {
        val db = FirebaseFirestore.getInstance()
        val claimRef = db.collection(VENUE_CLAIM_REQUESTS_COLLECTION).document(cleanClaimId)
        val venueRef = db.collection(VENUES_COLLECTION).document(cleanVenueId)
        val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()

        db.runTransaction { transaction ->
            val claimSnap = transaction.get(claimRef)
            val venueSnap = transaction.get(venueRef)

            if (!claimSnap.exists()) {
                throw VenueTransactionConflictException(
                    "Pengajuan klaim sudah dibatalkan pemilik atau sudah diproses Admin lain.",
                )
            }
            val serverClaimStatus = claimSnap.getString("status")?.trim()?.uppercase(Locale.ROOT).orEmpty()
            if (serverClaimStatus != VenueClaimRequestStatus.PENDING.firestoreValue) {
                throw VenueTransactionConflictException(
                    "Pengajuan klaim sudah dibatalkan pemilik atau sudah diproses Admin lain.",
                )
            }

            if (!venueSnap.exists() || venueSnap.getBoolean("isActive") != true) {
                throw VenueTransactionConflictException(
                    "Lokasi sudah tidak aktif atau telah dihapus.",
                )
            }
            val serverCreatedBy = venueSnap.getString("createdBy")?.trim().orEmpty()
            if (serverCreatedBy.isNotBlank()) {
                throw VenueTransactionConflictException(
                    "Lokasi ini sudah diklaim oleh akun bisnis lain.",
                )
            }

            val serverClaimantUid = claimSnap.getString("claimantUid")?.trim().orEmpty()
                .ifEmpty { claim.claimantUid.trim() }
            if (serverClaimantUid.isEmpty()) {
                throw VenueTransactionConflictException(
                    "Data pengaju klaim tidak valid.",
                )
            }
            val serverClaimantBusinessName = claimSnap.getString("claimantBusinessName")?.trim()
                .orEmpty()
                .ifEmpty { claim.claimantBusinessName.trim() }
                .ifEmpty { "Pemilik Bisnis" }
            val serverVenueName = venueSnap.getString("name")?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: claim.venueName.trim()
            val serverSportCategory = venueSnap.getString("sportCategory")?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: claim.sportCategory.trim()

            val venueOwnershipPayload = buildAdminClaimVenueOwnershipPayload(
                claimantUid = serverClaimantUid,
                claimantBusinessName = serverClaimantBusinessName,
                adminUid = adminUid,
                adminName = adminName,
            )
            val claimApprovePayload = buildApproveVenueClaimPayload(
                adminUid = adminUid,
                adminName = adminName,
            )
            val historyPayload = buildVenueHistoryPayload(
                venueId = cleanVenueId,
                venueName = serverVenueName,
                sportCategory = serverSportCategory,
                ownerUid = serverClaimantUid,
                action = VenueHistoryAction.CLAIMED,
                actorUid = adminUid,
                actorName = adminName,
                note = "Kepemilikan lokasi diserahkan kepada $serverClaimantBusinessName melalui persetujuan klaim Admin.",
            )

            transaction.update(venueRef, venueOwnershipPayload)
            transaction.update(claimRef, claimApprovePayload)
            transaction.set(historyRef, historyPayload)
            null
        }
            .addOnSuccessListener {
                runOnMainThread { onSuccess() }
            }
            .addOnFailureListener { error ->
                handleAdminTransactionFailure(
                    error = error,
                    logContext = "Gagal menyetujui klaim lokasi $cleanClaimId",
                    fallbackMessage = "Gagal menyetujui pengajuan klaim lokasi.",
                    onError = onError,
                    onConflict = onConflict,
                )
            }
    } catch (error: Exception) {
        Log.e(
            TAG_VENUE_ADMIN_REPO,
            "Exception saat menyetujui klaim lokasi $cleanClaimId: ${error.message}",
            error,
        )
        runOnMainThread { onError("Gagal menyetujui pengajuan klaim lokasi.") }
    }
}

/**
 * Menolak pengajuan klaim venue oleh Admin melalui `runTransaction` dengan alasan penolakan wajib
 * (1..500 karakter), memverifikasi `status == "PENDING"` di server terlebih dahulu.
 */
fun rejectVenueClaimRequest(
    claim: VenueClaimRequestItem,
    rejectionReason: String,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    onConflict: ((String) -> Unit)? = null,
) {
    val cleanClaimId = claim.id.trim()
    if (cleanClaimId.isEmpty()) {
        runOnMainThread { onError("ID pengajuan klaim lokasi tidak valid.") }
        return
    }
    val cleanReason = rejectionReason.trim()
    if (cleanReason.isEmpty()) {
        runOnMainThread { onError("Alasan penolakan wajib diisi.") }
        return
    }
    if (cleanReason.length > VENUE_CLAIM_REJECTION_REASON_MAX_LENGTH) {
        runOnMainThread {
            onError("Alasan penolakan maksimal $VENUE_CLAIM_REJECTION_REASON_MAX_LENGTH karakter.")
        }
        return
    }

    val currentUser = currentUserOrNull()
    val adminUid = currentUser?.uid?.trim().orEmpty()
    if (adminUid.isEmpty()) {
        runOnMainThread { onError("Sesi admin tidak ditemukan. Silakan masuk kembali.") }
        return
    }
    val adminName = currentUser.resolveDisplayName("Admin")

    try {
        val db = FirebaseFirestore.getInstance()
        val claimRef = db.collection(VENUE_CLAIM_REQUESTS_COLLECTION).document(cleanClaimId)
        val payload = buildRejectVenueClaimPayload(
            adminUid = adminUid,
            adminName = adminName,
            rejectionReason = cleanReason,
        )

        db.runTransaction { transaction ->
            val claimSnap = transaction.get(claimRef)
            if (!claimSnap.exists()) {
                throw VenueTransactionConflictException(
                    "Pengajuan klaim sudah dibatalkan pemilik atau sudah diproses Admin lain.",
                )
            }
            val serverStatus = claimSnap.getString("status")?.trim()?.uppercase(Locale.ROOT).orEmpty()
            if (serverStatus != VenueClaimRequestStatus.PENDING.firestoreValue) {
                throw VenueTransactionConflictException(
                    "Pengajuan klaim sudah dibatalkan pemilik atau sudah diproses Admin lain.",
                )
            }

            transaction.update(claimRef, payload)
            null
        }
            .addOnSuccessListener {
                runOnMainThread { onSuccess() }
            }
            .addOnFailureListener { error ->
                handleAdminTransactionFailure(
                    error = error,
                    logContext = "Gagal menolak klaim lokasi $cleanClaimId",
                    fallbackMessage = "Gagal menolak pengajuan klaim lokasi.",
                    onError = onError,
                    onConflict = onConflict,
                )
            }
    } catch (error: Exception) {
        Log.e(
            TAG_VENUE_ADMIN_REPO,
            "Exception saat menolak klaim lokasi $cleanClaimId: ${error.message}",
            error,
        )
        runOnMainThread { onError("Gagal menolak pengajuan klaim lokasi.") }
    }
}

private fun handleAdminTransactionFailure(
    error: Exception,
    logContext: String,
    fallbackMessage: String,
    onError: (String) -> Unit,
    onConflict: ((String) -> Unit)?,
) {
    val conflictMessage = extractTransactionConflictMessage(error)
    if (conflictMessage != null) {
        runOnMainThread {
            if (onConflict != null) {
                onConflict(conflictMessage)
            } else {
                onError(conflictMessage)
            }
        }
        return
    }
    Log.e(TAG_VENUE_ADMIN_REPO, "$logContext: ${error.message}", error)
    runOnMainThread {
        onError(mapAdminVenueFirestoreError(error, fallbackMessage))
    }
}

private fun mapAdminVenueFirestoreError(
    error: Exception,
    fallbackMessage: String,
): String {
    val firestoreException = error as? FirebaseFirestoreException
    return when (firestoreException?.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "Akses ditolak. Pastikan akun memiliki role admin dan aturan Firestore terbaru sudah diterapkan."
        FirebaseFirestoreException.Code.UNAVAILABLE ->
            "Koneksi ke server bermasalah. Periksa jaringan lalu coba lagi."
        else -> fallbackMessage
    }
}
