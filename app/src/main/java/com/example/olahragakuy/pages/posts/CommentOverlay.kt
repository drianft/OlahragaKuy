package com.example.olahragakuy.pages.posts

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.R
import com.example.olahragakuy.pages.profile.user.DISPLAY_NAME_MAX_LENGTH
import com.example.olahragakuy.pages.profile.user.LiveAuthorProfile
import com.example.olahragakuy.pages.profile.user.LiveUserProfileCache
import com.example.olahragakuy.pages.profile.user.formatUsernameHandle
import com.example.olahragakuy.pages.profile.user.isValidUsernameFormat
import com.example.olahragakuy.pages.profile.user.normalizeDisplayName
import com.example.olahragakuy.pages.profile.user.normalizeUsername
import com.example.olahragakuy.pages.profile.user.resolveSafeUsernameFallback
import com.example.olahragakuy.ui.components.KuyBackIconButton
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.components.LocalKuyRefresh
import com.example.olahragakuy.ui.components.addRefreshableSnapshotListener
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.i18n.feed
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

data class CommentData(
    val id: String = "",
    val authorId: String = "",
    val replyToCommentId: String? = null,
    val replyToAuthorName: String? = null,
    val name: String,
    val time: String,
    val text: String,
    val avatarColor: Color = Color(0xFF6587A4),
    val avatarText: String = "",
    val authorDisplayName: String = name,
    val authorUsername: String = resolveSafeUsernameFallback(
        rawUsername = null,
        rawDisplayName = name,
    ),
    val authorPhotoUrl: String = "",
    val createdAtMillis: Long = 0L,
)

/**
 * Menimpa identitas pengomentar dengan profil live terkini dari [profiles]
 * tanpa mengganti field yang kosong/blank.
 */
fun hydrateCommentWithLiveProfiles(
    comment: CommentData,
    profiles: Map<String, LiveAuthorProfile>,
): CommentData {
    if (profiles.isEmpty()) return comment
    val live = comment.authorId.trim().takeIf { it.isNotEmpty() }?.let { profiles[it] } ?: return comment
    val liveDisplayName = live.displayName.trim().takeIf { it.isNotEmpty() }
    val liveUsername = live.username.trim().takeIf { it.isNotEmpty() }
    val livePhotoUrl = live.photoUrl.trim().takeIf { it.isNotEmpty() }
    val resolvedName = liveDisplayName ?: comment.name
    val resolvedDisplayName = liveDisplayName ?: comment.authorDisplayName
    val resolvedAvatarText = liveDisplayName?.take(1)?.uppercase()?.ifEmpty { comment.avatarText }
        ?: comment.avatarText
    return comment.copy(
        name = resolvedName,
        authorDisplayName = resolvedDisplayName,
        authorUsername = liveUsername ?: comment.authorUsername,
        authorPhotoUrl = livePhotoUrl ?: comment.authorPhotoUrl,
        avatarText = resolvedAvatarText,
    )
}

private val AvatarColors = listOf(
    Color(0xFFFFD54F),
    Color(0xFF81C784),
    Color(0xFF80CBC4),
    Color(0xFF64B5F6),
    Color(0xFFFF8A65),
    Color(0xFFBA68C8),
)

/**
 * State terpadu untuk komentar & balasan sebuah post (`posts/{postId}/comments`),
 * dipakai bersama oleh [CommentOverlay] dan `PostDetailScreen` agar tidak ada duplikasi listener.
 */
