package com.example.olahragakuy.pages.posts

/** Batas maksimal jumlah anggota dalam satu komunitas (selaras dengan `firestore.rules`). */
const val GROUP_MAX_MEMBERS = 50

/** Batas maksimal panjang URL foto komunitas (selaras dengan `firestore.rules`). */
const val GROUP_PHOTO_URL_MAX_LENGTH = 1000

/**
 * Rencana hasil mutasi daftar anggota & admin komunitas yang siap dieksekusi
 * secara atomik di dalam transaksi Firestore.
 */
data class GroupMemberMutationPlan(
    val nextParticipantIds: List<String>,
    val nextParticipantNames: List<String>,
    val nextAdminIds: List<String>,
    val nextStatusOrMembers: String,
    val addedParticipantIds: List<String> = emptyList(),
)

/**
 * Rencana transaksi untuk aksi keluar dari komunitas (*exit*):
 * - [UpdateRemaining]: masih ada anggota tersisa (dengan [UpdateRemaining.promotedAdminUid] bila admin terakhir keluar).
 * - [DeleteGroup]: anggota terakhir keluar sehingga dokumen komunitas perlu dihapus.
 */
sealed interface GroupExitPlan {
    data class UpdateRemaining(
        val mutation: GroupMemberMutationPlan,
        val promotedAdminUid: String?,
    ) : GroupExitPlan

    data object DeleteGroup : GroupExitPlan
}

/**
 * Menentukan daftar UID admin efektif komunitas dengan fallback aman untuk komunitas legacy:
 * 1. Bersihkan & deduplikasi [participantIds] memakai [isValidChatUserUid].
 * 2. Jika [adminIds] berisi UID valid yang masih tergabung di `cleanParticipants`, kembalikan daftar itu.
 * 3. Fallback legacy 1: jika [createdBy] valid dan ada di `cleanParticipants`, kembalikan `listOf(createdBy)`.
 * 4. Fallback legacy 2 (komunitas pra-Fase 2): jika `cleanParticipants` tidak kosong, kembalikan `listOf(cleanParticipants.first())`.
 * 5. Selain itu kembalikan `emptyList()`.
 */
fun resolveEffectiveGroupAdminIds(
    participantIds: List<String>,
    adminIds: List<String>,
    createdBy: String,
): List<String> {
    val cleanParticipants = sanitizeChatParticipantIds(participantIds)
    if (cleanParticipants.isEmpty()) return emptyList()

    val participantSet = cleanParticipants.toSet()
    val validAdmins = sanitizeChatParticipantIds(adminIds).filter { it in participantSet }
    if (validAdmins.isNotEmpty()) {
        return validAdmins
    }

    val cleanCreator = createdBy.trim()
    if (isValidChatUserUid(cleanCreator) && cleanCreator in participantSet) {
        return listOf(cleanCreator)
    }

    return listOf(cleanParticipants.first())
}

/**
 * Mengembalikan `true` jika [userId] merupakan admin efektif komunitas.
 */
fun isUserGroupAdmin(
    userId: String,
    participantIds: List<String>,
    adminIds: List<String>,
    createdBy: String,
): Boolean {
    val cleanUid = userId.trim()
    if (!isValidChatUserUid(cleanUid)) return false
    return cleanUid in resolveEffectiveGroupAdminIds(
        participantIds = participantIds,
        adminIds = adminIds,
        createdBy = createdBy,
    )
}

/**
 * Memvalidasi nama komunitas baru saat rename.
 * Mengembalikan pesan error dalam bahasa Indonesia bila tidak valid, atau `null` bila valid.
 */
fun validateCommunityRename(rawName: String): String? {
    val trimmed = rawName.trim()
    return when {
        trimmed.isEmpty() -> "Nama komunitas tidak boleh kosong."
        trimmed.length > COMMUNITY_NAME_MAX_LENGTH ->
            "Nama komunitas maksimal $COMMUNITY_NAME_MAX_LENGTH karakter."
        else -> null
    }
}

/**
 * Memvalidasi panjang URL foto komunitas sesuai batas `firestore.rules`.
 */
fun validateCommunityPhotoUrl(url: String): Boolean {
    return url.trim().length <= GROUP_PHOTO_URL_MAX_LENGTH
}

/**
 * Mengembalikan `true` jika [actorUid] memiliki hak admin untuk mengelola komunitas.
 */
