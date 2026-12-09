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
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.business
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
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val strings = AppStringsProvider.get(language).business
    val cleanTarget = targetRole.trim().lowercase(Locale.ROOT)
    if (cleanTarget == ACCOUNT_ROLE_ADMIN) {
        runOnMainThread { onError(strings.repoAdminRoleBlocked) }
        return
    }
    if (cleanTarget != ACCOUNT_ROLE_BUSINESS && cleanTarget != ACCOUNT_ROLE_MEMBER) {
        runOnMainThread { onError(strings.repoInvalidTargetRole) }
        return
    }

    val currentUser = currentUserOrNull()
    val uid = currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty()) {
        runOnMainThread { onError(strings.repoSessionExpired) }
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
                        onError(strings.repoAdminCannotSwitchHere)
                    }
                    return@addOnSuccessListener
                }

                val existingBusinessName = snapshot.getString("businessName")?.trim().orEmpty()
                val payload = if (cleanTarget == ACCOUNT_ROLE_BUSINESS) {
                    if (existingBusinessName.isBlank()) {
                        val cleanBusinessName = businessName?.trim().orEmpty()
                        if (cleanBusinessName.isEmpty()) {
                            runOnMainThread {
                                onError(strings.repoFirstBusinessNameRequired)
                            }
                            return@addOnSuccessListener
                        }
                        if (cleanBusinessName.length > BUSINESS_NAME_MAX_LENGTH) {
                            runOnMainThread {
                                onError(strings.formatBusinessNameMaxLength(BUSINESS_NAME_MAX_LENGTH))
                            }
                            return@addOnSuccessListener
                        }
                        buildSwitchToBusinessRolePayload(cleanBusinessName)
                    } else {
                        // Nama bisnis sudah terkunci: jangan kirim key "businessName" agar lolos firestore.rules.
                        buildSwitchToBusinessRolePayload(businessName = null)
                    }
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
                                    fallbackMessage = strings.repoFailUpdateRole,
                                    language = language,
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
                            fallbackMessage = strings.repoFailVerifyAccount,
                            language = language,
                        ),
                    )
                }
            }
    } catch (error: Exception) {
        Log.e(TAG_BUSINESS_REPO, "Exception saat switch role akun: ${error.message}", error)
        runOnMainThread { onError(strings.repoFailUpdateRole) }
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
    language: AppLanguage = AppLanguageHolder.currentLanguage,
): ListenerRegistration? {
    val strings = AppStringsProvider.get(language).business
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
                                fallbackMessage = strings.repoFailLoadMyVenues,
                                language = language,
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
        runOnMainThread { onError(strings.repoFailLoadMyVenues) }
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
    language: AppLanguage = AppLanguageHolder.currentLanguage,
): ListenerRegistration? {
    val strings = AppStringsProvider.get(language).business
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
                                fallbackMessage = strings.repoFailLoadHistories,
                                language = language,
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
        runOnMainThread { onError(strings.repoFailLoadHistories) }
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
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val strings = AppStringsProvider.get(language).business
    PostPhotoUploader.upload(
        context = context.applicationContext,
        uri = uri,
        onSuccess = { url -> runOnMainThread { onSuccess(url) } },
        onError = { message ->
            Log.e(TAG_BUSINESS_REPO, "Gagal mengunggah foto venue ke Cloudinary: $message")
            runOnMainThread { onError(message.ifBlank { strings.repoUploadPhotoFailed }) }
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
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val strings = AppStringsProvider.get(language).business
    val validation = validateBusinessVenueForm(
        input = input,
        allowPendingLocalPhoto = false,
        language = language,
    )
    if (!validation.isValid) {
        runOnMainThread { onError(validation.firstError ?: strings.repoCompleteVenueFormFirst) }
        return
    }

    val currentUser = currentUserOrNull()
    val uid = currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty()) {
        runOnMainThread { onError(strings.repoSessionExpired) }
        return
    }
    val resolvedOwnerName = ownerName.trim().ifEmpty { currentUser.resolveDisplayName(strings.defaultOwnerLabel) }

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
                            fallbackMessage = strings.repoFailSubmitVenue,
                            language = language,
                        ),
                    )
                }
            }
    } catch (error: Exception) {
        Log.e(TAG_BUSINESS_REPO, "Exception saat mengajukan venue baru: ${error.message}", error)
        runOnMainThread { onError(strings.repoFailSubmitVenue) }
    }
}

/**
 * Memperbarui data lokasi (pengajuan yang ditolak/pending) secara atomik via `runTransaction`,
 * memverifikasi kepemilikan & status server (`isActive == false`, `pending`/`rejected`),
 * lalu mengembalikan statusnya ke `pending` dan mencatat entri `EDITED` pada `venue_histories`.
 */
