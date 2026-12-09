package com.example.olahragakuy.pages.profile.user

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.filter
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.espresso.Espresso.closeSoftKeyboard
import com.example.olahragakuy.ui.components.HomeNavTab
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ProfileScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun ownProfileHidesTopBackButtonAndShowsFiveOfficialNavTabs() {
        compose.setContent {
            ProfileScreen(
                initialUsername = "bibi.olahraga",
                initialDisplayName = "Bibi Olahraga",
            )
        }
        compose.onNodeWithContentDescription("Kembali").assertDoesNotExist()
        compose.onNodeWithText("Bibi Olahraga").assertIsDisplayed()
        compose.onNodeWithText("@bibi.olahraga").assertIsDisplayed()
        compose.onNodeWithContentDescription(HomeNavTab.HOME.label).assertExists()
        compose.onNodeWithContentDescription(HomeNavTab.SEARCH.label).assertExists()
        compose.onNodeWithContentDescription(HomeNavTab.TRAINING.label).assertExists()
        compose.onNodeWithContentDescription(HomeNavTab.VENUE.label).assertExists()
        compose.onNodeWithContentDescription(HomeNavTab.CHAT.label).assertExists()
    }

    @Test
    fun otherUserProfileKeepsTopBackButton() {
        var backClicks = 0
        compose.setContent {
            OtherUserProfileContent(
                username = "pecinta.jogging",
                displayName = "Pecinta Jogging",
                bio = "Jogging pagi",
                onBack = { backClicks++ },
            )
        }
        compose.onNodeWithContentDescription("Kembali").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, backClicks) }
    }

    @Test
    fun editDraftSurvivesRestorationAndCancelDiscardsIt() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent { ProfileScreen() }
        compose.onNodeWithText("Edit Profil").performClick()
        compose.onNodeWithText("Username").performTextReplacement("draft.user")
        compose.onNodeWithText("Bio profil").performTextReplacement("Draft bio")
        closeSoftKeyboard()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("draft.user").assertExists()
        compose.onNodeWithText("Draft bio").assertExists()
        compose.onNodeWithContentDescription("Kembali").performClick()
        compose.onNodeWithText("@bibiolahraga").assertExists()
        compose.onNodeWithText("Edit Profil").performClick()
        compose.onNodeWithText("bibiolahraga").assertExists()
        compose.onNodeWithText("You Can Do it").assertExists()
        compose.onNodeWithText("draft.user").assertDoesNotExist()
    }

    @Test
    fun savedProfileSurvivesRestoration() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            ProfileScreen(
                onProfileSavedWithResult = { _, _, _, onSuccess, _ -> onSuccess() },
            )
        }
        compose.onNodeWithText("Edit Profil").performClick()
        compose.onNodeWithText("Nama Lengkap").performTextReplacement("Bibi Baru")
        compose.onNodeWithText("Username").performTextReplacement("nama.baru")
        compose.onNodeWithText("Bio profil").performTextReplacement("Bio baru")
        closeSoftKeyboard()
        compose.onNodeWithText("Simpan Perubahan").performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Bibi Baru").assertExists()
        compose.onNodeWithText("@nama.baru").assertExists()
        compose.onNodeWithText("Bio baru").assertExists()
    }

    @Test
    fun logoutDialogSurvivesRestorationAndOnlyConfirmCallsLogout() {
        val restoration = StateRestorationTester(compose)
        var logoutCount = 0
        restoration.setContent { ProfileScreen(onLogout = { logoutCount++ }) }
        compose.onNodeWithContentDescription("Menu").performClick()
        compose.onNodeWithText("Keluar Akun").performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Keluar?").assertExists()
        compose.onAllNodesWithText("Kembali").filter(hasAnyAncestor(isDialog())).onFirst().performClick()
        compose.onNodeWithText("Keluar?").assertDoesNotExist()
        compose.runOnIdle { assertEquals(0, logoutCount) }
        compose.onNodeWithText("Keluar Akun").performClick()
        compose.onNodeWithText("Yakin").performClick()
        compose.runOnIdle { assertEquals(1, logoutCount) }
        compose.onNodeWithText("@bibiolahraga").assertExists()
    }

    @Test
    fun gridClickCallsPostCallbackAndSwitchesToFeed() {
        var clicked: UserPost? = null
        val post = UserPost(5, "Grid post", "Waktu post")
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            ProfileScreen(
                initialTab = 1,
                gridPosts = listOf(post),
                feedPosts = listOf(post),
                onPostClick = { clicked = it },
            )
        }
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithContentDescription("Grid post").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(post, clicked) }
        compose.onNodeWithText("Waktu post", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun taggedClickKeepsGridAndBottomNavigationCallsBothCallbacks() {
        val post = UserPost(5, "Tagged post", "Waktu post")
        var clicked: UserPost? = null
        var tab: HomeNavTab? = null
        var homeCount = 0
        compose.setContent {
            ProfileScreen(
                initialTab = 2,
                taggedPosts = listOf(post),
                onPostClick = { clicked = it },
                onTabSelected = { tab = it },
                onHomeClick = { homeCount++ },
            )
        }
        compose.onNodeWithContentDescription("Tagged post").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Tagged post").assertExists()
        compose.runOnIdle { assertEquals(post, clicked) }
        compose.onNodeWithContentDescription(HomeNavTab.HOME.label).performClick()
        compose.runOnIdle {
            assertEquals(HomeNavTab.HOME, tab)
            assertEquals(1, homeCount)
        }
    }
}
