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
        )

        assertEquals(listOf("uid_citra", "uid_alice"), resolved)
        assertTrue(isUserGroupAdmin("uid_citra", participants, explicitAdmins, "uid_budi"))
        assertTrue(isUserGroupAdmin("uid_alice", participants, explicitAdmins, "uid_budi"))
        assertFalse(isUserGroupAdmin("uid_budi", participants, explicitAdmins, "uid_budi"))
        assertFalse(isUserGroupAdmin("uid_ghost", participants, explicitAdmins, "uid_budi"))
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
}