fun canAdminManageGroup(
    actorUid: String,
    participantIds: List<String>,
    adminIds: List<String>,
    createdBy: String,
): Boolean {
    return isUserGroupAdmin(
        userId = actorUid,
        participantIds = participantIds,
        adminIds = adminIds,
        createdBy = createdBy,
    )
}

/**
 * Menyaring daftar kontak agar hanya memuat pengguna valid yang belum bergabung
 * di [currentParticipantIds] (tanpa duplikat UID).
 */
fun filterAddableCommunityContacts(
    allContacts: List<FollowingFriend>,
    currentParticipantIds: List<String>,
): List<FollowingFriend> {
    val existingIds = sanitizeChatParticipantIds(currentParticipantIds).toSet()
    val seen = LinkedHashSet<String>()
    val result = ArrayList<FollowingFriend>()
    allContacts.forEach { contact ->
        val cleanUid = contact.uid.trim()
        if (isValidChatUserUid(cleanUid) && cleanUid !in existingIds && seen.add(cleanUid)) {
            result.add(contact)
        }
    }
    return result
}

/**
 * Merencanakan transaksi penambahan anggota komunitas oleh Admin.
 */
fun planAddCommunityMembers(
    actorUid: String,
    currentParticipantIds: List<String>,
    currentParticipantNames: List<String>,
    currentAdminIds: List<String>,
    createdBy: String,
    membersToAdd: List<FollowingFriend>,
): Result<GroupMemberMutationPlan> {
    val cleanActor = actorUid.trim()
    val cleanParticipants = sanitizeChatParticipantIds(currentParticipantIds)
    if (!canAdminManageGroup(cleanActor, cleanParticipants, currentAdminIds, createdBy)) {
        return Result.failure(
            IllegalStateException("Hanya admin komunitas yang dapat menambahkan anggota."),
        )
    }
    if (membersToAdd.isEmpty()) {
        return Result.failure(
            IllegalArgumentException("Pilih minimal satu anggota untuk ditambahkan."),
        )
    }

    val validNewMembers = filterAddableCommunityContacts(
        allContacts = membersToAdd,
        currentParticipantIds = cleanParticipants,
    )
    if (validNewMembers.isEmpty()) {
        return Result.failure(
            IllegalArgumentException("Tidak ada anggota baru yang valid untuk ditambahkan."),
        )
    }

    val addedParticipantIds = validNewMembers.map { it.uid.trim() }
    val nextParticipantIds = cleanParticipants + addedParticipantIds
    if (nextParticipantIds.size > GROUP_MAX_MEMBERS) {
        return Result.failure(
            IllegalArgumentException("Jumlah anggota komunitas maksimal $GROUP_MAX_MEMBERS orang."),
        )
    }

    val effectiveAdminIds = resolveEffectiveGroupAdminIds(
        participantIds = cleanParticipants,
        adminIds = currentAdminIds,
        createdBy = createdBy,
    )
    val baseNames = cleanStoredParticipantNames(currentParticipantNames)
    val addedNames = validNewMembers.map { member ->
        member.displayName.trim().ifEmpty { "Pengguna" }
    }
    val nextParticipantNames = (baseNames + addedNames).distinct()

    return Result.success(
        GroupMemberMutationPlan(
            nextParticipantIds = nextParticipantIds,
            nextParticipantNames = nextParticipantNames,
            nextAdminIds = effectiveAdminIds,
            nextStatusOrMembers = formatCommunityMemberCountLabel(nextParticipantIds.size),
            addedParticipantIds = addedParticipantIds,
        ),
    )
}

/**
 * Merencanakan transaksi pengeluaran (*kick*) anggota komunitas oleh Admin.
 * Admin tidak diizinkan mengeluarkan dirinya sendiri (harus memakai alur Keluar).
 */
