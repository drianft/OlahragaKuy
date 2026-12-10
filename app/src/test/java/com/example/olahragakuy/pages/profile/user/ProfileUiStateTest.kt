package com.example.olahragakuy.pages.profile.user

import androidx.compose.runtime.saveable.SaverScope
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ProfileUiStateTest {
    private val initial = ProfileUiState(
        username = "bibi.olahraga",
        bio = "Bio",
        selectedTab = ProfileContentTab.GRID,
        displayName = "Bibi Olahraga",
    )

    @Test
    fun defaultSelectedTabIsGridAndEntriesFollowPhotoFeedTagOrder() {
        val defaultState = ProfileUiState(
            username = "bibi.olahraga",
            bio = "Bio",
        )
        assertEquals(ProfileContentTab.GRID, defaultState.selectedTab)
        assertEquals(
            listOf(ProfileContentTab.GRID, ProfileContentTab.FEED, ProfileContentTab.TAGGED),
            ProfileContentTab.entries,
        )
    }

    @Test
    fun initialTabMappingFollowsGridFeedTaggedOrder() {
        assertEquals(ProfileContentTab.GRID, ProfileContentTab.fromIndex(0))
        assertEquals(ProfileContentTab.FEED, ProfileContentTab.fromIndex(1))
        listOf(-1, 2, 99).forEach {
            assertEquals(ProfileContentTab.TAGGED, ProfileContentTab.fromIndex(it))
        }
    }

    @Test
    fun localizedTabLabelsMatchIdAndEnStrings() {
        val idStrings = AppStringsProvider.get(AppLanguage.ID)
        assertEquals("Foto", ProfileContentTab.GRID.localizedLabel(idStrings))
        assertEquals("Feed", ProfileContentTab.FEED.localizedLabel(idStrings))
        assertEquals("Ditandai", ProfileContentTab.TAGGED.localizedLabel(idStrings))

        val enStrings = AppStringsProvider.get(AppLanguage.EN)
        assertEquals("Photos", ProfileContentTab.GRID.localizedLabel(enStrings))
        assertEquals("Feed", ProfileContentTab.FEED.localizedLabel(enStrings))
        assertEquals("Tagged", ProfileContentTab.TAGGED.localizedLabel(enStrings))
    }

    @Test
    fun safeDisplayNameAndSafeUsernameHandleLegacyAndBlankValues() {
        assertEquals("Bibi Olahraga", initial.safeDisplayName)
        assertEquals("bibi.olahraga", initial.safeUsername)

        val legacy = ProfileUiState(
            username = "Bibi Olahraga",
            bio = "",
            selectedTab = ProfileContentTab.FEED,
        )
        assertEquals("Bibi Olahraga", legacy.safeDisplayName)
        assertEquals("bibi_olahraga", legacy.safeUsername)

        val blank = ProfileUiState(
            username = "   ",
            bio = "",
            selectedTab = ProfileContentTab.FEED,
            displayName = "   ",
        )
        assertEquals("Pengguna", blank.safeDisplayName)
        assertEquals("pengguna", blank.safeUsername)
    }

    @Test
    fun cancelEditKeepsProfileAndSelectedTab() {
        assertEquals(initial, initial.openEdit().backToProfile())
    }

    @Test
    fun saveEditUpdatesDisplayNameUsernameAndBioWithoutChangingTab() {
        val saved = initial.openEdit().saveProfile(
            username = "bibi.baru",
            bio = "Bio baru",
            displayName = "Bibi Baru",
        )
        assertEquals("bibi.baru", saved.username)
        assertEquals("Bibi Baru", saved.displayName)
        assertEquals("Bio baru", saved.bio)
        assertEquals(ProfileSubScreen.PROFILE, saved.subScreen)
        assertEquals(ProfileContentTab.GRID, saved.selectedTab)
    }

    @Test
    fun navigationPreservesProfileValues() {
        val state = initial.selectTab(ProfileContentTab.TAGGED).openSettings()
        assertEquals(ProfileSubScreen.ACCOUNT_SETTINGS, state.subScreen)
        assertEquals(ProfileContentTab.TAGGED, state.backToProfile().selectedTab)
        assertEquals(initial.username, state.username)
        assertEquals(initial.displayName, state.displayName)
        assertEquals(initial.bio, state.bio)
    }

    @Test
    fun unchangedInputsDoNotOverwriteLocalEdits() {
        val saved = initial.saveProfile(
            username = "lokal.user",
            bio = "Bio lokal",
            displayName = "Nama Lokal",
        )
        assertEquals(saved, saved.syncInputs("bibi.olahraga", "Bio", "Bibi Olahraga"))
    }

    @Test
    fun changedInputsReplaceOnlyTheirOwnFields() {
        val saved = initial
            .saveProfile(username = "lokal.user", bio = "Bio lokal", displayName = "Nama Lokal")
            .openSettings()

        val renamedUsername = saved.syncInputs("server.user", "Bio", "Bibi Olahraga")
        assertEquals("server.user", renamedUsername.username)
        assertEquals("Nama Lokal", renamedUsername.displayName)
        assertEquals("Bio lokal", renamedUsername.bio)
        assertEquals(ProfileSubScreen.ACCOUNT_SETTINGS, renamedUsername.subScreen)

        val renamedDisplay = saved.syncInputs("bibi.olahraga", "Bio", "Nama Server")
        assertEquals("lokal.user", renamedDisplay.username)
        assertEquals("Nama Server", renamedDisplay.displayName)
        assertEquals("Bio lokal", renamedDisplay.bio)

        val updatedBio = saved.syncInputs("bibi.olahraga", "Server bio", "Bibi Olahraga")
        assertEquals("lokal.user", updatedBio.username)
        assertEquals("Nama Lokal", updatedBio.displayName)
        assertEquals("Server bio", updatedBio.bio)
    }

    @Test
    fun saverRestoresEveryTabAndScreenAndPreservesLegacySavedState() {
        val scope = SaverScope { true }
        ProfileContentTab.entries.forEach { tab ->
            ProfileSubScreen.entries.forEach { screen ->
                val state = initial
                    .saveProfile(username = "lokal.user", bio = "Bio lokal", displayName = "Nama Lokal")
                    .copy(selectedTab = tab, subScreen = screen)
                val saved = with(ProfileUiState.Saver) { scope.save(state) }
                assertNotNull(saved)
                val restored = ProfileUiState.Saver.restore(saved!!)
                assertEquals(state, restored)
                assertEquals(tab, restored!!.selectedTab)
                assertEquals(state, restored.syncInputs("bibi.olahraga", "Bio", "Bibi Olahraga"))
                assertEquals("server.user", restored.syncInputs("server.user", "Bio", "Bibi Olahraga").username)
                assertEquals("Nama Server", restored.syncInputs("bibi.olahraga", "Bio", "Nama Server").displayName)
            }
        }

        // Kompatibilitas backward: daftar 6 elemen dari format Saver lama sebelum displayName dipisah
        val legacySavedList = listOf(
            "bibilama",
            "Bio lama",
            ProfileContentTab.FEED.name,
            ProfileSubScreen.PROFILE.name,
            "bibilama",
            "Bio lama",
        )
        val restoredLegacy = ProfileUiState.Saver.restore(legacySavedList)
        assertNotNull(restoredLegacy)
        assertEquals("bibilama", restoredLegacy!!.username)
        assertEquals("bibilama", restoredLegacy.displayName)
        assertEquals("Bio lama", restoredLegacy.bio)
        assertEquals(ProfileContentTab.FEED, restoredLegacy.selectedTab)

        // Fallback aman jika nama tab tidak dikenali
        val unknownTabSavedList = listOf(
            "bibilama",
            "Bio lama",
            "UNKNOWN_TAB",
            ProfileSubScreen.PROFILE.name,
            "bibilama",
            "Bio lama",
        )
        val restoredFallback = ProfileUiState.Saver.restore(unknownTabSavedList)
        assertNotNull(restoredFallback)
        assertEquals(ProfileContentTab.GRID, restoredFallback!!.selectedTab)
    }
}
