package com.example.olahragakuy.pages.posts

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.ChatStrings
import com.example.olahragakuy.ui.i18n.chat
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Transaction

private const val TAG_GROUP_MANAGEMENT_REPO = "GroupManagementRepo"

private class GroupMutationException(message: String) : Exception(message)

/**
 * Repository transaksional untuk aksi hapus riwayat DM per-user dan manajemen Komunitas
 * (ganti nama, ganti foto via Cloudinary, kelola Admin 3 tingkat, tambah/kick anggota
 * dengan opsi riwayat pesan, keluar + suksesi Creator, dan hapus komunitas).
 *
 * Seluruh operasi tulis Firestore menggunakan `db.runTransaction` (read-before-write)
 * yang selaras ketat dengan `firestore.rules`, dan seluruh callback di-dispatch ke Main Thread.
 */
object GroupManagementRepository {

    private val mainHandler = Handler(Looper.getMainLooper())

    private fun runOnMainThread(action: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action()
        } else {
            mainHandler.post(action)
        }
    }

    /**
     * Menghapus riwayat DM hanya untuk [currentUserId] dengan menulis
     * `deletedAtByUser.<currentUserId> = FieldValue.serverTimestamp()`
     * tanpa menyentuh `updatedAt` maupun key milik lawan bicara.
     */
    fun deleteDirectChatForSelf(
        roomId: String,
        currentUserId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        language: AppLanguage = AppLanguageHolder.currentLanguage,
    ) {
        val chatStrings = AppStringsProvider.get(language).chat
        val cleanRoomId = roomId.trim()
        val cleanUid = currentUserId.trim()
        if (cleanRoomId.isEmpty() || !isValidChatUserUid(cleanUid)) {
            runOnMainThread { onError(chatStrings.errorInvalidRoomOrAccount) }
            return
        }

        try {
            val db = FirebaseFirestore.getInstance()
            val roomRef = db.collection(CHAT_COLLECTION).document(cleanRoomId)
            db.runTransaction { transaction ->
                val snap = transaction.get(roomRef)
                if (!snap.exists()) {
                    // DM lokal belum memiliki dokumen server — anggap berhasil bersih.
                    return@runTransaction
                }
                val isGroup = snap.getBoolean("isGroup") ?: false
                if (isGroup) {
                    throw GroupMutationException(chatStrings.errorDirectHistoryOnlyPersonal)
                }
                val participantIds = extractStringList(snap, "participantIds")
                val isParticipant = cleanUid in participantIds ||
                    isLegacyDirectRoomOwnedByUser(cleanRoomId, cleanUid)
                if (!isParticipant) {
                    throw GroupMutationException(chatStrings.errorNoConversationAccess)
                }

                transaction.update(
                    roomRef,
                    FieldPath.of("deletedAtByUser", cleanUid),
                    FieldValue.serverTimestamp(),
                )
                Unit
            }
                .addOnSuccessListener {
                    runOnMainThread(onSuccess)
                }
                .addOnFailureListener { error ->
                    Log.e(
                        TAG_GROUP_MANAGEMENT_REPO,
                        "Gagal menghapus riwayat DM room=$cleanRoomId uid=$cleanUid: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(
                            friendlyRepositoryError(
                                error = error,
                                fallback = chatStrings.errorDeleteDirectHistoryFailed,
                                chatStrings = chatStrings,
                            ),
                        )
                    }
                }
        } catch (error: Exception) {
            Log.e(
                TAG_GROUP_MANAGEMENT_REPO,
                "Exception saat menghapus riwayat DM room=$cleanRoomId: ${error.message}",
                error,
            )
            runOnMainThread {
                onError(
                    friendlyRepositoryError(
                        error = error,
                        fallback = chatStrings.errorDeleteDirectHistoryFailed,
                        chatStrings = chatStrings,
                    ),
                )
            }
        }
    }

    /**
     * Mengunggah foto komunitas ke Cloudinary menggunakan [PostPhotoUploader]
     * dengan jaminan seluruh callback berjalan di Main Thread.
     */
    fun uploadCommunityPhoto(
        context: Context,
        uri: Uri,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit,
        onWaiting: () -> Unit = {},
        language: AppLanguage = AppLanguageHolder.currentLanguage,
    ) {
        val chatStrings = AppStringsProvider.get(language).chat
        PostPhotoUploader.upload(
            context = context.applicationContext,
            uri = uri,
            onSuccess = { url ->
                runOnMainThread { onSuccess(url) }
            },
            onError = { message ->
                Log.e(TAG_GROUP_MANAGEMENT_REPO, "Gagal mengunggah foto komunitas ke Cloudinary: $message")
                runOnMainThread {
                    onError(message.ifBlank { chatStrings.errorUploadCommunityPhotoFailed })
                }
            },
            onWaiting = {
                runOnMainThread(onWaiting)
            },
        )
    }

    /**
     * Mengganti nama komunitas (Creator atau Admin operasional) dalam 1 transaksi Firestore.
     * - Creator boleh sekaligus menyertakan `adminIds` efektif dan backfill `ownerId` legacy.
     * - Admin non-Creator DILARANG menyentuh `ownerId` maupun `adminIds`.
     */
    fun renameCommunity(
        roomId: String,
        actorUid: String,
        newName: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit,
        language: AppLanguage = AppLanguageHolder.currentLanguage,
    ) {
        val chatStrings = AppStringsProvider.get(language).chat
        val cleanRoomId = roomId.trim()
        val cleanActor = actorUid.trim()
        if (cleanRoomId.isEmpty() || !isValidChatUserUid(cleanActor)) {
            runOnMainThread { onError(chatStrings.errorInvalidCommunityOrAccount) }
            return
        }
        val validationError = validateCommunityRename(newName, language = language)
        if (validationError != null) {
            runOnMainThread { onError(validationError) }
            return
        }
        val trimmedName = newName.trim()

        try {
            val db = FirebaseFirestore.getInstance()
            val roomRef = db.collection(CHAT_COLLECTION).document(cleanRoomId)
            db.runTransaction { transaction ->
                val snap = transaction.get(roomRef)
                if (!snap.exists()) {
                    throw GroupMutationException(chatStrings.errorCommunityNotFoundOrDeleted)
                }
                if (snap.getBoolean("isGroup") != true) {
                    throw GroupMutationException(chatStrings.errorRoomNotCommunity)
                }
                val participants = extractStringList(snap, "participantIds")
                val admins = extractStringList(snap, "adminIds")
                val createdBy = snap.getString("createdBy")?.trim().orEmpty()
                val currentOwnerId = snap.getString("ownerId")?.trim().orEmpty()
                if (!canAdminManageGroup(cleanActor, participants, admins, createdBy, currentOwnerId)) {
                    throw GroupMutationException(chatStrings.errorOnlyAdminRename)
                }
                val actorIsCreator = isUserGroupCreator(
                    userId = cleanActor,
                    participantIds = participants,
                    ownerId = currentOwnerId,
                    createdBy = createdBy,
                    adminIds = admins,
                )

                val updates = buildList<Pair<FieldPath, Any>> {
                    add(FieldPath.of("name") to trimmedName)
                    if (actorIsCreator) {
                        val effectiveAdmins = resolveEffectiveGroupAdminIds(
                            participantIds = participants,
                            adminIds = admins,
                            createdBy = createdBy,
                            ownerId = currentOwnerId,
                        )
                        if (effectiveAdmins.isEmpty()) {
                            throw GroupMutationException(chatStrings.errorInvalidAdminList)
                        }
                        add(FieldPath.of("adminIds") to effectiveAdmins)
                        if (currentOwnerId.isBlank()) {
                            add(FieldPath.of("ownerId") to cleanActor)
                        }
                    }
                    add(FieldPath.of("updatedAt") to FieldValue.serverTimestamp())
                }
                updateDocumentAtomically(transaction, roomRef, updates)
                trimmedName
            }
                .addOnSuccessListener { savedName ->
                    runOnMainThread { onSuccess(savedName) }
                }
                .addOnFailureListener { error ->
                    Log.e(
                        TAG_GROUP_MANAGEMENT_REPO,
                        "Gagal mengganti nama komunitas room=$cleanRoomId: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(
                            friendlyRepositoryError(
                                error = error,
                                fallback = chatStrings.errorRenameCommunityFailed,
                                chatStrings = chatStrings,
                            ),
                        )
                    }
                }
        } catch (error: Exception) {
            Log.e(
                TAG_GROUP_MANAGEMENT_REPO,
                "Exception saat mengganti nama komunitas room=$cleanRoomId: ${error.message}",
                error,
            )
            runOnMainThread {
                onError(
                    friendlyRepositoryError(
                        error = error,
                        fallback = chatStrings.errorRenameCommunityFailed,
                        chatStrings = chatStrings,
                    ),
                )
            }
        }
    }

    /**
     * Memperbarui URL foto komunitas (Creator atau Admin operasional) dalam 1 transaksi Firestore.
     * - Creator boleh sekaligus menyertakan `adminIds` efektif dan backfill `ownerId` legacy.
     * - Admin non-Creator DILARANG menyentuh `ownerId` maupun `adminIds`.
     */
    fun updateCommunityPhoto(
        roomId: String,
        actorUid: String,
        photoUrl: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit,
        language: AppLanguage = AppLanguageHolder.currentLanguage,
    ) {
        val chatStrings = AppStringsProvider.get(language).chat
        val cleanRoomId = roomId.trim()
        val cleanActor = actorUid.trim()
        val trimmedUrl = photoUrl.trim()
        if (cleanRoomId.isEmpty() || !isValidChatUserUid(cleanActor)) {
            runOnMainThread { onError(chatStrings.errorInvalidCommunityOrAccount) }
            return
        }
        if (!validateCommunityPhotoUrl(trimmedUrl)) {
            runOnMainThread {
                onError(chatStrings.errorPhotoUrlTooLong(GROUP_PHOTO_URL_MAX_LENGTH))
            }
            return
        }

        try {
            val db = FirebaseFirestore.getInstance()
            val roomRef = db.collection(CHAT_COLLECTION).document(cleanRoomId)
            db.runTransaction { transaction ->
                val snap = transaction.get(roomRef)
                if (!snap.exists()) {
                    throw GroupMutationException(chatStrings.errorCommunityNotFoundOrDeleted)
                }
                if (snap.getBoolean("isGroup") != true) {
                    throw GroupMutationException(chatStrings.errorRoomNotCommunity)
                }
                val participants = extractStringList(snap, "participantIds")
                val admins = extractStringList(snap, "adminIds")
                val createdBy = snap.getString("createdBy")?.trim().orEmpty()
                val currentOwnerId = snap.getString("ownerId")?.trim().orEmpty()
                if (!canAdminManageGroup(cleanActor, participants, admins, createdBy, currentOwnerId)) {
                    throw GroupMutationException(chatStrings.errorOnlyAdminUpdatePhoto)
                }
                val actorIsCreator = isUserGroupCreator(
                    userId = cleanActor,
                    participantIds = participants,
                    ownerId = currentOwnerId,
                    createdBy = createdBy,
                    adminIds = admins,
                )

                val updates = buildList<Pair<FieldPath, Any>> {
                    add(FieldPath.of("photoUrl") to trimmedUrl)
                    if (actorIsCreator) {
                        val effectiveAdmins = resolveEffectiveGroupAdminIds(
                            participantIds = participants,
                            adminIds = admins,
                            createdBy = createdBy,
                            ownerId = currentOwnerId,
                        )
                        if (effectiveAdmins.isEmpty()) {
                            throw GroupMutationException(chatStrings.errorInvalidAdminList)
                        }
                        add(FieldPath.of("adminIds") to effectiveAdmins)
                        if (currentOwnerId.isBlank()) {
                            add(FieldPath.of("ownerId") to cleanActor)
                        }
                    }
                    add(FieldPath.of("updatedAt") to FieldValue.serverTimestamp())
                }
                updateDocumentAtomically(transaction, roomRef, updates)
                trimmedUrl
            }
                .addOnSuccessListener { savedUrl ->
                    runOnMainThread { onSuccess(savedUrl) }
                }
                .addOnFailureListener { error ->
                    Log.e(
                        TAG_GROUP_MANAGEMENT_REPO,
                        "Gagal memperbarui foto komunitas room=$cleanRoomId: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(
                            friendlyRepositoryError(
                                error = error,
                                fallback = chatStrings.errorSaveCommunityPhotoFailed,
                                chatStrings = chatStrings,
                            ),
                        )
                    }
                }
        } catch (error: Exception) {
            Log.e(
                TAG_GROUP_MANAGEMENT_REPO,
                "Exception saat memperbarui foto komunitas room=$cleanRoomId: ${error.message}",
                error,
            )
            runOnMainThread {
                onError(
                    friendlyRepositoryError(
                        error = error,
                        fallback = chatStrings.errorSaveCommunityPhotoFailed,
                        chatStrings = chatStrings,
                    ),
                )
            }
        }
    }

    /**
     * Menambahkan anggota baru ke komunitas (Creator atau Admin operasional) memakai
     * [planAddCommunityMembers] di dalam 1 transaksi Firestore.
     *
     * - Jika ada anggota baru yang sebelumnya tercatat di `removedAtByUser`, key tersebut
     *   ikut dibersihkan dengan `FieldValue.delete()`.
     * - Menulis `historyVisibleFromByUser.<uid>` secara atomik:
     *   - `sharePreviousHistory == true` (ON) → sentinel `Timestamp(0, 0)` (buka riwayat penuh).
     *   - `sharePreviousHistory == false` (OFF) → `FieldValue.serverTimestamp()` (cutoff mulai sekarang).
     */
    fun addCommunityMembers(
        roomId: String,
        actorUid: String,
        membersToAdd: List<FollowingFriend>,
        sharePreviousHistory: Boolean = false,
        onSuccess: (GroupMemberMutationPlan) -> Unit,
        onError: (String) -> Unit,
        language: AppLanguage = AppLanguageHolder.currentLanguage,
    ) {
        val chatStrings = AppStringsProvider.get(language).chat
        val cleanRoomId = roomId.trim()
        val cleanActor = actorUid.trim()
        if (cleanRoomId.isEmpty() || !isValidChatUserUid(cleanActor)) {
            runOnMainThread { onError(chatStrings.errorInvalidCommunityOrAccount) }
            return
        }
        if (membersToAdd.isEmpty()) {
            runOnMainThread { onError(chatStrings.errorSelectMinOneMember) }
            return
        }

        try {
            val db = FirebaseFirestore.getInstance()
            val roomRef = db.collection(CHAT_COLLECTION).document(cleanRoomId)
            db.runTransaction { transaction ->
                val snap = transaction.get(roomRef)
                if (!snap.exists()) {
                    throw GroupMutationException(chatStrings.errorCommunityNotFoundOrDeleted)
                }
                if (snap.getBoolean("isGroup") != true) {
                    throw GroupMutationException(chatStrings.errorRoomNotCommunity)
                }
                val currentParticipants = extractStringList(snap, "participantIds")
                val currentNames = extractStringList(snap, "participantNames")
                val currentAdmins = extractStringList(snap, "adminIds")
                val createdBy = snap.getString("createdBy")?.trim().orEmpty()
                val currentOwnerId = snap.getString("ownerId")?.trim().orEmpty()

                val plan = planAddCommunityMembers(
                    actorUid = cleanActor,
                    currentParticipantIds = currentParticipants,
                    currentParticipantNames = currentNames,
                    currentAdminIds = currentAdmins,
                    createdBy = createdBy,
                    membersToAdd = membersToAdd,
                    ownerId = currentOwnerId,
                    language = language,
                ).getOrElse { err ->
                    throw GroupMutationException(err.message ?: chatStrings.errorAddMembersFailed)
                }

                val existingRemovedKeys = extractTimestampMapKeys(snap, "removedAtByUser")
                val historyVisibilityValue: Any = if (sharePreviousHistory) {
                    Timestamp(HISTORY_FULL_RESET_SENTINEL_SECONDS, 0)
                } else {
                    FieldValue.serverTimestamp()
                }

                val updates = buildList<Pair<FieldPath, Any>> {
                    add(FieldPath.of("participantIds") to plan.nextParticipantIds)
                    add(FieldPath.of("participantNames") to plan.nextParticipantNames.take(GROUP_MAX_MEMBERS))
                    add(FieldPath.of("statusOrMembers") to plan.nextStatusOrMembers)
                    if (plan.shouldUpdateAdminIds) {
                        add(FieldPath.of("adminIds") to plan.nextAdminIds)
                    }
                    if (plan.shouldUpdateOwnerId) {
                        add(FieldPath.of("ownerId") to plan.nextOwnerId)
                    }
                    add(FieldPath.of("updatedAt") to FieldValue.serverTimestamp())
                    plan.addedParticipantIds.forEach { addedUid ->
                        if (addedUid in existingRemovedKeys) {
                            add(FieldPath.of("removedAtByUser", addedUid) to FieldValue.delete())
                        }
                        add(FieldPath.of("historyVisibleFromByUser", addedUid) to historyVisibilityValue)
                    }
                }
                updateDocumentAtomically(transaction, roomRef, updates)
                plan
            }
                .addOnSuccessListener { plan ->
                    runOnMainThread { onSuccess(plan) }
                }
                .addOnFailureListener { error ->
                    Log.e(
                        TAG_GROUP_MANAGEMENT_REPO,
                        "Gagal menambah anggota komunitas room=$cleanRoomId: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(
                            friendlyRepositoryError(
                                error = error,
                                fallback = chatStrings.errorAddMembersRetry,
                                chatStrings = chatStrings,
                            ),
                        )
                    }
                }
        } catch (error: Exception) {
            Log.e(
                TAG_GROUP_MANAGEMENT_REPO,
                "Exception saat menambah anggota komunitas room=$cleanRoomId: ${error.message}",
                error,
            )
            runOnMainThread {
                onError(
                    friendlyRepositoryError(
                        error = error,
                        fallback = chatStrings.errorAddMembersRetry,
                        chatStrings = chatStrings,
                    ),
                )
            }
        }
    }

    /**
     * Mengeluarkan (*kick*) anggota lain dari komunitas sesuai proteksi 3 tingkat
     * ([planKickCommunityMember]) di dalam 1 transaksi Firestore, sekaligus mencatat
     * `removedAtByUser.<targetUid> = FieldValue.serverTimestamp()` secara atomik.
     */
    fun kickCommunityMember(
        roomId: String,
        actorUid: String,
        targetUid: String,
        onSuccess: (GroupMemberMutationPlan) -> Unit,
        onError: (String) -> Unit,
        language: AppLanguage = AppLanguageHolder.currentLanguage,
    ) {
        val chatStrings = AppStringsProvider.get(language).chat
        val cleanRoomId = roomId.trim()
        val cleanActor = actorUid.trim()
        val cleanTarget = targetUid.trim()
        if (cleanRoomId.isEmpty() || !isValidChatUserUid(cleanActor) || !isValidChatUserUid(cleanTarget)) {
            runOnMainThread { onError(chatStrings.errorInvalidCommunityOrMember) }
            return
        }

        try {
            val db = FirebaseFirestore.getInstance()
            val roomRef = db.collection(CHAT_COLLECTION).document(cleanRoomId)
            db.runTransaction { transaction ->
                val snap = transaction.get(roomRef)
                if (!snap.exists()) {
                    throw GroupMutationException(chatStrings.errorCommunityNotFoundOrDeleted)
                }
                if (snap.getBoolean("isGroup") != true) {
                    throw GroupMutationException(chatStrings.errorRoomNotCommunity)
                }
                val currentParticipants = extractStringList(snap, "participantIds")
                val currentNames = extractStringList(snap, "participantNames")
                val currentAdmins = extractStringList(snap, "adminIds")
                val createdBy = snap.getString("createdBy")?.trim().orEmpty()
                val currentOwnerId = snap.getString("ownerId")?.trim().orEmpty()

                val plan = planKickCommunityMember(
                    actorUid = cleanActor,
                    targetUid = cleanTarget,
                    currentParticipantIds = currentParticipants,
                    currentParticipantNames = currentNames,
                    currentAdminIds = currentAdmins,
                    createdBy = createdBy,
                    ownerId = currentOwnerId,
                    language = language,
                ).getOrElse { err ->
                    throw GroupMutationException(err.message ?: chatStrings.errorKickMemberFailed)
                }

                val updates = buildList<Pair<FieldPath, Any>> {
                    add(FieldPath.of("participantIds") to plan.nextParticipantIds)
                    add(FieldPath.of("participantNames") to plan.nextParticipantNames.take(GROUP_MAX_MEMBERS))
                    add(FieldPath.of("statusOrMembers") to plan.nextStatusOrMembers)
                    if (plan.shouldUpdateAdminIds) {
                        add(FieldPath.of("adminIds") to plan.nextAdminIds)
                    }
                    if (plan.shouldUpdateOwnerId) {
                        add(FieldPath.of("ownerId") to plan.nextOwnerId)
                    }
                    add(FieldPath.of("removedAtByUser", cleanTarget) to FieldValue.serverTimestamp())
                    add(FieldPath.of("updatedAt") to FieldValue.serverTimestamp())
                }
                updateDocumentAtomically(transaction, roomRef, updates)
                plan
            }
                .addOnSuccessListener { plan ->
                    runOnMainThread { onSuccess(plan) }
                }
                .addOnFailureListener { error ->
                    Log.e(
                        TAG_GROUP_MANAGEMENT_REPO,
                        "Gagal kick anggota target=$cleanTarget dari room=$cleanRoomId: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(
                            friendlyRepositoryError(
                                error = error,
                                fallback = chatStrings.errorKickMemberRetry,
                                chatStrings = chatStrings,
                            ),
                        )
                    }
                }
        } catch (error: Exception) {
            Log.e(
                TAG_GROUP_MANAGEMENT_REPO,
                "Exception saat kick anggota room=$cleanRoomId: ${error.message}",
                error,
            )
            runOnMainThread {
                onError(
                    friendlyRepositoryError(
                        error = error,
                        fallback = chatStrings.errorKickMemberRetry,
                        chatStrings = chatStrings,
                    ),
                )
            }
        }
    }

    /**
     * Memperbarui daftar Admin komunitas (multiple promote & multiple demote sekaligus)
     * secara atomik dalam 1 transaksi Firestore — khusus Creator.
     */
    fun updateCommunityAdmins(
        roomId: String,
        actorUid: String,
        desiredAdminIds: Set<String>,
        onSuccess: (GroupAdminUpdatePlan) -> Unit,
        onError: (String) -> Unit,
        language: AppLanguage = AppLanguageHolder.currentLanguage,
    ) {
        val chatStrings = AppStringsProvider.get(language).chat
        val cleanRoomId = roomId.trim()
        val cleanActor = actorUid.trim()
        if (cleanRoomId.isEmpty() || !isValidChatUserUid(cleanActor)) {
            runOnMainThread { onError(chatStrings.errorInvalidCommunityOrAccount) }
            return
        }

        try {
            val db = FirebaseFirestore.getInstance()
            val roomRef = db.collection(CHAT_COLLECTION).document(cleanRoomId)
            db.runTransaction { transaction ->
                val snap = transaction.get(roomRef)
                if (!snap.exists()) {
                    throw GroupMutationException(chatStrings.errorCommunityNotFoundOrDeleted)
                }
                if (snap.getBoolean("isGroup") != true) {
                    throw GroupMutationException(chatStrings.errorRoomNotCommunity)
                }
                val currentParticipants = extractStringList(snap, "participantIds")
                val currentAdmins = extractStringList(snap, "adminIds")
                val createdBy = snap.getString("createdBy")?.trim().orEmpty()
                val currentOwnerId = snap.getString("ownerId")?.trim().orEmpty()

                val plan = planUpdateCommunityAdmins(
                    actorUid = cleanActor,
                    currentParticipantIds = currentParticipants,
                    currentAdminIds = currentAdmins,
                    desiredAdminIds = desiredAdminIds,
                    ownerId = currentOwnerId,
                    createdBy = createdBy,
                    language = language,
                ).getOrElse { err ->
                    throw GroupMutationException(err.message ?: chatStrings.errorUpdateAdminsFailed)
                }

                val updates = buildList<Pair<FieldPath, Any>> {
                    add(FieldPath.of("adminIds") to plan.nextAdminIds)
                    if (currentOwnerId.isBlank()) {
                        add(FieldPath.of("ownerId") to plan.effectiveOwnerId)
                    }
                    add(FieldPath.of("updatedAt") to FieldValue.serverTimestamp())
                }
                updateDocumentAtomically(transaction, roomRef, updates)
                plan
            }
                .addOnSuccessListener { plan ->
                    runOnMainThread { onSuccess(plan) }
                }
                .addOnFailureListener { error ->
                    Log.e(
                        TAG_GROUP_MANAGEMENT_REPO,
                        "Gagal memperbarui daftar Admin room=$cleanRoomId: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(
                            friendlyRepositoryError(
                                error = error,
                                fallback = chatStrings.errorUpdateAdminsRetry,
                                chatStrings = chatStrings,
                            ),
                        )
                    }
                }
        } catch (error: Exception) {
            Log.e(
                TAG_GROUP_MANAGEMENT_REPO,
                "Exception saat memperbarui daftar Admin room=$cleanRoomId: ${error.message}",
                error,
            )
            runOnMainThread {
                onError(
                    friendlyRepositoryError(
                        error = error,
                        fallback = chatStrings.errorUpdateAdminsRetry,
                        chatStrings = chatStrings,
                    ),
                )
            }
        }
    }

    /**
     * Keluar dari komunitas (*exit*) untuk Anggota biasa, Admin non-Creator, maupun Creator
     * (dengan suksesi `ownerId` otomatis atau eksplisit melalui [requestedSuccessorUid])
     * memakai [planExitCommunity] dalam 1 transaksi Firestore.
     */
    fun exitCommunity(
        roomId: String,
        actorUid: String,
        requestedSuccessorUid: String? = null,
        onSuccess: (GroupExitPlan) -> Unit,
        onError: (String) -> Unit,
        language: AppLanguage = AppLanguageHolder.currentLanguage,
    ) {
        exitCommunityInternal(
            roomId = roomId,
            actorUid = actorUid,
            alsoDeleteForSelf = false,
            requestedSuccessorUid = requestedSuccessorUid,
            onSuccess = onSuccess,
            onError = onError,
            language = language,
        )
    }

    /**
     * Keluar dari komunitas sekaligus menghapusnya dari daftar chat akun [actorUid] sendiri
     * dalam 1 transaksi Firestore atomik (mendukung suksesi Creator via [requestedSuccessorUid]).
     */
    fun exitAndDeleteCommunityForSelf(
        roomId: String,
        actorUid: String,
        requestedSuccessorUid: String? = null,
        onSuccess: (GroupExitPlan) -> Unit,
        onError: (String) -> Unit,
        language: AppLanguage = AppLanguageHolder.currentLanguage,
    ) {
        exitCommunityInternal(
            roomId = roomId,
            actorUid = actorUid,
            alsoDeleteForSelf = true,
            requestedSuccessorUid = requestedSuccessorUid,
            onSuccess = onSuccess,
            onError = onError,
            language = language,
        )
    }

    private fun exitCommunityInternal(
        roomId: String,
        actorUid: String,
        alsoDeleteForSelf: Boolean,
        requestedSuccessorUid: String? = null,
        onSuccess: (GroupExitPlan) -> Unit,
        onError: (String) -> Unit,
        language: AppLanguage = AppLanguageHolder.currentLanguage,
    ) {
        val chatStrings = AppStringsProvider.get(language).chat
        val cleanRoomId = roomId.trim()
        val cleanActor = actorUid.trim()
        if (cleanRoomId.isEmpty() || !isValidChatUserUid(cleanActor)) {
            runOnMainThread { onError(chatStrings.errorInvalidCommunityOrAccount) }
            return
        }

        val actionLabel = if (alsoDeleteForSelf) {
            "keluar dan menghapus komunitas dari daftar chat"
        } else {
            "keluar dari komunitas"
        }
        val fallbackError = if (alsoDeleteForSelf) {
            chatStrings.errorExitAndDeleteCommunityRetry
        } else {
            chatStrings.errorExitCommunityRetry
        }

        try {
            val db = FirebaseFirestore.getInstance()
            val roomRef = db.collection(CHAT_COLLECTION).document(cleanRoomId)
            db.runTransaction { transaction ->
                val snap = transaction.get(roomRef)
                if (!snap.exists()) {
                    return@runTransaction GroupExitPlan.DeleteGroup
                }
                if (snap.getBoolean("isGroup") != true) {
                    throw GroupMutationException(chatStrings.errorRoomNotCommunity)
                }
                val currentParticipants = extractStringList(snap, "participantIds")
                val currentNames = extractStringList(snap, "participantNames")
                val currentAdmins = extractStringList(snap, "adminIds")
                val createdBy = snap.getString("createdBy")?.trim().orEmpty()
                val currentOwnerId = snap.getString("ownerId")?.trim().orEmpty()

                val exitPlan = planExitCommunity(
                    actorUid = cleanActor,
                    currentParticipantIds = currentParticipants,
                    currentParticipantNames = currentNames,
                    currentAdminIds = currentAdmins,
                    createdBy = createdBy,
                    ownerId = currentOwnerId,
                    requestedSuccessorUid = requestedSuccessorUid,
                    language = language,
                ).getOrElse { err ->
                    throw GroupMutationException(err.message ?: fallbackError)
                }

                when (exitPlan) {
                    GroupExitPlan.DeleteGroup -> {
                        transaction.delete(roomRef)
                    }

                    is GroupExitPlan.UpdateRemaining -> {
                        val mutation = exitPlan.mutation
                        val updates = buildList<Pair<FieldPath, Any>> {
                            add(FieldPath.of("participantIds") to mutation.nextParticipantIds)
                            add(FieldPath.of("participantNames") to mutation.nextParticipantNames.take(GROUP_MAX_MEMBERS))
                            add(FieldPath.of("statusOrMembers") to mutation.nextStatusOrMembers)
                            if (mutation.shouldUpdateAdminIds) {
                                add(FieldPath.of("adminIds") to mutation.nextAdminIds)
                            }
                            if (mutation.shouldUpdateOwnerId) {
                                add(FieldPath.of("ownerId") to mutation.nextOwnerId)
                            }
                            add(FieldPath.of("removedAtByUser", cleanActor) to FieldValue.serverTimestamp())
                            if (alsoDeleteForSelf) {
                                add(FieldPath.of("deletedAtByUser", cleanActor) to FieldValue.serverTimestamp())
                            }
                            add(FieldPath.of("updatedAt") to FieldValue.serverTimestamp())
                        }
                        updateDocumentAtomically(transaction, roomRef, updates)
                    }
                }
                exitPlan
            }
                .addOnSuccessListener { plan ->
                    runOnMainThread { onSuccess(plan) }
                }
                .addOnFailureListener { error ->
                    Log.e(
                        TAG_GROUP_MANAGEMENT_REPO,
                        "Gagal $actionLabel room=$cleanRoomId uid=$cleanActor: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(
                            friendlyRepositoryError(
                                error = error,
                                fallback = fallbackError,
                                chatStrings = chatStrings,
                            ),
                        )
                    }
                }
        } catch (error: Exception) {
            Log.e(
                TAG_GROUP_MANAGEMENT_REPO,
                "Exception saat $actionLabel room=$cleanRoomId: ${error.message}",
                error,
            )
            runOnMainThread {
                onError(
                    friendlyRepositoryError(
                        error = error,
                        fallback = fallbackError,
                        chatStrings = chatStrings,
                    ),
                )
            }
        }
    }

    /**
     * Menghapus/menyembunyikan arsip komunitas HANYA dari daftar chat akun [currentUserId]
     * (khusus mantan anggota) dengan menulis `deletedAtByUser.<currentUserId> = serverTimestamp()`
     * tanpa menyentuh `updatedAt` maupun dokumen komunitas di akun anggota lain.
     */
    fun deleteCommunityForSelf(
        roomId: String,
        currentUserId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        language: AppLanguage = AppLanguageHolder.currentLanguage,
    ) {
        val chatStrings = AppStringsProvider.get(language).chat
        val cleanRoomId = roomId.trim()
        val cleanUid = currentUserId.trim()
        if (cleanRoomId.isEmpty() || !isValidChatUserUid(cleanUid)) {
            runOnMainThread { onError(chatStrings.errorInvalidCommunityOrAccount) }
            return
        }

        try {
            val db = FirebaseFirestore.getInstance()
            val roomRef = db.collection(CHAT_COLLECTION).document(cleanRoomId)
            db.runTransaction { transaction ->
                val snap = transaction.get(roomRef)
                if (!snap.exists()) {
                    // Komunitas sudah tidak ada di server — anggap berhasil bersih.
                    return@runTransaction
                }
                if (snap.getBoolean("isGroup") != true) {
                    throw GroupMutationException(chatStrings.errorRoomNotCommunity)
                }
                val participantIds = extractStringList(snap, "participantIds")
                if (cleanUid in participantIds) {
                    throw GroupMutationException(chatStrings.errorLeaveBeforeDeleteArchive)
                }
                val removedKeys = extractTimestampMapKeys(snap, "removedAtByUser")
                if (cleanUid !in removedKeys) {
                    throw GroupMutationException(chatStrings.errorNoArchiveAccess)
                }

                transaction.update(
                    roomRef,
                    FieldPath.of("deletedAtByUser", cleanUid),
                    FieldValue.serverTimestamp(),
                )
                Unit
            }
                .addOnSuccessListener {
                    runOnMainThread(onSuccess)
                }
                .addOnFailureListener { error ->
                    Log.e(
                        TAG_GROUP_MANAGEMENT_REPO,
                        "Gagal menghapus arsip komunitas room=$cleanRoomId uid=$cleanUid: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(
                            friendlyRepositoryError(
                                error = error,
                                fallback = chatStrings.errorDeleteArchiveRetry,
                                chatStrings = chatStrings,
                            ),
                        )
                    }
                }
        } catch (error: Exception) {
            Log.e(
                TAG_GROUP_MANAGEMENT_REPO,
                "Exception saat menghapus arsip komunitas room=$cleanRoomId: ${error.message}",
                error,
            )
            runOnMainThread {
                onError(
                    friendlyRepositoryError(
                        error = error,
                        fallback = chatStrings.errorDeleteArchiveRetry,
                        chatStrings = chatStrings,
                    ),
                )
            }
        }
    }

    /**
     * Menghapus dokumen induk komunitas `chats/{roomId}` secara permanen (eksklusif Creator)
     * dalam 1 transaksi Firestore.
     */
    fun deleteCommunity(
        roomId: String,
        actorUid: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        language: AppLanguage = AppLanguageHolder.currentLanguage,
    ) {
        val chatStrings = AppStringsProvider.get(language).chat
        val cleanRoomId = roomId.trim()
        val cleanActor = actorUid.trim()
        if (cleanRoomId.isEmpty() || !isValidChatUserUid(cleanActor)) {
            runOnMainThread { onError(chatStrings.errorInvalidCommunityOrAccount) }
            return
        }

        try {
            val db = FirebaseFirestore.getInstance()
            val roomRef = db.collection(CHAT_COLLECTION).document(cleanRoomId)
            db.runTransaction { transaction ->
                val snap = transaction.get(roomRef)
                if (!snap.exists()) {
                    return@runTransaction
                }
                if (snap.getBoolean("isGroup") != true) {
                    throw GroupMutationException(chatStrings.errorRoomNotCommunity)
                }
                val participants = extractStringList(snap, "participantIds")
                val admins = extractStringList(snap, "adminIds")
                val createdBy = snap.getString("createdBy")?.trim().orEmpty()
                val currentOwnerId = snap.getString("ownerId")?.trim().orEmpty()
                if (
                    !canDeleteCommunityPermanently(
                        actorUid = cleanActor,
                        participantIds = participants,
                        ownerId = currentOwnerId,
                        createdBy = createdBy,
                        adminIds = admins,
                    )
                ) {
                    throw GroupMutationException(chatStrings.errorOnlyCreatorDeleteCommunity)
                }
                transaction.delete(roomRef)
                Unit
            }
                .addOnSuccessListener {
                    runOnMainThread(onSuccess)
                }
                .addOnFailureListener { error ->
                    Log.e(
                        TAG_GROUP_MANAGEMENT_REPO,
                        "Gagal menghapus komunitas room=$cleanRoomId: ${error.message}",
                        error,
                    )
                    runOnMainThread {
                        onError(
                            friendlyRepositoryError(
                                error = error,
                                fallback = chatStrings.errorDeleteCommunityRetry,
                                chatStrings = chatStrings,
                            ),
                        )
                    }
                }
        } catch (error: Exception) {
            Log.e(
                TAG_GROUP_MANAGEMENT_REPO,
                "Exception saat menghapus komunitas room=$cleanRoomId: ${error.message}",
                error,
            )
            runOnMainThread {
                onError(
                    friendlyRepositoryError(
                        error = error,
                        fallback = chatStrings.errorDeleteCommunityRetry,
                        chatStrings = chatStrings,
                    ),
                )
            }
        }
    }

    private fun updateDocumentAtomically(
        transaction: Transaction,
        docRef: DocumentReference,
        entries: List<Pair<FieldPath, Any>>,
    ) {
        require(entries.isNotEmpty()) { "Daftar field update transaksi tidak boleh kosong." }
        val (firstPath, firstValue) = entries.first()
        if (entries.size == 1) {
            transaction.update(docRef, firstPath, firstValue)
            return
        }
        val moreFieldsAndValues = Array<Any>((entries.size - 1) * 2) { index ->
            val entry = entries[1 + index / 2]
            if (index % 2 == 0) entry.first else entry.second
        }
        transaction.update(docRef, firstPath, firstValue, *moreFieldsAndValues)
    }

    private fun extractStringList(snapshot: DocumentSnapshot, field: String): List<String> {
        val raw = snapshot.get(field) as? List<*> ?: return emptyList()
        return raw.mapNotNull { (it as? String)?.trim()?.takeIf { value -> value.isNotEmpty() } }
    }

    private fun extractTimestampMapKeys(snapshot: DocumentSnapshot, field: String): Set<String> {
        val raw = snapshot.get(field) as? Map<*, *> ?: return emptySet()
        return raw.entries
            .asSequence()
            .mapNotNull { (key, value) ->
                val cleanKey = (key as? String)?.trim().orEmpty()
                if (cleanKey.isNotEmpty() && value != null) cleanKey else null
            }
            .toSet()
    }

    private fun isLegacyDirectRoomOwnedByUser(roomId: String, uid: String): Boolean {
        val cleanId = roomId.trim()
        val cleanUid = uid.trim()
        if (!cleanId.startsWith("dm_") || cleanUid.isEmpty()) return false
        val body = cleanId.removePrefix("dm_")
        return body.startsWith("${cleanUid}_") || body.endsWith("_$cleanUid")
    }

    private fun friendlyRepositoryError(
        error: Throwable,
        fallback: String,
        chatStrings: ChatStrings,
    ): String {
        val root = (error as? GroupMutationException)
            ?: (error.cause as? GroupMutationException)
        if (root != null && !root.message.isNullOrBlank()) {
            return root.message.orEmpty()
        }
        val firestoreError = (error as? FirebaseFirestoreException)
            ?: (error.cause as? FirebaseFirestoreException)
        return when (firestoreError?.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                chatStrings.errorPermissionDenied
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                chatStrings.errorConnectionInterrupted
            FirebaseFirestoreException.Code.NOT_FOUND ->
                chatStrings.errorConversationNotFound
            else -> fallback
        }
    }
}