fun editAndResubmitBusinessVenue(
    venueId: String,
    input: BusinessVenueFormInput,
    ownerName: String = "",
    note: String = "Data lokasi diperbarui dan diajukan ulang untuk persetujuan Admin.",
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    onConflict: ((String) -> Unit)? = null,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val strings = AppStringsProvider.get(language).business
    val cleanVenueId = venueId.trim()
    if (cleanVenueId.isEmpty()) {
        runOnMainThread { onError(strings.repoInvalidVenueId) }
        return
    }
    val validation = validateBusinessVenueForm(
        input = input,
        allowPendingLocalPhoto = false,
        language = language,
    )
    if (!validation.isValid) {
        runOnMainThread { onError(validation.firstError ?: strings.repoCompleteVenueFormFirst) }
        return
    }

    val currentUser = currentUserOrNull()
    val uid = currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty()) {
        runOnMainThread { onError(strings.repoSessionExpired) }
        return
    }
    val resolvedOwnerName = ownerName.trim().ifEmpty { currentUser.resolveDisplayName(strings.defaultOwnerLabel) }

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

        db.runTransaction { transaction ->
            val snap = transaction.get(venueRef)
            if (!snap.exists()) {
                throw VenueTransactionConflictException(
                    strings.conflictSubmissionMissingOrCancelled,
                )
            }
            val serverOwner = snap.getString("createdBy")?.trim().orEmpty()
            if (serverOwner != uid) {
                throw VenueTransactionConflictException(
                    strings.conflictVenueNotOwnedByYou,
                )
            }
            val serverIsActive = snap.getBoolean("isActive") == true
            val serverStatus = snap.getString("approvalStatus")?.trim()?.lowercase(Locale.ROOT).orEmpty()
            val isEditableSubmission = !serverIsActive && (
                serverStatus == BusinessVenueApprovalStatus.PENDING.firestoreValue ||
                    serverStatus == BusinessVenueApprovalStatus.REJECTED.firestoreValue
                )
            if (!isEditableSubmission) {
                throw VenueTransactionConflictException(
                    strings.conflictSubmissionProcessedByAdmin,
                )
            }

            transaction.update(venueRef, updatePayload)
            transaction.set(historyRef, historyPayload)
            null
        }
            .addOnSuccessListener {
                runOnMainThread { onSuccess() }
            }
            .addOnFailureListener { error ->
                handleBusinessTransactionFailure(
                    error = error,
                    logContext = "Gagal memperbarui venue $cleanVenueId",
                    fallbackMessage = strings.repoFailSaveVenueChanges,
                    onError = onError,
                    onConflict = onConflict,
                    language = language,
                )
            }
    } catch (error: Exception) {
        Log.e(TAG_BUSINESS_REPO, "Exception saat memperbarui venue $cleanVenueId: ${error.message}", error)
        runOnMainThread { onError(strings.repoFailSaveVenueChanges) }
    }
}

/**
 * Menghapus lokasi aktif secara lunak (Soft Delete) melalui `runTransaction`:
 * memverifikasi dokumen masih aktif & milik pengguna, mengubah `isActive = false` dan
 * `approvalStatus = "deleted"`, lalu mencatat entri `DELETED` pada `venue_histories`.
 */
fun softDeleteBusinessVenue(
    venue: BusinessVenueItem,
    actorName: String = "",
    note: String = "Lokasi dinonaktifkan oleh pemilik bisnis.",
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    onConflict: ((String) -> Unit)? = null,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val strings = AppStringsProvider.get(language).business
    val cleanVenueId = venue.id.trim()
    if (cleanVenueId.isEmpty()) {
        runOnMainThread { onError(strings.repoInvalidVenueId) }
        return
    }

    val currentUser = currentUserOrNull()
    val uid = currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty()) {
        runOnMainThread { onError(strings.repoSessionExpired) }
        return
    }
    val resolvedActorName = actorName.trim()
        .ifEmpty { venue.ownerName.trim() }
        .ifEmpty { currentUser.resolveDisplayName(strings.defaultOwnerLabel) }

    try {
        val db = FirebaseFirestore.getInstance()
        val venueRef = db.collection(BUSINESS_VENUES_COLLECTION).document(cleanVenueId)
        val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()
        val deletePayload = buildSoftDeleteBusinessVenuePayload()

        db.runTransaction { transaction ->
            val snap = transaction.get(venueRef)
            if (!snap.exists()) {
                throw VenueTransactionConflictException(
                    strings.conflictVenueMissingOrDeactivated,
                )
            }
            val serverOwner = snap.getString("createdBy")?.trim().orEmpty()
            if (serverOwner != uid) {
                throw VenueTransactionConflictException(
                    strings.conflictVenueNotOwnedByYou,
                )
            }
            val serverIsActive = snap.getBoolean("isActive") == true
            val serverStatus = snap.getString("approvalStatus")?.trim()?.lowercase(Locale.ROOT).orEmpty()
            if (!serverIsActive || serverStatus != BusinessVenueApprovalStatus.APPROVED.firestoreValue) {
                throw VenueTransactionConflictException(
                    strings.conflictVenueAlreadyInactive,
                )
            }

            val serverName = snap.getString("name")?.trim()?.takeIf { it.isNotEmpty() } ?: venue.name
            val serverCategory = snap.getString("sportCategory")?.trim()?.takeIf { it.isNotEmpty() }
                ?: venue.sportCategory
            val historyPayload = buildVenueHistoryPayload(
                venueId = cleanVenueId,
                venueName = serverName,
                sportCategory = serverCategory,
                ownerUid = uid,
                action = VenueHistoryAction.DELETED,
                actorUid = uid,
                actorName = resolvedActorName,
                note = note,
            )

            transaction.update(venueRef, deletePayload)
            transaction.set(historyRef, historyPayload)
            null
        }
            .addOnSuccessListener {
                runOnMainThread { onSuccess() }
            }
            .addOnFailureListener { error ->
                handleBusinessTransactionFailure(
                    error = error,
                    logContext = "Gagal menghapus (soft delete) venue $cleanVenueId",
                    fallbackMessage = strings.repoFailDeleteVenue,
                    onError = onError,
                    onConflict = onConflict,
                    language = language,
                )
            }
    } catch (error: Exception) {
        Log.e(
            TAG_BUSINESS_REPO,
            "Exception saat menghapus (soft delete) venue $cleanVenueId: ${error.message}",
            error,
        )
        runOnMainThread { onError(strings.repoFailDeleteVenue) }
    }
}