@Stable
internal class PostCommentsState(
    val postId: String,
    val comments: List<CommentData>,
    val isLoading: Boolean,
    val hasLoadError: Boolean,
    val isSending: Boolean,
    val sendError: String?,
    val replyTarget: CommentData?,
    val newCommentText: String,
    val expandedParentIds: List<String>,
    val liveProfiles: Map<String, LiveAuthorProfile>,
    val inputFocusRequester: FocusRequester,
    val onNewCommentTextChange: (String) -> Unit,
    val onSelectReplyTarget: (CommentData, Boolean) -> Unit,
    val onClearReplyTarget: () -> Unit,
    val onToggleThread: (String) -> Unit,
    val onRetry: () -> Unit,
    val onSendComment: (onSuccess: (() -> Unit)?) -> Unit,
    val onReportSendError: (String) -> Unit,
    val currentUserDisplayName: String = "",
    val currentUserUsername: String = "",
    val currentUserPhotoUrl: String? = null,
) {
    val totalCount: Int
        get() = comments.size

    val threads: List<Pair<CommentData, List<CommentData>>> = groupCommentThreads(comments)

    val replyCounts: Map<String, Int> = threads.associate { it.first.id to it.second.size }

    val displayComments: List<Triple<CommentData, Boolean, String?>> = threads.flatMap { (root, replies) ->
        val expanded = root.id in expandedParentIds
        val visible = if (expanded) listOf(root) + replies else listOf(root)
        visible.mapIndexed { index, comment ->
            Triple(comment, index > 0, root.id.takeIf { replies.isNotEmpty() && index == visible.lastIndex })
        }
    }

    fun sendComment(onSuccess: (() -> Unit)? = null) = onSendComment(onSuccess)

    fun retry() = onRetry()

    fun selectReplyTarget(comment: CommentData, requestFocus: Boolean = true) =
        onSelectReplyTarget(comment, requestFocus)

    fun clearReplyTarget() = onClearReplyTarget()

    fun toggleThread(rootId: String) = onToggleThread(rootId)
}

/**
 * Mengelola listener real-time Firestore `posts/{postId}/comments`, hidrasi `LiveUserProfileCache`,
 * state balasan, dan aksi kirim komentar untuk dipakai oleh [CommentOverlay] maupun `PostDetailScreen`.
 */
