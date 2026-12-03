package com.example.olahragakuy.pages.venuefinder

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.olahragakuy.pages.business.ADMIN_DIRECT_EDIT_HISTORY_NOTE
import com.example.olahragakuy.pages.business.BusinessVenueApprovalStatus
import com.example.olahragakuy.pages.business.BusinessVenueFormInput
import com.example.olahragakuy.pages.business.BusinessVenueItem
import com.example.olahragakuy.pages.business.VENUE_HISTORIES_COLLECTION
import com.example.olahragakuy.pages.business.VenueHistoryAction
import com.example.olahragakuy.pages.business.VenueHistoryItem
import com.example.olahragakuy.pages.business.buildVenueHistoryPayload
import com.example.olahragakuy.pages.business.canonicalBusinessCategory
import com.example.olahragakuy.pages.business.filterApprovedActiveVenues
import com.example.olahragakuy.pages.business.parseBusinessVenueFromMap
import com.example.olahragakuy.pages.business.parseVenueHistoryFromMap
import com.example.olahragakuy.pages.business.sortHistoriesNewestFirst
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
import java.util.concurrent.ConcurrentHashMap

private const val TAG_VENUE_ADMIN_REPO = "VenueAdminRepository"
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
    )

private fun isBusinessVenueSubmission(request: VenueLocationRequestUiModel): Boolean =
    (request.approvedVenueId.isNotEmpty() && request.approvedVenueId == request.id) ||
        PendingBusinessVenueIds.contains(request.id)

/**
 * Mengamati pengajuan lokasi bisnis berstatus pending secara real-time dari dua sumber:
 * 1. Koleksi utama `venues` dengan `approvalStatus == "pending"` (alur Business Account).
 * 2. Koleksi lama `venue_requests` dengan `status == "PENDING"` (*backward-compatible*).
 * Penggabungan dan pengurutan dilakukan di sisi klien agar tidak membutuhkan composite index.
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
        var legacyError: String? = null
        var businessError: String? = null

        fun emitMergedLocked() {
            if (legacyError != null && businessError != null) {
                val errorMessage = businessError ?: legacyError ?: "Gagal memuat daftar pengajuan lokasi."
                runOnMainThread { onError(errorMessage) }
                return
            }
            val combinedById = LinkedHashMap<String, VenueLocationRequestUiModel>()
            businessRequests.forEach { combinedById[it.id] = it }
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
                        if (legacyRequests.isEmpty()) {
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
                ownerUid = adminUid,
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
                        createdBy = adminUid,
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
            ownerUid = adminUid,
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
    val resolvedOwnerUid = ownerUid.trim().ifEmpty { adminUid }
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
    val resolvedOwnerUid = venue.createdBy.trim().ifEmpty { adminUid }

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
 * Menerima pengajuan lokasi dari akun bisnis:
 * - Untuk pengajuan dari koleksi `venues` (alur Business Account): secara atomik memperbarui
 *   dokumen `venues/{venueId}` menjadi aktif & `approved`, menghapus `rejectionReason`,
 *   serta mencatat log `APPROVED` ke `venue_histories`.
 * - Untuk pengajuan lama dari koleksi `venue_requests`: membuat dokumen baru pada `venues`
 *   (beserta `operatingHours`), mengubah status `venue_requests` menjadi `APPROVED`,
 *   dan mencatat log `APPROVED` ke `venue_histories`.
 */
