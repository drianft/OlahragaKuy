package com.example.olahragakuy.pages.profile.user

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.olahragakuy.R
import com.example.olahragakuy.pages.posts.FEED_CAPTION_MAX_LINES
import com.example.olahragakuy.pages.posts.FollowingFriend
import com.example.olahragakuy.pages.posts.LocalLikedByIds
import com.example.olahragakuy.pages.posts.currentUserOrNull
import com.example.olahragakuy.pages.posts.formatCompactPostTimeFromRawLabel
import com.example.olahragakuy.pages.posts.formatPostTopicHashtags
import com.example.olahragakuy.pages.posts.formatTaggedFriendsSummary
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.components.PostMetaTagsSection
import com.example.olahragakuy.ui.components.PostTaggedFriendsBottomSheet
import com.example.olahragakuy.ui.components.resolvePostCaptionTypography
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.i18n.feed
import com.example.olahragakuy.ui.i18n.profile
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme

private val FeedMenuBg = Color(0xFF16324F)
private val FeedMetaMutedColor = Color(0xFF8EA4BD)
private val FeedDividerColor = HomeBlue.copy(alpha = 0.7f)
private val FeedAvatarPalette = listOf(
    Color(0xFF5B7CFA),
    Color(0xFF4FC3A1),
    Color(0xFFF2B84B),
    Color(0xFF7FA7E8),
)

private data class LivePostInteraction(
    val isLiked: Boolean,
    val likesCount: Int,
    val commentsCount: Int,
    val sharesCount: Int,
)

@Composable
private fun rememberLivePostInteraction(
    post: UserPost,
    currentUserId: String?,
    localFallbackLiked: Boolean?,
): LivePostInteraction {
    val isPreview = LocalInspectionMode.current
    val effectiveUid = remember(currentUserId, isPreview) {
        currentUserId?.trim()?.takeIf { it.isNotEmpty() }
            ?: if (isPreview) null else currentUserOrNull()?.uid
    }
    val mergedLikedIds = if (isPreview) {
        post.likedByIds
    } else {
        LocalLikedByIds[post.documentId] ?: post.likedByIds
    }
    val deltaLikes = mergedLikedIds.size - post.likedByIds.size
    val syncedLikesCount = (post.likesCount + deltaLikes)
        .coerceAtLeast(mergedLikedIds.size)
        .coerceAtLeast(0)
    val syncedLiked = if (effectiveUid != null) {
        mergedLikedIds.contains(effectiveUid)
    } else {
        false
    }
    return if (localFallbackLiked != null) {
        val fallbackDelta = when {
            localFallbackLiked && !syncedLiked -> 1
            !localFallbackLiked && syncedLiked -> -1
            else -> 0
        }
        LivePostInteraction(
            isLiked = localFallbackLiked,
            likesCount = (syncedLikesCount + fallbackDelta).coerceAtLeast(0),
            commentsCount = post.commentsCount.coerceAtLeast(0),
            sharesCount = post.sharesCount.coerceAtLeast(0),
        )
    } else {
        LivePostInteraction(
            isLiked = syncedLiked,
            likesCount = syncedLikesCount,
            commentsCount = post.commentsCount.coerceAtLeast(0),
            sharesCount = post.sharesCount.coerceAtLeast(0),
        )
    }
}

private fun launchProfilePostShareIntent(
    context: Context,
    authorDisplayName: String,
    authorHandle: String,
    post: UserPost,
) {
    val shareText = buildString {
        append("$authorDisplayName ($authorHandle): ${post.caption}")
        if (!post.imageUrl.isNullOrBlank()) {
            append("\n${post.imageUrl}")
        }
    }
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(
        Intent.createChooser(
            shareIntent,
            AppStringsProvider.get(context).profile.sharePostChooserTitle,
        ),
    )
}

/** Menyingkat label waktu postingan profil ke gaya ringkas ala X (mendukung epoch millis & format tanggal mentah). */
internal fun toCompactProfilePostTime(
    rawTime: String,
    createdAtMillis: Long = 0L,
    compactTimeLabel: String = "",
    nowMillis: Long = System.currentTimeMillis(),
    language: AppLanguage = AppLanguage.ID,
): String {
    val explicitCompact = compactTimeLabel.trim()
    if (explicitCompact.isNotEmpty()) {
        return formatCompactPostTimeFromRawLabel(
            rawLabel = explicitCompact,
            createdAtMillis = 0L,
            nowMillis = nowMillis,
            language = language,
        )
    }
    return formatCompactPostTimeFromRawLabel(
        rawLabel = rawTime,
        createdAtMillis = createdAtMillis,
        nowMillis = nowMillis,
        language = language,
    )
}

