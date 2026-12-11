package com.example.olahragakuy.pages.profile.user

import com.example.olahragakuy.ui.components.LocalKuyRefresh
import com.example.olahragakuy.ui.components.addRefreshableSnapshotListener

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.example.olahragakuy.pages.business.BusinessVenueSummary
import com.example.olahragakuy.pages.business.isBusinessRole
import com.example.olahragakuy.pages.business.observeOwnedBusinessVenues
import com.example.olahragakuy.pages.business.summarizeBusinessVenues
import com.example.olahragakuy.pages.posts.EditPostTarget
import com.example.olahragakuy.pages.profile.admin.AdminProfileScreen
import com.example.olahragakuy.ui.components.HomeNavTab
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.i18n.profile
import com.example.olahragakuy.ui.theme.HomeNavy
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun LoggedInProfileScreen(
    onBack: () -> Unit,
    onHomeClick: () -> Unit,
    onLogout: () -> Unit,
    onTabSelected: (HomeNavTab) -> Unit = {},
    onEditPostRequest: ((EditPostTarget) -> Unit)? = null,
    initialRole: String = "member",
    onOpenAdminDashboard: () -> Unit = {},
    onOpenAdminBusinessNameRequests: (() -> Unit)? = null,
    onOpenVenueSettings: () -> Unit = {},
    onRoleChanged: ((String) -> Unit)? = null,
    unreadChatCount: Int = 0,
    onTaggedFriendClick: ((userId: String, displayName: String) -> Unit)? = null,
    onOpenPostDetail: ((postId: String) -> Unit)? = null,
    onOpenFollowList: (
        userId: String,
        displayName: String,
        username: String,
        initialTab: FollowListTab,
    ) -> Unit = { _, _, _, _ -> },
    onChangeEmail: () -> Unit = {},
    onChangePassword: () -> Unit = {},
    onSessionExpiredReLogin: (prefilledEmail: String, message: String) -> Unit = { _, _ -> },
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val currentLanguage by rememberUpdatedState(language)
    val refreshRegistry = LocalKuyRefresh.current
    val auth = remember { FirebaseAuth.getInstance() }
    var user by remember { mutableStateOf(auth.currentUser) }
    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { user = it.currentUser }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val currentUser = user
    if (currentUser == null) {
        LaunchedEffect(Unit) { onLogout() }
        return
    }

    key(currentUser.uid) {
        val fallbackDisplayName = currentUser.displayName
            ?.let(::normalizeDisplayName)
            ?.takeIf { it.isNotEmpty() }
            ?: currentUser.email?.substringBefore("@")
                ?.let(::normalizeDisplayName)
                ?.takeIf { it.isNotEmpty() }
            ?: strings.profile.defaultUserName
        val fallbackUsername = resolveSafeUsernameFallback(
            rawUsername = null,
            rawDisplayName = fallbackDisplayName,
            rawEmail = currentUser.email,
        )
        var username by remember { mutableStateOf(fallbackUsername) }
        var displayName by remember { mutableStateOf(fallbackDisplayName) }
        var photoUrl by remember { mutableStateOf(currentUser.photoUrl?.toString()) }
        var bio by remember { mutableStateOf("") }
        var userRole by remember(initialRole) { mutableStateOf(initialRole) }
        var businessName by remember { mutableStateOf("") }
        var businessSummary by remember { mutableStateOf(BusinessVenueSummary()) }
        var isLoadingBusinessSummary by remember { mutableStateOf(false) }
        var followers by remember { mutableIntStateOf(0) }
        var followersSubCount by remember { mutableIntStateOf(0) }
        var following by remember { mutableIntStateOf(0) }
        var followingSubCount by remember { mutableIntStateOf(0) }
        var userPosts by remember { mutableStateOf<List<UserPost>>(emptyList()) }
        var taggedPosts by remember { mutableStateOf<List<UserPost>>(emptyList()) }
        var loading by remember { mutableStateOf(true) }
        var showError by remember { mutableStateOf(false) }
        var saveError by remember { mutableStateOf<String?>(null) }
        var retry by remember { mutableIntStateOf(0) }

        LaunchedEffect(currentUser.uid) {
            ensureUserProfile(
                user = currentUser,
                language = AppLanguageHolder.resolve(context),
            )
        }

        DisposableEffect(currentUser.uid, retry) {
            loading = true
            val db = FirebaseFirestore.getInstance()
            val userRegistration = db.collection("users")
                .document(currentUser.uid)
                .addRefreshableSnapshotListener(refreshRegistry) { document, error ->
                    if (auth.currentUser?.uid == currentUser.uid) {
                        if (error != null) {
                            showError = true
                        } else {
                            val activeFallbackDisplayName = currentUser.displayName
                                ?.let(::normalizeDisplayName)
                                ?.takeIf { it.isNotEmpty() }
                                ?: currentUser.email?.substringBefore("@")
                                    ?.let(::normalizeDisplayName)
                                    ?.takeIf { it.isNotEmpty() }
                                ?: AppStringsProvider.get(context).profile.defaultUserName
                            val loadedDisplayName = document?.getString("displayName")
                                ?.let(::normalizeDisplayName)
                                ?.takeIf { it.isNotEmpty() }
                                ?: document?.getString("name")
                                    ?.let(::normalizeDisplayName)
                                    ?.takeIf { it.isNotEmpty() }
                                ?: document?.getString("username")
                                    ?.let(::normalizeDisplayName)
                                    ?.takeIf { it.isNotEmpty() }
                                ?: activeFallbackDisplayName
                            val loadedUsername = resolveSafeUsernameFallback(
                                rawUsername = document?.getString("usernameLower")?.takeIf { it.isNotBlank() }
                                    ?: document?.getString("username"),
                                rawDisplayName = loadedDisplayName,
                                rawEmail = currentUser.email,
                            )
                            val loadedPhotoUrl = document?.getString("photoUrl")?.trim()?.takeIf { it.isNotEmpty() }
                                ?: document?.getString("avatarUrl")?.trim()?.takeIf { it.isNotEmpty() }
                                ?: currentUser.photoUrl?.toString()
                            displayName = loadedDisplayName
                            username = loadedUsername
                            photoUrl = loadedPhotoUrl
                            bio = (document?.get("bio") as? String) ?: ""
                            userRole = (document?.getString("role"))
                                ?.takeIf { it.isNotBlank() } ?: initialRole
                            businessName = (document?.getString("businessName"))
                                ?.trim().orEmpty()
                            followers = (document?.get("followersCount") as? Number)?.toInt() ?: 0
                            following = (document?.get("followingCount") as? Number)?.toInt() ?: 0
                            showError = false
                        }
                        loading = false
                    }
                }

            val postsRegistration = db.collection("posts")
                .whereEqualTo("authorId", currentUser.uid)
                .addRefreshableSnapshotListener(refreshRegistry) { snapshot, _ ->
                    if (auth.currentUser?.uid == currentUser.uid && snapshot != null) {
                        userPosts = snapshot.documents.toSortedUserPosts(language = currentLanguage)
                    }
                }

            val taggedRegistration = db.collection("posts")
                .whereArrayContains("taggedFriendIds", currentUser.uid)
                .addRefreshableSnapshotListener(refreshRegistry) { snapshot, _ ->
                    if (auth.currentUser?.uid == currentUser.uid && snapshot != null) {
                        taggedPosts = snapshot.documents.toSortedUserPosts(language = currentLanguage)
                    }
                }

            val followersRegistration = db.collection("users")
                .document(currentUser.uid)
                .collection("followers")
                .addRefreshableSnapshotListener(refreshRegistry) { snapshot, _ ->
                    if (auth.currentUser?.uid == currentUser.uid && snapshot != null) {
                        followersSubCount = snapshot.size()
                    }
                }

            val followingRegistration = db.collection("users")
                .document(currentUser.uid)
                .collection("following")
                .addRefreshableSnapshotListener(refreshRegistry) { snapshot, _ ->
                    if (auth.currentUser?.uid == currentUser.uid && snapshot != null) {
                        followingSubCount = snapshot.size()
                    }
                }

            onDispose {
                userRegistration.remove()
                postsRegistration.remove()
                taggedRegistration.remove()
                followersRegistration.remove()
                followingRegistration.remove()
            }
        }

        DisposableEffect(currentUser.uid, userRole, retry, isPreview) {
            if (isPreview || !isBusinessRole(userRole)) {
                businessSummary = BusinessVenueSummary()
                isLoadingBusinessSummary = false
                onDispose { }
            } else {
                isLoadingBusinessSummary = true
                val registration = observeOwnedBusinessVenues(
                    ownerUid = currentUser.uid,
                    refreshRegistry = refreshRegistry,
                    onUpdate = { ownedVenues ->
                        if (auth.currentUser?.uid == currentUser.uid) {
                            businessSummary = summarizeBusinessVenues(ownedVenues)
                            isLoadingBusinessSummary = false
                        }
                    },
                    onError = {
                        isLoadingBusinessSummary = false
                    },
                )
                onDispose { registration?.remove() }
            }
        }

        if (loading) {
            Scaffold(containerColor = HomeNavy) { padding ->
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
        } else {
            val handleProfileSaved: (String, String) -> Unit = { updatedUsername, updatedBio ->
                val targetDisplayName = displayName.ifBlank { fallbackDisplayName }
                saveUserProfileWithUsernameTransaction(
                    user = currentUser,
                    displayName = targetDisplayName,
                    username = updatedUsername,
                    bio = updatedBio,
                    onSuccess = { savedDisplayName, savedUsername ->
                        displayName = savedDisplayName
                        username = savedUsername
                        bio = updatedBio.trim()
                    },
                    onError = { saveError = it },
                    language = AppLanguageHolder.resolve(context),
                )
            }
            val handleProfileSavedWithResult: (
                String,
                String,
                String,
                () -> Unit,
                (String) -> Unit,
            ) -> Unit = { updatedDisplayName, updatedUsername, updatedBio, onSuccess, onError ->
                saveUserProfileWithUsernameTransaction(
                    user = currentUser,
                    displayName = updatedDisplayName,
                    username = updatedUsername,
                    bio = updatedBio,
                    onSuccess = { savedDisplayName, savedUsername ->
                        displayName = savedDisplayName
                        username = savedUsername
                        bio = updatedBio.trim()
                        onSuccess()
                    },
                    onError = onError,
                    language = AppLanguageHolder.resolve(context),
                )
            }
            val handleDeletePost: (UserPost) -> Unit = { post ->
                val previousPosts = userPosts
                userPosts = userPosts.filterNot { it.documentId == post.documentId }
                deleteUserPostFromFirestore(
                    user = currentUser,
                    documentId = post.documentId,
                    onError = { err ->
                        userPosts = previousPosts
                        saveError = err
                    },
                    language = AppLanguageHolder.resolve(context),
                )
            }
            val handleOpenEditPost: ((UserPost) -> Unit)? = onEditPostRequest?.let { openEdit ->
                { post ->
                    openEdit(
                        EditPostTarget(
                            postId = post.documentId,
                            authorId = currentUser.uid,
                            authorName = displayName.ifBlank { username },
                            caption = post.caption,
                            imageUrl = post.effectiveImageUrls.firstOrNull(),
                            category = post.category,
                            taggedFriends = post.taggedFriends,
                            taggedNames = post.taggedNames,
                            imageUrls = post.effectiveImageUrls,
                        ),
                    )
                }
            }
            val handleEditPost: (UserPost, String) -> Unit = { post, newCaption ->
                val previousPosts = userPosts
                userPosts = userPosts.map {
                    if (it.documentId == post.documentId) it.copy(caption = newCaption) else it
                }
                updateUserPostCaptionInFirestore(
                    documentId = post.documentId,
                    newCaption = newCaption,
                    onError = { err ->
                        userPosts = previousPosts
                        saveError = err
                    },
                    language = AppLanguageHolder.resolve(context),
                )
            }

            val currentUid = if (isPreview) null else currentUser.uid
            val handleOpenFollowList: (FollowListTab) -> Unit = { tab ->
                val safeUid = currentUid?.trim().orEmpty()
                if (!isPreview && safeUid.isNotEmpty()) {
                    val safeDisplayName = normalizeDisplayName(displayName)
                        .ifEmpty { fallbackDisplayName }
                    val safeUsername = resolveSafeUsernameFallback(
                        rawUsername = username,
                        rawDisplayName = safeDisplayName,
                        rawEmail = currentUser.email,
                    )
                    onOpenFollowList(safeUid, safeDisplayName, safeUsername, tab)
                }
            }
            if (userRole.equals("admin", ignoreCase = true)) {
                AdminProfileScreen(
                    initialUsername = username,
                    initialDisplayName = displayName,
                    initialBio = bio,
                    followers = maxOf(followers, followersSubCount),
                    following = maxOf(following, followingSubCount),
                    feedPosts = userPosts,
                    gridPosts = userPosts,
                    taggedPosts = taggedPosts,
                    onBack = onBack,
                    onHomeClick = onHomeClick,
                    onTabSelected = onTabSelected,
                    onLogout = onLogout,
                    onProfileSaved = handleProfileSaved,
                    onDeletePost = handleDeletePost,
                    onOpenEditPost = handleOpenEditPost,
                    onEditPost = handleEditPost,
                    onOpenDashboardReport = onOpenAdminDashboard,
                    onOpenAdminBusinessNameRequests = onOpenAdminBusinessNameRequests,
                    photoUrl = photoUrl,
                    unreadChatCount = unreadChatCount,
                    onProfileSavedWithResult = handleProfileSavedWithResult,
                    onTaggedFriendClick = onTaggedFriendClick,
                    currentUserId = currentUid,
                    onOpenPostDetail = onOpenPostDetail,
                    onAuthorClick = onTaggedFriendClick,
                    onFollowersClick = { handleOpenFollowList(FollowListTab.FOLLOWERS) },
                    onFollowingClick = { handleOpenFollowList(FollowListTab.FOLLOWING) },
                    onChangeEmail = onChangeEmail,
                    onChangePassword = onChangePassword,
                    onSessionExpiredReLogin = onSessionExpiredReLogin,
                )
            } else {
                ProfileScreen(
                    initialUsername = username,
                    initialDisplayName = displayName,
                    initialBio = bio,
                    followers = maxOf(followers, followersSubCount),
                    following = maxOf(following, followingSubCount),
                    feedPosts = userPosts,
                    gridPosts = userPosts,
                    taggedPosts = taggedPosts,
                    onBack = onBack,
                    onHomeClick = onHomeClick,
                    onTabSelected = onTabSelected,
                    onLogout = onLogout,
                    onProfileSaved = handleProfileSaved,
                    onDeletePost = handleDeletePost,
                    onOpenEditPost = handleOpenEditPost,
                    onEditPost = handleEditPost,
                    userRole = userRole,
                    businessName = businessName,
                    businessSummary = businessSummary,
                    isLoadingBusinessSummary = isLoadingBusinessSummary,
                    onRoleChanged = { newRole ->
                        userRole = newRole
                        onRoleChanged?.invoke(newRole)
                    },
                    onOpenVenueSettings = onOpenVenueSettings,
                    photoUrl = photoUrl,
                    showBackButton = false,
                    unreadChatCount = unreadChatCount,
                    onProfileSavedWithResult = handleProfileSavedWithResult,
                    onTaggedFriendClick = onTaggedFriendClick,
                    currentUserId = currentUid,
                    onOpenPostDetail = onOpenPostDetail,
                    onAuthorClick = onTaggedFriendClick,
                    onFollowersClick = { handleOpenFollowList(FollowListTab.FOLLOWERS) },
                    onFollowingClick = { handleOpenFollowList(FollowListTab.FOLLOWING) },
                    onChangeEmail = onChangeEmail,
                    onChangePassword = onChangePassword,
                    onSessionExpiredReLogin = onSessionExpiredReLogin,
                )
            }
        }

        if (showError) {
            AlertDialog(
                onDismissRequest = { showError = false },
                title = { Text(strings.profile.profileLoadErrorTitle) },
                text = { Text(strings.profile.ownProfileLoadErrorMessage) },
                confirmButton = {
                    TextButton(onClick = {
                        showError = false
                        retry++
                    }) { Text(strings.common.retry) }
                },
                dismissButton = {
                    TextButton(onClick = { showError = false }) { Text(strings.common.close) }
                },
            )
        }

        saveError?.let { errMsg ->
            AlertDialog(
                onDismissRequest = { saveError = null },
                title = { Text(strings.profile.updateDataErrorTitle) },
                text = { Text(errMsg) },
                confirmButton = {
                    TextButton(onClick = { saveError = null }) { Text(strings.common.gotIt) }
                },
            )
        }
    }
}