fun approveVenueLocationRequest(
    request: VenueLocationRequestUiModel,
    onSuccess: (VenueUiModel) -> Unit,
    onError: (String) -> Unit,
) {
    val currentUser = currentUserOrNull()
    val adminUid = currentUser?.uid?.trim().orEmpty()
    if (adminUid.isEmpty()) {
        runOnMainThread { onError("Sesi admin tidak ditemukan. Silakan masuk kembali.") }
        return
    }
    if (!isValidVenueCoordinate(request.coordinate)) {
        runOnMainThread { onError("Koordinat lokasi pada pengajuan tidak valid.") }
        return
    }
    val adminName = currentUser.resolveDisplayName("Admin")
    val normalizedHours = normalizeOperatingHours(request.operatingHours)

    try {
        val db = FirebaseFirestore.getInstance()
        if (isBusinessVenueSubmission(request)) {
            val venueRef = db.collection(VENUES_COLLECTION).document(request.id)
            val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()
            val ownerUid = request.requestedByUid.trim().ifEmpty { adminUid }

            val venueUpdatePayload = mapOf<String, Any>(
                "isActive" to true,
                "approvalStatus" to BusinessVenueApprovalStatus.APPROVED.firestoreValue,
                "approvedAt" to FieldValue.serverTimestamp(),
                "reviewedByUid" to adminUid,
                "reviewedByName" to adminName.trim().ifEmpty { "Admin" }.take(100),
                "updatedAt" to FieldValue.serverTimestamp(),
                "rejectionReason" to FieldValue.delete(),
            )
            val historyPayload = buildVenueHistoryPayload(
                venueId = request.id,
                venueName = request.name,
                sportCategory = request.sportCategory,
                ownerUid = ownerUid,
                action = VenueHistoryAction.APPROVED,
                actorUid = adminUid,
                actorName = adminName,
                note = "Lokasi disetujui Admin dan tampil di peta umum.",
            )

            db.batch()
                .update(venueRef, venueUpdatePayload)
                .set(historyRef, historyPayload)
                .commit()
                .addOnSuccessListener {
                    PendingBusinessVenueIds.remove(request.id)
                    runOnMainThread {
                        onSuccess(
                            VenueUiModel(
                                id = request.id,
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
                            ),
                        )
                    }
                }
                .addOnFailureListener { error ->
                    Log.e(
                        TAG_VENUE_ADMIN_REPO,
                        "Gagal menyetujui pengajuan venue bisnis ${request.id}: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(mapAdminVenueFirestoreError(error, "Gagal menyetujui pengajuan lokasi."))
                    }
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

        db.batch()
            .set(newVenueRef, newVenuePayload)
            .update(requestRef, requestUpdatePayload)
            .set(historyRef, historyPayload)
            .commit()
            .addOnSuccessListener {
                runOnMainThread {
                    onSuccess(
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
                        ),
                    )
                }
            }
            .addOnFailureListener { error ->
                Log.e(TAG_VENUE_ADMIN_REPO, "Gagal menyetujui pengajuan ${request.id}: ${error.message}", error)
                runOnMainThread {
                    onError(mapAdminVenueFirestoreError(error, "Gagal menyetujui pengajuan lokasi."))
                }
            }
    } catch (error: Exception) {
        Log.e(TAG_VENUE_ADMIN_REPO, "Exception menyetujui pengajuan ${request.id}: ${error.message}", error)
        runOnMainThread { onError("Gagal menyetujui pengajuan lokasi.") }
    }
}

/**
 * Menolak pengajuan lokasi dari akun bisnis:
 * - Untuk pengajuan dari koleksi `venues` (alur Business Account): secara atomik memperbarui
 *   dokumen `venues/{venueId}` menjadi `isActive = false`, `approvalStatus = "rejected"`,
 *   menyimpan alasan penolakan, serta mencatat log `REJECTED` ke `venue_histories`.
 * - Untuk pengajuan lama dari koleksi `venue_requests`: mengubah status dokumen `venue_requests`
 *   menjadi `REJECTED` sekaligus mencatat log `REJECTED` ke `venue_histories`.
 */
fun declineVenueLocationRequest(
    request: VenueLocationRequestUiModel,
    reason: String = "",
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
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
        if (isBusinessVenueSubmission(request)) {
            val venueRef = db.collection(VENUES_COLLECTION).document(request.id)
            val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()
            val ownerUid = request.requestedByUid.trim().ifEmpty { adminUid }

            val venueUpdatePayload = mapOf<String, Any>(
                "isActive" to false,
                "approvalStatus" to BusinessVenueApprovalStatus.REJECTED.firestoreValue,
                "rejectionReason" to cleanReason,
                "reviewedByUid" to adminUid,
                "reviewedByName" to adminName.trim().ifEmpty { "Admin" }.take(100),
                "updatedAt" to FieldValue.serverTimestamp(),
                "approvedAt" to FieldValue.delete(),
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

            db.batch()
                .update(venueRef, venueUpdatePayload)
                .set(historyRef, historyPayload)
                .commit()
                .addOnSuccessListener {
                    PendingBusinessVenueIds.remove(request.id)
                    runOnMainThread { onSuccess() }
                }
                .addOnFailureListener { error ->
                    Log.e(
                        TAG_VENUE_ADMIN_REPO,
                        "Gagal menolak pengajuan venue bisnis ${request.id}: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(mapAdminVenueFirestoreError(error, "Gagal menolak pengajuan lokasi."))
                    }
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

        db.batch()
            .update(requestRef, updatePayload)
            .set(historyRef, historyPayload)
            .commit()
            .addOnSuccessListener { runOnMainThread { onSuccess() } }
            .addOnFailureListener { error ->
                Log.e(TAG_VENUE_ADMIN_REPO, "Gagal menolak pengajuan ${request.id}: ${error.message}", error)
                runOnMainThread {
                    onError(mapAdminVenueFirestoreError(error, "Gagal menolak pengajuan lokasi."))
                }
            }
    } catch (error: Exception) {
        Log.e(TAG_VENUE_ADMIN_REPO, "Exception menolak pengajuan ${request.id}: ${error.message}", error)
        runOnMainThread { onError("Gagal menolak pengajuan lokasi.") }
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
