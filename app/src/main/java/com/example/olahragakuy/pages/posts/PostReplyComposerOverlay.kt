package com.example.olahragakuy.pages.posts

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.olahragakuy.pages.profile.user.formatUsernameHandle
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.feed
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

/**
 * Wrapper siap pakai untuk membuka Reply Composer Ala X langsung dari berbagai feed
 * (`HomeScreen`, `SearchPostScreen`, `NotificationScreen`, `ProfileUser`, `OtherUserProfileScreen`).
 * Tidak memasang snapshot listener ke subkoleksi `comments` (`listenComments = false`) agar hemat read
 * Firestore; cukup mengirim komentar dengan batch write eksisting (`comment: increment(1)` + `lastCommentId`)
 * dan menutup composer otomatis setelah sukses.
 */
@Composable
fun PostQuickReplyComposerHost(
    post: PostUiModel?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    submitLabel: String = LocalAppStrings.current.feed.replyComposerSubmitLabel,
) {
    if (post == null || post.id.isBlank()) return
    key(post.id) {
        val commentsState = rememberPostCommentsState(
            postId = post.id,
            enabled = true,
            listenComments = false,
        )
        PostReplyComposerOverlay(
            state = commentsState,
            post = post,
            onClose = onDismiss,
            modifier = modifier,
            submitLabel = submitLabel,
        )
    }
}

/**
 * Reply Composer Ala X: overlay layar penuh di atas kanvas [HomeNavy]. Menarget postingan utama
 * (bila `state.replyTarget == null`) atau komentar tertentu. Modular lewat [submitLabel] agar siap
 * dipakai mode Simpan/Edit di fase mendatang.
 */
@Composable
internal fun PostReplyComposerOverlay(
    state: PostCommentsState,
    post: PostUiModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    submitLabel: String = LocalAppStrings.current.feed.replyComposerSubmitLabel,
) {
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val feed = strings.feed
    val language = LocalAppLanguage.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val closeComposer: () -> Unit = {
        keyboardController?.hide()
        focusManager.clearFocus()
        onClose()
    }
    BackHandler { closeComposer() }

    LaunchedEffect(Unit) {
        if (!isPreview) {
            runCatching { state.inputFocusRequester.requestFocus() }
        }
    }

    val target = state.replyTarget?.let { hydrateCommentWithLiveProfiles(it, state.liveProfiles) }
    val targetDisplayName = if (target != null) {
        target.authorDisplayName.ifBlank { target.name }
    } else {
        post.authorDisplayName
    }
    val targetHandle = if (target != null) {
        formatUsernameHandle(target.authorUsername, targetDisplayName)
    } else {
        formatUsernameHandle(post.authorUsername, post.authorDisplayName)
    }
    val targetPhotoUrl = (target?.authorPhotoUrl ?: post.authorPhotoUrl).ifBlank { null }
    val targetTime = if (target != null) {
        when {
            target.createdAtMillis > 0L -> formatCompactPostTime(
                timestampMillis = target.createdAtMillis,
                language = language,
            )
            target.time.isNotBlank() -> formatCompactPostTimeFromRawLabel(
                rawLabel = target.time,
                language = language,
            )
            else -> ""
        }
    } else {
        post.compactTimeLabel
    }
    val targetText = when {
        target != null -> target.text
        post.caption.isNotBlank() -> post.caption
        post.effectiveImageUrls.isNotEmpty() -> feed.replyComposerPhotoOnlyFallback
        else -> ""
    }
    val thumbnailUrl = if (target == null) {
        post.effectiveImageUrls.firstOrNull() ?: post.primaryImageUrl
    } else {
        null
    }
    val canSubmit = state.newCommentText.isNotBlank() && !state.isSending

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HomeNavy)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        // Header: tombol tutup + pill aksi
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = closeComposer) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = feed.replyComposerCloseDesc,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (canSubmit) HomeOrange else HomeOrange.copy(alpha = 0.4f))
                    .clickable(enabled = canSubmit, role = Role.Button) {
                        state.sendComment(onSuccess = closeComposer)
                    }
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (state.isSending) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = if (state.isSending) feed.replyComposerSubmittingLabel else submitLabel,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            // Blok konteks target + garis thread vertikal
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Column(
                    modifier = Modifier
                        .width(40.dp)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    KuyUserAvatar(
                        name = targetDisplayName,
                        size = 38.dp,
                        fontSize = 15.sp,
                        photoUrl = targetPhotoUrl,
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .weight(1f)
                            .background(Color.White.copy(alpha = 0.20f)),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = 12.dp),
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)) {
                                append(targetDisplayName)
                            }
                            withStyle(SpanStyle(color = Color(0xFF8FA6C0), fontSize = 13.sp)) {
                                append(" $targetHandle")
                                if (targetTime.isNotBlank()) append(" · $targetTime")
                            }
                        },
                        fontFamily = Poppins,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (targetText.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = targetText,
                            color = Color.White.copy(alpha = 0.88f),
                            fontFamily = Poppins,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (thumbnailUrl != null) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(HomeBlue),
                    ) {
                        if (!isPreview) {
                            AsyncImage(
                                model = thumbnailUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }

            // Blok input balasan user aktif
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.width(40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    KuyUserAvatar(
                        name = state.currentUserDisplayName,
                        size = 38.dp,
                        fontSize = 15.sp,
                        photoUrl = state.currentUserPhotoUrl,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = feed.formatReplyingTo(targetHandle),
                        color = HomeOrange,
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(6.dp))
                    BasicTextField(
                        value = state.newCommentText,
                        onValueChange = state.onNewCommentTextChange,
                        enabled = !state.isSending,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 96.dp)
                            .focusRequester(state.inputFocusRequester),
                        textStyle = TextStyle(
                            color = Color.White,
                            fontFamily = Poppins,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                        ),
                        cursorBrush = SolidColor(HomeOrange),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.TopStart) {
                                if (state.newCommentText.isEmpty()) {
                                    Text(
                                        text = feed.postDetailReplyTriggerPlaceholder,
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontFamily = Poppins,
                                        fontSize = 15.sp,
                                        lineHeight = 22.sp,
                                    )
                                }
                                innerTextField()
                            }
                        },
                    )
                    state.sendError?.let { errorMessage ->
                        Text(
                            text = errorMessage,
                            color = Color(0xFFFF6B6B),
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Previews (ID & EN)
// ---------------------------------------------------------------------------

private val PreviewReplyPostId = PostUiModel(
    id = "preview-reply-1",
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
    ),
    category = "Kardio",
    likesCount = 24L,
    commentsCount = 2L,
)

private val PreviewReplyPostEn = PostUiModel(
    id = "preview-reply-en-1",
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
    ),
    category = "Kardio",
    likesCount = 19L,
    commentsCount = 2L,
)

