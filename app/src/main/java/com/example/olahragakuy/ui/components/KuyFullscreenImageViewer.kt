package com.example.olahragakuy.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.olahragakuy.R
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.feed
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import kotlin.math.abs

const val IMAGE_VIEWER_MIN_SCALE = 1f
const val IMAGE_VIEWER_MAX_SCALE = 4f
const val IMAGE_VIEWER_DOUBLE_TAP_SCALE = 2.5f

private const val SWIPE_DISMISS_SCALE_TOLERANCE = 1.01f
private const val SCRIM_MIN_ALPHA = 0.25f
private const val SCRIM_ALPHA_RANGE = 0.75f

/** Membatasi skala zoom gambar pada rentang `[minScale, maxScale]`. */
fun clampImageViewerScale(
    scale: Float,
    minScale: Float = IMAGE_VIEWER_MIN_SCALE,
    maxScale: Float = IMAGE_VIEWER_MAX_SCALE,
): Float {
    if (scale.isNaN()) return minScale
    val safeMax = maxOf(minScale, maxScale)
    return scale.coerceIn(minScale, safeMax)
}

/**
 * Mengubah skala zoom saat double-tap:
 * - Jika sedang di-zoom (`currentScale > 1f + epsilon`), kembalikan ke `1f`.
 * - Jika masih di skala normal, zoom ke [zoomedScale] (`2.5f`).
 */
fun toggleDoubleTapZoomScale(
    currentScale: Float,
    zoomedScale: Float = IMAGE_VIEWER_DOUBLE_TAP_SCALE,
    epsilon: Float = 0.05f,
): Float = if (currentScale > IMAGE_VIEWER_MIN_SCALE + epsilon) {
    IMAGE_VIEWER_MIN_SCALE
} else {
    clampImageViewerScale(zoomedScale)
}

/**
 * Membatasi offset pan `(offsetX, offsetY)` agar gambar tidak keluar terlalu jauh dari viewport.
 * Saat `scale <= 1.01f` atau ukuran viewport `<= 0f`, selalu mengembalikan `(0f, 0f)`.
 */
fun clampImagePanOffset(
    offsetX: Float,
    offsetY: Float,
    scale: Float,
    viewportWidthPx: Float,
    viewportHeightPx: Float,
): Pair<Float, Float> {
    if (scale <= SWIPE_DISMISS_SCALE_TOLERANCE || viewportWidthPx <= 0f || viewportHeightPx <= 0f) {
        return 0f to 0f
    }
    val maxX = ((viewportWidthPx * (scale - IMAGE_VIEWER_MIN_SCALE)) / 2f).coerceAtLeast(0f)
    val maxY = ((viewportHeightPx * (scale - IMAGE_VIEWER_MIN_SCALE)) / 2f).coerceAtLeast(0f)
    return offsetX.coerceIn(-maxX, maxX) to offsetY.coerceIn(-maxY, maxY)
}

/** Swipe-down untuk menutup viewer hanya aktif saat gambar belum di-zoom (`scale <= 1.01f`). */
fun canSwipeDownToDismiss(scale: Float): Boolean = scale <= SWIPE_DISMISS_SCALE_TOLERANCE

/** Swipe horizontal antar-halaman pager hanya aktif saat gambar berada di skala normal (`<= 1.05f`). */
fun canSwipePagerAtScale(
    scale: Float,
    maxScaleForSwipe: Float = 1.05f,
): Boolean = scale <= maxScaleForSwipe

/** Menjamin halaman awal viewer berada pada indeks valid `0 until pageCount`. */
fun coerceViewerInitialPage(
    initialPage: Int,
    pageCount: Int,
): Int = if (pageCount <= 0) 0 else initialPage.coerceIn(0, pageCount - 1)

/** Menentukan apakah pelepasan jari pada swipe-down harus menutup viewer. */
fun shouldDismissImageViewer(
    scale: Float,
    dragOffsetY: Float,
    thresholdPx: Float,
): Boolean = canSwipeDownToDismiss(scale) && thresholdPx > 0f && dragOffsetY >= thresholdPx

/** Menghitung opasitas latar hitam (`1f` → `0.25f`) secara progresif saat swipe-down. */
fun computeViewerScrimAlpha(
    scale: Float,
    dragOffsetY: Float,
    maxDragDistancePx: Float,
): Float {
    if (!canSwipeDownToDismiss(scale) || dragOffsetY <= 0f || maxDragDistancePx <= 0f) {
        return 1f
    }
    return (1f - (dragOffsetY / maxDragDistancePx) * SCRIM_ALPHA_RANGE)
        .coerceIn(SCRIM_MIN_ALPHA, 1f)
}

