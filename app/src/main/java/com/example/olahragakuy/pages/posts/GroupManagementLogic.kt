package com.example.olahragakuy.pages.posts

import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStrings
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.chat

/** Batas maksimal jumlah anggota dalam satu komunitas (selaras dengan `firestore.rules`). */
const val GROUP_MAX_MEMBERS = 50

/** Batas maksimal panjang URL foto komunitas (selaras dengan `firestore.rules`). */
const val GROUP_PHOTO_URL_MAX_LENGTH = 1000

/**
 * Nilai sentinel `Timestamp(0, 0)` pada `historyVisibleFromByUser[uid]` yang menandakan
 * riwayat pesan komunitas dibuka penuh kembali (termasuk saat *re-add* ON pasca self-delete).
 */
const val HISTORY_FULL_RESET_SENTINEL_SECONDS: Long = 0L

/** Hierarki 3 tingkat anggota komunitas: Creator > Admin > Anggota biasa. */
enum class CommunityMemberRole {
    CREATOR,
    ADMIN,
    MEMBER,
}

/** Label peran anggota komunitas sesuai bahasa aktif. */
fun CommunityMemberRole.localizedLabel(strings: AppStrings): String = when (this) {
    CommunityMemberRole.CREATOR -> strings.chat.roleCreator
    CommunityMemberRole.ADMIN -> strings.chat.roleAdmin
    CommunityMemberRole.MEMBER -> strings.chat.roleMember
}

/**
 * Rencana hasil mutasi daftar anggota, admin, dan kepemilikan komunitas yang siap dieksekusi
 * secara atomik di dalam transaksi Firestore.
 */
data class GroupMemberMutationPlan(
    val nextParticipantIds: List<String>,
    val nextParticipantNames: List<String>,
    val nextAdminIds: List<String>,
    val nextStatusOrMembers: String,
    val addedParticipantIds: List<String> = emptyList(),
    val nextOwnerId: String = "",
    val shouldUpdateOwnerId: Boolean = false,
    val shouldUpdateAdminIds: Boolean = true,
)

/**
 * Rencana hasil pembaruan daftar Admin komunitas (multiple promote & multiple demote)
 * dalam satu transaksi atomik oleh Creator.
 */
data class GroupAdminUpdatePlan(
    val nextAdminIds: List<String>,
    val promotedUids: List<String>,
    val demotedUids: List<String>,
    val effectiveOwnerId: String,
)

/**
 * Rencana transaksi untuk aksi keluar dari komunitas (*exit*):
 * - [UpdateRemaining]: masih ada anggota tersisa (dengan [UpdateRemaining.promotedAdminUid] bila anggota biasa dipromosikan menjadi admin/penerus).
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
 * Menentukan UID Creator/Pemilik efektif komunitas dengan urutan fallback yang identik
 * dengan `effectiveGroupOwnerId` di `firestore.rules`:
 * 1. [ownerId] (di-trim) jika valid dan masih berada di `cleanParticipants`.
 * 2. [createdBy] (di-trim) jika valid dan masih berada di `cleanParticipants`.
 * 3. Elemen pertama [adminIds] yang valid dan berada di `cleanParticipants`.
 * 4. Elemen pertama `cleanParticipants`, atau `""` bila kosong.
 */
fun resolveEffectiveGroupOwnerId(
    participantIds: List<String>,
    ownerId: String = "",
    createdBy: String = "",
    adminIds: List<String> = emptyList(),
): String {
    val cleanParticipants = sanitizeChatParticipantIds(participantIds)
    if (cleanParticipants.isEmpty()) return ""

    val participantSet = cleanParticipants.toSet()

    val cleanOwner = ownerId.trim()
    if (isValidChatUserUid(cleanOwner) && cleanOwner in participantSet) {
        return cleanOwner
    }

    val cleanCreator = createdBy.trim()
    if (isValidChatUserUid(cleanCreator) && cleanCreator in participantSet) {
        return cleanCreator
    }

    val firstValidAdmin = sanitizeChatParticipantIds(adminIds).firstOrNull { it in participantSet }
    if (firstValidAdmin != null) {
        return firstValidAdmin
    }

    return cleanParticipants.first()
}

/**
 * Mengembalikan `true` jika [userId] merupakan Creator (pemilik aktif) komunitas.
 */
