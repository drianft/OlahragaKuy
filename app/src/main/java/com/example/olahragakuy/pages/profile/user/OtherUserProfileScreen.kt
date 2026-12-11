package com.example.olahragakuy.pages.profile.user

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import com.example.olahragakuy.pages.posts.LocalLikedByIds
import com.example.olahragakuy.pages.posts.PostQuickReplyComposerHost
import com.example.olahragakuy.pages.posts.currentUserOrNull
import com.example.olahragakuy.pages.posts.hydratePostWithLiveProfiles
import com.example.olahragakuy.pages.posts.showSharePostInDevelopmentFeedback
import com.example.olahragakuy.pages.posts.togglePostLike
import com.example.olahragakuy.pages.profile.admin.ReportPostDialog
import com.example.olahragakuy.pages.profile.admin.ReportSubmittedDialog
import com.example.olahragakuy.pages.profile.admin.ReportSubmittedFeedback
import com.example.olahragakuy.pages.profile.admin.submitUserPostReport
import com.example.olahragakuy.ui.components.HomeNavTab
import com.example.olahragakuy.ui.components.KuyBottomNavBar
import com.example.olahragakuy.ui.components.KuyFullscreenImageViewer
import com.example.olahragakuy.ui.components.LocalKuyRefresh
import com.example.olahragakuy.ui.components.addRefreshableSnapshotListener
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.i18n.profile
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

private fun resolveOtherProfilePostId(post: UserPost): String =
    post.documentId.ifBlank { post.id.toString() }

