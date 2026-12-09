package com.example.olahragakuy.pages.posts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupManagementLogicTest {

    // -------------------------------------------------------------------------
    // 1. Resolusi Admin & Fallback Komunitas Legacy
    // -------------------------------------------------------------------------

    @Test
    fun resolveEffectiveGroupAdminIdsReturnsExplicitValidAdminsInOrderAndIgnoresNonParticipants() {
        val participants = listOf("uid_alice", "uid_budi", "uid_citra", "uid_budi", "me")
        val explicitAdmins = listOf("uid_ghost", "uid_citra", "uid_alice", "uid_citra", "invalid uid")

        val resolved = resolveEffectiveGroupAdminIds(
            participantIds = participants,
            adminIds = explicitAdmins,
            createdBy = "uid_budi",
            ownerId = "uid_citra",
        )

        assertEquals(listOf("uid_citra", "uid_alice"), resolved)
        assertTrue(isUserGroupAdmin("uid_citra", participants, explicitAdmins, "uid_budi", ownerId = "uid_citra"))
        assertTrue(isUserGroupAdmin("uid_alice", participants, explicitAdmins, "uid_budi", ownerId = "uid_citra"))
        assertFalse(isUserGroupAdmin("uid_budi", participants, explicitAdmins, "uid_budi", ownerId = "uid_citra"))
        assertFalse(isUserGroupAdmin("uid_ghost", participants, explicitAdmins, "uid_budi", ownerId = "uid_citra"))
    }

    @Test
    fun resolveEffectiveGroupAdminIdsFallsBackToCreatedByWhenAdminIdsEmptyOrStale() {
        val participants = listOf("uid_alice", "uid_budi", "uid_citra")

        val fromEmptyAdmins = resolveEffectiveGroupAdminIds(
            participantIds = participants,
            adminIds = emptyList(),
            createdBy = "uid_budi",
        )
        assertEquals(listOf("uid_budi"), fromEmptyAdmins)
        assertTrue(isUserGroupAdmin("uid_budi", participants, emptyList(), "uid_budi"))
        assertFalse(isUserGroupAdmin("uid_alice", participants, emptyList(), "uid_budi"))

        val fromStaleAdmins = resolveEffectiveGroupAdminIds(
            participantIds = participants,
            adminIds = listOf("uid_ex_member"),
            createdBy = "uid_citra",
        )
        assertEquals(listOf("uid_citra"), fromStaleAdmins)
    }

    @Test
    fun resolveEffectiveGroupAdminIdsFallsBackToFirstParticipantForLegacyPrePhase2Group() {
        val participants = listOf("me", "uid_founder", "uid_member_a", "uid_member_b")

        val resolved = resolveEffectiveGroupAdminIds(
            participantIds = participants,
            adminIds = emptyList(),
            createdBy = "",
        )

        assertEquals(listOf("uid_founder"), resolved)
        assertTrue(isUserGroupAdmin("uid_founder", participants, emptyList(), ""))
        assertFalse(isUserGroupAdmin("uid_member_a", participants, emptyList(), ""))
        assertFalse(isUserGroupAdmin("me", participants, emptyList(), ""))
    }

    @Test
    fun resolveEffectiveGroupAdminIdsReturnsEmptyWhenNoValidParticipants() {
        val resolved = resolveEffectiveGroupAdminIds(
            participantIds = listOf("", "me", "group_abc"),
            adminIds = listOf("uid_admin"),
            createdBy = "uid_admin",
        )
        assertTrue(resolved.isEmpty())
        assertFalse(isUserGroupAdmin("uid_admin", listOf("me"), listOf("uid_admin"), "uid_admin"))
    }

    // -------------------------------------------------------------------------
    // 2. Validasi Rename, Foto, dan Filter Kontak
    // -------------------------------------------------------------------------

    @Test
    fun validateCommunityRenameEnforcesNonBlankAndMaxLength100() {
        assertNotNull(validateCommunityRename(""))
        assertNotNull(validateCommunityRename("    "))
        assertNull(validateCommunityRename("Lari Pagi Medan"))
        assertNull(validateCommunityRename("A".repeat(COMMUNITY_NAME_MAX_LENGTH)))
        assertNotNull(validateCommunityRename("A".repeat(COMMUNITY_NAME_MAX_LENGTH + 1)))
        assertNull(validateCommunityRename("  " + "B".repeat(COMMUNITY_NAME_MAX_LENGTH) + "  "))
    }

    @Test
    fun validateCommunityPhotoUrlEnforcesMaxLength1000() {
        assertTrue(validateCommunityPhotoUrl(""))
        assertTrue(validateCommunityPhotoUrl("https://res.cloudinary.com/demo/image/upload/v1/group.jpg"))
        assertTrue(validateCommunityPhotoUrl("a".repeat(GROUP_PHOTO_URL_MAX_LENGTH)))
        assertFalse(validateCommunityPhotoUrl("a".repeat(GROUP_PHOTO_URL_MAX_LENGTH + 1)))
    }

    @Test
    fun filterAddableCommunityContactsExcludesExistingInvalidAndDuplicateContacts() {
        val allContacts = listOf(
            FollowingFriend(uid = "uid_alice", displayName = "Alice"),
            FollowingFriend(uid = "uid_dina", displayName = "Dina"),
            FollowingFriend(uid = "uid_dina", displayName = "Dina Duplikat"),
            FollowingFriend(uid = "me", displayName = "Placeholder"),
            FollowingFriend(uid = "uid_evan", displayName = "Evan"),
        )

        val addable = filterAddableCommunityContacts(
            allContacts = allContacts,
            currentParticipantIds = listOf("uid_alice", "uid_budi"),
        )

        assertEquals(listOf("uid_dina", "uid_evan"), addable.map { it.uid })
    }

    // -------------------------------------------------------------------------
    // 3. Perencana Tambah Anggota (planAddCommunityMembers)
    // -------------------------------------------------------------------------

    @Test
    fun planAddCommunityMembersSucceedsForAdminDeduplicatesAndUpdatesCount() {
        val result = planAddCommunityMembers(
            actorUid = "uid_admin",
            currentParticipantIds = listOf("uid_admin", "uid_budi"),
            currentParticipantNames = listOf("Admin", "Budi"),
            currentAdminIds = listOf("uid_admin"),
            createdBy = "uid_admin",
            membersToAdd = listOf(
                FollowingFriend(uid = "uid_budi", displayName = "Budi"),
                FollowingFriend(uid = "uid_citra", displayName = "Citra"),
                FollowingFriend(uid = "uid_dina", displayName = "Dina"),
                FollowingFriend(uid = "uid_citra", displayName = "Citra Duplikat"),
            ),
        )

        assertTrue(result.isSuccess)
        val plan = result.getOrThrow()
        assertEquals(listOf("uid_admin", "uid_budi", "uid_citra", "uid_dina"), plan.nextParticipantIds)
        assertEquals(listOf("Admin", "Budi", "Citra", "Dina"), plan.nextParticipantNames)
        assertEquals(listOf("uid_admin"), plan.nextAdminIds)
        assertEquals("4 anggota", plan.nextStatusOrMembers)
    }

    @Test
    fun planAddCommunityMembersRejectsNonAdmin() {
        val result = planAddCommunityMembers(
            actorUid = "uid_budi",
            currentParticipantIds = listOf("uid_admin", "uid_budi"),
            currentParticipantNames = listOf("Admin", "Budi"),
            currentAdminIds = listOf("uid_admin"),
            createdBy = "uid_admin",
            membersToAdd = listOf(FollowingFriend(uid = "uid_citra", displayName = "Citra")),
        )

        assertTrue(result.isFailure)
    }

    @Test
    fun planAddCommunityMembersRejectsExceedingMaxMembers() {
        val existingIds = (1..GROUP_MAX_MEMBERS).map { "uid_member_$it" }
        val existingNames = (1..GROUP_MAX_MEMBERS).map { "Member $it" }

        val result = planAddCommunityMembers(
            actorUid = "uid_member_1",
            currentParticipantIds = existingIds,
            currentParticipantNames = existingNames,
            currentAdminIds = listOf("uid_member_1"),
            createdBy = "uid_member_1",
            membersToAdd = listOf(FollowingFriend(uid = "uid_overflow", displayName = "Overflow")),
        )

        assertTrue(result.isFailure)
    }

    // -------------------------------------------------------------------------
    // 4. Perencana Kick Anggota (planKickCommunityMember)
    // -------------------------------------------------------------------------

    @Test
    fun planKickCommunityMemberSucceedsForAdminAndRemovesTargetFromParticipantsAndAdmins() {
        val result = planKickCommunityMember(
            actorUid = "uid_admin",
            targetUid = "uid_budi",
            currentParticipantIds = listOf("uid_admin", "uid_budi", "uid_citra"),
            currentParticipantNames = listOf("Admin", "Budi", "Citra"),
            currentAdminIds = listOf("uid_admin", "uid_budi"),
            createdBy = "uid_admin",
        )

        assertTrue(result.isSuccess)
        val plan = result.getOrThrow()
        assertEquals(listOf("uid_admin", "uid_citra"), plan.nextParticipantIds)
        assertEquals(listOf("Admin", "Citra"), plan.nextParticipantNames)
        assertEquals(listOf("uid_admin"), plan.nextAdminIds)
        assertEquals("2 anggota", plan.nextStatusOrMembers)
    }

    @Test
    fun planKickCommunityMemberRejectsNonAdminSelfKickAndNonMemberTarget() {
        val participants = listOf("uid_admin", "uid_budi", "uid_citra")
        val names = listOf("Admin", "Budi", "Citra")
        val admins = listOf("uid_admin")

        val nonAdminResult = planKickCommunityMember(
            actorUid = "uid_budi",
            targetUid = "uid_citra",
            currentParticipantIds = participants,
            currentParticipantNames = names,
            currentAdminIds = admins,
            createdBy = "uid_admin",
        )
        assertTrue(nonAdminResult.isFailure)

        val selfKickResult = planKickCommunityMember(
            actorUid = "uid_admin",
            targetUid = "uid_admin",
            currentParticipantIds = participants,
            currentParticipantNames = names,
            currentAdminIds = admins,
            createdBy = "uid_admin",
        )
        assertTrue(selfKickResult.isFailure)

        val nonMemberResult = planKickCommunityMember(
            actorUid = "uid_admin",
            targetUid = "uid_stranger",
            currentParticipantIds = participants,
            currentParticipantNames = names,
            currentAdminIds = admins,
            createdBy = "uid_admin",
        )
        assertTrue(nonMemberResult.isFailure)
    }

    @Test
    fun planKickCommunityMemberHandlesMismatchedLegacyNamesWithoutCrash() {
        val result = planKickCommunityMember(
            actorUid = "uid_admin",
            targetUid = "uid_budi",
            currentParticipantIds = listOf("uid_admin", "uid_budi", "uid_citra"),
            currentParticipantNames = listOf("Admin", "Nama Legacy"),
            currentAdminIds = emptyList(),
            createdBy = "",
        )

        assertTrue(result.isSuccess)
        val plan = result.getOrThrow()
        assertEquals(listOf("uid_admin", "uid_citra"), plan.nextParticipantIds)
        assertEquals(listOf("uid_admin"), plan.nextAdminIds)
        assertEquals("2 anggota", plan.nextStatusOrMembers)
    }

    // -------------------------------------------------------------------------
    // 5. Perencana Keluar dari Komunitas (planExitCommunity)
    // -------------------------------------------------------------------------

    @Test
    fun planExitCommunityForRegularMemberKeepsExistingAdminsIntact() {
        val result = planExitCommunity(
            actorUid = "uid_budi",
            currentParticipantIds = listOf("uid_admin", "uid_budi", "uid_citra"),
            currentParticipantNames = listOf("Admin", "Budi", "Citra"),
            currentAdminIds = listOf("uid_admin"),
            createdBy = "uid_admin",
        )

        assertTrue(result.isSuccess)
        val exitPlan = result.getOrThrow() as GroupExitPlan.UpdateRemaining
        assertNull(exitPlan.promotedAdminUid)
        assertEquals(listOf("uid_admin", "uid_citra"), exitPlan.mutation.nextParticipantIds)
        assertEquals(listOf("Admin", "Citra"), exitPlan.mutation.nextParticipantNames)
        assertEquals(listOf("uid_admin"), exitPlan.mutation.nextAdminIds)
        assertEquals("2 anggota", exitPlan.mutation.nextStatusOrMembers)
    }

    @Test
    fun planExitCommunityForOneOfTwoAdminsKeepsRemainingAdminWithoutPromotion() {
        val result = planExitCommunity(
            actorUid = "uid_admin_1",
            currentParticipantIds = listOf("uid_admin_1", "uid_budi", "uid_admin_2"),
            currentParticipantNames = listOf("Admin Satu", "Budi", "Admin Dua"),
            currentAdminIds = listOf("uid_admin_1", "uid_admin_2"),
            createdBy = "uid_admin_1",
        )

        assertTrue(result.isSuccess)
        val exitPlan = result.getOrThrow() as GroupExitPlan.UpdateRemaining
        assertNull(exitPlan.promotedAdminUid)
        assertEquals(listOf("uid_budi", "uid_admin_2"), exitPlan.mutation.nextParticipantIds)
        assertEquals(listOf("uid_admin_2"), exitPlan.mutation.nextAdminIds)
        assertEquals("2 anggota", exitPlan.mutation.nextStatusOrMembers)
    }

    @Test
    fun planExitCommunityForLastAdminPromotesFirstRemainingParticipantDeterministically() {
        val result = planExitCommunity(
            actorUid = "uid_admin",
            currentParticipantIds = listOf("uid_admin", "uid_zara", "uid_andi"),
            currentParticipantNames = listOf("Admin", "Zara", "Andi"),
            currentAdminIds = listOf("uid_admin"),
            createdBy = "uid_admin",
        )

        assertTrue(result.isSuccess)
        val exitPlan = result.getOrThrow() as GroupExitPlan.UpdateRemaining
        assertEquals("uid_zara", exitPlan.promotedAdminUid)
        assertEquals(listOf("uid_zara", "uid_andi"), exitPlan.mutation.nextParticipantIds)
        assertEquals(listOf("Zara", "Andi"), exitPlan.mutation.nextParticipantNames)
        assertEquals(listOf("uid_zara"), exitPlan.mutation.nextAdminIds)
        assertEquals("2 anggota", exitPlan.mutation.nextStatusOrMembers)
    }

    @Test
    fun planExitCommunityForLastRemainingMemberReturnsDeleteGroup() {
        val result = planExitCommunity(
            actorUid = "uid_solo",
            currentParticipantIds = listOf("uid_solo"),
            currentParticipantNames = listOf("Solo"),
            currentAdminIds = listOf("uid_solo"),
            createdBy = "uid_solo",
        )

        assertTrue(result.isSuccess)
        assertEquals(GroupExitPlan.DeleteGroup, result.getOrThrow())
    }

    @Test
    fun planExitCommunityRejectsNonParticipant() {
        val result = planExitCommunity(
            actorUid = "uid_outsider",
            currentParticipantIds = listOf("uid_admin", "uid_budi"),
            currentParticipantNames = listOf("Admin", "Budi"),
            currentAdminIds = listOf("uid_admin"),
            createdBy = "uid_admin",
        )

        assertTrue(result.isFailure)
    }

    // -------------------------------------------------------------------------
    // 6. Visibilitas Hapus Riwayat DM untuk Diri Sendiri & Pesan Pasca-Hapus
    // -------------------------------------------------------------------------

    @Test
    fun directRoomVisibilityAndMessageFilterBehaveCorrectlyBeforeAtAndAfterSelfDelete() {
        val sampleMessages = listOf(
            ChatMessageUiModel(
                id = "m1",
                senderId = "uid_other",
                senderName = "Teman",
                text = "Pesan lama 1",
                timeText = "09:00",
                isFromMe = false,
                createdAtMillis = 1_000L,
            ),
            ChatMessageUiModel(
                id = "m2",
                senderId = "uid_me",
                senderName = "Anda",
                text = "Pesan tepat saat hapus",
                timeText = "09:05",
                isFromMe = true,
                createdAtMillis = 2_000L,
            ),
            ChatMessageUiModel(
                id = "m3",
                senderId = "uid_other",
                senderName = "Teman",
                text = "Pesan baru setelah hapus",
                timeText = "09:10",
                isFromMe = false,
                createdAtMillis = 3_000L,
            ),
        )

        // Sebelum pernah dihapus (myDeletedAtMillis == 0L) -> tampil semua
        assertTrue(isDirectRoomVisibleAfterSelfDelete(isGroup = false, updatedAtMillis = 2_000L, myDeletedAtMillis = 0L))
        assertEquals(
            listOf("m1", "m2", "m3"),
            filterMessagesAfterSelfDelete(sampleMessages, isGroup = false, myDeletedAtMillis = 0L).map { it.id },
        )

        // Tepat setelah dihapus (updatedAtMillis <= myDeletedAtMillis) -> sembunyi di inbox, pesan <= deletedAt tersaring
        assertFalse(isDirectRoomVisibleAfterSelfDelete(isGroup = false, updatedAtMillis = 2_000L, myDeletedAtMillis = 2_000L))
        assertFalse(isDirectRoomVisibleAfterSelfDelete(isGroup = false, updatedAtMillis = 1_500L, myDeletedAtMillis = 2_000L))
        assertTrue(
            filterMessagesAfterSelfDelete(
                messages = sampleMessages.take(2),
                isGroup = false,
                myDeletedAtMillis = 2_000L,
            ).isEmpty(),
        )

        // Menerima/mengirim pesan baru (updatedAtMillis > myDeletedAtMillis) -> muncul lagi & hanya pesan setelah deletedAt
        assertTrue(isDirectRoomVisibleAfterSelfDelete(isGroup = false, updatedAtMillis = 3_000L, myDeletedAtMillis = 2_000L))
        assertEquals(
            listOf("m3"),
            filterMessagesAfterSelfDelete(sampleMessages, isGroup = false, myDeletedAtMillis = 2_000L).map { it.id },
        )

        // Komunitas (isGroup == true) tidak pernah terpengaruh myDeletedAtMillis
        assertTrue(isDirectRoomVisibleAfterSelfDelete(isGroup = true, updatedAtMillis = 1_000L, myDeletedAtMillis = 5_000L))
        assertEquals(
            listOf("m1", "m2", "m3"),
            filterMessagesAfterSelfDelete(sampleMessages, isGroup = true, myDeletedAtMillis = 5_000L).map { it.id },
        )
    }

    // -------------------------------------------------------------------------
    // 7. Fase 2.5 — addedParticipantIds, Mode Arsip Read-Only, & Multi-Select
    // -------------------------------------------------------------------------

    @Test
    fun planAddCommunityMembersPopulatesAddedParticipantIdsWithOnlyNewlyAddedValidUids() {
        val result = planAddCommunityMembers(
            actorUid = "uid_admin",
            currentParticipantIds = listOf("uid_admin", "uid_budi"),
            currentParticipantNames = listOf("Admin", "Budi"),
            currentAdminIds = listOf("uid_admin"),
            createdBy = "uid_admin",
            membersToAdd = listOf(
                FollowingFriend(uid = "uid_budi", displayName = "Budi Sudah Ada"),
                FollowingFriend(uid = "me", displayName = "Placeholder"),
                FollowingFriend(uid = " uid_citra ", displayName = "Citra"),
                FollowingFriend(uid = "uid_dina", displayName = "Dina"),
                FollowingFriend(uid = "uid_citra", displayName = "Citra Duplikat"),
            ),
        )

        assertTrue(result.isSuccess)
        val plan = result.getOrThrow()
        assertEquals(listOf("uid_citra", "uid_dina"), plan.addedParticipantIds)
        assertEquals(listOf("uid_admin", "uid_budi", "uid_citra", "uid_dina"), plan.nextParticipantIds)
    }

    @Test
    fun communityAndInboxVisibilityHandleActiveArchivedSelfDeletedAndReAddedStates() {
        // Anggota aktif selalu terlihat, termasuk pasca re-add walau pernah punya myDeletedAtMillis > 0L
        assertTrue(isCommunityVisibleInInbox(isActiveMember = true, myRemovedAtMillis = 0L, myDeletedAtMillis = 0L))
        assertTrue(isCommunityVisibleInInbox(isActiveMember = true, myRemovedAtMillis = 0L, myDeletedAtMillis = 5_000L))
        assertTrue(
            isChatRoomVisibleInInbox(
                isGroup = true,
                isActiveMember = true,
                updatedAtMillis = 2_000L,
                myRemovedAtMillis = 0L,
                myDeletedAtMillis = 5_000L,
            ),
        )

        // Bukan anggota aktif & tanpa removedAt -> tidak tampil
        assertFalse(isCommunityVisibleInInbox(isActiveMember = false, myRemovedAtMillis = 0L, myDeletedAtMillis = 0L))

        // Mantan anggota sebelum hapus -> tampil sebagai arsip read-only
        assertTrue(isCommunityVisibleInInbox(isActiveMember = false, myRemovedAtMillis = 3_000L, myDeletedAtMillis = 0L))
        assertTrue(
            isChatRoomVisibleInInbox(
                isGroup = true,
                isActiveMember = false,
                updatedAtMillis = 9_999L,
                myRemovedAtMillis = 3_000L,
                myDeletedAtMillis = 0L,
            ),
        )

        // Mantan anggota yang pernah hapus di masa lalu (deletedAt < removedAt), lalu re-add & keluar lagi -> tampil lagi
        assertTrue(isCommunityVisibleInInbox(isActiveMember = false, myRemovedAtMillis = 5_000L, myDeletedAtMillis = 2_000L))

        // Mantan anggota setelah "Keluar & hapus" 1-transaksi (deletedAt == removedAt) -> tersembunyi permanen
        assertFalse(isCommunityVisibleInInbox(isActiveMember = false, myRemovedAtMillis = 3_000L, myDeletedAtMillis = 3_000L))
        assertFalse(
            isChatRoomVisibleInInbox(
                isGroup = true,
                isActiveMember = false,
                updatedAtMillis = 99_999L,
                myRemovedAtMillis = 3_000L,
                myDeletedAtMillis = 3_000L,
            ),
        )

        // Mantan anggota setelah "Hapus komunitas" pasca-keluar (deletedAt > removedAt) -> tersembunyi permanen meski updatedAt naik
        assertFalse(isCommunityVisibleInInbox(isActiveMember = false, myRemovedAtMillis = 3_000L, myDeletedAtMillis = 4_000L))
        assertFalse(
            isChatRoomVisibleInInbox(
                isGroup = true,
                isActiveMember = false,
                updatedAtMillis = 99_999L,
                myRemovedAtMillis = 3_000L,
                myDeletedAtMillis = 4_000L,
            ),
        )

        // DM lewat isChatRoomVisibleInInbox tetap mengikuti aturan self-delete DM
        assertFalse(
            isChatRoomVisibleInInbox(
                isGroup = false,
                isActiveMember = true,
                updatedAtMillis = 3_000L,
                myRemovedAtMillis = 0L,
                myDeletedAtMillis = 3_000L,
            ),
        )
        assertTrue(
            isChatRoomVisibleInInbox(
                isGroup = false,
                isActiveMember = true,
                updatedAtMillis = 4_000L,
                myRemovedAtMillis = 0L,
                myDeletedAtMillis = 3_000L,
            ),
        )
    }

    @Test
    fun filterMessagesForRoomHandlesArchivedReAddedActiveAndDirectRooms() {
        val sampleMessages = listOf(
            ChatMessageUiModel(
                id = "m1",
                senderId = "uid_a",
                senderName = "Andi",
                text = "Pesan awal",
                timeText = "08:00",
                isFromMe = false,
                createdAtMillis = 1_000L,
            ),
            ChatMessageUiModel(
                id = "m2",
                senderId = "uid_me",
                senderName = "Anda",
                text = "Pesan sebelum keluar",
                timeText = "08:05",
                isFromMe = true,
                createdAtMillis = 2_000L,
            ),
            ChatMessageUiModel(
                id = "m3",
                senderId = "uid_b",
                senderName = "Budi",
                text = "Pesan tepat saat keluar",
                timeText = "08:10",
                isFromMe = false,
                createdAtMillis = 3_000L,
            ),
            ChatMessageUiModel(
                id = "m4",
                senderId = "uid_a",
                senderName = "Andi",
                text = "Pesan setelah keluar",
                timeText = "08:15",
                isFromMe = false,
                createdAtMillis = 4_000L,
            ),
            ChatMessageUiModel(
                id = "m5",
                senderId = "uid_b",
                senderName = "Budi",
                text = "Pesan terbaru setelah re-add",
                timeText = "08:20",
                isFromMe = false,
                createdAtMillis = 5_000L,
            ),
        )

        // Mantan anggota hanya melihat pesan <= myRemovedAtMillis
        assertEquals(
            listOf("m1", "m2", "m3"),
            filterMessagesForRoom(
                messages = sampleMessages,
                isGroup = true,
                isArchivedMember = true,
                myRemovedAtMillis = 3_000L,
                myDeletedAtMillis = 0L,
            ).map { it.id },
        )

        // Mantan anggota dengan myRemovedAtMillis <= 0L tidak melihat pesan apa pun
        assertTrue(
            filterMessagesForRoom(
                messages = sampleMessages,
                isGroup = true,
                isArchivedMember = true,
                myRemovedAtMillis = 0L,
                myDeletedAtMillis = 0L,
            ).isEmpty(),
        )

        // Mantan anggota yang sebelumnya sempat hapus di 1_000L, lalu re-add & keluar lagi di 3_000L -> (1_000L, 3_000L]
        assertEquals(
            listOf("m2", "m3"),
            filterMessagesForRoom(
                messages = sampleMessages,
                isGroup = true,
                isArchivedMember = true,
                myRemovedAtMillis = 3_000L,
                myDeletedAtMillis = 1_000L,
            ).map { it.id },
        )

        // Anggota aktif hasil re-add yang dulu sempat hapus di 3_000L -> hanya pesan > 3_000L
        assertEquals(
            listOf("m4", "m5"),
            filterMessagesForRoom(
                messages = sampleMessages,
                isGroup = true,
                isArchivedMember = false,
                myRemovedAtMillis = 0L,
                myDeletedAtMillis = 3_000L,
            ).map { it.id },
        )

        // Anggota aktif normal (myDeletedAtMillis == 0L) -> seluruh pesan tampil
        assertEquals(
            listOf("m1", "m2", "m3", "m4", "m5"),
            filterMessagesForRoom(
                messages = sampleMessages,
                isGroup = true,
                isArchivedMember = false,
                myRemovedAtMillis = 0L,
                myDeletedAtMillis = 0L,
            ).map { it.id },
        )

        // DM tetap mengikuti filterMessagesAfterSelfDelete (> myDeletedAtMillis)
        assertEquals(
            listOf("m3", "m4", "m5"),
            filterMessagesForRoom(
                messages = sampleMessages,
                isGroup = false,
                isArchivedMember = false,
                myRemovedAtMillis = 0L,
                myDeletedAtMillis = 2_000L,
            ).map { it.id },
        )
    }

    @Test
    fun classifyInboxSelectionHandlesAllFourModesAndDeduplicatesRoomIds() {
        val dm1 = InboxSelectableRoomMeta(roomId = "dm_me_a", isGroup = false, isArchivedMember = false)
        val dm2 = InboxSelectableRoomMeta(roomId = "dm_me_b", isGroup = false, isArchivedMember = false)
        val archived1 = InboxSelectableRoomMeta(roomId = "group_old", isGroup = true, isArchivedMember = true)
        val active1 = InboxSelectableRoomMeta(roomId = "group_run", isGroup = true, isArchivedMember = false)
        val active2 = InboxSelectableRoomMeta(roomId = "group_gym", isGroup = true, isArchivedMember = false)

        // 1. NONE (kosong atau hanya ID blank)
        val emptySummary = classifyInboxSelection(
            listOf(InboxSelectableRoomMeta(roomId = "   ", isGroup = false, isArchivedMember = false)),
        )
        assertEquals(InboxBatchDeleteMode.NONE, emptySummary.mode)
        assertEquals(0, emptySummary.totalCount)

        // 2a. ONLY_SELF_DELETABLE — hanya DM (termasuk duplikat ID)
        val dmOnly = classifyInboxSelection(listOf(dm1, dm1.copy(roomId = " dm_me_a "), dm2))
        assertEquals(InboxBatchDeleteMode.ONLY_SELF_DELETABLE, dmOnly.mode)
        assertEquals(2, dmOnly.directCount)
        assertEquals(0, dmOnly.archivedCommunityCount)
        assertEquals(0, dmOnly.activeCommunityCount)
        assertEquals(2, dmOnly.totalCount)

        // 2b. ONLY_SELF_DELETABLE — hanya komunitas arsip
        val archivedOnly = classifyInboxSelection(listOf(archived1))
        assertEquals(InboxBatchDeleteMode.ONLY_SELF_DELETABLE, archivedOnly.mode)
        assertEquals(0, archivedOnly.directCount)
        assertEquals(1, archivedOnly.archivedCommunityCount)
        assertEquals(0, archivedOnly.activeCommunityCount)
        assertEquals(1, archivedOnly.totalCount)

        // 2c. ONLY_SELF_DELETABLE — kombinasi DM + komunitas arsip
        val dmAndArchived = classifyInboxSelection(listOf(dm1, archived1))
        assertEquals(InboxBatchDeleteMode.ONLY_SELF_DELETABLE, dmAndArchived.mode)
        assertEquals(1, dmAndArchived.directCount)
        assertEquals(1, dmAndArchived.archivedCommunityCount)
        assertEquals(0, dmAndArchived.activeCommunityCount)
        assertEquals(2, dmAndArchived.totalCount)

        // 3. ONLY_ACTIVE_COMMUNITIES — satu atau beberapa komunitas aktif
        val activeOnly = classifyInboxSelection(listOf(active1, active2, active1))
        assertEquals(InboxBatchDeleteMode.ONLY_ACTIVE_COMMUNITIES, activeOnly.mode)
        assertEquals(0, activeOnly.directCount)
        assertEquals(0, activeOnly.archivedCommunityCount)
        assertEquals(2, activeOnly.activeCommunityCount)
        assertEquals(2, activeOnly.totalCount)

        // 4. MIXED — komunitas aktif + DM dan/atau arsip
        val mixed = classifyInboxSelection(listOf(dm1, archived1, active1))
        assertEquals(InboxBatchDeleteMode.MIXED, mixed.mode)
        assertEquals(1, mixed.directCount)
        assertEquals(1, mixed.archivedCommunityCount)
        assertEquals(1, mixed.activeCommunityCount)
        assertEquals(3, mixed.totalCount)
    }

    // -------------------------------------------------------------------------
    // 8. Fase 2.6 — Hierarki 3 Tingkat (Creator > Admin > Anggota), Suksesi, & Riwayat
    // -------------------------------------------------------------------------

    @Test
    fun resolveEffectiveGroupOwnerIdRolesAndDisplayOrderFollowRulesPriority() {
        val participants = listOf("uid_member_1", "uid_admin_1", "uid_creator", "uid_member_2", "uid_admin_2")
        val admins = listOf("uid_creator", "uid_admin_1", "uid_admin_2")

        // Prioritas 1: ownerId aktif di participantIds (mengalahkan createdBy yang berbeda)
        assertEquals(
            "uid_creator",
            resolveEffectiveGroupOwnerId(
                participantIds = participants,
                ownerId = "uid_creator",
                createdBy = "uid_member_1",
                adminIds = admins,
            ),
        )

        // Prioritas 2: ownerId kosong/keluar -> fallback ke createdBy yang masih anggota aktif
        assertEquals(
            "uid_member_1",
            resolveEffectiveGroupOwnerId(
                participantIds = participants,
                ownerId = "uid_ex_owner",
                createdBy = "uid_member_1",
                adminIds = admins,
            ),
        )
        // Creator efektif (dari createdBy) selalu otomatis masuk resolveEffectiveGroupAdminIds
        val effectiveAdminsWithLegacyCreator = resolveEffectiveGroupAdminIds(
            participantIds = participants,
            adminIds = listOf("uid_admin_1", "uid_admin_2"),
            createdBy = "uid_member_1",
            ownerId = "",
        )
        assertEquals(listOf("uid_member_1", "uid_admin_1", "uid_admin_2"), effectiveAdminsWithLegacyCreator)

        // Prioritas 3: ownerId & createdBy kosong/keluar -> fallback ke adminIds[0] yang aktif
        assertEquals(
            "uid_admin_1",
            resolveEffectiveGroupOwnerId(
                participantIds = participants,
                ownerId = "",
                createdBy = "uid_ex_founder",
                adminIds = listOf("uid_ghost", "uid_admin_1", "uid_admin_2"),
            ),
        )

        // Prioritas 4: tidak ada ownerId/createdBy/adminIds valid -> fallback ke participantIds[0]
        assertEquals(
            "uid_member_1",
            resolveEffectiveGroupOwnerId(
                participantIds = listOf("me", "uid_member_1", "uid_member_2"),
                ownerId = "",
                createdBy = "",
                adminIds = emptyList(),
            ),
        )
        assertEquals("", resolveEffectiveGroupOwnerId(participantIds = emptyList()))

        // Resolusi peran 3 tingkat
        assertEquals(
            CommunityMemberRole.CREATOR,
            resolveCommunityMemberRole("uid_creator", participants, ownerId = "uid_creator", adminIds = admins),
        )
        assertEquals(
            CommunityMemberRole.ADMIN,
            resolveCommunityMemberRole("uid_admin_1", participants, ownerId = "uid_creator", adminIds = admins),
        )
        assertEquals(
            CommunityMemberRole.MEMBER,
            resolveCommunityMemberRole("uid_member_2", participants, ownerId = "uid_creator", adminIds = admins),
        )
        assertEquals(
            CommunityMemberRole.MEMBER,
            resolveCommunityMemberRole("uid_outsider", participants, ownerId = "uid_creator", adminIds = admins),
        )

        // Urutan tampilan: currentUser di paling atas -> CREATOR -> ADMIN -> MEMBER (jaga urutan relatif di dalam tier)
        val sortedForMember2 = sortCommunityMemberIdsForDisplay(
            participantIds = participants,
            currentUserId = "uid_member_2",
            ownerId = "uid_creator",
            adminIds = admins,
        )
        assertEquals(
            listOf("uid_member_2", "uid_creator", "uid_admin_1", "uid_admin_2", "uid_member_1"),
            sortedForMember2,
        )
    }

    @Test
    fun threeTierPermissionsProtectCreatorAndPeerAdminsAndPreserveOperationalFlags() {
        val participants = listOf("uid_creator", "uid_admin_a", "uid_admin_b", "uid_member_1")
        val names = listOf("Creator", "Admin A", "Admin B", "Member 1")
        val admins = listOf("uid_creator", "uid_admin_a", "uid_admin_b")

        // Hapus permanen & kelola Admin hanya untuk Creator
        assertTrue(canDeleteCommunityPermanently("uid_creator", participants, ownerId = "uid_creator", adminIds = admins))
        assertFalse(canDeleteCommunityPermanently("uid_admin_a", participants, ownerId = "uid_creator", adminIds = admins))
        assertFalse(canDeleteCommunityPermanently("uid_member_1", participants, ownerId = "uid_creator", adminIds = admins))

        assertTrue(canManageCommunityAdmins("uid_creator", participants, ownerId = "uid_creator", adminIds = admins))
        assertFalse(canManageCommunityAdmins("uid_admin_a", participants, ownerId = "uid_creator", adminIds = admins))
        assertFalse(canManageCommunityAdmins("uid_member_1", participants, ownerId = "uid_creator", adminIds = admins))

        // Matriks kick 3 tingkat
        assertFalse(canKickCommunityMember("uid_admin_a", "uid_creator", participants, ownerId = "uid_creator", adminIds = admins))
        assertFalse(canKickCommunityMember("uid_admin_a", "uid_admin_b", participants, ownerId = "uid_creator", adminIds = admins))
        assertTrue(canKickCommunityMember("uid_admin_a", "uid_member_1", participants, ownerId = "uid_creator", adminIds = admins))
        assertTrue(canKickCommunityMember("uid_creator", "uid_admin_a", participants, ownerId = "uid_creator", adminIds = admins))
        assertTrue(canKickCommunityMember("uid_creator", "uid_member_1", participants, ownerId = "uid_creator", adminIds = admins))
        assertFalse(canKickCommunityMember("uid_member_1", "uid_admin_a", participants, ownerId = "uid_creator", adminIds = admins))

        // Admin non-Creator ditolak saat kick Creator maupun sesama Admin
        val kickCreatorResult = planKickCommunityMember(
            actorUid = "uid_admin_a",
            targetUid = "uid_creator",
            currentParticipantIds = participants,
            currentParticipantNames = names,
            currentAdminIds = admins,
            createdBy = "uid_creator",
            ownerId = "uid_creator",
        )
        assertTrue(kickCreatorResult.isFailure)
        assertEquals("Creator komunitas tidak dapat dikeluarkan", kickCreatorResult.exceptionOrNull()?.message)

        val kickPeerAdminResult = planKickCommunityMember(
            actorUid = "uid_admin_a",
            targetUid = "uid_admin_b",
            currentParticipantIds = participants,
            currentParticipantNames = names,
            currentAdminIds = admins,
            createdBy = "uid_creator",
            ownerId = "uid_creator",
        )
        assertTrue(kickPeerAdminResult.isFailure)
        assertEquals("Admin tidak dapat mengeluarkan sesama Admin", kickPeerAdminResult.exceptionOrNull()?.message)

        // Creator boleh kick Admin -> target dihapus dari participantIds & adminIds
        val creatorKickAdmin = planKickCommunityMember(
            actorUid = "uid_creator",
            targetUid = "uid_admin_b",
            currentParticipantIds = participants,
            currentParticipantNames = names,
            currentAdminIds = admins,
            createdBy = "uid_creator",
            ownerId = "uid_creator",
        ).getOrThrow()
        assertEquals(listOf("uid_creator", "uid_admin_a", "uid_member_1"), creatorKickAdmin.nextParticipantIds)
        assertEquals(listOf("uid_creator", "uid_admin_a"), creatorKickAdmin.nextAdminIds)
        assertTrue(creatorKickAdmin.shouldUpdateAdminIds)
        assertFalse(creatorKickAdmin.shouldUpdateOwnerId)

        // Admin non-Creator boleh kick Anggota biasa & tambah anggota tanpa menyentuh ownerId/adminIds
        val adminKickMember = planKickCommunityMember(
            actorUid = "uid_admin_a",
            targetUid = "uid_member_1",
            currentParticipantIds = participants,
            currentParticipantNames = names,
            currentAdminIds = admins,
            createdBy = "uid_creator",
            ownerId = "uid_creator",
        ).getOrThrow()
        assertEquals(listOf("uid_creator", "uid_admin_a", "uid_admin_b"), adminKickMember.nextParticipantIds)
        assertFalse(adminKickMember.shouldUpdateAdminIds)
        assertFalse(adminKickMember.shouldUpdateOwnerId)

        val adminAddMember = planAddCommunityMembers(
            actorUid = "uid_admin_a",
            currentParticipantIds = participants,
            currentParticipantNames = names,
            currentAdminIds = admins,
            createdBy = "uid_creator",
            membersToAdd = listOf(FollowingFriend(uid = "uid_member_2", displayName = "Member 2")),
            ownerId = "uid_creator",
        ).getOrThrow()
        assertEquals(listOf("uid_member_2"), adminAddMember.addedParticipantIds)
        assertFalse(adminAddMember.shouldUpdateAdminIds)
        assertFalse(adminAddMember.shouldUpdateOwnerId)

        // Creator pada komunitas legacy (ownerId kosong) menandai backfill ownerId saat mutasi
        val legacyCreatorAdd = planAddCommunityMembers(
            actorUid = "uid_creator",
            currentParticipantIds = participants,
            currentParticipantNames = names,
            currentAdminIds = admins,
            createdBy = "uid_creator",
            membersToAdd = listOf(FollowingFriend(uid = "uid_member_2", displayName = "Member 2")),
            ownerId = "",
        ).getOrThrow()
        assertEquals("uid_creator", legacyCreatorAdd.nextOwnerId)
        assertTrue(legacyCreatorAdd.shouldUpdateOwnerId)
        assertTrue(legacyCreatorAdd.shouldUpdateAdminIds)
    }

    @Test
    fun planUpdateCommunityAdminsHandlesBatchPromoteDemoteProtectsCreatorAndRejectsNonCreator() {
        val participants = listOf("uid_creator", "uid_admin_a", "uid_admin_b", "uid_member_1", "uid_member_2")
        val currentAdmins = listOf("uid_creator", "uid_admin_a", "uid_admin_b")

        // Multiple promote (member_1, member_2) + multiple demote (admin_a, admin_b) sekaligus dalam 1 transaksi,
        // bahkan jika Creator sengaja tidak disertakan di desiredAdminIds -> Creator tetap dipertahankan!
        val plan = planUpdateCommunityAdmins(
            actorUid = "uid_creator",
            currentParticipantIds = participants,
            currentAdminIds = currentAdmins,
            desiredAdminIds = setOf("uid_member_2", "uid_member_1", "uid_outsider"),
            ownerId = "uid_creator",
            createdBy = "uid_creator",
        ).getOrThrow()

        assertEquals("uid_creator", plan.effectiveOwnerId)
        assertEquals(listOf("uid_creator", "uid_member_1", "uid_member_2"), plan.nextAdminIds)
        assertEquals(listOf("uid_member_1", "uid_member_2"), plan.promotedUids)
        assertEquals(listOf("uid_admin_a", "uid_admin_b"), plan.demotedUids)

        // Menjaga urutan admin lama yang dipertahankan sebelum admin baru
        val keepOneAdminPlan = planUpdateCommunityAdmins(
            actorUid = "uid_creator",
            currentParticipantIds = participants,
            currentAdminIds = listOf("uid_creator", "uid_admin_b", "uid_admin_a"),
            desiredAdminIds = setOf("uid_admin_a", "uid_member_1"),
            ownerId = "uid_creator",
            createdBy = "uid_creator",
        ).getOrThrow()
        assertEquals(listOf("uid_creator", "uid_admin_a", "uid_member_1"), keepOneAdminPlan.nextAdminIds)
        assertEquals(listOf("uid_member_1"), keepOneAdminPlan.promotedUids)
        assertEquals(listOf("uid_admin_b"), keepOneAdminPlan.demotedUids)

        // Non-Creator (Admin maupun Anggota) ditolak
        val adminAttempt = planUpdateCommunityAdmins(
            actorUid = "uid_admin_a",
            currentParticipantIds = participants,
            currentAdminIds = currentAdmins,
            desiredAdminIds = setOf("uid_creator", "uid_admin_a", "uid_member_1"),
            ownerId = "uid_creator",
            createdBy = "uid_creator",
        )
        assertTrue(adminAttempt.isFailure)
        assertEquals("Hanya Creator yang dapat mengelola Admin komunitas", adminAttempt.exceptionOrNull()?.message)

        val memberAttempt = planUpdateCommunityAdmins(
            actorUid = "uid_member_1",
            currentParticipantIds = participants,
            currentAdminIds = currentAdmins,
            desiredAdminIds = setOf("uid_creator", "uid_member_1"),
            ownerId = "uid_creator",
            createdBy = "uid_creator",
        )
        assertTrue(memberAttempt.isFailure)
    }

    @Test
    fun planExitCommunityHandlesCreatorSuccessionAutoAndExplicitAdminExitAndMemberExit() {
        val participants = listOf("uid_creator", "uid_member_1", "uid_admin_a", "uid_admin_b", "uid_member_2")
        val names = listOf("Creator", "Member 1", "Admin A", "Admin B", "Member 2")
        val admins = listOf("uid_creator", "uid_admin_a", "uid_admin_b")

        // 1. Creator keluar tanpa requestedSuccessorUid -> auto-pilih Admin paling lama tersisa & pertahankan Admin lain
        val autoAdminSuccession = planExitCommunity(
            actorUid = "uid_creator",
            currentParticipantIds = participants,
            currentParticipantNames = names,
            currentAdminIds = admins,
            createdBy = "uid_creator",
            ownerId = "uid_creator",
        ).getOrThrow() as GroupExitPlan.UpdateRemaining
        assertNull(autoAdminSuccession.promotedAdminUid)
        assertEquals("uid_admin_a", autoAdminSuccession.mutation.nextOwnerId)
        assertTrue(autoAdminSuccession.mutation.shouldUpdateOwnerId)
        assertTrue(autoAdminSuccession.mutation.shouldUpdateAdminIds)
        assertEquals(listOf("uid_admin_a", "uid_admin_b"), autoAdminSuccession.mutation.nextAdminIds)

        // 2. Creator keluar tanpa Admin lain -> auto-pilih Anggota paling lama tersisa & promosikan ke adminIds
        val autoMemberSuccession = planExitCommunity(
            actorUid = "uid_creator",
            currentParticipantIds = listOf("uid_creator", "uid_member_1", "uid_member_2"),
            currentParticipantNames = listOf("Creator", "Member 1", "Member 2"),
            currentAdminIds = listOf("uid_creator"),
            createdBy = "uid_creator",
            ownerId = "uid_creator",
        ).getOrThrow() as GroupExitPlan.UpdateRemaining
        assertEquals("uid_member_1", autoMemberSuccession.promotedAdminUid)
        assertEquals("uid_member_1", autoMemberSuccession.mutation.nextOwnerId)
        assertTrue(autoMemberSuccession.mutation.shouldUpdateOwnerId)
        assertTrue(autoMemberSuccession.mutation.shouldUpdateAdminIds)
        assertEquals(listOf("uid_member_1"), autoMemberSuccession.mutation.nextAdminIds)

        // 3. Creator keluar dengan requestedSuccessorUid eksplisit dari Admin kedua
        val explicitAdminSuccession = planExitCommunity(
            actorUid = "uid_creator",
            currentParticipantIds = participants,
            currentParticipantNames = names,
            currentAdminIds = admins,
            createdBy = "uid_creator",
            ownerId = "uid_creator",
            requestedSuccessorUid = "uid_admin_b",
        ).getOrThrow() as GroupExitPlan.UpdateRemaining
        assertNull(explicitAdminSuccession.promotedAdminUid)
        assertEquals("uid_admin_b", explicitAdminSuccession.mutation.nextOwnerId)
        assertTrue(explicitAdminSuccession.mutation.shouldUpdateOwnerId)
        assertTrue(explicitAdminSuccession.mutation.shouldUpdateAdminIds)
        assertEquals(listOf("uid_admin_a", "uid_admin_b"), explicitAdminSuccession.mutation.nextAdminIds)

        // 4. Creator keluar dengan requestedSuccessorUid eksplisit dari Anggota biasa -> dipromosikan & Admin lama tetap utuh
        val explicitMemberSuccession = planExitCommunity(
            actorUid = "uid_creator",
            currentParticipantIds = participants,
            currentParticipantNames = names,
            currentAdminIds = admins,
            createdBy = "uid_creator",
            ownerId = "uid_creator",
            requestedSuccessorUid = "uid_member_2",
        ).getOrThrow() as GroupExitPlan.UpdateRemaining
        assertEquals("uid_member_2", explicitMemberSuccession.promotedAdminUid)
        assertEquals("uid_member_2", explicitMemberSuccession.mutation.nextOwnerId)
        assertTrue(explicitMemberSuccession.mutation.shouldUpdateOwnerId)
        assertTrue(explicitMemberSuccession.mutation.shouldUpdateAdminIds)
        assertEquals(listOf("uid_admin_a", "uid_admin_b", "uid_member_2"), explicitMemberSuccession.mutation.nextAdminIds)

        // 5. Creator keluar dengan kandidat tidak valid (bukan anggota / diri sendiri) -> gagal
        assertTrue(
            planExitCommunity(
                actorUid = "uid_creator",
                currentParticipantIds = participants,
                currentParticipantNames = names,
                currentAdminIds = admins,
                createdBy = "uid_creator",
                ownerId = "uid_creator",
                requestedSuccessorUid = "uid_outsider",
            ).isFailure,
        )
        assertTrue(
            planExitCommunity(
                actorUid = "uid_creator",
                currentParticipantIds = participants,
                currentParticipantNames = names,
                currentAdminIds = admins,
                createdBy = "uid_creator",
                ownerId = "uid_creator",
                requestedSuccessorUid = "uid_creator",
            ).isFailure,
        )

        // 6. Admin non-Creator keluar -> shouldUpdateOwnerId = false, shouldUpdateAdminIds = true, Creator tetap di adminIds
        val nonCreatorAdminExit = planExitCommunity(
            actorUid = "uid_admin_a",
            currentParticipantIds = participants,
            currentParticipantNames = names,
            currentAdminIds = admins,
            createdBy = "uid_creator",
            ownerId = "uid_creator",
        ).getOrThrow() as GroupExitPlan.UpdateRemaining
        assertNull(nonCreatorAdminExit.promotedAdminUid)
        assertEquals("uid_creator", nonCreatorAdminExit.mutation.nextOwnerId)
        assertFalse(nonCreatorAdminExit.mutation.shouldUpdateOwnerId)
        assertTrue(nonCreatorAdminExit.mutation.shouldUpdateAdminIds)
        assertEquals(listOf("uid_creator", "uid_admin_b"), nonCreatorAdminExit.mutation.nextAdminIds)

        // 7. Anggota biasa keluar -> shouldUpdateOwnerId = false, shouldUpdateAdminIds = false
        val regularMemberExit = planExitCommunity(
            actorUid = "uid_member_1",
            currentParticipantIds = participants,
            currentParticipantNames = names,
            currentAdminIds = admins,
            createdBy = "uid_creator",
            ownerId = "uid_creator",
        ).getOrThrow() as GroupExitPlan.UpdateRemaining
        assertNull(regularMemberExit.promotedAdminUid)
        assertEquals("uid_creator", regularMemberExit.mutation.nextOwnerId)
        assertFalse(regularMemberExit.mutation.shouldUpdateOwnerId)
        assertFalse(regularMemberExit.mutation.shouldUpdateAdminIds)
        assertEquals(admins, regularMemberExit.mutation.nextAdminIds)
    }

    @Test
    fun filterMessagesForRoomAndHistoryCutoffSupportReAddOnSentinelAndOffCutoff() {
        // Helper hasActiveHistoryCutoff
        assertFalse(hasActiveHistoryCutoff(HISTORY_FULL_RESET_SENTINEL_SECONDS, 0))
        assertFalse(hasActiveHistoryCutoff(-1L, 0))
        assertTrue(hasActiveHistoryCutoff(0L, 1))
        assertTrue(hasActiveHistoryCutoff(1_700_000_000L, 0))

        val sampleMessages = listOf(
            ChatMessageUiModel("m1", "uid_a", "Andi", "Pesan 1", "08:00", false, createdAtMillis = 1_000L),
            ChatMessageUiModel("m2", "uid_b", "Budi", "Pesan 2", "08:05", false, createdAtMillis = 2_000L),
            ChatMessageUiModel("m3", "uid_a", "Andi", "Pesan 3", "08:10", false, createdAtMillis = 3_000L),
            ChatMessageUiModel("m4", "uid_b", "Budi", "Pesan 4", "08:15", false, createdAtMillis = 4_000L),
            ChatMessageUiModel("m5", "uid_a", "Andi", "Pesan 5", "08:20", false, createdAtMillis = 5_000L),
        )

        // 1. Re-add ON (hasHistoryFullReset = true) meski myDeletedAtMillis > 0L -> seluruh riwayat lama terbuka kembali
        assertEquals(
            listOf("m1", "m2", "m3", "m4", "m5"),
            filterMessagesForRoom(
                messages = sampleMessages,
                isGroup = true,
                isArchivedMember = false,
                myRemovedAtMillis = 0L,
                myDeletedAtMillis = 3_000L,
                myHistoryVisibleFromMillis = 0L,
                hasHistoryFullReset = true,
            ).map { it.id },
        )

        // 2. Tambah baru / re-add OFF (myHistoryVisibleFromMillis > 0L) -> hanya pesan >= myHistoryVisibleFromMillis
        assertEquals(
            listOf("m3", "m4", "m5"),
            filterMessagesForRoom(
                messages = sampleMessages,
                isGroup = true,
                isArchivedMember = false,
                myRemovedAtMillis = 0L,
                myDeletedAtMillis = 0L,
                myHistoryVisibleFromMillis = 3_000L,
                hasHistoryFullReset = false,
            ).map { it.id },
        )

        // 3. Mantan anggota (isArchivedMember = true) dengan cutoff OFF -> hanya rentang [myHistoryVisibleFromMillis, myRemovedAtMillis]
        assertEquals(
            listOf("m2", "m3", "m4"),
            filterMessagesForRoom(
                messages = sampleMessages,
                isGroup = true,
                isArchivedMember = true,
                myRemovedAtMillis = 4_000L,
                myDeletedAtMillis = 0L,
                myHistoryVisibleFromMillis = 2_000L,
                hasHistoryFullReset = false,
            ).map { it.id },
        )

        // 4. Mantan anggota yang sebelumnya di-re-add ON (hasHistoryFullReset = true) lalu keluar lagi di 4_000L -> semua pesan <= 4_000L
        assertEquals(
            listOf("m1", "m2", "m3", "m4"),
            filterMessagesForRoom(
                messages = sampleMessages,
                isGroup = true,
                isArchivedMember = true,
                myRemovedAtMillis = 4_000L,
                myDeletedAtMillis = 2_000L,
                myHistoryVisibleFromMillis = 0L,
                hasHistoryFullReset = true,
            ).map { it.id },
        )
    }
}