@Composable
internal fun rememberPostCommentsState(
    postId: String,
    enabled: Boolean = true,
    previewComments: List<CommentData>? = null,
): PostCommentsState {
    val isPreview = LocalInspectionMode.current
    val refreshRegistry = LocalKuyRefresh.current
    val context = LocalContext.current
    val inputFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    var replyTarget by remember(postId) { mutableStateOf<CommentData?>(null) }
    var newCommentText by remember(postId) { mutableStateOf("") }
    var firestoreComments by remember(postId, previewComments, isPreview) {
        mutableStateOf(if (isPreview) previewComments.orEmpty() else emptyList())
    }
    var sending by remember(postId) { mutableStateOf(false) }
    var loading by remember(postId, isPreview, enabled) {
        mutableStateOf(!isPreview && enabled && postId.isNotBlank())
    }
    var hasLoadError by remember(postId) { mutableStateOf(false) }
    var sendError by remember(postId) { mutableStateOf<String?>(null) }
    var retry by remember(postId) { mutableIntStateOf(0) }
    var expandedThreads by rememberSaveable(postId) { mutableStateOf(emptyList<String>()) }

    val currentUser = remember(isPreview) { if (isPreview) null else currentUserOrNull() }
    val initialFallbackName = remember(currentUser, isPreview) {
        val defaultName = AppStringsProvider.get(AppLanguageHolder.resolve(context)).commonDefaultUserName
        currentUser.resolveDisplayName(defaultName)
    }
    var currentDisplayName by remember(initialFallbackName) { mutableStateOf(initialFallbackName) }
    var currentPhotoUrl by remember(currentUser) {
        mutableStateOf(if (isPreview) null else currentUser?.photoUrl?.toString()?.takeIf { it.isNotBlank() })
    }
    var currentUsername by remember(currentUser, initialFallbackName) {
        mutableStateOf(
            resolveSafeUsernameFallback(
                rawUsername = null,
                rawDisplayName = initialFallbackName,
                rawEmail = currentUser?.email,
            ),
        )
    }

    LaunchedEffect(isPreview, currentUser?.uid) {
        if (isPreview) return@LaunchedEffect
        val user = currentUser ?: return@LaunchedEffect
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(user.uid)
            .get()
            .addOnSuccessListener { doc ->
                if (doc == null || !doc.exists()) return@addOnSuccessListener
                val fallbackName = user.resolveDisplayName(
                    AppStringsProvider.get(context).commonDefaultUserName,
                )
                val loadedDisplay = doc.getString("displayName")
                    ?.let(::normalizeDisplayName)
                    ?.takeIf { it.isNotEmpty() }
                    ?: doc.getString("name")
                        ?.let(::normalizeDisplayName)
                        ?.takeIf { it.isNotEmpty() }
                    ?: fallbackName
                val loadedUsername = resolveSafeUsernameFallback(
                    rawUsername = doc.getString("usernameLower")?.takeIf { it.isNotBlank() }
                        ?: doc.getString("username"),
                    rawDisplayName = loadedDisplay,
                    rawEmail = user.email,
                )
                currentDisplayName = loadedDisplay
                currentUsername = loadedUsername
                val loadedPhoto = listOf("photoUrl", "avatarUrl")
                    .firstNotNullOfOrNull { key -> doc.getString(key)?.trim()?.takeIf { it.isNotEmpty() } }
                if (loadedPhoto != null) currentPhotoUrl = loadedPhoto
            }
    }

    // Listen to Firestore comments for this post (tanpa strings/language sebagai key)
    DisposableEffect(isPreview, enabled, postId, retry) {
        if (isPreview || !enabled || postId.isBlank()) {
            loading = false
            return@DisposableEffect onDispose {}
        }
        loading = true
        hasLoadError = false
        val listener = FirebaseFirestore.getInstance()
            .collection("posts")
            .document(postId)
            .collection("comments")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                loading = false
                hasLoadError = error != null
                if (snapshot != null && error == null) {
                    val activeLanguage = AppLanguageHolder.resolve(context)
                    val activeStrings = AppStringsProvider.get(activeLanguage)
                    val defaultUser = activeStrings.commonDefaultUserName
                    val list = snapshot.documents.map { doc ->
                        val rawAuthorName = doc.getString("authorName")?.trim()?.takeIf { it.isNotEmpty() }
                            ?: defaultUser
                        val authorDisplayName = doc.getString("authorDisplayName")
                            ?.let(::normalizeDisplayName)
                            ?.takeIf { it.isNotEmpty() }
                            ?: normalizeDisplayName(rawAuthorName).ifEmpty { defaultUser }
                        val authorUsername = resolveSafeUsernameFallback(
                            rawUsername = doc.getString("authorUsername"),
                            rawDisplayName = authorDisplayName,
                        )
                        // Prefer stable account identity; support older comments without authorId.
                        val avatarKey = doc.getString("authorId")?.takeIf { it.isNotBlank() }
                            ?: authorDisplayName
                        val avatarIndex = Math.floorMod(avatarKey.hashCode(), AvatarColors.size)
                        val text = doc.getString("text") ?: ""
                        val timestamp = doc.getTimestamp("createdAt")?.toDate()
                        val createdAtMillis = timestamp?.time ?: 0L
                        val timeStr = if (timestamp != null) {
                            formatCompactPostTime(timestamp.time, language = activeLanguage)
                        } else {
                            activeStrings.feed.timeJustNow
                        }

                        CommentData(
                            id = doc.id,
                            authorId = doc.getString("authorId").orEmpty(),
                            replyToCommentId = doc.getString("replyToCommentId"),
                            replyToAuthorName = doc.getString("replyToAuthorName"),
                            name = rawAuthorName,
                            time = timeStr,
                            text = text,
                            avatarColor = AvatarColors[avatarIndex],
                            avatarText = authorDisplayName.take(1).uppercase(),
                            authorDisplayName = authorDisplayName,
                            authorUsername = authorUsername,
                            authorPhotoUrl = doc.getString("authorPhotoUrl")?.trim().orEmpty(),
                            createdAtMillis = createdAtMillis,
                        )
                    }
                    firestoreComments = list
                }
            }
        onDispose { listener.remove() }
    }

    val liveProfiles by LiveUserProfileCache.profiles.collectAsState()
    val commentAuthorIds = remember(firestoreComments) {
        firestoreComments
            .mapNotNull { it.authorId.trim().takeIf { id -> id.isNotEmpty() } }
            .distinct()
    }
    LaunchedEffect(isPreview, commentAuthorIds) {
        if (!isPreview && commentAuthorIds.isNotEmpty()) {
            LiveUserProfileCache.ensureLoaded(commentAuthorIds)
        }
    }

    val threads = remember(firestoreComments) { groupCommentThreads(firestoreComments) }
    val rootByComment = remember(threads) {
        buildMap {
            threads.forEach { (root, replies) ->
                put(root.id, root.id)
                replies.forEach { put(it.id, root.id) }
            }
        }
    }

    val handleSendComment: (onSuccess: (() -> Unit)?) -> Unit = send@{ onSuccess ->
        val commentText = newCommentText.trim()
        if (isPreview || commentText.isBlank()) return@send
        val activeStrings = AppStringsProvider.get(context)
        val activeFeed = activeStrings.feed
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            sendError = activeFeed.commentSignInRequired
            return@send
        }
        if (commentText.length > 2000) {
            sendError = activeFeed.commentMaxLengthError(2000)
            return@send
        }
        if (!sending) {
            val db = FirebaseFirestore.getInstance()
            sending = true
            sendError = null
            val safeDisplayName = normalizeDisplayName(currentDisplayName)
                .ifEmpty { activeStrings.commonDefaultUserName }
                .take(DISPLAY_NAME_MAX_LENGTH)
            val safeUsername = normalizeUsername(currentUsername).takeIf(::isValidUsernameFormat)
            val commentMap = hashMapOf<String, Any>(
                "authorId" to user.uid,
                "authorName" to safeDisplayName,
                "authorDisplayName" to safeDisplayName,
                "text" to commentText,
                "createdAt" to FieldValue.serverTimestamp(),
            )
            if (safeUsername != null) {
                commentMap["authorUsername"] = safeUsername
            }
            replyTarget?.let { target ->
                commentMap["replyToCommentId"] = target.id
                commentMap["replyToAuthorId"] = target.authorId
                commentMap["replyToAuthorName"] = target.name
            }
            val postRef = db.collection("posts").document(postId)
            val commentRef = postRef.collection("comments").document()
            db.batch()
                .set(commentRef, commentMap)
                .update(
                    postRef,
                    mapOf(
                        "comment" to FieldValue.increment(1),
                        "lastCommentId" to commentRef.id,
                    ),
                )
                .commit()
                .addOnSuccessListener {
                    postRef.get().addOnSuccessListener { postSnap ->
                        val postAuthorId = postSnap.getString("authorId")?.trim().orEmpty()
                        if (postAuthorId.isNotBlank() &&
                            shouldSendOrShowSocialNotification(
                                type = NotificationType.COMMENT,
                                actorId = user.uid,
                                recipientUid = postAuthorId,
                            )
                        ) {
                            sendPostNotification(
                                db = db,
                                recipientUid = postAuthorId,
                                actorId = user.uid,
                                actorName = safeDisplayName,
                                postId = postId,
                                type = NotificationType.COMMENT,
                            )
                        }
                    }
                    newCommentText = ""
                    replyTarget = null
                    sending = false
                    onSuccess?.invoke()
                }
                .addOnFailureListener {
                    sending = false
                    sendError = AppStringsProvider.get(context).feed.commentSendFailed
                }
        }
    }

    return PostCommentsState(
        postId = postId,
        comments = firestoreComments,
        isLoading = loading,
        hasLoadError = hasLoadError,
        isSending = sending,
        sendError = sendError,
        replyTarget = replyTarget,
        newCommentText = newCommentText,
        expandedParentIds = expandedThreads,
        liveProfiles = liveProfiles,
        inputFocusRequester = inputFocus,
        onNewCommentTextChange = {
            newCommentText = it
            if (sendError != null) sendError = null
        },
        onSelectReplyTarget = { comment, requestFocus ->
            replyTarget = comment
            val rootId = rootByComment[comment.id] ?: comment.id
            expandedThreads = (expandedThreads + rootId).distinct()
            if (requestFocus) {
                runCatching { inputFocus.requestFocus() }
                keyboard?.show()
            }
        },
        onClearReplyTarget = { replyTarget = null },
        onToggleThread = { rootId ->
            expandedThreads = if (rootId in expandedThreads) {
                expandedThreads - rootId
            } else {
                expandedThreads + rootId
            }
        },
        onRetry = { retry++ },
        onSendComment = handleSendComment,
        onReportSendError = { sendError = it },
        currentUserDisplayName = currentDisplayName,
        currentUserUsername = currentUsername,
        currentUserPhotoUrl = currentPhotoUrl,
    )
}