/**
 * Membatalkan pengajuan lokasi yang masih berstatus `pending` via `runTransaction`:
 * membaca `venues/{venueId}` terlebih dahulu untuk memastikan dokumen masih ada, milik
 * pengguna, berstatus `pending`, dan `isActive == false` (anti-race condition dengan Admin),
 * lalu menghapus dokumen + menulis log `CANCELLED` secara atomik.
 */
fun cancelPendingBusinessVenue(
    venue: BusinessVenueItem,
    actorName: String = "",
    note: String = "Pengajuan lokasi dibatalkan oleh pemilik bisnis.",
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    onConflict: ((String) -> Unit)? = null,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val strings = AppStringsProvider.get(language).business
    val cleanVenueId = venue.id.trim()
    if (cleanVenueId.isEmpty()) {
        runOnMainThread { onError(strings.repoInvalidRequestId) }
        return
    }
    if (venue.approvalStatus != BusinessVenueApprovalStatus.PENDING) {
        runOnMainThread { onError(strings.repoOnlyPendingCanBeCancelled) }
        return
    }

    val currentUser = currentUserOrNull()
    val uid = currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty()) {
        runOnMainThread { onError(strings.repoSessionExpired) }
        return
    }
    val resolvedActorName = actorName.trim()
        .ifEmpty { venue.ownerName.trim() }
        .ifEmpty { currentUser.resolveDisplayName(strings.defaultOwnerLabel) }

    try {
        val db = FirebaseFirestore.getInstance()
        val venueRef = db.collection(BUSINESS_VENUES_COLLECTION).document(cleanVenueId)
        val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()

        db.runTransaction { transaction ->
            val snap = transaction.get(venueRef)
            if (!snap.exists()) {
                throw VenueTransactionConflictException(
                    strings.conflictSubmissionMissingOrCancelled,
                )
            }
            val serverOwner = snap.getString("createdBy")?.trim().orEmpty()
            if (serverOwner != uid) {
                throw VenueTransactionConflictException(
                    strings.conflictRequestNotOwnedByYou,
                )
            }
            val serverIsActive = snap.getBoolean("isActive") == true
            val serverStatus = snap.getString("approvalStatus")?.trim()?.lowercase(Locale.ROOT).orEmpty()
            if (serverIsActive || serverStatus != BusinessVenueApprovalStatus.PENDING.firestoreValue) {
                throw VenueTransactionConflictException(
                    strings.conflictCancelProcessedByAdmin,
                )
            }

            val serverName = snap.getString("name")?.trim()?.takeIf { it.isNotEmpty() } ?: venue.name
            val serverCategory = snap.getString("sportCategory")?.trim()?.takeIf { it.isNotEmpty() }
                ?: venue.sportCategory
            val historyPayload = buildVenueHistoryPayload(
                venueId = cleanVenueId,
                venueName = serverName,
                sportCategory = serverCategory,
                ownerUid = uid,
                action = VenueHistoryAction.CANCELLED,
                actorUid = uid,
                actorName = resolvedActorName,
                note = note,
            )

            transaction.delete(venueRef)
            transaction.set(historyRef, historyPayload)
            null
        }
            .addOnSuccessListener {
                runOnMainThread { onSuccess() }
            }
            .addOnFailureListener { error ->
                handleBusinessTransactionFailure(
                    error = error,
                    logContext = "Gagal membatalkan pengajuan venue $cleanVenueId",
                    fallbackMessage = strings.repoFailCancelSubmission,
                    onError = onError,
                    onConflict = onConflict,
                    language = language,
                )
            }
    } catch (error: Exception) {
        Log.e(
            TAG_BUSINESS_REPO,
            "Exception saat membatalkan pengajuan venue $cleanVenueId: ${error.message}",
            error,
        )
        runOnMainThread { onError(strings.repoFailCancelSubmission) }
    }
}

/**
 * Mengajukan draft perubahan (`pendingEdit`) untuk venue aktif melalui `runTransaction`:
 * memverifikasi dokumen masih ada, milik pengguna, dan berstatus aktif (`isActive == true`,
 * `approvalStatus == "approved"`) sebelum menyimpan draft edit + log `EDITED`.
 */
