package com.example.olahragakuy.pages.venuefinder

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.olahragakuy.pages.business.BusinessVenueApprovalStatus
import com.example.olahragakuy.pages.business.BusinessVenueItem
import com.example.olahragakuy.pages.business.VENUE_HISTORIES_COLLECTION
import com.example.olahragakuy.pages.business.VenueHistoryAction
import com.example.olahragakuy.pages.business.buildVenueHistoryPayload
import com.example.olahragakuy.pages.business.parseBusinessVenueFromMap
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
 * Menambahkan lokasi olahraga baru secara langsung oleh Admin ke koleksi Firestore `venues`.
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

    fun writeVenueDocument(uploadedImageUrl: String) {
        try {
            val db = FirebaseFirestore.getInstance()
            val docRef = db.collection(VENUES_COLLECTION).document()
            val payload = buildNewVenuePayload(
                name = name,
                sportCategory = sportCategory,
                description = description,
                imageUrl = uploadedImageUrl,
                coordinate = coordinate,
                createdByUid = adminUid,
                address = address,
            )
            docRef.set(payload)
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
                    )
                    runOnMainThread { onSuccess(created) }
                }
                .addOnFailureListener { error ->
                    Log.e(TAG_VENUE_ADMIN_REPO, "Gagal menyimpan venue baru: ${error.message}", error)
                    runOnMainThread {
                        onError(mapAdminVenueFirestoreError(error, "Gagal menyimpan lokasi baru."))
                    }
                }
        } catch (error: Exception) {
            Log.e(TAG_VENUE_ADMIN_REPO, "Exception menyimpan venue baru: ${error.message}", error)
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
 * Menerima pengajuan lokasi dari akun bisnis:
 * - Untuk pengajuan dari koleksi `venues` (alur Business Account): secara atomik memperbarui
 *   dokumen `venues/{venueId}` menjadi aktif & `approved`, menghapus `rejectionReason`,
 *   serta mencatat log `APPROVED` ke `venue_histories`.
 * - Untuk pengajuan lama dari koleksi `venue_requests`: mempertahankan alur lama dengan
 *   membuat dokumen baru pada `venues` dan mengubah status `venue_requests` menjadi `APPROVED`.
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

        val newVenuePayload = buildNewVenuePayload(
            name = request.name,
            sportCategory = request.sportCategory,
            description = request.description,
            imageUrl = request.imageUrl,
            coordinate = request.coordinate,
            createdByUid = adminUid,
            address = request.address,
            sourceRequestId = request.id,
            requestedByUid = request.requestedByUid,
            requestedByName = request.requestedByName,
        )
        val requestUpdatePayload = buildApproveVenueRequestUpdate(
            adminUid = adminUid,
            adminName = adminName,
            approvedVenueId = newVenueRef.id,
        )

        db.batch()
            .set(newVenueRef, newVenuePayload)
            .update(requestRef, requestUpdatePayload)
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
                            createdBy = adminUid,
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
 * - Untuk pengajuan lama dari koleksi `venue_requests`: mempertahankan alur lama dengan
 *   mengubah status dokumen `venue_requests` menjadi `REJECTED`.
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

    try {
        val db = FirebaseFirestore.getInstance()
        if (isBusinessVenueSubmission(request)) {
            val venueRef = db.collection(VENUES_COLLECTION).document(request.id)
            val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()
            val ownerUid = request.requestedByUid.trim().ifEmpty { adminUid }
            val cleanReason = reason.trim().take(ADMIN_VENUE_REJECTION_REASON_MAX_LENGTH)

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
        val updatePayload = buildRejectVenueRequestUpdate(
            adminUid = adminUid,
            adminName = adminName,
            reason = reason,
        )
        requestRef.update(updatePayload)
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
