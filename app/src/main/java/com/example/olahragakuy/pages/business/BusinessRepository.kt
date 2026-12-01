package com.example.olahragakuy.pages.business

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
import java.util.Locale

private const val TAG_BUSINESS_REPO = "BusinessRepository"
private const val USERS_COLLECTION = "users"

private val BusinessMainHandler = Handler(Looper.getMainLooper())

private fun runOnMainThread(action: () -> Unit) {
    if (Looper.myLooper() == Looper.getMainLooper()) {
        action()
    } else {
        BusinessMainHandler.post(action)
    }
}

/**
 * Mengubah role akun milik pengguna yang sedang login antara akun biasa (`member`)
 * dan akun bisnis (`business`).
 *
 * Secara defensif menolak perubahan bila target adalah `admin` atau bila akun saat ini
 * sudah berstatus `admin`.
 */
fun switchAccountRole(
    targetRole: String,
    businessName: String? = null,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
) {
    val cleanTarget = targetRole.trim().lowercase(Locale.ROOT)
    if (cleanTarget == ACCOUNT_ROLE_ADMIN) {
        runOnMainThread { onError("Role admin tidak dapat diatur dari pengaturan akun.") }
        return
    }
    if (cleanTarget != ACCOUNT_ROLE_BUSINESS &&
        cleanTarget != ACCOUNT_ROLE_MEMBER &&
        cleanTarget != ACCOUNT_ROLE_USER
    ) {
        runOnMainThread { onError("Jenis akun tujuan tidak valid.") }
        return
    }

    val currentUser = currentUserOrNull()
    val uid = currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty()) {
        runOnMainThread { onError("Sesi pengguna tidak ditemukan. Silakan masuk kembali.") }
        return
    }

    try {
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection(USERS_COLLECTION).document(uid)

        userRef.get()
            .addOnSuccessListener { snapshot ->
                val currentRole = snapshot.getString("role")
                if (isAdminRole(currentRole)) {
                    runOnMainThread {
                        onError("Akun Admin tidak dapat dialihkan melalui menu ini.")
                    }
                    return@addOnSuccessListener
                }

                val payload = if (cleanTarget == ACCOUNT_ROLE_BUSINESS) {
                    buildSwitchToBusinessRolePayload(businessName)
                } else {
                    buildSwitchToRegularRolePayload()
                }

                userRef.update(payload)
                    .addOnSuccessListener {
                        runOnMainThread { onSuccess() }
                    }
                    .addOnFailureListener { error ->
                        Log.e(
                            TAG_BUSINESS_REPO,
                            "Gagal memperbarui role akun ke $cleanTarget: ${error.message}",
                            error,
                        )
                        runOnMainThread {
                            onError(
                                mapBusinessFirestoreError(
                                    error = error,
                                    fallbackMessage = "Gagal memperbarui tipe akun.",
                                ),
                            )
                        }
                    }
            }
            .addOnFailureListener { error ->
                Log.e(
                    TAG_BUSINESS_REPO,
                    "Gagal membaca profil pengguna sebelum switch role: ${error.message}",
                    error,
                )
                runOnMainThread {
                    onError(
                        mapBusinessFirestoreError(
                            error = error,
                            fallbackMessage = "Gagal memverifikasi status akun.",
                        ),
                    )
                }
            }
    } catch (error: Exception) {
        Log.e(TAG_BUSINESS_REPO, "Exception saat switch role akun: ${error.message}", error)
        runOnMainThread { onError("Gagal memperbarui tipe akun.") }
    }
}

/**
 * Mengamati seluruh venue milik [ownerUid] pada koleksi `venues` secara real-time.
 * Query hanya memakai `.whereEqualTo("createdBy", ownerUid)` agar bebas composite index;
 * pemilahan status (`approved`, `pending`, `rejected`) & pengurutan dilakukan di klien.
 */
