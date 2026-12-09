package com.example.olahragakuy.pages.profile.user

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import com.example.olahragakuy.pages.business.ACCOUNT_ROLE_MEMBER
import com.example.olahragakuy.pages.business.BusinessVenueSummary
import com.example.olahragakuy.pages.business.isBusinessRole
import com.example.olahragakuy.ui.components.HomeNavTab
import com.example.olahragakuy.ui.components.KuyBottomNavBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ProfileScreen(
    initialUsername: String = "BibiOlahraga",
    initialDisplayName: String = initialUsername,
    followers: Int = 4,
    following: Int = 5,
    initialBio: String = "You Can Do it",
    initialTab: Int = 0, // 0 = Feed, 1 = Grid, 2 = Ditandai
    feedPosts: List<UserPost> = listOf(
        UserPost(1, "Always on Proces", "2 jam lalu"),
    ),
    gridPosts: List<UserPost> = listOf(
        UserPost(1, "Always on Proces", "2 jam lalu"),
    ),
    taggedPosts: List<UserPost> = emptyList(),
    onBack: () -> Unit = {},
    onLogout: () -> Unit = {},
    onPostClick: (UserPost) -> Unit = {},
    onHomeClick: () -> Unit = {},
    onTabSelected: (HomeNavTab) -> Unit = {},
    onProfileSaved: (username: String, bio: String) -> Unit = { _, _ -> },
    showAdminDashboard: Boolean = false,
    onAdminDashboardClick: () -> Unit = {},
    showAdminBusinessNameButton: Boolean = false,
    pendingBusinessNameRequestCount: Int = 0,
    onOpenAdminBusinessNameRequests: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null,
    onDeletePost: ((UserPost) -> Unit)? = {},
    onEditPost: ((UserPost, String) -> Unit)? = { _, _ -> },
    onOpenEditPost: ((UserPost) -> Unit)? = null,
    userRole: String = ACCOUNT_ROLE_MEMBER,
    businessName: String = "",
    businessSummary: BusinessVenueSummary? = null,
    isLoadingBusinessSummary: Boolean = false,
    onRoleChanged: ((String) -> Unit)? = null,
    onOpenVenueSettings: () -> Unit = {},
    photoUrl: String? = null,
    showBackButton: Boolean = false,
    unreadChatCount: Int = 0,
    onProfileSavedWithResult: ((
        displayName: String,
        username: String,
        bio: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) -> Unit)? = null,
    onTaggedFriendClick: ((userId: String, displayName: String) -> Unit)? = null,
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val language = LocalAppLanguage.current

    var state by rememberSaveable(stateSaver = ProfileUiState.Saver) {
        mutableStateOf(
            ProfileUiState(
                username = initialUsername,
                bio = initialBio,
                selectedTab = ProfileContentTab.fromIndex(initialTab),
                displayName = initialDisplayName,
            ),
        )
    }
    // Incoming profile changes replace only the fields whose source values changed.
    val currentState = state.syncInputs(
        username = initialUsername,
        bio = initialBio,
        displayName = initialDisplayName,
    )
    if (currentState != state) state = currentState
    val resolvedDisplayName = currentState.resolveSafeDisplayName(language)

    BackHandler(enabled = currentState.subScreen != ProfileSubScreen.PROFILE) {
        state = state.backToProfile()
    }

    when (currentState.subScreen) {
        ProfileSubScreen.EDIT_PROFILE -> {
            val activeFirebaseUser = remember(isPreview) {
                if (isPreview) {
                    null
                } else {
                    try {
                        FirebaseAuth.getInstance().currentUser
                    } catch (_: Exception) {
                        null
                    }
                }
            }
            val bridgedSaveWithResult: ((
                displayName: String,
                username: String,
                bio: String,
                onSuccess: (String, String) -> Unit,
                onError: (String) -> Unit,
            ) -> Unit)? = when {
                onProfileSavedWithResult != null -> { newDisplayName, newUsername, newBio, onSuccess, onError ->
                    onProfileSavedWithResult(
                        newDisplayName,
                        newUsername,
                        newBio,
                        {
                            state = state.saveProfile(
                                username = newUsername,
                                bio = newBio,
                                displayName = newDisplayName,
                            )
                            onSuccess(newDisplayName, newUsername)
                        },
                        onError,
                    )
                }
                !isPreview && activeFirebaseUser != null -> { newDisplayName, newUsername, newBio, onSuccess, onError ->
                    saveUserProfileWithUsernameTransaction(
                        user = activeFirebaseUser,
                        displayName = newDisplayName,
                        username = newUsername,
                        bio = newBio,
                        onSuccess = { savedDisplayName, savedUsername ->
                            state = state.saveProfile(
                                username = savedUsername,
                                bio = newBio,
                                displayName = savedDisplayName,
                            )
                            onSuccess(savedDisplayName, savedUsername)
                        },
                        onError = onError,
                        language = AppLanguageHolder.resolve(context),
                    )
                }
                else -> null
            }

            EditProfileScreen(
                currentUsername = currentState.safeUsername,
                currentDisplayName = resolvedDisplayName,
                currentBio = currentState.bio,
                currentPhotoUrl = photoUrl,
                onBack = { state = state.backToProfile() },
                onSave = { username, bio ->
                    if (bridgedSaveWithResult == null) {
                        val trimmedUsername = username.trim().ifEmpty { currentState.safeUsername }
                        val trimmedBio = bio.trim()
                        state = state.saveProfile(
                            username = trimmedUsername,
                            bio = trimmedBio,
                            displayName = resolvedDisplayName,
                        )
                        onProfileSaved(trimmedUsername, trimmedBio)
                    }
                },
                onSaveProfileWithResult = bridgedSaveWithResult,
            )
        }
        ProfileSubScreen.ACCOUNT_SETTINGS -> AccountSettingsScreen(
            onBack = { state = state.backToProfile() },
            onChangeEmail = { /* Aksi ganti email */ },
            onChangePassword = { /* Aksi ganti password */ },
            onLogout = {
                state = state.backToProfile()
                onLogout()
            },
            currentRole = userRole,
            currentBusinessName = businessName,
            onRoleChanged = onRoleChanged,
        )
        ProfileSubScreen.PROFILE -> {
            BackHandler(onBack = onBack)

            Scaffold(
                containerColor = HomeNavy,
                bottomBar = {
                    KuyBottomNavBar(
                        selectedTab = null,
                        onSelectTab = { tab ->
                            onTabSelected(tab)
                            if (tab == HomeNavTab.HOME) onHomeClick()
                        },
                        unreadChatCount = unreadChatCount,
                    )
                },
            ) { padding ->
                val header: @Composable () -> Unit = {
                    ProfileHeaderSection(
                        username = currentState.safeUsername,
                        displayName = resolvedDisplayName,
                        postsCount = maxOf(feedPosts.size, gridPosts.size),
                        followers = followers,
                        following = following,
                        bio = currentState.bio,
                        selectedTab = currentState.selectedTab,
                        onTabSelected = { state = state.selectTab(it) },
                        onBack = onBack,
                        onMenu = {
                            if (onMenuClick != null) {
                                onMenuClick()
                            } else {
                                state = state.openSettings()
                            }
                        },
                        onEditProfile = { state = state.openEdit() },
                        onShareProfile = {},
                        photoUrl = photoUrl,
                        showBackButton = showBackButton,
                        showAdminDashboard = showAdminDashboard,
                        onAdminDashboardClick = onAdminDashboardClick,
                        showAdminBusinessNameButton = showAdminBusinessNameButton,
                        pendingBusinessNameRequestCount = pendingBusinessNameRequestCount,
                        onOpenAdminBusinessNameRequests = onOpenAdminBusinessNameRequests,
                        isBusinessAccount = isBusinessRole(userRole),
                        businessName = businessName,
                        businessSummary = businessSummary,
                        isLoadingBusinessSummary = isLoadingBusinessSummary,
                        onOpenVenueSettings = onOpenVenueSettings,
                    )
                }
                val contentModifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                when (currentState.selectedTab) {
                    ProfileContentTab.FEED -> ProfileFeedContent(
                        username = currentState.safeUsername,
                        displayName = resolvedDisplayName,
                        photoUrl = photoUrl,
                        posts = feedPosts,
                        onPostClick = onPostClick,
                        onDeletePost = onDeletePost,
                        onEditPost = onEditPost,
                        onOpenEditPost = onOpenEditPost,
                        onTaggedFriendClick = onTaggedFriendClick,
                        modifier = contentModifier,
                        header = header,
                    )
                    ProfileContentTab.GRID -> ProfileGridContent(
                        posts = gridPosts,
                        tagged = false,
                        onPostClick = { post ->
                            onPostClick(post)
                            state = state.selectTab(ProfileContentTab.FEED)
                        },
                        modifier = contentModifier,
                        header = header,
                    )
                    ProfileContentTab.TAGGED -> ProfileGridContent(
                        posts = taggedPosts,
                        tagged = true,
                        onPostClick = onPostClick,
                        modifier = contentModifier,
                        header = header,
                    )
                }
            }
        }
    }
}