/**
 * Merender daftar komentar & balasan (termasuk state loading, error, dan kosong) langsung ke dalam
 * `LazyColumn` induk tanpa *nested scrolling*.
 */
internal fun LazyListScope.postCommentThreadItems(
    state: PostCommentsState,
    horizontalPadding: Dp = 0.dp,
    onAuthorClick: ((userId: String, displayName: String) -> Unit)? = null,
    onReplyClick: ((CommentData) -> Unit)? = null,
) {
    when {
        state.isLoading -> item(key = "comments_loading") {
            val feed = LocalAppStrings.current.feed
            Text(
                text = feed.commentLoading,
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 13.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding, vertical = 14.dp),
            )
        }
        state.hasLoadError -> item(key = "comments_error") {
            val feed = LocalAppStrings.current.feed
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding, vertical = 8.dp),
            ) {
                TextButton(onClick = { state.retry() }) {
                    Text(feed.commentLoadErrorTapRetry, color = Color.White)
                }
            }
        }
        state.displayComments.isEmpty() -> item(key = "comments_empty") {
            val feed = LocalAppStrings.current.feed
            Text(
                text = feed.commentEmpty,
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 13.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding, vertical = 16.dp),
            )
        }
    }

    itemsIndexed(
        items = state.displayComments,
        key = { _, item -> "comment:${item.first.id}" },
    ) { _, row ->
        val context = LocalContext.current
        val feed = LocalAppStrings.current.feed
        val comment = hydrateCommentWithLiveProfiles(row.first, state.liveProfiles)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding),
        ) {
            CommentItem(
                comment = comment,
                isReply = row.second,
                postId = state.postId,
                canReply = !state.isSending,
                onReply = {
                    if (onReplyClick != null) {
                        onReplyClick(comment)
                    } else {
                        state.selectReplyTarget(comment)
                    }
                },
                onShare = {
                    val mention = comment.replyToAuthorName?.let { "@$it " }.orEmpty()
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "${comment.name}: $mention${comment.text}\n\n${feed.commentShareFooter}",
                        )
                    }
                    try {
                        context.startActivity(
                            Intent.createChooser(shareIntent, feed.commentShareChooserTitle),
                        )
                    } catch (_: ActivityNotFoundException) {
                        state.onReportSendError(feed.commentNoShareAppError)
                    }
                },
                onAuthorClick = onAuthorClick,
            )
            row.third?.let { rootId ->
                TextButton(
                    modifier = Modifier.padding(start = 48.dp),
                    onClick = { state.toggleThread(rootId) },
                ) {
                    Box(
                        Modifier
                            .width(24.dp)
                            .height(1.dp)
                            .background(Color(0xFF45484D)),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = if (rootId in state.expandedParentIds) {
                            feed.commentHideReplies
                        } else {
                            feed.commentViewReplies(state.replyCounts[rootId] ?: 0)
                        },
                        color = Color(0xFFA3A8B1),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

/**
 * Bilah input komentar + banner balasan + indikator kirim/error yang dipakai ulang oleh
 * [CommentOverlay] dan `PostDetailScreen`.
 */
@Composable
internal fun PostCommentComposerBar(
    state: PostCommentsState,
    modifier: Modifier = Modifier,
    containerColor: Color = Color(0xFF0F2236),
    shape: Shape = RectangleShape,
    showTopDivider: Boolean = false,
    applySystemBarPadding: Boolean = false,
) {
    val strings = LocalAppStrings.current
    val feed = strings.feed
    val common = strings.common

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(containerColor)
            .then(
                if (applySystemBarPadding) {
                    Modifier
                        .navigationBarsPadding()
                        .imePadding()
                } else {
                    Modifier
                },
            ),
    ) {
        if (showTopDivider) {
            HorizontalDivider(
                thickness = 0.8.dp,
                color = HomeBlue.copy(alpha = 0.65f),
            )
        }

        state.sendError?.let { errMsg ->
            Text(
                text = errMsg,
                color = Color(0xFFFFB4AB),
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp),
            )
        }

        if (state.isSending) {
            Text(
                text = feed.commentSending,
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp),
            )
        }

        state.replyTarget?.let { target ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 10.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = feed.commentReplyingTo(target.name),
                    color = Color(0xFFFFA183),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable(
                            enabled = !state.isSending,
                            onClickLabel = common.cancel,
                            onClick = { state.clearReplyTarget() },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = common.cancel,
                        tint = Color.White.copy(alpha = 0.82f),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BasicTextField(
                value = state.newCommentText,
                enabled = !state.isSending,
                onValueChange = state.onNewCommentTextChange,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(state.inputFocusRequester)
                    .heightIn(min = 44.dp)
                    .border(1.dp, HomeOrange, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                textStyle = TextStyle(color = Color.White, fontSize = 12.sp),
                cursorBrush = SolidColor(HomeOrange),
                maxLines = 4,
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (state.newCommentText.isEmpty()) {
                            Text(
                                text = feed.commentInputPlaceholder,
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 12.sp,
                            )
                        }
                        innerTextField()
                    }
                },
            )

            IconButton(
                onClick = { state.sendComment() },
                enabled = !state.isSending && state.newCommentText.isNotBlank(),
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_send),
                    contentDescription = feed.commentSendDesc,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}

@Composable
fun CommentOverlay(
    visible: Boolean,
    postId: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible || postId == null) return

    BackHandler(enabled = visible) { onDismiss() }

    val strings = LocalAppStrings.current
    val feed = strings.feed
    val common = strings.common
    val commentsState = rememberPostCommentsState(postId = postId)

    val visibilityState = remember {
        MutableTransitionState(false).apply { targetState = true }
    }

    AnimatedVisibility(
        visibleState = visibilityState,
        enter = fadeIn(tween(250)),
        exit = fadeOut(tween(200)),
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .navigationBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                modifier = Modifier.animateEnterExit(
                    enter = slideInVertically(
                        animationSpec = tween(350, easing = FastOutSlowInEasing),
                        initialOffsetY = { fullHeight -> fullHeight },
                    ) + fadeIn(tween(200)),
                    exit = slideOutVertically(
                        animationSpec = tween(280, easing = FastOutSlowInEasing),
                        targetOffsetY = { fullHeight -> fullHeight },
                    ) + fadeOut(tween(150)),
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.88f)
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF1B3B5F))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}, // Prevent clicking card from dismissing overlay
                        ),
                ) {
                    // Header Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        KuyBackIconButton(
                            onClick = onDismiss,
                            contentDescription = common.back,
                        )
                        Text(
                            text = feed.commentTitle,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        )
                    }

                    // Comment List
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        postCommentThreadItems(state = commentsState)
                    }

                    // Bottom Input Bar
                    PostCommentComposerBar(
                        state = commentsState,
                        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                    )
                }
            }
        }
    }
}