@Composable
internal fun ProfileFeedContent(
    username: String,
    posts: List<UserPost>,
    onPostClick: (UserPost) -> Unit,
    modifier: Modifier = Modifier,
    displayName: String = username,
    photoUrl: String? = null,
    onDeletePost: ((UserPost) -> Unit)? = null,
    onEditPost: ((UserPost, String) -> Unit)? = null,
    onOpenEditPost: ((UserPost) -> Unit)? = null,
    onReportPost: ((UserPost) -> Unit)? = null,
    onCommentPost: ((UserPost) -> Unit)? = null,
    onLikePost: ((UserPost) -> Unit)? = null,
    onSharePost: ((UserPost) -> Unit)? = null,
    onTaggedFriendClick: ((userId: String, displayName: String) -> Unit)? = null,
    emptyMessage: String = LocalAppStrings.current.profile.emptyPostsMessage,
    listState: LazyListState = rememberLazyListState(),
    currentUserId: String? = null,
    onImageClick: ((UserPost) -> Unit)? = null,
    onAuthorClick: ((userId: String, displayName: String) -> Unit)? = null,
    header: @Composable () -> Unit = {},
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val profileStrings = strings.profile
    val commonStrings = strings.common
    var postPendingDelete by remember { mutableStateOf<UserPost?>(null) }
    var postPendingEdit by remember { mutableStateOf<UserPost?>(null) }
    var editCaptionInput by remember { mutableStateOf("") }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    val resolvedDisplayName = remember(displayName, username, profileStrings.defaultUserName) {
        normalizeDisplayName(displayName)
            .ifEmpty { normalizeDisplayName(username).ifEmpty { profileStrings.defaultUserName } }
    }
    val resolvedHandle = remember(username, resolvedDisplayName) {
        formatUsernameHandle(
            rawUsername = username.takeIf { it.isNotBlank() },
            fallbackDisplayName = resolvedDisplayName,
        )
    }

    LazyColumn(
        state = listState,
        modifier = modifier.background(HomeNavy),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item { header() }
        if (posts.isEmpty()) {
            item {
                HorizontalDivider(thickness = 0.8.dp, color = FeedDividerColor)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = emptyMessage,
                        color = HomeText.copy(alpha = 0.6f),
                        fontFamily = Poppins,
                        fontSize = 15.sp,
                    )
                }
            }
        } else {
            item {
                HorizontalDivider(thickness = 0.8.dp, color = FeedDividerColor)
            }
            items(posts, key = { it.documentId }) { post ->
                val sharePost: () -> Unit = {
                    if (onSharePost != null) {
                        onSharePost(post)
                    } else {
                        launchProfilePostShareIntent(
                            context = context,
                            authorDisplayName = resolvedDisplayName,
                            authorHandle = resolvedHandle,
                            post = post,
                        )
                    }
                }

                ProfilePostXItem(
                    displayName = resolvedDisplayName,
                    handleText = resolvedHandle,
                    photoUrl = photoUrl,
                    post = post,
                    currentUserId = currentUserId,
                    onClick = { onPostClick(post) },
                    onAuthorClick = if (onAuthorClick != null && post.authorId.isNotBlank()) {
                        { onAuthorClick(post.authorId, resolvedDisplayName) }
                    } else {
                        null
                    },
                    onImageClick = onImageClick?.let { callback -> { callback(post) } },
                    canEdit = onOpenEditPost != null || onEditPost != null,
                    canDelete = onDeletePost != null,
                    onEditClick = {
                        if (onOpenEditPost != null) {
                            onOpenEditPost(post)
                        } else {
                            editCaptionInput = post.caption
                            postPendingEdit = post
                        }
                    },
                    onCopyClick = {
                        val activeProfileStrings = AppStringsProvider.get(context).profile
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(
                            ClipData.newPlainText(activeProfileStrings.captionLabel, post.caption),
                        )
                        Toast.makeText(
                            context,
                            activeProfileStrings.captionCopiedToast,
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                    onShareClick = sharePost,
                    onCommentClick = { (onCommentPost ?: onPostClick)(post) },
                    onLikeClick = onLikePost?.let { callback -> { callback(post) } },
                    onDeleteClick = { postPendingDelete = post },
                    onReportClick = {
                        if (onReportPost != null) {
                            onReportPost(post)
                        } else {
                            infoMessage = AppStringsProvider.get(context).profile.reportRecordedFallback
                        }
                    },
                    onTaggedFriendClick = onTaggedFriendClick,
                )
            }
        }
    }

    postPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { postPendingDelete = null },
            title = { Text(profileStrings.deletePostDialogTitle) },
            text = { Text(profileStrings.deletePostDialogMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        postPendingDelete = null
                        onDeletePost?.invoke(target)
                    },
                ) {
                    Text(commonStrings.delete, color = RedLogout, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { postPendingDelete = null }) {
                    Text(commonStrings.cancel)
                }
            },
        )
    }

    postPendingEdit?.let { target ->
        AlertDialog(
            onDismissRequest = { postPendingEdit = null },
            title = { Text(profileStrings.menuEditCaption) },
            text = {
                OutlinedTextField(
                    value = editCaptionInput,
                    onValueChange = { editCaptionInput = it },
                    label = { Text(profileStrings.captionLabel) },
                    singleLine = false,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    enabled = editCaptionInput.trim().isNotEmpty(),
                    onClick = {
                        val updated = editCaptionInput.trim()
                        postPendingEdit = null
                        onEditPost?.invoke(target, updated)
                    },
                ) {
                    Text(commonStrings.save, color = OrangeBright, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { postPendingEdit = null }) {
                    Text(commonStrings.cancel)
                }
            },
        )
    }

    infoMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { infoMessage = null },
            title = { Text(commonStrings.information) },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { infoMessage = null }) {
                    Text(commonStrings.gotIt)
                }
            },
        )
    }
}