fun submitPendingEditForActiveVenue(
    venue: BusinessVenueItem,
    input: BusinessVenueFormInput,
    actorName: String = "",
    note: String = "Pengajuan edit lokasi aktif dikirim untuk persetujuan Admin.",
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    onConflict: ((String) -> Unit)? = null,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val strings = AppStringsProvider.get(language).business
    val cleanVenueId = venue.id.trim()
    if (cleanVenueId.isEmpty()) {
        runOnMainThread { onError(strings.repoInvalidVenueId) }
        return
    }
    if (!venue.isActive || venue.approvalStatus != BusinessVenueApprovalStatus.APPROVED) {
        runOnMainThread { onError(strings.repoOnlyActiveCanDraftEdit) }
        return
    }
    val validation = validateBusinessVenueForm(
        input = input,
        allowPendingLocalPhoto = false,
        language = language,
    )
    if (!validation.isValid) {
        runOnMainThread { onError(validation.firstError ?: strings.repoCompleteVenueFormFirst) }
        return
    }

    val currentUser = currentUserOrNull()
    val uid = currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty()) {
        runOnMainThread { onError(strings.repoSessionExpired) }
        return
    }
    val resolvedActorName = actorName.trim()
        .ifEmpty { venue.ownerName.trim() }
        .ifEmpty { currentUser.resolveDisplayName(strings.defaultOwnerLabel) }

    try {
        val db = FirebaseFirestore.getInstance()
        val venueRef = db.collection(BUSINESS_VENUES_COLLECTION).document(cleanVenueId)
        val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()

        val updatePayload = buildSubmitPendingEditVenuePayload(input = input)
        val historyPayload = buildVenueHistoryPayload(
            venueId = cleanVenueId,
            venueName = input.name,
            sportCategory = canonicalBusinessCategory(input.sportCategory),
            ownerUid = uid,
            action = VenueHistoryAction.EDITED,
            actorUid = uid,
            actorName = resolvedActorName,
            note = note,
        )

        db.runTransaction { transaction ->
            val snap = transaction.get(venueRef)
            if (!snap.exists()) {
                throw VenueTransactionConflictException(
                    strings.conflictVenueMissingOrDeleted,
                )
            }
            val serverOwner = snap.getString("createdBy")?.trim().orEmpty()
            if (serverOwner != uid) {
                throw VenueTransactionConflictException(
                    strings.conflictVenueNotOwnedByYou,
                )
            }
            val serverIsActive = snap.getBoolean("isActive") == true
            val serverStatus = snap.getString("approvalStatus")?.trim()?.lowercase(Locale.ROOT).orEmpty()
            if (!serverIsActive || serverStatus != BusinessVenueApprovalStatus.APPROVED.firestoreValue) {
                throw VenueTransactionConflictException(
                    strings.conflictVenueInactiveNoDraftEdit,
                )
            }

            transaction.update(venueRef, updatePayload)
            transaction.set(historyRef, historyPayload)
            null
        }
            .addOnSuccessListener {
                runOnMainThread { onSuccess() }
            }
            .addOnFailureListener { error ->
                handleBusinessTransactionFailure(
                    error = error,
                    logContext = "Gagal mengajukan draft edit venue $cleanVenueId",
                    fallbackMessage = strings.repoFailSubmitEditDraft,
                    onError = onError,
                    onConflict = onConflict,
                    language = language,
                )
            }
    } catch (error: Exception) {
        Log.e(
            TAG_BUSINESS_REPO,
            "Exception saat mengajukan draft edit venue $cleanVenueId: ${error.message}",
            error,
        )
        runOnMainThread { onError(strings.repoFailSubmitEditDraft) }
    }
}

/**
 * Membatalkan draft edit (`Cancel Edit`) pada venue aktif via `runTransaction`:
 * memverifikasi dokumen masih aktif milik pengguna dan masih memiliki draft edit
 * (`hasPendingEdit == true || pendingEditStatus == "rejected"`) sebelum menghapus draft
 * dan menulis log `CANCELLED` secara atomik.
 */