@Preview(name = "Profil Feed (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun ProfileFeedPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ProfileScreen(
            initialUsername = "bibi.olahraga",
            initialDisplayName = "Bibi Olahraga",
            initialTab = 0,
            unreadChatCount = 2,
        )
    }
}

@Preview(name = "Profile Feed (EN)", showBackground = true, showSystemUi = true)
@Composable
private fun ProfileScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        ProfileScreen(
            initialUsername = "bibi.olahraga",
            initialDisplayName = "Bibi Olahraga",
            initialBio = "Keep moving forward!",
            initialTab = 0,
            feedPosts = listOf(
                UserPost(1, "Morning 5K run done!", "2 jam lalu", category = "Kardio"),
            ),
            gridPosts = listOf(
                UserPost(1, "Morning 5K run done!", "2 jam lalu", category = "Kardio"),
            ),
            unreadChatCount = 2,
        )
    }
}

@Preview(name = "Profil Grid (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun ProfileGridPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ProfileScreen(
            initialUsername = "bibi.olahraga",
            initialDisplayName = "Bibi Olahraga",
            initialTab = 1,
        )
    }
}

@Preview(name = "Profil Ditandai Kosong (ID)", showBackground = true)
@Composable
private fun ProfileTaggedEmptyPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ProfileScreen(
            initialUsername = "bibi.olahraga",
            initialDisplayName = "Bibi Olahraga",
            initialTab = 2,
        )
    }
}

@Preview(name = "Profile Tagged Empty (EN)", showBackground = true)
@Composable
private fun ProfileTaggedEmptyEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        ProfileScreen(
            initialUsername = "bibi.olahraga",
            initialDisplayName = "Bibi Olahraga",
            initialTab = 2,
        )
    }
}

@Preview(name = "Profil Ditandai Berisi (ID)", showBackground = true)
@Composable
private fun ProfileTaggedPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ProfileScreen(
            initialUsername = "bibi.olahraga",
            initialDisplayName = "Bibi Olahraga",
            initialTab = 2,
            taggedPosts = listOf(UserPost(2, "Latihan bersama", "1 jam lalu")),
        )
    }
}