@Composable
fun OtherUserProfileScreen(
    targetUserId: String,
    initialDisplayName: String,
    onBack: () -> Unit,
    onMessageClick: (targetUid: String, targetName: String) -> Unit,
    onTabSelected: (HomeNavTab) -> Unit = {},
    onHomeClick: () -> Unit = {},
    unreadChatCount: Int = 0,
    onTaggedFriendClick: ((userId: String, displayName: String) -> Unit)? = null,
    onOpenPostDetail: ((postId: String) -> Unit)? = null,
    onOpenFollowList: (
        userId: String,
        displayName: String,
        username: String,
        initialTab: FollowListTab,
    ) -> Unit = { _, _, _, _ -> },
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val profileStrings = strings.profile
    val commonStrings = strings.common
    val language = LocalAppLanguage.current
    val currentLanguage by rememberUpdatedState(language)
    val refreshRegistry = LocalKuyRefresh.current
    val currentUser = remember(isPreview) {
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
    val cleanTargetUid = targetUserId.trim()
    val cleanInitialDisplayName = normalizeDisplayName(initialDisplayName)
    val fallbackDisplayName = cleanInitialDisplayName.ifEmpty { profileStrings.defaultUserName }
    val currentFallbackDisplayName by rememberUpdatedState(fallbackDisplayName)
    val fallbackUsername = resolveSafeUsernameFallback(
        rawUsername = null,
        rawDisplayName = fallbackDisplayName,
    )

    var profile by remember(cleanTargetUid, cleanInitialDisplayName) {
        mutableStateOf(
            UserProfileSummary(
                username = fallbackUsername,
                displayName = cleanInitialDisplayName,
                bio = "",
            ),
        )
    }
    var userPosts by remember(cleanTargetUid, cleanInitialDisplayName) { mutableStateOf<List<UserPost>>(emptyList()) }
    var taggedPosts by remember(cleanTargetUid, cleanInitialDisplayName) { mutableStateOf<List<UserPost>>(emptyList()) }
    var followersSubCount by remember(cleanTargetUid) { mutableIntStateOf(0) }
    var followingSubCount by remember(cleanTargetUid) { mutableIntStateOf(0) }
    var isFollowing by remember(cleanTargetUid) { mutableStateOf(false) }
    var initialFollowingLoaded by remember(cleanTargetUid) { mutableStateOf<Boolean?>(null) }
    var preFollowFollowersCount by remember(cleanTargetUid) { mutableStateOf<Int?>(null) }
    var followBusy by remember(cleanTargetUid) { mutableStateOf(false) }
    var loading by remember(cleanTargetUid, cleanInitialDisplayName, isPreview) { mutableStateOf(!isPreview) }
    var loadError by remember(cleanTargetUid) { mutableStateOf(false) }
    var actionError by remember(cleanTargetUid) { mutableStateOf<String?>(null) }
    var postPendingReport by remember(cleanTargetUid) { mutableStateOf<UserPost?>(null) }
    var reportSubmitting by remember(cleanTargetUid) { mutableStateOf(false) }
    var reportFeedback by remember(cleanTargetUid) { mutableStateOf<ReportSubmittedFeedback?>(null) }
    var retry by remember(cleanTargetUid) { mutableIntStateOf(0) }

    DisposableEffect(cleanTargetUid, cleanInitialDisplayName, currentUser?.uid, retry, isPreview) {
        if (isPreview) {
            loading = false
            onDispose { }
        } else {
            val db = FirebaseFirestore.getInstance()
            val registrations = mutableListOf<ListenerRegistration>()
            loading = true

            if (cleanTargetUid.isNotEmpty()) {
                registrations += db.collection("users")
                    .document(cleanTargetUid)
                    .addRefreshableSnapshotListener(refreshRegistry) { document, error ->
                        if (error != null) {
                            loadError = shouldShowProfileLoadError(error.code.name)
                        } else {
                            profile = parseUserProfileSnapshot(
                                data = document?.data.orEmpty(),
                                fallbackName = currentFallbackDisplayName,
                                language = currentLanguage,
                            )
                            loadError = false
                        }
                        loading = false
                    }

                registrations += db.collection("users")
                    .document(cleanTargetUid)
                    .collection("followers")
                    .addRefreshableSnapshotListener(refreshRegistry) { snapshot, _ ->
                        if (snapshot != null) {
                            followersSubCount = snapshot.size()
                        }
                    }

                registrations += db.collection("users")
                    .document(cleanTargetUid)
                    .collection("following")
                    .addRefreshableSnapshotListener(refreshRegistry) { snapshot, _ ->
                        if (snapshot != null) {
                            followingSubCount = snapshot.size()
                        }
                    }

                registrations += db.collection("posts")
                    .whereEqualTo("authorId", cleanTargetUid)
                    .addRefreshableSnapshotListener(refreshRegistry) { snapshot, _ ->
                        if (snapshot != null) {
                            val byId = snapshot.documents.toSortedUserPosts(language = currentLanguage)
                            if (byId.isNotEmpty()) {
                                userPosts = byId
                            } else {
                                val fallbackAuthorName = cleanInitialDisplayName.ifEmpty { currentFallbackDisplayName }
                                db.collection("posts")
                                    .whereEqualTo("authorName", fallbackAuthorName)
                                    .get()
                                    .addOnSuccessListener { fallbackSnap ->
                                        if (userPosts.isEmpty() && fallbackSnap != null) {
                                            userPosts = fallbackSnap.documents.toSortedUserPosts(
                                                language = currentLanguage,
                                            )
                                        }
                                    }
                            }
                        }
                    }

                registrations += db.collection("posts")
                    .whereArrayContains("taggedFriendIds", cleanTargetUid)
                    .addRefreshableSnapshotListener(refreshRegistry) { snapshot, _ ->
                        if (snapshot != null) {
                            taggedPosts = snapshot.documents.toSortedUserPosts(language = currentLanguage)
                        }
                    }

                if (currentUser != null && currentUser.uid != cleanTargetUid) {
                    registrations += db.collection("users")
                        .document(currentUser.uid)
                        .collection("following")
                        .document(cleanTargetUid)
                        .addRefreshableSnapshotListener(refreshRegistry) { doc, _ ->
                            val exists = doc?.exists() == true
                            if (!followBusy) {
                                initialFollowingLoaded = exists
                                isFollowing = exists
                            }
                        }
                }
            } else {
                val queryFallbackName = cleanInitialDisplayName.ifEmpty { currentFallbackDisplayName }
                registrations += db.collection("users")
                    .whereEqualTo("username", queryFallbackName)
                    .limit(1)
                    .addRefreshableSnapshotListener(refreshRegistry) { userSnap, _ ->
                        val doc = userSnap?.documents?.firstOrNull()
                        if (doc != null) {
                            profile = parseUserProfileSnapshot(
                                data = doc.data.orEmpty(),
                                fallbackName = currentFallbackDisplayName,
                                language = currentLanguage,
                            )
                        }
                    }

                registrations += db.collection("posts")
                    .whereEqualTo("authorName", queryFallbackName)
                    .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                        if (error != null) {
                            loadError = shouldShowProfileLoadError(error.code.name)
                        } else if (snapshot != null) {
                            userPosts = snapshot.documents.toSortedUserPosts(language = currentLanguage)
                            loadError = false
                        }
                        loading = false
                    }
            }

            onDispose {
                registrations.forEach { it.remove() }
            }
        }
    }

    val resolvedDisplayName = normalizeDisplayName(profile.displayName)
        .ifEmpty { fallbackDisplayName }
    val resolvedUsername = resolveSafeUsernameFallback(
        rawUsername = profile.username,
        rawDisplayName = resolvedDisplayName,
    )

    val liveBaseFollowers = maxOf(profile.followersCount, followersSubCount)
    val displayedFollowers = if (followBusy && preFollowFollowersCount == liveBaseFollowers) {
        calculateFollowerDisplayCount(
            baseFollowers = liveBaseFollowers,
            wasInitiallyFollowing = initialFollowingLoaded ?: !isFollowing,
            isCurrentlyFollowing = isFollowing,
        )
    } else {
        liveBaseFollowers
    }

    if (loading) {
        BackHandler(onBack = onBack)
        Scaffold(containerColor = HomeNavy) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = OrangeBright)
            }
        }
    } else {
        OtherUserProfileContent(
            username = resolvedUsername,
            displayName = resolvedDisplayName,
            bio = profile.bio,
            photoUrl = profile.photoUrl,
            postsCount = maxOf(userPosts.size, profile.postsCount),
            followers = displayedFollowers,
            following = maxOf(profile.followingCount, followingSubCount),
            isFollowing = isFollowing,
            followEnabled = !followBusy &&
                currentUser != null &&
                cleanTargetUid.isNotEmpty() &&
                currentUser.uid != cleanTargetUid,
            feedPosts = userPosts,
            gridPosts = userPosts,
            taggedPosts = taggedPosts,
            onBack = onBack,
            onToggleFollow = {
                val user = currentUser
                if (user == null) {
                    actionError = AppStringsProvider.get(context).profile.signInToFollowError
                } else if (!followBusy) {
                    followBusy = true
                    preFollowFollowersCount = liveBaseFollowers
                    val targetState = !isFollowing
                    isFollowing = targetState
                    toggleFollowUser(
                        currentUser = user,
                        targetUid = cleanTargetUid,
                        targetUsername = resolvedUsername,
                        targetDisplayName = resolvedDisplayName,
                        targetPhotoUrl = profile.photoUrl,
                        currentlyFollowing = !targetState,
                        onSuccess = { nowFollowing ->
                            initialFollowingLoaded = nowFollowing
                            isFollowing = nowFollowing
                            preFollowFollowersCount = null
                            followBusy = false
                        },
                        onError = { err ->
                            isFollowing = !targetState
                            preFollowFollowersCount = null
                            followBusy = false
                            actionError = err
                        },
                        language = AppLanguageHolder.resolve(context),
                    )
                }
            },
            onMessageClick = {
                val resolvedUid = cleanTargetUid.ifEmpty {
                    "user_${resolvedUsername.lowercase().replace(Regex("[^a-z0-9]+"), "_")}"
                }
                onMessageClick(resolvedUid, resolvedDisplayName)
            },
            onReportPost = { post -> postPendingReport = post },
            onTaggedFriendClick = onTaggedFriendClick,
            onTabSelected = onTabSelected,
            onHomeClick = onHomeClick,
            unreadChatCount = unreadChatCount,
            currentUserId = if (isPreview) null else currentUser?.uid,
            onOpenPostDetail = onOpenPostDetail,
            onFollowersClick = if (!isPreview && cleanTargetUid.isNotEmpty()) {
                { onOpenFollowList(cleanTargetUid, resolvedDisplayName, resolvedUsername, FollowListTab.FOLLOWERS) }
            } else {
                null
            },
            onFollowingClick = if (!isPreview && cleanTargetUid.isNotEmpty()) {
                { onOpenFollowList(cleanTargetUid, resolvedDisplayName, resolvedUsername, FollowListTab.FOLLOWING) }
            } else {
                null
            },
        )
    }

    postPendingReport?.let { targetPost ->
        val reportedName = resolvedDisplayName.ifBlank { resolvedUsername }
        ReportPostDialog(
            reportedUsername = reportedName,
            submitting = reportSubmitting,
            onDismiss = { postPendingReport = null },
            onSubmit = { category, description ->
                reportSubmitting = true
                submitUserPostReport(
                    post = targetPost,
                    reportedUserId = cleanTargetUid,
                    reportedUsername = reportedName,
                    reportCategory = category,
                    reportDescription = description,
                    onSuccess = {
                        reportSubmitting = false
                        postPendingReport = null
                        reportFeedback = ReportSubmittedFeedback(
                            reportedUsername = reportedName,
                            reportCategory = category,
                        )
                    },
                    onError = { err ->
                        reportSubmitting = false
                        postPendingReport = null
                        actionError = err
                    },
                )
            },
        )
    }

    reportFeedback?.let { feedback ->
        ReportSubmittedDialog(
            reportedUsername = feedback.reportedUsername,
            reportCategory = feedback.reportCategory,
            onDismiss = { reportFeedback = null },
        )
    }

    if (loadError) {
        AlertDialog(
            onDismissRequest = { loadError = false },
            title = { Text(profileStrings.profileLoadErrorTitle) },
            text = { Text(profileStrings.otherProfileLoadErrorMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        loadError = false
                        retry++
                    },
                ) { Text(commonStrings.retry) }
            },
            dismissButton = {
                TextButton(onClick = { loadError = false }) { Text(commonStrings.close) }
            },
        )
    }

    actionError?.let { msg ->
        AlertDialog(
            onDismissRequest = { actionError = null },
            title = { Text(commonStrings.information) },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { actionError = null }) { Text(commonStrings.gotIt) }
            },
        )
    }
}