fun isUserGroupCreator(
    userId: String,
    participantIds: List<String>,
    ownerId: String = "",
    createdBy: String = "",
    adminIds: List<String> = emptyList(),
): Boolean {
    val cleanUid = userId.trim()
    if (!isValidChatUserUid(cleanUid)) return false
    val effectiveOwner = resolveEffectiveGroupOwnerId(
        participantIds = participantIds,
        ownerId = ownerId,
        createdBy = createdBy,
        adminIds = adminIds,
    )
    return effectiveOwner.isNotEmpty() && effectiveOwner == cleanUid
}

/**
 * Menentukan daftar UID admin efektif komunitas dengan fallback aman untuk komunitas legacy:
 * - Seluruh UID valid di [adminIds] yang masih tergabung di [participantIds] dipertahankan.
 * - Creator efektif ([resolveEffectiveGroupOwnerId]) bila non-blank **selalu** termasuk di hasil
 *   karena Creator selalu memiliki seluruh wewenang Admin.
 */
fun resolveEffectiveGroupAdminIds(
    participantIds: List<String>,
    adminIds: List<String>,
    createdBy: String,
    ownerId: String = "",
): List<String> {
    val cleanParticipants = sanitizeChatParticipantIds(participantIds)
    if (cleanParticipants.isEmpty()) return emptyList()

    val participantSet = cleanParticipants.toSet()
    val validAdmins = sanitizeChatParticipantIds(adminIds).filter { it in participantSet }
    val effectiveOwner = resolveEffectiveGroupOwnerId(
        participantIds = cleanParticipants,
        ownerId = ownerId,
        createdBy = createdBy,
        adminIds = validAdmins,
    )

    if (validAdmins.isEmpty()) {
        return if (effectiveOwner.isNotEmpty()) listOf(effectiveOwner) else emptyList()
    }
    return if (effectiveOwner.isNotEmpty() && effectiveOwner !in validAdmins) {
        listOf(effectiveOwner) + validAdmins
    } else {
        validAdmins
    }
}

/**
 * Mengembalikan `true` jika [userId] merupakan Creator atau Admin efektif komunitas.
 */
fun isUserGroupAdmin(
    userId: String,
    participantIds: List<String>,
    adminIds: List<String>,
    createdBy: String,
    ownerId: String = "",
): Boolean {
    val cleanUid = userId.trim()
    if (!isValidChatUserUid(cleanUid)) return false
    return cleanUid in resolveEffectiveGroupAdminIds(
        participantIds = participantIds,
        adminIds = adminIds,
        createdBy = createdBy,
        ownerId = ownerId,
    )
}

/**
 * Menentukan peran 3 tingkat ([CommunityMemberRole]) untuk [userId] di dalam komunitas.
 */
fun resolveCommunityMemberRole(
    userId: String,
    participantIds: List<String>,
    ownerId: String = "",
    createdBy: String = "",
    adminIds: List<String> = emptyList(),
): CommunityMemberRole {
    val cleanUid = userId.trim()
    if (!isValidChatUserUid(cleanUid)) return CommunityMemberRole.MEMBER
    val cleanParticipants = sanitizeChatParticipantIds(participantIds)
    if (cleanUid !in cleanParticipants) return CommunityMemberRole.MEMBER

    val effectiveOwner = resolveEffectiveGroupOwnerId(
        participantIds = cleanParticipants,
        ownerId = ownerId,
        createdBy = createdBy,
        adminIds = adminIds,
    )
    if (effectiveOwner == cleanUid) return CommunityMemberRole.CREATOR

    val effectiveAdmins = resolveEffectiveGroupAdminIds(
        participantIds = cleanParticipants,
        adminIds = adminIds,
        createdBy = createdBy,
        ownerId = ownerId,
    )
    return if (cleanUid in effectiveAdmins) {
        CommunityMemberRole.ADMIN
    } else {
        CommunityMemberRole.MEMBER
    }
}

/**
 * Mengembalikan `true` jika [actorUid] berhak menghapus komunitas secara permanen.
 * Selaras dengan `allow delete` di `firestore.rules`, hanya Creator yang berhak.
 */