private enum class CommentLikeError { LOAD_FAILED, TOGGLE_FAILED }

@Composable
private fun CommentItem(
    comment: CommentData,
    isReply: Boolean,
    postId: String,
    canReply: Boolean,
    onReply: () -> Unit,
    onShare: () -> Unit,
    onAuthorClick: ((userId: String, displayName: String) -> Unit)? = null,
) {
    val isPreview = LocalInspectionMode.current
    val feed = LocalAppStrings.current.feed
    val userId = remember(isPreview) { if (isPreview) null else FirebaseAuth.getInstance().currentUser?.uid }
    var liked by remember(postId, comment.id, userId) { mutableStateOf(false) }
    var likeCount by remember(postId, comment.id) { mutableIntStateOf(0) }
    var likesReady by remember(postId, comment.id, userId) { mutableStateOf(false) }
    var liking by remember(postId, comment.id, userId) { mutableStateOf(false) }
    var likeError by remember(postId, comment.id) { mutableStateOf<CommentLikeError?>(null) }
    var retryLikes by remember(postId, comment.id) { mutableIntStateOf(0) }
    val refreshRegistry = LocalKuyRefresh.current
    val likesRef = remember(isPreview, postId, comment.id) {
        if (isPreview) null
        else FirebaseFirestore.getInstance().collection("posts").document(postId)
            .collection("comments").document(comment.id).collection("likes")
    }
    DisposableEffect(likesRef, userId, retryLikes) {
        if (likesRef == null) {
            return@DisposableEffect onDispose {}
        }
        likesReady = false
        likeError = null
        val listener = likesRef.addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
            if (error != null) {
                likesReady = false
                likeError = CommentLikeError.LOAD_FAILED
            } else if (snapshot != null) {
                likeCount = snapshot.size()
                liked = snapshot.documents.any { it.id == userId }
                likesReady = true
            }
        }
        onDispose { listener.remove() }
    }
    val toggleLike: () -> Unit = {
        if (likesRef != null && userId != null && likesReady && !liking) {
            liking = true
            likeError = null
            val task = if (liked) likesRef.document(userId).delete()
            else likesRef.document(userId).set(mapOf("createdAt" to FieldValue.serverTimestamp()))
            task.addOnSuccessListener { liking = false }
                .addOnFailureListener {
                    liking = false
                    likeError = CommentLikeError.TOGGLE_FAILED
                }
        }
    }
    val likeErrorMessage = when (likeError) {
        CommentLikeError.LOAD_FAILED -> feed.commentLikeLoadFailed
        CommentLikeError.TOGGLE_FAILED -> feed.commentLikeToggleFailed
        null -> null
    }
    CommentContent(
        comment = comment,
        isReply = isReply,
        liked = liked,
        likeCount = likeCount,
        likeEnabled = userId != null && likesReady && !liking,
        liking = liking,
        canReply = canReply,
        onLike = toggleLike,
        onReply = onReply,
        onShare = onShare,
        likeError = likeErrorMessage,
        onRetryLikes = { retryLikes++ },
        onAuthorClick = onAuthorClick,
    )
}