@Composable
internal fun OtherUserProfileContent(
    username: String,
    displayName: String,
    bio: String,
    photoUrl: String? = null,
    postsCount: Int = 0,
    followers: Int = 0,
    following: Int = 0,
    isFollowing: Boolean = false,
    followEnabled: Boolean = true,
    initialTab: ProfileContentTab = ProfileContentTab.GRID,
    feedPosts: List<UserPost> = emptyList(),
    gridPosts: List<UserPost> = emptyList(),
    taggedPosts: List<UserPost> = emptyList(),
    onBack: () -> Unit = {},
    onToggleFollow: () -> Unit = {},
    onMessageClick: () -> Unit = {},
    onPostClick: (UserPost) -> Unit = {},
    onReportPost: ((UserPost) -> Unit)? = null,
    onTaggedFriendClick: ((userId: String, displayName: String) -> Unit)? = null,
    onTabSelected: (HomeNavTab) -> Unit = {},
    onHomeClick: () -> Unit = {},
    unreadChatCount: Int = 0,
    currentUserId: String? = null,
    onOpenPostDetail: ((postId: String) -> Unit)? = null,
    onFollowersClick: (() -> Unit)? = null,
    onFollowingClick: (() -> Unit)? = null,
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val language = LocalAppLanguage.current
    val profileStrings = LocalAppStrings.current.profile
    var selectedTab by rememberSaveable { mutableStateOf(initialTab) }
    val resolvedDisplayName = normalizeDisplayName(displayName)
        .ifEmpty { normalizeDisplayName(username).ifEmpty { profileStrings.defaultUserName } }
    val resolvedUsername = resolveSafeUsernameFallback(
        rawUsername = username,
        rawDisplayName = resolvedDisplayName,
    )
    val resolvedCurrentUserId = remember(currentUserId, isPreview) {
        currentUserId?.trim()?.takeIf { it.isNotEmpty() }
            ?: if (isPreview) null else currentUserOrNull()?.uid
    }

    // Hoist state scroll agar posisi scroll & tab aktif terjaga saat kembali dari PostDetailScreen.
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
            val targetPostId = resolveOtherProfilePostId(targetPost)
            val isOwnFeedPost = feedPosts.any { resolveOtherProfilePostId(it) == targetPostId }
            val uiModel = if (isOwnFeedPost) {
                targetPost.toPostUiModel(
                    fallbackDisplayName = resolvedDisplayName,
                    fallbackUsername = resolvedUsername,
                    fallbackPhotoUrl = photoUrl,
                    language = language,
                )
            } else {
                targetPost.toPostUiModel(language = language)
            }
            togglePostLike(post = hydratePostWithLiveProfiles(uiModel, liveProfiles))
        }
    }

    val handleShareUserPost: (UserPost) -> Unit = {
        if (!isPreview) {
            showSharePostInDevelopmentFeedback(context)
        }
    }

    BackHandler(onBack = onBack)

    val activeViewerPost = activeImageViewerPostId?.let { targetId ->
        (feedPosts + hydratedTaggedPosts).firstOrNull { resolveOtherProfilePostId(it) == targetId }
    }
    val activeReplyPost = activeCommentPostId?.let { targetId ->
        val ownFeedPost = feedPosts.firstOrNull { resolveOtherProfilePostId(it) == targetId }
        val baseModel = when {
            ownFeedPost != null -> ownFeedPost.toPostUiModel(
                fallbackDisplayName = resolvedDisplayName,
                fallbackUsername = resolvedUsername,
                fallbackPhotoUrl = photoUrl,
                language = language,
            )
            else -> hydratedTaggedPosts.firstOrNull { resolveOtherProfilePostId(it) == targetId }
                ?.toPostUiModel(language = language)
        }
        baseModel?.let { model ->
            if (isPreview || liveProfiles.isEmpty()) {
                model
            } else {
                hydratePostWithLiveProfiles(model, liveProfiles)
            }
        }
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
                    username = resolvedUsername,
                    displayName = resolvedDisplayName,
                    postsCount = maxOf(postsCount, maxOf(feedPosts.size, gridPosts.size)),
                    followers = followers,
                    following = following,
                    bio = bio,
                    photoUrl = photoUrl,
                    showBackButton = true,
                    // Top inset status bar sudah diterapkan oleh Scaffold padding di contentModifier.
                    applyTopBarStatusBarsPadding = false,
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    onBack = onBack,
                    onMenu = {},
                    onEditProfile = onToggleFollow,
                    onShareProfile = onMessageClick,
                    showMenu = false,
                    primaryActionLabel = if (isFollowing) profileStrings.followingButton else profileStrings.followButton,
                    secondaryActionLabel = profileStrings.messageButton,
                    primaryActionSelected = isFollowing,
                    primaryActionEnabled = followEnabled,
                    onFollowersClick = onFollowersClick,
                    onFollowingClick = onFollowingClick,
                )
            }
            val contentModifier = Modifier
                .fillMaxSize()
                .padding(padding)
            when (selectedTab) {
                ProfileContentTab.GRID -> ProfileGridContent(
                    posts = gridPosts,
                    tagged = false,
                    emptyMessage = profileStrings.emptyPhotosMessage,
                    gridState = photoGridState,
                    onPostClick = { post ->
                        onPostClick(post)
                        onOpenPostDetail?.invoke(resolveOtherProfilePostId(post))
                    },
                    modifier = contentModifier,
                    header = header,
                )
                ProfileContentTab.FEED -> ProfileFeedContent(
                    username = resolvedUsername,
                    displayName = resolvedDisplayName,
                    photoUrl = photoUrl,
                    posts = feedPosts,
                    onPostClick = { post ->
                        onPostClick(post)
                        onOpenPostDetail?.invoke(resolveOtherProfilePostId(post))
                    },
                    onReportPost = onReportPost,
                    onCommentPost = { post ->
                        activeCommentPostId = resolveOtherProfilePostId(post)
                    },
                    onLikePost = handleLikeUserPost,
                    onSharePost = handleShareUserPost,
                    onTaggedFriendClick = onTaggedFriendClick,
                    listState = feedListState,
                    currentUserId = resolvedCurrentUserId,
                    onImageClickAt = { post, pageIndex ->
                        activeImageViewerPostId = resolveOtherProfilePostId(post)
                        activeImageViewerInitialPage = pageIndex.coerceAtLeast(0)
                    },
                    onAuthorClick = onTaggedFriendClick,
                    modifier = contentModifier,
                    header = header,
                )
                ProfileContentTab.TAGGED -> ProfileTaggedFeedContent(
                    posts = hydratedTaggedPosts,
                    onPostClick = { post ->
                        onPostClick(post)
                        onOpenPostDetail?.invoke(resolveOtherProfilePostId(post))
                    },
                    onAuthorClick = onTaggedFriendClick,
                    onTaggedFriendClick = onTaggedFriendClick,
                    onLikePost = handleLikeUserPost,
                    onCommentPost = { post ->
                        activeCommentPostId = resolveOtherProfilePostId(post)
                    },
                    onSharePost = handleShareUserPost,
                    currentUserId = resolvedCurrentUserId,
                    emptyMessage = profileStrings.emptyTaggedPostsMessage,
                    listState = taggedListState,
                    modifier = contentModifier,
                    header = header,
                    onImageClickAt = { post, pageIndex ->
                        activeImageViewerPostId = resolveOtherProfilePostId(post)
                        activeImageViewerInitialPage = pageIndex.coerceAtLeast(0)
                    },
                )
            }
        }

        // Fullscreen Image Viewer di root Box terluar (di atas Scaffold & BottomNavBar)
        val viewerImages = activeViewerPost?.effectiveImageUrls.orEmpty()
        if (activeViewerPost != null && viewerImages.isNotEmpty()) {
            val activePostId = resolveOtherProfilePostId(activeViewerPost)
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

        PostQuickReplyComposerHost(
            post = activeReplyPost,
            onDismiss = { activeCommentPostId = null },
        )
    }
}

