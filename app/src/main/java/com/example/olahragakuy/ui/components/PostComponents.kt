package com.example.olahragakuy.ui.components

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.example.olahragakuy.R
import com.example.olahragakuy.pages.posts.CaptionCounterSeverity
import com.example.olahragakuy.pages.posts.DefaultPostCategories
import com.example.olahragakuy.pages.posts.FEED_CAPTION_MAX_LINES
import com.example.olahragakuy.pages.posts.FollowingFriend
import com.example.olahragakuy.pages.posts.MAX_POST_REPORT_DETAIL_LENGTH
import com.example.olahragakuy.pages.posts.POST_CAPTION_MAX_LENGTH
import com.example.olahragakuy.pages.posts.POST_MAX_IMAGES
import com.example.olahragakuy.pages.posts.PostReportReason
import com.example.olahragakuy.pages.posts.PostUiModel
import com.example.olahragakuy.pages.posts.formatCompactPostTimeFromRawLabel
import com.example.olahragakuy.pages.posts.formatPostTopicHashtags
import com.example.olahragakuy.pages.posts.formatTaggedFriendsSummary
import com.example.olahragakuy.pages.posts.localizedLabel
import com.example.olahragakuy.pages.posts.localizedPostCategoryLabel
import com.example.olahragakuy.pages.posts.resolveCaptionCounterSeverity
import com.example.olahragakuy.pages.profile.user.formatUsernameHandle
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.i18n.feed
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyButton
import com.example.olahragakuy.ui.theme.KuyError
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

@Composable
fun HomePlaceholder(
    label: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
) {
    Box(
        modifier
            .clip(shape)
            .background(Color(0xFF315575))
            .border(1.dp, Color(0xFF6587A4), shape)
            .padding(4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = HomeText.copy(alpha = 0.8f),
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun KuyUserAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    fontSize: TextUnit = 22.sp,
    photoUrl: String? = null,
    backgroundColor: Color = Color(0xFFFFE35B),
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            name.take(1).uppercase(),
            color = HomeNavy,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
        )
        if (photoUrl != null) {
            AsyncImage(
                model = photoUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun StreakBanner(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    streakDaysCount: Int = 0,
) {
    val feed = LocalAppStrings.current.feed
    Row(
        modifier
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFFFA183), HomeOrange)))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                feed.streakBannerTitle,
                color = Color(0xFF713000),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("🔥", fontSize = 30.sp)
                Text(
                    text = streakDaysCount.coerceAtLeast(0).toString(),
                    color = HomeText,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            OutlinedButton(
                onClick = onClick,
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 0.dp),
                border = BorderStroke(1.5.dp, Color(0xFF8C3C00)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color(0xFFE9E9E9),
                    contentColor = Color(0xFF8C3C00),
                ),
            ) { Text(feed.streakBannerButton) }
        }
        Image(
            painterResource(R.drawable.login_wordmark),
            feed.streakBannerIllustrationDesc,
            Modifier.width(100.dp).height(120.dp),
        )
    }
}

@Composable
fun CreatePostPromptBar(
    userDisplayName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val feed = LocalAppStrings.current.feed
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(HomeBlue)
            .clickable(role = Role.Button, onClickLabel = feed.createPostPromptClickLabel, onClick = onClick)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HomePlaceholder(feed.createPostPromptAvatarPlaceholder, Modifier.size(40.dp), CircleShape)
        Text(
            feed.createPostPromptPlaceholder(userDisplayName),
            modifier = Modifier
                .weight(1f)
                .border(1.dp, HomeOrange, RoundedCornerShape(16.dp))
                .padding(16.dp),
            color = HomeText.copy(alpha = 0.75f),
            fontSize = 12.sp,
        )
        Text(feed.createPostPromptPhotoLabel, color = HomeOrange, fontSize = 12.sp)
    }
}

private val PostMetaMutedColor = Color(0xFF8EA4BD)
private val PostTopicAccentColor = Color(0xFF7CB2EE)
private val PostDividerColor = HomeBlue.copy(alpha = 0.7f)
private val PostAvatarPalette = listOf(
    Color(0xFF5B7CFA),
    Color(0xFF4FC3A1),
    Color(0xFFF2B84B),
    Color(0xFF7FA7E8),
)

const val SHORT_TEXT_POST_MAX_LENGTH = 120

data class PostCaptionTypographySpec(
    val fontSizeSp: Float,
    val lineHeightSp: Float,
    val isEmphasizedTextOnly: Boolean,
)

fun isShortTextOnlyPost(caption: String, imageUrl: String?): Boolean {
    if (!imageUrl.isNullOrBlank()) return false
    val trimmed = caption.trim()
    return trimmed.isNotEmpty() && trimmed.length <= SHORT_TEXT_POST_MAX_LENGTH
}

fun resolvePostCaptionTypography(
    caption: String,
    imageUrl: String?,
): PostCaptionTypographySpec {
    return if (isShortTextOnlyPost(caption = caption, imageUrl = imageUrl)) {
        PostCaptionTypographySpec(
            fontSizeSp = 15.5f,
            lineHeightSp = 22f,
            isEmphasizedTextOnly = true,
        )
    } else {
        PostCaptionTypographySpec(
            fontSizeSp = 14f,
            lineHeightSp = 20f,
            isEmphasizedTextOnly = false,
        )
    }
}

fun isShortTextOnlyPost(caption: String, imageUrls: List<String>): Boolean {
    if (imageUrls.any { it.isNotBlank() }) return false
    return isShortTextOnlyPost(caption = caption, imageUrl = null)
}

fun resolvePostCaptionTypography(
    caption: String,
    imageUrls: List<String>,
): PostCaptionTypographySpec {
    return if (isShortTextOnlyPost(caption = caption, imageUrls = imageUrls)) {
        PostCaptionTypographySpec(
            fontSizeSp = 15.5f,
            lineHeightSp = 22f,
            isEmphasizedTextOnly = true,
        )
    } else {
        PostCaptionTypographySpec(
            fontSizeSp = 14f,
            lineHeightSp = 20f,
            isEmphasizedTextOnly = false,
        )
    }
}

private val CarouselPreviewGradients = listOf(
    listOf(Color(0xFF203F60), Color(0xFF122841)),
    listOf(Color(0xFF2A4E73), Color(0xFF16314D)),
    listOf(Color(0xFF1B3A57), Color(0xFF2B4D6F)),
    listOf(Color(0xFF244566), Color(0xFF10243A)),
    listOf(Color(0xFF2F5478), Color(0xFF193552)),
)

