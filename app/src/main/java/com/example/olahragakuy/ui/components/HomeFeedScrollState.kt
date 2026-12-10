package com.example.olahragakuy.ui.components

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private const val AutoSnapDurationMillis = 180

/**
 * Mengembalikan `true` hanya bila daftar benar-benar memiliki konten yang dapat di-scroll
 * ke depan atau ke belakang. Daftar pendek yang muat di layar (`false`/`false`) tidak scrollable.
 */
fun isListScrollable(
    canScrollForward: Boolean,
    canScrollBackward: Boolean,
): Boolean = canScrollForward || canScrollBackward

/**
 * Menentukan apakah efek scroll-hide Top Bar, Sticky Sub-Header, dan Bottom Bar boleh aktif:
 * harus memiliki konten scrollable dan tidak sedang dikunci ([isLocked]).
 */
fun shouldEnableFeedScrollHide(
    canScrollForward: Boolean,
    canScrollBackward: Boolean,
    isLocked: Boolean = false,
): Boolean = isListScrollable(canScrollForward, canScrollBackward) && !isLocked

/**
 * Menghitung offset sembunyi berikutnya dalam piksel secara 1:1 mengikuti delta tarikan jari.
 * - `deltaY < 0` (scroll ke bawah): offset naik menuju [maxOffsetPx] (bar bersembunyi).
 * - `deltaY > 0` (scroll ke atas): offset turun menuju `0f` (bar muncul kembali).
 */
fun computeNextScrollOffsetPx(
    currentOffsetPx: Float,
    deltaY: Float,
    maxOffsetPx: Float,
): Float {
    if (maxOffsetPx <= 0f) return 0f
    return (currentOffsetPx - deltaY).coerceIn(0f, maxOffsetPx)
}

/** Mengonversi offset tersembunyi piksel menjadi progres terklamp pada rentang `0f..1f`. */
fun computeHiddenProgress(
    offsetPx: Float,
    maxOffsetPx: Float,
): Float {
    if (maxOffsetPx <= 0f) return 0f
    return (offsetPx / maxOffsetPx).coerceIn(0f, 1f)
}

/**
 * Menghitung target progres *auto-snap* (`0f` tampil penuh atau `1f` sembunyi penuh) saat jari
 * dilepas setelah drag/fling selesai:
 * - Jika scroll-hide ditahan (`!isScrollHideEnabled`) atau berada di puncak list (`isAtTop`) -> `0f`.
 * - Jika `hiddenProgress >= threshold` -> `1f` (sembunyi penuh).
 * - Jika `hiddenProgress < threshold` -> `0f` (tampil penuh).
 */
fun computeAutoSnapTargetProgress(
    hiddenProgress: Float,
    isAtTop: Boolean,
    isScrollHideEnabled: Boolean = true,
    threshold: Float = 0.5f,
): Float {
    if (!isScrollHideEnabled || isAtTop) return 0f
    val clampedProgress = hiddenProgress.coerceIn(0f, 1f)
    return if (clampedProgress >= threshold) 1f else 0f
}

/**
 * Menghitung target offset *auto-snap* dalam piksel berdasarkan [currentOffsetPx] dan [scrollRangePx].
 * Mengembalikan `0f` bila [scrollRangePx] <= 0f, sedang di puncak list, atau scroll-hide ditahan.
 */
fun computeAutoSnapTargetOffsetPx(
    currentOffsetPx: Float,
    scrollRangePx: Float,
    isAtTop: Boolean,
    isScrollHideEnabled: Boolean = true,
    threshold: Float = 0.5f,
): Float {
    if (scrollRangePx <= 0f) return 0f
    val progress = computeHiddenProgress(currentOffsetPx, scrollRangePx)
    return computeAutoSnapTargetProgress(
        hiddenProgress = progress,
        isAtTop = isAtTop,
        isScrollHideEnabled = isScrollHideEnabled,
        threshold = threshold,
    ) * scrollRangePx
}

/**
 * Menghitung translasi vertikal (`translationY` dalam piksel) untuk sub-header *sticky*
 * (mis. `SearchSubTabRow` pada layar Pencarian atau Search Inbox pada layar Chat):
 * - Saat `hiddenProgress = 0f` -> `0f` (tepat di bawah Top Bar).
 * - Saat `hiddenProgress = 1f` -> `-topBarContentHeightPx` (bergeser naik tepat sebesar
 *   tinggi konten Top Bar lalu berhenti *sticky* persis di bawah `statusBarsPadding()`).
 */