/**
 * Tab 3 (`Tag` — Opsi A): Feed list ringkas ala X untuk postingan yang menandai pengguna.
 * Menampilkan pembuat asli postingan (bukan pemilik halaman profil) baik untuk post teks maupun foto,
 * serta membuka detail postingan saat kartu ditekan.
 */
@Composable
fun ProfileTaggedFeedContent(
    posts: List<UserPost>,
    onPostClick: (UserPost) -> Unit,
    modifier: Modifier = Modifier,
    onAuthorClick: ((userId: String, displayName: String) -> Unit)? = null,
    onTaggedFriendClick: ((userId: String, displayName: String) -> Unit)? = null,
    onLikePost: ((UserPost) -> Unit)? = null,
    onCommentPost: ((UserPost) -> Unit)? = null,
    onSharePost: ((UserPost) -> Unit)? = null,
    currentUserId: String? = null,
    emptyMessage: String = LocalAppStrings.current.profile.emptyTaggedPostsMessage,
    listState: LazyListState = rememberLazyListState(),
    header: @Composable () -> Unit = {},
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val profileStrings = LocalAppStrings.current.profile
    val liveProfiles by LiveUserProfileCache.profiles.collectAsState()
    LaunchedEffect(posts, isPreview) {
        if (!isPreview) {
            val uids = buildList {
                posts.forEach { post ->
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

    LazyColumn(
        state = listState,
        modifier = modifier.background(HomeNavy),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item { header() }
        if (posts.isEmpty()) {
            item {
                HorizontalDivider(thickness = 0.8.dp, color = FeedDividerColor)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = emptyMessage,
                        color = HomeText.copy(alpha = 0.6f),
                        fontFamily = Poppins,
                        fontSize = 15.sp,
                    )
                }
            }
        } else {
            item {
                HorizontalDivider(thickness = 0.8.dp, color = FeedDividerColor)
            }
            items(posts, key = { it.documentId }) { rawPost ->
                val hydratedPost = if (liveProfiles.isEmpty()) {
                    rawPost
                } else {
                    hydrateUserPostWithLiveProfiles(rawPost, liveProfiles)
                }
                val resolvedAuthorName = normalizeDisplayName(hydratedPost.authorDisplayName)
                    .ifEmpty {
                        normalizeDisplayName(hydratedPost.authorUsername)
                            .ifEmpty { profileStrings.defaultUserName }
                    }
                val resolvedAuthorHandle = formatUsernameHandle(
                    rawUsername = hydratedPost.authorUsername.takeIf { it.isNotBlank() },
                    fallbackDisplayName = resolvedAuthorName,
                )
                val resolvedAuthorPhoto = hydratedPost.authorPhotoUrl?.takeIf { it.isNotBlank() }

                ProfileTaggedPostXItem(
                    authorDisplayName = resolvedAuthorName,
                    authorHandle = resolvedAuthorHandle,
                    authorPhotoUrl = resolvedAuthorPhoto,
                    post = hydratedPost,
                    currentUserId = currentUserId,
                    onClick = { onPostClick(hydratedPost) },
                    onAuthorClick = if (onAuthorClick != null && hydratedPost.authorId.isNotBlank()) {
                        { onAuthorClick(hydratedPost.authorId, resolvedAuthorName) }
                    } else {
                        null
                    },
                    onTaggedFriendClick = onTaggedFriendClick,
                    onCommentClick = { (onCommentPost ?: onPostClick)(hydratedPost) },
                    onLikeClick = onLikePost?.let { callback -> { callback(hydratedPost) } },
                    onShareClick = {
                        if (onSharePost != null) {
                            onSharePost(hydratedPost)
                        } else {
                            launchProfilePostShareIntent(
                                context = context,
                                authorDisplayName = resolvedAuthorName,
                                authorHandle = resolvedAuthorHandle,
                                post = hydratedPost,
                            )
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun ProfilePostXItem(
    displayName: String,
    handleText: String,
    photoUrl: String?,
    post: UserPost,
    currentUserId: String? = null,
    onClick: () -> Unit = {},
    onAuthorClick: (() -> Unit)? = null,
    onImageClick: (() -> Unit)? = null,
    canEdit: Boolean = false,
    canDelete: Boolean = false,
    onEditClick: () -> Unit = {},
    onCopyClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
    onCommentClick: () -> Unit = {},
    onLikeClick: (() -> Unit)? = null,
    onDeleteClick: () -> Unit = {},
    onReportClick: () -> Unit = {},
    onTaggedFriendClick: ((userId: String, displayName: String) -> Unit)? = null,
) {
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val profileStrings = strings.profile
    val language = LocalAppLanguage.current
    var menuExpanded by remember { mutableStateOf(false) }
    var showTaggedFriendsSheet by remember { mutableStateOf(false) }
    var localFallbackLiked by remember(post.documentId) { mutableStateOf<Boolean?>(null) }

    val interaction = rememberLivePostInteraction(
        post = post,
        currentUserId = currentUserId,
        localFallbackLiked = if (onLikeClick == null) localFallbackLiked else null,
    )
    val compactTime = remember(post.time, post.createdAtMillis, post.compactTimeLabel, language) {
        toCompactProfilePostTime(
            rawTime = post.time,
            createdAtMillis = post.createdAtMillis,
            compactTimeLabel = post.compactTimeLabel,
            language = language,
        )
    }
    val avatarColor = FeedAvatarPalette[displayName.hashCode().mod(FeedAvatarPalette.size)]
    val topicHashtags = remember(post.category, strings) {
        formatPostTopicHashtags(post.category, strings = strings)
    }
    val resolvedTaggedNames = remember(post.taggedFriends, post.taggedNames) {
        if (post.taggedNames.isNotEmpty()) {
            post.taggedNames
        } else {
            post.taggedFriends.map { it.displayName }
        }
    }
    val taggedSummary = remember(resolvedTaggedNames, language) {
        formatTaggedFriendsSummary(resolvedTaggedNames, language = language)
    }
    val taggedCount = remember(resolvedTaggedNames) {
        resolvedTaggedNames.count { it.trim().isNotEmpty() }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(HomeNavy)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            // Kolom Kiri: Avatar penulis bulat 40.dp
            Box(
                modifier = if (onAuthorClick != null) {
                    Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onAuthorClick)
                } else {
                    Modifier
                },
            ) {
                if (!photoUrl.isNullOrBlank() && !isPreview) {
                    ProfileAvatar(size = 40.dp, photoUrl = photoUrl)
                } else {
                    KuyUserAvatar(
                        name = displayName,
                        size = 40.dp,
                        fontSize = 16.sp,
                        backgroundColor = avatarColor,
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            // Kolom Kanan: Header 1 baris presisi, Caption rapat, Opsi A (Topik & Tag Teman), Media, Action Bar
            Column(modifier = Modifier.weight(1f)) {
                // 1. Header 1 baris sejajar baseline (Display Name, @username, · waktu = 14.sp + ⋮ ramping)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (onAuthorClick != null) {
                                    Modifier.clickable(onClick = onAuthorClick)
                                } else {
                                    Modifier
                                },
                            ),
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = Poppins,
                                        fontSize = 14.sp,
                                    ),
                                ) {
                                    append(displayName)
                                }
                                append(" ")
                                withStyle(
                                    SpanStyle(
                                        color = FeedMetaMutedColor,
                                        fontWeight = FontWeight.Normal,
                                        fontFamily = Poppins,
                                        fontSize = 14.sp,
                                    ),
                                ) {
                                    append(handleText)
                                }
                            },
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .alignByBaseline(),
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (compactTime.isNotBlank()) {
                            Text(
                                text = " · $compactTime",
                                color = FeedMetaMutedColor,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Normal,
                                fontSize = 14.sp,
                                lineHeight = 18.sp,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.alignByBaseline(),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Box {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .clickable(
                                    role = Role.Button,
                                    onClickLabel = profileStrings.postOptionsDesc,
                                    onClick = { menuExpanded = true },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = profileStrings.postOptionsDesc,
                                tint = FeedMetaMutedColor,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = FeedMenuBg,
                        ) {
                            if (canEdit) {
                                DropdownMenuItem(
                                    text = { Text(profileStrings.menuEditCaption, color = HomeText, fontFamily = Poppins) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Edit, contentDescription = null, tint = HomeText)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onEditClick()
                                    },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(profileStrings.menuCopyCaption, color = HomeText, fontFamily = Poppins) },
                                leadingIcon = {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = HomeText)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onCopyClick()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(profileStrings.shareButton, color = HomeText, fontFamily = Poppins) },
                                leadingIcon = {
                                    Icon(Icons.Default.Share, contentDescription = null, tint = HomeText)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onShareClick()
                                },
                            )
                            HorizontalDivider(color = BlueTab.copy(alpha = 0.25f))
                            if (canDelete) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            profileStrings.menuDeletePost,
                                            color = RedLogout,
                                            fontFamily = Poppins,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Delete, contentDescription = null, tint = RedLogout)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onDeleteClick()
                                    },
                                )
                            } else {
                                DropdownMenuItem(
                                    text = { Text(profileStrings.menuReportPost, color = HomeOrange, fontFamily = Poppins) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Flag, contentDescription = null, tint = HomeOrange)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onReportClick()
                                    },
                                )
                            }
                        }
                    }
                }

                // 2. Caption menempel rapat langsung di bawah Header (Adaptive Typography + 3 baris di feed)
                if (post.caption.isNotBlank()) {
                    val captionSpec = resolvePostCaptionTypography(post.caption, post.imageUrl)
                    var hasCaptionOverflow by remember(post.documentId, post.id, post.caption, isPreview) {
                        mutableStateOf(
                            isPreview &&
                                (post.caption.trim().length > 140 || post.caption.count { it == '\n' } >= FEED_CAPTION_MAX_LINES),
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = post.caption,
                        color = HomeText,
                        fontFamily = Poppins,
                        fontSize = captionSpec.fontSizeSp.sp,
                        lineHeight = captionSpec.lineHeightSp.sp,
                        maxLines = FEED_CAPTION_MAX_LINES,
                        overflow = TextOverflow.Ellipsis,
                        onTextLayout = { layoutResult ->
                            hasCaptionOverflow = layoutResult.hasVisualOverflow
                        },
                    )
                    if (hasCaptionOverflow) {
                        Text(
                            text = strings.feed.captionShowMore,
                            color = HomeOrange,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .clickable(
                                    role = Role.Button,
                                    onClick = onClick,
                                ),
                        )
                    }
                }

                // 3. Opsi A: Topik (#...) & Tag Teman kompak di bawah Caption
                if (topicHashtags.isNotEmpty() || taggedSummary.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(5.dp))
                    PostMetaTagsSection(
                        topicHashtags = topicHashtags,
                        taggedSummary = taggedSummary,
                        taggedCount = taggedCount,
                        onTaggedClick = { showTaggedFriendsSheet = true },
                    )
                }

                // 4. Media / Foto Postingan
                if (!post.imageUrl.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val mediaShape = RoundedCornerShape(12.dp)
                    val mediaModifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 180.dp, max = 360.dp)
                        .clip(mediaShape)
                        .border(0.8.dp, HomeBlue, mediaShape)
                        .then(
                            if (onImageClick != null) {
                                Modifier.clickable(
                                    onClickLabel = strings.feed.imageViewerImageDesc,
                                    onClick = onImageClick,
                                )
                            } else {
                                Modifier
                            },
                        )

                    if (isPreview) {
                        ProfilePostPreviewPhotoPlaceholder(
                            contentDescription = profileStrings.postPhotoByAuthorDesc(displayName),
                            modifier = mediaModifier.height(188.dp),
                        )
                    } else {
                        SubcomposeAsyncImage(
                            model = post.imageUrl,
                            contentDescription = profileStrings.postPhotoByAuthorDesc(displayName),
                            contentScale = ContentScale.Crop,
                            modifier = mediaModifier,
                            loading = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .background(HomeBlue.copy(alpha = 0.35f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(color = HomeOrange, modifier = Modifier.size(28.dp))
                                }
                            },
                            error = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .background(HomeBlue.copy(alpha = 0.35f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = profileStrings.postPhotoLoadFailed,
                                        color = FeedMetaMutedColor,
                                        fontFamily = Poppins,
                                        fontSize = 12.sp,
                                    )
                                }
                            },
                        )
                    }
                }

                // 5. Action Bar kompak ala X dengan status & counter live
                Spacer(modifier = Modifier.height(6.dp))
                val mutedActionTint = HomeText.copy(alpha = 0.7f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    ProfilePostActionButton(
                        iconRes = R.drawable.ic_comment,
                        contentDescription = profileStrings.actionCommentDesc,
                        count = interaction.commentsCount,
                        iconTint = mutedActionTint,
                        textColor = mutedActionTint,
                        onClick = onCommentClick,
                    )
                    ProfilePostActionButton(
                        iconRes = if (interaction.isLiked) R.drawable.ic_likes else R.drawable.ic_like,
                        contentDescription = profileStrings.actionLikeDesc,
                        count = interaction.likesCount,
                        iconTint = if (interaction.isLiked) HomeOrange else mutedActionTint,
                        textColor = if (interaction.isLiked) HomeOrange else mutedActionTint,
                        onClick = {
                            if (onLikeClick != null) {
                                onLikeClick()
                            } else {
                                localFallbackLiked = !interaction.isLiked
                            }
                        },
                    )
                    ProfilePostActionButton(
                        iconRes = R.drawable.ic_share,
                        contentDescription = profileStrings.actionShareDesc,
                        count = interaction.sharesCount,
                        iconTint = mutedActionTint,
                        textColor = mutedActionTint,
                        onClick = onShareClick,
                    )
                }
            }
        }

        HorizontalDivider(
            thickness = 0.8.dp,
            color = FeedDividerColor,
        )
    }

    if (showTaggedFriendsSheet && taggedSummary.isNotEmpty()) {
        PostTaggedFriendsBottomSheet(
            taggedFriends = post.taggedFriends,
            taggedNames = post.taggedNames,
            onDismiss = { showTaggedFriendsSheet = false },
            onFriendClick = onTaggedFriendClick,
        )
    }
}

