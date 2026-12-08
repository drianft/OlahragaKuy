package com.example.olahragakuy.pages.posts

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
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
 * (ganti nama, ganti foto via Cloudinary, tambah/kick anggota, keluar, dan hapus komunitas).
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
    ) {
        val cleanRoomId = roomId.trim()
        val cleanUid = currentUserId.trim()
        if (cleanRoomId.isEmpty() || !isValidChatUserUid(cleanUid)) {
            runOnMainThread { onError("Data ruang obrolan atau akun tidak valid.") }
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
                    throw GroupMutationException("Fitur hapus riwayat chat hanya tersedia untuk obrolan personal.")
                }
                val participantIds = extractStringList(snap, "participantIds")
                val isParticipant = cleanUid in participantIds ||
                    isLegacyDirectRoomOwnedByUser(cleanRoomId, cleanUid)
                if (!isParticipant) {
                    throw GroupMutationException("Anda tidak memiliki akses ke percakapan ini.")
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
                        onError(friendlyRepositoryError(error, "Gagal menghapus riwayat percakapan. Coba lagi."))
                    }
                }
        } catch (error: Exception) {
            Log.e(
                TAG_GROUP_MANAGEMENT_REPO,
                "Exception saat menghapus riwayat DM room=$cleanRoomId: ${error.message}",
                error,
            )
            runOnMainThread {
                onError(friendlyRepositoryError(error, "Gagal menghapus riwayat percakapan. Coba lagi."))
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
    ) {
        PostPhotoUploader.upload(
            context = context.applicationContext,
            uri = uri,
            onSuccess = { url ->
                runOnMainThread { onSuccess(url) }
            },
            onError = { message ->
                Log.e(TAG_GROUP_MANAGEMENT_REPO, "Gagal mengunggah foto komunitas ke Cloudinary: $message")
                runOnMainThread {
                    onError(message.ifBlank { "Gagal mengunggah foto komunitas. Coba lagi." })
                }
            },
            onWaiting = {
                runOnMainThread(onWaiting)
            },
        )
    }

    /**
     * Mengganti nama komunitas (khusus Admin) dalam 1 transaksi Firestore.
     * Sekaligus menyertakan `adminIds` efektif agar komunitas legacy tetap lolos `firestore.rules`.
     */
    fun renameCommunity(
        roomId: String,
        actorUid: String,
        newName: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit,
    ) {
        val cleanRoomId = roomId.trim()
        val cleanActor = actorUid.trim()
        if (cleanRoomId.isEmpty() || !isValidChatUserUid(cleanActor)) {
            runOnMainThread { onError("Data komunitas atau akun tidak valid.") }
            return
        }
        val validationError = validateCommunityRename(newName)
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
                    throw GroupMutationException("Komunitas tidak ditemukan atau sudah dihapus.")
                }
                if (snap.getBoolean("isGroup") != true) {
                    throw GroupMutationException("Ruang obrolan ini bukan komunitas.")
                }
                val participants = extractStringList(snap, "participantIds")
                val admins = extractStringList(snap, "adminIds")
                val createdBy = snap.getString("createdBy").orEmpty()
                if (!canAdminManageGroup(cleanActor, participants, admins, createdBy)) {
                    throw GroupMutationException("Hanya admin komunitas yang dapat mengganti nama.")
                }
                val effectiveAdmins = resolveEffectiveGroupAdminIds(participants, admins, createdBy)
                if (effectiveAdmins.isEmpty()) {
                    throw GroupMutationException("Daftar admin komunitas tidak valid.")
                }

                transaction.update(
                    roomRef,
                    mapOf(
                        "name" to trimmedName,
                        "adminIds" to effectiveAdmins,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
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
                        onError(friendlyRepositoryError(error, "Gagal mengganti nama komunitas. Coba lagi."))
                    }
                }
        } catch (error: Exception) {
            Log.e(
                TAG_GROUP_MANAGEMENT_REPO,
                "Exception saat mengganti nama komunitas room=$cleanRoomId: ${error.message}",
                error,
            )
            runOnMainThread {
                onError(friendlyRepositoryError(error, "Gagal mengganti nama komunitas. Coba lagi."))
            }
        }
    }

    /**
     * Memperbarui URL foto komunitas (khusus Admin) dalam 1 transaksi Firestore.
     */
    fun updateCommunityPhoto(
        roomId: String,
        actorUid: String,
        photoUrl: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit,
    ) {
        val cleanRoomId = roomId.trim()
        val cleanActor = actorUid.trim()
        val trimmedUrl = photoUrl.trim()
        if (cleanRoomId.isEmpty() || !isValidChatUserUid(cleanActor)) {
            runOnMainThread { onError("Data komunitas atau akun tidak valid.") }
            return
        }
        if (!validateCommunityPhotoUrl(trimmedUrl)) {
            runOnMainThread {
                onError("URL foto komunitas melebihi batas $GROUP_PHOTO_URL_MAX_LENGTH karakter.")
            }
            return
        }

        try {
            val db = FirebaseFirestore.getInstance()
            val roomRef = db.collection(CHAT_COLLECTION).document(cleanRoomId)
            db.runTransaction { transaction ->
                val snap = transaction.get(roomRef)
                if (!snap.exists()) {
                    throw GroupMutationException("Komunitas tidak ditemukan atau sudah dihapus.")
                }
                if (snap.getBoolean("isGroup") != true) {
                    throw GroupMutationException("Ruang obrolan ini bukan komunitas.")
                }
                val participants = extractStringList(snap, "participantIds")
                val admins = extractStringList(snap, "adminIds")
                val createdBy = snap.getString("createdBy").orEmpty()
                if (!canAdminManageGroup(cleanActor, participants, admins, createdBy)) {
                    throw GroupMutationException("Hanya admin komunitas yang dapat mengganti foto.")
                }
                val effectiveAdmins = resolveEffectiveGroupAdminIds(participants, admins, createdBy)
                if (effectiveAdmins.isEmpty()) {
                    throw GroupMutationException("Daftar admin komunitas tidak valid.")
                }

                transaction.update(
                    roomRef,
                    mapOf(
                        "photoUrl" to trimmedUrl,
                        "adminIds" to effectiveAdmins,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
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
                        onError(friendlyRepositoryError(error, "Gagal menyimpan foto komunitas. Coba lagi."))
                    }
                }
        } catch (error: Exception) {
            Log.e(
                TAG_GROUP_MANAGEMENT_REPO,
                "Exception saat memperbarui foto komunitas room=$cleanRoomId: ${error.message}",
                error,
            )
            runOnMainThread {
                onError(friendlyRepositoryError(error, "Gagal menyimpan foto komunitas. Coba lagi."))
            }
        }
    }

    /**
     * Menambahkan anggota baru ke komunitas (khusus Admin) memakai [planAddCommunityMembers]
     * di dalam 1 transaksi Firestore.
     *
     * Jika ada anggota baru yang sebelumnya tercatat di `removedAtByUser`, key tersebut
     * ikut dibersihkan dengan `FieldValue.delete()` dalam 1 `transaction.update` atomik.
     */
    fun addCommunityMembers(
        roomId: String,
        actorUid: String,
        membersToAdd: List<FollowingFriend>,
        onSuccess: (GroupMemberMutationPlan) -> Unit,
        onError: (String) -> Unit,
    ) {
        val cleanRoomId = roomId.trim()
        val cleanActor = actorUid.trim()
        if (cleanRoomId.isEmpty() || !isValidChatUserUid(cleanActor)) {
            runOnMainThread { onError("Data komunitas atau akun tidak valid.") }
            return
        }
        if (membersToAdd.isEmpty()) {
            runOnMainThread { onError("Pilih minimal satu anggota untuk ditambahkan.") }
            return
        }

        try {
            val db = FirebaseFirestore.getInstance()
            val roomRef = db.collection(CHAT_COLLECTION).document(cleanRoomId)
            db.runTransaction { transaction ->
                val snap = transaction.get(roomRef)
                if (!snap.exists()) {
                    throw GroupMutationException("Komunitas tidak ditemukan atau sudah dihapus.")
                }
                if (snap.getBoolean("isGroup") != true) {
                    throw GroupMutationException("Ruang obrolan ini bukan komunitas.")
                }
                val currentParticipants = extractStringList(snap, "participantIds")
                val currentNames = extractStringList(snap, "participantNames")
                val currentAdmins = extractStringList(snap, "adminIds")
                val createdBy = snap.getString("createdBy").orEmpty()

                val plan = planAddCommunityMembers(
                    actorUid = cleanActor,
                    currentParticipantIds = currentParticipants,
                    currentParticipantNames = currentNames,
                    currentAdminIds = currentAdmins,
                    createdBy = createdBy,
                    membersToAdd = membersToAdd,
                ).getOrElse { err ->
                    throw GroupMutationException(err.message ?: "Gagal menambahkan anggota komunitas.")
                }

                val existingRemovedKeys = extractTimestampMapKeys(snap, "removedAtByUser")
                val uidsToClearFromRemoved = plan.addedParticipantIds.filter { it in existingRemovedKeys }

                val updates = buildList<Pair<FieldPath, Any>> {
                    add(FieldPath.of("participantIds") to plan.nextParticipantIds)
                    add(FieldPath.of("participantNames") to plan.nextParticipantNames.take(GROUP_MAX_MEMBERS))
                    add(FieldPath.of("statusOrMembers") to plan.nextStatusOrMembers)
                    add(FieldPath.of("adminIds") to plan.nextAdminIds)
                    add(FieldPath.of("updatedAt") to FieldValue.serverTimestamp())
                    uidsToClearFromRemoved.forEach { reAddedUid ->
                        add(FieldPath.of("removedAtByUser", reAddedUid) to FieldValue.delete())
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
                        onError(friendlyRepositoryError(error, "Gagal menambahkan anggota. Coba lagi."))
                    }
                }
        } catch (error: Exception) {
            Log.e(
                TAG_GROUP_MANAGEMENT_REPO,
                "Exception saat menambah anggota komunitas room=$cleanRoomId: ${error.message}",
                error,
            )
            runOnMainThread {
                onError(friendlyRepositoryError(error, "Gagal menambahkan anggota. Coba lagi."))
            }
        }
    }

    /**
     * Mengeluarkan (*kick*) anggota lain dari komunitas (khusus Admin) memakai
     * [planKickCommunityMember] di dalam 1 transaksi Firestore, sekaligus mencatat
     * `removedAtByUser.<targetUid> = FieldValue.serverTimestamp()` secara atomik.
     */
    fun kickCommunityMember(
        roomId: String,
        actorUid: String,
        targetUid: String,
        onSuccess: (GroupMemberMutationPlan) -> Unit,
        onError: (String) -> Unit,
    ) {
        val cleanRoomId = roomId.trim()
        val cleanActor = actorUid.trim()
        val cleanTarget = targetUid.trim()
        if (cleanRoomId.isEmpty() || !isValidChatUserUid(cleanActor) || !isValidChatUserUid(cleanTarget)) {
            runOnMainThread { onError("Data komunitas atau anggota tidak valid.") }
            return
        }

        try {
            val db = FirebaseFirestore.getInstance()
            val roomRef = db.collection(CHAT_COLLECTION).document(cleanRoomId)
            db.runTransaction { transaction ->
                val snap = transaction.get(roomRef)
                if (!snap.exists()) {
                    throw GroupMutationException("Komunitas tidak ditemukan atau sudah dihapus.")
                }
                if (snap.getBoolean("isGroup") != true) {
                    throw GroupMutationException("Ruang obrolan ini bukan komunitas.")
                }
                val currentParticipants = extractStringList(snap, "participantIds")
                val currentNames = extractStringList(snap, "participantNames")
                val currentAdmins = extractStringList(snap, "adminIds")
                val createdBy = snap.getString("createdBy").orEmpty()

                val plan = planKickCommunityMember(
                    actorUid = cleanActor,
                    targetUid = cleanTarget,
                    currentParticipantIds = currentParticipants,
                    currentParticipantNames = currentNames,
                    currentAdminIds = currentAdmins,
                    createdBy = createdBy,
                ).getOrElse { err ->
                    throw GroupMutationException(err.message ?: "Gagal mengeluarkan anggota komunitas.")
                }

                val updates = listOf<Pair<FieldPath, Any>>(
                    FieldPath.of("participantIds") to plan.nextParticipantIds,
                    FieldPath.of("participantNames") to plan.nextParticipantNames.take(GROUP_MAX_MEMBERS),
                    FieldPath.of("statusOrMembers") to plan.nextStatusOrMembers,
                    FieldPath.of("adminIds") to plan.nextAdminIds,
                    FieldPath.of("removedAtByUser", cleanTarget) to FieldValue.serverTimestamp(),
                    FieldPath.of("updatedAt") to FieldValue.serverTimestamp(),
                )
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
                        onError(friendlyRepositoryError(error, "Gagal mengeluarkan anggota. Coba lagi."))
                    }
                }
        } catch (error: Exception) {
            Log.e(
                TAG_GROUP_MANAGEMENT_REPO,
                "Exception saat kick anggota room=$cleanRoomId: ${error.message}",
                error,
            )
            runOnMainThread {
                onError(friendlyRepositoryError(error, "Gagal mengeluarkan anggota. Coba lagi."))
            }
        }
    }

    /**
     * Keluar dari komunitas (*exit*) untuk anggota biasa maupun Admin memakai [planExitCommunity]
     * dalam 1 transaksi Firestore:
     * - Jika anggota terakhir (0 tersisa) → menghapus dokumen induk `chats/{roomId}`.
     * - Jika masih ada anggota lain → mencatat `removedAtByUser.<actorUid>` secara atomik
     *   sehingga pengguna beralih ke mode arsip *read-only* di Inbox.
     * - Khusus non-admin (`!wasAdmin`): DILARANG menyertakan field `adminIds`.
     */
    fun exitCommunity(
        roomId: String,
        actorUid: String,
        onSuccess: (GroupExitPlan) -> Unit,
        onError: (String) -> Unit,
    ) {
        exitCommunityInternal(
            roomId = roomId,
            actorUid = actorUid,
            alsoDeleteForSelf = false,
            onSuccess = onSuccess,
            onError = onError,
        )
    }

    /**
     * Keluar dari komunitas sekaligus menghapusnya dari daftar chat akun [actorUid] sendiri
     * dalam 1 transaksi Firestore atomik:
     * - Jika anggota terakhir (0 tersisa) → menghapus dokumen induk `chats/{roomId}`.
     * - Jika masih ada anggota lain → mencatat `removedAtByUser.<actorUid>` dan
     *   `deletedAtByUser.<actorUid>` secara bersamaan tanpa menghapus komunitas di akun lain.
     * - Khusus non-admin (`!wasAdmin`): DILARANG menyertakan field `adminIds`.
     */
    fun exitAndDeleteCommunityForSelf(
        roomId: String,
        actorUid: String,
        onSuccess: (GroupExitPlan) -> Unit,
        onError: (String) -> Unit,
    ) {
        exitCommunityInternal(
            roomId = roomId,
            actorUid = actorUid,
            alsoDeleteForSelf = true,
            onSuccess = onSuccess,
            onError = onError,
        )
    }

    private fun exitCommunityInternal(
        roomId: String,
        actorUid: String,
        alsoDeleteForSelf: Boolean,
        onSuccess: (GroupExitPlan) -> Unit,
        onError: (String) -> Unit,
    ) {
        val cleanRoomId = roomId.trim()
        val cleanActor = actorUid.trim()
        if (cleanRoomId.isEmpty() || !isValidChatUserUid(cleanActor)) {
            runOnMainThread { onError("Data komunitas atau akun tidak valid.") }
            return
        }

        val actionLabel = if (alsoDeleteForSelf) {
            "keluar dan menghapus komunitas dari daftar chat"
        } else {
            "keluar dari komunitas"
        }
        val fallbackError = if (alsoDeleteForSelf) {
            "Gagal keluar dan menghapus komunitas dari daftar chat. Coba lagi."
        } else {
            "Gagal keluar dari komunitas. Coba lagi."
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
                    throw GroupMutationException("Ruang obrolan ini bukan komunitas.")
                }
                val currentParticipants = extractStringList(snap, "participantIds")
                val currentNames = extractStringList(snap, "participantNames")
                val currentAdmins = extractStringList(snap, "adminIds")
                val createdBy = snap.getString("createdBy").orEmpty()
                val wasAdmin = isUserGroupAdmin(
                    userId = cleanActor,
                    participantIds = currentParticipants,
                    adminIds = currentAdmins,
                    createdBy = createdBy,
                )

                val exitPlan = planExitCommunity(
                    actorUid = cleanActor,
                    currentParticipantIds = currentParticipants,
                    currentParticipantNames = currentNames,
                    currentAdminIds = currentAdmins,
                    createdBy = createdBy,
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
                            if (wasAdmin) {
                                add(FieldPath.of("adminIds") to mutation.nextAdminIds)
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
                        onError(friendlyRepositoryError(error, fallbackError))
                    }
                }
        } catch (error: Exception) {
            Log.e(
                TAG_GROUP_MANAGEMENT_REPO,
                "Exception saat $actionLabel room=$cleanRoomId: ${error.message}",
                error,
            )
            runOnMainThread {
                onError(friendlyRepositoryError(error, fallbackError))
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
    ) {
        val cleanRoomId = roomId.trim()
        val cleanUid = currentUserId.trim()
        if (cleanRoomId.isEmpty() || !isValidChatUserUid(cleanUid)) {
            runOnMainThread { onError("Data komunitas atau akun tidak valid.") }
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
                    throw GroupMutationException("Ruang obrolan ini bukan komunitas.")
                }
                val participantIds = extractStringList(snap, "participantIds")
                if (cleanUid in participantIds) {
                    throw GroupMutationException(
                        "Keluar dari komunitas terlebih dahulu sebelum menghapusnya dari daftar chat.",
                    )
                }
                val removedKeys = extractTimestampMapKeys(snap, "removedAtByUser")
                if (cleanUid !in removedKeys) {
                    throw GroupMutationException("Anda tidak memiliki akses ke arsip komunitas ini.")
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
                                error,
                                "Gagal menghapus komunitas dari daftar chat. Coba lagi.",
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
                        error,
                        "Gagal menghapus komunitas dari daftar chat. Coba lagi.",
                    ),
                )
            }
        }
    }

    /**
     * Menghapus dokumen induk komunitas `chats/{roomId}` (khusus Admin) dalam 1 transaksi Firestore.
     */
    fun deleteCommunity(
        roomId: String,
        actorUid: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        val cleanRoomId = roomId.trim()
        val cleanActor = actorUid.trim()
        if (cleanRoomId.isEmpty() || !isValidChatUserUid(cleanActor)) {
            runOnMainThread { onError("Data komunitas atau akun tidak valid.") }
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
                    throw GroupMutationException("Ruang obrolan ini bukan komunitas.")
                }
                val participants = extractStringList(snap, "participantIds")
                val admins = extractStringList(snap, "adminIds")
                val createdBy = snap.getString("createdBy").orEmpty()
                if (!canAdminManageGroup(cleanActor, participants, admins, createdBy)) {
                    throw GroupMutationException("Hanya admin komunitas yang dapat menghapus komunitas ini.")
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
                        onError(friendlyRepositoryError(error, "Gagal menghapus komunitas. Coba lagi."))
                    }
                }
        } catch (error: Exception) {
            Log.e(
                TAG_GROUP_MANAGEMENT_REPO,
                "Exception saat menghapus komunitas room=$cleanRoomId: ${error.message}",
                error,
            )
            runOnMainThread {
                onError(friendlyRepositoryError(error, "Gagal menghapus komunitas. Coba lagi."))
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

    private fun friendlyRepositoryError(error: Throwable, fallback: String): String {
        val root = (error as? GroupMutationException)
            ?: (error.cause as? GroupMutationException)
        if (root != null && !root.message.isNullOrBlank()) {
            return root.message.orEmpty()
        }
        val firestoreError = (error as? FirebaseFirestoreException)
            ?: (error.cause as? FirebaseFirestoreException)
        return when (firestoreError?.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Anda tidak memiliki izin untuk melakukan aksi ini."
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                "Koneksi terganggu. Periksa internet Anda lalu coba lagi."
            FirebaseFirestoreException.Code.NOT_FOUND ->
                "Data percakapan tidak ditemukan atau sudah dihapus."
            else -> fallback
        }
    }
}
