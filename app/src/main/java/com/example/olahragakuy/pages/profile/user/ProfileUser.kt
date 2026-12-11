package com.example.olahragakuy.pages.profile.user

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.olahragakuy.pages.posts.CommentOverlay
import com.example.olahragakuy.pages.posts.LocalLikedByIds
import com.example.olahragakuy.pages.posts.PostUiModel
import com.example.olahragakuy.pages.posts.currentUserOrNull
import com.example.olahragakuy.pages.posts.togglePostLike
import com.example.olahragakuy.ui.components.HomeNavTab
import com.example.olahragakuy.ui.components.KuyBottomNavBar
import com.example.olahragakuy.ui.components.KuyFullscreenImageViewer
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.feed
import com.example.olahragakuy.ui.i18n.profile
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.google.firebase.auth.FirebaseAuth

private fun resolveUserPostId(post: UserPost): String =
    post.documentId.ifBlank { post.id.toString() }

@Composable
fun ProfileScreen(
    initialUsername: String = "BibiOlahraga",
    initialDisplayName: String = initialUsername,
    followers: Int = 4,
    following: Int = 5,
    initialBio: String = "You Can Do it",
    initialTab: Int = 0, // 0 = Foto (Grid), 1 = Feed, 2 = Ditandai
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
    currentUserId: String? = null,
    onOpenPostDetail: ((postId: String) -> Unit)? = null,
    onAuthorClick: ((userId: String, displayName: String) -> Unit)? = null,
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val language = LocalAppLanguage.current
    val strings = LocalAppStrings.current

    val resolvedCurrentUserId = remember(currentUserId, isPreview) {
        currentUserId?.trim()?.takeIf { it.isNotEmpty() }
            ?: if (isPreview) null else currentUserOrNull()?.uid
    }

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

    // Hoist state scroll agar posisi scroll & tab aktif terjaga saat berpindah tab maupun kembali dari PostDetailScreen.
    val photoGridState = rememberLazyGridState()
    val feedListState = rememberLazyListState()
    val taggedListState = rememberLazyListState()

    var activeImageViewerPostId by remember { mutableStateOf<String?>(null) }
    var activeImageViewerInitialPage by remember { mutableIntStateOf(0) }
    var activeCommentPostId by remember { mutableStateOf<String?>(null) }

    val liveProfiles by LiveUserProfileCache.profiles.collectAsState()
    LaunchedEffect(taggedPosts, isPreview) {
        if (!isPreview) {
            val uids = buildList {
                taggedPosts.forEach { post ->
                    if (post.authorId.isNotBlank()) add(post.authorId)
                    post.taggedFriends.forEach { friend ->
                        if (friend.uid.isNotBlank()) add(friend.uid)
                    }
                }
            }
            if (uids.isNotEmpty()) {
                LiveUserProfileCache.ensureLoaded(uids)
            }
        }
    }
    val hydratedTaggedPosts = remember(taggedPosts, liveProfiles, isPreview) {
        if (isPreview || liveProfiles.isEmpty()) {
            taggedPosts
        } else {
            taggedPosts.map { hydrateUserPostWithLiveProfiles(it, liveProfiles) }
        }
    }

    val handleLikeUserPost: (UserPost) -> Unit = { targetPost ->
        if (!isPreview) {
            val targetPostId = resolveUserPostId(targetPost)
            val effectiveAuthorName = normalizeDisplayName(targetPost.authorDisplayName)
                .ifEmpty { resolvedDisplayName }
            val effectiveAuthorUsername = targetPost.authorUsername.ifBlank { currentState.safeUsername }
            val uiModel = PostUiModel(
                id = targetPostId,
                authorId = targetPost.authorId,
                authorName = effectiveAuthorName,
                time = targetPost.time,
                caption = targetPost.caption,
                imageUrl = targetPost.effectiveImageUrls.firstOrNull(),
                imageUrls = targetPost.effectiveImageUrls,
                category = targetPost.category,
                taggedNames = targetPost.taggedNames,
                taggedFriends = targetPost.taggedFriends,
                likesCount = targetPost.likesCount.toLong(),
                likedByIds = targetPost.likedByIds,
                commentsCount = targetPost.commentsCount.toLong(),
                sharesCount = targetPost.sharesCount.toLong(),
                authorDisplayName = effectiveAuthorName,
                authorUsername = effectiveAuthorUsername,
                authorPhotoUrl = (targetPost.authorPhotoUrl ?: photoUrl).orEmpty(),
            )
            togglePostLike(post = uiModel)
        }
    }

    val handleShareUserPost: (UserPost) -> Unit = { targetPost ->
        if (!isPreview) {
            val authorName = normalizeDisplayName(targetPost.authorDisplayName)
                .ifEmpty { resolvedDisplayName }
            val primaryImageUrl = targetPost.effectiveImageUrls.firstOrNull()
            val shareText = buildString {
                append("$authorName: ${targetPost.caption}")
                if (!primaryImageUrl.isNullOrBlank()) {
                    append("\n$primaryImageUrl")
                }
            }
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            runCatching {
                context.startActivity(
                    Intent.createChooser(
                        shareIntent,
                        AppStringsProvider.get(context).feed.sharePostChooserTitle,
                    ),
                )
            }
        }
    }

    val handleShareProfile: () -> Unit = {
        if (!isPreview) {
            val activeStrings = AppStringsProvider.get(context)
            val handle = formatUsernameHandle(
                rawUsername = currentState.safeUsername,
                fallbackDisplayName = resolvedDisplayName,
            )
            val shareText = activeStrings.profile.shareProfileText(
                displayName = resolvedDisplayName,
                usernameHandle = handle,
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            runCatching {
                context.startActivity(
                    Intent.createChooser(
                        shareIntent,
                        activeStrings.profile.shareProfileChooserTitle,
                    ),
                )
            }
        }
    }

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

            val resolvedAuthorClick = onAuthorClick ?: onTaggedFriendClick
            val activeViewerPost = activeImageViewerPostId?.let { targetId ->
                (feedPosts + hydratedTaggedPosts).firstOrNull { resolveUserPostId(it) == targetId }
            }

            Box(modifier = Modifier.fillMaxSize()) {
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
                            onShareProfile = handleShareProfile,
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
                        ProfileContentTab.GRID -> ProfileGridContent(
                            posts = gridPosts,
                            tagged = false,
                            emptyMessage = strings.profile.emptyPhotosMessage,
                            gridState = photoGridState,
                            onPostClick = { post ->
                                onPostClick(post)
                                onOpenPostDetail?.invoke(resolveUserPostId(post))
                            },
                            modifier = contentModifier,
                            header = header,
                        )
                        ProfileContentTab.FEED -> ProfileFeedContent(
                            username = currentState.safeUsername,
                            displayName = resolvedDisplayName,
                            photoUrl = photoUrl,
                            posts = feedPosts,
                            onPostClick = { post ->
                                onPostClick(post)
                                onOpenPostDetail?.invoke(resolveUserPostId(post))
                            },
                            onDeletePost = onDeletePost,
                            onEditPost = onEditPost,
                            onOpenEditPost = onOpenEditPost,
                            onCommentPost = { post ->
                                activeCommentPostId = resolveUserPostId(post)
                            },
                            onLikePost = handleLikeUserPost,
                            onSharePost = handleShareUserPost,
                            onTaggedFriendClick = onTaggedFriendClick,
                            listState = feedListState,
                            currentUserId = resolvedCurrentUserId,
                            onImageClickAt = { post, pageIndex ->
                                activeImageViewerPostId = resolveUserPostId(post)
                                activeImageViewerInitialPage = pageIndex.coerceAtLeast(0)
                            },
                            onAuthorClick = resolvedAuthorClick,
                            modifier = contentModifier,
                            header = header,
                        )
                        ProfileContentTab.TAGGED -> ProfileTaggedFeedContent(
                            posts = hydratedTaggedPosts,
                            onPostClick = { post ->
                                onPostClick(post)
                                onOpenPostDetail?.invoke(resolveUserPostId(post))
                            },
                            onAuthorClick = resolvedAuthorClick,
                            onTaggedFriendClick = onTaggedFriendClick,
                            onLikePost = handleLikeUserPost,
                            onCommentPost = { post ->
                                activeCommentPostId = resolveUserPostId(post)
                            },
                            onSharePost = handleShareUserPost,
                            currentUserId = resolvedCurrentUserId,
                            emptyMessage = strings.profile.emptyTaggedPostsMessage,
                            listState = taggedListState,
                            modifier = contentModifier,
                            header = header,
                            onImageClickAt = { post, pageIndex ->
                                activeImageViewerPostId = resolveUserPostId(post)
                                activeImageViewerInitialPage = pageIndex.coerceAtLeast(0)
                            },
                        )
                    }
                }

                // Fullscreen Image Viewer di root Box terluar (di atas Scaffold & BottomNavBar)
                val viewerImages = activeViewerPost?.effectiveImageUrls.orEmpty()
                if (activeViewerPost != null && viewerImages.isNotEmpty()) {
                    val activePostId = resolveUserPostId(activeViewerPost)
                    val mergedLikedIds = if (isPreview) {
                        activeViewerPost.likedByIds
                    } else {
                        LocalLikedByIds[activePostId] ?: activeViewerPost.likedByIds
                    }
                    val deltaLikes = mergedLikedIds.size - activeViewerPost.likedByIds.size
                    val liveLikesCount = (activeViewerPost.likesCount + deltaLikes)
                        .coerceAtLeast(mergedLikedIds.size)
                        .coerceAtLeast(0)
                    val isViewerLiked = resolvedCurrentUserId != null &&
                        mergedLikedIds.contains(resolvedCurrentUserId)

                    KuyFullscreenImageViewer(
                        imageUrls = viewerImages,
                        initialPage = activeImageViewerInitialPage,
                        caption = activeViewerPost.caption,
                        isLiked = isViewerLiked,
                        likesCount = liveLikesCount,
                        commentsCount = activeViewerPost.commentsCount.coerceAtLeast(0),
                        sharesCount = activeViewerPost.sharesCount.coerceAtLeast(0),
                        onDismiss = {
                            activeImageViewerPostId = null
                            activeImageViewerInitialPage = 0
                        },
                        onLikeClick = { handleLikeUserPost(activeViewerPost) },
                        onCommentClick = {
                            activeImageViewerPostId = null
                            activeImageViewerInitialPage = 0
                            activeCommentPostId = activePostId
                        },
                        onShareClick = { handleShareUserPost(activeViewerPost) },
                    )
                }

                CommentOverlay(
                    visible = activeCommentPostId != null,
                    postId = activeCommentPostId,
                    onDismiss = { activeCommentPostId = null },
                )
            }
        }
    }
}