/**
 * Komponen reusable untuk menampilkan 1..5 foto postingan:
 * - 1 foto: tampil bersih tanpa badge/dot indicator (identik dengan kartu lama).
 * - >1 foto: `HorizontalPager` seragam dengan badge posisi `1/5` di pojok kanan atas dan dot indicator di bawah.
 */
@Composable
fun PostImageCarousel(
    imageUrls: List<String>,
    contentDescription: String,
    modifier: Modifier = Modifier,
    maxImageHeight: Dp = 360.dp,
    minImageHeight: Dp? = null,
    carouselAspectRatio: Float = 1.15f,
    onImageClick: ((Int) -> Unit)? = null,
    preparedFirstImage: androidx.compose.ui.graphics.painter.Painter? = null,
) {
    val safeUrls = remember(imageUrls) {
        imageUrls.map { it.trim() }.filter { it.isNotEmpty() }
    }
    if (safeUrls.isEmpty()) return

    val isPreview = LocalInspectionMode.current
    val feed = LocalAppStrings.current.feed
    val mediaShape = RoundedCornerShape(12.dp)
    val safeRatio = carouselAspectRatio.coerceAtLeast(0.5f)

    if (safeUrls.size == 1) {
        val singleUrl = safeUrls.first()
        val effectiveMinHeight = (minImageHeight ?: 180.dp).coerceAtMost(maxImageHeight)
        val singleModifier = modifier
            .fillMaxWidth()
            .heightIn(min = effectiveMinHeight, max = maxImageHeight)
            .clip(mediaShape)
            .border(0.8.dp, HomeBlue, mediaShape)
            .then(
                if (onImageClick != null) {
                    Modifier.clickable(
                        onClickLabel = feed.imageViewerImageDesc,
                        onClick = { onImageClick(0) },
                    )
                } else {
                    Modifier
                },
            )

        if (preparedFirstImage != null) {
            Image(
                painter = preparedFirstImage,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = singleModifier,
            )
        } else if (isPreview) {
            Box(
                modifier = singleModifier
                    .aspectRatio(safeRatio)
                    .background(Brush.linearGradient(CarouselPreviewGradients[0])),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Photo,
                    contentDescription = contentDescription,
                    tint = HomeText.copy(alpha = 0.55f),
                    modifier = Modifier.size(34.dp),
                )
            }
        } else {
            SubcomposeAsyncImage(
                model = singleUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = singleModifier,
                loading = {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(200.dp.coerceAtMost(maxImageHeight))
                            .background(HomeBlue.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = HomeOrange, modifier = Modifier.size(28.dp))
                    }
                },
                error = {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(effectiveMinHeight)
                            .background(HomeBlue.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(feed.postPhotoLoadFailed, color = PostMetaMutedColor, fontSize = 12.sp)
                    }
                },
            )
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { safeUrls.size })
    val currentPageNumber = pagerState.currentPage + 1
    val positionDesc = feed.formatPhotoPosition(currentPageNumber, safeUrls.size)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val rawHeight = maxWidth / safeRatio
            val pagerHeight = if (minImageHeight != null) {
                val safeMin = minImageHeight.coerceAtMost(maxImageHeight)
                rawHeight.coerceIn(safeMin, maxImageHeight)
            } else {
                rawHeight.coerceAtMost(maxImageHeight)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(pagerHeight)
                    .clip(mediaShape)
                    .border(0.8.dp, HomeBlue, mediaShape),
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    val pageUrl = safeUrls[page]
                    val pageClickModifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (onImageClick != null) {
                                Modifier.clickable(
                                    onClickLabel = feed.imageViewerImageDesc,
                                    onClick = { onImageClick(page) },
                                )
                            } else {
                                Modifier
                            },
                        )

                    if (page == 0 && preparedFirstImage != null && !isPreview) {
                        Image(
                            painter = preparedFirstImage,
                            contentDescription = contentDescription,
                            contentScale = ContentScale.Crop,
                            modifier = pageClickModifier,
                        )
                    } else if (isPreview) {
                        val gradientColors = CarouselPreviewGradients[page % CarouselPreviewGradients.size]
                        Box(
                            modifier = pageClickModifier
                                .background(Brush.linearGradient(gradientColors)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Photo,
                                contentDescription = contentDescription,
                                tint = HomeText.copy(alpha = 0.55f),
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    } else {
                        SubcomposeAsyncImage(
                            model = pageUrl,
                            contentDescription = contentDescription,
                            contentScale = ContentScale.Crop,
                            modifier = pageClickModifier,
                            loading = {
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .background(HomeBlue.copy(alpha = 0.35f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(color = HomeOrange, modifier = Modifier.size(28.dp))
                                }
                            },
                            error = {
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .background(HomeBlue.copy(alpha = 0.35f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(feed.postPhotoLoadFailed, color = PostMetaMutedColor, fontSize = 12.sp)
                                }
                            },
                        )
                    }
                }

                // Pill badge posisi foto di pojok kanan atas ("1/3")
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.Black.copy(alpha = 0.64f))
                        .semantics {
                            this.contentDescription = positionDesc
                        }
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "$currentPageNumber/${safeUrls.size}",
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                    )
                }
            }
        }

        // Dot indicator kompak di bawah bingkai carousel
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(safeUrls.size) { index ->
                val isSelected = index == pagerState.currentPage
                Box(
                    modifier = Modifier
                        .width(if (isSelected) 14.dp else 5.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) HomeOrange else Color.White.copy(alpha = 0.40f),
                        ),
                )
            }
        }
    }
}