fun canDeleteCommunityPermanently(
    actorUid: String,
    participantIds: List<String>,
    ownerId: String = "",
    createdBy: String = "",
    adminIds: List<String> = emptyList(),
): Boolean {
    return isUserGroupCreator(
        userId = actorUid,
        participantIds = participantIds,
        ownerId = ownerId,
        createdBy = createdBy,
        adminIds = adminIds,
    )
}

/**
 * Mengembalikan `true` jika [actorUid] berhak mengangkat/mencabut Admin komunitas (khusus Creator).
 */
fun canManageCommunityAdmins(
    actorUid: String,
    participantIds: List<String>,
    ownerId: String = "",
    createdBy: String = "",
    adminIds: List<String> = emptyList(),
): Boolean {
    return isUserGroupCreator(
        userId = actorUid,
        participantIds = participantIds,
        ownerId = ownerId,
        createdBy = createdBy,
        adminIds = adminIds,
    )
}

/**
 * Memeriksa hak pengeluaran (*kick*) anggota berdasarkan hierarki 3 tingkat:
 * - Menolak self-kick atau target di luar anggota aktif.
 * - Creator kebal 100% dari kick.
 * - Creator boleh mengeluarkan Admin maupun Anggota biasa.
 * - Admin non-Creator boleh mengeluarkan HANYA Anggota biasa (menolak kick sesama Admin).
 * - Anggota biasa tidak memiliki hak kick.
 */
fun canKickCommunityMember(
    actorUid: String,
    targetUid: String,
    participantIds: List<String>,
    ownerId: String = "",
    createdBy: String = "",
    adminIds: List<String> = emptyList(),
): Boolean {
    val cleanActor = actorUid.trim()
    val cleanTarget = targetUid.trim()
    if (!isValidChatUserUid(cleanActor) || !isValidChatUserUid(cleanTarget)) return false
    if (cleanActor == cleanTarget) return false

    val cleanParticipants = sanitizeChatParticipantIds(participantIds)
    if (cleanActor !in cleanParticipants || cleanTarget !in cleanParticipants) return false

    val actorRole = resolveCommunityMemberRole(
        userId = cleanActor,
        participantIds = cleanParticipants,
        ownerId = ownerId,
        createdBy = createdBy,
        adminIds = adminIds,
    )
    val targetRole = resolveCommunityMemberRole(
        userId = cleanTarget,
        participantIds = cleanParticipants,
        ownerId = ownerId,
        createdBy = createdBy,
        adminIds = adminIds,
    )

    if (targetRole == CommunityMemberRole.CREATOR) return false
    return when (actorRole) {
        CommunityMemberRole.CREATOR -> true
        CommunityMemberRole.ADMIN -> targetRole == CommunityMemberRole.MEMBER
        CommunityMemberRole.MEMBER -> false
    }
}

/**
 * Mengurutkan UID anggota untuk tampilan daftar secara deterministik:
 * akun aktif ([currentUserId]) di paling atas -> `CREATOR` -> `ADMIN` -> `MEMBER`,
 * sambil mempertahankan urutan relatif asli di dalam tier yang sama.
 */
fun sortCommunityMemberIdsForDisplay(
    participantIds: List<String>,
    currentUserId: String,
    ownerId: String = "",
    createdBy: String = "",
    adminIds: List<String> = emptyList(),
): List<String> {
    val cleanParticipants = sanitizeChatParticipantIds(participantIds)
    if (cleanParticipants.isEmpty()) return emptyList()
    val cleanCurrentUser = currentUserId.trim()

    return cleanParticipants
        .withIndex()
        .sortedWith(
            compareBy<IndexedValue<String>>(
                { (_, uid) ->
                    when {
                        uid == cleanCurrentUser -> 0
                        else -> when (
                            resolveCommunityMemberRole(
                                userId = uid,
                                participantIds = cleanParticipants,
                                ownerId = ownerId,
                                createdBy = createdBy,
                                adminIds = adminIds,
                            )
                        ) {
                            CommunityMemberRole.CREATOR -> 1
                            CommunityMemberRole.ADMIN -> 2
                            CommunityMemberRole.MEMBER -> 3
                        }
                    }
                },
                { (index, _) -> index },
            ),
        )
        .map { it.value }
}