fun observeOwnedBusinessVenues(
    ownerUid: String,
    refreshRegistry: RefreshRegistry? = null,
    onUpdate: (List<BusinessVenueItem>) -> Unit,
    onError: (String) -> Unit = {},
): ListenerRegistration? {
    val cleanUid = ownerUid.trim()
    if (cleanUid.isEmpty()) {
        runOnMainThread { onUpdate(emptyList()) }
        return null
    }

    return try {
        FirebaseFirestore.getInstance()
            .collection(BUSINESS_VENUES_COLLECTION)
            .whereEqualTo("createdBy", cleanUid)
            .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                if (error != null) {
                    Log.e(
                        TAG_BUSINESS_REPO,
                        "Gagal mengamati venue milik $cleanUid: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(
                            mapBusinessFirestoreError(
                                error = error,
                                fallbackMessage = "Gagal memuat daftar lokasi milik Anda.",
                            ),
                        )
                    }
                    return@addRefreshableSnapshotListener
                }
                val parsed = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    parseBusinessVenueFromMap(doc.id, doc.data.orEmpty())
                }
                runOnMainThread { onUpdate(parsed) }
            }
    } catch (error: Exception) {
        Log.e(TAG_BUSINESS_REPO, "Exception mengamati venue milik $cleanUid: ${error.message}", error)
        runOnMainThread { onError("Gagal memuat daftar lokasi milik Anda.") }
        null
    }
}

/**
 * Mengamati riwayat aktivitas & persetujuan venue milik [ownerUid] pada koleksi `venue_histories`.
 * Query hanya memakai `.whereEqualTo("ownerUid", ownerUid)` agar bebas composite index;
 * pengurutan terbaru di atas dilakukan di sisi klien.
 */
fun observeVenueHistories(
    ownerUid: String,
    refreshRegistry: RefreshRegistry? = null,
    onUpdate: (List<VenueHistoryItem>) -> Unit,
    onError: (String) -> Unit = {},
): ListenerRegistration? {
    val cleanUid = ownerUid.trim()
    if (cleanUid.isEmpty()) {
        runOnMainThread { onUpdate(emptyList()) }
        return null
    }

    return try {
        FirebaseFirestore.getInstance()
            .collection(VENUE_HISTORIES_COLLECTION)
            .whereEqualTo("ownerUid", cleanUid)
            .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                if (error != null) {
                    Log.e(
                        TAG_BUSINESS_REPO,
                        "Gagal mengamati riwayat venue milik $cleanUid: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(
                            mapBusinessFirestoreError(
                                error = error,
                                fallbackMessage = "Gagal memuat riwayat pengajuan lokasi.",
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
            TAG_BUSINESS_REPO,
            "Exception mengamati riwayat venue milik $cleanUid: ${error.message}",
            error,
        )
        runOnMainThread { onError("Gagal memuat riwayat pengajuan lokasi.") }
        null
    }
}

/**
 * Mengunggah foto venue ke Cloudinary memakai helper proyek [PostPhotoUploader],
 * dengan jaminan seluruh callback dijalankan pada Main Thread.
 */
fun uploadBusinessVenuePhoto(
    context: Context,
    uri: Uri,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit,
    onWaiting: () -> Unit = {},
) {
    PostPhotoUploader.upload(
        context = context.applicationContext,
        uri = uri,
        onSuccess = { url -> runOnMainThread { onSuccess(url) } },
        onError = { message ->
            Log.e(TAG_BUSINESS_REPO, "Gagal mengunggah foto venue ke Cloudinary: $message")
            runOnMainThread { onError(message) }
        },
        onWaiting = { runOnMainThread { onWaiting() } },
    )
}

/**
 * Mengajukan lokasi olahraga baru dari Akun Bisnis ke `venues/{venueId}`
 * (`approvalStatus = "pending"`, `isActive = false`, `createdBy = currentUid`)
 * sekaligus mencatat entri `SUBMITTED` pada `venue_histories` secara atomik.
 */
fun submitBusinessVenue(
    input: BusinessVenueFormInput,
    ownerName: String = "",
    note: String = "Pengajuan lokasi baru dikirim untuk ditinjau Admin.",
    onSuccess: (venueId: String) -> Unit,
    onError: (String) -> Unit,
) {
    val validation = validateBusinessVenueForm(input = input, allowPendingLocalPhoto = false)
    if (!validation.isValid) {
        runOnMainThread { onError(validation.firstError ?: "Lengkapi data lokasi terlebih dahulu.") }
        return
    }

    val currentUser = currentUserOrNull()
    val uid = currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty()) {
        runOnMainThread { onError("Sesi pengguna tidak ditemukan. Silakan masuk kembali.") }
        return
    }
    val resolvedOwnerName = ownerName.trim().ifEmpty { currentUser.resolveDisplayName("Pemilik Bisnis") }

    try {
        val db = FirebaseFirestore.getInstance()
        val venueRef = db.collection(BUSINESS_VENUES_COLLECTION).document()
        val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()

        val venuePayload = buildCreateBusinessVenuePayload(
            input = input,
            createdByUid = uid,
            ownerName = resolvedOwnerName,
        )
        val historyPayload = buildVenueHistoryPayload(
            venueId = venueRef.id,
            venueName = input.name,
            sportCategory = canonicalBusinessCategory(input.sportCategory),
            ownerUid = uid,
            action = VenueHistoryAction.SUBMITTED,
            actorUid = uid,
            actorName = resolvedOwnerName,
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
                Log.e(TAG_BUSINESS_REPO, "Gagal mengajukan venue baru: ${error.message}", error)
                runOnMainThread {
                    onError(
                        mapBusinessFirestoreError(
                            error = error,
                            fallbackMessage = "Gagal mengirim pengajuan lokasi.",
                        ),
                    )
                }
            }
    } catch (error: Exception) {
        Log.e(TAG_BUSINESS_REPO, "Exception saat mengajukan venue baru: ${error.message}", error)
        runOnMainThread { onError("Gagal mengirim pengajuan lokasi.") }
    }
}

/**
 * Memperbarui data lokasi (baik venue aktif yang diedit maupun pengajuan yang ditolak/pending)
 * lalu mengembalikan statusnya ke `pending` (`isActive = false`) dan membersihkan metadata
 * review lama, sekaligus mencatat entri `EDITED` pada `venue_histories` secara atomik.
 */
fun editAndResubmitBusinessVenue(
    venueId: String,
    input: BusinessVenueFormInput,
    ownerName: String = "",
    note: String = "Data lokasi diperbarui dan diajukan ulang untuk persetujuan Admin.",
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

    val currentUser = currentUserOrNull()
    val uid = currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty()) {
        runOnMainThread { onError("Sesi pengguna tidak ditemukan. Silakan masuk kembali.") }
        return
    }
    val resolvedOwnerName = ownerName.trim().ifEmpty { currentUser.resolveDisplayName("Pemilik Bisnis") }

    try {
        val db = FirebaseFirestore.getInstance()
        val venueRef = db.collection(BUSINESS_VENUES_COLLECTION).document(cleanVenueId)
        val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()

        val updatePayload = buildEditAndResubmitBusinessVenuePayload(
            input = input,
            ownerName = resolvedOwnerName,
        )
        val historyPayload = buildVenueHistoryPayload(
            venueId = cleanVenueId,
            venueName = input.name,
            sportCategory = canonicalBusinessCategory(input.sportCategory),
            ownerUid = uid,
            action = VenueHistoryAction.EDITED,
            actorUid = uid,
            actorName = resolvedOwnerName,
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
                    TAG_BUSINESS_REPO,
                    "Gagal memperbarui venue $cleanVenueId: ${error.message}",
                    error,
                )
                runOnMainThread {
                    onError(
                        mapBusinessFirestoreError(
                            error = error,
                            fallbackMessage = "Gagal menyimpan perubahan lokasi.",
                        ),
                    )
                }
            }
    } catch (error: Exception) {
        Log.e(TAG_BUSINESS_REPO, "Exception saat memperbarui venue $cleanVenueId: ${error.message}", error)
        runOnMainThread { onError("Gagal menyimpan perubahan lokasi.") }
    }
}