@Composable
private fun ProfileTaggedPostXItem(
    authorDisplayName: String,
    authorHandle: String,
    authorPhotoUrl: String?,
    post: UserPost,
    currentUserId: String? = null,
    onClick: () -> Unit,
    onAuthorClick: (() -> Unit)? = null,
    onTaggedFriendClick: ((userId: String, displayName: String) -> Unit)? = null,
    onCommentClick: () -> Unit = {},
    onLikeClick: (() -> Unit)? = null,
    onShareClick: () -> Unit = {},
) {
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val profileStrings = strings.profile
    val language = LocalAppLanguage.current
    var showTaggedFriendsSheet by remember { mutableStateOf(false) }
    var localFallbackLiked by remember(post.documentId) { mutableStateOf<Boolean?>(null) }

    val interaction = rememberLivePostInteraction(
        post = post,
        currentUserId = currentUserId,
        localFallbackLiked = if (onLikeClick == null) localFallbackLiked else null,
    )
    val compactTime = remember(post.time, post.createdAtMillis, post.compactTimeLabel, language) {
        toCompactProfilePostTime(
            rawTime = post.time,
            createdAtMillis = post.createdAtMillis,
            compactTimeLabel = post.compactTimeLabel,
            language = language,
        )
    }
    val avatarColor = FeedAvatarPalette[authorDisplayName.hashCode().mod(FeedAvatarPalette.size)]
    val topicHashtags = remember(post.category, strings) {
        formatPostTopicHashtags(post.category, strings = strings)
    }
    val resolvedTaggedNames = remember(post.taggedFriends, post.taggedNames) {
        if (post.taggedNames.isNotEmpty()) {
            post.taggedNames
        } else {
            post.taggedFriends.map { it.displayName }
        }
    }
    val taggedSummary = remember(resolvedTaggedNames, language) {
        formatTaggedFriendsSummary(resolvedTaggedNames, language = language)
    }
    val taggedCount = remember(resolvedTaggedNames) {
        resolvedTaggedNames.count { it.trim().isNotEmpty() }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(HomeNavy)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = if (onAuthorClick != null) {
                    Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onAuthorClick)
                } else {
                    Modifier
                },
            ) {
                KuyUserAvatar(
                    name = authorDisplayName,
                    size = 40.dp,
                    fontSize = 16.sp,
                    photoUrl = if (isPreview) null else authorPhotoUrl,
                    backgroundColor = avatarColor,
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                // 1. Header 1 baris pembuat asli (authorDisplayName + @authorUsername + · waktu ringkas)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (onAuthorClick != null) {
                                Modifier.clickable(onClick = onAuthorClick)
                            } else {
                                Modifier
                            },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = Poppins,
                                    fontSize = 14.sp,
                                ),
                            ) {
                                append(authorDisplayName)
                            }
                            append(" ")
                            withStyle(
                                SpanStyle(
                                    color = FeedMetaMutedColor,
                                    fontWeight = FontWeight.Normal,
                                    fontFamily = Poppins,
                                    fontSize = 14.sp,
                                ),
                            ) {
                                append(authorHandle)
                            }
                        },
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .alignByBaseline(),
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (compactTime.isNotBlank()) {
                        Text(
                            text = " · $compactTime",
                            color = FeedMetaMutedColor,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.alignByBaseline(),
                        )
                    }
                }

                // 2. Caption ringkas (adaptif, maks 3 baris + "Lihat selengkapnya")
                if (post.caption.isNotBlank()) {
                    val captionSpec = resolvePostCaptionTypography(post.caption, post.imageUrl)
                    var hasCaptionOverflow by remember(post.documentId, post.id, post.caption, isPreview) {
                        mutableStateOf(
                            isPreview &&
                                (post.caption.trim().length > 140 || post.caption.count { it == '\n' } >= FEED_CAPTION_MAX_LINES),
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = post.caption,
                        color = HomeText,
                        fontFamily = Poppins,
                        fontSize = captionSpec.fontSizeSp.sp,
                        lineHeight = captionSpec.lineHeightSp.sp,
                        maxLines = FEED_CAPTION_MAX_LINES,
                        overflow = TextOverflow.Ellipsis,
                        onTextLayout = { layoutResult ->
                            hasCaptionOverflow = layoutResult.hasVisualOverflow
                        },
                    )
                    if (hasCaptionOverflow) {
                        Text(
                            text = strings.feed.captionShowMore,
                            color = HomeOrange,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .clickable(
                                    role = Role.Button,
                                    onClick = onClick,
                                ),
                        )
                    }
                }

                // 3. Topik & Tag Teman
                if (topicHashtags.isNotEmpty() || taggedSummary.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(5.dp))
                    PostMetaTagsSection(
                        topicHashtags = topicHashtags,
                        taggedSummary = taggedSummary,
                        taggedCount = taggedCount,
                        onTaggedClick = { showTaggedFriendsSheet = true },
                    )
                }

                // 4. Preview foto ringkas jika postingan bergambar
                if (!post.imageUrl.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val mediaShape = RoundedCornerShape(10.dp)
                    val mediaModifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 140.dp, max = 220.dp)
                        .clip(mediaShape)
                        .border(0.8.dp, HomeBlue, mediaShape)

                    if (isPreview) {
                        ProfilePostPreviewPhotoPlaceholder(
                            contentDescription = profileStrings.postPhotoByAuthorDesc(authorDisplayName),
                            modifier = mediaModifier.height(156.dp),
                        )
                    } else {
                        SubcomposeAsyncImage(
                            model = post.imageUrl,
                            contentDescription = profileStrings.postPhotoByAuthorDesc(authorDisplayName),
                            contentScale = ContentScale.Crop,
                            modifier = mediaModifier,
                            loading = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(156.dp)
                                        .background(HomeBlue.copy(alpha = 0.35f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(color = HomeOrange, modifier = Modifier.size(24.dp))
                                }
                            },
                            error = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .background(HomeBlue.copy(alpha = 0.35f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = profileStrings.postPhotoLoadFailed,
                                        color = FeedMetaMutedColor,
                                        fontFamily = Poppins,
                                        fontSize = 12.sp,
                                    )
                                }
                            },
                        )
                    }
                }

                // 5. Bar aksi/metrik kompak
                Spacer(modifier = Modifier.height(6.dp))
                val mutedActionTint = HomeText.copy(alpha = 0.7f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    ProfilePostActionButton(
                        iconRes = R.drawable.ic_comment,
                        contentDescription = profileStrings.actionCommentDesc,
                        count = interaction.commentsCount,
                        iconTint = mutedActionTint,
                        textColor = mutedActionTint,
                        onClick = onCommentClick,
                    )
                    ProfilePostActionButton(
                        iconRes = if (interaction.isLiked) R.drawable.ic_likes else R.drawable.ic_like,
                        contentDescription = profileStrings.actionLikeDesc,
                        count = interaction.likesCount,
                        iconTint = if (interaction.isLiked) HomeOrange else mutedActionTint,
                        textColor = if (interaction.isLiked) HomeOrange else mutedActionTint,
                        onClick = {
                            if (onLikeClick != null) {
                                onLikeClick()
                            } else {
                                localFallbackLiked = !interaction.isLiked
                            }
                        },
                    )
                    ProfilePostActionButton(
                        iconRes = R.drawable.ic_share,
                        contentDescription = profileStrings.actionShareDesc,
                        count = interaction.sharesCount,
                        iconTint = mutedActionTint,
                        textColor = mutedActionTint,
                        onClick = onShareClick,
                    )
                }
            }
        }

        HorizontalDivider(
            thickness = 0.8.dp,
            color = FeedDividerColor,
        )
    }

    if (showTaggedFriendsSheet && taggedSummary.isNotEmpty()) {
        PostTaggedFriendsBottomSheet(
            taggedFriends = post.taggedFriends,
            taggedNames = post.taggedNames,
            onDismiss = { showTaggedFriendsSheet = false },
            onFriendClick = onTaggedFriendClick,
        )
    }
}

