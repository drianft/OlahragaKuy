package com.example.olahragakuy.pages.posts

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.pages.profile.admin.ReportSubmittedDialog
import com.example.olahragakuy.pages.profile.admin.ReportSubmittedFeedback
import com.example.olahragakuy.pages.profile.user.LiveUserProfileCache
import com.example.olahragakuy.pages.profile.user.deleteUserPostFromFirestore
import com.example.olahragakuy.ui.components.HomePostCard
import com.example.olahragakuy.ui.components.KuyFullscreenImageViewer
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.components.LocalKuyRefresh
import com.example.olahragakuy.ui.components.ReportPostDialog
import com.example.olahragakuy.ui.components.addRefreshableSnapshotListener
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
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch

private val PostDetailComposerBg = Color(0xFF0E2034)
private val PostDetailDividerColor = HomeBlue.copy(alpha = 0.55f)
private val PostDetailDialogSurface = Color(0xFF16324F)

/**
 * Layar Detail Postingan Tunggal (`post_detail/{postId}`).
 * Mengamati 1 dokumen `posts/{postId}` secara real-time, merender `HomePostCard` penuh
 * bersama komentar inline + composer dari `CommentOverlay.kt` di dalam 1 `LazyColumn` tunggal,
 * serta terhubung dengan [KuyFullscreenImageViewer].
 */
