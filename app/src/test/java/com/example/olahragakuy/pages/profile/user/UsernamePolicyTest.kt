package com.example.olahragakuy.pages.profile.user

import com.example.olahragakuy.pages.posts.PostUiModel
import com.example.olahragakuy.pages.posts.SearchAccountItem
import com.example.olahragakuy.pages.posts.buildSearchKeywords
import com.example.olahragakuy.pages.posts.filterSearchAccounts
import com.example.olahragakuy.pages.posts.formatCompactPostTime
import com.example.olahragakuy.pages.posts.matchesPostQuery
import com.example.olahragakuy.pages.posts.matchesSearchAccountQuery
import com.example.olahragakuy.pages.posts.parseSearchAccountItem
import com.example.olahragakuy.ui.components.computeHiddenProgress
import com.example.olahragakuy.ui.components.computeNextScrollOffsetPx
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class UsernamePolicyTest {

    // -------------------------------------------------------------------------
    // 1. Display Name (normalizeDisplayName & validateDisplayName)
    // -------------------------------------------------------------------------

    @Test
    fun normalizeDisplayName_collapsesSpacesAndPreservesCase() {
        assertEquals("Raka Pratama", normalizeDisplayName("  Raka   Pratama  "))
        assertEquals("A", normalizeDisplayName(" A "))
        assertEquals("", normalizeDisplayName("   \t\n  "))
    }

    @Test
    fun validateDisplayName_accepts1To50CharsWithSpacesAndMixedCase() {
        assertNull(validateDisplayName("A"))
        assertNull(validateDisplayName("Raka Pratama"))
        assertNull(validateDisplayName("a".repeat(DISPLAY_NAME_MAX_LENGTH)))
    }

    @Test
    fun validateDisplayName_rejectsBlankAndOver50Chars() {
        assertNotNull(validateDisplayName(""))
        assertNotNull(validateDisplayName("     "))
        assertNotNull(validateDisplayName("a".repeat(DISPLAY_NAME_MAX_LENGTH + 1)))
    }

    // -------------------------------------------------------------------------
    // 2. Username (normalizeUsername, isValidUsernameFormat, validateUsername)
    // -------------------------------------------------------------------------

    @Test
    fun normalizeUsername_stripsLeadingAtAndLowercases() {
        assertEquals("raka.lari_01", normalizeUsername("  @Raka.Lari_01  "))
        assertEquals("bibi", normalizeUsername("BiBi"))
        assertEquals("", normalizeUsername("  @  "))
    }

    @Test
    fun validateUsername_accepts3To24AllowedChars() {
        assertNull(validateUsername("abc"))
        assertNull(validateUsername("@raka.lari_01"))
        assertNull(validateUsername("a".repeat(USERNAME_MAX_LENGTH)))
        assertTrue(isValidUsernameFormat("user_01.fit"))
    }

    @Test
    fun validateUsername_rejectsInvalidLengthsAndCharacters() {
        assertNotNull(validateUsername(""))
        assertNotNull(validateUsername("ab"))
        assertNotNull(validateUsername("a".repeat(USERNAME_MAX_LENGTH + 1)))
        assertNotNull(validateUsername("raka lari"))
        assertNotNull(validateUsername("raka-lari"))
        assertNotNull(validateUsername("raka!lari"))
        assertNotNull(validateUsername("raka@lari"))
        assertNotNull(validateUsername(".raka"))
        assertNotNull(validateUsername("raka."))
        assertNotNull(validateUsername("raka..lari"))

        assertFalse(isValidUsernameFormat("ab"))
        assertFalse(isValidUsernameFormat(".raka"))
        assertFalse(isValidUsernameFormat("raka."))
        assertFalse(isValidUsernameFormat("raka..lari"))
        assertFalse(isValidUsernameFormat("raka-lari"))
        assertFalse(isValidUsernameFormat("Raka"))
    }

    // -------------------------------------------------------------------------
    // 3. Auto-generation (suggestUsernameBaseFromName & buildUsernameCandidateWithSuffix)
    // -------------------------------------------------------------------------

    @Test
    fun suggestUsernameBaseFromName_sanitizesNamesEmailsAndShortInputs() {
        assertEquals("raka_pratama", suggestUsernameBaseFromName("Raka Pratama"))
        assertEquals("nadia.fit", suggestUsernameBaseFromName("Nadia.Fit@example.com"))
        assertEquals("pengguna", suggestUsernameBaseFromName("   "))
        assertEquals("pengguna", suggestUsernameBaseFromName("!!!"))

        val singleChar = suggestUsernameBaseFromName("A")
        assertTrue(isValidUsernameFormat(singleChar))
        assertTrue(singleChar.length >= USERNAME_MIN_LENGTH)

        val twoChars = suggestUsernameBaseFromName("Al")
        assertTrue(isValidUsernameFormat(twoChars))
        assertTrue(twoChars.length >= USERNAME_MIN_LENGTH)

        val veryLong = suggestUsernameBaseFromName("Nama Pengguna Yang Sangat Panjang Sekali 12345")
        assertTrue(isValidUsernameFormat(veryLong))
        assertTrue(veryLong.length <= USERNAME_MAX_LENGTH)
        assertFalse(veryLong.endsWith('.'))
    }

    @Test
    fun buildUsernameCandidateWithSuffix_keepsValidFormatAndMaxLength() {
        val candidate = buildUsernameCandidateWithSuffix("Raka Pratama", "42")
        assertEquals("raka_pratama_42", candidate)
        assertTrue(isValidUsernameFormat(candidate))

        val longBaseWithSuffix = buildUsernameCandidateWithSuffix(
            base = "pengguna.olahraga.sangat.panjang.sekali",
            suffix = "9876",
        )
        assertTrue(isValidUsernameFormat(longBaseWithSuffix))
        assertTrue(longBaseWithSuffix.length <= USERNAME_MAX_LENGTH)
        assertTrue(longBaseWithSuffix.endsWith("_9876"))
        assertFalse(longBaseWithSuffix.endsWith('.'))
    }

    // -------------------------------------------------------------------------
    // 4. Fallback & Handle formatting (resolveSafeUsernameFallback & formatUsernameHandle)
    // -------------------------------------------------------------------------

    @Test
    fun resolveSafeUsernameFallback_andFormatUsernameHandle_preventDoubleAtAndSupportLegacyDocs() {
        assertEquals(
            "raka.lari",
            resolveSafeUsernameFallback(rawUsername = "@Raka.Lari", rawDisplayName = "Raka Pratama"),
        )
        assertEquals(
            "raka_pratama",
            resolveSafeUsernameFallback(rawUsername = null, rawDisplayName = "Raka Pratama"),
        )
        assertEquals(
            "budi_santoso",
            resolveSafeUsernameFallback(rawUsername = "Budi Santoso", rawDisplayName = "Budi Santoso"),
        )
        assertEquals(
            "nadia",
            resolveSafeUsernameFallback(rawUsername = null, rawDisplayName = null, rawEmail = "nadia@mail.com"),
        )
        assertEquals(
            "pengguna",
            resolveSafeUsernameFallback(rawUsername = null, rawDisplayName = null, rawEmail = null),
        )

        assertEquals("@raka.lari", formatUsernameHandle("@@Raka.Lari", "Raka Pratama"))
        assertEquals("@raka.lari", formatUsernameHandle("@Raka.Lari", "Raka Pratama"))
        assertEquals("@raka_pratama", formatUsernameHandle(null, "Raka Pratama"))
        assertFalse(formatUsernameHandle("@raka.lari", "Raka").startsWith("@@"))
    }

    // -------------------------------------------------------------------------
    // 5. PostHelpers: formatCompactPostTime, buildSearchKeywords, matchesPostQuery
    // -------------------------------------------------------------------------

    @Test
    fun formatCompactPostTime_coversAllTimeRanges() {
        val tz = TimeZone.getTimeZone("UTC")
        val now = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 4, 15, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        assertEquals("Baru", formatCompactPostTime(now - 30_000L, nowMillis = now, timeZone = tz))
        assertEquals("12m", formatCompactPostTime(now - 12 * 60_000L, nowMillis = now, timeZone = tz))
        assertEquals("3j", formatCompactPostTime(now - 3 * 3_600_000L, nowMillis = now, timeZone = tz))
        assertEquals("5h", formatCompactPostTime(now - 5 * 86_400_000L, nowMillis = now, timeZone = tz))

        val sameYearOlder = Calendar.getInstance(tz).apply {
            set(2026, Calendar.OCTOBER, 2, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        assertEquals("2 Okt", formatCompactPostTime(sameYearOlder, nowMillis = now, timeZone = tz))

        val previousYear = Calendar.getInstance(tz).apply {
            set(2025, Calendar.DECEMBER, 2, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        assertEquals("2 Des 25", formatCompactPostTime(previousYear, nowMillis = now, timeZone = tz))
    }

    @Test
    fun buildSearchKeywords_andMatchesPostQuery_matchDisplayNameAndUsernameWithOrWithoutAt() {
        val keywords = buildSearchKeywords(
            caption = "Lari pagi 5K",
            category = "Lari",
            authorName = "Raka Pratama",
            authorUsername = "@Raka.Lari",
        )
        assertTrue("raka.lari" in keywords)
        assertTrue("@raka.lari" in keywords)

        val post = PostUiModel(
            id = "p-1",
            authorId = "u-1",
            authorName = "Raka Pratama",
            authorDisplayName = "Raka Pratama",
            authorUsername = "raka.lari",
            time = "12 menit yang lalu",
            compactTimeLabel = "12m",
            caption = "Lari pagi 5K",
            category = "Lari",
            searchKeywords = keywords,
        )

        assertTrue(matchesPostQuery(post, "Raka Pratama"))
        assertTrue(matchesPostQuery(post, "raka.lari"))
        assertTrue(matchesPostQuery(post, "@raka.lari"))
        assertTrue(matchesPostQuery(post, "@RAKA.LARI"))
        assertFalse(matchesPostQuery(post, "@nadia.fit"))
    }

    // -------------------------------------------------------------------------
    // 6. SearchPostScreen: parseSearchAccountItem, matchesSearchAccountQuery, filterSearchAccounts
    // -------------------------------------------------------------------------

    @Test
    fun searchAccounts_matchDisplayNameAndUsernameCaseInsensitively() {
        val parsed = parseSearchAccountItem(
            documentId = "u-1",
            data = mapOf(
                "displayName" to "Raka Pratama",
                "usernameLower" to "raka.lari",
                "bio" to "Pelari santai",
            ),
        )
        assertNotNull(parsed)
        assertEquals("raka.lari", parsed!!.username)
        assertEquals("Raka Pratama", parsed.displayName)

        val accounts = listOf(
            parsed,
            SearchAccountItem(uid = "u-2", displayName = "Nadia Kusuma", username = "nadia_fit"),
        )

        assertTrue(matchesSearchAccountQuery(parsed, "Raka"))
        assertTrue(matchesSearchAccountQuery(parsed, "raka.lari"))
        assertTrue(matchesSearchAccountQuery(parsed, "@RAKA.LARI"))
        assertTrue(matchesSearchAccountQuery(parsed, "   "))
        assertFalse(matchesSearchAccountQuery(parsed, "@nadia_fit"))

        assertEquals(accounts, filterSearchAccounts(accounts, ""))
        assertEquals(listOf("u-1"), filterSearchAccounts(accounts, "@raka").map { it.uid })
        assertEquals(listOf("u-2"), filterSearchAccounts(accounts, "KUSUMA").map { it.uid })
        assertTrue(filterSearchAccounts(accounts, "tidak_ada").isEmpty())
    }

    // -------------------------------------------------------------------------
    // 7. HomeFeedScrollState: computeNextScrollOffsetPx & computeHiddenProgress
    // -------------------------------------------------------------------------

    @Test
    fun homeFeedScrollHelpers_followFingerOneToOneAndClampWithinBounds() {
        val maxOffset = 100f

        // Scroll ke bawah (deltaY < 0): offset naik 1:1 dan terklamp di maxOffset
        val step1 = computeNextScrollOffsetPx(currentOffsetPx = 0f, deltaY = -40f, maxOffsetPx = maxOffset)
        assertEquals(40f, step1, 0.001f)
        assertEquals(0.4f, computeHiddenProgress(step1, maxOffset), 0.001f)

        val clampedMax = computeNextScrollOffsetPx(currentOffsetPx = step1, deltaY = -120f, maxOffsetPx = maxOffset)
        assertEquals(100f, clampedMax, 0.001f)
        assertEquals(1f, computeHiddenProgress(clampedMax, maxOffset), 0.001f)

        // Scroll ke atas (deltaY > 0): offset turun 1:1 dan terklamp di 0f
        val stepBack = computeNextScrollOffsetPx(currentOffsetPx = clampedMax, deltaY = 30f, maxOffsetPx = maxOffset)
        assertEquals(70f, stepBack, 0.001f)
        assertEquals(0.7f, computeHiddenProgress(stepBack, maxOffset), 0.001f)

        val clampedMin = computeNextScrollOffsetPx(currentOffsetPx = stepBack, deltaY = 200f, maxOffsetPx = maxOffset)
        assertEquals(0f, clampedMin, 0.001f)
        assertEquals(0f, computeHiddenProgress(clampedMin, maxOffset), 0.001f)

        // Batas aman maxOffset <= 0
        assertEquals(0f, computeNextScrollOffsetPx(currentOffsetPx = 10f, deltaY = -20f, maxOffsetPx = 0f), 0.001f)
        assertEquals(0f, computeHiddenProgress(offsetPx = 10f, maxOffsetPx = 0f), 0.001f)
    }
}
