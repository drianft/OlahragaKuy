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
}
