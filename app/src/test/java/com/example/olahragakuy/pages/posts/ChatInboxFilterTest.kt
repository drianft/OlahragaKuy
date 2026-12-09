package com.example.olahragakuy.pages.posts

import com.example.olahragakuy.pages.profile.user.LiveAuthorProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatInboxFilterTest {

    private val currentUid = "uid_me"

    private val followedDm = ChatRoomUiModel(
        id = "dm_uid_followed_uid_me",
        name = "KenanganTerindah",
        isGroup = false,
        statusOrMembers = "Akun diikuti",
        lastMessage = "Ayok lari sore di lapangan!",
        dateLabel = "10:15",
        participantIds = listOf(currentUid, "uid_followed"),
        otherUserId = "uid_followed",
        username = "kenangan.lari",
    )

    private val requestDm = ChatRoomUiModel(
        id = "dm_uid_me_uid_stranger",
        name = "Raka Basket",
        isGroup = false,
        statusOrMembers = "Pesan langsung",
        lastMessage = "Halo, boleh gabung latihan basket?",
        dateLabel = "09:30",
        participantIds = listOf(currentUid, "uid_stranger"),
        otherUserId = "uid_stranger",
        username = "raka_basket",
    )

    private val placeholderDm = ChatRoomUiModel(
        id = "dm_uid_me_uid_placeholder",
        name = "Budi Baru",
        isGroup = false,
        statusOrMembers = "Akun diikuti",
        lastMessage = "Ketuk untuk mulai chat dengan Budi Baru",
        dateLabel = "",
        participantIds = listOf(currentUid, "uid_placeholder"),
        otherUserId = "uid_placeholder",
        username = "budi_baru",
    )

    private val blankLastMessageDm = ChatRoomUiModel(
        id = "dm_uid_blank_uid_me",
        name = "Dina Kosong",
        isGroup = false,
        statusOrMembers = "Akun diikuti",
        lastMessage = "   ",
        dateLabel = "",
        participantIds = listOf(currentUid, "uid_blank"),
        otherUserId = "uid_blank",
        username = "dina_kosong",
    )

    private val communityRoom = ChatRoomUiModel(
        id = "group_gymclub_1",
        name = "GymClub Pagi",
        isGroup = true,
        statusOrMembers = "Anda,KenanganTerindah,Raka Basket",
        lastMessage = "Besok jam 6 ya semuanya",
        dateLabel = "Kemarin",
        participantIds = listOf(currentUid, "uid_followed", "uid_stranger"),
    )

    private val allSampleRooms = listOf(
        followedDm,
        requestDm,
        placeholderDm,
        blankLastMessageDm,
        communityRoom,
    )

    @Test
    fun isPlaceholderEmptyDirectRoomDetectsPlaceholdersAndBlankLastMessagesOnlyForDirectRooms() {
        assertTrue(isPlaceholderEmptyDirectRoom(placeholderDm))
        assertTrue(isPlaceholderEmptyDirectRoom(blankLastMessageDm))
        assertFalse(isPlaceholderEmptyDirectRoom(followedDm))
        assertFalse(isPlaceholderEmptyDirectRoom(requestDm))
        assertFalse(isPlaceholderEmptyDirectRoom(communityRoom))
        assertFalse(isPlaceholderEmptyDirectRoom(communityRoom.copy(lastMessage = "")))
    }

    @Test
    fun isMessageRequestRoomMatchesOnlyRealDirectMessagesFromUnfollowedUsers() {
        val followedIds = setOf("uid_followed")

        assertTrue(isMessageRequestRoom(requestDm, currentUid, followedIds))
        assertFalse(isMessageRequestRoom(followedDm, currentUid, followedIds))
        assertFalse(isMessageRequestRoom(communityRoom, currentUid, followedIds))
        assertFalse(isMessageRequestRoom(placeholderDm, currentUid, followedIds))
        assertFalse(isMessageRequestRoom(blankLastMessageDm, currentUid, followedIds))
    }

    @Test
    fun filterInboxChatRoomsExcludesPlaceholdersAndAppliesEveryCategoryFilter() {
        val followedIds = setOf("uid_followed")
        val unreadCounts = mapOf(
            requestDm.id to 2,
            communityRoom.id to 1,
        )

        val allResult = filterInboxChatRooms(
            rooms = allSampleRooms,
            filter = ChatInboxFilter.ALL,
            query = "",
            currentUserId = currentUid,
            followedUserIds = followedIds,
            unreadCountsByRoom = unreadCounts,
        )
        assertEquals(
            listOf(followedDm.id, requestDm.id, communityRoom.id),
            allResult.map { it.id },
        )

        val unreadResult = filterInboxChatRooms(
            rooms = allSampleRooms,
            filter = ChatInboxFilter.UNREAD,
            query = "",
            currentUserId = currentUid,
            followedUserIds = followedIds,
            unreadCountsByRoom = unreadCounts,
        )
        assertEquals(
            listOf(requestDm.id, communityRoom.id),
            unreadResult.map { it.id },
        )

        val directResult = filterInboxChatRooms(
            rooms = allSampleRooms,
            filter = ChatInboxFilter.DIRECT,
            query = "",
            currentUserId = currentUid,
            followedUserIds = followedIds,
            unreadCountsByRoom = unreadCounts,
        )
        assertEquals(
            listOf(followedDm.id, requestDm.id),
            directResult.map { it.id },
        )

        val groupsResult = filterInboxChatRooms(
            rooms = allSampleRooms,
            filter = ChatInboxFilter.GROUPS,
            query = "",
            currentUserId = currentUid,
            followedUserIds = followedIds,
            unreadCountsByRoom = unreadCounts,
        )
        assertEquals(listOf(communityRoom.id), groupsResult.map { it.id })

        val requestsResult = filterInboxChatRooms(
            rooms = allSampleRooms,
            filter = ChatInboxFilter.REQUESTS,
            query = "",
            currentUserId = currentUid,
            followedUserIds = followedIds,
            unreadCountsByRoom = unreadCounts,
        )
        assertEquals(listOf(requestDm.id), requestsResult.map { it.id })
    }

    @Test
    fun filterInboxChatRoomsSearchesCaseInsensitivelyByNameHandleAndLastMessage() {
        val followedIds = setOf("uid_followed")

        val byName = filterInboxChatRooms(
            rooms = allSampleRooms,
            filter = ChatInboxFilter.ALL,
            query = "gymclub",
            currentUserId = currentUid,
            followedUserIds = followedIds,
            unreadCountsByRoom = emptyMap(),
        )
        assertEquals(listOf(communityRoom.id), byName.map { it.id })

        val byAtUsername = filterInboxChatRooms(
            rooms = allSampleRooms,
            filter = ChatInboxFilter.ALL,
            query = "@RAKA_BASKET",
            currentUserId = currentUid,
            followedUserIds = followedIds,
            unreadCountsByRoom = emptyMap(),
        )
        assertEquals(listOf(requestDm.id), byAtUsername.map { it.id })

        val byLastMessage = filterInboxChatRooms(
            rooms = allSampleRooms,
            filter = ChatInboxFilter.ALL,
            query = "LAPANGAN",
            currentUserId = currentUid,
            followedUserIds = followedIds,
            unreadCountsByRoom = emptyMap(),
        )
        assertEquals(listOf(followedDm.id), byLastMessage.map { it.id })
    }

    @Test
    fun prepareChatContactsFiltersInvalidDeduplicatesHydratesAndSortsAlphabetically() {
        val rawFriends = listOf(
            FollowingFriend(uid = "", displayName = "Kosong"),
            FollowingFriend(uid = currentUid, displayName = "Diri Sendiri"),
            FollowingFriend(uid = "me", displayName = "Placeholder Me"),
            FollowingFriend(uid = "author_raka", displayName = "Sintetis"),
            FollowingFriend(uid = "uid_zara", displayName = "Zara Lama", username = "zara_old"),
            FollowingFriend(uid = "uid_budi", displayName = "Budi Siregar", username = "budi_run"),
            FollowingFriend(uid = "uid_zara", displayName = "Zara Duplikat", username = ""),
            FollowingFriend(uid = "uid_andi", displayName = "andi pratama", username = "andi_fit"),
        )
        val liveProfiles = mapOf(
            "uid_zara" to LiveAuthorProfile(
                uid = "uid_zara",
                displayName = "Zara Live",
                username = "zara.live",
                photoUrl = "https://example.com/zara.jpg",
            ),
        )

        val prepared = prepareChatContacts(
            friends = rawFriends,
            currentUserId = currentUid,
            liveProfiles = liveProfiles,
        )

        assertEquals(listOf("uid_andi", "uid_budi", "uid_zara"), prepared.map { it.uid })
        val zara = prepared.last()
        assertEquals("Zara Live", zara.displayName)
        assertEquals("zara.live", zara.username)
        assertEquals("https://example.com/zara.jpg", zara.photoUrl)
    }

    @Test
    fun filterChatContactsMatchesDisplayNameAndUsernameWithOrWithoutAtPrefix() {
        val contacts = listOf(
            FollowingFriend(uid = "u1", displayName = "Budi Siregar", username = "budi_lari"),
            FollowingFriend(uid = "u2", displayName = "Nadia Kusuma", username = "nadia.yoga"),
        )

        assertEquals(contacts, filterChatContacts(contacts, "   "))
        assertEquals(listOf("u1"), filterChatContacts(contacts, "siregar").map { it.uid })
        assertEquals(listOf("u2"), filterChatContacts(contacts, "@NADIA.YOGA").map { it.uid })
        assertEquals(listOf("u2"), filterChatContacts(contacts, "nadia.yoga").map { it.uid })
        assertTrue(filterChatContacts(contacts, "@tidak_ada").isEmpty())
    }

    @Test
    fun canSubmitNewCommunityValidatesNameBoundsAndMemberPresence() {
        val oneMember = setOf("uid_1")

        assertFalse(canSubmitNewCommunity("", oneMember))
        assertFalse(canSubmitNewCommunity("    ", oneMember))
        assertFalse(canSubmitNewCommunity("a".repeat(COMMUNITY_NAME_MAX_LENGTH + 1), oneMember))
        assertFalse(canSubmitNewCommunity("Komunitas Lari", emptySet()))
        assertFalse(canSubmitNewCommunity("Komunitas Lari", setOf("", "   ")))

        assertTrue(canSubmitNewCommunity("A", oneMember))
        assertTrue(canSubmitNewCommunity("  Komunitas Lari Pagi  ", oneMember))
        assertTrue(canSubmitNewCommunity("a".repeat(COMMUNITY_NAME_MAX_LENGTH), oneMember))
    }

    @Test
    fun filterInboxChatRoomsHidesSelfDeletedDirectRoomAcrossAllDirectCategories() {
        val deletedFollowedDm = followedDm.copy(
            updatedAtMillis = 5_000L,
            myDeletedAtMillis = 5_000L,
        )
        val deletedRequestDm = requestDm.copy(
            updatedAtMillis = 4_000L,
            myDeletedAtMillis = 6_000L,
        )
        val rooms = listOf(deletedFollowedDm, deletedRequestDm, communityRoom)
        val followedIds = setOf("uid_followed")
        val unreadCounts = mapOf(
            deletedFollowedDm.id to 3,
            deletedRequestDm.id to 2,
            communityRoom.id to 1,
        )

        val allResult = filterInboxChatRooms(
            rooms = rooms,
            filter = ChatInboxFilter.ALL,
            query = "",
            currentUserId = currentUid,
            followedUserIds = followedIds,
            unreadCountsByRoom = unreadCounts,
        )
        val unreadResult = filterInboxChatRooms(
            rooms = rooms,
            filter = ChatInboxFilter.UNREAD,
            query = "",
            currentUserId = currentUid,
            followedUserIds = followedIds,
            unreadCountsByRoom = unreadCounts,
        )
        val directResult = filterInboxChatRooms(
            rooms = rooms,
            filter = ChatInboxFilter.DIRECT,
            query = "",
            currentUserId = currentUid,
            followedUserIds = followedIds,
            unreadCountsByRoom = unreadCounts,
        )
        val requestsResult = filterInboxChatRooms(
            rooms = rooms,
            filter = ChatInboxFilter.REQUESTS,
            query = "",
            currentUserId = currentUid,
            followedUserIds = followedIds,
            unreadCountsByRoom = unreadCounts,
        )

        assertEquals(listOf(communityRoom.id), allResult.map { it.id })
        assertEquals(listOf(communityRoom.id), unreadResult.map { it.id })
        assertTrue(directResult.isEmpty())
        assertTrue(requestsResult.isEmpty())
    }

    @Test
    fun filterInboxChatRoomsShowsPreviouslyDeletedDirectRoomAgainWhenNewerMessageArrives() {
        val revivedDm = followedDm.copy(
            updatedAtMillis = 9_500L,
            myDeletedAtMillis = 5_000L,
        )
        val stillHiddenDm = requestDm.copy(
            updatedAtMillis = 5_000L,
            myDeletedAtMillis = 5_000L,
        )

        val directResult = filterInboxChatRooms(
            rooms = listOf(revivedDm, stillHiddenDm),
            filter = ChatInboxFilter.DIRECT,
            query = "",
            currentUserId = currentUid,
            followedUserIds = setOf("uid_followed"),
            unreadCountsByRoom = emptyMap(),
        )

        assertEquals(listOf(revivedDm.id), directResult.map { it.id })
    }

    @Test
    fun filterInboxChatRoomsAlwaysKeepsCommunityVisibleEvenWhenMyDeletedAtMillisIsPositive() {
        val groupWithStaleDeletedTs = communityRoom.copy(
            updatedAtMillis = 1_000L,
            myDeletedAtMillis = 9_000L,
        )

        val allResult = filterInboxChatRooms(
            rooms = listOf(groupWithStaleDeletedTs),
            filter = ChatInboxFilter.ALL,
            query = "",
            currentUserId = currentUid,
            followedUserIds = emptySet(),
            unreadCountsByRoom = emptyMap(),
        )
        val groupResult = filterInboxChatRooms(
            rooms = listOf(groupWithStaleDeletedTs),
            filter = ChatInboxFilter.GROUPS,
            query = "",
            currentUserId = currentUid,
            followedUserIds = emptySet(),
            unreadCountsByRoom = emptyMap(),
        )

        assertEquals(listOf(communityRoom.id), allResult.map { it.id })
        assertEquals(listOf(communityRoom.id), groupResult.map { it.id })
    }

    @Test
    fun buildChatRoomFirestorePayloadSeparatesDirectAndCommunityGovernanceFields() {
        val dmPayload = buildChatRoomFirestorePayload(
            name = "KenanganTerindah",
            isGroup = false,
            statusOrMembers = "Akun diikuti",
            lastMessage = "Halo!",
            dateLabel = "10:15",
            participantIds = listOf(currentUid, "uid_followed"),
            participantNames = listOf("Anda", "KenanganTerindah"),
            updatedAt = 12345L,
            photoUrl = "   ",
            createdBy = currentUid,
            adminIds = listOf(currentUid),
        )

        assertFalse("createdBy" in dmPayload)
        assertFalse("adminIds" in dmPayload)
        assertFalse("deletedAtByUser" in dmPayload)
        assertFalse("photoUrl" in dmPayload)
        assertEquals(false, dmPayload["isGroup"])
        assertEquals(listOf(currentUid, "uid_followed"), dmPayload["participantIds"])

        val groupPayload = buildChatRoomFirestorePayload(
            name = "Komunitas Lari Pagi",
            isGroup = true,
            statusOrMembers = "3 anggota",
            lastMessage = "Yuk lari besok!",
            dateLabel = "10:20",
            participantIds = listOf(currentUid, "uid_followed", "uid_stranger"),
            participantNames = listOf("Budi", "KenanganTerindah", "Raka"),
            updatedAt = 54321L,
            photoUrl = "https://res.cloudinary.com/demo/image/upload/community.jpg",
            createdBy = currentUid,
            adminIds = listOf(currentUid),
        )

        assertEquals(true, groupPayload["isGroup"])
        assertEquals(currentUid, groupPayload["createdBy"])
        assertEquals(listOf(currentUid), groupPayload["adminIds"])
        assertEquals(
            "https://res.cloudinary.com/demo/image/upload/community.jpg",
            groupPayload["photoUrl"],
        )
        assertFalse("deletedAtByUser" in groupPayload)
    }

    @Test
    fun buildCommunityMemberRowsSortsCurrentUserThenAdminsThenMembersHydratesProfilesAndHandlesLegacyFallback() {
        val rows = buildCommunityMemberRows(
            participantIds = listOf("uid_zara", "uid_budi", currentUid, "uid_andi", "uid_cici"),
            participantNames = listOf("Zara Lama", "Budi", "Saya", "Andi", "Cici"),
            adminIds = listOf("uid_zara", "uid_andi"),
            createdBy = "uid_zara",
            currentUserId = currentUid,
            liveProfiles = mapOf(
                currentUid to LiveAuthorProfile(
                    uid = currentUid,
                    displayName = "Rina Aktif",
                    username = "rina.aktif",
                    photoUrl = "https://example.com/rina.jpg",
                ),
                "uid_zara" to LiveAuthorProfile(
                    uid = "uid_zara",
                    displayName = "Zara Live",
                    username = "zara.live",
                    photoUrl = "https://example.com/zara.jpg",
                ),
            ),
        )

        // Urutan hierarki 3 tingkat: akun aktif paling atas -> Creator (Zara) -> Admin (Andi) -> Anggota (Budi, Cici)
        assertEquals(
            listOf(currentUid, "uid_zara", "uid_andi", "uid_budi", "uid_cici"),
            rows.map { it.uid },
        )
        assertEquals(
            listOf(
                CommunityMemberRole.MEMBER,
                CommunityMemberRole.CREATOR,
                CommunityMemberRole.ADMIN,
                CommunityMemberRole.MEMBER,
                CommunityMemberRole.MEMBER,
            ),
            rows.map { it.role },
        )
        assertTrue(rows[0].isCurrentUser)
        assertFalse(rows[0].isAdmin)
        assertEquals("Rina Aktif", rows[0].displayName)
        assertEquals("rina.aktif", rows[0].username)
        assertEquals("https://example.com/rina.jpg", rows[0].photoUrl)

        assertTrue(rows[1].isAdmin)
        assertEquals("Zara Live", rows[1].displayName)
        assertEquals("zara.live", rows[1].username)
        assertTrue(rows[2].isAdmin)
        assertFalse(rows[3].isAdmin)
        assertFalse(rows[4].isAdmin)

        // Fallback Creator legacy (ownerId, adminIds & createdBy kosong -> peserta pertama jadi Creator)
        val legacyRows = buildCommunityMemberRows(
            participantIds = listOf("uid_first", "uid_second"),
            participantNames = listOf("Pendiri Lama", "Anggota Kedua"),
            adminIds = emptyList(),
            createdBy = "",
            currentUserId = "uid_second",
            liveProfiles = emptyMap(),
        )
        assertEquals(listOf("uid_second", "uid_first"), legacyRows.map { it.uid })
        assertEquals(
            listOf(CommunityMemberRole.MEMBER, CommunityMemberRole.CREATOR),
            legacyRows.map { it.role },
        )
        assertFalse(legacyRows[0].isAdmin)
        assertTrue(legacyRows[0].isCurrentUser)
        assertTrue(legacyRows[1].isAdmin)
        assertEquals("Pendiri Lama", legacyRows[1].displayName)
    }

    @Test
    fun isLocalChatRoomEligibleForUserStrictlyChecksParticipantIdsAndDirectCanonicalId() {
        val groupOwnedByAAndB = communityRoom.copy(
            id = "group_lari_pagi",
            participantIds = listOf("uid_a", "uid_b"),
            participantNames = listOf("Akun A", "Akun B"),
        )
        val dmBetweenAAndB = followedDm.copy(
            id = "dm_uid_a_uid_b",
            participantIds = listOf("uid_a", "uid_b"),
            otherUserId = "uid_b",
        )
        val dmCanonicalOnlyAAndB = followedDm.copy(
            id = "dm_uid_a_uid_b",
            participantIds = emptyList(),
            otherUserId = "",
        )

        // Komunitas: hanya anggota di participantIds yang lolos (non-anggota / admin luar / pasca-kick ditolak)
        assertTrue(isLocalChatRoomEligibleForUser(groupOwnedByAAndB, "uid_a"))
        assertTrue(isLocalChatRoomEligibleForUser(groupOwnedByAAndB, "uid_b"))
        assertFalse(isLocalChatRoomEligibleForUser(groupOwnedByAAndB, "uid_admin_outsider"))
        assertFalse(isLocalChatRoomEligibleForUser(groupOwnedByAAndB, "uid_kicked"))
        assertFalse(isLocalChatRoomEligibleForUser(groupOwnedByAAndB.copy(participantIds = emptyList()), "uid_a"))
        assertFalse(isLocalChatRoomEligibleForUser(groupOwnedByAAndB, ""))
        assertFalse(isLocalChatRoomEligibleForUser(groupOwnedByAAndB, "me"))

        // DM: lolos lewat participantIds atau ID kanonis dm_<uidA>_<uidB>, ditolak total untuk akun C/baru
        assertTrue(isLocalChatRoomEligibleForUser(dmBetweenAAndB, "uid_a"))
        assertTrue(isLocalChatRoomEligibleForUser(dmBetweenAAndB, "uid_b"))
        assertTrue(isLocalChatRoomEligibleForUser(dmCanonicalOnlyAAndB, "uid_a"))
        assertTrue(isLocalChatRoomEligibleForUser(dmCanonicalOnlyAAndB, "uid_b"))
        assertFalse(isLocalChatRoomEligibleForUser(dmBetweenAAndB, "uid_new_account"))
        assertFalse(isLocalChatRoomEligibleForUser(dmCanonicalOnlyAAndB, "uid_new_account"))
    }

    @Test
    fun filterLocalChatRoomsForUserIsolatesAcrossAccountsAndPrunesKickedOrDeletedGroupsAfterRemoteLoad() {
        val accountADm = followedDm.copy(
            id = "dm_uid_a_uid_b",
            participantIds = listOf("uid_a", "uid_b"),
            otherUserId = "uid_b",
        )
        val accountAGroup = communityRoom.copy(
            id = "group_alpha",
            participantIds = listOf("uid_a", "uid_b"),
        )
        val accountCActiveGroup = communityRoom.copy(
            id = "group_charlie_active",
            participantIds = listOf("uid_c", "uid_d"),
        )
        val accountCKickedGroup = communityRoom.copy(
            id = "group_charlie_kicked",
            participantIds = listOf("uid_c", "uid_d"),
        )
        val accountCDm = requestDm.copy(
            id = "dm_uid_c_uid_d",
            participantIds = listOf("uid_c", "uid_d"),
            otherUserId = "uid_d",
        )
        val localCache = listOf(
            accountADm,
            accountAGroup,
            accountCActiveGroup,
            accountCKickedGroup,
            accountCDm,
        )

        // 1. Akun baru (uid_new) tidak boleh melihat DM/Komunitas milik akun A maupun C
        val forNewAccount = filterLocalChatRoomsForUser(
            localRooms = localCache,
            currentUserId = "uid_new",
            remoteRooms = emptyList(),
            hasLoadedRemoteRooms = false,
        )
        assertTrue(forNewAccount.isEmpty())

        // 2. Sebelum snapshot server tiba (hasLoadedRemoteRooms = false), hanya room milik uid_c yang lolos
        val forAccountCBeforeSync = filterLocalChatRoomsForUser(
            localRooms = localCache,
            currentUserId = "uid_c",
            remoteRooms = emptyList(),
            hasLoadedRemoteRooms = false,
        )
        assertEquals(
            listOf(accountCActiveGroup.id, accountCKickedGroup.id, accountCDm.id),
            forAccountCBeforeSync.map { it.id },
        )

        // 3. Setelah snapshot server tiba (hasLoadedRemoteRooms = true), grup yang tidak ada di remoteRooms
        //    (mis. di-kick saat di luar ChatScreen / grup dihapus) langsung terbuang, sementara DM valid tetap dijaga
        val forAccountCAfterSync = filterLocalChatRoomsForUser(
            localRooms = localCache,
            currentUserId = "uid_c",
            remoteRooms = listOf(accountCActiveGroup),
            hasLoadedRemoteRooms = true,
        )
        assertEquals(
            listOf(accountCActiveGroup.id, accountCDm.id),
            forAccountCAfterSync.map { it.id },
        )
    }

    @Test
    fun clearLocalChatSessionCacheEmptiesBothRoomsAndMessages() {
        clearLocalChatSessionCache()
        try {
            LocalChatRooms.add(followedDm)
            LocalChatRooms.add(communityRoom)
            LocalChatMessages[followedDm.id] = listOf(
                ChatMessageUiModel(
                    id = "m_temp",
                    senderId = currentUid,
                    senderName = "Anda",
                    text = "Halo",
                    timeText = "10:00",
                    isFromMe = true,
                ),
            )
            assertFalse(LocalChatRooms.isEmpty())
            assertFalse(LocalChatMessages.isEmpty())

            clearLocalChatSessionCache()

            assertTrue(LocalChatRooms.isEmpty())
            assertTrue(LocalChatMessages.isEmpty())
        } finally {
            clearLocalChatSessionCache()
        }
    }

    @Test
    fun filterInboxChatRoomsShowsArchivedCommunityInAllAndGroupsButExcludesDirectRequestsAndZeroUnread() {
        val archivedCommunity = communityRoom.copy(
            id = "group_archived_1",
            participantIds = listOf("uid_followed", "uid_stranger"),
            lastMessage = ARCHIVED_COMMUNITY_INBOX_PREVIEW,
            updatedAtMillis = 20_000L,
            myDeletedAtMillis = 0L,
            myRemovedAtMillis = 10_000L,
            myRemovedAtSeconds = 10L,
            myRemovedAtNanoseconds = 250_000_000,
            isArchivedMember = true,
        )
        val rooms = listOf(archivedCommunity)
        val followedIds = setOf("uid_followed")

        val allResult = filterInboxChatRooms(
            rooms = rooms,
            filter = ChatInboxFilter.ALL,
            query = "",
            currentUserId = currentUid,
            followedUserIds = followedIds,
            unreadCountsByRoom = mapOf(archivedCommunity.id to 0),
        )
        val groupsResult = filterInboxChatRooms(
            rooms = rooms,
            filter = ChatInboxFilter.GROUPS,
            query = "",
            currentUserId = currentUid,
            followedUserIds = followedIds,
            unreadCountsByRoom = mapOf(archivedCommunity.id to 0),
        )
        val directResult = filterInboxChatRooms(
            rooms = rooms,
            filter = ChatInboxFilter.DIRECT,
            query = "",
            currentUserId = currentUid,
            followedUserIds = followedIds,
            unreadCountsByRoom = mapOf(archivedCommunity.id to 0),
        )
        val requestsResult = filterInboxChatRooms(
            rooms = rooms,
            filter = ChatInboxFilter.REQUESTS,
            query = "",
            currentUserId = currentUid,
            followedUserIds = followedIds,
            unreadCountsByRoom = mapOf(archivedCommunity.id to 0),
        )
        val unreadResult = filterInboxChatRooms(
            rooms = rooms,
            filter = ChatInboxFilter.UNREAD,
            query = "",
            currentUserId = currentUid,
            followedUserIds = followedIds,
            unreadCountsByRoom = mapOf(archivedCommunity.id to 0),
        )

        assertEquals(listOf(archivedCommunity.id), allResult.map { it.id })
        assertEquals(listOf(archivedCommunity.id), groupsResult.map { it.id })
        assertTrue(directResult.isEmpty())
        assertTrue(requestsResult.isEmpty())
        assertTrue(unreadResult.isEmpty())
    }

    @Test
    fun filterInboxChatRoomsPermanentlyHidesArchivedCommunityAfterFormerMemberSelfDeletes() {
        val deletedAtExactRemovedTs = communityRoom.copy(
            id = "group_archived_deleted_equal",
            participantIds = listOf("uid_followed", "uid_stranger"),
            lastMessage = ARCHIVED_COMMUNITY_INBOX_PREVIEW,
            updatedAtMillis = 999_999L,
            myRemovedAtMillis = 10_000L,
            myRemovedAtSeconds = 10L,
            myRemovedAtNanoseconds = 0,
            myDeletedAtMillis = 10_000L,
            isArchivedMember = true,
        )
        val deletedAfterRemovedTs = communityRoom.copy(
            id = "group_archived_deleted_after",
            participantIds = listOf("uid_followed", "uid_stranger"),
            lastMessage = ARCHIVED_COMMUNITY_INBOX_PREVIEW,
            updatedAtMillis = 999_999L,
            myRemovedAtMillis = 10_000L,
            myRemovedAtSeconds = 10L,
            myRemovedAtNanoseconds = 0,
            myDeletedAtMillis = 15_000L,
            isArchivedMember = true,
        )
        val stillVisibleArchived = communityRoom.copy(
            id = "group_archived_visible",
            participantIds = listOf("uid_followed", "uid_stranger"),
            lastMessage = ARCHIVED_COMMUNITY_INBOX_PREVIEW,
            updatedAtMillis = 999_999L,
            myRemovedAtMillis = 10_000L,
            myRemovedAtSeconds = 10L,
            myRemovedAtNanoseconds = 0,
            myDeletedAtMillis = 5_000L,
            isArchivedMember = true,
        )
        val rooms = listOf(deletedAtExactRemovedTs, deletedAfterRemovedTs, stillVisibleArchived)

        val allResult = filterInboxChatRooms(
            rooms = rooms,
            filter = ChatInboxFilter.ALL,
            query = "",
            currentUserId = currentUid,
            followedUserIds = emptySet(),
            unreadCountsByRoom = emptyMap(),
        )
        val groupsResult = filterInboxChatRooms(
            rooms = rooms,
            filter = ChatInboxFilter.GROUPS,
            query = "",
            currentUserId = currentUid,
            followedUserIds = emptySet(),
            unreadCountsByRoom = emptyMap(),
        )

        assertEquals(listOf(stillVisibleArchived.id), allResult.map { it.id })
        assertEquals(listOf(stillVisibleArchived.id), groupsResult.map { it.id })
    }

    @Test
    fun filterInboxChatRoomsPreventsArchivedCommunityMessageLeakViaInboxSearch() {
        val archivedCommunity = communityRoom.copy(
            id = "group_archived_antileak",
            name = "GymClub Pagi",
            participantIds = listOf("uid_followed", "uid_stranger"),
            lastMessage = ARCHIVED_COMMUNITY_INBOX_PREVIEW,
            updatedAtMillis = 30_000L,
            myRemovedAtMillis = 10_000L,
            myRemovedAtSeconds = 10L,
            myRemovedAtNanoseconds = 100_000_000,
            myDeletedAtMillis = 0L,
            isArchivedMember = true,
        )

        val leakQueryResult = filterInboxChatRooms(
            rooms = listOf(archivedCommunity),
            filter = ChatInboxFilter.ALL,
            query = "rahasia jadwal baru",
            currentUserId = currentUid,
            followedUserIds = emptySet(),
            unreadCountsByRoom = emptyMap(),
        )
        val oldActiveMessageQueryResult = filterInboxChatRooms(
            rooms = listOf(archivedCommunity),
            filter = ChatInboxFilter.GROUPS,
            query = "Besok jam 6",
            currentUserId = currentUid,
            followedUserIds = emptySet(),
            unreadCountsByRoom = emptyMap(),
        )
        val nameQueryResult = filterInboxChatRooms(
            rooms = listOf(archivedCommunity),
            filter = ChatInboxFilter.ALL,
            query = "GymClub",
            currentUserId = currentUid,
            followedUserIds = emptySet(),
            unreadCountsByRoom = emptyMap(),
        )

        assertTrue(leakQueryResult.isEmpty())
        assertTrue(oldActiveMessageQueryResult.isEmpty())
        assertEquals(listOf(archivedCommunity.id), nameQueryResult.map { it.id })
    }

    @Test
    fun deduplicateChatRoomsPreservesArchivedCommunityMetadataAndNanosecondPrecision() {
        val archivedFromRemote = communityRoom.copy(
            id = "group_archived_meta",
            participantIds = listOf("uid_followed", "uid_stranger"),
            lastMessage = ARCHIVED_COMMUNITY_INBOX_PREVIEW,
            myDeletedAtMillis = 5_000L,
            myRemovedAtMillis = 12_345L,
            myRemovedAtSeconds = 12L,
            myRemovedAtNanoseconds = 345_000_000,
            isArchivedMember = true,
        )
        val staleLocalDuplicate = communityRoom.copy(
            id = "group_archived_meta",
            participantIds = listOf(currentUid, "uid_followed", "uid_stranger"),
            lastMessage = "Pesan lama sebelum keluar",
            myDeletedAtMillis = 0L,
            myRemovedAtMillis = 0L,
            myRemovedAtSeconds = 0L,
            myRemovedAtNanoseconds = 0,
            isArchivedMember = false,
        )
        val archivedWithoutExactTimestamp = archivedFromRemote.copy(
            myRemovedAtMillis = 12_000L,
            myRemovedAtSeconds = 0L,
            myRemovedAtNanoseconds = 0,
            myDeletedAtMillis = 6_000L,
        )

        val dedupRemoteFirst = deduplicateChatRooms(
            rooms = listOf(archivedFromRemote, staleLocalDuplicate),
            currentUserId = currentUid,
        )
        assertEquals(1, dedupRemoteFirst.size)
        val mergedFirst = dedupRemoteFirst.single()
        assertTrue(mergedFirst.isArchivedMember)
        assertEquals(12_345L, mergedFirst.myRemovedAtMillis)
        assertEquals(12L, mergedFirst.myRemovedAtSeconds)
        assertEquals(345_000_000, mergedFirst.myRemovedAtNanoseconds)
        assertEquals(5_000L, mergedFirst.myDeletedAtMillis)

        val dedupEnrichedExactTs = deduplicateChatRooms(
            rooms = listOf(archivedWithoutExactTimestamp, archivedFromRemote),
            currentUserId = currentUid,
        )
        assertEquals(1, dedupEnrichedExactTs.size)
        val mergedSecond = dedupEnrichedExactTs.single()
        assertTrue(mergedSecond.isArchivedMember)
        assertEquals(12_345L, mergedSecond.myRemovedAtMillis)
        assertEquals(12L, mergedSecond.myRemovedAtSeconds)
        assertEquals(345_000_000, mergedSecond.myRemovedAtNanoseconds)
        assertEquals(6_000L, mergedSecond.myDeletedAtMillis)
    }

    @Test
    fun deduplicateChatRoomsPreservesOwnerIdAndHistoryVisibilityMetadata() {
        val remoteWithCutoff = communityRoom.copy(
            id = "group_history_cutoff",
            ownerId = "uid_creator_new",
            myHistoryVisibleFromMillis = 50_750L,
            myHistoryVisibleFromSeconds = 50L,
            myHistoryVisibleFromNanoseconds = 750_000_000,
            hasHistoryFullReset = false,
        )
        val staleLocalCopy = communityRoom.copy(
            id = "group_history_cutoff",
            ownerId = "",
            myHistoryVisibleFromMillis = 0L,
            myHistoryVisibleFromSeconds = 0L,
            myHistoryVisibleFromNanoseconds = 0,
            hasHistoryFullReset = false,
        )

        val mergedCutoff = deduplicateChatRooms(
            rooms = listOf(staleLocalCopy, remoteWithCutoff),
            currentUserId = currentUid,
        ).single()
        assertEquals("uid_creator_new", mergedCutoff.ownerId)
        assertEquals(50_750L, mergedCutoff.myHistoryVisibleFromMillis)
        assertEquals(50L, mergedCutoff.myHistoryVisibleFromSeconds)
        assertEquals(750_000_000, mergedCutoff.myHistoryVisibleFromNanoseconds)
        assertFalse(mergedCutoff.hasHistoryFullReset)

        val remoteWithFullReset = communityRoom.copy(
            id = "group_history_reset",
            ownerId = "uid_creator_reset",
            myHistoryVisibleFromMillis = 0L,
            myHistoryVisibleFromSeconds = 0L,
            myHistoryVisibleFromNanoseconds = 0,
            hasHistoryFullReset = true,
        )
        val localWithoutReset = communityRoom.copy(
            id = "group_history_reset",
            ownerId = "",
            myHistoryVisibleFromMillis = 0L,
            myHistoryVisibleFromSeconds = 0L,
            myHistoryVisibleFromNanoseconds = 0,
            hasHistoryFullReset = false,
        )

        val mergedFullReset = deduplicateChatRooms(
            rooms = listOf(localWithoutReset, remoteWithFullReset),
            currentUserId = currentUid,
        ).single()
        assertEquals("uid_creator_reset", mergedFullReset.ownerId)
        assertTrue(mergedFullReset.hasHistoryFullReset)
        assertEquals(0L, mergedFullReset.myHistoryVisibleFromMillis)
        assertEquals(0L, mergedFullReset.myHistoryVisibleFromSeconds)
        assertEquals(0, mergedFullReset.myHistoryVisibleFromNanoseconds)
    }

    // =========================================================================
    // Guard Scroll-Hide Chat Inbox (shouldLockChatBarsExpanded)
    // =========================================================================

    @Test
    fun shouldLockChatBarsExpandedReturnsFalseWhenAllGuardsInactiveAndQueryBlank() {
        assertFalse(
            shouldLockChatBarsExpanded(
                isSearchFocused = false,
                searchQuery = "",
                isFilterMenuExpanded = false,
                isSelectionMode = false,
            ),
        )
        assertFalse(
            shouldLockChatBarsExpanded(
                isSearchFocused = false,
                searchQuery = "   \t  ",
                isFilterMenuExpanded = false,
                isSelectionMode = false,
            ),
        )
    }

    @Test
    fun shouldLockChatBarsExpandedReturnsTrueWhenAnySingleGuardIsActive() {
        assertTrue(
            shouldLockChatBarsExpanded(
                isSearchFocused = true,
                searchQuery = "",
                isFilterMenuExpanded = false,
                isSelectionMode = false,
            ),
        )
        assertTrue(
            shouldLockChatBarsExpanded(
                isSearchFocused = false,
                searchQuery = "futsal",
                isFilterMenuExpanded = false,
                isSelectionMode = false,
            ),
        )
        assertTrue(
            shouldLockChatBarsExpanded(
                isSearchFocused = false,
                searchQuery = "",
                isFilterMenuExpanded = true,
                isSelectionMode = false,
            ),
        )
        assertTrue(
            shouldLockChatBarsExpanded(
                isSearchFocused = false,
                searchQuery = "",
                isFilterMenuExpanded = false,
                isSelectionMode = true,
            ),
        )
    }

    @Test
    fun shouldLockChatBarsExpandedReturnsTrueWhenMultipleGuardsCombined() {
        assertTrue(
            shouldLockChatBarsExpanded(
                isSearchFocused = true,
                searchQuery = "lari pagi",
                isFilterMenuExpanded = false,
                isSelectionMode = false,
            ),
        )
        assertTrue(
            shouldLockChatBarsExpanded(
                isSearchFocused = false,
                searchQuery = "futsal",
                isFilterMenuExpanded = true,
                isSelectionMode = true,
            ),
        )
        assertTrue(
            shouldLockChatBarsExpanded(
                isSearchFocused = true,
                searchQuery = "komunitas",
                isFilterMenuExpanded = true,
                isSelectionMode = true,
            ),
        )
    }
}