@Composable
private fun ProfilePostPreviewPhotoPlaceholder(
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(Color(0xFF1F3C5C), Color(0xFF10243A)),
            ),
        ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Photo,
            contentDescription = contentDescription,
            tint = Color.White.copy(alpha = 0.45f),
            modifier = Modifier.size(34.dp),
        )
    }
}

@Composable
private fun ProfilePostActionButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    count: Int = 0,
    iconTint: Color,
    textColor: Color = iconTint,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(18.dp),
        )
        if (count > 0) {
            Text(
                text = count.toString(),
                color = textColor,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
            )
        }
    }
}

@Preview(name = "Feed Profil Gaya X (ID)", showBackground = true, widthDp = 393, heightDp = 620)
@Composable
private fun ProfileFeedContentXStylePreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ProfileFeedContent(
            username = "bibi.olahraga",
            displayName = "Bibi Olahraga",
            currentUserId = "u-me",
            posts = listOf(
                UserPost(
                    id = 1,
                    caption = "Olahraga bareng pagi ini seru banget, semua semangat sampai selesai!",
                    time = "Dec 4, 2026 11:14 PM",
                    imageUrl = "https://example.com/jogging.jpg",
                    category = "Foto Orang, Kardio",
                    taggedNames = listOf("Evan", "Farel", "Nadia", "Bima"),
                    taggedFriends = listOf(
                        FollowingFriend("u-evan", "Evan", username = "evan_run"),
                        FollowingFriend("u-farel", "Farel", username = "farel.fit"),
                        FollowingFriend("u-nadia", "Nadia", username = "nadia_k"),
                        FollowingFriend("u-bima", "Bima", username = "bima_gym"),
                    ),
                    likesCount = 14,
                    likedByIds = listOf("u-me", "u-evan"),
                    commentsCount = 4,
                    sharesCount = 2,
                ),
                UserPost(
                    id = 2,
                    caption = "Lari ringan 3 km pagi ini sebelum berangkat kerja, lalu lanjut pendinginan dan stretching punggung selama 15 menit supaya badan terasa lebih bugar dan siap beraktivitas seharian penuh tanpa kaku.",
                    time = "2 jam lalu",
                    category = "Lari",
                    taggedNames = listOf("Nadia"),
                    taggedFriends = listOf(FollowingFriend("u-nadia", "Nadia", username = "nadia_k")),
                    likesCount = 5,
                    commentsCount = 1,
                ),
            ),
            onPostClick = {},
            onImageClick = {},
            onDeletePost = {},
            onEditPost = { _, _ -> },
            onTaggedFriendClick = { _, _ -> },
            modifier = Modifier.fillMaxSize(),
            header = {},
        )
    }
}

