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
import androidx.compose.material3.IconButton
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
import com.example.olahragakuy.ui.components.KuyUserAvatar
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

private val MINUTES_AGO_REGEX = Regex("^(\\d+)\\s+menit(?:\\s+yang)?\\s+lalu$", RegexOption.IGNORE_CASE)
private val HOURS_AGO_REGEX = Regex("^(\\d+)\\s+jam(?:\\s+yang)?\\s+lalu$", RegexOption.IGNORE_CASE)
private val DAYS_AGO_REGEX = Regex("^(\\d+)\\s+hari(?:\\s+yang)?\\s+lalu$", RegexOption.IGNORE_CASE)

/** Menyingkat label waktu postingan profil ke gaya ringkas ala X bila masih berupa frasa relatif panjang. */
internal fun toCompactProfilePostTime(rawTime: String): String {
    val trimmed = rawTime.trim()
    if (trimmed.isEmpty()) return "Baru"
    if (trimmed.equals("Baru saja", ignoreCase = true)) return "Baru"
    MINUTES_AGO_REGEX.matchEntire(trimmed)?.let { return "${it.groupValues[1]}m" }
    HOURS_AGO_REGEX.matchEntire(trimmed)?.let { return "${it.groupValues[1]}j" }
    DAYS_AGO_REGEX.matchEntire(trimmed)?.let { return "${it.groupValues[1]}h" }
    return trimmed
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
    header: @Composable () -> Unit,
) {
    val context = LocalContext.current
    var postPendingDelete by remember { mutableStateOf<UserPost?>(null) }
    var postPendingEdit by remember { mutableStateOf<UserPost?>(null) }
    var editCaptionInput by remember { mutableStateOf("") }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    val resolvedDisplayName = remember(displayName, username) {
        normalizeDisplayName(displayName)
            .ifEmpty { normalizeDisplayName(username).ifEmpty { "Pengguna" } }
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
                        text = "Belum ada postingan",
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
                        Intent.createChooser(shareIntent, "Bagikan postingan"),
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
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(ClipData.newPlainText("Caption", post.caption))
                        Toast.makeText(context, "Caption disalin", Toast.LENGTH_SHORT).show()
                    },
                    onShareClick = sharePost,
                    onCommentClick = { (onCommentPost ?: onPostClick)(post) },
                    onLikeClick = onLikePost?.let { callback -> { callback(post) } },
                    onDeleteClick = { postPendingDelete = post },
                    onReportClick = {
                        if (onReportPost != null) {
                            onReportPost(post)
                        } else {
                            infoMessage = "Terima kasih, laporan untuk postingan ini telah dicatat."
                        }
                    },
                )
            }
        }
    }

    postPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { postPendingDelete = null },
            title = { Text("Hapus Postingan?") },
            text = { Text("Postingan ini akan dihapus secara permanen dan tidak dapat dikembalikan.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        postPendingDelete = null
                        onDeletePost?.invoke(target)
                    },
                ) {
                    Text("Hapus", color = RedLogout, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { postPendingDelete = null }) {
                    Text("Batal")
                }
            },
        )
    }

    postPendingEdit?.let { target ->
        AlertDialog(
            onDismissRequest = { postPendingEdit = null },
            title = { Text("Edit Caption") },
            text = {
                OutlinedTextField(
                    value = editCaptionInput,
                    onValueChange = { editCaptionInput = it },
                    label = { Text("Caption") },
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
                    Text("Simpan", color = OrangeBright, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { postPendingEdit = null }) {
                    Text("Batal")
                }
            },
        )
    }

    infoMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { infoMessage = null },
            title = { Text("Informasi") },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { infoMessage = null }) {
                    Text("Mengerti")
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
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var localLiked by remember(post.documentId) { mutableStateOf(false) }

    val compactTime = remember(post.time) { toCompactProfilePostTime(post.time) }
    val avatarColor = FeedAvatarPalette[displayName.hashCode().mod(FeedAvatarPalette.size)]
    val subtleMeta = remember(post.taggedNames, post.category) {
        buildList {
            if (post.taggedNames.isNotEmpty()) {
                add("bersama ${post.taggedNames.joinToString()}")
            }
            if (post.category.isNotBlank()) {
                add(post.category)
            }
        }.joinToString(" · ")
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

            // Kolom Kanan: Header 1 baris, metadata ringan, caption, media, action bar kompak
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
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
                                    append(displayName)
                                }
                                append(" ")
                                withStyle(
                                    SpanStyle(
                                        color = FeedMetaMutedColor,
                                        fontWeight = FontWeight.Normal,
                                        fontFamily = Poppins,
                                        fontSize = 13.sp,
                                    ),
                                ) {
                                    append(handleText)
                                }
                            },
                            modifier = Modifier.weight(1f, fill = false),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (compactTime.isNotBlank()) {
                            Text(
                                text = " · $compactTime",
                                color = FeedMetaMutedColor,
                                fontFamily = Poppins,
                                fontSize = 13.sp,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }

                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Opsi postingan",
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
                                    text = { Text("Edit Caption", color = HomeText, fontFamily = Poppins) },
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
                                text = { Text("Salin Caption", color = HomeText, fontFamily = Poppins) },
                                leadingIcon = {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = HomeText)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onCopyClick()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Bagikan", color = HomeText, fontFamily = Poppins) },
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
                                            "Hapus Postingan",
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
                                    text = { Text("Laporkan Postingan", color = HomeOrange, fontFamily = Poppins) },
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

                if (subtleMeta.isNotEmpty()) {
                    Text(
                        text = subtleMeta,
                        color = FeedMetaMutedColor,
                        fontFamily = Poppins,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (post.caption.isNotBlank()) {
                    Text(
                        text = post.caption,
                        color = HomeText,
                        fontFamily = Poppins,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    )
                }

                if (!post.imageUrl.isNullOrBlank()) {
                    val mediaShape = RoundedCornerShape(12.dp)
                    SubcomposeAsyncImage(
                        model = post.imageUrl,
                        contentDescription = "Foto postingan oleh $displayName",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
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
                                    text = "Foto gagal dimuat",
                                    color = FeedMetaMutedColor,
                                    fontFamily = Poppins,
                                    fontSize = 12.sp,
                                )
                            }
                        },
                    )
                }

                val mutedActionTint = HomeText.copy(alpha = 0.7f)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    ProfilePostActionButton(
                        iconRes = R.drawable.ic_comment,
                        contentDescription = "Komentar",
                        iconTint = mutedActionTint,
                        onClick = onCommentClick,
                    )
                    ProfilePostActionButton(
                        iconRes = if (localLiked) R.drawable.ic_likes else R.drawable.ic_like,
                        contentDescription = "Suka",
                        iconTint = if (localLiked) HomeOrange else mutedActionTint,
                        onClick = {
                            localLiked = !localLiked
                            onLikeClick?.invoke()
                        },
                    )
                    ProfilePostActionButton(
                        iconRes = R.drawable.ic_share,
                        contentDescription = "Bagikan",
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

@Preview(name = "Feed Profil Gaya X", showBackground = true, widthDp = 393, heightDp = 420)
@Composable
private fun ProfileFeedContentXStylePreview() {
    OlahragaKuyTheme {
        ProfileFeedContent(
            username = "bibi.olahraga",
            displayName = "Bibi Olahraga",
            posts = listOf(
                UserPost(
                    id = 1,
                    caption = "Lari ringan 3 km pagi ini sebelum berangkat kerja. Pelan-pelan tapi rutin!",
                    time = "2 jam lalu",
                    category = "Lari",
                    taggedNames = listOf("Nadia"),
                ),
                UserPost(
                    id = 2,
                    caption = "Stretching 15 menit sore hari biar badan tetap segar.",
                    time = "3 hari lalu",
                ),
            ),
            onPostClick = {},
            onDeletePost = {},
            onEditPost = { _, _ -> },
            modifier = Modifier.fillMaxSize(),
            header = {},
        )
    }
}