fun planKickCommunityMember(
    actorUid: String,
    targetUid: String,
    currentParticipantIds: List<String>,
    currentParticipantNames: List<String>,
    currentAdminIds: List<String>,
    createdBy: String,
): Result<GroupMemberMutationPlan> {
    val cleanActor = actorUid.trim()
    val cleanTarget = targetUid.trim()
    val cleanParticipants = sanitizeChatParticipantIds(currentParticipantIds)

    if (!canAdminManageGroup(cleanActor, cleanParticipants, currentAdminIds, createdBy)) {
        return Result.failure(
            IllegalStateException("Hanya admin komunitas yang dapat mengeluarkan anggota."),
        )
    }
    if (!isValidChatUserUid(cleanTarget)) {
        return Result.failure(
            IllegalArgumentException("Anggota yang dipilih tidak valid."),
        )
    }
    if (cleanTarget == cleanActor) {
        return Result.failure(
            IllegalArgumentException("Admin tidak dapat mengeluarkan diri sendiri. Gunakan opsi Keluar dari komunitas."),
        )
    }
    if (cleanTarget !in cleanParticipants) {
        return Result.failure(
            IllegalArgumentException("Pengguna tersebut bukan anggota komunitas ini."),
        )
    }

    val nextParticipantIds = cleanParticipants.filterNot { it == cleanTarget }
    val effectiveAdminIds = resolveEffectiveGroupAdminIds(
        participantIds = cleanParticipants,
        adminIds = currentAdminIds,
        createdBy = createdBy,
    )
    val nextAdminIds = effectiveAdminIds
        .filterNot { it == cleanTarget }
        .ifEmpty { listOf(cleanActor) }
    val nextParticipantNames = removeParticipantNameSafely(
        rawParticipantIds = currentParticipantIds,
        rawParticipantNames = currentParticipantNames,
        cleanParticipantIds = cleanParticipants,
        removedUid = cleanTarget,
    )

    return Result.success(
        GroupMemberMutationPlan(
            nextParticipantIds = nextParticipantIds,
            nextParticipantNames = nextParticipantNames,
            nextAdminIds = nextAdminIds,
            nextStatusOrMembers = formatCommunityMemberCountLabel(nextParticipantIds.size),
        ),
    )
}

/**
 * Merencanakan transaksi keluar dari komunitas (*exit*) untuk anggota maupun Admin:
 * - Jika 0 anggota tersisa → [GroupExitPlan.DeleteGroup].
 * - Jika yang keluar adalah Admin terakhir dan masih ada anggota tersisa → promosikan
 *   secara deterministik `remainingParticipantIds.first()` sebagai admin baru.
 */
fun planExitCommunity(
    actorUid: String,
    currentParticipantIds: List<String>,
    currentParticipantNames: List<String>,
    currentAdminIds: List<String>,
    createdBy: String,
): Result<GroupExitPlan> {
    val cleanActor = actorUid.trim()
    val cleanParticipants = sanitizeChatParticipantIds(currentParticipantIds)
    if (!isValidChatUserUid(cleanActor) || cleanActor !in cleanParticipants) {
        return Result.failure(
            IllegalStateException("Anda bukan anggota komunitas ini."),
        )
    }

    val remainingParticipantIds = cleanParticipants.filterNot { it == cleanActor }
    if (remainingParticipantIds.isEmpty()) {
        return Result.success(GroupExitPlan.DeleteGroup)
    }

    val effectiveAdminIds = resolveEffectiveGroupAdminIds(
        participantIds = cleanParticipants,
        adminIds = currentAdminIds,
        createdBy = createdBy,
    )
    val remainingAdminIds = effectiveAdminIds.filterNot { it == cleanActor }
    val promotedAdminUid: String?
    val nextAdminIds: List<String>
    if (remainingAdminIds.isEmpty()) {
        promotedAdminUid = remainingParticipantIds.first()
        nextAdminIds = listOf(promotedAdminUid)
    } else {
        promotedAdminUid = null
        nextAdminIds = remainingAdminIds
    }

    val nextParticipantNames = removeParticipantNameSafely(
        rawParticipantIds = currentParticipantIds,
        rawParticipantNames = currentParticipantNames,
        cleanParticipantIds = cleanParticipants,
        removedUid = cleanActor,
    )

    return Result.success(
        GroupExitPlan.UpdateRemaining(
            mutation = GroupMemberMutationPlan(
                nextParticipantIds = remainingParticipantIds,
                nextParticipantNames = nextParticipantNames,
                nextAdminIds = nextAdminIds,
                nextStatusOrMembers = formatCommunityMemberCountLabel(remainingParticipantIds.size),
            ),
            promotedAdminUid = promotedAdminUid,
        ),
    )
}

/**
 * Menentukan apakah ruang chat harus tampil di Inbox Utama setelah user menghapus
 * riwayat DM untuk dirinya sendiri:
 * - Komunitas (`isGroup == true`): selalu `true`.
 * - DM belum pernah dihapus (`myDeletedAtMillis <= 0L`): `true`.
 * - DM pernah dihapus: `true` hanya jika ada pesan baru (`updatedAtMillis > myDeletedAtMillis`).
 */