/**
 * Memvalidasi nama komunitas baru saat rename.
 * Mengembalikan pesan error sesuai [language] bila tidak valid, atau `null` bila valid.
 */
fun validateCommunityRename(
    rawName: String,
    language: AppLanguage = AppLanguage.ID,
): String? {
    val chatStrings = AppStringsProvider.get(language).chat
    val trimmed = rawName.trim()
    return when {
        trimmed.isEmpty() -> chatStrings.errorCommunityNameEmpty
        trimmed.length > COMMUNITY_NAME_MAX_LENGTH ->
            chatStrings.errorCommunityNameTooLong(COMMUNITY_NAME_MAX_LENGTH)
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
 * Mengembalikan `true` jika [actorUid] memiliki hak admin (Creator atau Admin) untuk mengelola komunitas.
 */
fun canAdminManageGroup(
    actorUid: String,
    participantIds: List<String>,
    adminIds: List<String>,
    createdBy: String,
    ownerId: String = "",
): Boolean {
    return isUserGroupAdmin(
        userId = actorUid,
        participantIds = participantIds,
        adminIds = adminIds,
        createdBy = createdBy,
        ownerId = ownerId,
    )
}

/**
 * Merencanakan pembaruan daftar Admin (multiple promote & multiple demote) secara atomik
 * oleh Creator. Creator efektif selalu dipertahankan di [GroupAdminUpdatePlan.nextAdminIds].
 */
fun planUpdateCommunityAdmins(
    actorUid: String,
    currentParticipantIds: List<String>,
    currentAdminIds: List<String>,
    desiredAdminIds: Set<String>,
    ownerId: String = "",
    createdBy: String = "",
    language: AppLanguage = AppLanguage.ID,
): Result<GroupAdminUpdatePlan> {
    val chatStrings = AppStringsProvider.get(language).chat
    val cleanActor = actorUid.trim()
    val cleanParticipants = sanitizeChatParticipantIds(currentParticipantIds)
    if (
        !canManageCommunityAdmins(
            actorUid = cleanActor,
            participantIds = cleanParticipants,
            ownerId = ownerId,
            createdBy = createdBy,
            adminIds = currentAdminIds,
        )
    ) {
        return Result.failure(
            IllegalStateException(chatStrings.errorOnlyCreatorManageAdmins),
        )
    }

    val participantSet = cleanParticipants.toSet()
    val effectiveOwnerId = resolveEffectiveGroupOwnerId(
        participantIds = cleanParticipants,
        ownerId = ownerId,
        createdBy = createdBy,
        adminIds = currentAdminIds,
    )
    val currentEffectiveAdmins = resolveEffectiveGroupAdminIds(
        participantIds = cleanParticipants,
        adminIds = currentAdminIds,
        createdBy = createdBy,
        ownerId = ownerId,
    )

    val cleanDesiredSet = desiredAdminIds
        .map { it.trim() }
        .filter { isValidChatUserUid(it) && it in participantSet }
        .toSet() + effectiveOwnerId

    val nextAdminIds = buildList {
        add(effectiveOwnerId)
        sanitizeChatParticipantIds(currentAdminIds).forEach { uid ->
            if (uid in cleanDesiredSet && uid != effectiveOwnerId && uid !in this) {
                add(uid)
            }
        }
        cleanParticipants.forEach { uid ->
            if (uid in cleanDesiredSet && uid !in this) {
                add(uid)
            }
        }
    }

    val currentAdminSet = currentEffectiveAdmins.toSet()
    val nextAdminSet = nextAdminIds.toSet()
    val promotedUids = nextAdminIds.filter { it !in currentAdminSet }
    val demotedUids = currentEffectiveAdmins.filter { it !in nextAdminSet }

    return Result.success(
        GroupAdminUpdatePlan(
            nextAdminIds = nextAdminIds,
            promotedUids = promotedUids,
            demotedUids = demotedUids,
            effectiveOwnerId = effectiveOwnerId,
        ),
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
 * Merencanakan transaksi penambahan anggota komunitas oleh Creator atau Admin operasional.
 * Admin non-Creator akan mendapatkan `shouldUpdateOwnerId = false` dan `shouldUpdateAdminIds = false`
 * agar transaksi Firestore mematuhi `isValidGroupAdminOperationalUpdate()`.
 */
fun planAddCommunityMembers(
    actorUid: String,
    currentParticipantIds: List<String>,
    currentParticipantNames: List<String>,
    currentAdminIds: List<String>,
    createdBy: String,
    membersToAdd: List<FollowingFriend>,
    ownerId: String = "",
    language: AppLanguage = AppLanguage.ID,
): Result<GroupMemberMutationPlan> {
    val chatStrings = AppStringsProvider.get(language).chat
    val cleanActor = actorUid.trim()
    val cleanParticipants = sanitizeChatParticipantIds(currentParticipantIds)
    if (!canAdminManageGroup(cleanActor, cleanParticipants, currentAdminIds, createdBy, ownerId)) {
        return Result.failure(
            IllegalStateException(chatStrings.errorOnlyAdminAddMembers),
        )
    }
    if (membersToAdd.isEmpty()) {
        return Result.failure(
            IllegalArgumentException(chatStrings.errorSelectMinOneMember),
        )
    }

    val validNewMembers = filterAddableCommunityContacts(
        allContacts = membersToAdd,
        currentParticipantIds = cleanParticipants,
    )
    if (validNewMembers.isEmpty()) {
        return Result.failure(
            IllegalArgumentException(chatStrings.errorNoValidNewMembers),
        )
    }

    val addedParticipantIds = validNewMembers.map { it.uid.trim() }
    val nextParticipantIds = cleanParticipants + addedParticipantIds
    if (nextParticipantIds.size > GROUP_MAX_MEMBERS) {
        return Result.failure(
            IllegalArgumentException(chatStrings.errorMaxMembersExceeded(GROUP_MAX_MEMBERS)),
        )
    }

    val effectiveOwnerId = resolveEffectiveGroupOwnerId(
        participantIds = cleanParticipants,
        ownerId = ownerId,
        createdBy = createdBy,
        adminIds = currentAdminIds,
    )
    val actorIsCreator = isUserGroupCreator(
        userId = cleanActor,
        participantIds = cleanParticipants,
        ownerId = ownerId,
        createdBy = createdBy,
        adminIds = currentAdminIds,
    )
    val effectiveAdminIds = resolveEffectiveGroupAdminIds(
        participantIds = cleanParticipants,
        adminIds = currentAdminIds,
        createdBy = createdBy,
        ownerId = ownerId,
    )
    val baseNames = cleanStoredParticipantNames(currentParticipantNames)
    val addedNames = validNewMembers.map { member ->
        member.displayName.trim().ifEmpty { chatStrings.fallbackUserName }
    }
    val nextParticipantNames = (baseNames + addedNames).distinct()

    return Result.success(
        GroupMemberMutationPlan(
            nextParticipantIds = nextParticipantIds,
            nextParticipantNames = nextParticipantNames,
            nextAdminIds = effectiveAdminIds,
            nextStatusOrMembers = formatCommunityMemberCountLabel(nextParticipantIds.size, AppLanguage.ID),
            addedParticipantIds = addedParticipantIds,
            nextOwnerId = effectiveOwnerId,
            shouldUpdateOwnerId = actorIsCreator && ownerId.trim().isEmpty() && effectiveOwnerId == cleanActor,
            shouldUpdateAdminIds = actorIsCreator,
        ),
    )
}

/**
 * Merencanakan transaksi pengeluaran (*kick*) anggota komunitas berdasarkan hierarki 3 tingkat:
 * - Creator kebal dari kick.
 * - Creator boleh mengeluarkan Admin (menghapus dari `nextAdminIds`) maupun Anggota biasa.
 * - Admin non-Creator hanya boleh mengeluarkan Anggota biasa (`shouldUpdateAdminIds = false`).
 */
fun planKickCommunityMember(
    actorUid: String,
    targetUid: String,
    currentParticipantIds: List<String>,
    currentParticipantNames: List<String>,
    currentAdminIds: List<String>,
    createdBy: String,
    ownerId: String = "",
    language: AppLanguage = AppLanguage.ID,
): Result<GroupMemberMutationPlan> {
    val chatStrings = AppStringsProvider.get(language).chat
    val cleanActor = actorUid.trim()
    val cleanTarget = targetUid.trim()
    val cleanParticipants = sanitizeChatParticipantIds(currentParticipantIds)

    if (!canAdminManageGroup(cleanActor, cleanParticipants, currentAdminIds, createdBy, ownerId)) {
        return Result.failure(
            IllegalStateException(chatStrings.errorOnlyAdminKickMembers),
        )
    }
    if (!isValidChatUserUid(cleanTarget)) {
        return Result.failure(
            IllegalArgumentException(chatStrings.errorInvalidSelectedMember),
        )
    }
    if (cleanTarget == cleanActor) {
        return Result.failure(
            IllegalArgumentException(chatStrings.errorAdminCannotSelfKick),
        )
    }
    if (cleanTarget !in cleanParticipants) {
        return Result.failure(
            IllegalArgumentException(chatStrings.errorNotCommunityMemberTarget),
        )
    }

    val targetRole = resolveCommunityMemberRole(
        userId = cleanTarget,
        participantIds = cleanParticipants,
        ownerId = ownerId,
        createdBy = createdBy,
        adminIds = currentAdminIds,
    )
    if (targetRole == CommunityMemberRole.CREATOR) {
        return Result.failure(
            IllegalStateException(chatStrings.errorCreatorCannotBeKicked),
        )
    }
    if (
        !canKickCommunityMember(
            actorUid = cleanActor,
            targetUid = cleanTarget,
            participantIds = cleanParticipants,
            ownerId = ownerId,
            createdBy = createdBy,
            adminIds = currentAdminIds,
        )
    ) {
        return Result.failure(
            IllegalStateException(chatStrings.errorAdminCannotKickPeerAdmin),
        )
    }

    val effectiveOwnerId = resolveEffectiveGroupOwnerId(
        participantIds = cleanParticipants,
        ownerId = ownerId,
        createdBy = createdBy,
        adminIds = currentAdminIds,
    )
    val actorIsCreator = isUserGroupCreator(
        userId = cleanActor,
        participantIds = cleanParticipants,
        ownerId = ownerId,
        createdBy = createdBy,
        adminIds = currentAdminIds,
    )
    val nextParticipantIds = cleanParticipants.filterNot { it == cleanTarget }
    val effectiveAdminIds = resolveEffectiveGroupAdminIds(
        participantIds = cleanParticipants,
        adminIds = currentAdminIds,
        createdBy = createdBy,
        ownerId = ownerId,
    )
    val nextAdminIds = effectiveAdminIds
        .filterNot { it == cleanTarget }
        .ifEmpty { listOf(effectiveOwnerId.ifEmpty { cleanActor }) }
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
            nextStatusOrMembers = formatCommunityMemberCountLabel(nextParticipantIds.size, AppLanguage.ID),
            nextOwnerId = effectiveOwnerId,
            shouldUpdateOwnerId = actorIsCreator && ownerId.trim().isEmpty() && effectiveOwnerId == cleanActor,
            shouldUpdateAdminIds = actorIsCreator,
        ),
    )
}

/**
 * Menentukan kandidat penerus default saat Creator keluar dari komunitas:
 * 1. Admin paling lama yang tersisa di [remainingParticipantIds].
 * 2. Anggota paling lama yang tersisa di [remainingParticipantIds].
 */
fun resolveDefaultCreatorSuccessor(
    creatorUid: String,
    remainingParticipantIds: List<String>,
    currentAdminIds: List<String>,
): String? {
    val cleanCreator = creatorUid.trim()
    val cleanRemaining = sanitizeChatParticipantIds(remainingParticipantIds)
        .filterNot { it == cleanCreator }
    if (cleanRemaining.isEmpty()) return null
    val remainingSet = cleanRemaining.toSet()

    val oldestRemainingAdmin = sanitizeChatParticipantIds(currentAdminIds)
        .firstOrNull { it != cleanCreator && it in remainingSet }
    return oldestRemainingAdmin ?: cleanRemaining.first()
}

/**
 * Merencanakan transaksi keluar dari komunitas (*exit*) untuk Anggota biasa, Admin non-Creator,
 * maupun Creator (dengan suksesi `ownerId` eksplisit atau otomatis):
 * - Jika 0 anggota tersisa -> [GroupExitPlan.DeleteGroup].
 * - Anggota biasa keluar -> `shouldUpdateOwnerId = false`, `shouldUpdateAdminIds = false`.
 * - Admin non-Creator keluar -> `shouldUpdateOwnerId = false`, `shouldUpdateAdminIds = true`.
 * - Creator keluar -> memindahkan `nextOwnerId` ke penerus, memasukkannya ke `nextAdminIds`,
 *   dan mempertahankan seluruh Admin tersisa lainnya 100% utuh.
 */
fun planExitCommunity(
    actorUid: String,
    currentParticipantIds: List<String>,
    currentParticipantNames: List<String>,
    currentAdminIds: List<String>,
    createdBy: String,
    ownerId: String = "",
    requestedSuccessorUid: String? = null,
    language: AppLanguage = AppLanguage.ID,
): Result<GroupExitPlan> {
    val chatStrings = AppStringsProvider.get(language).chat
    val cleanActor = actorUid.trim()
    val cleanParticipants = sanitizeChatParticipantIds(currentParticipantIds)
    if (!isValidChatUserUid(cleanActor) || cleanActor !in cleanParticipants) {
        return Result.failure(
            IllegalStateException(chatStrings.errorNotCommunityMemberSelf),
        )
    }

    val remainingParticipantIds = cleanParticipants.filterNot { it == cleanActor }
    if (remainingParticipantIds.isEmpty()) {
        return Result.success(GroupExitPlan.DeleteGroup)
    }

    val effectiveOwnerId = resolveEffectiveGroupOwnerId(
        participantIds = cleanParticipants,
        ownerId = ownerId,
        createdBy = createdBy,
        adminIds = currentAdminIds,
    )
    val actorRole = resolveCommunityMemberRole(
        userId = cleanActor,
        participantIds = cleanParticipants,
        ownerId = ownerId,
        createdBy = createdBy,
        adminIds = currentAdminIds,
    )
    val effectiveAdminIds = resolveEffectiveGroupAdminIds(
        participantIds = cleanParticipants,
        adminIds = currentAdminIds,
        createdBy = createdBy,
        ownerId = ownerId,
    )
    val remainingAdminIds = effectiveAdminIds.filterNot { it == cleanActor }
    val remainingSet = remainingParticipantIds.toSet()

    val nextOwnerId: String
    val shouldUpdateOwnerId: Boolean
    val shouldUpdateAdminIds: Boolean
    val nextAdminIds: List<String>
    val promotedAdminUid: String?

    when (actorRole) {
        CommunityMemberRole.MEMBER -> {
            nextOwnerId = effectiveOwnerId
            shouldUpdateOwnerId = false
            shouldUpdateAdminIds = false
            nextAdminIds = effectiveAdminIds
            promotedAdminUid = null
        }

        CommunityMemberRole.ADMIN -> {
            nextOwnerId = effectiveOwnerId
            shouldUpdateOwnerId = false
            shouldUpdateAdminIds = true
            nextAdminIds = if (effectiveOwnerId.isNotEmpty() && effectiveOwnerId !in remainingAdminIds) {
                listOf(effectiveOwnerId) + remainingAdminIds
            } else {
                remainingAdminIds
            }
            promotedAdminUid = null
        }

        CommunityMemberRole.CREATOR -> {
            val cleanRequested = requestedSuccessorUid?.trim().orEmpty()
            val chosenSuccessor = if (cleanRequested.isNotEmpty()) {
                if (!isValidChatUserUid(cleanRequested) || cleanRequested == cleanActor || cleanRequested !in remainingSet) {
                    return Result.failure(
                        IllegalArgumentException(chatStrings.errorInvalidCreatorSuccessor),
                    )
                }
                cleanRequested
            } else {
                resolveDefaultCreatorSuccessor(
                    creatorUid = cleanActor,
                    remainingParticipantIds = remainingParticipantIds,
                    currentAdminIds = effectiveAdminIds,
                ) ?: return Result.failure(
                    IllegalStateException(chatStrings.errorNoValidCreatorSuccessor),
                )
            }

            val wasAlreadyAdmin = chosenSuccessor in remainingAdminIds
            nextOwnerId = chosenSuccessor
            shouldUpdateOwnerId = true
            shouldUpdateAdminIds = true
            nextAdminIds = if (wasAlreadyAdmin) {
                remainingAdminIds
            } else {
                remainingAdminIds + chosenSuccessor
            }
            promotedAdminUid = if (wasAlreadyAdmin) null else chosenSuccessor
        }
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
                nextStatusOrMembers = formatCommunityMemberCountLabel(remainingParticipantIds.size, AppLanguage.ID),
                nextOwnerId = nextOwnerId,
                shouldUpdateOwnerId = shouldUpdateOwnerId,
                shouldUpdateAdminIds = shouldUpdateAdminIds,
            ),
            promotedAdminUid = promotedAdminUid,
        ),
    )
}

