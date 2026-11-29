package com.example.olahragakuy.pages.venuefinder

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.olahragakuy.pages.posts.PostPhotoUploader
import com.example.olahragakuy.pages.posts.currentUserOrNull
import com.example.olahragakuy.pages.posts.resolveDisplayName
import com.example.olahragakuy.ui.components.RefreshRegistry
import com.example.olahragakuy.ui.components.addRefreshableSnapshotListener
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration

private const val TAG_VENUE_ADMIN_REPO = "VenueAdminRepository"
private val MainThreadHandler = Handler(Looper.getMainLooper())

private fun runOnMainThread(action: () -> Unit) {
    if (Looper.myLooper() == Looper.getMainLooper()) {
        action()
    } else {
        MainThreadHandler.post(action)
    }
}

/**
 * Mengamati pengajuan lokasi bisnis berstatus `PENDING` pada koleksi `venue_requests`
 * secara real-time. Pengurutan dilakukan di sisi klien agar tidak membutuhkan composite index.
 */
fun observePendingVenueRequests(
    refreshRegistry: RefreshRegistry? = null,
    onResult: (List<VenueLocationRequestUiModel>) -> Unit,
    onError: (String) -> Unit = {},
): ListenerRegistration? {
    return try {
        FirebaseFirestore.getInstance()
            .collection(VENUE_REQUESTS_COLLECTION)
            .whereEqualTo("status", VENUE_REQUEST_STATUS_PENDING)
            .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                if (error != null) {
                    Log.e(
                        TAG_VENUE_ADMIN_REPO,
                        "Gagal mengamati koleksi $VENUE_REQUESTS_COLLECTION: ${error.message}",
                        error,
                    )
                    onError(mapAdminVenueFirestoreError(error, "Gagal memuat daftar pengajuan lokasi."))
                    return@addRefreshableSnapshotListener
                }
                if (snapshot == null) {
                    onResult(emptyList())
                    return@addRefreshableSnapshotListener
                }
                val parsed = snapshot.documents.mapNotNull { doc ->
                    parseVenueLocationRequestFromMap(doc.id, doc.data.orEmpty())
                }
                onResult(filterPendingVenueRequests(parsed))
            }
    } catch (error: Exception) {
        Log.e(
            TAG_VENUE_ADMIN_REPO,
            "Exception saat mengamati koleksi $VENUE_REQUESTS_COLLECTION: ${error.message}",
            error,
        )
        onError("Gagal memuat daftar pengajuan lokasi.")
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
 * secara atomik membuat dokumen aktif baru di koleksi `venues` dan mengubah status
 * dokumen pada `venue_requests` menjadi `APPROVED`.
 */
fun approveVenueLocationRequest(
    request: VenueLocationRequestUiModel,
    onSuccess: (VenueUiModel) -> Unit,
    onError: (String) -> Unit,
) {
    val currentUser = currentUserOrNull()
    val adminUid = currentUser?.uid?.trim().orEmpty()
    if (adminUid.isEmpty()) {
        onError("Sesi admin tidak ditemukan. Silakan masuk kembali.")
        return
    }
    if (!isValidVenueCoordinate(request.coordinate)) {
        onError("Koordinat lokasi pada pengajuan tidak valid.")
        return
    }
    val adminName = currentUser.resolveDisplayName("Admin")

    try {
        val db = FirebaseFirestore.getInstance()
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
            .addOnFailureListener { error ->
                Log.e(TAG_VENUE_ADMIN_REPO, "Gagal menyetujui pengajuan ${request.id}: ${error.message}", error)
                onError(mapAdminVenueFirestoreError(error, "Gagal menyetujui pengajuan lokasi."))
            }
    } catch (error: Exception) {
        Log.e(TAG_VENUE_ADMIN_REPO, "Exception menyetujui pengajuan ${request.id}: ${error.message}", error)
        onError("Gagal menyetujui pengajuan lokasi.")
    }
}

/**
 * Menolak pengajuan lokasi dari akun bisnis dengan mengubah status dokumen pada
 * `venue_requests` menjadi `REJECTED`.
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
        onError("Sesi admin tidak ditemukan. Silakan masuk kembali.")
        return
    }
    val adminName = currentUser.resolveDisplayName("Admin")

    try {
        val db = FirebaseFirestore.getInstance()
        val requestRef = db.collection(VENUE_REQUESTS_COLLECTION).document(request.id)
        val updatePayload = buildRejectVenueRequestUpdate(
            adminUid = adminUid,
            adminName = adminName,
            reason = reason,
        )
        requestRef.update(updatePayload)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { error ->
                Log.e(TAG_VENUE_ADMIN_REPO, "Gagal menolak pengajuan ${request.id}: ${error.message}", error)
                onError(mapAdminVenueFirestoreError(error, "Gagal menolak pengajuan lokasi."))
            }
    } catch (error: Exception) {
        Log.e(TAG_VENUE_ADMIN_REPO, "Exception menolak pengajuan ${request.id}: ${error.message}", error)
        onError("Gagal menolak pengajuan lokasi.")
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
