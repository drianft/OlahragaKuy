package com.example.olahragakuy.pages.posts

import com.example.olahragakuy.ui.components.computeAutoSnapTargetOffsetPx
import com.example.olahragakuy.ui.components.computeAutoSnapTargetProgress
import com.example.olahragakuy.ui.components.computeStickySubHeaderTranslationYPx
import com.example.olahragakuy.ui.components.isListScrollable
import com.example.olahragakuy.ui.components.shouldEnableFeedScrollHide
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UserPresenceAndChatUiLogicTest {

    private val utcTimeZone: TimeZone = TimeZone.getTimeZone("UTC")

    private fun utcMillis(
        year: Int,
        monthZeroBased: Int,
        dayOfMonth: Int,
        hourOfDay: Int = 0,
        minute: Int = 0,
        second: Int = 0,
    ): Long = Calendar.getInstance(utcTimeZone).apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, monthZeroBased)
        set(Calendar.DAY_OF_MONTH, dayOfMonth)
        set(Calendar.HOUR_OF_DAY, hourOfDay)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, second)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    // =========================================================================
    // 1. Presence Online/Offline (UserPresenceManager.kt)
    // =========================================================================

    @Test
    fun isUserPresenceOnlineReturnsFalseWhenFlagIsFalseEvenIfRecentlyActive() {
        val now = 1_750_000_000_000L
        assertFalse(
            isUserPresenceOnline(
                isOnlineFlag = false,
                lastActiveAtMillis = now,
                nowMillis = now,
            ),
        )
        assertFalse(
            isUserPresenceOnline(
                isOnlineFlag = false,
                lastActiveAtMillis = now - 1_000L,
                nowMillis = now,
            ),
        )
    }

    @Test
    fun isUserPresenceOnlineReturnsFalseWhenLastActiveTimestampMissingOrNonPositive() {
        val now = 1_750_000_000_000L
        assertFalse(
            isUserPresenceOnline(
                isOnlineFlag = true,
                lastActiveAtMillis = 0L,
                nowMillis = now,
            ),
        )
        assertFalse(
            isUserPresenceOnline(
                isOnlineFlag = true,
                lastActiveAtMillis = -5_000L,
                nowMillis = now,
            ),
        )
    }

    @Test
    fun isUserPresenceOnlineReturnsTrueWithinTtlAndFalseAfterTtlExpiry() {
        val lastActive = 1_750_000_000_000L

        // Dalam rentang TTL 90_000 ms (0 ms, 45 detik, tepat 90 detik)
        assertTrue(isUserPresenceOnline(true, lastActive, lastActive))
        assertTrue(isUserPresenceOnline(true, lastActive, lastActive + PRESENCE_HEARTBEAT_INTERVAL_MS))
        assertTrue(isUserPresenceOnline(true, lastActive, lastActive + PRESENCE_ONLINE_TTL_MS))

        // Melewati TTL (90_001 ms & 5 menit — skenario force-close / hilang sinyal)
        assertFalse(isUserPresenceOnline(true, lastActive, lastActive + PRESENCE_ONLINE_TTL_MS + 1L))
        assertFalse(isUserPresenceOnline(true, lastActive, lastActive + 5 * 60_000L))
    }

    @Test
    fun isUserPresenceOnlineToleratesSmallNegativeClockSkewWhenOnlineFlagTrue() {
        val serverTimestamp = 1_750_000_010_000L
        val slightlyBehindClientClock = serverTimestamp - 3_000L

        assertTrue(
            isUserPresenceOnline(
                isOnlineFlag = true,
                lastActiveAtMillis = serverTimestamp,
                nowMillis = slightlyBehindClientClock,
            ),
        )
    }

    @Test
    fun formatDirectChatPresenceLabelOnlyReturnsOnlineOrOfflineWithoutLastSeen() {
        assertEquals("Online", formatDirectChatPresenceLabel(true))
        assertEquals("Offline", formatDirectChatPresenceLabel(false))
        assertFalse(formatDirectChatPresenceLabel(false).contains(":"))
        assertFalse(formatDirectChatPresenceLabel(false).lowercase().contains("terakhir"))
    }

    // =========================================================================
    // 2. Auto-Scroll, Timeline Grouping & Payload Komunitas (ChatScreen.kt)
    // =========================================================================

    @Test
    fun shouldAutoScrollOnIncomingMessageFollowsNearBottomThreshold() {
        // Daftar kosong/pendek atau belum ada item terlihat
        assertTrue(shouldAutoScrollOnIncomingMessage(lastVisibleIndex = null, totalItemsCount = 0))
        assertTrue(shouldAutoScrollOnIncomingMessage(lastVisibleIndex = 0, totalItemsCount = 1))
        assertTrue(shouldAutoScrollOnIncomingMessage(lastVisibleIndex = null, totalItemsCount = 12))

        // Item terakhir (indeks 9 dari 10) dan dalam ambang batas thresholdItems = 2 (indeks 7, 8, 9)
        assertTrue(shouldAutoScrollOnIncomingMessage(lastVisibleIndex = 9, totalItemsCount = 10, thresholdItems = 2))
        assertTrue(shouldAutoScrollOnIncomingMessage(lastVisibleIndex = 8, totalItemsCount = 10, thresholdItems = 2))
        assertTrue(shouldAutoScrollOnIncomingMessage(lastVisibleIndex = 7, totalItemsCount = 10, thresholdItems = 2))

        // User sedang scroll jauh ke atas membaca riwayat lama
        assertFalse(shouldAutoScrollOnIncomingMessage(lastVisibleIndex = 6, totalItemsCount = 10, thresholdItems = 2))
        assertFalse(shouldAutoScrollOnIncomingMessage(lastVisibleIndex = 0, totalItemsCount = 10, thresholdItems = 2))
    }

    @Test
    fun formatChatDateSeparatorLabelFormatsTodayYesterdayAndOlderDatesDeterministically() {
        val nowUtc = utcMillis(2026, Calendar.JUNE, 15, hourOfDay = 14, minute = 30)
        val sameDayMorning = utcMillis(2026, Calendar.JUNE, 15, hourOfDay = 7, minute = 5)
        val yesterdayEvening = utcMillis(2026, Calendar.JUNE, 14, hourOfDay = 21, minute = 45)
        val olderDate = utcMillis(2026, Calendar.JUNE, 10, hourOfDay = 9, minute = 0)

        assertEquals(
            "Hari ini",
            formatChatDateSeparatorLabel(sameDayMorning, nowUtc, utcTimeZone),
        )
        assertEquals(
            "Kemarin",
            formatChatDateSeparatorLabel(yesterdayEvening, nowUtc, utcTimeZone),
        )

        val olderLabel = formatChatDateSeparatorLabel(olderDate, nowUtc, utcTimeZone)
        assertFalse(olderLabel == "Hari ini")
        assertFalse(olderLabel == "Kemarin")
        assertTrue(olderLabel.contains("10"))
        assertTrue(olderLabel.contains("2026"))
    }

    @Test
    fun buildChatTimelineItemsInsertsDateSeparatorsAndGroupsConsecutiveMessagesAccurately() {
        assertTrue(buildChatTimelineItems(emptyList(), nowMillis = 0L, timeZone = utcTimeZone).isEmpty())

        val nowUtc = utcMillis(2026, Calendar.JUNE, 15, hourOfDay = 15, minute = 0)
        val yesterdayMsgTime = utcMillis(2026, Calendar.JUNE, 14, hourOfDay = 20, minute = 0)
        val todayBase = utcMillis(2026, Calendar.JUNE, 15, hourOfDay = 10, minute = 0)

        val messages = listOf(
            // Hari Kemarin (1 pesan tunggal dari uid_budi)
            ChatMessageUiModel(
                id = "m1",
                senderId = "uid_budi",
                senderName = "Budi",
                text = "Besok jadi jogging?",
                timeText = "20:00",
                isFromMe = false,
                createdAtMillis = yesterdayMsgTime,
            ),
            // Hari Ini: 3 pesan beruntun dari uid_me dalam rentang <= 3 menit (0m, +1m, +2m)
            ChatMessageUiModel(
                id = "m2",
                senderId = "uid_me",
                senderName = "Saya",
                text = "Jadi dong!",
                timeText = "10:00",
                isFromMe = true,
                createdAtMillis = todayBase,
            ),
            ChatMessageUiModel(
                id = "m3",
                senderId = "uid_me",
                senderName = "Saya",
                text = "Ketemu jam 6 pagi ya",
                timeText = "10:01",
                isFromMe = true,
                createdAtMillis = todayBase + 60_000L,
            ),
            ChatMessageUiModel(
                id = "m4",
                senderId = "uid_me",
                senderName = "Saya",
                text = "Bawa air minum juga",
                timeText = "10:02",
                isFromMe = true,
                createdAtMillis = todayBase + 120_000L,
            ),
            // Hari Ini: pengirim sama (uid_me) tetapi selisih > 3 menit (+6 menit dari m4) -> pecah grup
            ChatMessageUiModel(
                id = "m5",
                senderId = "uid_me",
                senderName = "Saya",
                text = "Aku sudah di jalan",
                timeText = "10:08",
                isFromMe = true,
                createdAtMillis = todayBase + 8 * 60_000L,
            ),
            // Hari Ini: pengirim berganti ke uid_budi dalam 1 menit -> pecah grup
            ChatMessageUiModel(
                id = "m6",
                senderId = "uid_budi",
                senderName = "Budi",
                text = "Oke meluncur!",
                timeText = "10:09",
                isFromMe = false,
                createdAtMillis = todayBase + 9 * 60_000L,
            ),
        )

        val timeline = buildChatTimelineItems(
            messages = messages,
            nowMillis = nowUtc,
            timeZone = utcTimeZone,
        )

        // Ekspektasi 8 item: Sep(Kemarin), m1, Sep(Hari ini), m2, m3, m4, m5, m6
        assertEquals(8, timeline.size)

        val sepYesterday = timeline[0] as ChatTimelineItem.DateSeparator
        assertEquals("Kemarin", sepYesterday.label)

        val entry1 = timeline[1] as ChatTimelineItem.MessageEntry
        assertEquals("m1", entry1.message.id)
        assertTrue(entry1.isFirstInGroup)
        assertTrue(entry1.isLastInGroup)

        val sepToday = timeline[2] as ChatTimelineItem.DateSeparator
        assertEquals("Hari ini", sepToday.label)

        // Grup beruntun m2 -> m3 -> m4
        val entry2 = timeline[3] as ChatTimelineItem.MessageEntry
        assertEquals("m2", entry2.message.id)
        assertTrue(entry2.isFirstInGroup)
        assertFalse(entry2.isLastInGroup)

        val entry3 = timeline[4] as ChatTimelineItem.MessageEntry
        assertEquals("m3", entry3.message.id)
        assertFalse(entry3.isFirstInGroup)
        assertFalse(entry3.isLastInGroup)

        val entry4 = timeline[5] as ChatTimelineItem.MessageEntry
        assertEquals("m4", entry4.message.id)
        assertFalse(entry4.isFirstInGroup)
        assertTrue(entry4.isLastInGroup)

        // Pecah karena selisih waktu > 3 menit
        val entry5 = timeline[6] as ChatTimelineItem.MessageEntry
        assertEquals("m5", entry5.message.id)
        assertTrue(entry5.isFirstInGroup)
        assertTrue(entry5.isLastInGroup)

        // Pecah karena pergantian pengirim
        val entry6 = timeline[7] as ChatTimelineItem.MessageEntry
        assertEquals("m6", entry6.message.id)
        assertTrue(entry6.isFirstInGroup)
        assertTrue(entry6.isLastInGroup)
    }

    @Test
    fun buildChatRoomFirestorePayloadIncludesOwnerIdForGroupsAndExcludesRestrictedFieldsForDm() {
        val groupPayloadExplicitOwner = buildChatRoomFirestorePayload(
            name = "Komunitas Lari Pagi",
            isGroup = true,
            statusOrMembers = "3 anggota",
            lastMessage = "Halo semua!",
            dateLabel = "Baru saja",
            participantIds = listOf("uid_creator", "uid_admin", "uid_member"),
            participantNames = listOf("Rina", "Andi", "Budi"),
            updatedAt = 123_456L,
            createdBy = "uid_creator",
            adminIds = listOf("uid_creator", "uid_admin"),
            ownerId = "uid_creator",
        )
        assertEquals("uid_creator", groupPayloadExplicitOwner["ownerId"])
        assertEquals("uid_creator", groupPayloadExplicitOwner["createdBy"])
        assertEquals(listOf("uid_creator", "uid_admin"), groupPayloadExplicitOwner["adminIds"])

        // Fallback ownerId ke createdBy bila ownerId tidak diisi
        val groupPayloadFallbackOwner = buildChatRoomFirestorePayload(
            name = "Komunitas Sepeda",
            isGroup = true,
            statusOrMembers = "2 anggota",
            lastMessage = "",
            dateLabel = "Baru saja",
            participantIds = listOf("uid_creator", "uid_member"),
            participantNames = listOf("Rina", "Budi"),
            updatedAt = 123_456L,
            createdBy = "uid_creator",
            adminIds = listOf("uid_creator"),
        )
        assertEquals("uid_creator", groupPayloadFallbackOwner["ownerId"])
        assertEquals("uid_creator", groupPayloadFallbackOwner["createdBy"])

        // DM tidak boleh menyertakan field khusus komunitas/lifecycle terlarang
        val dmPayload = buildChatRoomFirestorePayload(
            name = "Andi",
            isGroup = false,
            statusOrMembers = "Terhubung",
            lastMessage = "Hai!",
            dateLabel = "Baru saja",
            participantIds = listOf("uid_me", "uid_andi"),
            participantNames = listOf("Rina", "Andi"),
            updatedAt = 123_456L,
            createdBy = "uid_me",
            adminIds = listOf("uid_me"),
            ownerId = "uid_me",
        )
        assertFalse("ownerId" in dmPayload)
        assertFalse("createdBy" in dmPayload)
        assertFalse("adminIds" in dmPayload)
        assertFalse("removedAtByUser" in dmPayload)
        assertFalse("historyVisibleFromByUser" in dmPayload)
    }

    // =========================================================================
    // 3. Sticky Sub-Header Scroll State (HomeFeedScrollState.kt)
    // =========================================================================

    @Test
    fun computeStickySubHeaderTranslationYPxComputesExactOffsetAndClampsOutOfRangeValues() {
        assertEquals(
            0f,
            computeStickySubHeaderTranslationYPx(hiddenProgress = 0f, topBarContentHeightPx = 162f),
            0.0001f,
        )
        assertEquals(
            -81f,
            computeStickySubHeaderTranslationYPx(hiddenProgress = 0.5f, topBarContentHeightPx = 162f),
            0.0001f,
        )
        assertEquals(
            -162f,
            computeStickySubHeaderTranslationYPx(hiddenProgress = 1f, topBarContentHeightPx = 162f),
            0.0001f,
        )

        // Clamp aman untuk input di luar batas
        assertEquals(
            0f,
            computeStickySubHeaderTranslationYPx(hiddenProgress = -0.4f, topBarContentHeightPx = 162f),
            0.0001f,
        )
        assertEquals(
            -162f,
            computeStickySubHeaderTranslationYPx(hiddenProgress = 1.75f, topBarContentHeightPx = 162f),
            0.0001f,
        )
        assertEquals(
            0f,
            computeStickySubHeaderTranslationYPx(hiddenProgress = 0.6f, topBarContentHeightPx = -50f),
            0.0001f,
        )
    }

    // =========================================================================
    // 4. Auto-Snap Hide/Show Scroll State (HomeFeedScrollState.kt)
    // =========================================================================

    @Test
    fun computeAutoSnapTargetProgressSnapsByHalfThresholdWhenAllowedAndNotAtTop() {
        // Di bawah 0.5f -> snap kembali tampil penuh (0f)
        assertEquals(
            0f,
            computeAutoSnapTargetProgress(hiddenProgress = 0.49f, isAtTop = false),
            0.0001f,
        )
        // Tepat di ambang 0.5f -> snap sembunyi penuh (1f)
        assertEquals(
            1f,
            computeAutoSnapTargetProgress(hiddenProgress = 0.5f, isAtTop = false),
            0.0001f,
        )
        // Di atas 0.5f -> snap sembunyi penuh (1f)
        assertEquals(
            1f,
            computeAutoSnapTargetProgress(hiddenProgress = 0.78f, isAtTop = false),
            0.0001f,
        )
    }

    @Test
    fun computeAutoSnapTargetProgressRespectsTopAndScrollHideDisabledGuards() {
        // Guard puncak list: selalu tampil penuh (0f) meski hiddenProgress tinggi
        assertEquals(
            0f,
            computeAutoSnapTargetProgress(hiddenProgress = 0.85f, isAtTop = true),
            0.0001f,
        )
        // Guard scroll-hide ditahan: selalu tampil penuh (0f) meski tidak di puncak
        assertEquals(
            0f,
            computeAutoSnapTargetProgress(
                hiddenProgress = 0.9f,
                isAtTop = false,
                isScrollHideEnabled = false,
            ),
            0.0001f,
        )
    }

    @Test
    fun computeAutoSnapTargetOffsetPxHandlesThresholdsGuardsAndSafeClamping() {
        val scrollRange = 200f

        assertEquals(
            0f,
            computeAutoSnapTargetOffsetPx(
                currentOffsetPx = 98f, // 0.49f < 0.5f
                scrollRangePx = scrollRange,
                isAtTop = false,
            ),
            0.0001f,
        )
        assertEquals(
            scrollRange,
            computeAutoSnapTargetOffsetPx(
                currentOffsetPx = 100f, // 0.5f >= 0.5f
                scrollRangePx = scrollRange,
                isAtTop = false,
            ),
            0.0001f,
        )
        assertEquals(
            scrollRange,
            computeAutoSnapTargetOffsetPx(
                currentOffsetPx = 156f, // 0.78f > 0.5f
                scrollRangePx = scrollRange,
                isAtTop = false,
            ),
            0.0001f,
        )
        // Guard isAtTop & isScrollHideEnabled
        assertEquals(
            0f,
            computeAutoSnapTargetOffsetPx(
                currentOffsetPx = 170f,
                scrollRangePx = scrollRange,
                isAtTop = true,
            ),
            0.0001f,
        )
        assertEquals(
            0f,
            computeAutoSnapTargetOffsetPx(
                currentOffsetPx = 180f,
                scrollRangePx = scrollRange,
                isAtTop = false,
                isScrollHideEnabled = false,
            ),
            0.0001f,
        )

        // Clamp & batas aman: scrollRange <= 0, offset negatif, offset melebihi scrollRange
        assertEquals(
            0f,
            computeAutoSnapTargetOffsetPx(
                currentOffsetPx = 100f,
                scrollRangePx = 0f,
                isAtTop = false,
            ),
            0.0001f,
        )
        assertEquals(
            0f,
            computeAutoSnapTargetOffsetPx(
                currentOffsetPx = 100f,
                scrollRangePx = -50f,
                isAtTop = false,
            ),
            0.0001f,
        )
        assertEquals(
            0f,
            computeAutoSnapTargetOffsetPx(
                currentOffsetPx = -40f,
                scrollRangePx = scrollRange,
                isAtTop = false,
            ),
            0.0001f,
        )
        assertEquals(
            scrollRange,
            computeAutoSnapTargetOffsetPx(
                currentOffsetPx = 350f,
                scrollRangePx = scrollRange,
                isAtTop = false,
            ),
            0.0001f,
        )
    }

    // =========================================================================
    // 5. Guard Scroll-Hide Daftar Pendek (HomeFeedScrollState.kt - Fase 3.2)
    // =========================================================================

    @Test
    fun isListScrollableAndShouldEnableFeedScrollHideGuardShortListsAndLockState() {
        // Daftar pendek: tidak bisa scroll ke depan maupun ke belakang
        assertFalse(isListScrollable(canScrollForward = false, canScrollBackward = false))
        assertFalse(
            shouldEnableFeedScrollHide(
                canScrollForward = false,
                canScrollBackward = false,
                isLocked = false,
            ),
        )
        assertFalse(
            shouldEnableFeedScrollHide(
                canScrollForward = false,
                canScrollBackward = false,
                isLocked = true,
            ),
        )

        // Daftar scrollable (hanya forward, hanya backward, atau keduanya)
        val scrollablePairs = listOf(
            true to false,
            false to true,
            true to true,
        )
        scrollablePairs.forEach { (forward, backward) ->
            assertTrue(isListScrollable(canScrollForward = forward, canScrollBackward = backward))
            assertTrue(
                shouldEnableFeedScrollHide(
                    canScrollForward = forward,
                    canScrollBackward = backward,
                    isLocked = false,
                ),
            )
            assertFalse(
                shouldEnableFeedScrollHide(
                    canScrollForward = forward,
                    canScrollBackward = backward,
                    isLocked = true,
                ),
            )
        }
    }

    // =========================================================================
    // 6. Batas Caption 500 Karakter & Live Counter (PostHelpers.kt - Fase 3.2)
    // =========================================================================

    @Test
    fun postCaptionConstantsAndValidationRespect500CharacterLimit() {
        assertEquals(500, POST_CAPTION_MAX_LENGTH)
        assertEquals(450, POST_CAPTION_WARNING_THRESHOLD)
        assertEquals(3, FEED_CAPTION_MAX_LINES)

        assertFalse(isValidPostCaption(""))
        assertFalse(isValidPostCaption("   \n\t  "))
        assertTrue(isValidPostCaption("A"))
        assertTrue(isValidPostCaption("  Lari pagi 5K  "))
        assertTrue(isValidPostCaption("a".repeat(POST_CAPTION_MAX_LENGTH)))
        assertTrue(isValidPostCaption("  ${"a".repeat(POST_CAPTION_MAX_LENGTH)}  "))
        assertFalse(isValidPostCaption("a".repeat(POST_CAPTION_MAX_LENGTH + 1)))
        assertFalse(isValidPostCaption("a", maxLength = 0))
    }

    @Test
    fun clampPostCaptionInputCapsNormalInputAndAllowsTrimmingLegacyOverlongCaption() {
        // Input normal <= 500 diterima utuh
        assertEquals("Lari sore", clampPostCaptionInput(previous = "Lari", next = "Lari sore"))
        val exact500 = "x".repeat(POST_CAPTION_MAX_LENGTH)
        assertEquals(exact500, clampPostCaptionInput(previous = "", next = exact500))

        // Paste teks > 500 dari kondisi normal dipotong tepat ke 500 karakter
        val pasted600 = "p".repeat(600)
        val clamped = clampPostCaptionInput(previous = "awal", next = pasted600)
        assertEquals(POST_CAPTION_MAX_LENGTH, clamped.length)
        assertEquals("p".repeat(POST_CAPTION_MAX_LENGTH), clamped)

        // Post legacy 620 karakter: boleh dikurangi ke 580 karakter, tidak boleh ditambah ke 625 karakter
        val legacy620 = "L".repeat(620)
        val trimmedTo580 = "L".repeat(580)
        val expandedTo625 = "L".repeat(625)
        assertEquals(trimmedTo580, clampPostCaptionInput(previous = legacy620, next = trimmedTo580))
        assertEquals(legacy620, clampPostCaptionInput(previous = legacy620, next = expandedTo625))

        // Begitu post legacy sudah dikurangi ke <= 500, kembali patuh ke batas 500
        val reducedTo490 = "L".repeat(490)
        assertEquals(reducedTo490, clampPostCaptionInput(previous = legacy620, next = reducedTo490))
        assertEquals(
            POST_CAPTION_MAX_LENGTH,
            clampPostCaptionInput(previous = reducedTo490, next = "L".repeat(515)).length,
        )
    }

    @Test
    fun resolveCaptionCounterSeverityMatchesNormalNearAndLimitBounds() {
        assertEquals(CaptionCounterSeverity.NORMAL, resolveCaptionCounterSeverity(0))
        assertEquals(CaptionCounterSeverity.NORMAL, resolveCaptionCounterSeverity(120))
        assertEquals(CaptionCounterSeverity.NORMAL, resolveCaptionCounterSeverity(449))

        assertEquals(CaptionCounterSeverity.NEAR_LIMIT, resolveCaptionCounterSeverity(450))
        assertEquals(CaptionCounterSeverity.NEAR_LIMIT, resolveCaptionCounterSeverity(499))

        assertEquals(CaptionCounterSeverity.AT_OR_OVER_LIMIT, resolveCaptionCounterSeverity(500))
        assertEquals(CaptionCounterSeverity.AT_OR_OVER_LIMIT, resolveCaptionCounterSeverity(620))
    }
}