/**
 * Mengembalikan `true` jika nilai timestamp `historyVisibleFromByUser[uid]` merepresentasikan
 * batas cutoff aktif (mode OFF — lebih besar dari sentinel `Timestamp(0, 0)`).
 */
fun hasActiveHistoryCutoff(
    historyVisibleFromSeconds: Long,
    historyVisibleFromNanoseconds: Int = 0,
): Boolean {
    return historyVisibleFromSeconds > HISTORY_FULL_RESET_SENTINEL_SECONDS ||
        (historyVisibleFromSeconds == HISTORY_FULL_RESET_SENTINEL_SECONDS && historyVisibleFromNanoseconds > 0)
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
 * Menyaring daftar pesan ruang chat untuk DM, Komunitas aktif (termasuk pasca *re-add* ON/OFF),
 * maupun Komunitas berstatus arsip mantan anggota:
 * - DM (`!isGroup`): delegasikan ke [filterMessagesAfterSelfDelete].
 * - Komunitas arsip (`isGroup && isArchivedMember`): jika `myRemovedAtMillis <= 0L` kembalikan
 *   kosong; selain itu pertahankan pesan dengan `createdAtMillis <= myRemovedAtMillis`, dan
 *   bila `myHistoryVisibleFromMillis > 0L` wajib `>= myHistoryVisibleFromMillis`, atau bila
 *   `!hasHistoryFullReset && myDeletedAtMillis in 1 until myRemovedAtMillis` wajib `> myDeletedAtMillis`.
 * - Komunitas aktif (`isGroup && !isArchivedMember`):
 *   - `myHistoryVisibleFromMillis > 0L` (OFF): hanya `createdAtMillis >= myHistoryVisibleFromMillis`.
 *   - `hasHistoryFullReset` (ON dengan sentinel `Timestamp(0, 0)`): tampilkan seluruh pesan.
 *   - `myDeletedAtMillis > 0L` (legacy *re-add* tanpa sentinel): hanya `createdAtMillis > myDeletedAtMillis`.
 *   - Selain itu tampilkan seluruh pesan.
 */
fun filterMessagesForRoom(
    messages: List<ChatMessageUiModel>,
    isGroup: Boolean,
    isArchivedMember: Boolean,
    myRemovedAtMillis: Long,
    myDeletedAtMillis: Long,
    myHistoryVisibleFromMillis: Long = 0L,
    hasHistoryFullReset: Boolean = false,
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
        val hasCutoff = myHistoryVisibleFromMillis > 0L
        val hasPriorDeleteBeforeRemoval =
            !hasHistoryFullReset && myDeletedAtMillis > 0L && myDeletedAtMillis < myRemovedAtMillis
        return messages.filter { msg ->
            msg.createdAtMillis <= myRemovedAtMillis &&
                if (hasCutoff) {
                    msg.createdAtMillis >= myHistoryVisibleFromMillis
                } else {
                    !hasPriorDeleteBeforeRemoval || msg.createdAtMillis > myDeletedAtMillis
                }
        }
    }
    return when {
        myHistoryVisibleFromMillis > 0L ->
            messages.filter { it.createdAtMillis >= myHistoryVisibleFromMillis }
        hasHistoryFullReset ->
            messages
        myDeletedAtMillis > 0L ->
            messages.filter { it.createdAtMillis > myDeletedAtMillis }
        else ->
            messages
    }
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

/** Memformat label jumlah anggota komunitas sesuai [language] (default kanonis ID). */
fun formatCommunityMemberCountLabel(
    memberCount: Int,
    language: AppLanguage = AppLanguage.ID,
): String {
    return AppStringsProvider.get(language).chat.memberCountLabel(memberCount)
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