fun isDirectRoomVisibleAfterSelfDelete(
    isGroup: Boolean,
    updatedAtMillis: Long,
    myDeletedAtMillis: Long,
): Boolean {
    if (isGroup) return true
    if (myDeletedAtMillis <= 0L) return true
    return updatedAtMillis > myDeletedAtMillis
}

/**
 * Menyaring daftar pesan pada ruang chat agar pesan sebelum waktu hapus DM diri sendiri
 * tidak ditampilkan kembali.
 */
fun filterMessagesAfterSelfDelete(
    messages: List<ChatMessageUiModel>,
    isGroup: Boolean,
    myDeletedAtMillis: Long,
): List<ChatMessageUiModel> {
    if (isGroup || myDeletedAtMillis <= 0L) return messages
    return messages.filter { it.createdAtMillis > myDeletedAtMillis }
}

/**
 * Menentukan apakah komunitas tampil di Inbox Utama untuk akun saat ini:
 * - Anggota aktif (`isActiveMember == true`): selalu `true` (termasuk pasca *re-add*).
 * - Mantan anggota (`!isActiveMember`): tampil sebagai arsip *read-only* hanya jika
 *   `myRemovedAtMillis > 0L` dan belum dihapus setelah waktu keluar/di-kick
 *   (`!(myDeletedAtMillis > 0L && myDeletedAtMillis >= myRemovedAtMillis)`).
 *   Operator `>=` memastikan aksi 1-transaksi "Keluar & hapus" dengan `serverTimestamp()`
 *   identik langsung menyembunyikan komunitas secara permanen meski anggota aktif terus chat.
 */
fun isCommunityVisibleInInbox(
    isActiveMember: Boolean,
    myRemovedAtMillis: Long,
    myDeletedAtMillis: Long,
): Boolean {
    if (isActiveMember) return true
    if (myRemovedAtMillis <= 0L) return false
    return !(myDeletedAtMillis > 0L && myDeletedAtMillis >= myRemovedAtMillis)
}

/**
 * Menentukan apakah ruang chat (DM maupun Komunitas) tampil di Inbox Utama.
 */
fun isChatRoomVisibleInInbox(
    isGroup: Boolean,
    isActiveMember: Boolean,
    updatedAtMillis: Long,
    myRemovedAtMillis: Long,
    myDeletedAtMillis: Long,
): Boolean {
    return if (isGroup) {
        isCommunityVisibleInInbox(
            isActiveMember = isActiveMember,
            myRemovedAtMillis = myRemovedAtMillis,
            myDeletedAtMillis = myDeletedAtMillis,
        )
    } else {
        isDirectRoomVisibleAfterSelfDelete(
            isGroup = false,
            updatedAtMillis = updatedAtMillis,
            myDeletedAtMillis = myDeletedAtMillis,
        )
    }
}

/**
 * Menyaring daftar pesan ruang chat untuk DM, Komunitas aktif (termasuk pasca *re-add*),
 * maupun Komunitas berstatus arsip mantan anggota:
 * - DM (`!isGroup`): delegasikan ke [filterMessagesAfterSelfDelete].
 * - Komunitas arsip (`isGroup && isArchivedMember`): jika `myRemovedAtMillis <= 0L` kembalikan
 *   kosong; selain itu pertahankan pesan dengan `createdAtMillis <= myRemovedAtMillis`
 *   (dan bila `myDeletedAtMillis in 1 until myRemovedAtMillis`, wajib `createdAtMillis > myDeletedAtMillis`).
 * - Komunitas aktif (`isGroup && !isArchivedMember`): jika `myDeletedAtMillis > 0L` (kasus *re-add*
 *   setelah dulu sempat menghapus arsip), pertahankan hanya pesan `createdAtMillis > myDeletedAtMillis`;
 *   selain itu kembalikan seluruh [messages].
 */
fun filterMessagesForRoom(
    messages: List<ChatMessageUiModel>,
    isGroup: Boolean,
    isArchivedMember: Boolean,
    myRemovedAtMillis: Long,
    myDeletedAtMillis: Long,
): List<ChatMessageUiModel> {
    if (!isGroup) {
        return filterMessagesAfterSelfDelete(
            messages = messages,
            isGroup = false,
            myDeletedAtMillis = myDeletedAtMillis,
        )
    }
    if (isArchivedMember) {
        if (myRemovedAtMillis <= 0L) return emptyList()
        val hasPriorDeleteBeforeRemoval = myDeletedAtMillis > 0L && myDeletedAtMillis < myRemovedAtMillis
        return messages.filter { msg ->
            msg.createdAtMillis <= myRemovedAtMillis &&
                (!hasPriorDeleteBeforeRemoval || msg.createdAtMillis > myDeletedAtMillis)
        }
    }
    if (myDeletedAtMillis > 0L) {
        return messages.filter { it.createdAtMillis > myDeletedAtMillis }
    }
    return messages
}

