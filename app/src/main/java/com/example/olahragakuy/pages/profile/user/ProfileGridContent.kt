package com.example.olahragakuy.pages.profile.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.profile
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme

private val GridTilePlaceholderBg = Color(0xFF13263B)
private val GridPreviewTilePalette = listOf(
    Color(0xFF1F3C5C) to Color(0xFF10253B),
    Color(0xFF284D63) to Color(0xFF142A3E),
    Color(0xFF334366) to Color(0xFF16243E),
    Color(0xFF1F4B57) to Color(0xFF0F2632),
    Color(0xFF423859) to Color(0xFF1B1C36),
    Color(0xFF3B4D42) to Color(0xFF162823),
)

@Composable
internal fun ProfileGridContent(
    posts: List<UserPost>,
    onPostClick: (UserPost) -> Unit,
    modifier: Modifier = Modifier,
    tagged: Boolean = false,
    emptyMessage: String? = null,
    gridState: LazyGridState = rememberLazyGridState(),
    header: @Composable () -> Unit = {},
) {
    val isPreview = LocalInspectionMode.current
    val profileStrings = LocalAppStrings.current.profile
    val photoPosts = remember(posts) { filterPhotoGridPosts(posts) }
    val resolvedEmptyMessage = emptyMessage ?: if (tagged) {
        profileStrings.emptyTaggedPostsMessage
    } else {
        profileStrings.emptyPhotosMessage
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        state = gridState,
        modifier = modifier.background(HomeNavy),
        horizontalArrangement = Arrangement.spacedBy(1.5.dp),
        verticalArrangement = Arrangement.spacedBy(1.5.dp),
        contentPadding = PaddingValues(top = 0.dp, bottom = 28.dp),
    ) {
        item(
            key = "profile_grid_header",
            span = { GridItemSpan(maxLineSpan) },
        ) {
            header()
        }

        if (photoPosts.isEmpty()) {
            item(
                key = "profile_grid_empty",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 56.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            tint = HomeText.copy(alpha = 0.35f),
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            text = resolvedEmptyMessage,
                            color = HomeText.copy(alpha = 0.62f),
                            fontFamily = Poppins,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(
                items = photoPosts,
                key = { it.documentId },
            ) { post ->
                val postDesc = post.caption.ifBlank { profileStrings.statPostsLabel }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RectangleShape)
                        .background(GridTilePlaceholderBg)
                        .clickable { onPostClick(post) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (isPreview) {
                        val gradientPair = GridPreviewTilePalette[
                            post.id.coerceAtLeast(0) % GridPreviewTilePalette.size
                        ]
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(gradientPair.first, gradientPair.second),
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Photo,
                                contentDescription = postDesc,
                                tint = Color.White.copy(alpha = 0.45f),
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    } else {
                        AsyncImage(
                            model = post.imageUrl,
                            contentDescription = postDesc,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Grid Foto Profil 3 Kolom (ID)", showBackground = true, widthDp = 393, heightDp = 380)
@Composable
private fun ProfilePhotoGridIdPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        val mixedPosts = listOf(
            // Post text-only (wajib tidak tampil di grid foto)
            UserPost(id = 1, caption = "Lari pagi 3 km tanpa foto", time = "1 jam lalu", imageUrl = null),
            UserPost(id = 2, caption = "Stretching di rumah", time = "2 jam lalu", imageUrl = "   "),
            // Post bergambar (wajib tampil di grid 3 kolom rapat)
            UserPost(id = 3, caption = "Jogging di taman", time = "3 jam lalu", imageUrl = "https://example.com/1.jpg"),
            UserPost(id = 4, caption = "Bulu tangkis sore", time = "1 hari lalu", imageUrl = "https://example.com/2.jpg"),
            UserPost(id = 5, caption = "Sepeda santai", time = "2 hari lalu", imageUrl = "https://example.com/3.jpg"),
            UserPost(id = 6, caption = "Yoga pagi", time = "3 hari lalu", imageUrl = "https://example.com/4.jpg"),
            UserPost(id = 7, caption = "Renang ringan", time = "4 hari lalu", imageUrl = "https://example.com/5.jpg"),
            UserPost(id = 8, caption = "Jalan cepat sore", time = "5 hari lalu", imageUrl = "https://example.com/6.jpg"),
        )
        ProfileGridContent(
            posts = mixedPosts,
            onPostClick = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Preview(name = "Profile Photo Grid Empty (EN)", showBackground = true, widthDp = 393, heightDp = 260)
@Composable
private fun ProfilePhotoGridEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        ProfileGridContent(
            posts = listOf(
                UserPost(id = 1, caption = "Text-only update", time = "1h ago", imageUrl = null),
            ),
            onPostClick = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}