fun computeStickySubHeaderTranslationYPx(
    hiddenProgress: Float,
    topBarContentHeightPx: Float,
): Float {
    val safeHeight = topBarContentHeightPx.coerceAtLeast(0f)
    val safeProgress = hiddenProgress.coerceIn(0f, 1f)
    return -(safeHeight * safeProgress)
}

/**
 * State & [NestedScrollConnection] untuk efek auto-hide 1:1 + *auto-snap* ala X pada
 * Home Feed, Search Feed, dan Chat Inbox:
 * - [topBarTranslationYPx]: menggeser Top Bar naik keluar layar (`0f` hingga `-topBarHeightPx`).
 * - [stickySubHeaderTranslationYPx]: menggeser sub-header *sticky* naik sebesar tinggi konten Top Bar
 *   (`0f` hingga `-topBarContentHeightPx`) agar berhenti tepat di bawah `statusBarsPadding()`.
 * - [bottomBarTranslationYPx]: menggeser `KuyBottomNavBar` turun keluar layar (`0f` hingga `+bottomBarTotalHeightPx`).
 * - [fabTranslationYPx]: menurunkan FAB `+` mulus 1:1 setinggi konten navbar (`bottomNavContentHeightPx`)
 *   sehingga berhenti tepat `16.dp` di atas `navigationBarsPadding()` saat navbar tersembunyi.
 */
@Stable
class HomeFeedScrollState(
    initialTopBarHeightPx: Float,
    initialBottomBarTotalHeightPx: Float,
    initialBottomNavContentHeightPx: Float,
    initialTopBarContentHeightPx: Float = initialTopBarHeightPx,
    private val coroutineScope: CoroutineScope? = null,
    private val isAtTop: () -> Boolean = { false },
    private val isScrollHideEnabled: () -> Boolean = { true },
) {
    private var topBarHeightPx by mutableFloatStateOf(initialTopBarHeightPx.coerceAtLeast(1f))
    private var topBarContentHeightPxState by mutableFloatStateOf(initialTopBarContentHeightPx.coerceAtLeast(0f))
    private var bottomBarTotalHeightPx by mutableFloatStateOf(initialBottomBarTotalHeightPx.coerceAtLeast(1f))
    private var bottomNavContentHeightPx by mutableFloatStateOf(initialBottomNavContentHeightPx.coerceAtLeast(0f))
    private var snapJob: Job? = null

    /** Offset tersembunyi kumulatif dalam piksel (`0f..scrollRangePx`). */
    var hiddenOffsetPx by mutableFloatStateOf(0f)
        private set

    private val scrollRangePx: Float
        get() = maxOf(topBarHeightPx, bottomNavContentHeightPx).coerceAtLeast(1f)

    /** Tinggi konten Top Bar (di luar inset `statusBarsPadding`) dalam piksel. */
    val topBarContentHeightPx: Float
        get() = topBarContentHeightPxState

    /** Progres tersembunyi bar dalam rentang `0f` (tampil penuh) hingga `1f` (tersembunyi penuh). */
    val hiddenProgress: Float
        get() = computeHiddenProgress(hiddenOffsetPx, scrollRangePx)

    val topBarTranslationYPx: Float
        get() = -topBarHeightPx * hiddenProgress

    val stickySubHeaderTranslationYPx: Float
        get() = computeStickySubHeaderTranslationYPx(
            hiddenProgress = hiddenProgress,
            topBarContentHeightPx = topBarContentHeightPxState,
        )

    val bottomBarTranslationYPx: Float
        get() = bottomBarTotalHeightPx * hiddenProgress

    val fabTranslationYPx: Float
        get() = bottomNavContentHeightPx * hiddenProgress

    fun updateTopBarHeightPx(heightPx: Float) {
        if (heightPx > 0f && heightPx != topBarHeightPx) {
            val previousProgress = hiddenProgress
            topBarHeightPx = heightPx
            hiddenOffsetPx = (previousProgress * scrollRangePx).coerceIn(0f, scrollRangePx)
        }
    }

    fun updateTopBarContentHeightPx(heightPx: Float) {
        if (heightPx >= 0f && heightPx != topBarContentHeightPxState) {
            topBarContentHeightPxState = heightPx
        }
    }

    fun updateBottomBarHeightPx(heightPx: Float) {
        if (heightPx > 0f && heightPx != bottomBarTotalHeightPx) {
            bottomBarTotalHeightPx = heightPx
        }
    }

    fun updateBottomNavContentHeightPx(heightPx: Float) {
        if (heightPx >= 0f && heightPx != bottomNavContentHeightPx) {
            bottomNavContentHeightPx = heightPx
        }
    }

    /** Mengembalikan Top Bar, Sticky Sub-Header, Bottom Bar, dan FAB ke posisi awal tampil penuh. */
    fun reset() {
        snapJob?.cancel()
        snapJob = null
        hiddenOffsetPx = 0f
    }

    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (available.y != 0f) {
                snapJob?.cancel()
                snapJob = null
            }
            if (!isScrollHideEnabled()) {
                if (hiddenOffsetPx != 0f) {
                    hiddenOffsetPx = 0f
                }
                return Offset.Zero
            }
            if (available.y != 0f) {
                hiddenOffsetPx = computeNextScrollOffsetPx(
                    currentOffsetPx = hiddenOffsetPx,
                    deltaY = available.y,
                    maxOffsetPx = scrollRangePx,
                )
            }
            // Jangan menahan konsumsi scroll LazyColumn agar gerakan jari tetap 1:1 mulus.
            return Offset.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            val maxRange = scrollRangePx
            val targetOffset = computeAutoSnapTargetOffsetPx(
                currentOffsetPx = hiddenOffsetPx,
                scrollRangePx = maxRange,
                isAtTop = isAtTop(),
                isScrollHideEnabled = isScrollHideEnabled(),
            )
            if (abs(targetOffset - hiddenOffsetPx) > 0.5f) {
                val scope = coroutineScope
                if (scope != null) {
                    snapJob?.cancel()
                    val startOffset = hiddenOffsetPx
                    snapJob = scope.launch {
                        animate(
                            initialValue = startOffset,
                            targetValue = targetOffset,
                            animationSpec = tween(durationMillis = AutoSnapDurationMillis),
                        ) { value, _ ->
                            hiddenOffsetPx = value.coerceIn(0f, maxRange)
                        }
                    }
                } else {
                    hiddenOffsetPx = targetOffset.coerceIn(0f, maxRange)
                }
            } else if (hiddenOffsetPx != targetOffset) {
                hiddenOffsetPx = targetOffset.coerceIn(0f, maxRange)
            }
            return Velocity.Zero
        }
    }
}