fun cancelPendingEditForActiveVenue(
    venue: BusinessVenueItem,
    actorName: String = "",
    note: String = "Pengajuan edit lokasi dibatalkan oleh pemilik bisnis.",
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    onConflict: ((String) -> Unit)? = null,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val strings = AppStringsProvider.get(language).business
    val cleanVenueId = venue.id.trim()
    if (cleanVenueId.isEmpty()) {
        runOnMainThread { onError(strings.repoInvalidVenueId) }
        return
    }
    if (!venue.isActive || venue.approvalStatus != BusinessVenueApprovalStatus.APPROVED) {
        runOnMainThread { onError(strings.repoVenueNotActive) }
        return
    }
    if (!venue.hasPendingEdit && !venue.isActiveWithRejectedEdit) {
        runOnMainThread { onError(strings.repoNoPendingEditToCancel) }
        return
    }

    val currentUser = currentUserOrNull()
    val uid = currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty()) {
        runOnMainThread { onError(strings.repoSessionExpired) }
        return
    }
    val resolvedActorName = actorName.trim()
        .ifEmpty { venue.ownerName.trim() }
        .ifEmpty { currentUser.resolveDisplayName(strings.defaultOwnerLabel) }

    try {
        val db = FirebaseFirestore.getInstance()
        val venueRef = db.collection(BUSINESS_VENUES_COLLECTION).document(cleanVenueId)
        val historyRef = db.collection(VENUE_HISTORIES_COLLECTION).document()
        val cancelPayload = buildCancelPendingEditVenuePayload()

        db.runTransaction { transaction ->
            val snap = transaction.get(venueRef)
            if (!snap.exists()) {
                throw VenueTransactionConflictException(
                    strings.conflictVenueMissingOrDeleted,
                )
            }
            val serverOwner = snap.getString("createdBy")?.trim().orEmpty()
            if (serverOwner != uid) {
                throw VenueTransactionConflictException(
                    strings.conflictVenueNotOwnedByYou,
                )
            }
            val serverIsActive = snap.getBoolean("isActive") == true
            val serverStatus = snap.getString("approvalStatus")?.trim()?.lowercase(Locale.ROOT).orEmpty()
            if (!serverIsActive || serverStatus != BusinessVenueApprovalStatus.APPROVED.firestoreValue) {
                throw VenueTransactionConflictException(
                    strings.conflictVenueInactiveNoCancelDraft,
                )
            }
            val serverHasPendingEdit = snap.getBoolean("hasPendingEdit") == true
            val serverPendingEditStatus = snap.getString("pendingEditStatus")?.trim()?.lowercase(Locale.ROOT).orEmpty()
            val canCancel = serverHasPendingEdit ||
                serverPendingEditStatus == PENDING_EDIT_STATUS_REJECTED
            if (!canCancel) {
                throw VenueTransactionConflictException(
                    strings.conflictEditCancelProcessedByAdmin,
                )
            }

            val serverName = snap.getString("name")?.trim()?.takeIf { it.isNotEmpty() } ?: venue.name
            val serverCategory = snap.getString("sportCategory")?.trim()?.takeIf { it.isNotEmpty() }
                ?: venue.sportCategory
            val historyPayload = buildVenueHistoryPayload(
                venueId = cleanVenueId,
                venueName = serverName,
                sportCategory = serverCategory,
                ownerUid = uid,
                action = VenueHistoryAction.CANCELLED,
                actorUid = uid,
                actorName = resolvedActorName,
                note = note,
            )

            transaction.update(venueRef, cancelPayload)
            transaction.set(historyRef, historyPayload)
            null
        }
            .addOnSuccessListener {
                runOnMainThread { onSuccess() }
            }
            .addOnFailureListener { error ->
                handleBusinessTransactionFailure(
                    error = error,
                    logContext = "Gagal membatalkan draft edit venue $cleanVenueId",
                    fallbackMessage = strings.repoFailCancelEditDraft,
                    onError = onError,
                    onConflict = onConflict,
                    language = language,
                )
            }
    } catch (error: Exception) {
        Log.e(
            TAG_BUSINESS_REPO,
            "Exception saat membatalkan draft edit venue $cleanVenueId: ${error.message}",
            error,
        )
        runOnMainThread { onError(strings.repoFailCancelEditDraft) }
    }
}

/**
 * Mengamati riwayat pengajuan ubah nama bisnis milik [uid] secara real-time.
 * Query hanya memakai single-field `.whereEqualTo("userId", uid)` agar bebas composite index;
 * pengurutan terbaru di atas dilakukan di klien.
 */
fun observeMyBusinessNameRequests(
    uid: String,
    refreshRegistry: RefreshRegistry? = null,
    onUpdate: (List<BusinessNameChangeRequest>) -> Unit,
    onError: (String) -> Unit = {},
    language: AppLanguage = AppLanguageHolder.currentLanguage,
): ListenerRegistration? {
    val strings = AppStringsProvider.get(language).business
    val cleanUid = uid.trim()
    if (cleanUid.isEmpty()) {
        runOnMainThread { onUpdate(emptyList()) }
        return null
    }

    return try {
        FirebaseFirestore.getInstance()
            .collection(BUSINESS_NAME_REQUESTS_COLLECTION)
            .whereEqualTo("userId", cleanUid)
            .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                if (error != null) {
                    Log.e(
                        TAG_BUSINESS_REPO,
                        "Gagal mengamati pengajuan ubah nama bisnis milik $cleanUid: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(
                            mapBusinessFirestoreError(
                                error = error,
                                fallbackMessage = strings.repoFailLoadNameRequests,
                                language = language,
                            ),
                        )
                    }
                    return@addRefreshableSnapshotListener
                }
                val parsed = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    parseBusinessNameRequestFromMap(doc.id, doc.data.orEmpty())
                }
                runOnMainThread { onUpdate(sortBusinessNameRequestsNewestFirst(parsed)) }
            }
    } catch (error: Exception) {
        Log.e(
            TAG_BUSINESS_REPO,
            "Exception mengamati pengajuan ubah nama bisnis milik $cleanUid: ${error.message}",
            error,
        )
        runOnMainThread { onError(strings.repoFailLoadNameRequests) }
        null
    }
}

/**
 * Mengajukan perubahan nama bisnis oleh Akun Bisnis ke koleksi `business_name_requests`.
 * Memastikan role adalah `business`, memvalidasi input, dan mencegah pengajuan `PENDING` ganda
 * dengan query single-field (0 composite index baru).
 */