@Composable
fun PostDetailScreen(
    postId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onUserProfileClick: (userId: String, displayName: String) -> Unit = { _, _ -> },
    onEditPost: ((EditPostTarget) -> Unit)? = null,
    previewPost: PostUiModel? = null,
    previewComments: List<CommentData>? = null,
    previewNotFound: Boolean = false,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val refreshRegistry = LocalKuyRefresh.current
    val coroutineScope = rememberCoroutineScope()
    val strings = LocalAppStrings.current
    val feedStrings = strings.feed
    val commonStrings = strings.common

    val cleanPostId = postId.trim()
    val currentUser = remember(isPreview) { if (isPreview) null else currentUserOrNull() }
    val liveProfiles by LiveUserProfileCache.profiles.collectAsState()

    var rawPost by remember(cleanPostId, isPreview, previewPost, previewNotFound) {
        mutableStateOf(if (isPreview && !previewNotFound) previewPost else null)
    }
    var isLoading by remember(cleanPostId, isPreview, previewNotFound) {
        mutableStateOf(!isPreview && cleanPostId.isNotEmpty())
    }
    var loadError by remember(cleanPostId) { mutableStateOf<String?>(null) }
    var isNotFound by remember(cleanPostId, isPreview, previewNotFound) {
        mutableStateOf(if (isPreview) previewNotFound else cleanPostId.isEmpty())
    }
    var retry by remember(cleanPostId) { mutableIntStateOf(0) }

    var isImageViewerOpen by remember(cleanPostId) { mutableStateOf(false) }
    var activeImageViewerInitialPage by remember(cleanPostId) { mutableIntStateOf(0) }
    var isReplyComposerOpen by remember(cleanPostId) { mutableStateOf(false) }
    var notice by rememberSaveable(cleanPostId) { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember(cleanPostId) { mutableStateOf(false) }
    var showReportDialog by remember(cleanPostId) { mutableStateOf(false) }
    var reportSubmitting by remember(cleanPostId) { mutableStateOf(false) }
    var reportError by remember(cleanPostId) { mutableStateOf<String?>(null) }
    var reportFeedback by remember(cleanPostId) { mutableStateOf<ReportSubmittedFeedback?>(null) }

    // Observasi real-time 1 dokumen `posts/{postId}` (0 composite index baru)
    DisposableEffect(isPreview, cleanPostId, retry) {
        if (isPreview) {
            isLoading = false
            return@DisposableEffect onDispose {}
        }
        if (cleanPostId.isEmpty()) {
            isLoading = false
            isNotFound = true
            return@DisposableEffect onDispose {}
        }

        var listener: ListenerRegistration? = null
        if (rawPost == null) {
            isLoading = true
        }
        loadError = null
        try {
            listener = FirebaseFirestore.getInstance()
                .collection("posts")
                .document(cleanPostId)
                .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                    isLoading = false
                    if (error != null) {
                        loadError = error.localizedMessage
                            ?: AppStringsProvider.get(context).feed.postDetailLoadError
                    } else if (snapshot == null || !snapshot.exists()) {
                        rawPost = null
                        loadError = null
                        isNotFound = true
                        isImageViewerOpen = false
                        activeImageViewerInitialPage = 0
                    } else {
                        rawPost = snapshot.toPostUiModel()
                        loadError = null
                        isNotFound = false
                    }
                }
        } catch (e: Exception) {
            isLoading = false
            loadError = e.localizedMessage
                ?: AppStringsProvider.get(context).feed.postDetailLoadError
        }
        onDispose { listener?.remove() }
    }

    // Hydrate profil pembuat asli & teman yang ditandai
    val profileUidsToLoad = remember(rawPost) {
        val post = rawPost ?: return@remember emptyList()
        buildList {
            if (post.authorId.isNotBlank()) add(post.authorId)
            post.taggedFriends.forEach { friend ->
                if (friend.uid.isNotBlank()) add(friend.uid)
            }
        }.distinct()
    }
    LaunchedEffect(isPreview, profileUidsToLoad) {
        if (!isPreview && profileUidsToLoad.isNotEmpty()) {
            LiveUserProfileCache.ensureLoaded(profileUidsToLoad)
        }
    }

    val commentsState = rememberPostCommentsState(
        postId = cleanPostId,
        enabled = !isNotFound && cleanPostId.isNotEmpty(),
        previewComments = previewComments,
    )

    val hydratedPost = rawPost?.let { post ->
        val hydrated = hydratePostWithLiveProfiles(post.withLocalState(), liveProfiles)
        val syncedCommentsCount = if (!commentsState.isLoading && !commentsState.hasLoadError) {
            commentsState.totalCount.toLong()
        } else {
            hydrated.commentsCount
        }
        hydrated.copy(commentsCount = syncedCommentsCount)
    }

    val listState = rememberLazyListState()

    val handleLikePost: (PostUiModel) -> Unit = { targetPost ->
        togglePostLike(
            post = targetPost,
            onAuthRequired = {
                notice = AppStringsProvider.get(context).feed.homeSignInToLike
            },
            onError = { notice = it },
        )
    }

    val handleSharePost: (PostUiModel) -> Unit = {
        if (!isPreview) {
            showSharePostInDevelopmentFeedback(context)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(HomeNavy),
    ) {
        Scaffold(
            containerColor = HomeNavy,
            contentColor = HomeText,
            topBar = {
                KuySubScreenTopBar(
                    title = feedStrings.postDetailTitle,
                    onBackClick = onBack,
                    showDivider = true,
                    applyStatusBarsPadding = !isPreview,
                )
            },
            bottomBar = {
                if (hydratedPost != null && !isNotFound) {
                    PostReplyTriggerBar(
                        avatarName = commentsState.currentUserDisplayName,
                        avatarPhotoUrl = commentsState.currentUserPhotoUrl,
                        placeholder = feedStrings.postDetailReplyTriggerPlaceholder,
                        applySystemBarPadding = !isPreview,
                        onClick = {
                            commentsState.clearReplyTarget()
                            isReplyComposerOpen = true
                        },
                    )
                }
            },
        ) { innerPadding ->
            when {
                isLoading && hydratedPost == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = HomeOrange)
                    }
                }
                loadError != null && hydratedPost == null -> {
                    PostDetailErrorState(
                        message = feedStrings.postDetailLoadError,
                        retryLabel = commonStrings.retry,
                        onRetry = { retry++ },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    )
                }
                isNotFound || hydratedPost == null -> {
                    PostDetailNotFoundState(
                        title = feedStrings.postDetailNotFoundTitle,
                        subtitle = feedStrings.postDetailNotFoundSubtitle,
                        backLabel = feedStrings.postDetailBackButton,
                        onBack = onBack,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    )
                }
                else -> {
                    val ownPost = isOwnPost(hydratedPost, currentUser?.uid)
                    val alreadyReported = hydratedPost.id in LocalReportedPostIds
                    val commentsCountInt = hydratedPost.commentsCount.toInt().coerceAtLeast(0)

                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentPadding = PaddingValues(bottom = 16.dp),
                    ) {
                        item(key = "post_detail_card") {
                            HomePostCard(
                                post = hydratedPost,
                                isLiked = currentUser?.uid != null && currentUser.uid in hydratedPost.likedByIds,
                                isOwnPost = ownPost,
                                isReported = alreadyReported,
                                onLikeClick = { handleLikePost(hydratedPost) },
                                onCommentClick = {
                                    commentsState.clearReplyTarget()
                                    isReplyComposerOpen = true
                                },
                                onShareClick = { handleSharePost(hydratedPost) },
                                onCopyClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    clipboard?.setPrimaryClip(ClipData.newPlainText("Caption", hydratedPost.caption))
                                    Toast.makeText(
                                        context,
                                        AppStringsProvider.get(context).feed.toastCaptionCopied,
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                },
                                onEditClick = onEditPost?.let { editCallback ->
                                    {
                                        editCallback(
                                            EditPostTarget(
                                                postId = hydratedPost.id,
                                                authorId = hydratedPost.authorId,
                                                authorName = hydratedPost.authorDisplayName,
                                                caption = hydratedPost.caption,
                                                imageUrl = hydratedPost.primaryImageUrl,
                                                category = hydratedPost.category,
                                                taggedFriends = hydratedPost.taggedFriends,
                                                taggedNames = hydratedPost.taggedNames,
                                                imageUrls = hydratedPost.effectiveImageUrls,
                                            ),
                                        )
                                    }
                                },
                                onDeleteClick = { showDeleteDialog = true },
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
                                            showReportDialog = true
                                        }
                                    }
                                },
                                onAction = { notice = it },
                                onAuthorClick = {
                                    onUserProfileClick(hydratedPost.authorId, hydratedPost.authorDisplayName)
                                },
                                onTaggedFriendClick = onUserProfileClick,
                                onPostClick = null,
                                maxCaptionLines = Int.MAX_VALUE,
                                onImageClickAt = { pageIndex ->
                                    activeImageViewerInitialPage = pageIndex.coerceAtLeast(0)
                                    isImageViewerOpen = true
                                },
                            )
                        }

                        item(key = "post_detail_comments_header") {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = if (commentsCountInt > 0) {
                                        feedStrings.postDetailCommentsCount(commentsCountInt)
                                    } else {
                                        feedStrings.postDetailCommentsHeader
                                    },
                                    color = Color.White,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                )
                                HorizontalDivider(
                                    thickness = 0.8.dp,
                                    color = PostDetailDividerColor,
                                )
                            }
                        }

                        postCommentThreadItems(
                            state = commentsState,
                            horizontalPadding = 16.dp,
                            onAuthorClick = onUserProfileClick,
                            onReplyClick = { comment ->
                                commentsState.selectReplyTarget(comment, requestFocus = false)
                                isReplyComposerOpen = true
                            },
                        )
                    }
                }
            }
        }

        // Reply Composer Ala X di atas seluruh konten (di luar Scaffold)
        if (isReplyComposerOpen && hydratedPost != null && !isNotFound) {
            PostReplyComposerOverlay(
                state = commentsState,
                post = hydratedPost,
                onClose = {
                    isReplyComposerOpen = false
                    commentsState.clearReplyTarget()
                },
            )
        }

        // Dialog konfirmasi hapus postingan (khusus pemilik)
        if (showDeleteDialog && hydratedPost != null) {
            val deleteRed = Color(0xFFE53935)
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                containerColor = PostDetailDialogSurface,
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
                            showDeleteDialog = false
                            if (user == null) {
                                notice = AppStringsProvider.get(context).feed.homeSignInToDelete
                                return@TextButton
                            }
                            deleteUserPostFromFirestore(
                                user = user,
                                documentId = hydratedPost.id,
                                onSuccess = {
                                    Toast.makeText(
                                        context,
                                        AppStringsProvider.get(context).feed.postDetailDeletedMessage,
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                    onBack()
                                },
                                onError = { err -> notice = err },
                                language = AppLanguageHolder.resolve(context),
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
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text(commonStrings.cancel, color = HomeText.copy(alpha = 0.8f), fontFamily = Poppins)
                    }
                },
            )
        }

        // Dialog laporkan postingan (khusus bukan pemilik)
        if (showReportDialog && hydratedPost != null) {
            ReportPostDialog(
                authorName = hydratedPost.authorDisplayName,
                submitting = reportSubmitting,
                errorMessage = reportError,
                onDismiss = {
                    if (!reportSubmitting) {
                        showReportDialog = false
                        reportError = null
                    }
                },
                onSubmit = { reason, detail ->
                    if (reportSubmitting) return@ReportPostDialog
                    reportSubmitting = true
                    reportError = null
                    submitPostReport(
                        post = hydratedPost,
                        reason = reason,
                        detail = detail,
                        onSuccess = {
                            reportSubmitting = false
                            showReportDialog = false
                            reportError = null
                            reportFeedback = ReportSubmittedFeedback(
                                reportedUsername = hydratedPost.authorDisplayName,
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

        // Overlay penampil gambar layar penuh di root Box (di luar Scaffold)
        val viewerImages = hydratedPost?.effectiveImageUrls.orEmpty()
        if (isImageViewerOpen && hydratedPost != null && viewerImages.isNotEmpty()) {
            KuyFullscreenImageViewer(
                imageUrls = viewerImages,
                initialPage = activeImageViewerInitialPage,
                caption = hydratedPost.caption,
                isLiked = currentUser?.uid != null && currentUser.uid in hydratedPost.likedByIds,
                likesCount = hydratedPost.likesCount.toInt(),
                commentsCount = hydratedPost.commentsCount.toInt(),
                sharesCount = hydratedPost.sharesCount.toInt(),
                onDismiss = {
                    isImageViewerOpen = false
                    activeImageViewerInitialPage = 0
                },
                onLikeClick = { handleLikePost(hydratedPost) },
                onCommentClick = {
                    isImageViewerOpen = false
                    activeImageViewerInitialPage = 0
                    coroutineScope.launch {
                        listState.animateScrollToItem(1)
                    }
                },
                onShareClick = { handleSharePost(hydratedPost) },
            )
        }
    }
}

@Composable
private fun PostDetailErrorState(
    message: String,
    retryLabel: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = message,
            color = HomeText.copy(alpha = 0.85f),
            fontFamily = Poppins,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onRetry,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = HomeOrange,
                contentColor = Color.White,
            ),
        ) {
            Text(
                text = retryLabel,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun PostDetailNotFoundState(
    title: String,
    subtitle: String,
    backLabel: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(HomeBlue.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Article,
                contentDescription = null,
                tint = HomeText.copy(alpha = 0.72f),
                modifier = Modifier.size(30.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            color = HomeText.copy(alpha = 0.72f),
            fontFamily = Poppins,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onBack,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = HomeOrange,
                contentColor = Color.White,
            ),
        ) {
            Text(
                text = backLabel,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Previews (ID, EN, Not Found)
// ---------------------------------------------------------------------------

private val PreviewDetailPostId = PostUiModel(
    id = "preview-detail-1",
    authorId = "u-budi",
    authorName = "Budi Siregar",
    authorDisplayName = "Budi Siregar",
    authorUsername = "budi_lari",
    time = "15 menit lalu",
    compactTimeLabel = "15m",
    caption = "Lari santai 5K pagi ini bareng komunitas pemula! Yang penting konsisten tanpa tekanan kecepatan.",
    imageUrl = "https://example.com/morning-run-1.jpg",
    imageUrls = listOf(
        "https://example.com/morning-run-1.jpg",
        "https://example.com/morning-run-2.jpg",
        "https://example.com/morning-run-3.jpg",
    ),
    category = "Kardio",
    taggedNames = listOf("Siti Rahma"),
    likesCount = 24L,
    commentsCount = 2L,
    sharesCount = 3L,
)

private val PreviewDetailCommentsId = listOf(
    CommentData(
        id = "c-1",
        authorId = "u-siti",
        name = "Siti Rahma",
        authorDisplayName = "Siti Rahma",
        authorUsername = "siti.sehat",
        time = "10m",
        text = "Keren banget konsistensinya! Besok ikut lari santai lagi ya.",
        avatarText = "S",
    ),
    CommentData(
        id = "c-2",
        authorId = "u-budi",
        replyToCommentId = "c-1",
        replyToAuthorName = "Siti Rahma",
        name = "Budi Siregar",
        authorDisplayName = "Budi Siregar",
        authorUsername = "budi_lari",
        time = "5m",
        text = "Siap, yuk kita kumpul jam 6 pagi!",
        avatarText = "B",
    ),
)

private val PreviewDetailPostEn = PostUiModel(
    id = "preview-detail-en-1",
    authorId = "u-alex",
    authorName = "Alex Runner",
    authorDisplayName = "Alex Runner",
    authorUsername = "alexrunner",
    time = "15m",
    compactTimeLabel = "15m",
    caption = "Easy 5K morning jog with beginner runners today! Consistency over speed every single time.",
    imageUrl = "https://example.com/morning-run-1.jpg",
    imageUrls = listOf(
        "https://example.com/morning-run-1.jpg",
        "https://example.com/morning-run-2.jpg",
        "https://example.com/morning-run-3.jpg",
    ),
    category = "Kardio",
    taggedNames = listOf("Maya"),
    likesCount = 19L,
    commentsCount = 2L,
    sharesCount = 2L,
)

private val PreviewDetailCommentsEn = listOf(
    CommentData(
        id = "c-en-1",
        authorId = "u-maya",
        name = "Maya Putri",
        authorDisplayName = "Maya Putri",
        authorUsername = "maya.fit",
        time = "10m",
        text = "Love the beginner-friendly pace! Count me in for tomorrow.",
        avatarText = "M",
    ),
    CommentData(
        id = "c-en-2",
        authorId = "u-alex",
        replyToCommentId = "c-en-1",
        replyToAuthorName = "Maya Putri",
        name = "Alex Runner",
        authorDisplayName = "Alex Runner",
        authorUsername = "alexrunner",
        time = "4m",
        text = "Awesome, see you at 6 AM!",
        avatarText = "A",
    ),
)

@Preview(name = "Post Detail (ID)", widthDp = 393, heightDp = 852, showBackground = true)
@Composable
private fun PostDetailScreenIdPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        PostDetailScreen(
            postId = PreviewDetailPostId.id,
            onBack = {},
            previewPost = PreviewDetailPostId,
            previewComments = PreviewDetailCommentsId,
        )
    }
}

@Preview(name = "Post Detail (EN)", widthDp = 393, heightDp = 852, showBackground = true)
@Composable
private fun PostDetailScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        PostDetailScreen(
            postId = PreviewDetailPostEn.id,
            onBack = {},
            previewPost = PreviewDetailPostEn,
            previewComments = PreviewDetailCommentsEn,
        )
    }
}

@Preview(name = "Post Detail Not Found (ID)", widthDp = 393, heightDp = 852, showBackground = true)
@Composable
private fun PostDetailNotFoundPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        PostDetailScreen(
            postId = "deleted-post",
            onBack = {},
            previewNotFound = true,
        )
    }
}

/**
 * Bar pemicu balasan tipis di bawah layar detail. Mengetuknya membuka Reply Composer Ala X;
 * pengetikan terjadi di overlay sehingga bar ini tidak memakai `imePadding()`.
 */
@Composable
private fun PostReplyTriggerBar(
    avatarName: String,
    avatarPhotoUrl: String?,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    applySystemBarPadding: Boolean = true,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(HomeNavy)
            .then(if (applySystemBarPadding) Modifier.navigationBarsPadding() else Modifier),
    ) {
        HorizontalDivider(thickness = 0.8.dp, color = PostDetailDividerColor)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KuyUserAvatar(
                name = avatarName,
                size = 30.dp,
                fontSize = 13.sp,
                photoUrl = avatarPhotoUrl,
            )
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(PostDetailComposerBg)
                    .clickable(role = Role.Button, onClick = onClick)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = placeholder,
                    color = Color.White.copy(alpha = 0.6f),
                    fontFamily = Poppins,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
