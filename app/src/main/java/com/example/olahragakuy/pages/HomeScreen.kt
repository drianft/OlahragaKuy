package com.example.olahragakuy.pages

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.pages.posts.CommentOverlay
import com.example.olahragakuy.pages.posts.EditPostTarget
import com.example.olahragakuy.pages.posts.LocalReportedPostIds
import com.example.olahragakuy.pages.posts.PostUiModel
import com.example.olahragakuy.pages.posts.RealtimeBadgeStore
import com.example.olahragakuy.pages.posts.currentUserOrNull
import com.example.olahragakuy.pages.posts.hydratePostWithLiveProfiles
import com.example.olahragakuy.pages.posts.isOwnPost
import com.example.olahragakuy.pages.posts.resolveDisplayName
import com.example.olahragakuy.pages.posts.submitPostReport
import com.example.olahragakuy.pages.posts.syncCurrentUserToFirestore
import com.example.olahragakuy.pages.posts.toPostUiModel
import com.example.olahragakuy.pages.posts.togglePostLike
import com.example.olahragakuy.pages.posts.withLocalState
import com.example.olahragakuy.pages.profile.admin.ReportSubmittedDialog
import com.example.olahragakuy.pages.profile.admin.ReportSubmittedFeedback
import com.example.olahragakuy.pages.profile.user.LiveAuthorProfile
import com.example.olahragakuy.pages.profile.user.LiveUserProfileCache
import com.example.olahragakuy.pages.profile.user.deleteUserPostFromFirestore
import com.example.olahragakuy.ui.components.HomeNavTab
import com.example.olahragakuy.ui.components.HomePostCard
import com.example.olahragakuy.ui.components.KuyBottomNavBar
import com.example.olahragakuy.ui.components.KuyBottomNavHeight
import com.example.olahragakuy.ui.components.KuyFullscreenImageViewer
import com.example.olahragakuy.ui.components.KuyHomeTopBar
import com.example.olahragakuy.ui.components.KuyHomeTopBarHeight
import com.example.olahragakuy.ui.components.LocalKuyRefresh
import com.example.olahragakuy.ui.components.RegisterKuyRefresh
import com.example.olahragakuy.ui.components.ReportPostDialog
import com.example.olahragakuy.ui.components.addRefreshableSnapshotListener
import com.example.olahragakuy.ui.components.isListScrollable
import com.example.olahragakuy.ui.components.localizedLabel
import com.example.olahragakuy.ui.components.rememberHomeFeedScrollState
import com.example.olahragakuy.ui.components.shouldEnableFeedScrollHide
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.i18n.feed
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyButton
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

private val PreviewHomePosts = listOf(
    PostUiModel(
        id = "preview-home-1",
        authorId = "u-budi",
        authorName = "Budi Siregar",
        authorDisplayName = "Budi Siregar",
        authorUsername = "budi_lari",
        time = "12 menit lalu",
        compactTimeLabel = "12m",
        caption = "Pemanasan ringan 10 menit sebelum jalan santai sore. Semangat olahraga tanpa tekanan!",
        category = "Jalan Santai",
        taggedNames = listOf("Siti"),
        likesCount = 14L,
        likedByNames = listOf("Siti", "Raka"),
        commentsCount = 3L,
        sharesCount = 1L,
    ),
    PostUiModel(
        id = "preview-home-2",
        authorId = "u-siti",
        authorName = "Siti Rahma",
        authorDisplayName = "Siti Rahma",
        authorUsername = "siti.sehat",
        time = "2 jam lalu",
        compactTimeLabel = "2j",
        caption = "Baru selesai sesi workout rumahan 15 menit hari ini. Badan langsung lebih segar!",
        imageUrl = "preview://home-photo-1",
        imageUrls = listOf(
            "preview://home-photo-1",
            "preview://home-photo-2",
            "preview://home-photo-3",
        ),
        category = "Workout Rumahan",
        likesCount = 29L,
        commentsCount = 6L,
        sharesCount = 2L,
    ),
)

