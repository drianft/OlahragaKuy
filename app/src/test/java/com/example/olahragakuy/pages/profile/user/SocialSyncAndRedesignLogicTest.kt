package com.example.olahragakuy.pages.profile.user

import com.example.olahragakuy.pages.posts.ChatRoomUiModel
import com.example.olahragakuy.pages.posts.CommentData
import com.example.olahragakuy.pages.posts.FollowingFriend
import com.example.olahragakuy.pages.posts.NotificationType
import com.example.olahragakuy.pages.posts.NotificationUiModel
import com.example.olahragakuy.pages.posts.PostUiModel
import com.example.olahragakuy.pages.posts.deduplicateChatRooms
import com.example.olahragakuy.pages.posts.directChatRoomId
import com.example.olahragakuy.pages.posts.extractOtherDirectParticipantUid
import com.example.olahragakuy.pages.posts.filterVisibleNotificationsForUser
import com.example.olahragakuy.pages.posts.hydrateChatRoomWithLiveProfiles
import com.example.olahragakuy.pages.posts.hydrateCommentWithLiveProfiles
import com.example.olahragakuy.pages.posts.hydratePostWithLiveProfiles
import com.example.olahragakuy.pages.posts.shouldSendOrShowSocialNotification
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SocialSyncAndRedesignLogicTest {

    @Before
    fun setUp() {
        LiveUserProfileCache.clear()
    }

    @After
    fun tearDown() {
        LiveUserProfileCache.clear()
    }

    // -------------------------------------------------------------------------
    // 1. Live Profile Cache & Hydration Post/Komentar
    // -------------------------------------------------------------------------

    @Test
    fun liveUserProfileCachePutStoresValidNormalizedAndIgnoresBlankUid() {
        LiveUserProfileCache.put(
            LiveAuthorProfile(
                uid = "",
                displayName = "Kosong",
                username = "kosong",
            ),
        )
        LiveUserProfileCache.put(
            LiveAuthorProfile(
                uid = "   ",
                displayName = "Spasi",
                username = "spasi",
            ),
        )
        assertTrue(LiveUserProfileCache.profiles.value.isEmpty())

        LiveUserProfileCache.put(
            LiveAuthorProfile(
                uid = "  uid_budi  ",
                displayName = "  Budi Baru  ",
                username = "  budi.baru  ",
                photoUrl = "  https://cdn.example.com/budi.jpg  ",
            ),
        )

        val stored = LiveUserProfileCache.profiles.value["uid_budi"]
        assertEquals(
            LiveAuthorProfile(
                uid = "uid_budi",
                displayName = "Budi Baru",
                username = "budi.baru",
                photoUrl = "https://cdn.example.com/budi.jpg",
            ),
            stored,
        )

        LiveUserProfileCache.clear()
        assertTrue(LiveUserProfileCache.profiles.value.isEmpty())
    }

    @Test
    fun hydratePostWithLiveProfilesUpdatesAuthorTaggedFriendsAndTaggedNames() {
        val original = PostUiModel(
            id = "post_1",
            authorId = "uid_author",
            authorName = "Nama Lama",
            authorDisplayName = "Nama Lama",
            authorUsername = "namalama",
            authorPhotoUrl = "https://cdn.example.com/old.jpg",
            time = "2j",
            caption = "Jogging pagi!",
            taggedNames = listOf("Teman Lama", "Teman Tetap"),
            taggedFriends = listOf(
                FollowingFriend(
                    uid = "uid_tag_1",
                    displayName = "Teman Lama",
                    photoUrl = "https://cdn.example.com/tag1_old.jpg",
                    username = "temanlama",
                ),
                FollowingFriend(
                    uid = "uid_tag_2",
                    displayName = "Teman Tetap",
                    photoUrl = "https://cdn.example.com/tag2.jpg",
                    username = "temantetap",
                ),
            ),
        )

        val liveProfiles = mapOf(
            "uid_author" to LiveAuthorProfile(
                uid = "uid_author",
                displayName = "Nama Terbaru",
                username = "nama.terbaru",
                photoUrl = "https://cdn.example.com/new.jpg",
            ),
            "uid_tag_1" to LiveAuthorProfile(
                uid = "uid_tag_1",
                displayName = "Teman Baru",
                username = "teman.baru",
                photoUrl = "https://cdn.example.com/tag1_new.jpg",
            ),
        )

        val hydrated = hydratePostWithLiveProfiles(original, liveProfiles)

        assertEquals("Nama Terbaru", hydrated.authorDisplayName)
        assertEquals("Nama Terbaru", hydrated.authorName)
        assertEquals("nama.terbaru", hydrated.authorUsername)
        assertEquals("https://cdn.example.com/new.jpg", hydrated.authorPhotoUrl)

        assertEquals(2, hydrated.taggedFriends.size)
        assertEquals("Teman Baru", hydrated.taggedFriends[0].displayName)
        assertEquals("teman.baru", hydrated.taggedFriends[0].username)
        assertEquals("https://cdn.example.com/tag1_new.jpg", hydrated.taggedFriends[0].photoUrl)
        assertEquals("Teman Tetap", hydrated.taggedFriends[1].displayName)
        assertEquals("temantetap", hydrated.taggedFriends[1].username)
        assertEquals(listOf("Teman Baru", "Teman Tetap"), hydrated.taggedNames)
    }

    @Test
    fun hydratePostWithLiveProfilesKeepsSnapshotWhenAuthorMissingOrLiveFieldsBlank() {
        val original = PostUiModel(
            id = "post_2",
            authorId = "uid_author",
            authorName = "Snapshot Nama",
            authorDisplayName = "Snapshot Nama",
            authorUsername = "snapshot.user",
            authorPhotoUrl = "https://cdn.example.com/snapshot.jpg",
            time = "1j",
            caption = "Latihan sore",
        )

        val unchangedMissing = hydratePostWithLiveProfiles(
            post = original,
            profiles = mapOf(
                "uid_other" to LiveAuthorProfile(
                    uid = "uid_other",
                    displayName = "Orang Lain",
                    username = "oranglain",
                    photoUrl = "https://cdn.example.com/other.jpg",
                ),
            ),
        )
        assertEquals(original, unchangedMissing)

        val unchangedBlankFields = hydratePostWithLiveProfiles(
            post = original,
            profiles = mapOf(
                "uid_author" to LiveAuthorProfile(
                    uid = "uid_author",
                    displayName = "   ",
                    username = "",
                    photoUrl = " ",
                ),
            ),
        )
        assertEquals("Snapshot Nama", unchangedBlankFields.authorDisplayName)
        assertEquals("Snapshot Nama", unchangedBlankFields.authorName)
        assertEquals("snapshot.user", unchangedBlankFields.authorUsername)
        assertEquals("https://cdn.example.com/snapshot.jpg", unchangedBlankFields.authorPhotoUrl)
    }

    @Test
    fun hydrateCommentWithLiveProfilesUpdatesLiveFieldsAndKeepsFallbackWhenMissing() {
        val comment = CommentData(
            id = "c1",
            authorId = "uid_commenter",
            name = "Komentator Lama",
            authorDisplayName = "Komentator Lama",
            authorUsername = "komentatorlama",
            authorPhotoUrl = "https://cdn.example.com/old_c.jpg",
            avatarText = "K",
            time = "5m",
            text = "Mantap sekali!",
        )

        val hydrated = hydrateCommentWithLiveProfiles(
            comment = comment,
            profiles = mapOf(
                "uid_commenter" to LiveAuthorProfile(
                    uid = "uid_commenter",
                    displayName = "Rina Olahraga",
                    username = "rina.sport",
                    photoUrl = "https://cdn.example.com/rina.jpg",
                ),
            ),
        )
        assertEquals("Rina Olahraga", hydrated.name)
        assertEquals("Rina Olahraga", hydrated.authorDisplayName)
        assertEquals("rina.sport", hydrated.authorUsername)
        assertEquals("https://cdn.example.com/rina.jpg", hydrated.authorPhotoUrl)
        assertEquals("R", hydrated.avatarText)

        val unchanged = hydrateCommentWithLiveProfiles(
            comment = comment,
            profiles = mapOf(
                "uid_other" to LiveAuthorProfile(
                    uid = "uid_other",
                    displayName = "Bukan Dia",
                    username = "bukandia",
                ),
            ),
        )
        assertEquals(comment, unchanged)

        val unchangedBlank = hydrateCommentWithLiveProfiles(
            comment = comment,
            profiles = mapOf(
                "uid_commenter" to LiveAuthorProfile(
                    uid = "uid_commenter",
                    displayName = " ",
                    username = "",
                    photoUrl = "",
                ),
            ),
        )
        assertEquals("Komentator Lama", unchangedBlank.authorDisplayName)
        assertEquals("Komentator Lama", unchangedBlank.name)
        assertEquals("komentatorlama", unchangedBlank.authorUsername)
        assertEquals("https://cdn.example.com/old_c.jpg", unchangedBlank.authorPhotoUrl)
        assertEquals("K", unchangedBlank.avatarText)
    }

    // -------------------------------------------------------------------------
    // 2. Blokir Self-Notification (2 Lapis)
    // -------------------------------------------------------------------------

    @Test
    fun shouldSendOrShowSocialNotificationBlocksSelfSocialAndAllowsOthersAndSystem() {
        // Self-notification sosial harus ditolak
        assertFalse(shouldSendOrShowSocialNotification(NotificationType.LIKE, "uid_me", "uid_me"))
        assertFalse(shouldSendOrShowSocialNotification(NotificationType.COMMENT, " uid_me ", "uid_me"))
        assertFalse(shouldSendOrShowSocialNotification(NotificationType.TAG, "uid_me", " uid_me "))

        // Interaksi dari user lain harus diizinkan
        assertTrue(shouldSendOrShowSocialNotification(NotificationType.LIKE, "uid_other", "uid_me"))
        assertTrue(shouldSendOrShowSocialNotification(NotificationType.COMMENT, "uid_other", "uid_me"))
        assertTrue(shouldSendOrShowSocialNotification(NotificationType.TAG, "uid_other", "uid_me"))

        // Notifikasi sistem/admin selalu diizinkan
        assertTrue(shouldSendOrShowSocialNotification(NotificationType.WARNING, "uid_me", "uid_me"))
        assertTrue(shouldSendOrShowSocialNotification(NotificationType.WARNING, "uid_admin", "uid_me"))
        assertTrue(shouldSendOrShowSocialNotification(NotificationType.REPORT_SENT, "uid_me", "uid_me"))
        assertTrue(shouldSendOrShowSocialNotification(NotificationType.REPORT_SENT, "system", "uid_me"))
    }

    @Test
    fun filterVisibleNotificationsForUserRemovesSelfSocialAndKeepsOtherAndSystemNotifications() {
        val currentUid = "uid_me"
        val items = listOf(
            NotificationUiModel("self_like", currentUid, "Saya", NotificationType.LIKE, "p1", 100L),
            NotificationUiModel("self_comment", currentUid, "Saya", NotificationType.COMMENT, "p1", 200L),
            NotificationUiModel("self_tag", currentUid, "Saya", NotificationType.TAG, "p1", 300L),
            NotificationUiModel("other_like", "uid_budi", "Budi", NotificationType.LIKE, "p1", 400L),
            NotificationUiModel("other_comment", "uid_siti", "Siti", NotificationType.COMMENT, "p2", 500L),
            NotificationUiModel("other_tag", "uid_andi", "Andi", NotificationType.TAG, "p3", 600L),
            NotificationUiModel("sys_warning", "uid_admin", "Admin", NotificationType.WARNING, "p1", 700L),
            NotificationUiModel("sys_report", currentUid, "Sistem", NotificationType.REPORT_SENT, "p4", 800L),
        )

        val visible = filterVisibleNotificationsForUser(items, currentUid)
        assertEquals(
            listOf("other_like", "other_comment", "other_tag", "sys_warning", "sys_report"),
            visible.map { it.id },
        )
    }

    // -------------------------------------------------------------------------
    // 3. Deduplikasi DM & Live Hydration Chat
    // -------------------------------------------------------------------------

    @Test
    fun extractOtherDirectParticipantUidHandlesGroupAndDirectRoomSources() {
        val currentUid = "uid_me"

        val groupRoom = ChatRoomUiModel(
            id = "group_running",
            name = "Komunitas Lari",
            isGroup = true,
            statusOrMembers = "5 anggota",
            lastMessage = "Besok CFD!",
            dateLabel = "10:00",
            participantIds = listOf(currentUid, "uid_peer"),
            otherUserId = "uid_peer",
        )
        assertEquals("", extractOtherDirectParticipantUid(groupRoom, currentUid))

        val dmFromExplicitOther = ChatRoomUiModel(
            id = "legacy_id",
            name = "PopolAndDrian",
            isGroup = false,
            statusOrMembers = "Aktif",
            lastMessage = "Halo",
            dateLabel = "09:00",
            otherUserId = "uid_popol",
        )
        assertEquals("uid_popol", extractOtherDirectParticipantUid(dmFromExplicitOther, currentUid))

        val dmFromParticipants = ChatRoomUiModel(
            id = "legacy_id_2",
            name = "PopolAndDrian",
            isGroup = false,
            statusOrMembers = "Aktif",
            lastMessage = "Halo",
            dateLabel = "09:00",
            participantIds = listOf(currentUid, "uid_popol"),
        )
        assertEquals("uid_popol", extractOtherDirectParticipantUid(dmFromParticipants, currentUid))

        val dmFromCanonicalId = ChatRoomUiModel(
            id = directChatRoomId(currentUid, "uid_popol"),
            name = "PopolAndDrian",
            isGroup = false,
            statusOrMembers = "Aktif",
            lastMessage = "Halo",
            dateLabel = "09:00",
        )
        assertEquals("uid_popol", extractOtherDirectParticipantUid(dmFromCanonicalId, currentUid))
    }

    @Test
    fun hydrateChatRoomWithLiveProfilesUpdatesDirectRoomAndLeavesGroupUnchanged() {
        val currentUid = "uid_me"
        val profiles = mapOf(
            "uid_popol" to LiveAuthorProfile(
                uid = "uid_popol",
                displayName = "Popol Baru",
                username = "popol.baru",
                photoUrl = "https://cdn.example.com/popol.jpg",
            ),
        )

        val dmRoom = ChatRoomUiModel(
            id = directChatRoomId(currentUid, "uid_popol"),
            name = "Popol Lama",
            isGroup = false,
            statusOrMembers = "Aktif",
            lastMessage = "Yuk main badminton",
            dateLabel = "12:10",
            participantIds = listOf(currentUid, "uid_popol"),
        )
        val hydratedDm = hydrateChatRoomWithLiveProfiles(dmRoom, currentUid, profiles)
        assertEquals("Popol Baru", hydratedDm.name)
        assertEquals("popol.baru", hydratedDm.username)
        assertEquals("https://cdn.example.com/popol.jpg", hydratedDm.photoUrl)
        assertEquals("uid_popol", hydratedDm.otherUserId)

        val groupRoom = ChatRoomUiModel(
            id = "group_1",
            name = "Grup Futsal",
            isGroup = true,
            statusOrMembers = "4 anggota",
            lastMessage = "Ketemu jam 7",
            dateLabel = "18:00",
            participantIds = listOf(currentUid, "uid_popol"),
        )
        val hydratedGroup = hydrateChatRoomWithLiveProfiles(groupRoom, currentUid, profiles)
        assertEquals(groupRoom, hydratedGroup)
    }

    @Test
    fun deduplicateChatRoomsMergesDuplicateDirectRoomsAndPreservesDistinctGroups() {
        val currentUid = "uid_me"
        val peerUid = "uid_popol"
        val canonicalDmId = directChatRoomId(currentUid, peerUid)

        val virtualCanonicalDm = ChatRoomUiModel(
            id = canonicalDmId,
            name = "PopolAndDrian",
            isGroup = false,
            statusOrMembers = "Aktif",
            lastMessage = "Ketuk untuk mulai chat dengan PopolAndDrian",
            dateLabel = "",
            participantIds = listOf(currentUid, peerUid),
            otherUserId = peerUid,
        )
        val legacyRealMessageDm = ChatRoomUiModel(
            id = "legacy_dm_popol_old",
            name = "PopolAndDrian",
            isGroup = false,
            statusOrMembers = "Aktif",
            lastMessage = "Pesan lama dari dokumen non-kanonis",
            dateLabel = "Kemarin",
            participantIds = listOf(currentUid, peerUid),
        )
        val canonicalRealMessageDm = ChatRoomUiModel(
            id = canonicalDmId,
            name = "PopolAndDrian",
            isGroup = false,
            statusOrMembers = "Aktif",
            lastMessage = "Gas lari pagi besok!",
            dateLabel = "08:30",
            participantIds = listOf(currentUid, peerUid),
            otherUserId = peerUid,
        )
        val legacyNamelessUidDm = ChatRoomUiModel(
            id = "orphan_dm_popol",
            name = "PopolAndDrian",
            isGroup = false,
            statusOrMembers = "Aktif",
            lastMessage = "Ketuk untuk mulai chat dengan PopolAndDrian",
            dateLabel = "",
        )
        val groupA = ChatRoomUiModel(
            id = "group_futsal",
            name = "Futsal Sore",
            isGroup = true,
            statusOrMembers = "6 anggota",
            lastMessage = "Lapangan B ya",
            dateLabel = "17:00",
        )
        val groupADuplicate = groupA.copy(lastMessage = "Duplikat grup")
        val groupB = ChatRoomUiModel(
            id = "group_lari",
            name = "Lari Pagi",
            isGroup = true,
            statusOrMembers = "10 anggota",
            lastMessage = "Start jam 6",
            dateLabel = "06:00",
        )

        val result = deduplicateChatRooms(
            rooms = listOf(
                virtualCanonicalDm,
                legacyRealMessageDm,
                canonicalRealMessageDm,
                legacyNamelessUidDm,
                groupA,
                groupADuplicate,
                groupB,
            ),
            currentUserId = currentUid,
        )

        val dmRooms = result.filter { !it.isGroup }
        assertEquals(1, dmRooms.size)
        assertEquals(canonicalDmId, dmRooms.single().id)
        assertEquals("Gas lari pagi besok!", dmRooms.single().lastMessage)
        assertEquals(peerUid, dmRooms.single().otherUserId)

        val groupRooms = result.filter { it.isGroup }
        assertEquals(listOf("group_futsal", "group_lari"), groupRooms.map { it.id })
        assertEquals("Lapangan B ya", groupRooms.first().lastMessage)
    }

    @Test
    fun deduplicateChatRoomsPrefersLegacyWithRealMessageOverVirtualCanonicalDm() {
        val currentUid = "uid_me"
        val peerUid = "uid_drian"
        val canonicalDmId = directChatRoomId(currentUid, peerUid)

        val virtualCanonical = ChatRoomUiModel(
            id = canonicalDmId,
            name = "Drian",
            isGroup = false,
            statusOrMembers = "Aktif",
            lastMessage = "Ketuk untuk mulai chat dengan Drian",
            dateLabel = "",
            participantIds = listOf(currentUid, peerUid),
            otherUserId = peerUid,
        )
        val legacyWithMessage = ChatRoomUiModel(
            id = "legacy_drian_room",
            name = "Drian",
            isGroup = false,
            statusOrMembers = "Aktif",
            lastMessage = "Sudah sampai lapangan?",
            dateLabel = "07:15",
            participantIds = listOf(currentUid, peerUid),
        )

        val result = deduplicateChatRooms(
            rooms = listOf(virtualCanonical, legacyWithMessage),
            currentUserId = currentUid,
        )

        assertEquals(1, result.size)
        assertEquals("legacy_drian_room", result.single().id)
        assertEquals("Sudah sampai lapangan?", result.single().lastMessage)
    }
}
