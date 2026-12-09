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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import com.example.olahragakuy.pages.posts.FollowingFriend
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
    onTaggedFriendClick: ((userId: String, displayName: String) -> Unit)? = null,
    header: @Composable () -> Unit,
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
                        text = profileStrings.emptyPostsMessage,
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
                    val shareText = buildString {
                        append("$resolvedDisplayName ($resolvedHandle): ${post.caption}")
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

                ProfilePostXItem(
                    displayName = resolvedDisplayName,
                    handleText = resolvedHandle,
                    photoUrl = photoUrl,
                    post = post,
                    onClick = { onPostClick(post) },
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

@Composable
private fun ProfilePostXItem(
    displayName: String,
    handleText: String,
    photoUrl: String?,
    post: UserPost,
    onClick: () -> Unit = {},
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
    val strings = LocalAppStrings.current
    val profileStrings = strings.profile
    val language = LocalAppLanguage.current
    var menuExpanded by remember { mutableStateOf(false) }
    var showTaggedFriendsSheet by remember { mutableStateOf(false) }
    var localLiked by remember(post.documentId) { mutableStateOf(false) }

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
            if (!photoUrl.isNullOrBlank()) {
                ProfileAvatar(size = 40.dp, photoUrl = photoUrl)
            } else {
                KuyUserAvatar(
                    name = displayName,
                    size = 40.dp,
                    fontSize = 16.sp,
                    backgroundColor = avatarColor,
                )
            }

            Spacer(Modifier.width(12.dp))

            // Kolom Kanan: Header 1 baris presisi, Caption rapat, Opsi A (Topik & Tag Teman), Media, Action Bar
            Column(modifier = Modifier.weight(1f)) {
                // 1. Header 1 baris sejajar baseline (Display Name, @username, · waktu = 14.sp + ⋮ ramping)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(modifier = Modifier.weight(1f)) {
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

                // 2. Caption menempel rapat langsung di bawah Header (Adaptive Typography)
                if (post.caption.isNotBlank()) {
                    val captionSpec = resolvePostCaptionTypography(post.caption, post.imageUrl)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = post.caption,
                        color = HomeText,
                        fontFamily = Poppins,
                        fontSize = captionSpec.fontSizeSp.sp,
                        lineHeight = captionSpec.lineHeightSp.sp,
                    )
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
                    SubcomposeAsyncImage(
                        model = post.imageUrl,
                        contentDescription = profileStrings.postPhotoByAuthorDesc(displayName),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 360.dp)
                            .clip(mediaShape)
                            .border(0.8.dp, HomeBlue, mediaShape),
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

                // 5. Action Bar kompak ala X (tanpa baris "disukai oleh")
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
                        iconTint = mutedActionTint,
                        onClick = onCommentClick,
                    )
                    ProfilePostActionButton(
                        iconRes = if (localLiked) R.drawable.ic_likes else R.drawable.ic_like,
                        contentDescription = profileStrings.actionLikeDesc,
                        iconTint = if (localLiked) HomeOrange else mutedActionTint,
                        onClick = {
                            localLiked = !localLiked
                            onLikeClick?.invoke()
                        },
                    )
                    ProfilePostActionButton(
                        iconRes = R.drawable.ic_share,
                        contentDescription = profileStrings.actionShareDesc,
                        iconTint = mutedActionTint,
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
private fun ProfilePostActionButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    iconTint: Color,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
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
    }
}

@Preview(name = "Feed Profil Gaya X (ID)", showBackground = true, widthDp = 393, heightDp = 540)
@Composable
private fun ProfileFeedContentXStylePreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ProfileFeedContent(
            username = "bibi.olahraga",
            displayName = "Bibi Olahraga",
            posts = listOf(
                UserPost(
                    id = 1,
                    caption = "Olahraga bareng pagi ini seru banget, semua semangat sampai selesai!",
                    time = "Dec 4, 2026 11:14 PM",
                    category = "Foto Orang, Kardio",
                    taggedNames = listOf("Evan", "Farel", "Nadia", "Bima"),
                    taggedFriends = listOf(
                        FollowingFriend("u-evan", "Evan", username = "evan_run"),
                        FollowingFriend("u-farel", "Farel", username = "farel.fit"),
                        FollowingFriend("u-nadia", "Nadia", username = "nadia_k"),
                        FollowingFriend("u-bima", "Bima", username = "bima_gym"),
                    ),
                ),
                UserPost(
                    id = 2,
                    caption = "Lari ringan 3 km pagi ini sebelum berangkat kerja. Pelan-pelan tapi rutin!",
                    time = "2 jam lalu",
                    category = "Lari",
                    taggedNames = listOf("Nadia"),
                    taggedFriends = listOf(FollowingFriend("u-nadia", "Nadia", username = "nadia_k")),
                ),
                UserPost(
                    id = 3,
                    caption = "Stretching 15 menit sore hari biar badan tetap segar.",
                    time = "3 hari lalu",
                ),
            ),
            onPostClick = {},
            onDeletePost = {},
            onEditPost = { _, _ -> },
            onTaggedFriendClick = { _, _ -> },
            modifier = Modifier.fillMaxSize(),
            header = {},
        )
    }
}

@Preview(name = "Profile Feed X-Style (EN)", showBackground = true, widthDp = 393, heightDp = 540)
@Composable
private fun ProfileFeedContentXStyleEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        ProfileFeedContent(
            username = "bibi.olahraga",
            displayName = "Bibi Olahraga",
            posts = listOf(
                UserPost(
                    id = 1,
                    caption = "Morning workout with friends today, great energy from start to finish!",
                    time = "Dec 4, 2026 11:14 PM",
                    category = "Foto Orang, Kardio",
                    taggedNames = listOf("Evan", "Farel", "Nadia", "Bima"),
                    taggedFriends = listOf(
                        FollowingFriend("u-evan", "Evan", username = "evan_run"),
                        FollowingFriend("u-farel", "Farel", username = "farel.fit"),
                        FollowingFriend("u-nadia", "Nadia", username = "nadia_k"),
                        FollowingFriend("u-bima", "Bima", username = "bima_gym"),
                    ),
                ),
                UserPost(
                    id = 2,
                    caption = "Easy 3 km run before work. Slow and steady every week!",
                    time = "2 jam lalu",
                    category = "Lari",
                    taggedNames = listOf("Nadia"),
                    taggedFriends = listOf(FollowingFriend("u-nadia", "Nadia", username = "nadia_k")),
                ),
                UserPost(
                    id = 3,
                    caption = "15-minute evening stretch to keep everything loose.",
                    time = "3 hari lalu",
                ),
            ),
            onPostClick = {},
            onDeletePost = {},
            onEditPost = { _, _ -> },
            onTaggedFriendClick = { _, _ -> },
            modifier = Modifier.fillMaxSize(),
            header = {},
        )
    }
}