@Preview(name = "Profile Feed X-Style (EN)", showBackground = true, widthDp = 393, heightDp = 620)
@Composable
private fun ProfileFeedContentXStyleEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        ProfileFeedContent(
            username = "bibi.olahraga",
            displayName = "Bibi Olahraga",
            currentUserId = "u-me",
            posts = listOf(
                UserPost(
                    id = 1,
                    caption = "Morning workout with friends today, great energy from start to finish!",
                    time = "Dec 4, 2026 11:14 PM",
                    imageUrl = "https://example.com/jogging.jpg",
                    category = "Foto Orang, Kardio",
                    taggedNames = listOf("Evan", "Farel", "Nadia", "Bima"),
                    taggedFriends = listOf(
                        FollowingFriend("u-evan", "Evan", username = "evan_run"),
                        FollowingFriend("u-farel", "Farel", username = "farel.fit"),
                        FollowingFriend("u-nadia", "Nadia", username = "nadia_k"),
                        FollowingFriend("u-bima", "Bima", username = "bima_gym"),
                    ),
                    likesCount = 14,
                    likedByIds = listOf("u-me", "u-evan"),
                    commentsCount = 4,
                    sharesCount = 2,
                ),
                UserPost(
                    id = 2,
                    caption = "Easy 3 km run before work, followed by 15 minutes of gentle cool-down stretches for my back and calves so my body feels refreshed and steady through the whole busy day ahead.",
                    time = "2 jam lalu",
                    category = "Lari",
                    taggedNames = listOf("Nadia"),
                    taggedFriends = listOf(FollowingFriend("u-nadia", "Nadia", username = "nadia_k")),
                    likesCount = 5,
                    commentsCount = 1,
                ),
            ),
            onPostClick = {},
            onImageClick = {},
            onDeletePost = {},
            onEditPost = { _, _ -> },
            onTaggedFriendClick = { _, _ -> },
            modifier = Modifier.fillMaxSize(),
            header = {},
        )
    }
}