/** Ringkasan metadata ruang chat yang dipilih pada mode multi-select Inbox. */
data class InboxSelectableRoomMeta(
    val roomId: String,
    val isGroup: Boolean,
    val isArchivedMember: Boolean,
)

/** Jenis dialog konfirmasi batch berdasarkan kombinasi item terpilih di Inbox. */
enum class InboxBatchDeleteMode {
    NONE,
    ONLY_SELF_DELETABLE,
    ONLY_ACTIVE_COMMUNITIES,
    MIXED,
}

/** Hasil klasifikasi pilihan multi-select Inbox untuk menentukan dialog & eksekusi batch. */
data class InboxSelectionSummary(
    val mode: InboxBatchDeleteMode,
    val directCount: Int,
    val archivedCommunityCount: Int,
    val activeCommunityCount: Int,
    val totalCount: Int,
)

/**
 * Mengklasifikasikan ruang chat terpilih pada mode multi-select Inbox:
 * - Deduplikasi berdasarkan `roomId` non-blank.
 * - Menghitung jumlah DM (`!isGroup`), komunitas arsip (`isGroup && isArchivedMember`),
 *   dan komunitas aktif (`isGroup && !isArchivedMember`).
 */
fun classifyInboxSelection(
    selectedRooms: List<InboxSelectableRoomMeta>,
): InboxSelectionSummary {
    val uniqueRooms = LinkedHashMap<String, InboxSelectableRoomMeta>()
    selectedRooms.forEach { item ->
        val cleanId = item.roomId.trim()
        if (cleanId.isNotEmpty() && cleanId !in uniqueRooms) {
            uniqueRooms[cleanId] = item.copy(roomId = cleanId)
        }
    }

    var directCount = 0
    var archivedCommunityCount = 0
    var activeCommunityCount = 0
    uniqueRooms.values.forEach { room ->
        when {
            !room.isGroup -> directCount++
            room.isArchivedMember -> archivedCommunityCount++
            else -> activeCommunityCount++
        }
    }

    val totalCount = uniqueRooms.size
    val mode = when {
        totalCount == 0 -> InboxBatchDeleteMode.NONE
        activeCommunityCount == 0 -> InboxBatchDeleteMode.ONLY_SELF_DELETABLE
        directCount == 0 && archivedCommunityCount == 0 -> InboxBatchDeleteMode.ONLY_ACTIVE_COMMUNITIES
        else -> InboxBatchDeleteMode.MIXED
    }

    return InboxSelectionSummary(
        mode = mode,
        directCount = directCount,
        archivedCommunityCount = archivedCommunityCount,
        activeCommunityCount = activeCommunityCount,
        totalCount = totalCount,
    )
}

private fun formatCommunityMemberCountLabel(memberCount: Int): String {
    return "${memberCount.coerceAtLeast(0)} anggota"
}

private fun cleanStoredParticipantNames(names: List<String>): List<String> {
    return names
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.equals("Anda", ignoreCase = true) }
}

private fun removeParticipantNameSafely(
    rawParticipantIds: List<String>,
    rawParticipantNames: List<String>,
    cleanParticipantIds: List<String>,
    removedUid: String,
): List<String> {
    if (rawParticipantNames.isEmpty()) return emptyList()

    val rawIndex = rawParticipantIds.indexOfFirst { it.trim() == removedUid }
    if (rawParticipantNames.size == rawParticipantIds.size && rawIndex in rawParticipantNames.indices) {
        return rawParticipantNames
            .filterIndexed { index, _ -> index != rawIndex }
            .let(::cleanStoredParticipantNames)
    }

    val cleanedNames = cleanStoredParticipantNames(rawParticipantNames)
    val cleanIndex = cleanParticipantIds.indexOfFirst { it == removedUid }
    if (cleanedNames.size == cleanParticipantIds.size && cleanIndex in cleanedNames.indices) {
        return cleanedNames.filterIndexed { index, _ -> index != cleanIndex }
    }

    return cleanedNames
}