@Preview(name = "Profil Orang - Foto Grid (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun OtherUserProfileGridPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        val samplePosts = listOf(
            UserPost(
                id = 1,
                caption = "Jogging pagi di taman!",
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
            UserPost(2, "Pemanasan sebelum lari", "1 hari lalu", imageUrl = "https://example.com/2.jpg", likesCount = 7),
            UserPost(3, "Update jadwal lari santai", "2 hari lalu", imageUrl = null),
            UserPost(4, "Finish 5K pertama!", "3 hari lalu", imageUrl = "https://example.com/3.jpg", likesCount = 21),
        )
        OtherUserProfileContent(
            username = "pecinta.jogging",
            displayName = "Pecinta Jogging",
            bio = "Be yourself and Never Surrender",
            postsCount = samplePosts.size,
            followers = 128,
            following = 64,
            feedPosts = samplePosts,
            gridPosts = samplePosts,
            initialTab = ProfileContentTab.GRID,
            unreadChatCount = 2,
        )
    }
}

@Preview(name = "Other User Profile - Photo Grid (EN)", showBackground = true, showSystemUi = true)
@Composable
private fun OtherUserProfileEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        val samplePosts = listOf(
            UserPost(
                id = 1,
                caption = "Morning jog in the park!",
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
            UserPost(2, "Quick warm-up before run", "1 hari lalu", imageUrl = "https://example.com/2.jpg", likesCount = 7),
            UserPost(3, "Rest day notes", "2 hari lalu", imageUrl = null),
            UserPost(4, "First 5K milestone!", "3 hari lalu", imageUrl = "https://example.com/3.jpg", likesCount = 21),
        )
        OtherUserProfileContent(
            username = "pecinta.jogging",
            displayName = "Pecinta Jogging",
            bio = "Be yourself and never surrender",
            postsCount = samplePosts.size,
            followers = 128,
            following = 64,
            isFollowing = false,
            feedPosts = samplePosts,
            gridPosts = samplePosts,
            initialTab = ProfileContentTab.GRID,
            unreadChatCount = 2,
        )
    }
}