@Preview(name = "Tab Ditandai Opsi A (ID)", showBackground = true, widthDp = 393, heightDp = 560)
@Composable
private fun ProfileTaggedFeedIdPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ProfileTaggedFeedContent(
            currentUserId = "u-me",
            posts = listOf(
                UserPost(
                    id = 101,
                    documentId = "tag_1",
                    caption = "Jogging bareng pagi ini ditemani cuaca cerah!",
                    time = "3 jam lalu",
                    imageUrl = "https://example.com/tagged_run.jpg",
                    category = "Lari, Kardio",
                    taggedNames = listOf("Bibi Olahraga", "Nadia"),
                    taggedFriends = listOf(
                        FollowingFriend("u-me", "Bibi Olahraga", username = "bibi.olahraga"),
                        FollowingFriend("u-nadia", "Nadia", username = "nadia_k"),
                    ),
                    authorId = "u-raka",
                    authorDisplayName = "Raka Pratama",
                    authorUsername = "rakapratama",
                    likesCount = 9,
                    likedByIds = listOf("u-me"),
                    commentsCount = 3,
                    sharesCount = 1,
                ),
                UserPost(
                    id = 102,
                    documentId = "tag_2",
                    caption = "Makasih banget sudah nemenin pemanasan, latihan footwork ringan, dan main badminton santai sore ini sampai tuntas; seru banget buat pemula yang ingin rutin gerak tanpa tekanan!",
                    time = "1 hari lalu",
                    category = "Badminton",
                    taggedNames = listOf("Bibi Olahraga"),
                    taggedFriends = listOf(
                        FollowingFriend("u-me", "Bibi Olahraga", username = "bibi.olahraga"),
                    ),
                    authorId = "u-dina",
                    authorDisplayName = "Dina Kusuma",
                    authorUsername = "dinakusuma",
                    likesCount = 4,
                    commentsCount = 2,
                ),
            ),
            onPostClick = {},
            onAuthorClick = { _, _ -> },
            onTaggedFriendClick = { _, _ -> },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Preview(name = "Tagged Feed Option A (EN)", showBackground = true, widthDp = 393, heightDp = 560)
@Composable
private fun ProfileTaggedFeedEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        ProfileTaggedFeedContent(
            currentUserId = "u-me",
            posts = listOf(
                UserPost(
                    id = 101,
                    documentId = "tag_1",
                    caption = "Morning jog together with clear blue skies!",
                    time = "3 jam lalu",
                    imageUrl = "https://example.com/tagged_run.jpg",
                    category = "Lari, Kardio",
                    taggedNames = listOf("Bibi Olahraga", "Nadia"),
                    taggedFriends = listOf(
                        FollowingFriend("u-me", "Bibi Olahraga", username = "bibi.olahraga"),
                        FollowingFriend("u-nadia", "Nadia", username = "nadia_k"),
                    ),
                    authorId = "u-raka",
                    authorDisplayName = "Raka Pratama",
                    authorUsername = "rakapratama",
                    likesCount = 9,
                    likedByIds = listOf("u-me"),
                    commentsCount = 3,
                    sharesCount = 1,
                ),
                UserPost(
                    id = 102,
                    documentId = "tag_2",
                    caption = "Huge thanks for joining the warm-up, light footwork drills, and relaxed badminton session this afternoon; such a welcoming way for beginners to stay active every week without pressure!",
                    time = "1 hari lalu",
                    category = "Badminton",
                    taggedNames = listOf("Bibi Olahraga"),
                    taggedFriends = listOf(
                        FollowingFriend("u-me", "Bibi Olahraga", username = "bibi.olahraga"),
                    ),
                    authorId = "u-dina",
                    authorDisplayName = "Dina Kusuma",
                    authorUsername = "dinakusuma",
                    likesCount = 4,
                    commentsCount = 2,
                ),
            ),
            onPostClick = {},
            onAuthorClick = { _, _ -> },
            onTaggedFriendClick = { _, _ -> },
            modifier = Modifier.fillMaxSize(),
        )
    }
}