/**
 * Menghapus lokasi aktif secara lunak (Soft Delete): mengubah `isActive = false`,
 * `approvalStatus = "deleted"`, dan `updatedAt = serverTimestamp`, lalu mencatat
 * entri `DELETED` pada `venue_histories` secara atomik.
 */
fun softDeleteBusinessVenue(
    venue: BusinessVenueItem,
    actorName: String = "",
    note: String = "Lokasi dinonaktifkan oleh pemilik bisnis.",
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
) {
    val cleanVenueId = venue.id.trim()
    if (cleanVenueId.isEmpty()) {
        runOnMainThread { onError("ID lokasi tidak valid.") }
        return
    }

    val currentUser = currentUserOrNull()
    val uid = currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty()) {
        runOnMainThread { onError("Sesi pengguna tidak ditemukan. Silakan masuk kembali.") }
        return
    }
    val resolvedActorName = actorName.trim()
        .ifEmpty { venue.ownerName.trim() }
        .ifEmpty { currentUser.resolveDisplayName("Pemilik Bisnis") }

    try {
        val db = FirebaseFirestore.getInstance()
        val venueRef = db.collection(BUSINESS_VENUES_COLLECTION).document(cleanVenueId)
        val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()

        val deletePayload = buildSoftDeleteBusinessVenuePayload()
        val historyPayload = buildVenueHistoryPayload(
            venueId = cleanVenueId,
            venueName = venue.name,
            sportCategory = venue.sportCategory,
            ownerUid = uid,
            action = VenueHistoryAction.DELETED,
            actorUid = uid,
            actorName = resolvedActorName,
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
                    TAG_BUSINESS_REPO,
                    "Gagal menghapus (soft delete) venue $cleanVenueId: ${error.message}",
                    error,
                )
                runOnMainThread {
                    onError(
                        mapBusinessFirestoreError(
                            error = error,
                            fallbackMessage = "Gagal menghapus lokasi.",
                        ),
                    )
                }
            }
    } catch (error: Exception) {
        Log.e(
            TAG_BUSINESS_REPO,
            "Exception saat menghapus (soft delete) venue $cleanVenueId: ${error.message}",
            error,
        )
        runOnMainThread { onError("Gagal menghapus lokasi.") }
    }
}