fun submitBusinessNameChangeRequest(
    currentBusinessName: String,
    requestedBusinessName: String,
    reason: String = "",
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val strings = AppStringsProvider.get(language).business
    val validation = validateBusinessNameChangeInput(
        currentName = currentBusinessName,
        requestedName = requestedBusinessName,
        reason = reason,
        language = language,
    )
    if (!validation.isValid) {
        runOnMainThread {
            onError(validation.firstError ?: strings.repoCheckNameRequestData)
        }
        return
    }

    val currentUser = currentUserOrNull()
    val uid = currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty()) {
        runOnMainThread { onError(strings.repoSessionExpired) }
        return
    }

    try {
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection(USERS_COLLECTION).document(uid)

        userRef.get()
            .addOnSuccessListener { userSnap ->
                val role = userSnap.getString("role")
                if (!isBusinessRole(role)) {
                    runOnMainThread {
                        onError(strings.repoBusinessRoleOnlyFeature)
                    }
                    return@addOnSuccessListener
                }

                val resolvedCurrentName = userSnap.getString("businessName")?.trim()
                    .orEmpty()
                    .ifEmpty { currentBusinessName.trim() }
                if (resolvedCurrentName.isEmpty()) {
                    runOnMainThread {
                        onError(strings.repoCurrentBusinessNameMissing)
                    }
                    return@addOnSuccessListener
                }

                val serverValidation = validateBusinessNameChangeInput(
                    currentName = resolvedCurrentName,
                    requestedName = requestedBusinessName,
                    reason = reason,
                    language = language,
                )
                if (!serverValidation.isValid) {
                    runOnMainThread {
                        onError(serverValidation.firstError ?: strings.repoInvalidNewBusinessName)
                    }
                    return@addOnSuccessListener
                }

                val resolvedDisplayName = userSnap.getString("displayName")?.trim()
                    ?.takeIf { it.isNotEmpty() }
                    ?: userSnap.getString("username")?.trim()?.takeIf { it.isNotEmpty() }
                    ?: currentUser.resolveDisplayName(strings.businessAccountBadge)

                db.collection(BUSINESS_NAME_REQUESTS_COLLECTION)
                    .whereEqualTo("userId", uid)
                    .get()
                    .addOnSuccessListener { existingSnap ->
                        val hasPending = existingSnap.documents.any { doc ->
                            doc.getString("status")
                                ?.trim()
                                ?.equals(BusinessNameRequestStatus.PENDING.firestoreValue, ignoreCase = true) == true
                        }
                        if (hasPending) {
                            runOnMainThread {
                                onError(strings.repoPendingNameRequestExists)
                            }
                            return@addOnSuccessListener
                        }

                        val payload = buildCreateBusinessNameRequestPayload(
                            userId = uid,
                            userDisplayName = resolvedDisplayName,
                            currentBusinessName = resolvedCurrentName,
                            requestedBusinessName = requestedBusinessName,
                            reason = reason,
                        )
                        db.collection(BUSINESS_NAME_REQUESTS_COLLECTION)
                            .document()
                            .set(payload)
                            .addOnSuccessListener {
                                runOnMainThread { onSuccess() }
                            }
                            .addOnFailureListener { error ->
                                Log.e(
                                    TAG_BUSINESS_REPO,
                                    "Gagal mengirim pengajuan ubah nama bisnis: ${error.message}",
                                    error,
                                )
                                runOnMainThread {
                                    onError(
                                        mapBusinessFirestoreError(
                                            error = error,
                                            fallbackMessage = strings.repoFailSubmitNameRequest,
                                            language = language,
                                        ),
                                    )
                                }
                            }
                    }
                    .addOnFailureListener { error ->
                        Log.e(
                            TAG_BUSINESS_REPO,
                            "Gagal memeriksa pengajuan ubah nama bisnis yang aktif: ${error.message}",
                            error,
                        )
                        runOnMainThread {
                            onError(
                                mapBusinessFirestoreError(
                                    error = error,
                                    fallbackMessage = strings.repoFailVerifyNameHistory,
                                    language = language,
                                ),
                            )
                        }
                    }
            }
            .addOnFailureListener { error ->
                Log.e(
                    TAG_BUSINESS_REPO,
                    "Gagal membaca profil sebelum mengajukan ubah nama bisnis: ${error.message}",
                    error,
                )
                runOnMainThread {
                    onError(
                        mapBusinessFirestoreError(
                            error = error,
                            fallbackMessage = strings.repoFailVerifyBusinessAccount,
                            language = language,
                        ),
                    )
                }
            }
    } catch (error: Exception) {
        Log.e(
            TAG_BUSINESS_REPO,
            "Exception saat mengirim pengajuan ubah nama bisnis: ${error.message}",
            error,
        )
        runOnMainThread { onError(strings.repoFailSubmitNameRequest) }
    }
}

/**
 * Mengamati daftar pengajuan klaim venue milik [claimantUid] secara real-time.
 * Query hanya memakai single-field `.whereEqualTo("claimantUid", claimantUid)` agar 0 composite index;
 * pengurutan terbaru di atas dilakukan di sisi klien.
 */
fun observeMyVenueClaims(
    claimantUid: String,
    refreshRegistry: RefreshRegistry? = null,
    onUpdate: (List<VenueClaimRequestItem>) -> Unit,
    onError: (String) -> Unit = {},
    language: AppLanguage = AppLanguageHolder.currentLanguage,
): ListenerRegistration? {
    val strings = AppStringsProvider.get(language).business
    val cleanUid = claimantUid.trim()
    if (cleanUid.isEmpty()) {
        runOnMainThread { onUpdate(emptyList()) }
        return null
    }

    return try {
        FirebaseFirestore.getInstance()
            .collection(VENUE_CLAIM_REQUESTS_COLLECTION)
            .whereEqualTo("claimantUid", cleanUid)
            .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                if (error != null) {
                    Log.e(
                        TAG_BUSINESS_REPO,
                        "Gagal mengamati klaim lokasi milik $cleanUid: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(
                            mapBusinessFirestoreError(
                                error = error,
                                fallbackMessage = strings.repoFailLoadClaims,
                                language = language,
                            ),
                        )
                    }
                    return@addRefreshableSnapshotListener
                }
                val parsed = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    parseVenueClaimRequestFromMap(doc.id, doc.data.orEmpty())
                }
                runOnMainThread { onUpdate(sortVenueClaimRequestsNewestFirst(parsed)) }
            }
    } catch (error: Exception) {
        Log.e(
            TAG_BUSINESS_REPO,
            "Exception mengamati klaim lokasi milik $cleanUid: ${error.message}",
            error,
        )
        runOnMainThread { onError(strings.repoFailLoadClaims) }
        null
    }
}