@Composable
fun HomePostCard(
    post: PostUiModel,
    onAction: (String) -> Unit,
    onCommentClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLiked: Boolean = false,
    onLikeClick: (() -> Unit)? = null,
    onAuthorClick: (() -> Unit)? = null,
    preparedImage: androidx.compose.ui.graphics.painter.Painter? = null,
    isOwnPost: Boolean = false,
    isReported: Boolean = false,
    onEditClick: (() -> Unit)? = null,
    onCopyClick: (() -> Unit)? = null,
    onShareClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null,
    onReportClick: (() -> Unit)? = null,
    onTaggedFriendClick: ((userId: String, displayName: String) -> Unit)? = null,
    onImageClick: (() -> Unit)? = null,
    onPostClick: (() -> Unit)? = null,
    maxCaptionLines: Int = FEED_CAPTION_MAX_LINES,
    onImageClickAt: ((Int) -> Unit)? = null,
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val feed = strings.feed
    var menuExpanded by remember { mutableStateOf(false) }
    var showTaggedFriendsSheet by remember { mutableStateOf(false) }
    val showEdit = isOwnPost && (onEditClick != null)
    val showDelete = isOwnPost && (onDeleteClick != null)
    val showReport = !isOwnPost && (onReportClick != null)
    val hasTopActions = showEdit || (onCopyClick != null) || (onShareClick != null)
    val hasBottomAction = showDelete || showReport
    val hasMenuActions = hasTopActions || hasBottomAction

    val displayName = post.authorDisplayName.ifBlank {
        post.authorName.ifBlank { strings.commonDefaultUserName }
    }
    val handleText = remember(post.authorUsername, displayName) {
        formatUsernameHandle(
            rawUsername = post.authorUsername.takeIf { it.isNotBlank() },
            fallbackDisplayName = displayName,
        )
    }
    val rawTimeLabel = post.compactTimeLabel.ifBlank { post.time }
    val compactTime = remember(rawTimeLabel, language) {
        if (rawTimeLabel.isNotBlank()) {
            formatCompactPostTimeFromRawLabel(
                rawLabel = rawTimeLabel,
                language = language,
            )
        } else {
            ""
        }
    }
    val avatarColor = PostAvatarPalette[displayName.hashCode().mod(PostAvatarPalette.size)]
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
    val openProfileLabel = feed.openProfileClickLabel(displayName)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(HomeNavy)
            .then(
                if (onPostClick != null) {
                    Modifier.clickable(onClick = onPostClick)
                } else {
                    Modifier
                },
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            // Kolom Kiri: Avatar penulis bulat 40.dp
            Box(
                modifier = Modifier.then(
                    if (onAuthorClick != null) {
                        Modifier.clickable(
                            role = Role.Button,
                            onClickLabel = openProfileLabel,
                            onClick = onAuthorClick,
                        )
                    } else {
                        Modifier
                    },
                ),
            ) {
                KuyUserAvatar(
                    name = displayName,
                    size = 40.dp,
                    fontSize = 16.sp,
                    photoUrl = post.authorPhotoUrl.ifBlank { null },
                    backgroundColor = avatarColor,
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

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
                                    Modifier.clickable(
                                        role = Role.Button,
                                        onClickLabel = openProfileLabel,
                                        onClick = onAuthorClick,
                                    )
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
                                        color = PostMetaMutedColor,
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
                                color = PostMetaMutedColor,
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
                                    onClickLabel = feed.postOptionsDesc,
                                    onClick = {
                                        if (hasMenuActions) {
                                            menuExpanded = true
                                        } else {
                                            onAction(feed.postMenuUnavailable)
                                        }
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = feed.postOptionsDesc,
                                tint = PostMetaMutedColor,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        if (hasMenuActions) {
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                containerColor = Color(0xFF16324F),
                            ) {
                                if (showEdit) {
                                    DropdownMenuItem(
                                        text = { Text(feed.menuEditPost, color = HomeText, fontFamily = Poppins) },
                                        leadingIcon = {
                                            Icon(Icons.Default.Edit, contentDescription = null, tint = HomeText)
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onEditClick.invoke()
                                        },
                                    )
                                }
                                if (onCopyClick != null) {
                                    DropdownMenuItem(
                                        text = { Text(feed.menuCopyText, color = HomeText, fontFamily = Poppins) },
                                        leadingIcon = {
                                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = HomeText)
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onCopyClick()
                                        },
                                    )
                                }
                                if (onShareClick != null) {
                                    DropdownMenuItem(
                                        text = { Text(feed.menuShare, color = HomeText, fontFamily = Poppins) },
                                        leadingIcon = {
                                            Icon(Icons.Default.Share, contentDescription = null, tint = HomeText)
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onShareClick()
                                        },
                                    )
                                }
                                if (hasTopActions && hasBottomAction) {
                                    HorizontalDivider(color = Color(0xFF4A86C8).copy(alpha = 0.25f))
                                }
                                if (showDelete) {
                                    val deleteRed = Color(0xFFE53935)
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = feed.menuDeletePost,
                                                color = deleteRed,
                                                fontFamily = Poppins,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = deleteRed)
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onDeleteClick.invoke()
                                        },
                                    )
                                } else if (showReport) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (isReported) feed.menuAlreadyReported else feed.menuReportPost,
                                                color = if (isReported) HomeText.copy(alpha = 0.55f) else HomeOrange,
                                                fontFamily = Poppins,
                                                fontWeight = FontWeight.Medium,
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Flag,
                                                contentDescription = null,
                                                tint = if (isReported) HomeText.copy(alpha = 0.55f) else HomeOrange,
                                            )
                                        },
                                        enabled = !isReported,
                                        onClick = {
                                            menuExpanded = false
                                            onReportClick.invoke()
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Caption menempel rapat langsung di bawah Header (Adaptive Typography + 3 baris di feed)
                val postImages = remember(post.imageUrl, post.imageUrls) { post.effectiveImageUrls }
                if (post.caption.isNotBlank()) {
                    val isPreview = LocalInspectionMode.current
                    val captionSpec = resolvePostCaptionTypography(post.caption, postImages)
                    val isClamped = maxCaptionLines < Int.MAX_VALUE
                    var hasCaptionOverflow by remember(post.id, post.caption, maxCaptionLines, isPreview) {
                        mutableStateOf(
                            isPreview && isClamped &&
                                (post.caption.trim().length > 140 || post.caption.count { it == '\n' } >= maxCaptionLines),
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = post.caption,
                        color = HomeText,
                        fontFamily = Poppins,
                        fontSize = captionSpec.fontSizeSp.sp,
                        lineHeight = captionSpec.lineHeightSp.sp,
                        maxLines = maxCaptionLines,
                        overflow = if (isClamped) TextOverflow.Ellipsis else TextOverflow.Clip,
                        onTextLayout = { layoutResult ->
                            hasCaptionOverflow = isClamped && layoutResult.hasVisualOverflow
                        },
                    )
                    if (isClamped && hasCaptionOverflow) {
                        Text(
                            text = feed.captionShowMore,
                            color = HomeOrange,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .then(
                                    if (onPostClick != null) {
                                        Modifier.clickable(
                                            role = Role.Button,
                                            onClick = onPostClick,
                                        )
                                    } else {
                                        Modifier
                                    },
                                ),
                        )
                    }
                }

                // 3. Opsi A: Topik (#...) & Tag Teman kompak di bawah Caption (hilang tanpa spacer bila kosong)
                if (topicHashtags.isNotEmpty() || taggedSummary.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(5.dp))
                    PostMetaTagsSection(
                        topicHashtags = topicHashtags,
                        taggedSummary = taggedSummary,
                        taggedCount = taggedCount,
                        onTaggedClick = { showTaggedFriendsSheet = true },
                    )
                }

                // 4. Media / Foto Postingan (1 foto atau carousel 2..5 foto via PostImageCarousel)
                if (postImages.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val photoDesc = feed.postPhotoDesc(displayName)
                    PostImageCarousel(
                        imageUrls = postImages,
                        contentDescription = photoDesc,
                        onImageClick = if (onImageClickAt != null || onImageClick != null) {
                            { index -> onImageClickAt?.invoke(index) ?: onImageClick?.invoke() }
                        } else {
                            null
                        },
                        preparedFirstImage = preparedImage,
                    )
                }

                // 5. Action Bar kompak ala X (Komentar, Like, Share)
                Spacer(modifier = Modifier.height(6.dp))
                val mutedActionTint = HomeText.copy(alpha = 0.7f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    PostStatButton(
                        iconRes = R.drawable.ic_comment,
                        contentDescription = feed.actionCommentDesc,
                        count = post.commentsCount,
                        iconTint = mutedActionTint,
                        textColor = mutedActionTint,
                        onClick = onCommentClick,
                    )
                    PostStatButton(
                        iconRes = if (isLiked) R.drawable.ic_likes else R.drawable.ic_like,
                        contentDescription = feed.actionLikeDesc,
                        count = post.likesCount,
                        iconTint = if (isLiked) HomeOrange else mutedActionTint,
                        textColor = if (isLiked) HomeOrange else mutedActionTint,
                        onClick = {
                            if (onLikeClick != null) onLikeClick()
                            else onAction(feed.actionLikeUnavailable)
                        },
                    )
                    PostStatButton(
                        iconRes = R.drawable.ic_share,
                        contentDescription = feed.actionShareDesc,
                        count = post.sharesCount,
                        iconTint = mutedActionTint,
                        textColor = mutedActionTint,
                        onClick = {
                            if (onShareClick != null) onShareClick()
                            else onAction(feed.actionShareUnavailable)
                        },
                    )
                }
            }
        }

        HorizontalDivider(
            thickness = 0.8.dp,
            color = PostDividerColor,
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

/**
 * Baris kompak Opsi A untuk Topik (`#...`) dan ringkasan Tag Teman di bawah Caption.
 * Reusable untuk `HomePostCard` maupun `ProfilePostXItem`.
 */
@Composable
fun PostMetaTagsSection(
    topicHashtags: String,
    taggedSummary: String,
    taggedCount: Int,
    onTaggedClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val feed = LocalAppStrings.current.feed
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        if (topicHashtags.isNotEmpty()) {
            Text(
                text = topicHashtags,
                color = PostTopicAccentColor,
                fontFamily = Poppins,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (taggedSummary.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(
                        role = Role.Button,
                        onClickLabel = feed.viewTaggedFriendsClickLabel,
                        onClick = onTaggedClick,
                    )
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = if (taggedCount > 1) Icons.Rounded.Group else Icons.Rounded.PersonOutline,
                    contentDescription = feed.taggedFriendsDesc,
                    tint = PostMetaMutedColor,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = taggedSummary,
                    color = PostMetaMutedColor,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * ModalBottomSheet dark navy yang menampilkan daftar lengkap teman yang ditandai pada postingan.
 * Reusable untuk `HomePostCard` dan `ProfileFeedContent`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostTaggedFriendsBottomSheet(
    taggedFriends: List<FollowingFriend>,
    taggedNames: List<String>,
    onDismiss: () -> Unit,
    onFriendClick: ((userId: String, displayName: String) -> Unit)? = null,
) {
    val feed = LocalAppStrings.current.feed
    val displayFriends = remember(taggedFriends, taggedNames) {
        val fromModels = taggedFriends
            .map { it.copy(displayName = it.displayName.trim()) }
            .filter { it.displayName.isNotEmpty() }
            .distinctBy { it.uid.ifBlank { it.displayName.lowercase() } }
        val knownNames = fromModels.map { it.displayName.lowercase() }.toSet()
        val fallbackLegacy = taggedNames
            .map { it.trim() }
            .filter { it.isNotEmpty() && it.lowercase() !in knownNames }
            .distinctBy { it.lowercase() }
            .map { name -> FollowingFriend(uid = "", displayName = name) }
        fromModels + fallbackLegacy
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = HomeNavy,
        contentColor = HomeText,
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = Color.White.copy(alpha = 0.28f))
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = feed.taggedFriendsSheetTitle,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                )
                if (displayFriends.isNotEmpty()) {
                    Text(
                        text = feed.taggedFriendsCountLabel(displayFriends.size),
                        color = PostMetaMutedColor,
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                    )
                }
            }

            HorizontalDivider(
                thickness = 0.8.dp,
                color = PostDividerColor,
                modifier = Modifier.padding(top = 10.dp, bottom = 6.dp),
            )

            if (displayFriends.isEmpty()) {
                Text(
                    text = feed.taggedFriendsEmpty,
                    color = PostMetaMutedColor,
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                ) {
                    items(
                        items = displayFriends,
                        key = { friend -> friend.uid.ifBlank { "name:${friend.displayName.lowercase()}" } },
                    ) { friend ->
                        val canOpenProfile = friend.uid.isNotBlank() && onFriendClick != null
                        val avatarColor = PostAvatarPalette[friend.displayName.hashCode().mod(PostAvatarPalette.size)]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (canOpenProfile) {
                                        Modifier.clickable(
                                            role = Role.Button,
                                            onClickLabel = feed.openProfileClickLabel(friend.displayName),
                                            onClick = {
                                                onDismiss()
                                                onFriendClick.invoke(friend.uid, friend.displayName)
                                            },
                                        )
                                    } else {
                                        Modifier
                                    },
                                )
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            KuyUserAvatar(
                                name = friend.displayName,
                                size = 40.dp,
                                fontSize = 16.sp,
                                photoUrl = friend.photoUrl,
                                backgroundColor = avatarColor,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = friend.displayName,
                                    color = Color.White,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (friend.username.isNotBlank()) {
                                    Text(
                                        text = formatUsernameHandle(
                                            rawUsername = friend.username,
                                            fallbackDisplayName = friend.displayName,
                                        ),
                                        color = PostMetaMutedColor,
                                        fontFamily = Poppins,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            if (canOpenProfile) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = PostMetaMutedColor,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PostStatButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    count: Long,
    fontSize: TextUnit = 12.sp,
    iconTint: Color = HomeText.copy(alpha = 0.7f),
    textColor: Color = HomeText.copy(alpha = 0.7f),
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(19.dp),
        )
        Text(
            text = count.toString(),
            color = textColor,
            fontFamily = Poppins,
            fontSize = fontSize,
            maxLines = 1,
        )
    }
}

@Composable
fun SelectedPhotoSection(
    uri: Uri,
    enabled: Boolean,
    onChangePhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val feed = strings.feed
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            feed.selectedPhotoTitle,
            color = HomeText,
            style = MaterialTheme.typography.titleSmall,
        )
        AsyncImage(
            model = uri,
            contentDescription = feed.selectedPhotoPreviewDesc,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(HomeBlue),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(enabled = enabled, onClick = onChangePhoto) {
                Text(feed.changePhotoButton, color = HomeText)
            }
            TextButton(enabled = enabled, onClick = onRemovePhoto) {
                Text(strings.common.delete, color = HomeOrange)
            }
        }
        Text(
            feed.selectedPhotoUploadHint,
            color = HomeText.copy(alpha = 0.7f),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

/**
 * Strip pratinjau horizontal untuk 1..[maxPhotos] foto pada halaman Buat Postingan,
 * lengkap dengan indikator kuota, nomor urut foto, tombol hapus per item, dan slot tambah foto.
 */
@Composable
fun SelectedPhotosStripSection(
    photoUris: List<Uri>,
    maxPhotos: Int = POST_MAX_IMAGES,
    onRemoveAt: (Int) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (photoUris.isEmpty()) return
    val isPreview = LocalInspectionMode.current
    val feed = LocalAppStrings.current.feed
    val safeMax = maxPhotos.coerceAtLeast(1)
    val itemShape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = feed.formatAddPhotoWithCount(photoUris.size, safeMax),
            color = Color(0xFFA3B4C8),
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(
                items = photoUris,
                key = { index, uri -> "${index}_${uri}" },
            ) { index, uri ->
                val removeDesc = feed.formatRemovePhotoDesc(index + 1)
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .clip(itemShape)
                        .background(HomeBlue.copy(alpha = 0.45f))
                        .border(1.dp, HomeBlue.copy(alpha = 0.72f), itemShape),
                ) {
                    if (isPreview) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            HomeBlue,
                                            Color(0xFF152D47),
                                        ),
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Photo,
                                contentDescription = feed.selectedPhotoPreviewDesc,
                                tint = HomeText.copy(alpha = 0.55f),
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    } else {
                        AsyncImage(
                            model = uri,
                            contentDescription = feed.selectedPhotoPreviewDesc,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    // Pill nomor urut halus di pojok kiri bawah
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${index + 1}",
                            color = Color.White,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                        )
                    }

                    // Tombol hapus × melingkar di pojok kanan atas
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.72f))
                            .clickable(
                                enabled = enabled,
                                role = Role.Button,
                                onClickLabel = removeDesc,
                                onClick = { onRemoveAt(index) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = removeDesc,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            if (photoUris.size < safeMax) {
                item(key = "selected_photos_add_slot") {
                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .clip(itemShape)
                            .background(HomeBlue.copy(alpha = 0.30f))
                            .border(1.dp, HomeBlue.copy(alpha = 0.72f), itemShape)
                            .clickable(
                                enabled = enabled,
                                role = Role.Button,
                                onClickLabel = feed.createPostAddPhotoStripDesc,
                                onClick = onAddClick,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = feed.createPostAddPhotoStripDesc,
                                tint = HomeOrange,
                                modifier = Modifier.size(28.dp),
                            )
                            Text(
                                text = feed.createPostAddPhotoStripDesc,
                                color = HomeText.copy(alpha = 0.88f),
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
        Text(
            text = feed.selectedPhotoUploadHint,
            color = HomeText.copy(alpha = 0.7f),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

private val ComposerMutedText = Color(0xFF9EB0C7)
private val ComposerChipSurface = Color(0xFF152C44)
private val ComposerPanelSurface = Color(0xFF11243A)
private val ComposerDividerColor = HomeBlue.copy(alpha = 0.58f)

/**
 * Tombol pill aksi utama di pojok kanan atas composer (`Posting` / `Post`, `Simpan` / `Save`)
 * dengan aksen `HomeOrange`, state disabled rapi, dan indikator loading kompak.
 */
@Composable
fun PostComposerPrimaryButton(
    label: String,
    enabled: Boolean,
    isLoading: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = HomeOrange,
            contentColor = Color.White,
            disabledContainerColor = HomeOrange.copy(alpha = 0.38f),
            disabledContentColor = Color.White.copy(alpha = 0.65f),
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
        modifier = modifier.height(34.dp),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                strokeWidth = 2.dp,
                color = Color.White,
            )
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = label,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            maxLines = 1,
        )
    }
}

/**
 * Blok penulis + input caption borderless ala X (`KuyUserAvatar` di kiri,
 * Display Name + `@username` ringkas & `BasicTextField` transparan di kanan).
 */
@Composable
fun PostComposerAuthorCaptionBlock(
    authorDisplayName: String,
    authorUsername: String,
    authorPhotoUrl: String?,
    caption: String,
    onCaptionChange: (String) -> Unit,
    placeholder: String,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    minCaptionHeight: Dp = 132.dp,
) {
    val handleText = remember(authorUsername, authorDisplayName) {
        formatUsernameHandle(
            rawUsername = authorUsername.takeIf { it.isNotBlank() },
            fallbackDisplayName = authorDisplayName,
        )
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        KuyUserAvatar(
            name = authorDisplayName,
            size = 42.dp,
            fontSize = 15.sp,
            photoUrl = authorPhotoUrl,
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = authorDisplayName,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Text(
                    text = handleText,
                    color = ComposerMutedText,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minCaptionHeight),
            ) {
                if (caption.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = ComposerMutedText.copy(alpha = 0.72f),
                        fontFamily = Poppins,
                        fontSize = 16.sp,
                        lineHeight = 23.sp,
                    )
                }
                BasicTextField(
                    value = caption,
                    onValueChange = onCaptionChange,
                    enabled = enabled,
                    cursorBrush = SolidColor(HomeOrange),
                    textStyle = TextStyle(
                        color = HomeText,
                        fontFamily = Poppins,
                        fontSize = 16.sp,
                        lineHeight = 23.sp,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = minCaptionHeight),
                )
            }
        }
    }
}

/**
 * Strip chip horizontal ringkas untuk teman yang ditandai pada composer Create/Edit Post.
 * Mendukung hapus cepat (`×`) maupun ketuk chip untuk membuka layar pilih teman.
 */
@Composable
fun PostComposerTaggedFriendsStrip(
    friends: List<FollowingFriend>,
    enabled: Boolean = true,
    onRemove: ((FollowingFriend) -> Unit)? = null,
    onChipClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    if (friends.isEmpty()) return
    val feed = LocalAppStrings.current.feed
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(friends, key = { "composer_tag:${it.uid}" }) { friend ->
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = ComposerChipSurface,
                border = BorderStroke(1.dp, HomeOrange.copy(alpha = 0.42f)),
            ) {
                Row(
                    modifier = Modifier
                        .then(
                            if (onChipClick != null && enabled) {
                                Modifier.clickable(onClick = onChipClick)
                            } else {
                                Modifier
                            },
                        )
                        .padding(
                            start = 6.dp,
                            end = if (onRemove != null) 7.dp else 10.dp,
                            top = 5.dp,
                            bottom = 5.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    KuyUserAvatar(
                        name = friend.displayName,
                        size = 20.dp,
                        fontSize = 9.sp,
                        photoUrl = friend.photoUrl,
                    )
                    Text(
                        text = friend.displayName,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 140.dp),
                    )
                    if (onRemove != null) {
                        val removeDesc = feed.tagFriendsRemoveChipDesc(friend.displayName)
                        Box(
                            modifier = Modifier
                                .size(19.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .clickable(
                                    enabled = enabled,
                                    role = Role.Button,
                                    onClickLabel = removeDesc,
                                    onClick = { onRemove(friend) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = removeDesc,
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Strip chip ringkas topik/kategori olahraga pada composer:
 * interaktif (dengan tombol hapus `×`) untuk Create Post dan read-only (`onRemoveTopic == null`) untuk Edit Post.
 */
@Composable
fun PostComposerTopicsStrip(
    topics: List<String>,
    enabled: Boolean = true,
    onRemoveTopic: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val cleanTopics = remember(topics) {
        topics.map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
    }
    if (cleanTopics.isEmpty()) return
    val strings = LocalAppStrings.current
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(cleanTopics, key = { "composer_topic:${it.lowercase()}" }) { topic ->
            val localized = localizedPostCategoryLabel(topic, strings)
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = ComposerPanelSurface,
                border = BorderStroke(1.dp, HomeBlue.copy(alpha = 0.85f)),
            ) {
                Row(
                    modifier = Modifier.padding(
                        start = 10.dp,
                        end = if (onRemoveTopic != null) 7.dp else 10.dp,
                        top = 5.dp,
                        bottom = 5.dp,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = "#$localized",
                        color = HomeOrange,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (onRemoveTopic != null) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .clickable(
                                    enabled = enabled,
                                    role = Role.Button,
                                    onClick = { onRemoveTopic(topic) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = localized,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(11.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Panel pemilih topik olahraga ringkas yang dapat di-toggle buka/tutup dari *bottom action bar*
 * agar kanvas penulisan caption tetap lapang.
 */
@Composable
fun PostComposerTopicPickerPanel(
    category: String,
    enabled: Boolean,
    onCategoryChange: (String) -> Unit,
    onToggleQuickTag: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val feed = strings.feed
    val activeTags = remember(category) {
        category.split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .toSet()
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ComposerPanelSurface,
        border = BorderStroke(1.dp, ComposerDividerColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = feed.topicInputTitle,
                color = ComposerMutedText,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(HomeNavy)
                    .border(1.dp, ComposerDividerColor, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (category.isEmpty()) {
                    Text(
                        text = feed.topicInputPlaceholder,
                        color = ComposerMutedText.copy(alpha = 0.72f),
                        fontFamily = Poppins,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = category,
                    onValueChange = onCategoryChange,
                    enabled = enabled,
                    singleLine = true,
                    cursorBrush = SolidColor(HomeOrange),
                    textStyle = TextStyle(
                        color = Color.White,
                        fontFamily = Poppins,
                        fontSize = 12.5.sp,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(DefaultPostCategories, key = { "quick_topic:$it" }) { tag ->
                    val isSelected = tag.lowercase() in activeTags
                    Surface(
                        onClick = { onToggleQuickTag(tag) },
                        enabled = enabled,
                        shape = RoundedCornerShape(999.dp),
                        color = if (isSelected) HomeOrange.copy(alpha = 0.22f) else HomeNavy,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) HomeOrange else ComposerDividerColor,
                        ),
                    ) {
                        Text(
                            text = localizedPostCategoryLabel(tag, strings),
                            color = if (isSelected) Color.White else ComposerMutedText,
                            fontFamily = Poppins,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Bilah aksi bawah kompak bergaya X (di atas keyboard) untuk Create Post & Edit Post:
 * tombol Foto opsional, tombol Tag Teman + indikator jumlah, toggle Topik opsional,
 * serta live counter karakter `X/500`.
 */
@Composable
fun PostComposerBottomActionBar(
    captionLength: Int,
    maxCaptionLength: Int = POST_CAPTION_MAX_LENGTH,
    enabled: Boolean = true,
    showPhotoAction: Boolean = true,
    photoCount: Int = 0,
    maxPhotos: Int = POST_MAX_IMAGES,
    onPhotoClick: (() -> Unit)? = null,
    taggedCount: Int = 0,
    onTagFriendsClick: (() -> Unit)? = null,
    showTopicAction: Boolean = false,
    topicCount: Int = 0,
    isTopicPickerExpanded: Boolean = false,
    onTopicClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val feed = LocalAppStrings.current.feed
    val counterSeverity = resolveCaptionCounterSeverity(captionLength, maxCaptionLength)
    val counterColor = when (counterSeverity) {
        CaptionCounterSeverity.NORMAL -> ComposerMutedText.copy(alpha = 0.85f)
        CaptionCounterSeverity.NEAR_LIMIT -> HomeOrange
        CaptionCounterSeverity.AT_OR_OVER_LIMIT -> Color(0xFFFF6B6B)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = HomeNavy,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = 0.8.dp,
                color = ComposerDividerColor,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (showPhotoAction && onPhotoClick != null) {
                    val photoAtLimit = photoCount >= maxPhotos
                    val photoActionEnabled = enabled && !photoAtLimit
                    ComposerToolbarIconAction(
                        icon = Icons.Rounded.Image,
                        contentDescription = feed.composerActionPhotoDesc,
                        badgeText = if (photoCount > 0) "$photoCount/$maxPhotos" else null,
                        highlighted = photoCount > 0,
                        enabled = photoActionEnabled,
                        onClick = onPhotoClick,
                    )
                }

                if (onTagFriendsClick != null) {
                    ComposerToolbarIconAction(
                        icon = Icons.Rounded.PersonAdd,
                        contentDescription = feed.composerActionTagFriendsDesc,
                        badgeText = if (taggedCount > 0) taggedCount.toString() else null,
                        highlighted = taggedCount > 0,
                        enabled = enabled,
                        onClick = onTagFriendsClick,
                    )
                }

                if (showTopicAction && onTopicClick != null) {
                    val topicActive = isTopicPickerExpanded || topicCount > 0
                    val topicLabel = if (topicCount > 0) {
                        "${feed.composerTopicToggleLabel} ($topicCount)"
                    } else {
                        feed.composerTopicToggleLabel
                    }
                    Surface(
                        onClick = onTopicClick,
                        enabled = enabled,
                        shape = RoundedCornerShape(999.dp),
                        color = if (topicActive) HomeOrange.copy(alpha = 0.16f) else Color.Transparent,
                        border = BorderStroke(
                            1.dp,
                            if (topicActive) HomeOrange.copy(alpha = 0.65f) else ComposerDividerColor,
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .semantics { contentDescription = feed.composerActionTopicDesc },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tag,
                                contentDescription = null,
                                tint = if (topicActive) HomeOrange else ComposerMutedText,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = topicLabel,
                                color = if (topicActive) Color.White else ComposerMutedText,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                Text(
                    text = "$captionLength/$maxCaptionLength",
                    color = counterColor,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    fontWeight = if (counterSeverity == CaptionCounterSeverity.NORMAL) {
                        FontWeight.Medium
                    } else {
                        FontWeight.SemiBold
                    },
                    modifier = Modifier.padding(end = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun ComposerToolbarIconAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    badgeText: String?,
    highlighted: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val tint = when {
        !enabled -> ComposerMutedText.copy(alpha = 0.35f)
        highlighted -> HomeOrange
        else -> HomeOrange.copy(alpha = 0.9f)
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (highlighted && enabled) HomeOrange.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick,
            )
            .padding(horizontal = 9.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(21.dp),
        )
        if (!badgeText.isNullOrBlank()) {
            Text(
                text = badgeText,
                color = if (enabled) HomeOrange else ComposerMutedText.copy(alpha = 0.45f),
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun KuyPostSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = LocalAppStrings.current.feed.searchBarPlaceholder,
) {
    val feed = LocalAppStrings.current.feed
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodySmall.copy(
            color = HomeText,
            fontSize = 12.sp,
        ),
        cursorBrush = SolidColor(HomeOrange),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        decorationBox = { innerTextField ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = HomeNavy,
                border = BorderStroke(1.dp, KuyButton),
            ) {
                Row(
                    Modifier
                        .fillMaxSize()
                        .padding(start = 18.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                placeholder,
                                color = HomeText.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                            )
                        }
                        innerTextField()
                    }
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onSearch),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_baseline_search),
                            contentDescription = feed.searchPostsDesc,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        },
    )
}

@Composable
fun ReportPostDialog(
    authorName: String,
    submitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (PostReportReason, String) -> Unit,
) {
    val strings = LocalAppStrings.current
    val feed = strings.feed
    var selectedReason by remember { mutableStateOf<PostReportReason?>(null) }
    var detail by remember { mutableStateOf("") }
    val requiresDetail = selectedReason == PostReportReason.OTHER
    val canSubmit = !submitting &&
        selectedReason != null &&
        (!requiresDetail || detail.trim().isNotEmpty())

    AlertDialog(
        onDismissRequest = { if (!submitting) onDismiss() },
        containerColor = Color(0xFF16324F),
        titleContentColor = HomeText,
        textContentColor = HomeText,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = null,
                    tint = HomeOrange,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = feed.reportSheetTitle,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = feed.reportDialogDescription(authorName),
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    color = HomeText.copy(alpha = 0.8f),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    PostReportReason.entries.forEach { reason ->
                        val selected = selectedReason == reason
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) HomeOrange.copy(alpha = 0.14f) else Color.Transparent,
                                )
                                .selectable(
                                    selected = selected,
                                    enabled = !submitting,
                                    role = Role.RadioButton,
                                    onClick = { selectedReason = reason },
                                )
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = null,
                                enabled = !submitting,
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = HomeOrange,
                                    unselectedColor = HomeText.copy(alpha = 0.65f),
                                ),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = reason.localizedLabel(strings),
                                fontFamily = Poppins,
                                fontSize = 13.sp,
                                color = if (selected) HomeText else HomeText.copy(alpha = 0.9f),
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = detail,
                    onValueChange = { next ->
                        if (next.length <= MAX_POST_REPORT_DETAIL_LENGTH) {
                            detail = next
                        }
                    },
                    enabled = !submitting,
                    label = {
                        Text(
                            text = if (requiresDetail) {
                                feed.reportDetailRequiredLabel
                            } else {
                                feed.reportDetailOptionalLabel
                            },
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                        )
                    },
                    supportingText = {
                        Text(
                            text = "${detail.length}/$MAX_POST_REPORT_DETAIL_LENGTH",
                            fontFamily = Poppins,
                            fontSize = 11.sp,
                            color = HomeText.copy(alpha = 0.65f),
                        )
                    },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HomeOrange,
                        unfocusedBorderColor = HomeText.copy(alpha = 0.35f),
                        focusedTextColor = HomeText,
                        unfocusedTextColor = HomeText,
                        focusedLabelColor = HomeOrange,
                        unfocusedLabelColor = HomeText.copy(alpha = 0.7f),
                        cursorColor = HomeOrange,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        color = KuyError,
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSubmit,
                onClick = { selectedReason?.let { onSubmit(it, detail.trim()) } },
            ) {
                if (submitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = HomeOrange,
                    )
                } else {
                    Text(
                        text = feed.reportSubmitButton,
                        color = if (canSubmit) HomeOrange else HomeText.copy(alpha = 0.4f),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !submitting,
                onClick = onDismiss,
            ) {
                Text(
                    text = strings.common.cancel,
                    color = HomeText.copy(alpha = 0.8f),
                    fontFamily = Poppins,
                )
            }
        },
    )
}

@Preview(name = "HomePostCard Gaya X (Opsi A)", showBackground = true, widthDp = 393, heightDp = 900)
@Composable
private fun HomePostCardXStylePreview() {
    OlahragaKuyTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(HomeNavy),
        ) {
            // 1. Contoh post text-only singkat (Adaptive Typography 15.5.sp / 22.sp)
            HomePostCard(
                post = PostUiModel(
                    id = "preview-x-1",
                    authorId = "uid-1",
                    authorName = "Raka Pratama",
                    authorDisplayName = "Raka Pratama",
                    authorUsername = "raka.lari",
                    time = "12 menit yang lalu",
                    compactTimeLabel = "12m",
                    caption = "Lari santai 3 km sore ini, ritme pelan saja yang penting konsisten!",
                    category = "Lari",
                    taggedNames = listOf("Evan"),
                    taggedFriends = listOf(FollowingFriend("u-evan", "Evan", username = "evan_run")),
                    likesCount = 8L,
                    commentsCount = 3L,
                    sharesCount = 1L,
                ),
                isLiked = true,
                onAction = {},
                onCommentClick = {},
                onLikeClick = {},
                onShareClick = {},
                onTaggedFriendClick = { _, _ -> },
            )
            // 2. Contoh post multi-foto (caption standar 14.sp / 20.sp + carousel 3 foto)
            HomePostCard(
                post = PostUiModel(
                    id = "preview-x-2",
                    authorId = "uid-2",
                    authorName = "Budi Siregar",
                    authorDisplayName = "Budi Siregar",
                    authorUsername = "budi_sehat",
                    time = "4 Des",
                    compactTimeLabel = "4 Des",
                    caption = "Olahraga bareng pagi ini seru banget, semua semangat sampai akhir sesi!",
                    imageUrl = "preview://local-photo-1",
                    imageUrls = listOf(
                        "preview://local-photo-1",
                        "preview://local-photo-2",
                        "preview://local-photo-3",
                    ),
                    category = "Foto Orang, Kardio",
                    taggedNames = listOf("Evan", "Farel", "Nadia", "Bima", "Dina"),
                    taggedFriends = listOf(
                        FollowingFriend("u-evan", "Evan", username = "evan_run"),
                        FollowingFriend("u-farel", "Farel", username = "farel.fit"),
                        FollowingFriend("u-nadia", "Nadia", username = "nadia_k"),
                        FollowingFriend("u-bima", "Bima", username = "bima_gym"),
                        FollowingFriend("u-dina", "Dina", username = "dina.yoga"),
                    ),
                    likesCount = 19L,
                    commentsCount = 5L,
                    sharesCount = 2L,
                ),
                onAction = {},
                onCommentClick = {},
                onLikeClick = {},
                onTaggedFriendClick = { _, _ -> },
            )
            // 3. Contoh post text-only panjang (> 3 baris -> terpotong + "Lihat selengkapnya")
            HomePostCard(
                post = PostUiModel(
                    id = "preview-x-3",
                    authorId = "uid-3",
                    authorName = "Nadia Kusuma",
                    authorDisplayName = "Nadia Kusuma",
                    authorUsername = "nadia_fit",
                    time = "2 jam yang lalu",
                    compactTimeLabel = "2j",
                    caption = "Hari ini mulai kebiasaan baru yang lebih tenang: pemanasan 10 menit, jalan cepat 25 menit keliling taman, lalu pendinginan dan stretching ringan supaya otot tetap nyaman sepanjang minggu tanpa harus mengejar target ekstrem.",
                    likesCount = 4L,
                    commentsCount = 1L,
                ),
                onAction = {},
                onCommentClick = {},
                onLikeClick = {},
                onPostClick = {},
            )
        }
    }
}

@Preview(name = "HomePostCard Gaya X (EN)", showBackground = true, widthDp = 393, heightDp = 900)
@Composable
private fun HomePostCardXStyleEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(HomeNavy),
        ) {
            HomePostCard(
                post = PostUiModel(
                    id = "preview-en-1",
                    authorId = "uid-1",
                    authorName = "Raka Pratama",
                    authorDisplayName = "Raka Pratama",
                    authorUsername = "raka.lari",
                    time = "Baru saja",
                    compactTimeLabel = "Baru",
                    caption = "Easy 3 km jog this afternoon, slow pace and staying consistent!",
                    category = "Olahraga Pagi",
                    taggedNames = listOf("Evan"),
                    taggedFriends = listOf(FollowingFriend("u-evan", "Evan", username = "evan_run")),
                    likesCount = 8L,
                    commentsCount = 3L,
                    sharesCount = 1L,
                ),
                isLiked = true,
                onAction = {},
                onCommentClick = {},
                onLikeClick = {},
                onShareClick = {},
                onTaggedFriendClick = { _, _ -> },
            )
            HomePostCard(
                post = PostUiModel(
                    id = "preview-en-2",
                    authorId = "uid-2",
                    authorName = "Budi Siregar",
                    authorDisplayName = "Budi Siregar",
                    authorUsername = "budi_sehat",
                    time = "4 Des",
                    compactTimeLabel = "4 Des",
                    caption = "Morning workout session with friends was awesome, everyone kept going!",
                    imageUrl = "preview://local-photo-1",
                    imageUrls = listOf(
                        "preview://local-photo-1",
                        "preview://local-photo-2",
                        "preview://local-photo-3",
                    ),
                    category = "Foto Orang, Kardio",
                    taggedNames = listOf("Evan", "Farel", "Nadia", "Bima", "Dina"),
                    taggedFriends = listOf(
                        FollowingFriend("u-evan", "Evan", username = "evan_run"),
                        FollowingFriend("u-farel", "Farel", username = "farel.fit"),
                        FollowingFriend("u-nadia", "Nadia", username = "nadia_k"),
                        FollowingFriend("u-bima", "Bima", username = "bima_gym"),
                        FollowingFriend("u-dina", "Dina", username = "dina.yoga"),
                    ),
                    likesCount = 19L,
                    commentsCount = 5L,
                    sharesCount = 2L,
                ),
                onAction = {},
                onCommentClick = {},
                onLikeClick = {},
                onTaggedFriendClick = { _, _ -> },
            )
            HomePostCard(
                post = PostUiModel(
                    id = "preview-en-3",
                    authorId = "uid-3",
                    authorName = "Nadia Kusuma",
                    authorDisplayName = "Nadia Kusuma",
                    authorUsername = "nadia_fit",
                    time = "2 jam yang lalu",
                    compactTimeLabel = "2j",
                    caption = "Starting a calmer new habit today: 10 minutes warm-up, 25 minutes brisk walk around the park, then light cool-down stretches so muscles stay comfortable all week without chasing extreme targets.",
                    likesCount = 4L,
                    commentsCount = 1L,
                ),
                onAction = {},
                onCommentClick = {},
                onLikeClick = {},
                onPostClick = {},
            )
        }
    }
}

@Preview(name = "Dialog Laporkan Postingan", showBackground = true, widthDp = 393, heightDp = 700)
@Composable
private fun ReportPostDialogPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy),
        ) {
            ReportPostDialog(
                authorName = "SayurOlahraga",
                submitting = false,
                errorMessage = null,
                onDismiss = {},
                onSubmit = { _, _ -> },
            )
        }
    }
}

@Preview(name = "Report Post Dialog (EN)", showBackground = true, widthDp = 393, heightDp = 700)
@Composable
private fun ReportPostDialogEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy),
        ) {
            ReportPostDialog(
                authorName = "SayurOlahraga",
                submitting = false,
                errorMessage = null,
                onDismiss = {},
                onSubmit = { _, _ -> },
            )
        }
    }
}