@Composable
fun HomeScreen(
    streakDaysCount: Int = 0,
    unreadNotificationCount: Int = 0,
    unreadChatCount: Int = 0,
    onStreakClick: () -> Unit = {},
    onCreatePost: () -> Unit = {},
    onEditPost: (EditPostTarget) -> Unit = {},
    @Suppress("UNUSED_PARAMETER") onSearchClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    @Suppress("UNUSED_PARAMETER") onChatClick: () -> Unit = {},
    onTabSelected: (HomeNavTab) -> Unit = {},
    onUserProfileClick: (userId: String, displayName: String) -> Unit = { _, _ -> },
    onProfileClick: (() -> Unit)? = null,
    onOpenPostDetail: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val refreshRegistry = LocalKuyRefresh.current
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val feedStrings = strings.feed
    val commonStrings = strings.common

    var notice by rememberSaveable { mutableStateOf<String?>(null) }
    var activeCommentPostId by remember { mutableStateOf<String?>(null) }
    var activeImageViewerPostId by remember { mutableStateOf<String?>(null) }
    var activeImageViewerInitialPage by remember { mutableIntStateOf(0) }
    var postPendingReport by remember { mutableStateOf<PostUiModel?>(null) }
    var reportSubmitting by remember { mutableStateOf(false) }
    var reportError by remember { mutableStateOf<String?>(null) }
    var postPendingDelete by remember { mutableStateOf<PostUiModel?>(null) }
    var reportFeedback by remember { mutableStateOf<ReportSubmittedFeedback?>(null) }
    var posts by remember { mutableStateOf(if (isPreview) PreviewHomePosts else emptyList()) }
    var loading by remember { mutableStateOf(!isPreview) }
    var feedError by remember { mutableStateOf<String?>(null) }
    var retry by remember { mutableIntStateOf(0) }
    var imageRetry by remember { mutableIntStateOf(0) }

    val currentUser = remember(isPreview) { if (isPreview) null else currentUserOrNull() }
    var currentUserDisplayName by remember(currentUser, isPreview) {
        mutableStateOf(
            if (isPreview) "Budi Siregar" else currentUser.resolveDisplayName(""),
        )
    }
    var currentUserAvatarUrl by remember(currentUser, isPreview) {
        mutableStateOf(
            if (isPreview) null else currentUser?.photoUrl?.toString(),
        )
    }
    val effectiveUserDisplayName = currentUserDisplayName.ifBlank { strings.commonDefaultUserName }

    val lazyListState = rememberLazyListState()
    val isAtTop by remember(lazyListState) {
        derivedStateOf {
            lazyListState.firstVisibleItemIndex == 0 && lazyListState.firstVisibleItemScrollOffset == 0
        }
    }
    val canListScroll by remember(lazyListState) {
        derivedStateOf {
            isListScrollable(
                canScrollForward = lazyListState.canScrollForward,
                canScrollBackward = lazyListState.canScrollBackward,
            )
        }
    }
    val feedScrollState = rememberHomeFeedScrollState(
        isAtTop = { isAtTop },
        isScrollHideEnabled = {
            shouldEnableFeedScrollHide(
                canScrollForward = lazyListState.canScrollForward,
                canScrollBackward = lazyListState.canScrollBackward,
                isLocked = false,
            )
        },
    )

    LaunchedEffect(isAtTop) {
        if (isAtTop) {
            feedScrollState.reset()
        }
    }
    LaunchedEffect(canListScroll) {
        if (!canListScroll) {
            feedScrollState.reset()
        }
    }

    RegisterKuyRefresh {
        imageRetry++
        feedScrollState.reset()
    }

    val liveProfiles by LiveUserProfileCache.profiles.collectAsState()

    DisposableEffect(isPreview, currentUser?.uid) {
        var profileListener: ListenerRegistration? = null
        val uid = currentUser?.uid
        if (!isPreview && uid != null) {
            try {
                profileListener = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(uid)
                    .addRefreshableSnapshotListener(refreshRegistry) { doc, error ->
                        if (error == null && doc != null && doc.exists()) {
                            val resolvedName = listOf("displayName", "name", "username")
                                .firstNotNullOfOrNull { key ->
                                    doc.getString(key)?.trim()?.takeIf { it.isNotEmpty() }
                                }
                            if (resolvedName != null) {
                                currentUserDisplayName = resolvedName
                            }
                            val resolvedUsername = listOf("usernameLower", "username")
                                .firstNotNullOfOrNull { key ->
                                    doc.getString(key)?.trim()?.takeIf { it.isNotEmpty() }
                                }
                                .orEmpty()
                            val resolvedPhoto = listOf("photoUrl", "avatarUrl")
                                .firstNotNullOfOrNull { key ->
                                    doc.getString(key)?.trim()?.takeIf { it.isNotEmpty() }
                                }
                            val effectiveAvatarUrl = resolvedPhoto ?: currentUser.photoUrl?.toString()
                            currentUserAvatarUrl = effectiveAvatarUrl
                            LiveUserProfileCache.put(
                                LiveAuthorProfile(
                                    uid = uid,
                                    displayName = resolvedName ?: currentUserDisplayName,
                                    username = resolvedUsername,
                                    photoUrl = effectiveAvatarUrl.orEmpty(),
                                ),
                            )
                        }
                    }
            } catch (_: Exception) {
                // Gunakan fallback FirebaseAuth bila Firestore sementara tidak terjangkau.
            }
        }
        onDispose { profileListener?.remove() }
    }

    val postProfileUids = remember(posts) {
        buildList {
            posts.forEach { post ->
                if (post.authorId.isNotBlank()) add(post.authorId)
                post.taggedFriends.forEach { friend ->
                    if (friend.uid.isNotBlank()) add(friend.uid)
                }
            }
        }.distinct()
    }

    LaunchedEffect(isPreview, postProfileUids) {
        if (!isPreview && postProfileUids.isNotEmpty()) {
            LiveUserProfileCache.ensureLoaded(postProfileUids)
        }
    }

    DisposableEffect(isPreview, retry) {
        var listener: ListenerRegistration? = null
        if (isPreview) {
            loading = false
        } else {
            syncCurrentUserToFirestore(onError = { notice = it })
            if (posts.isEmpty()) {
                loading = true
            }
            feedError = null
            try {
                listener = FirebaseFirestore.getInstance()
                    .collection("posts")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .limit(20)
                    .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                        loading = false
                        if (error != null) {
                            feedError = error.localizedMessage
                                ?: AppStringsProvider.get(context).feed.homeFetchPostsError
                        } else {
                            posts = snapshot?.documents?.map { it.toPostUiModel() }.orEmpty()
                            feedError = null
                        }
                    }
            } catch (error: Exception) {
                loading = false
                feedError = error.localizedMessage
                    ?: AppStringsProvider.get(context).feed.homeConnectFirebaseError
            }
        }
        onDispose { listener?.remove() }
    }

    val effectiveUnreadChatCount = when {
        unreadChatCount > 0 -> unreadChatCount
        isPreview -> 0
        else -> RealtimeBadgeStore.unreadChatTotalFor(currentUser?.uid)
    }

    val statusBarTopPadding = if (isPreview) {
        0.dp
    } else {
        WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    }
    val navBarBottomPadding = if (isPreview) {
        0.dp
    } else {
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    }
    val feedTopPadding = statusBarTopPadding + KuyHomeTopBarHeight + 1.dp
    val feedBottomPadding = navBarBottomPadding + KuyBottomNavHeight + 88.dp

    val handleOwnProfileClick: () -> Unit = {
        if (onProfileClick != null) {
            onProfileClick()
        } else {
            onUserProfileClick(currentUser?.uid.orEmpty(), effectiveUserDisplayName)
        }
    }

    val handleLikePost: (PostUiModel) -> Unit = { targetPost ->
        togglePostLike(
            post = targetPost,
            onAuthRequired = {
                notice = AppStringsProvider.get(context).feed.homeSignInToLike
            },
            onError = { notice = it },
        )
    }

    val handleSharePost: (PostUiModel) -> Unit = { targetPost ->
        val shareText = buildString {
            append("${targetPost.authorDisplayName}: ${targetPost.caption}")
            val shareImageUrl = targetPost.primaryImageUrl
            if (!shareImageUrl.isNullOrBlank()) {
                append("\n$shareImageUrl")
            }
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(
            Intent.createChooser(
                shareIntent,
                AppStringsProvider.get(context).feed.sharePostChooserTitle,
            ),
        )
    }

    val activeViewerPost = activeImageViewerPostId?.let { targetId ->
        posts.firstOrNull { it.id == targetId }
            ?.let { hydratePostWithLiveProfiles(it.withLocalState(), liveProfiles) }
            ?.takeIf { it.effectiveImageUrls.isNotEmpty() }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy)
                .nestedScroll(feedScrollState.nestedScrollConnection),
        ) {
        // Lapisan dasar: Lini masa postingan gaya X (1 warna HomeNavy + pembatas horizontal tipis)
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val widthPx = with(LocalDensity.current) {
                (maxWidth - 84.dp).roundToPx().coerceAtLeast(1)
            }
            val images = rememberPreparedFeedImages(posts, widthPx, imageRetry)
            val visiblePosts = if (isPreview) {
                posts
            } else {
                posts.filter { it.primaryImageUrl == null || it.id in images.painters }
            }

            LazyColumn(
                state = lazyListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = feedTopPadding,
                    bottom = feedBottomPadding,
                ),
            ) {
                if (images.preparing) {
                    item(key = "home_preparing_images") {
                        Text(
                            text = feedStrings.homePreparingPhotos,
                            modifier = Modifier.padding(20.dp),
                            color = HomeText,
                            fontFamily = Poppins,
                            fontSize = 13.sp,
                        )
                    }
                }
                if (images.failed) {
                    item(key = "home_failed_images") {
                        Column(Modifier.padding(20.dp)) {
                            Text(
                                text = feedStrings.homePhotosLoadPartialFailed,
                                color = HomeText,
                                fontFamily = Poppins,
                                fontSize = 13.sp,
                            )
                            TextButton(onClick = { imageRetry++ }) {
                                Text(commonStrings.retry, color = HomeOrange, fontFamily = Poppins)
                            }
                        }
                    }
                }
                when {
                    loading -> item(key = "home_loading") {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = HomeOrange)
                        }
                    }
                    feedError != null -> item(key = "home_error") {
                        Column(Modifier.fillMaxWidth().padding(20.dp)) {
                            Text(
                                text = feedStrings.homeLoadPostsFailed(feedError.orEmpty()),
                                color = HomeText,
                                fontFamily = Poppins,
                            )
                            TextButton(onClick = { retry++ }) {
                                Text(commonStrings.retry, color = HomeOrange, fontFamily = Poppins)
                            }
                        }
                    }
                    posts.isEmpty() -> item(key = "home_empty") {
                        Text(
                            text = feedStrings.homeEmptyFeed,
                            modifier = Modifier.padding(20.dp),
                            color = HomeText,
                            fontFamily = Poppins,
                        )
                    }
                    else -> items(visiblePosts, key = { "post:${it.id}" }) { rawPost ->
                        val post = hydratePostWithLiveProfiles(rawPost.withLocalState(), liveProfiles)
                        val ownPost = isOwnPost(post, currentUser?.uid)
                        val alreadyReported = post.id in LocalReportedPostIds
                        HomePostCard(
                            post = post,
                            preparedImage = images.painters[post.id],
                            isLiked = currentUser?.uid != null && currentUser.uid in post.likedByIds,
                            isOwnPost = ownPost,
                            isReported = alreadyReported,
                            onLikeClick = { handleLikePost(post) },
                            onEditClick = {
                                onEditPost(
                                    EditPostTarget(
                                        postId = post.id,
                                        authorId = post.authorId,
                                        authorName = post.authorDisplayName,
                                        caption = post.caption,
                                        imageUrl = post.primaryImageUrl,
                                        category = post.category,
                                        taggedFriends = post.taggedFriends,
                                        taggedNames = post.taggedNames,
                                        imageUrls = post.effectiveImageUrls,
                                    ),
                                )
                            },
                            onCopyClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                clipboard?.setPrimaryClip(ClipData.newPlainText("Caption", post.caption))
                                Toast.makeText(
                                    context,
                                    AppStringsProvider.get(context).feed.toastCaptionCopied,
                                    Toast.LENGTH_SHORT,
                                ).show()
                            },
                            onShareClick = { handleSharePost(post) },
                            onDeleteClick = {
                                postPendingDelete = post
                            },
                            onReportClick = {
                                val currentFeed = AppStringsProvider.get(context).feed
                                when {
                                    currentUser == null -> {
                                        notice = currentFeed.reportErrorSignInRequired
                                    }
                                    alreadyReported -> {
                                        notice = currentFeed.reportErrorAlreadyReported
                                    }
                                    else -> {
                                        reportError = null
                                        postPendingReport = post
                                    }
                                }
                            },
                            onAction = { notice = it },
                            onCommentClick = { activeCommentPostId = post.id },
                            onAuthorClick = { onUserProfileClick(post.authorId, post.authorDisplayName) },
                            onTaggedFriendClick = onUserProfileClick,
                            onImageClickAt = { pageIndex ->
                                activeImageViewerPostId = post.id
                                activeImageViewerInitialPage = pageIndex
                            },
                            onPostClick = { onOpenPostDetail(post.id) },
                        )
                    }
                }
            }
        }

        // Lapisan atas: Top Bar Home bergaya X dengan auto-hide 1:1 + dark frosted glass saat melayang
        KuyHomeTopBar(
            userAvatarUrl = currentUserAvatarUrl,
            userDisplayName = effectiveUserDisplayName,
            streakCount = streakDaysCount,
            unreadNotificationCount = unreadNotificationCount,
            isScrolledOverFeed = !isAtTop,
            onProfileClick = handleOwnProfileClick,
            onStreakClick = onStreakClick,
            onNotificationClick = onNotificationClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .onSizeChanged { size ->
                    feedScrollState.updateTopBarHeightPx(size.height.toFloat())
                }
                .graphicsLayer {
                    translationY = feedScrollState.topBarTranslationYPx
                },
        )

        // FAB `+` Oranye melayang di kanan bawah, ikut turun 1:1 bersama KuyBottomNavBar
        Surface(
            onClick = onCreatePost,
            shape = CircleShape,
            color = HomeOrange,
            contentColor = Color.White,
            shadowElevation = 6.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = KuyBottomNavHeight + 16.dp)
                .graphicsLayer {
                    translationY = feedScrollState.fabTranslationYPx
                }
                .size(56.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = feedStrings.createPostFabDesc,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }
        }

        // Lapisan bawah: Bottom Navigation Bar 5 tab dengan auto-hide 1:1 + dark frosted glass saat melayang
        KuyBottomNavBar(
            selectedTab = HomeNavTab.HOME,
            onSelectTab = onTabSelected,
            unreadChatCount = effectiveUnreadChatCount,
            isScrolledOverFeed = !isAtTop,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onSizeChanged { size ->
                    feedScrollState.updateBottomBarHeightPx(size.height.toFloat())
                }
                .graphicsLayer {
                    translationY = feedScrollState.bottomBarTranslationYPx
                },
        )
    }

    postPendingDelete?.let { target ->
        val deleteRed = Color(0xFFE53935)
        AlertDialog(
            onDismissRequest = { postPendingDelete = null },
            containerColor = Color(0xFF16324F),
            titleContentColor = HomeText,
            textContentColor = HomeText,
            title = {
                Text(
                    text = feedStrings.deletePostDialogTitle,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = feedStrings.deletePostDialogMessage,
                    fontFamily = Poppins,
                    color = HomeText.copy(alpha = 0.85f),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val user = currentUser
                        postPendingDelete = null
                        if (user == null) {
                            notice = AppStringsProvider.get(context).feed.homeSignInToDelete
                            return@TextButton
                        }
                        val previousPosts = posts
                        posts = posts.filterNot { it.id == target.id }
                        deleteUserPostFromFirestore(
                            user = user,
                            documentId = target.id,
                            onError = { err ->
                                posts = previousPosts
                                notice = err
                            },
                        )
                    },
                ) {
                    Text(
                        text = commonStrings.delete,
                        color = deleteRed,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { postPendingDelete = null }) {
                    Text(commonStrings.cancel, color = HomeText.copy(alpha = 0.8f), fontFamily = Poppins)
                }
            },
        )
    }

    postPendingReport?.let { targetPost ->
        ReportPostDialog(
            authorName = targetPost.authorDisplayName,
            submitting = reportSubmitting,
            errorMessage = reportError,
            onDismiss = {
                if (!reportSubmitting) {
                    postPendingReport = null
                    reportError = null
                }
            },
            onSubmit = { reason, detail ->
                if (reportSubmitting) return@ReportPostDialog
                reportSubmitting = true
                reportError = null
                submitPostReport(
                    post = targetPost,
                    reason = reason,
                    detail = detail,
                    onSuccess = { _ ->
                        reportSubmitting = false
                        postPendingReport = null
                        reportError = null
                        reportFeedback = ReportSubmittedFeedback(
                            reportedUsername = targetPost.authorDisplayName,
                            reportCategory = reason.label,
                        )
                    },
                    onError = { err ->
                        reportSubmitting = false
                        reportError = err
                    },
                    language = AppLanguageHolder.resolve(context),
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

    notice?.let { message ->
        AlertDialog(
            onDismissRequest = { notice = null },
            title = { Text(commonStrings.information) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { notice = null }) {
                    Text(commonStrings.gotIt)
                }
            },
        )
    }

    CommentOverlay(
        visible = activeCommentPostId != null,
        postId = activeCommentPostId,
        onDismiss = { activeCommentPostId = null },
    )

    activeViewerPost?.let { viewerPost ->
        KuyFullscreenImageViewer(
            imageUrls = viewerPost.effectiveImageUrls,
            initialPage = activeImageViewerInitialPage,
            caption = viewerPost.caption,
            isLiked = currentUser?.uid != null && currentUser.uid in viewerPost.likedByIds,
            likesCount = viewerPost.likesCount.toInt(),
            commentsCount = viewerPost.commentsCount.toInt(),
            sharesCount = viewerPost.sharesCount.toInt(),
            onDismiss = {
                activeImageViewerPostId = null
                activeImageViewerInitialPage = 0
            },
            onLikeClick = { handleLikePost(viewerPost) },
            onCommentClick = {
                activeImageViewerPostId = null
                activeImageViewerInitialPage = 0
                activeCommentPostId = viewerPost.id
            },
            onShareClick = { handleSharePost(viewerPost) },
        )
    }
    }
}

@Composable
fun InProgressTabScreen(
    selectedTab: HomeNavTab,
    onTabSelected: (HomeNavTab) -> Unit = {},
    @Suppress("UNUSED_PARAMETER") onSearchClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    @Suppress("UNUSED_PARAMETER") onChatClick: () -> Unit = {},
    unreadChatCount: Int = 0,
) {
    val strings = LocalAppStrings.current
    val tabLabel = selectedTab.localizedLabel(strings)
    Scaffold(
        containerColor = HomeNavy,
        contentColor = HomeText,
        topBar = {
            KuyHomeTopBar(
                onNotificationClick = onNotificationClick,
            )
        },
        bottomBar = {
            KuyBottomNavBar(
                selectedTab = selectedTab,
                onSelectTab = onTabSelected,
                unreadChatCount = unreadChatCount,
            )
        },
    ) { insets ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = HomeBlue,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(KuyButton.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(selectedTab.iconRes),
                            contentDescription = tabLabel,
                            tint = HomeOrange,
                            modifier = Modifier.size(38.dp),
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = KuyButton,
                    ) {
                        Text(
                            text = strings.feed.inProgressBadge,
                            color = HomeText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = strings.feed.inProgressPageTitle(tabLabel),
                        style = MaterialTheme.typography.titleLarge,
                        color = HomeText,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.feed.inProgressFeatureMessage(tabLabel),
                        style = MaterialTheme.typography.bodyMedium,
                        color = HomeText.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Preview(name = "Home Screen (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun HomeScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        HomeScreen(
            streakDaysCount = 3,
            unreadNotificationCount = 2,
            unreadChatCount = 1,
        )
    }
}

/** Preview layar Home dalam Bahasa Inggris untuk verifikasi multi-bahasa. */
@Preview(name = "Home Screen (EN)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun HomeScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        HomeScreen(
            streakDaysCount = 3,
            unreadNotificationCount = 2,
            unreadChatCount = 1,
        )
    }
}
