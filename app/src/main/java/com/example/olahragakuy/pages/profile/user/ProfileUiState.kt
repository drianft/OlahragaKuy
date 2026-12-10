package com.example.olahragakuy.pages.profile.user

import androidx.compose.runtime.saveable.listSaver
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStrings
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.profile

internal enum class ProfileContentTab {
    GRID, FEED, TAGGED;

    fun localizedLabel(strings: AppStrings): String = when (this) {
        GRID -> strings.profile.tabPhotosLabel
        FEED -> strings.profile.tabFeedLabel
        TAGGED -> strings.profile.tabTagLabel
    }

    companion object {
        fun fromIndex(index: Int): ProfileContentTab = when (index) {
            0 -> GRID
            1 -> FEED
            else -> TAGGED
        }
    }
}

internal enum class ProfileSubScreen { PROFILE, EDIT_PROFILE, ACCOUNT_SETTINGS }

internal data class ProfileUiState(
    val username: String,
    val bio: String,
    val selectedTab: ProfileContentTab = ProfileContentTab.GRID,
    val subScreen: ProfileSubScreen = ProfileSubScreen.PROFILE,
    private val sourceUsername: String = username,
    private val sourceBio: String = bio,
    val displayName: String = username,
    private val sourceDisplayName: String = displayName,
) {
    val safeUsername: String
        get() = resolveSafeUsernameFallback(
            rawUsername = username,
            rawDisplayName = displayName,
        )

    fun resolveSafeDisplayName(language: AppLanguage = AppLanguage.ID): String =
        normalizeDisplayName(displayName)
            .ifEmpty {
                normalizeDisplayName(username)
                    .ifEmpty { AppStringsProvider.get(language).profile.defaultUserName }
            }

    val safeDisplayName: String
        get() = resolveSafeDisplayName(AppLanguage.ID)

    fun syncInputs(
        username: String,
        bio: String,
        displayName: String = this.sourceDisplayName,
    ): ProfileUiState = copy(
        username = if (username != sourceUsername) username else this.username,
        bio = if (bio != sourceBio) bio else this.bio,
        displayName = if (displayName != sourceDisplayName) displayName else this.displayName,
        sourceUsername = username,
        sourceBio = bio,
        sourceDisplayName = displayName,
    )

    fun selectTab(tab: ProfileContentTab) = copy(selectedTab = tab)
    fun openEdit() = copy(subScreen = ProfileSubScreen.EDIT_PROFILE)
    fun openSettings() = copy(subScreen = ProfileSubScreen.ACCOUNT_SETTINGS)
    fun backToProfile() = copy(subScreen = ProfileSubScreen.PROFILE)

    fun saveProfile(
        username: String,
        bio: String,
        displayName: String = this.displayName,
    ) = copy(
        username = username,
        bio = bio,
        displayName = displayName,
        subScreen = ProfileSubScreen.PROFILE,
    )

    companion object {
        val Saver = listSaver<ProfileUiState, String>(
            save = {
                listOf(
                    it.username,
                    it.bio,
                    it.selectedTab.name,
                    it.subScreen.name,
                    it.sourceUsername,
                    it.sourceBio,
                    it.displayName,
                    it.sourceDisplayName,
                )
            },
            restore = {
                val restoredUsername = it[0]
                val restoredSourceUsername = it[4]
                val restoredTab = runCatching { ProfileContentTab.valueOf(it[2]) }
                    .getOrDefault(ProfileContentTab.GRID)
                val restoredSubScreen = runCatching { ProfileSubScreen.valueOf(it[3]) }
                    .getOrDefault(ProfileSubScreen.PROFILE)
                ProfileUiState(
                    username = restoredUsername,
                    bio = it[1],
                    selectedTab = restoredTab,
                    subScreen = restoredSubScreen,
                    sourceUsername = restoredSourceUsername,
                    sourceBio = it[5],
                    displayName = it.getOrNull(6) ?: restoredUsername,
                    sourceDisplayName = it.getOrNull(7) ?: restoredSourceUsername,
                )
            },
        )
    }
}