@Composable
fun rememberHomeFeedScrollState(
    topBarContentHeight: Dp = KuyHomeTopBarHeight,
    bottomNavContentHeight: Dp = KuyBottomNavHeight,
    isAtTop: () -> Boolean = { false },
    isScrollHideEnabled: () -> Boolean = { true },
): HomeFeedScrollState {
    val density = LocalDensity.current
    val isPreview = LocalInspectionMode.current
    val coroutineScope = rememberCoroutineScope()
    val latestIsAtTop by rememberUpdatedState(isAtTop)
    val latestIsScrollHideEnabled by rememberUpdatedState(isScrollHideEnabled)
    val statusBarTopPx = if (isPreview) 0f else WindowInsets.statusBars.getTop(density).toFloat()
    val navBarBottomPx = if (isPreview) 0f else WindowInsets.navigationBars.getBottom(density).toFloat()

    val topBarContentPx = with(density) { topBarContentHeight.toPx() }
    val topBarEstimatePx = with(density) { topBarContentHeight.toPx() + 1.dp.toPx() } + statusBarTopPx
    val bottomNavContentPx = with(density) { bottomNavContentHeight.toPx() + 1.dp.toPx() }
    val bottomBarEstimatePx = bottomNavContentPx + navBarBottomPx

    return remember(topBarEstimatePx, bottomBarEstimatePx, bottomNavContentPx, topBarContentPx, coroutineScope) {
        HomeFeedScrollState(
            initialTopBarHeightPx = topBarEstimatePx,
            initialBottomBarTotalHeightPx = bottomBarEstimatePx,
            initialBottomNavContentHeightPx = bottomNavContentPx,
            initialTopBarContentHeightPx = topBarContentPx,
            coroutineScope = coroutineScope,
            isAtTop = { latestIsAtTop() },
            isScrollHideEnabled = { latestIsScrollHideEnabled() },
        )
    }
}
