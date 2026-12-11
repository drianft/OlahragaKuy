package com.example.olahragakuy.ui.i18n

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLanguageTest {

    @Test
    fun resolveSystemDefaultLanguage_englishVariantsReturnEn() {
        val englishCodes = listOf("en", "EN", "en-US", "en_GB", " en ")
        englishCodes.forEach { code ->
            assertEquals(
                "Expected EN for system language '$code'",
                AppLanguage.EN,
                resolveSystemDefaultLanguage(code),
            )
        }
    }

    @Test
    fun resolveSystemDefaultLanguage_nonEnglishOrBlankReturnId() {
        val nonEnglishCodes = listOf("id", "in", "id-ID", "ms", "ja", "", "   ", null)
        nonEnglishCodes.forEach { code ->
            assertEquals(
                "Expected ID for system language '$code'",
                AppLanguage.ID,
                resolveSystemDefaultLanguage(code),
            )
        }
    }

    @Test
    fun resolveEffectiveLanguage_withoutManualOverrideFollowsSystemLanguage() {
        val noOverrideValues = listOf(null, "", "   ", "unknown")
        noOverrideValues.forEach { persisted ->
            assertEquals(AppLanguage.EN, resolveEffectiveLanguage(persisted, "en"))
            assertEquals(AppLanguage.EN, resolveEffectiveLanguage(persisted, "en-US"))
            assertEquals(AppLanguage.ID, resolveEffectiveLanguage(persisted, "id"))
            assertEquals(AppLanguage.ID, resolveEffectiveLanguage(persisted, "in"))
            assertEquals(AppLanguage.ID, resolveEffectiveLanguage(persisted, null))
        }
    }

    @Test
    fun resolveEffectiveLanguage_manualOverrideAlwaysWinsOverSystemLanguage() {
        assertEquals(AppLanguage.ID, resolveEffectiveLanguage("id", "en"))
        assertEquals(AppLanguage.ID, resolveEffectiveLanguage("ID", "en-US"))
        assertEquals(AppLanguage.EN, resolveEffectiveLanguage("en", "id"))
        assertEquals(AppLanguage.EN, resolveEffectiveLanguage("EN", "in"))
        assertEquals(AppLanguage.EN, resolveEffectiveLanguage(" en ", "ja"))
    }

    @Test
    fun fromCodeOrNull_parsesKnownCodesAndRejectsInvalidValues() {
        assertEquals(AppLanguage.ID, AppLanguage.fromCodeOrNull("id"))
        assertEquals(AppLanguage.ID, AppLanguage.fromCodeOrNull("ID"))
        assertEquals(AppLanguage.ID, AppLanguage.fromCodeOrNull(" id "))
        assertEquals(AppLanguage.EN, AppLanguage.fromCodeOrNull("en"))
        assertEquals(AppLanguage.EN, AppLanguage.fromCodeOrNull("EN"))
        assertEquals(AppLanguage.EN, AppLanguage.fromCodeOrNull(" en "))

        assertNull(AppLanguage.fromCodeOrNull(null))
        assertNull(AppLanguage.fromCodeOrNull(""))
        assertNull(AppLanguage.fromCodeOrNull("   "))
        assertNull(AppLanguage.fromCodeOrNull("in"))
        assertNull(AppLanguage.fromCodeOrNull("en-US"))
        assertNull(AppLanguage.fromCodeOrNull("fr"))
    }

    @Test
    fun appStringsProvider_returnsIndonesianDictionaryWithValidLocaleAndCoreStrings() {
        val strings = AppStringsProvider.get(AppLanguage.ID)
        assertEquals(AppStringsId, strings)
        assertEquals(AppLanguage.ID, strings.language)
        assertTrue(
            "Expected Indonesian locale language ('id' or 'in'), got '${strings.locale.language}'",
            strings.locale.language.equals("id", ignoreCase = true) ||
                strings.locale.language.equals("in", ignoreCase = true),
        )
        assertCoreStringsNotBlank(strings)
    }

    @Test
    fun appStringsProvider_returnsEnglishDictionaryDistinctFromIndonesian() {
        val idStrings = AppStringsProvider.get(AppLanguage.ID)
        val enStrings = AppStringsProvider.get(AppLanguage.EN)

        assertEquals(AppStringsEn, enStrings)
        assertEquals(AppLanguage.EN, enStrings.language)
        assertEquals(Locale.US, enStrings.locale)
        assertCoreStringsNotBlank(enStrings)

        assertNotEquals(idStrings.languageSectionTitle, enStrings.languageSectionTitle)
        assertNotEquals(idStrings.languageSectionSubtitle, enStrings.languageSectionSubtitle)
        assertNotEquals(idStrings.languageChangedToast, enStrings.languageChangedToast)
        assertNotEquals(idStrings.commonBack, enStrings.commonBack)
        assertNotEquals(idStrings.commonCancel, enStrings.commonCancel)
        assertNotEquals(idStrings.commonSave, enStrings.commonSave)
        assertNotEquals(idStrings.commonClose, enStrings.commonClose)
        assertNotEquals(idStrings.commonLoading, enStrings.commonLoading)
        assertNotEquals(idStrings.commonRetry, enStrings.commonRetry)
        assertNotEquals(idStrings.commonDefaultUserName, enStrings.commonDefaultUserName)
    }

    private fun assertCoreStringsNotBlank(strings: AppStrings) {
        val values = listOf(
            strings.languageSectionTitle,
            strings.languageSectionSubtitle,
            strings.languageIndonesiaLabel,
            strings.languageEnglishLabel,
            strings.languageChangedToast,
            strings.commonBack,
            strings.commonCancel,
            strings.commonSave,
            strings.commonClose,
            strings.commonOk,
            strings.commonLoading,
            strings.commonRetry,
            strings.commonDefaultUserName,
        )
        values.forEach { text ->
            assertTrue("Expected non-blank core string", text.isNotBlank())
        }
    }

    @Test
    fun fase34FeedAndProfileStrings_areNonBlankAndFormattedForIdAndEn() {
        val idStrings = AppStringsProvider.get(AppLanguage.ID)
        val enStrings = AppStringsProvider.get(AppLanguage.EN)

        listOf(idStrings, enStrings).forEach { strings ->
            val feed = strings.feed
            val profile = strings.profile

            val feedValues = listOf(
                feed.sharePostInDevelopmentToast,
                feed.tagFriendsDoneButton,
                feed.tagFriendsDoneCountTemplate,
                feed.tagFriendsRemoveChipDescTemplate,
                feed.composerActionPhotoDesc,
                feed.composerActionTagFriendsDesc,
                feed.composerActionTopicDesc,
                feed.composerTopicToggleLabel,
                feed.tagFriendsDoneLabel(0),
                feed.tagFriendsDoneLabel(2),
                feed.tagFriendsRemoveChipDesc("Raka"),
            )
            feedValues.forEach { text ->
                assertTrue("Expected non-blank feed string for ${strings.language}", text.isNotBlank())
            }

            val profileValues = listOf(
                profile.followListSearchPlaceholder,
                profile.followListSearchDesc,
                profile.followListEmptySearchTemplate,
                profile.followListLoadError,
                profile.followListResetSearch,
                profile.followListYouBadge,
                profile.followListEmptySearch("raka"),
            )
            profileValues.forEach { text ->
                assertTrue("Expected non-blank profile string for ${strings.language}", text.isNotBlank())
            }
        }

        assertEquals("Selesai", idStrings.feed.tagFriendsDoneLabel(0))
        assertEquals("Selesai (2)", idStrings.feed.tagFriendsDoneLabel(2))
        assertEquals("Hapus tanda Raka", idStrings.feed.tagFriendsRemoveChipDesc(" Raka "))

        assertEquals("Done", enStrings.feed.tagFriendsDoneLabel(0))
        assertEquals("Done (2)", enStrings.feed.tagFriendsDoneLabel(2))
        assertEquals("Remove tag Raka", enStrings.feed.tagFriendsRemoveChipDesc(" Raka "))

        assertEquals("Tidak ada akun untuk \"raka\"", idStrings.profile.followListEmptySearch(" raka "))
        assertEquals("No accounts found for \"raka\"", enStrings.profile.followListEmptySearch(" raka "))

        assertNotEquals(idStrings.feed.sharePostInDevelopmentToast, enStrings.feed.sharePostInDevelopmentToast)
        assertNotEquals(idStrings.profile.followListYouBadge, enStrings.profile.followListYouBadge)
    }
}
