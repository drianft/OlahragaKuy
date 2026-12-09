package com.example.olahragakuy.pages.posts

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RealtimeBadgeTrackerTest {

    @Before
    fun setUp() {
        RealtimeBadgeStore.reset()
    }

    @After
    fun tearDown() {
        RealtimeBadgeStore.reset()
    }

    @Test
    fun formatBadgeCountHandlesZeroNormalAndOverflow() {
        assertNull(formatBadgeCount(-3))
        assertNull(formatBadgeCount(0))
        assertEquals("1", formatBadgeCount(1))
        assertEquals("9", formatBadgeCount(9))
        assertEquals("99", formatBadgeCount(99))
        assertEquals("99+", formatBadgeCount(100))
        assertEquals("99+", formatBadgeCount(450))
    }

    @Test
    fun countUnreadChatMessagesIgnoresOwnMessagesAndMessagesBeforeOwnReply() {
        val messages = listOf(
            BadgeChatMessageMeta(id = "m1", senderId = "friend_1", createdAtMillis = 1_000L),
            BadgeChatMessageMeta(id = "m2", senderId = "me_uid", createdAtMillis = 2_000L),
            BadgeChatMessageMeta(id = "m3", senderId = "friend_1", createdAtMillis = 3_000L),
            BadgeChatMessageMeta(id = "m4", senderId = "friend_1", createdAtMillis = 4_000L),
        )

        // Meskipun persistedLastReadMillis = 0 (perangkat baru), m1 sebelum balasan m2 dianggap terbaca;
        // hanya m3 dan m4 yang dihitung belum dibaca.
        assertEquals(2, countUnreadChatMessages(messages, currentUserId = "me_uid", persistedLastReadMillis = 0L))

        // Jika sudah dibaca hingga 3_000L, hanya m4 yang tersisa
        assertEquals(1, countUnreadChatMessages(messages, currentUserId = "me_uid", persistedLastReadMillis = 3_000L))

        // Jika sudah dibaca hingga 4_000L, menjadi 0
        assertEquals(0, countUnreadChatMessages(messages, currentUserId = "me_uid", persistedLastReadMillis = 4_000L))
    }

    @Test
    fun countUnreadNotificationsIgnoresSelfAndSeenNotifications() {
        val notifications = listOf(
            BadgeNotificationMeta(id = "n1", actorId = "friend_1", createdAtMillis = 1_000L),
            BadgeNotificationMeta(id = "n2", actorId = "me_uid", createdAtMillis = 2_500L),
            BadgeNotificationMeta(id = "n3", actorId = "friend_2", createdAtMillis = 3_000L),
            BadgeNotificationMeta(id = "n4", actorId = "friend_3", createdAtMillis = 4_000L),
        )

        assertEquals(3, countUnreadNotifications(notifications, currentUserId = "me_uid", lastSeenMillis = 0L))
        assertEquals(2, countUnreadNotifications(notifications, currentUserId = "me_uid", lastSeenMillis = 1_000L))
        assertEquals(0, countUnreadNotifications(notifications, currentUserId = "me_uid", lastSeenMillis = 4_000L))
    }

    @Test
    fun readTimestampsRoundTripCleanly() {
        val original = mapOf(
            "dm_a_b" to 1_760_000_001_000L,
            "group_gym" to 1_760_000_009_500L,
        )
        val raw = serializeReadTimestamps(original)
        val parsed = parseReadTimestamps(raw)
        assertEquals(original, parsed)
        assertEquals(emptyMap<String, Long>(), parseReadTimestamps("invalid-line"))
        assertEquals(emptyMap<String, Long>(), parseReadTimestamps(null))
    }

    @Test
    fun storeTracksRealtimeUnreadChatAndClearsWhenRoomOpened() {
        RealtimeBadgeStore.bindUser(userId = "me_uid")

        // Masuk 1 pesan baru dari teman di room_1
        RealtimeBadgeStore.updateRoomMessages(
            userId = "me_uid",
            roomId = "room_1",
            messages = listOf(
                BadgeChatMessageMeta(id = "m1", senderId = "friend_1", createdAtMillis = 10_000L),
            ),
            nowMillis = 10_500L,
        )
        assertEquals(1, RealtimeBadgeStore.unreadChatTotalFor("me_uid"))
        assertEquals(1, RealtimeBadgeStore.unreadCountForRoom("me_uid", "room_1"))

        // Masuk 2 pesan baru di room_2 -> total menjadi 3
        RealtimeBadgeStore.updateRoomMessages(
            userId = "me_uid",
            roomId = "room_2",
            messages = listOf(
                BadgeChatMessageMeta(id = "m2", senderId = "friend_2", createdAtMillis = 11_000L),
                BadgeChatMessageMeta(id = "m3", senderId = "friend_2", createdAtMillis = 12_000L),
            ),
            nowMillis = 12_500L,
        )
        assertEquals(3, RealtimeBadgeStore.unreadChatTotalFor("me_uid"))
        assertEquals(2, RealtimeBadgeStore.unreadCountForRoom("me_uid", "room_2"))

        // Pengguna membuka room_1 -> badge room_1 langsung 0, total menjadi 2
        RealtimeBadgeStore.setActiveOpenChatRoom(userId = "me_uid", roomId = "room_1", nowMillis = 13_000L)
        assertEquals(0, RealtimeBadgeStore.unreadCountForRoom("me_uid", "room_1"))
        assertEquals(2, RealtimeBadgeStore.unreadChatTotalFor("me_uid"))

        // Pesan baru datang di room_1 SAAT pengguna masih membuka room_1 -> tetap 0
        RealtimeBadgeStore.updateRoomMessages(
            userId = "me_uid",
            roomId = "room_1",
            messages = listOf(
                BadgeChatMessageMeta(id = "m1", senderId = "friend_1", createdAtMillis = 10_000L),
                BadgeChatMessageMeta(id = "m4", senderId = "friend_1", createdAtMillis = 14_000L),
            ),
            nowMillis = 14_100L,
        )
        assertEquals(0, RealtimeBadgeStore.unreadCountForRoom("me_uid", "room_1"))
        assertEquals(2, RealtimeBadgeStore.unreadChatTotalFor("me_uid"))

        // Pengguna keluar dari room_1 lalu teman kirim pesan baru -> badge room_1 naik jadi 1
        RealtimeBadgeStore.clearActiveOpenChatRoom("room_1")
        RealtimeBadgeStore.updateRoomMessages(
            userId = "me_uid",
            roomId = "room_1",
            messages = listOf(
                BadgeChatMessageMeta(id = "m1", senderId = "friend_1", createdAtMillis = 10_000L),
                BadgeChatMessageMeta(id = "m4", senderId = "friend_1", createdAtMillis = 14_000L),
                BadgeChatMessageMeta(id = "m5", senderId = "friend_1", createdAtMillis = 15_000L),
            ),
            nowMillis = 15_100L,
        )
        assertEquals(1, RealtimeBadgeStore.unreadCountForRoom("me_uid", "room_1"))
        assertEquals(3, RealtimeBadgeStore.unreadChatTotalFor("me_uid"))
    }

    @Test
    fun storeTracksNotificationsAndIsolatesAccounts() {
        RealtimeBadgeStore.bindUser(userId = "user_a")
        RealtimeBadgeStore.updateNotifications(
            userId = "user_a",
            notifications = listOf(
                BadgeNotificationMeta(id = "n1", actorId = "user_b", createdAtMillis = 5_000L),
            ),
            nowMillis = 5_500L,
        )
        assertEquals(1, RealtimeBadgeStore.unreadNotificationTotalFor("user_a"))
        assertEquals(0, RealtimeBadgeStore.unreadNotificationTotalFor("user_b"))

        // Membuka layar Notifikasi langsung membersihkan badge
        RealtimeBadgeStore.setNotificationScreenOpen(isOpen = true, userId = "user_a", nowMillis = 6_000L)
        assertEquals(0, RealtimeBadgeStore.unreadNotificationTotalFor("user_a"))

        // Keluar dari layar Notifikasi lalu ada notifikasi baru -> naik jadi 1
        RealtimeBadgeStore.setNotificationScreenOpen(isOpen = false, userId = "user_a", nowMillis = 6_100L)
        RealtimeBadgeStore.updateNotifications(
            userId = "user_a",
            notifications = listOf(
                BadgeNotificationMeta(id = "n1", actorId = "user_b", createdAtMillis = 5_000L),
                BadgeNotificationMeta(id = "n2", actorId = "user_c", createdAtMillis = 7_000L),
            ),
            nowMillis = 7_100L,
        )
        assertEquals(1, RealtimeBadgeStore.unreadNotificationTotalFor("user_a"))

        // Pindah akun -> data user_a ter-reset dan snapshot terlambat user_a diabaikan
        RealtimeBadgeStore.bindUser(userId = "user_b")
        assertEquals(0, RealtimeBadgeStore.unreadNotificationTotalFor("user_b"))
        RealtimeBadgeStore.updateNotifications(
            userId = "user_a",
            notifications = listOf(
                BadgeNotificationMeta(id = "n3", actorId = "user_c", createdAtMillis = 9_000L),
            ),
            nowMillis = 9_100L,
        )
        assertEquals(0, RealtimeBadgeStore.unreadNotificationTotalFor("user_b"))
    }

    @Test
    fun systemNotificationBuildersFormatChatAndSocialMessages() {
        val dm = buildChatNotificationContent(
            roomName = "Monster Basket",
            isGroup = false,
            senderName = "Monster Basket",
            messageText = "Ayo main basket sore ini!",
        )
        assertEquals("Monster Basket", dm.title)
        assertEquals("Ayo main basket sore ini!", dm.body)

        val groupVenue = buildChatNotificationContent(
            roomName = "GymClub",
            isGroup = true,
            senderName = "KenanganTerindah",
            messageText = "",
            venueInviteTitle = "GOR Cikal USU",
        )
        assertEquals("GymClub", groupVenue.title)
        assertEquals("KenanganTerindah: Mengirim ajakan olahraga di GOR Cikal USU", groupVenue.body)

        val tagNotif = buildSocialNotificationContent(
            actorName = "KenanganTerindah",
            type = NotificationType.TAG,
        )
        assertEquals("Ditandai di Postingan", tagNotif.title)
        assertEquals("KenanganTerindah menandai Anda di sebuah postingan.", tagNotif.body)

        val commentNotif = buildSocialNotificationContent(
            actorName = "BibiOlahraga",
            type = NotificationType.COMMENT,
        )
        assertEquals("Komentar Baru", commentNotif.title)
        assertEquals("BibiOlahraga mengomentari postingan Anda.", commentNotif.body)

        val likeNotif = buildSocialNotificationContent(
            actorName = "Monster Basket",
            type = NotificationType.LIKE,
        )
        assertEquals("Suka Baru", likeNotif.title)
        assertEquals("Monster Basket menyukai postingan Anda.", likeNotif.body)

        assertEquals(chatNotificationIdForRoom("dm_a_b"), chatNotificationIdForRoom("dm_a_b"))
        assertEquals(socialNotificationIdFor("notif_1"), socialNotificationIdFor("notif_1"))
    }

    @Test
    fun markAllChatRoomsReadClearsMultipleUnreadRoomsAndTotalBadge() {
        RealtimeBadgeStore.bindUser(userId = "me_uid")

        RealtimeBadgeStore.updateRoomMessages(
            userId = "me_uid",
            roomId = "room_1",
            messages = listOf(
                BadgeChatMessageMeta(id = "m1", senderId = "friend_1", createdAtMillis = 10_000L),
            ),
            nowMillis = 10_500L,
        )
        RealtimeBadgeStore.updateRoomMessages(
            userId = "me_uid",
            roomId = "room_2",
            messages = listOf(
                BadgeChatMessageMeta(id = "m2", senderId = "friend_2", createdAtMillis = 11_000L),
                BadgeChatMessageMeta(id = "m3", senderId = "friend_2", createdAtMillis = 12_000L),
            ),
            nowMillis = 12_500L,
        )
        assertEquals(3, RealtimeBadgeStore.unreadChatTotalFor("me_uid"))
        assertEquals(mapOf("room_1" to 1, "room_2" to 2), RealtimeBadgeStore.unreadChatCountsByRoom)

        RealtimeBadgeStore.markAllChatRoomsRead(
            userId = "me_uid",
            roomIds = listOf("room_1", "room_2"),
            nowMillis = 15_000L,
        )

        assertEquals(0, RealtimeBadgeStore.unreadChatTotalFor("me_uid"))
        assertEquals(0, RealtimeBadgeStore.unreadCountForRoom("me_uid", "room_1"))
        assertEquals(0, RealtimeBadgeStore.unreadCountForRoom("me_uid", "room_2"))
        assertEquals(emptyMap<String, Int>(), RealtimeBadgeStore.unreadChatCountsByRoom)
    }

    @Test
    fun markAllChatRoomsReadUnionsParamAndTrackedRoomsAndIgnoresBlankInputs() {
        RealtimeBadgeStore.bindUser(userId = "me_uid")

        RealtimeBadgeStore.updateRoomMessages(
            userId = "me_uid",
            roomId = "tracked_unread_room",
            messages = listOf(
                BadgeChatMessageMeta(id = "m1", senderId = "friend_1", createdAtMillis = 10_000L),
            ),
            nowMillis = 10_100L,
        )
        assertEquals(1, RealtimeBadgeStore.unreadChatTotalFor("me_uid"))

        // User blank diabaikan tanpa mengubah state
        RealtimeBadgeStore.markAllChatRoomsRead(
            userId = "   ",
            roomIds = listOf("tracked_unread_room"),
            nowMillis = 20_000L,
        )
        assertEquals(1, RealtimeBadgeStore.unreadChatTotalFor("me_uid"))

        // Gabungan room dari parameter + room unread yang sudah terlacak, abaikan room blank
        RealtimeBadgeStore.markAllChatRoomsRead(
            userId = "me_uid",
            roomIds = listOf("", "   ", "extra_room_from_param"),
            nowMillis = 20_000L,
        )
        assertEquals(0, RealtimeBadgeStore.unreadChatTotalFor("me_uid"))
        assertEquals(0, RealtimeBadgeStore.unreadCountForRoom("me_uid", "tracked_unread_room"))
        assertEquals(20_000L, RealtimeBadgeStore.lastReadMillisForRoom("me_uid", "tracked_unread_room"))
        assertEquals(20_000L, RealtimeBadgeStore.lastReadMillisForRoom("me_uid", "extra_room_from_param"))
    }

    @Test
    fun markAllChatRoomsReadNeverMovesReadTimestampBackward() {
        RealtimeBadgeStore.bindUser(
            userId = "me_uid",
            persistedChatReadMap = mapOf("room_already_newer" to 50_000L),
        )

        RealtimeBadgeStore.updateRoomMessages(
            userId = "me_uid",
            roomId = "room_msg_newer_than_now",
            messages = listOf(
                BadgeChatMessageMeta(id = "m1", senderId = "friend_1", createdAtMillis = 45_000L),
            ),
            nowMillis = 45_500L,
        )

        RealtimeBadgeStore.markAllChatRoomsRead(
            userId = "me_uid",
            roomIds = listOf("room_already_newer", "room_msg_newer_than_now"),
            nowMillis = 30_000L,
        )

        assertEquals(50_000L, RealtimeBadgeStore.lastReadMillisForRoom("me_uid", "room_already_newer"))
        assertEquals(45_000L, RealtimeBadgeStore.lastReadMillisForRoom("me_uid", "room_msg_newer_than_now"))
        assertEquals(0, RealtimeBadgeStore.unreadChatTotalFor("me_uid"))
    }

    @Test
    fun markAllChatRoomsReadKeepsOlderMessagesReadAndCountsNewIncomingMessageAsUnread() {
        RealtimeBadgeStore.bindUser(userId = "me_uid")

        val markTime = 25_000L
        RealtimeBadgeStore.updateRoomMessages(
            userId = "me_uid",
            roomId = "room_live",
            messages = listOf(
                BadgeChatMessageMeta(id = "m1", senderId = "friend_1", createdAtMillis = 20_000L),
                BadgeChatMessageMeta(id = "m2", senderId = "friend_1", createdAtMillis = markTime),
            ),
            nowMillis = markTime,
        )
        assertEquals(2, RealtimeBadgeStore.unreadCountForRoom("me_uid", "room_live"))

        RealtimeBadgeStore.markAllChatRoomsRead(
            userId = "me_uid",
            roomIds = listOf("room_live"),
            nowMillis = markTime,
        )
        assertEquals(0, RealtimeBadgeStore.unreadCountForRoom("me_uid", "room_live"))
        assertEquals(0, RealtimeBadgeStore.unreadChatTotalFor("me_uid"))

        // Pesan dengan timestamp <= markTime tetap terbaca (0)
        RealtimeBadgeStore.updateRoomMessages(
            userId = "me_uid",
            roomId = "room_live",
            messages = listOf(
                BadgeChatMessageMeta(id = "m1", senderId = "friend_1", createdAtMillis = 20_000L),
                BadgeChatMessageMeta(id = "m2", senderId = "friend_1", createdAtMillis = markTime),
            ),
            nowMillis = markTime + 500L,
        )
        assertEquals(0, RealtimeBadgeStore.unreadCountForRoom("me_uid", "room_live"))

        // Pesan baru dari lawan bicara dengan timestamp > markTime kembali terhitung unread (1)
        RealtimeBadgeStore.updateRoomMessages(
            userId = "me_uid",
            roomId = "room_live",
            messages = listOf(
                BadgeChatMessageMeta(id = "m1", senderId = "friend_1", createdAtMillis = 20_000L),
                BadgeChatMessageMeta(id = "m2", senderId = "friend_1", createdAtMillis = markTime),
                BadgeChatMessageMeta(id = "m3", senderId = "friend_1", createdAtMillis = markTime + 1_000L),
            ),
            nowMillis = markTime + 1_100L,
        )
        assertEquals(1, RealtimeBadgeStore.unreadCountForRoom("me_uid", "room_live"))
        assertEquals(1, RealtimeBadgeStore.unreadChatTotalFor("me_uid"))
    }

    @Test
    fun countUnreadChatMessagesRespectsDeletedAtMillisEvenWhenPersistedLastReadIsZero() {
        val messages = listOf(
            BadgeChatMessageMeta(id = "m1", senderId = "friend_1", createdAtMillis = 10_000L),
            BadgeChatMessageMeta(id = "m2", senderId = "friend_1", createdAtMillis = 20_000L),
            BadgeChatMessageMeta(id = "m3", senderId = "friend_1", createdAtMillis = 30_000L),
        )

        // Semua pesan <= deletedAtMillis (20_000L) dianggap bersih (0) meski persistedLastReadMillis == 0L;
        // hanya m3 (> 20_000L) yang terhitung unread.
        assertEquals(
            1,
            countUnreadChatMessages(
                messages = messages,
                currentUserId = "me_uid",
                persistedLastReadMillis = 0L,
                deletedAtMillis = 20_000L,
            ),
        )

        // Jika deletedAtMillis >= semua pesan (30_000L), unread menjadi 0.
        assertEquals(
            0,
            countUnreadChatMessages(
                messages = messages,
                currentUserId = "me_uid",
                persistedLastReadMillis = 0L,
                deletedAtMillis = 30_000L,
            ),
        )
    }

    @Test
    fun isUserEligibleChatParticipantEnforcesStrictGroupMembershipAndCanonicalDmIds() {
        // Komunitas dengan participantIds non-empty: user yang sudah keluar/di-kick -> false
        // meskipun participantNames masih memuat namanya.
        assertFalse(
            isUserEligibleChatParticipant(
                roomId = "group_lari_1",
                isGroup = true,
                currentUserId = "uid_me",
                userDisplayName = "Budi Siregar",
                participantIds = listOf("uid_admin", "uid_teman"),
                participantNames = listOf("Admin", "Teman", "Budi Siregar"),
            ),
        )

        // Komunitas dengan participantIds memuat currentUserId -> true
        assertTrue(
            isUserEligibleChatParticipant(
                roomId = "group_lari_1",
                isGroup = true,
                currentUserId = "uid_me",
                userDisplayName = "Budi Siregar",
                participantIds = listOf("uid_admin", "uid_me"),
                participantNames = listOf("Admin"),
            ),
        )

        // DM dengan format kanonis dm_<uidA>_<uidB> tetap terdeteksi akurat
        assertTrue(
            isUserEligibleChatParticipant(
                roomId = "dm_uid_me_uid_teman",
                isGroup = false,
                currentUserId = "uid_me",
                userDisplayName = "Budi Siregar",
                participantIds = listOf("uid_teman"),
                participantNames = listOf("Teman"),
            ),
        )
        assertFalse(
            isUserEligibleChatParticipant(
                roomId = "dm_uid_a_uid_b",
                isGroup = false,
                currentUserId = "uid_me",
                userDisplayName = "Budi Siregar",
                participantIds = listOf("uid_a", "uid_b"),
                participantNames = listOf("Budi Siregar"),
            ),
        )

        // currentUserId kosong -> selalu false
        assertFalse(
            isUserEligibleChatParticipant(
                roomId = "dm_uid_a_uid_b",
                isGroup = false,
                currentUserId = "   ",
                userDisplayName = "Budi Siregar",
                participantIds = listOf("uid_a"),
                participantNames = listOf("Budi Siregar"),
            ),
        )
    }

    @Test
    fun clearChatRoomAfterDeleteOrLeaveClearsTargetUnreadPreservesOtherRoomsAndKeepsOldMessagesRead() {
        RealtimeBadgeStore.bindUser(userId = "uid_me")

        RealtimeBadgeStore.updateRoomMessages(
            userId = "uid_me",
            roomId = "dm_uid_me_uid_a",
            messages = listOf(
                BadgeChatMessageMeta(id = "a1", senderId = "uid_a", createdAtMillis = 10_000L),
                BadgeChatMessageMeta(id = "a2", senderId = "uid_a", createdAtMillis = 15_000L),
            ),
            nowMillis = 15_100L,
        )
        RealtimeBadgeStore.updateRoomMessages(
            userId = "uid_me",
            roomId = "group_lari_1",
            messages = listOf(
                BadgeChatMessageMeta(id = "g1", senderId = "uid_b", createdAtMillis = 12_000L),
            ),
            nowMillis = 12_100L,
        )
        assertEquals(3, RealtimeBadgeStore.unreadChatTotalFor("uid_me"))
        assertEquals(2, RealtimeBadgeStore.unreadCountForRoom("uid_me", "dm_uid_me_uid_a"))
        assertEquals(1, RealtimeBadgeStore.unreadCountForRoom("uid_me", "group_lari_1"))

        val deleteTime = 20_000L
        RealtimeBadgeStore.clearChatRoomAfterDeleteOrLeave(
            userId = "uid_me",
            roomId = "dm_uid_me_uid_a",
            clearedAtMillis = deleteTime,
        )

        // Unread DM target bersih menjadi 0, unread grup lain tetap utuh (1)
        assertEquals(0, RealtimeBadgeStore.unreadCountForRoom("uid_me", "dm_uid_me_uid_a"))
        assertEquals(1, RealtimeBadgeStore.unreadCountForRoom("uid_me", "group_lari_1"))
        assertEquals(1, RealtimeBadgeStore.unreadChatTotalFor("uid_me"))
        assertEquals(deleteTime, RealtimeBadgeStore.lastReadMillisForRoom("uid_me", "dm_uid_me_uid_a"))

        // Snapshot ulang yang masih memuat pesan lama (<= deleteTime) tetap 0
        RealtimeBadgeStore.updateRoomMessages(
            userId = "uid_me",
            roomId = "dm_uid_me_uid_a",
            messages = listOf(
                BadgeChatMessageMeta(id = "a1", senderId = "uid_a", createdAtMillis = 10_000L),
                BadgeChatMessageMeta(id = "a2", senderId = "uid_a", createdAtMillis = 15_000L),
            ),
            nowMillis = 21_000L,
        )
        assertEquals(0, RealtimeBadgeStore.unreadCountForRoom("uid_me", "dm_uid_me_uid_a"))
        assertEquals(1, RealtimeBadgeStore.unreadChatTotalFor("uid_me"))

        // Pesan baru setelah deleteTime kembali dihitung unread (1) -> total menjadi 2
        RealtimeBadgeStore.updateRoomMessages(
            userId = "uid_me",
            roomId = "dm_uid_me_uid_a",
            messages = listOf(
                BadgeChatMessageMeta(id = "a1", senderId = "uid_a", createdAtMillis = 10_000L),
                BadgeChatMessageMeta(id = "a2", senderId = "uid_a", createdAtMillis = 15_000L),
                BadgeChatMessageMeta(id = "a3", senderId = "uid_a", createdAtMillis = 25_000L),
            ),
            nowMillis = 25_100L,
        )
        assertEquals(1, RealtimeBadgeStore.unreadCountForRoom("uid_me", "dm_uid_me_uid_a"))
        assertEquals(2, RealtimeBadgeStore.unreadChatTotalFor("uid_me"))
    }

    @Test
    fun formerCommunityMemberAfterExitOrKickIsExcludedFromEligibilityAndArchiveTransitionClearsUnread() {
        // 1. Mantan anggota komunitas (sudah dikeluarkan dari participantIds meski nama lama tersisa)
        //    wajib tidak eligible agar tidak dipantau untuk badge unread maupun notifikasi sistem.
        assertFalse(
            isUserEligibleChatParticipant(
                roomId = "group_basket_arsip",
                isGroup = true,
                currentUserId = "uid_me",
                userDisplayName = "Budi Siregar",
                participantIds = listOf("uid_admin", "uid_dina"),
                participantNames = listOf("Admin", "Dina", "Budi Siregar"),
            ),
        )

        // 2. Saat beralih ke mode arsip (exit/kick), clearChatRoomAfterDeleteOrLeave mengosongkan
        //    unread komunitas arsip tanpa mengganggu unread room aktif lainnya.
        RealtimeBadgeStore.bindUser(userId = "uid_me")
        RealtimeBadgeStore.updateRoomMessages(
            userId = "uid_me",
            roomId = "group_basket_arsip",
            messages = listOf(
                BadgeChatMessageMeta(id = "arch1", senderId = "uid_admin", createdAtMillis = 10_000L),
                BadgeChatMessageMeta(id = "arch2", senderId = "uid_dina", createdAtMillis = 14_000L),
            ),
            nowMillis = 14_100L,
        )
        RealtimeBadgeStore.updateRoomMessages(
            userId = "uid_me",
            roomId = "group_lari_aktif",
            messages = listOf(
                BadgeChatMessageMeta(id = "act1", senderId = "uid_evan", createdAtMillis = 12_000L),
            ),
            nowMillis = 12_100L,
        )
        RealtimeBadgeStore.updateRoomMessages(
            userId = "uid_me",
            roomId = "dm_uid_me_uid_dina",
            messages = listOf(
                BadgeChatMessageMeta(id = "dm1", senderId = "uid_dina", createdAtMillis = 13_000L),
            ),
            nowMillis = 13_100L,
        )
        assertEquals(4, RealtimeBadgeStore.unreadChatTotalFor("uid_me"))
        assertEquals(2, RealtimeBadgeStore.unreadCountForRoom("uid_me", "group_basket_arsip"))

        RealtimeBadgeStore.clearChatRoomAfterDeleteOrLeave(
            userId = "uid_me",
            roomId = "group_basket_arsip",
            clearedAtMillis = 15_000L,
        )

        assertEquals(0, RealtimeBadgeStore.unreadCountForRoom("uid_me", "group_basket_arsip"))
        assertEquals(1, RealtimeBadgeStore.unreadCountForRoom("uid_me", "group_lari_aktif"))
        assertEquals(1, RealtimeBadgeStore.unreadCountForRoom("uid_me", "dm_uid_me_uid_dina"))
        assertEquals(2, RealtimeBadgeStore.unreadChatTotalFor("uid_me"))
    }

    @Test
    fun countUnreadChatMessagesWithHistoryCutoffOffIgnoresMessagesBeforeCutoff() {
        val messages = listOf(
            BadgeChatMessageMeta(id = "old1", senderId = "uid_admin", createdAtMillis = 10_000L),
            BadgeChatMessageMeta(id = "old2", senderId = "uid_dina", createdAtMillis = 19_999L),
            BadgeChatMessageMeta(id = "atCutoff", senderId = "uid_dina", createdAtMillis = 20_000L),
            BadgeChatMessageMeta(id = "afterCutoff", senderId = "uid_admin", createdAtMillis = 25_000L),
            BadgeChatMessageMeta(id = "mineAfter", senderId = "uid_me", createdAtMillis = 21_000L),
        )

        // Dengan historyVisibleFromMillis = 20_000L, pesan < 20_000L diabaikan.
        // Karena user mengirim mineAfter pada 21_000L, hanya afterCutoff (25_000L) yang belum dibaca.
        val unreadWithMyReply = countUnreadChatMessages(
            messages = messages,
            currentUserId = "uid_me",
            persistedLastReadMillis = 0L,
            historyVisibleFromMillis = 20_000L,
            hasHistoryFullReset = false,
        )
        assertEquals(1, unreadWithMyReply)

        // Tanpa balasan diri sendiri, tepat pada cutoff (>= 20_000L) dan setelah cutoff dihitung (2 pesan).
        val unreadWithoutMyReply = countUnreadChatMessages(
            messages = messages.filterNot { it.senderId == "uid_me" },
            currentUserId = "uid_me",
            persistedLastReadMillis = 0L,
            historyVisibleFromMillis = 20_000L,
            hasHistoryFullReset = false,
        )
        assertEquals(2, unreadWithoutMyReply)
    }

    @Test
    fun countUnreadChatMessagesWithHistoryFullResetIgnoresLegacyDeletedAt() {
        val messages = listOf(
            BadgeChatMessageMeta(id = "m1", senderId = "uid_admin", createdAtMillis = 5_000L),
            BadgeChatMessageMeta(id = "m2", senderId = "uid_dina", createdAtMillis = 12_000L),
            BadgeChatMessageMeta(id = "m3", senderId = "uid_admin", createdAtMillis = 18_000L),
        )

        // Tanpa full reset, deletedAtMillis = 20_000L menyembunyikan seluruh pesan <= 20_000L.
        assertEquals(
            0,
            countUnreadChatMessages(
                messages = messages,
                currentUserId = "uid_me",
                persistedLastReadMillis = 10_000L,
                deletedAtMillis = 20_000L,
                historyVisibleFromMillis = 0L,
                hasHistoryFullReset = false,
            ),
        )

        // Dengan hasHistoryFullReset = true (re-add ON), deletedAtMillis lama diabaikan sehingga
        // pesan setelah persistedLastReadMillis (12_000L & 18_000L) tetap terhitung unread.
        assertEquals(
            2,
            countUnreadChatMessages(
                messages = messages,
                currentUserId = "uid_me",
                persistedLastReadMillis = 10_000L,
                deletedAtMillis = 20_000L,
                historyVisibleFromMillis = 0L,
                hasHistoryFullReset = true,
            ),
        )
    }

    @Test
    fun updateRoomHistoryVisibilityPersistsPerRoomAndClearsOnDeleteOrLeaveAndReset() {
        RealtimeBadgeStore.bindUser(userId = "uid_me")

        val roomA = "group_cutoff_a"
        val roomB = "group_reset_b"

        // Set pesan untuk kedua room terlebih dahulu
        RealtimeBadgeStore.updateRoomMessages(
            userId = "uid_me",
            roomId = roomA,
            messages = listOf(
                BadgeChatMessageMeta(id = "a_old", senderId = "uid_admin", createdAtMillis = 10_000L),
                BadgeChatMessageMeta(id = "a_new", senderId = "uid_admin", createdAtMillis = 30_000L),
            ),
            nowMillis = 30_100L,
        )
        RealtimeBadgeStore.updateRoomDeletedAt(
            userId = "uid_me",
            roomId = roomB,
            deletedAtMillis = 25_000L,
        )
        RealtimeBadgeStore.updateRoomMessages(
            userId = "uid_me",
            roomId = roomB,
            messages = listOf(
                BadgeChatMessageMeta(id = "b_old", senderId = "uid_dina", createdAtMillis = 15_000L),
                BadgeChatMessageMeta(id = "b_mid", senderId = "uid_dina", createdAtMillis = 20_000L),
            ),
            nowMillis = 26_000L,
        )

        assertEquals(2, RealtimeBadgeStore.unreadCountForRoom("uid_me", roomA))
        assertEquals(0, RealtimeBadgeStore.unreadCountForRoom("uid_me", roomB))

        // Aktifkan cutoff OFF pada roomA (20_000L) dan full reset ON pada roomB
        RealtimeBadgeStore.updateRoomHistoryVisibility(
            userId = "uid_me",
            roomId = roomA,
            historyVisibleFromMillis = 20_000L,
            hasHistoryFullReset = false,
        )
        RealtimeBadgeStore.updateRoomHistoryVisibility(
            userId = "uid_me",
            roomId = roomB,
            historyVisibleFromMillis = 0L,
            hasHistoryFullReset = true,
        )

        assertEquals(20_000L, RealtimeBadgeStore.historyVisibleFromMillisForRoom("uid_me", roomA))
        assertFalse(RealtimeBadgeStore.hasHistoryFullResetForRoom("uid_me", roomA))
        assertEquals(1, RealtimeBadgeStore.unreadCountForRoom("uid_me", roomA))

        assertEquals(0L, RealtimeBadgeStore.historyVisibleFromMillisForRoom("uid_me", roomB))
        assertTrue(RealtimeBadgeStore.hasHistoryFullResetForRoom("uid_me", roomB))
        assertEquals(2, RealtimeBadgeStore.unreadCountForRoom("uid_me", roomB))
        assertEquals(3, RealtimeBadgeStore.unreadChatTotalFor("uid_me"))

        // clearChatRoomAfterDeleteOrLeave membersihkan metadata history room target saja
        RealtimeBadgeStore.clearChatRoomAfterDeleteOrLeave(
            userId = "uid_me",
            roomId = roomA,
            clearedAtMillis = 35_000L,
        )
        assertEquals(0L, RealtimeBadgeStore.historyVisibleFromMillisForRoom("uid_me", roomA))
        assertFalse(RealtimeBadgeStore.hasHistoryFullResetForRoom("uid_me", roomA))
        assertTrue(RealtimeBadgeStore.hasHistoryFullResetForRoom("uid_me", roomB))

        // reset() membersihkan seluruh state history visibility
        RealtimeBadgeStore.reset()
        assertEquals(0L, RealtimeBadgeStore.historyVisibleFromMillisForRoom("uid_me", roomB))
        assertFalse(RealtimeBadgeStore.hasHistoryFullResetForRoom("uid_me", roomB))
    }
}