/**
 * Overload kompatibel mundur untuk penampil 1 foto layar penuh.
 * Mendelegasikan langsung ke overload multi-foto dengan `imageUrls = listOf(imageUrl)`.
 */
@Composable
fun KuyFullscreenImageViewer(
    imageUrl: String,
    caption: String = "",
    isLiked: Boolean = false,
    likesCount: Int = 0,
    commentsCount: Int = 0,
    sharesCount: Int = 0,
    onDismiss: () -> Unit,
    onLikeClick: (() -> Unit)? = null,
    onCommentClick: (() -> Unit)? = null,
    onShareClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    KuyFullscreenImageViewer(
        imageUrls = listOf(imageUrl),
        initialPage = 0,
        caption = caption,
        isLiked = isLiked,
        likesCount = likesCount,
        commentsCount = commentsCount,
        sharesCount = sharesCount,
        onDismiss = onDismiss,
        onLikeClick = onLikeClick,
        onCommentClick = onCommentClick,
        onShareClick = onShareClick,
        modifier = modifier,
    )
}

/**
 * Overlay penampil foto layar penuh bergaya X untuk Home, Search, Profile, dan PostDetail.
 * Mendukung 1..5 foto dengan `HorizontalPager` (swipe kiri/kanan pada skala normal),
 * pinch-to-zoom (`1f..4f`), double-tap zoom (`1f ↔ 2.5f`), pan ter-clamp,
 * swipe-down untuk menutup pada skala `1f`, serta single-tap untuk toggle chrome.
 */