/**
 * Membatalkan pengajuan lokasi yang masih berstatus `pending` dengan Hard Delete
 * dokumen pada `venues/{venueId}` serta mencatat entri `CANCELLED` pada `venue_histories`
 * secara atomik.
 */
fun cancelPendingBusinessVenue(
    venue: BusinessVenueItem,
    actorName: String = "",
    note: String = "Pengajuan lokasi dibatalkan oleh pemilik bisnis.",
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
) {
    val cleanVenueId = venue.id.trim()
    if (cleanVenueId.isEmpty()) {
        runOnMainThread { onError("ID pengajuan lokasi tidak valid.") }
        return
    }
    if (venue.approvalStatus != BusinessVenueApprovalStatus.PENDING) {
        runOnMainThread { onError("Hanya pengajuan berstatus menunggu ACC yang dapat dibatalkan.") }
        return
    }

    val currentUser = currentUserOrNull()
    val uid = currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty()) {
        runOnMainThread { onError("Sesi pengguna tidak ditemukan. Silakan masuk kembali.") }
        return
    }
    val resolvedActorName = actorName.trim()
        .ifEmpty { venue.ownerName.trim() }
        .ifEmpty { currentUser.resolveDisplayName("Pemilik Bisnis") }

    try {
        val db = FirebaseFirestore.getInstance()
        val venueRef = db.collection(BUSINESS_VENUES_COLLECTION).document(cleanVenueId)
        val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()

        val historyPayload = buildVenueHistoryPayload(
            venueId = cleanVenueId,
            venueName = venue.name,
            sportCategory = venue.sportCategory,
            ownerUid = uid,
            action = VenueHistoryAction.CANCELLED,
            actorUid = uid,
            actorName = resolvedActorName,
            note = note,
        )

        db.batch()
            .delete(venueRef)
            .set(historyRef, historyPayload)
            .commit()
            .addOnSuccessListener {
                runOnMainThread { onSuccess() }
            }
            .addOnFailureListener { error ->
                Log.e(
                    TAG_BUSINESS_REPO,
                    "Gagal membatalkan pengajuan venue $cleanVenueId: ${error.message}",
                    error,
                )
                runOnMainThread {
                    onError(
                        mapBusinessFirestoreError(
                            error = error,
                            fallbackMessage = "Gagal membatalkan pengajuan lokasi.",
                        ),
                    )
                }
            }
    } catch (error: Exception) {
        Log.e(
            TAG_BUSINESS_REPO,
            "Exception saat membatalkan pengajuan venue $cleanVenueId: ${error.message}",
            error,
        )
        runOnMainThread { onError("Gagal membatalkan pengajuan lokasi.") }
    }
}

private fun mapBusinessFirestoreError(
    error: Exception,
    fallbackMessage: String,
): String {
    val firestoreException = error as? FirebaseFirestoreException
    return when (firestoreException?.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "Akses ditolak oleh Firestore Rules. Pastikan akun berstatus Akun Bisnis dan aturan Firestore terbaru sudah diterapkan."
        FirebaseFirestoreException.Code.UNAVAILABLE ->
            "Koneksi ke server bermasalah. Periksa jaringan lalu coba lagi."
        FirebaseFirestoreException.Code.NOT_FOUND ->
            "Data tidak ditemukan di server."
        else -> fallbackMessage
    }
}