@Composable
private fun CommentContent(
    comment: CommentData,
    isReply: Boolean = false,
    liked: Boolean = false,
    likeCount: Int = 0,
    likeEnabled: Boolean = true,
    liking: Boolean = false,
    canReply: Boolean = true,
    onLike: () -> Unit = {},
    onReply: () -> Unit = {},
    onShare: () -> Unit = {},
    likeError: String? = null,
    onRetryLikes: () -> Unit = {},
    onAuthorClick: ((userId: String, displayName: String) -> Unit)? = null,
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val feed = strings.feed
    val common = strings.common
    val displayTime = remember(comment.createdAtMillis, comment.time, language) {
        when {
            comment.createdAtMillis > 0L -> formatCompactPostTime(
                timestampMillis = comment.createdAtMillis,
                language = language,
            )
            comment.time.isNotBlank() -> formatCompactPostTimeFromRawLabel(
                rawLabel = comment.time,
                language = language,
            )
            else -> ""
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = if (isReply) 48.dp else 0.dp, top = 10.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        val headerDisplayName = comment.authorDisplayName.ifBlank { comment.name }
        val headerHandle = formatUsernameHandle(comment.authorUsername, headerDisplayName)
        val canOpenAuthor = onAuthorClick != null && comment.authorId.isNotBlank()

        KuyUserAvatar(
            name = headerDisplayName.ifBlank { comment.avatarText },
            size = if (isReply) 30.dp else 38.dp,
            fontSize = if (isReply) 12.sp else 14.sp,
            photoUrl = comment.authorPhotoUrl.ifBlank { null },
            backgroundColor = comment.avatarColor,
            modifier = if (canOpenAuthor) {
                Modifier.clickable(
                    onClickLabel = feed.openProfileClickLabel(headerDisplayName),
                    onClick = { onAuthorClick.invoke(comment.authorId, headerDisplayName) },
                )
            } else {
                Modifier
            },
        )
        Column(Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = Color(0xFFF2F2F2),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                            ),
                        ) {
                            append(headerDisplayName)
                        }
                        append(" ")
                        withStyle(
                            SpanStyle(
                                color = Color(0xFFA3B4C8),
                                fontWeight = FontWeight.Normal,
                                fontSize = 11.sp,
                            ),
                        ) {
                            append(headerHandle)
                        }
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .then(
                            if (canOpenAuthor) {
                                Modifier.clickable(
                                    onClickLabel = feed.openProfileClickLabel(headerDisplayName),
                                    onClick = { onAuthorClick.invoke(comment.authorId, headerDisplayName) },
                                )
                            } else {
                                Modifier
                            },
                        ),
                )
                if (displayTime.isNotBlank()) {
                    Text(
                        text = "· $displayTime",
                        color = Color(0xFFE87A44),
                        fontSize = 11.sp,
                        maxLines = 1,
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 0.dp, topEnd = 14.dp, bottomEnd = 14.dp, bottomStart = 14.dp))
                    .background(Color(0xFF4888C8))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(
                    text = buildAnnotatedString {
                        comment.replyToAuthorName?.let {
                            withStyle(SpanStyle(color = Color(0xFFD3DEFF), fontWeight = FontWeight.SemiBold)) {
                                append("@$it ")
                            }
                        }
                        append(comment.text)
                    },
                    color = Color.White,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }
            Row {
                TextButton(
                    enabled = canReply && comment.authorId.isNotBlank(),
                    onClick = onReply,
                    contentPadding = PaddingValues(end = 12.dp),
                ) {
                    Text(
                        feed.commentReplyButton,
                        color = Color(0xFFA3A8B1),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                TextButton(onClick = onShare, contentPadding = PaddingValues(horizontal = 4.dp)) {
                    Text(common.share, color = Color(0xFFA3A8B1), fontSize = 12.sp)
                }
            }
            likeError?.let {
                TextButton(onClick = onRetryLikes) { Text(it, color = Color(0xFFFFA183), fontSize = 11.sp) }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(enabled = likeEnabled, onClick = onLike, modifier = Modifier.size(48.dp)) {
                Canvas(
                    Modifier
                        .size(20.dp)
                        .semantics {
                            contentDescription = if (liked) feed.commentUnlikeDesc else feed.commentLikeDesc
                        },
                ) {
                    val path = Path().apply {
                        moveTo(size.width * .5f, size.height * .88f)
                        cubicTo(
                            -size.width * .2f,
                            size.height * .4f,
                            size.width * .05f,
                            -size.height * .15f,
                            size.width * .5f,
                            size.height * .22f,
                        )
                        cubicTo(
                            size.width * .95f,
                            -size.height * .15f,
                            size.width * 1.2f,
                            size.height * .4f,
                            size.width * .5f,
                            size.height * .88f,
                        )
                        close()
                    }
                    drawPath(
                        path,
                        if (liked) Color(0xFFFF647C) else Color(0xFFA3A8B1),
                        style = if (liked) Fill else Stroke(width = 1.5.dp.toPx()),
                    )
                }
            }
            if (liking || likeCount > 0) {
                Text(
                    if (liking) "…" else likeCount.toString(),
                    color = Color(0xFFA3A8B1),
                    fontSize = 11.sp,
                )
            }
        }
    }
}

// Resolve reply-to-reply chains into a single visual thread without changing stored targets.
internal fun groupCommentThreads(comments: List<CommentData>): List<Pair<CommentData, List<CommentData>>> {
    val byId = comments.associateBy { it.id }
    fun rootId(comment: CommentData): String {
        var current = comment
        val visited = mutableSetOf<String>()
        while (visited.add(current.id)) {
            val parent = byId[current.replyToCommentId] ?: return current.id
            current = parent
        }
        return visited.minOrNull() ?: comment.id
    }
    return comments.groupBy { rootId(it) }.map { (rootId, members) ->
        val root = byId.getValue(rootId)
        root to members.filter { it.id != rootId }
    }
}

@Preview(
    name = "Comment Thread (ID)",
    showBackground = true,
    backgroundColor = 0xFF1B3B5F,
    widthDp = 393,
)
@Composable
private fun CommentThreadPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        val feed = LocalAppStrings.current.feed
        Column(Modifier.background(Color(0xFF1B3B5F)).padding(16.dp)) {
            CommentContent(CommentData(id = "1", authorId = "user", name = "rarokkaa", time = "2 jam lalu", text = "Semangat lari paginya guys!", avatarText = "R"))
            CommentContent(CommentData(id = "2", authorId = "user", replyToAuthorName = "rarokkaa", name = "rarokkaa", time = "Baru", text = "Besok ikut lagi yuk!", avatarText = "R"), isReply = true)
            Text("—  ${feed.commentHideReplies}", color = Color(0xFFA3A8B1), fontSize = 12.sp, modifier = Modifier.padding(start = 48.dp, top = 4.dp, bottom = 12.dp))
        }
    }
}

@Preview(
    name = "Comment Thread (EN)",
    showBackground = true,
    backgroundColor = 0xFF1B3B5F,
    widthDp = 393,
)
@Composable
private fun CommentThreadEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        val feed = LocalAppStrings.current.feed
        Column(Modifier.background(Color(0xFF1B3B5F)).padding(16.dp)) {
            CommentContent(CommentData(id = "1", authorId = "user", name = "rarokkaa", time = "2 jam lalu", text = "Keep up the morning run, everyone!", avatarText = "R"))
            CommentContent(CommentData(id = "2", authorId = "user", replyToAuthorName = "rarokkaa", name = "rarokkaa", time = "Baru", text = "Let's join again tomorrow!", avatarText = "R"), isReply = true)
            Text("—  ${feed.commentHideReplies}", color = Color(0xFFA3A8B1), fontSize = 12.sp, modifier = Modifier.padding(start = 48.dp, top = 4.dp, bottom = 12.dp))
        }
    }
}
