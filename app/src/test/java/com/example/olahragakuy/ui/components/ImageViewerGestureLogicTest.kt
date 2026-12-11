package com.example.olahragakuy.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageViewerGestureLogicTest {

    @Test
    fun clampImageViewerScale_boundsWithinMinAndMax() {
        assertEquals(IMAGE_VIEWER_MIN_SCALE, clampImageViewerScale(0.5f), 0.0001f)
        assertEquals(2.3f, clampImageViewerScale(2.3f), 0.0001f)
        assertEquals(IMAGE_VIEWER_MAX_SCALE, clampImageViewerScale(6f), 0.0001f)
        assertEquals(IMAGE_VIEWER_MIN_SCALE, clampImageViewerScale(Float.NaN), 0.0001f)
    }

    @Test
    fun toggleDoubleTapZoomScale_togglesBetweenDefaultAndZoomedScale() {
        assertEquals(IMAGE_VIEWER_DOUBLE_TAP_SCALE, toggleDoubleTapZoomScale(1f), 0.0001f)
        assertEquals(IMAGE_VIEWER_DOUBLE_TAP_SCALE, toggleDoubleTapZoomScale(1.03f), 0.0001f)
        assertEquals(IMAGE_VIEWER_MIN_SCALE, toggleDoubleTapZoomScale(1.5f), 0.0001f)
        assertEquals(IMAGE_VIEWER_MIN_SCALE, toggleDoubleTapZoomScale(2.5f), 0.0001f)
    }

    @Test
    fun clampImagePanOffset_resetsAtDefaultScaleAndClampsWhenZoomed() {
        // Skala 1f selalu (0, 0)
        val atMinScale = clampImagePanOffset(
            offsetX = 250f,
            offsetY = -300f,
            scale = 1f,
            viewportWidthPx = 1000f,
            viewportHeightPx = 2000f,
        )
        assertEquals(0f, atMinScale.first, 0.0001f)
        assertEquals(0f, atMinScale.second, 0.0001f)

        // Skala 2f pada viewport 1000x2000 -> batas maxX = 500, maxY = 1000
        val clampedPositive = clampImagePanOffset(
            offsetX = 750f,
            offsetY = 1400f,
            scale = 2f,
            viewportWidthPx = 1000f,
            viewportHeightPx = 2000f,
        )
        assertEquals(500f, clampedPositive.first, 0.0001f)
        assertEquals(1000f, clampedPositive.second, 0.0001f)

        val clampedNegative = clampImagePanOffset(
            offsetX = -820f,
            offsetY = -1250f,
            scale = 2f,
            viewportWidthPx = 1000f,
            viewportHeightPx = 2000f,
        )
        assertEquals(-500f, clampedNegative.first, 0.0001f)
        assertEquals(-1000f, clampedNegative.second, 0.0001f)

        // Aman untuk viewport 0f
        val zeroViewport = clampImagePanOffset(
            offsetX = 120f,
            offsetY = 120f,
            scale = 2.5f,
            viewportWidthPx = 0f,
            viewportHeightPx = 0f,
        )
        assertEquals(0f, zeroViewport.first, 0.0001f)
        assertEquals(0f, zeroViewport.second, 0.0001f)
    }

    @Test
    fun canSwipeDownToDismiss_allowsOnlyUnzoomedState() {
        assertTrue(canSwipeDownToDismiss(1f))
        assertTrue(canSwipeDownToDismiss(1.01f))
        assertFalse(canSwipeDownToDismiss(1.2f))
        assertFalse(canSwipeDownToDismiss(2.5f))
    }

    @Test
    fun shouldDismissImageViewer_checksScaleDragAndThreshold() {
        assertTrue(shouldDismissImageViewer(scale = 1f, dragOffsetY = 150f, thresholdPx = 120f))
        assertTrue(shouldDismissImageViewer(scale = 1.01f, dragOffsetY = 120f, thresholdPx = 120f))
        assertFalse(shouldDismissImageViewer(scale = 1f, dragOffsetY = 80f, thresholdPx = 120f))
        assertFalse(shouldDismissImageViewer(scale = 2f, dragOffsetY = 240f, thresholdPx = 120f))
        assertFalse(shouldDismissImageViewer(scale = 1f, dragOffsetY = 150f, thresholdPx = 0f))
    }

    @Test
    fun computeViewerScrimAlpha_fadesLinearlyAndClampsAtMinimum() {
        // Tidak meredup saat drag <= 0 atau sedang di-zoom
        assertEquals(1f, computeViewerScrimAlpha(scale = 1f, dragOffsetY = 0f, maxDragDistancePx = 400f), 0.0001f)
        assertEquals(1f, computeViewerScrimAlpha(scale = 1f, dragOffsetY = -20f, maxDragDistancePx = 400f), 0.0001f)
        assertEquals(1f, computeViewerScrimAlpha(scale = 2f, dragOffsetY = 200f, maxDragDistancePx = 400f), 0.0001f)

        // Di tengah drag (50% dari maxDragDistancePx) -> 1 - 0.5 * 0.75 = 0.625f
        assertEquals(0.625f, computeViewerScrimAlpha(scale = 1f, dragOffsetY = 200f, maxDragDistancePx = 400f), 0.0001f)

        // Melewati maxDragDistancePx -> ter-clamp di 0.25f
        assertEquals(0.25f, computeViewerScrimAlpha(scale = 1f, dragOffsetY = 600f, maxDragDistancePx = 400f), 0.0001f)
    }

    @Test
    fun canSwipePagerAtScale_allowsSwipeOnlyAtNormalScale() {
        assertTrue(canSwipePagerAtScale(1.0f))
        assertTrue(canSwipePagerAtScale(1.05f))
        assertFalse(canSwipePagerAtScale(1.06f))
        assertFalse(canSwipePagerAtScale(2.5f))
    }

    @Test
    fun coerceViewerInitialPage_clampsSafelyWithinPageBounds() {
        assertEquals(0, coerceViewerInitialPage(initialPage = 2, pageCount = 0))
        assertEquals(0, coerceViewerInitialPage(initialPage = 0, pageCount = -3))
        assertEquals(0, coerceViewerInitialPage(initialPage = -2, pageCount = 4))
        assertEquals(0, coerceViewerInitialPage(initialPage = 0, pageCount = 4))
        assertEquals(2, coerceViewerInitialPage(initialPage = 2, pageCount = 4))
        assertEquals(3, coerceViewerInitialPage(initialPage = 4, pageCount = 4))
        assertEquals(3, coerceViewerInitialPage(initialPage = 9, pageCount = 4))
    }
}