/**
 * Mengajukan klaim kepemilikan venue buatan Admin (`Unclaimed` -> `Business`) secara aman:
 * 1. Validasi input (`proofNote` wajib 10..500 karakter, `proofImageUrl` opsional <= 1000 karakter).
 * 2. Cegah duplikat klaim `PENDING` untuk `venueId` yang sama via single-field query (0 composite index).
 * 3. Jalankan `runTransaction`: baca `users/{uid}` & `venues/{venueId}` terlebih dahulu →
 *    verifikasi role `business` + `businessName`, serta venue aktif & `createdBy == ""` →
 *    tulis dokumen baru pada `venue_claim_requests`.
 */
fun submitVenueClaimRequest(
    venueId: String,
    venueName: String,
    sportCategory: String,
    proofNote: String,
    proofImageUrl: String = "",
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    onConflict: ((String) -> Unit)? = null,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val strings = AppStringsProvider.get(language).business
    val cleanVenueId = venueId.trim()
    if (cleanVenueId.isEmpty()) {
        runOnMainThread { onError(strings.repoInvalidVenueId) }
        return
    }
    val validation = validateVenueClaimInput(
        proofNote = proofNote,
        proofImageUrl = proofImageUrl,
        language = language,
    )
    if (!validation.isValid) {
        runOnMainThread {
            onError(validation.firstError ?: strings.repoCheckClaimProofData)
        }
        return
    }

    val currentUser = currentUserOrNull()
    val uid = currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty()) {
        runOnMainThread { onError(strings.repoSessionExpired) }
        return
    }

    try {
        val db = FirebaseFirestore.getInstance()
        db.collection(VENUE_CLAIM_REQUESTS_COLLECTION)
            .whereEqualTo("claimantUid", uid)
            .get()
            .addOnSuccessListener { existingSnap ->
                val hasDuplicatePending = existingSnap.documents.any { doc ->
                    val docVenueId = doc.getString("venueId")?.trim().orEmpty()
                    val docStatus = doc.getString("status")?.trim()?.uppercase(Locale.ROOT).orEmpty()
                    docVenueId == cleanVenueId &&
                        docStatus == VenueClaimRequestStatus.PENDING.firestoreValue
                }
                if (hasDuplicatePending) {
                    val duplicateMessage = strings.repoDuplicatePendingClaim
                    runOnMainThread {
                        if (onConflict != null) onConflict(duplicateMessage) else onError(duplicateMessage)
                    }
                    return@addOnSuccessListener
                }

                val userRef = db.collection(USERS_COLLECTION).document(uid)
                val venueRef = db.collection(BUSINESS_VENUES_COLLECTION).document(cleanVenueId)
                val newClaimRef = db.collection(VENUE_CLAIM_REQUESTS_COLLECTION).document()

                db.runTransaction { transaction ->
                    val userSnap = transaction.get(userRef)
                    val venueSnap = transaction.get(venueRef)

                    if (!userSnap.exists() || !isBusinessRole(userSnap.getString("role"))) {
                        throw VenueTransactionConflictException(
                            strings.conflictClaimBusinessRoleOnly,
                        )
                    }
                    val serverBusinessName = userSnap.getString("businessName")?.trim().orEmpty()
                    if (serverBusinessName.isBlank()) {
                        throw VenueTransactionConflictException(
                            strings.conflictClaimBusinessNameRequired,
                        )
                    }
                    val serverClaimantName = userSnap.getString("displayName")?.trim()
                        ?.takeIf { it.isNotEmpty() }
                        ?: userSnap.getString("username")?.trim()?.takeIf { it.isNotEmpty() }
                        ?: currentUser.resolveDisplayName(strings.defaultOwnerLabel)

                    if (!venueSnap.exists() || venueSnap.getBoolean("isActive") != true) {
                        throw VenueTransactionConflictException(
                            strings.conflictVenueInactiveOrMissing,
                        )
                    }
                    val serverCreatedBy = venueSnap.getString("createdBy")?.trim().orEmpty()
                    if (serverCreatedBy.isNotBlank()) {
                        throw VenueTransactionConflictException(
                            strings.conflictVenueAlreadyClaimedOther,
                        )
                    }

                    val resolvedVenueName = venueSnap.getString("name")?.trim()
                        ?.takeIf { it.isNotEmpty() }
                        ?: venueName.trim()
                    val resolvedSportCategory = venueSnap.getString("sportCategory")?.trim()
                        ?.takeIf { it.isNotEmpty() }
                        ?: sportCategory.trim()

                    val claimPayload = buildCreateVenueClaimPayload(
                        venueId = cleanVenueId,
                        venueName = resolvedVenueName,
                        sportCategory = resolvedSportCategory,
                        claimantUid = uid,
                        claimantName = serverClaimantName,
                        claimantBusinessName = serverBusinessName,
                        proofNote = proofNote,
                        proofImageUrl = proofImageUrl,
                    )
                    transaction.set(newClaimRef, claimPayload)
                    null
                }
                    .addOnSuccessListener {
                        runOnMainThread { onSuccess() }
                    }
                    .addOnFailureListener { error ->
                        handleBusinessTransactionFailure(
                            error = error,
                            logContext = "Gagal mengirim klaim lokasi $cleanVenueId",
                            fallbackMessage = strings.repoFailSubmitClaim,
                            onError = onError,
                            onConflict = onConflict,
                            language = language,
                        )
                    }
            }
            .addOnFailureListener { error ->
                Log.e(
                    TAG_BUSINESS_REPO,
                    "Gagal memeriksa duplikat klaim lokasi milik $uid: ${error.message}",
                    error,
                )
                runOnMainThread {
                    onError(
                        mapBusinessFirestoreError(
                            error = error,
                            fallbackMessage = strings.repoFailVerifyClaimHistory,
                            language = language,
                        ),
                    )
                }
            }
    } catch (error: Exception) {
        Log.e(
            TAG_BUSINESS_REPO,
            "Exception saat mengirim klaim lokasi $cleanVenueId: ${error.message}",
            error,
        )
        runOnMainThread { onError(strings.repoFailSubmitClaim) }
    }
}

