package com.example.olahragakuy.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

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
 * Menghitung translasi vertikal (`translationY` dalam piksel) untuk sub-header *sticky*
 * (mis. `SearchSubTabRow` pada layar Pencarian):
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
 * State & [NestedScrollConnection] untuk efek auto-hide 1:1 ala X pada Home Feed & Search Feed:
 * - [topBarTranslationYPx]: menggeser `KuyHomeTopBar` naik keluar layar (`0f` hingga `-topBarHeightPx`).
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
) {
    private var topBarHeightPx by mutableFloatStateOf(initialTopBarHeightPx.coerceAtLeast(1f))
    private var topBarContentHeightPxState by mutableFloatStateOf(initialTopBarContentHeightPx.coerceAtLeast(0f))
    private var bottomBarTotalHeightPx by mutableFloatStateOf(initialBottomBarTotalHeightPx.coerceAtLeast(1f))
    private var bottomNavContentHeightPx by mutableFloatStateOf(initialBottomNavContentHeightPx.coerceAtLeast(0f))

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
        hiddenOffsetPx = 0f
    }

    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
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
    }
}

@Composable
fun rememberHomeFeedScrollState(
    topBarContentHeight: Dp = KuyHomeTopBarHeight,
    bottomNavContentHeight: Dp = KuyBottomNavHeight,
): HomeFeedScrollState {
    val density = LocalDensity.current
    val isPreview = LocalInspectionMode.current
    val statusBarTopPx = if (isPreview) 0f else WindowInsets.statusBars.getTop(density).toFloat()
    val navBarBottomPx = if (isPreview) 0f else WindowInsets.navigationBars.getBottom(density).toFloat()

    val topBarContentPx = with(density) { topBarContentHeight.toPx() }
    val topBarEstimatePx = with(density) { topBarContentHeight.toPx() + 1.dp.toPx() } + statusBarTopPx
    val bottomNavContentPx = with(density) { bottomNavContentHeight.toPx() + 1.dp.toPx() }
    val bottomBarEstimatePx = bottomNavContentPx + navBarBottomPx

    return remember(topBarEstimatePx, bottomBarEstimatePx, bottomNavContentPx, topBarContentPx) {
        HomeFeedScrollState(
            initialTopBarHeightPx = topBarEstimatePx,
            initialBottomBarTotalHeightPx = bottomBarEstimatePx,
            initialBottomNavContentHeightPx = bottomNavContentPx,
            initialTopBarContentHeightPx = topBarContentPx,
        )
    }
}