@Preview(name = "Profil Orang - Feed (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun OtherUserProfileFeedPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        val samplePosts = listOf(
            UserPost(
                id = 1,
                caption = "Ayoo jogging guysss",
                time = "2 hari lalu",
                imageUrl = "https://example.com/1a.jpg",
                imageUrls = listOf(
                    "https://example.com/1a.jpg",
                    "https://example.com/1b.jpg",
                    "https://example.com/1c.jpg",
                ),
                likesCount = 9,
                commentsCount = 2,
            ),
        )
        OtherUserProfileContent(
            username = "pecinta.jogging",
            displayName = "Pecinta Jogging",
            bio = "Be yourself and Never Surrender",
            postsCount = 3,
            followers = 24,
            following = 42,
            isFollowing = true,
            feedPosts = samplePosts,
            gridPosts = samplePosts,
            initialTab = ProfileContentTab.FEED,
            unreadChatCount = 2,
        )
    }
}

@Preview(name = "Profil Orang - Ditandai Opsi A (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun OtherUserProfileTaggedPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        OtherUserProfileContent(
            username = "pecinta.jogging",
            displayName = "Pecinta Jogging",
            bio = "Be yourself and Never Surrender",
            postsCount = 10,
            followers = 128,
            following = 64,
            taggedPosts = listOf(
                UserPost(
                    id = 10,
                    caption = "Lari sore bareng di lapangan kota!",
                    time = "4 jam lalu",
                    imageUrl = "https://example.com/tag1.jpg",
                    imageUrls = listOf(
                        "https://example.com/tag1.jpg",
                        "https://example.com/tag2.jpg",
                        "https://example.com/tag3.jpg",
                    ),
                    authorId = "u-raka",
                    authorDisplayName = "Raka Pratama",
                    authorUsername = "rakapratama",
                    likesCount = 11,
                    commentsCount = 2,
                ),
            ),
            initialTab = ProfileContentTab.TAGGED,
        )
    }
}