@Preview(name = "Profil Foto Grid (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun ProfilePhotoGridPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        val samplePosts = listOf(
            UserPost(
                id = 1,
                caption = "Lari pagi 5K!",
                time = "2 jam lalu",
                imageUrl = "https://example.com/1a.jpg",
                imageUrls = listOf(
                    "https://example.com/1a.jpg",
                    "https://example.com/1b.jpg",
                    "https://example.com/1c.jpg",
                ),
                likesCount = 12,
                commentsCount = 3,
            ),
            UserPost(2, "Badminton sore bareng teman", "1 hari lalu", imageUrl = "https://example.com/2.jpg", likesCount = 8),
            UserPost(3, "Stretching 15 menit", "2 hari lalu", imageUrl = null),
            UserPost(4, "Sepeda santai akhir pekan", "3 hari lalu", imageUrl = "https://example.com/3.jpg", likesCount = 15),
        )
        ProfileScreen(
            initialUsername = "bibi.olahraga",
            initialDisplayName = "Bibi Olahraga",
            followers = 42,
            following = 19,
            initialBio = "Pelan-pelan yang penting konsisten!",
            initialTab = 0,
            feedPosts = samplePosts,
            gridPosts = samplePosts,
            unreadChatCount = 2,
        )
    }
}

@Preview(name = "Own Profile Photo Grid (EN)", showBackground = true, showSystemUi = true)
@Composable
private fun ProfileScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        val samplePosts = listOf(
            UserPost(
                id = 1,
                caption = "Morning 5K run done!",
                time = "2 jam lalu",
                imageUrl = "https://example.com/1a.jpg",
                imageUrls = listOf(
                    "https://example.com/1a.jpg",
                    "https://example.com/1b.jpg",
                    "https://example.com/1c.jpg",
                ),
                category = "Kardio",
                likesCount = 12,
                commentsCount = 3,
            ),
            UserPost(2, "Evening badminton rally!", "1 hari lalu", imageUrl = "https://example.com/2.jpg", likesCount = 8),
            UserPost(3, "Quick stretching session", "2 hari lalu", imageUrl = null),
            UserPost(4, "Weekend cycling loop", "3 hari lalu", imageUrl = "https://example.com/3.jpg", likesCount = 15),
        )
        ProfileScreen(
            initialUsername = "bibi.olahraga",
            initialDisplayName = "Bibi Olahraga",
            followers = 42,
            following = 19,
            initialBio = "Keep moving forward!",
            initialTab = 0,
            feedPosts = samplePosts,
            gridPosts = samplePosts,
            unreadChatCount = 2,
        )
    }
}