private val PreviewReplyCommentEn = CommentData(
    id = "c-en-1",
    authorId = "u-maya",
    name = "Maya Putri",
    authorDisplayName = "Maya Putri",
    authorUsername = "maya.fit",
    time = "10m",
    text = "Love the beginner-friendly pace! Count me in for tomorrow.",
    avatarText = "M",
)

@Preview(name = "Reply Composer - Balas Post Bergambar (ID)", widthDp = 393, heightDp = 852, showBackground = true)
@Composable
private fun PostReplyComposerIdPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        PostReplyComposerOverlay(
            state = previewReplyComposerState(
                replyTarget = null,
                text = "Mantap! Besok aku ikut lari bareng ya.",
                displayName = "Rina Pratiwi",
                username = "rina_sehat",
            ),
            post = PreviewReplyPostId,
            onClose = {},
        )
    }
}

@Preview(name = "Reply Composer - Reply to Comment (EN)", widthDp = 393, heightDp = 852, showBackground = true)
@Composable
private fun PostReplyComposerEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        PostReplyComposerOverlay(
            state = previewReplyComposerState(
                replyTarget = PreviewReplyCommentEn,
                text = "",
                displayName = "Sam Walker",
                username = "sam_walks",
            ),
            post = PreviewReplyPostEn,
            onClose = {},
        )
    }
}

@Composable
private fun previewReplyComposerState(
    replyTarget: CommentData?,
    text: String,
    displayName: String,
    username: String,
): PostCommentsState = PostCommentsState(
    postId = "preview",
    comments = emptyList(),
    isLoading = false,
    hasLoadError = false,
    isSending = false,
    sendError = null,
    replyTarget = replyTarget,
    newCommentText = text,
    expandedParentIds = emptyList(),
    liveProfiles = emptyMap(),
    inputFocusRequester = remember { FocusRequester() },
    onNewCommentTextChange = {},
    onSelectReplyTarget = { _, _ -> },
    onClearReplyTarget = {},
    onToggleThread = {},
    onRetry = {},
    onSendComment = {},
    onReportSendError = {},
    currentUserDisplayName = displayName,
    currentUserUsername = username,
    currentUserPhotoUrl = null,
)