/**
 * Membatalkan pengajuan klaim venue milik sendiri (`PENDING` -> `CANCELLED`) via `runTransaction`:
 * membaca `venue_claim_requests/{claimId}` terlebih dahulu untuk memastikan status masih `PENDING`
 * dan milik akun ini (anti-race condition dengan moderasi Admin).
 */
fun cancelVenueClaimRequest(
    claim: VenueClaimRequestItem,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    onConflict: ((String) -> Unit)? = null,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val strings = AppStringsProvider.get(language).business
    val cleanClaimId = claim.id.trim()
    if (cleanClaimId.isEmpty()) {
        runOnMainThread { onError(strings.repoInvalidClaimId) }
        return
    }

    val currentUser = currentUserOrNull()
    val uid = currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty()) {
        runOnMainThread { onError(strings.repoSessionExpired) }
        return
    }

    try {
        val db = FirebaseFirestore.getInstance()
        val claimRef = db.collection(VENUE_CLAIM_REQUESTS_COLLECTION).document(cleanClaimId)
        val cancelPayload = buildCancelVenueClaimPayload()

        db.runTransaction { transaction ->
            val claimSnap = transaction.get(claimRef)
            if (!claimSnap.exists()) {
                throw VenueTransactionConflictException(
                    strings.conflictClaimNotFound,
                )
            }
            val serverClaimantUid = claimSnap.getString("claimantUid")?.trim().orEmpty()
            if (serverClaimantUid != uid) {
                throw VenueTransactionConflictException(
                    strings.conflictClaimNotOwnedByYou,
                )
            }
            val serverStatus = claimSnap.getString("status")?.trim()?.uppercase(Locale.ROOT).orEmpty()
            if (serverStatus != VenueClaimRequestStatus.PENDING.firestoreValue) {
                throw VenueTransactionConflictException(
                    strings.conflictClaimCancelProcessedByAdmin,
                )
            }

            transaction.update(claimRef, cancelPayload)
            null
        }
            .addOnSuccessListener {
                runOnMainThread { onSuccess() }
            }
            .addOnFailureListener { error ->
                handleBusinessTransactionFailure(
                    error = error,
                    logContext = "Gagal membatalkan klaim lokasi $cleanClaimId",
                    fallbackMessage = strings.repoFailCancelClaim,
                    onError = onError,
                    onConflict = onConflict,
                    language = language,
                )
            }
    } catch (error: Exception) {
        Log.e(
            TAG_BUSINESS_REPO,
            "Exception saat membatalkan klaim lokasi $cleanClaimId: ${error.message}",
            error,
        )
        runOnMainThread { onError(strings.repoFailCancelClaim) }
    }
}

private fun handleBusinessTransactionFailure(
    error: Exception,
    logContext: String,
    fallbackMessage: String,
    onError: (String) -> Unit,
    onConflict: ((String) -> Unit)?,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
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
    Log.e(TAG_BUSINESS_REPO, "$logContext: ${error.message}", error)
    runOnMainThread {
        onError(
            mapBusinessFirestoreError(
                error = error,
                fallbackMessage = fallbackMessage,
                language = language,
            ),
        )
    }
}

private fun mapBusinessFirestoreError(
    error: Exception,
    fallbackMessage: String,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
): String {
    val strings = AppStringsProvider.get(language).business
    val firestoreException = error as? FirebaseFirestoreException
    return when (firestoreException?.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            strings.repoFirestorePermissionBusiness
        FirebaseFirestoreException.Code.UNAVAILABLE ->
            strings.repoFirestoreUnavailable
        FirebaseFirestoreException.Code.NOT_FOUND ->
            strings.repoFirestoreNotFound
        else -> fallbackMessage
    }
}