@Preview(name = "Profil Feed (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun ProfileFeedPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ProfileScreen(
            initialUsername = "bibi.olahraga",
            initialDisplayName = "Bibi Olahraga",
            initialTab = 1,
            feedPosts = listOf(
                UserPost(
                    id = 1,
                    caption = "Lari santai 3 km pagi ini bareng komunitas!",
                    time = "2 jam lalu",
                    imageUrl = "https://example.com/feed-1.jpg",
                    imageUrls = listOf(
                        "https://example.com/feed-1.jpg",
                        "https://example.com/feed-2.jpg",
                        "https://example.com/feed-3.jpg",
                    ),
                    category = "Lari",
                    likesCount = 7,
                    commentsCount = 2,
                ),
            ),
        )
    }
}

@Preview(name = "Profil Ditandai Opsi A (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun ProfileTaggedPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ProfileScreen(
            initialUsername = "bibi.olahraga",
            initialDisplayName = "Bibi Olahraga",
            initialTab = 2,
            taggedPosts = listOf(
                UserPost(
                    id = 2,
                    caption = "Latihan bersama di taman pagi ini!",
                    time = "1 jam lalu",
                    imageUrl = "https://example.com/tag1.jpg",
                    imageUrls = listOf(
                        "https://example.com/tag1.jpg",
                        "https://example.com/tag2.jpg",
                        "https://example.com/tag3.jpg",
                    ),
                    authorId = "u-raka",
                    authorDisplayName = "Raka Pratama",
                    authorUsername = "rakapratama",
                    likesCount = 6,
                    commentsCount = 1,
                ),
            ),
        )
    }
}

@Preview(name = "Profile Tagged Empty (EN)", showBackground = true, showSystemUi = true)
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