@Composable
fun KuyFullscreenImageViewer(
    imageUrls: List<String>,
    initialPage: Int = 0,
    caption: String = "",
    isLiked: Boolean = false,
    likesCount: Int = 0,
    commentsCount: Int = 0,
    sharesCount: Int = 0,
    onDismiss: () -> Unit,
    onLikeClick: (() -> Unit)? = null,
    onCommentClick: (() -> Unit)? = null,
    onShareClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val safeUrls = remember(imageUrls) {
        imageUrls.map { it.trim() }.filter { it.isNotEmpty() }
    }
    if (safeUrls.isEmpty()) return

    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val feedStrings = LocalAppStrings.current.feed
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    val safeInitialPage = coerceViewerInitialPage(initialPage, safeUrls.size)
    val pagerState = rememberPagerState(
        initialPage = safeInitialPage,
        pageCount = { safeUrls.size },
    )

    var scale by remember(safeUrls) { mutableFloatStateOf(IMAGE_VIEWER_MIN_SCALE) }
    var panOffset by remember(safeUrls) { mutableStateOf(Offset.Zero) }
    var dragOffsetY by remember(safeUrls) { mutableFloatStateOf(0f) }
    var showChrome by remember(safeUrls) { mutableStateOf(true) }
    var isGesturing by remember(safeUrls) { mutableStateOf(false) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(pagerState.currentPage) {
        isGesturing = false
        scale = IMAGE_VIEWER_MIN_SCALE
        panOffset = Offset.Zero
        dragOffsetY = 0f
    }

    BackHandler(enabled = true) {
        currentOnDismiss()
    }

    val dismissThresholdPx = with(density) { 120.dp.toPx() }
    val minMaxDragPx = with(density) { 280.dp.toPx() }
    val maxDragDistancePx = (viewportSize.height.toFloat() * 0.45f).coerceAtLeast(minMaxDragPx)

    val animatedScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = if (isGesturing) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "imageViewerScale",
    )
    val animatedTranslationX by animateFloatAsState(
        targetValue = if (canSwipeDownToDismiss(scale)) 0f else panOffset.x,
        animationSpec = if (isGesturing) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "imageViewerTranslationX",
    )
    val animatedTranslationY by animateFloatAsState(
        targetValue = if (canSwipeDownToDismiss(scale)) dragOffsetY else panOffset.y,
        animationSpec = if (isGesturing) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "imageViewerTranslationY",
    )

    val scrimAlpha = computeViewerScrimAlpha(
        scale = scale,
        dragOffsetY = if (isGesturing) dragOffsetY else animatedTranslationY,
        maxDragDistancePx = maxDragDistancePx,
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = scrimAlpha))
            .onSizeChanged { viewportSize = it },
        contentAlignment = Alignment.Center,
    ) {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = canSwipePagerAtScale(scale),
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val pageUrl = safeUrls[page]
            val isCurrentPage = page == pagerState.currentPage
            var isImageLoading by remember(pageUrl) { mutableStateOf(!isPreview) }
            var isImageError by remember(pageUrl) { mutableStateOf(false) }

            val pageScale = if (isCurrentPage) animatedScale else IMAGE_VIEWER_MIN_SCALE
            val pageTranslationX = if (isCurrentPage) animatedTranslationX else 0f
            val pageTranslationY = if (isCurrentPage) animatedTranslationY else 0f

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(pageUrl, page) {
                        detectTapGestures(
                            onTap = {
                                showChrome = !showChrome
                            },
                            onDoubleTap = {
                                if (page != pagerState.currentPage) return@detectTapGestures
                                isGesturing = false
                                val nextScale = toggleDoubleTapZoomScale(scale)
                                scale = nextScale
                                dragOffsetY = 0f
                                if (canSwipeDownToDismiss(nextScale)) {
                                    panOffset = Offset.Zero
                                } else {
                                    val (clampedX, clampedY) = clampImagePanOffset(
                                        offsetX = panOffset.x,
                                        offsetY = panOffset.y,
                                        scale = nextScale,
                                        viewportWidthPx = viewportSize.width.toFloat(),
                                        viewportHeightPx = viewportSize.height.toFloat(),
                                    )
                                    panOffset = Offset(clampedX, clampedY)
                                }
                            },
                        )
                    }
                    .pointerInput(pageUrl, page) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            val touchSlop = viewConfiguration.touchSlop
                            var gestureStarted = false
                            var isSwipingDown = false
                            var isHorizontalPagerDrag = false
                            var accumulatedDx = 0f
                            var accumulatedDy = 0f

                            try {
                                do {
                                    val event = awaitPointerEvent()
                                    val activeChanges = event.changes.filter { it.pressed }
                                    if (activeChanges.isEmpty()) break
                                    if (page != pagerState.currentPage) break

                                    val pressedCount = activeChanges.size
                                    if (pressedCount >= 2) {
                                        // Multi-touch pinch zoom + pan
                                        val zoomChange = event.calculateZoom()
                                        val panChange = event.calculatePan()
                                        val nextScale = clampImageViewerScale(scale * zoomChange)
                                        val (clampedX, clampedY) = clampImagePanOffset(
                                            offsetX = panOffset.x + panChange.x,
                                            offsetY = panOffset.y + panChange.y,
                                            scale = nextScale,
                                            viewportWidthPx = viewportSize.width.toFloat(),
                                            viewportHeightPx = viewportSize.height.toFloat(),
                                        )
                                        gestureStarted = true
                                        isSwipingDown = false
                                        isHorizontalPagerDrag = false
                                        isGesturing = true
                                        scale = nextScale
                                        panOffset = Offset(clampedX, clampedY)
                                        dragOffsetY = 0f
                                        activeChanges.forEach { change ->
                                            if (change.positionChanged()) change.consume()
                                        }
                                    } else {
                                        val panChange = event.calculatePan()
                                        accumulatedDx += panChange.x
                                        accumulatedDy += panChange.y

                                        if (!canSwipeDownToDismiss(scale)) {
                                            // Pan saat gambar sedang di-zoom
                                            if (!gestureStarted &&
                                                (abs(accumulatedDx) > touchSlop || abs(accumulatedDy) > touchSlop)
                                            ) {
                                                gestureStarted = true
                                                isGesturing = true
                                            }
                                            if (gestureStarted) {
                                                val (clampedX, clampedY) = clampImagePanOffset(
                                                    offsetX = panOffset.x + panChange.x,
                                                    offsetY = panOffset.y + panChange.y,
                                                    scale = scale,
                                                    viewportWidthPx = viewportSize.width.toFloat(),
                                                    viewportHeightPx = viewportSize.height.toFloat(),
                                                )
                                                panOffset = Offset(clampedX, clampedY)
                                                dragOffsetY = 0f
                                                activeChanges.forEach { change ->
                                                    if (change.positionChanged()) change.consume()
                                                }
                                            }
                                        } else {
                                            // Biarkan swipe horizontal diteruskan ke HorizontalPager
                                            if (!isSwipingDown && !isHorizontalPagerDrag) {
                                                if (abs(accumulatedDx) > touchSlop &&
                                                    abs(accumulatedDx) > abs(accumulatedDy)
                                                ) {
                                                    isHorizontalPagerDrag = true
                                                } else if (accumulatedDy > touchSlop &&
                                                    abs(accumulatedDy) > abs(accumulatedDx)
                                                ) {
                                                    isSwipingDown = true
                                                    gestureStarted = true
                                                    isGesturing = true
                                                }
                                            }
                                            if (isSwipingDown) {
                                                dragOffsetY = (dragOffsetY + panChange.y).coerceAtLeast(0f)
                                                activeChanges.forEach { change ->
                                                    if (change.positionChanged()) change.consume()
                                                }
                                            }
                                        }
                                    }
                                } while (event.changes.any { it.pressed })
                            } finally {
                                if (isSwipingDown) {
                                    if (shouldDismissImageViewer(scale, dragOffsetY, dismissThresholdPx)) {
                                        currentOnDismiss()
                                    } else {
                                        isGesturing = false
                                        dragOffsetY = 0f
                                    }
                                } else if (gestureStarted) {
                                    isGesturing = false
                                    if (canSwipeDownToDismiss(scale)) {
                                        scale = IMAGE_VIEWER_MIN_SCALE
                                        panOffset = Offset.Zero
                                    }
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                // Konten Foto Utama (aman di @Preview lewat LocalInspectionMode)
                if (isPreview) {
                    PreviewSamplePhoto(
                        pageIndex = page,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 5f)
                            .graphicsLayer {
                                scaleX = pageScale
                                scaleY = pageScale
                                translationX = pageTranslationX
                                translationY = pageTranslationY
                            },
                    )
                } else {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(pageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = feedStrings.imageViewerImageDesc,
                        contentScale = ContentScale.Fit,
                        onLoading = {
                            isImageLoading = true
                            isImageError = false
                        },
                        onSuccess = {
                            isImageLoading = false
                            isImageError = false
                        },
                        onError = {
                            isImageLoading = false
                            isImageError = true
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = pageScale
                                scaleY = pageScale
                                translationX = pageTranslationX
                                translationY = pageTranslationY
                            },
                    )
                }

                if (isImageLoading && !isPreview) {
                    CircularProgressIndicator(
                        color = HomeOrange,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(32.dp),
                    )
                }

                if (isImageError && !isPreview) {
                    Text(
                        text = feedStrings.postPhotoLoadFailed,
                        color = Color.White.copy(alpha = 0.78f),
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                    )
                }
            }
        }

        val chromeVisible = showChrome && dragOffsetY <= 1f

        // Chrome Atas: Tombol Tutup (×) di kiri atas + Indikator halaman ("2 / 3") di tengah bila >1 foto
        AnimatedVisibility(
            visible = chromeVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable(
                            role = Role.Button,
                            onClickLabel = feedStrings.imageViewerCloseDesc,
                            onClick = onDismiss,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = feedStrings.imageViewerCloseDesc,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }

                if (safeUrls.size > 1) {
                    val currentPageNumber = pagerState.currentPage + 1
                    val positionDesc = feedStrings.formatPhotoPosition(currentPageNumber, safeUrls.size)
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.58f))
                            .semantics {
                                contentDescription = positionDesc
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "$currentPageNumber / ${safeUrls.size}",
                            color = Color.White,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            lineHeight = 16.sp,
                        )
                    }
                }
            }
        }

        // Chrome Bawah Ala X: Gradien gelap halus + cuplikan caption + aksi Like / Komentar / Share
        AnimatedVisibility(
            visible = chromeVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.72f),
                                Color.Black.copy(alpha = 0.92f),
                            ),
                        ),
                    )
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 12.dp),
            ) {
                val cleanCaption = caption.trim()
                if (cleanCaption.isNotEmpty()) {
                    Text(
                        text = cleanCaption,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(10.dp))
                }

                val inactiveTint = Color.White.copy(alpha = 0.86f)
                val likeTint = if (isLiked) HomeOrange else inactiveTint

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ViewerActionStatButton(
                        iconRes = if (isLiked) R.drawable.ic_likes else R.drawable.ic_like,
                        contentDescription = if (isLiked) {
                            feedStrings.imageViewerUnlikeDesc
                        } else {
                            feedStrings.imageViewerLikeDesc
                        },
                        count = likesCount,
                        tint = likeTint,
                        onClick = onLikeClick,
                    )
                    ViewerActionStatButton(
                        iconRes = R.drawable.ic_comment,
                        contentDescription = feedStrings.imageViewerCommentDesc,
                        count = commentsCount,
                        tint = inactiveTint,
                        onClick = onCommentClick,
                    )
                    ViewerActionStatButton(
                        iconRes = R.drawable.ic_share,
                        contentDescription = feedStrings.imageViewerShareDesc,
                        count = sharesCount,
                        tint = inactiveTint,
                        onClick = onShareClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun ViewerActionStatButton(
    iconRes: Int,
    contentDescription: String,
    count: Int,
    tint: Color,
    onClick: (() -> Unit)?,
) {
    Row(
        modifier = Modifier
            .heightIn(min = 40.dp)
            .clip(CircleShape)
            .clickable(
                enabled = onClick != null,
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = { onClick?.invoke() },
            )
            .semantics {
                this.contentDescription = contentDescription
            }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
        if (count > 0) {
            Text(
                text = count.toString(),
                color = tint,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                maxLines = 1,
            )
        }
    }
}

private val ViewerPreviewGradients = listOf(
    listOf(HomeBlue, HomeNavy, Color(0xFF173554)),
    listOf(Color(0xFF284B6E), HomeNavy, Color(0xFF1B3C5E)),
    listOf(Color(0xFF1A3A59), Color(0xFF10243B), Color(0xFF2B5278)),
)

@Composable
private fun PreviewSamplePhoto(
    pageIndex: Int = 0,
    modifier: Modifier = Modifier,
) {
    val colors = ViewerPreviewGradients[pageIndex.coerceAtLeast(0) % ViewerPreviewGradients.size]
    Box(
        modifier = modifier.background(Brush.linearGradient(colors = colors)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(HomeOrange.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.DirectionsRun,
                contentDescription = null,
                tint = HomeOrange,
                modifier = Modifier.size(48.dp),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Previews (ID & EN)
// ---------------------------------------------------------------------------

@Preview(name = "Fullscreen Image Viewer (ID)", widthDp = 393, heightDp = 851, showBackground = true)
@Composable
private fun KuyFullscreenImageViewerIdPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        KuyFullscreenImageViewer(
            imageUrl = "https://example.com/sample-run.jpg",
            caption = "Lari santai 5K pagi ini bareng komunitas pemula! Tetap konsisten tanpa buru-buru mengejar waktu, yang penting badan segar.",
            isLiked = true,
            likesCount = 24,
            commentsCount = 7,
            sharesCount = 3,
            onDismiss = {},
            onLikeClick = {},
            onCommentClick = {},
            onShareClick = {},
        )
    }
}

@Preview(name = "Fullscreen Image Viewer (EN)", widthDp = 393, heightDp = 851, showBackground = true)
@Composable
private fun KuyFullscreenImageViewerEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        KuyFullscreenImageViewer(
            imageUrl = "https://example.com/sample-run.jpg",
            caption = "Easy 5K morning jog with beginner runners today! Focusing on consistency and enjoying every step at our own pace.",
            isLiked = false,
            likesCount = 18,
            commentsCount = 4,
            sharesCount = 2,
            onDismiss = {},
            onLikeClick = {},
            onCommentClick = {},
            onShareClick = {},
        )
    }
}

@Preview(name = "Fullscreen Image Viewer Multi-Foto (ID)", widthDp = 393, heightDp = 851, showBackground = true)
@Composable
private fun KuyFullscreenImageViewerMultiPhotoIdPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        KuyFullscreenImageViewer(
            imageUrls = listOf(
                "https://example.com/sample-run-1.jpg",
                "https://example.com/sample-run-2.jpg",
                "https://example.com/sample-run-3.jpg",
            ),
            initialPage = 1,
            caption = "Dokumentasi lari santai akhir pekan bareng teman-teman pemula: pemanasan, jalan santai, lalu pendinginan bersama.",
            isLiked = true,
            likesCount = 31,
            commentsCount = 9,
            sharesCount = 4,
            onDismiss = {},
            onLikeClick = {},
            onCommentClick = {},
            onShareClick = {},
        )
    }
}

@Preview(name = "Fullscreen Image Viewer Multi-Photo (EN)", widthDp = 393, heightDp = 851, showBackground = true)
@Composable
private fun KuyFullscreenImageViewerMultiPhotoEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        KuyFullscreenImageViewer(
            imageUrls = listOf(
                "https://example.com/sample-run-1.jpg",
                "https://example.com/sample-run-2.jpg",
                "https://example.com/sample-run-3.jpg",
            ),
            initialPage = 1,
            caption = "Weekend beginner run highlights with friends: warm-up, easy jog around the park, and cool-down stretch together.",
            isLiked = false,
            likesCount = 22,
            commentsCount = 6,
            sharesCount = 2,
            onDismiss = {},
            onLikeClick = {},
            onCommentClick = {},
            onShareClick = {},
        )
    }
}
