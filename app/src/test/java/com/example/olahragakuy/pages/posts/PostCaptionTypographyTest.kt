package com.example.olahragakuy.pages.posts

import com.example.olahragakuy.ui.components.PostCaptionTypographySpec
import com.example.olahragakuy.ui.components.SHORT_TEXT_POST_MAX_LENGTH
import com.example.olahragakuy.ui.components.isShortTextOnlyPost
import com.example.olahragakuy.ui.components.resolvePostCaptionTypography
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PostCaptionTypographyTest {

    private val emphasizedSpec = PostCaptionTypographySpec(
        fontSizeSp = 15.5f,
        lineHeightSp = 22f,
        isEmphasizedTextOnly = true,
    )

    private val standardSpec = PostCaptionTypographySpec(
        fontSizeSp = 14f,
        lineHeightSp = 20f,
        isEmphasizedTextOnly = false,
    )

    @Test
    fun shortTextOnlyPostWithNullEmptyOrBlankImageUsesEmphasizedTypography() {
        val caption = "Lari santai 3 km pagi ini sebelum berangkat kerja!"

        listOf(null, "", "   \t\n  ").forEach { blankImage ->
            assertTrue(isShortTextOnlyPost(caption, blankImage))
            assertEquals(emphasizedSpec, resolvePostCaptionTypography(caption, blankImage))
        }
    }

    @Test
    fun captionAtExact120CharactersAfterTrimRemainsEmphasized() {
        val exact120 = "a".repeat(SHORT_TEXT_POST_MAX_LENGTH)
        val paddedOver120Raw = "   $exact120   \n"

        assertEquals(120, exact120.length)
        assertTrue(paddedOver120Raw.length > SHORT_TEXT_POST_MAX_LENGTH)

        assertTrue(isShortTextOnlyPost(exact120, null))
        assertEquals(emphasizedSpec, resolvePostCaptionTypography(exact120, null))

        assertTrue(isShortTextOnlyPost(paddedOver120Raw, ""))
        assertEquals(emphasizedSpec, resolvePostCaptionTypography(paddedOver120Raw, ""))
    }

    @Test
    fun captionAt121CharactersAfterTrimWithoutImageUsesStandardTypography() {
        val overLimit = "a".repeat(SHORT_TEXT_POST_MAX_LENGTH + 1)

        assertFalse(isShortTextOnlyPost(overLimit, null))
        assertEquals(standardSpec, resolvePostCaptionTypography(overLimit, null))
    }

    @Test
    fun emptyOrBlankCaptionWithoutImageUsesStandardTypography() {
        listOf("", "   ", "\n\t  ").forEach { blankCaption ->
            assertFalse(isShortTextOnlyPost(blankCaption, null))
            assertEquals(standardSpec, resolvePostCaptionTypography(blankCaption, null))
        }
    }

    @Test
    fun shortPostWithValidImageUsesStandardTypography() {
        val caption = "Pemanasan sebelum main basket!"
        val imageUrl = "https://example.com/workout-photo.jpg"

        assertFalse(isShortTextOnlyPost(caption, imageUrl))
        assertEquals(standardSpec, resolvePostCaptionTypography(caption, imageUrl))
    }

    @Test
    fun longPostWithValidImageUsesStandardTypography() {
        val caption = "b".repeat(SHORT_TEXT_POST_MAX_LENGTH + 40)
        val imageUrl = "https://example.com/long-workout-photo.jpg"

        assertFalse(isShortTextOnlyPost(caption, imageUrl))
        assertEquals(standardSpec, resolvePostCaptionTypography(caption, imageUrl))
    }

    @Test
    fun shortPostWithMultipleImageUrlsUsesStandardTypography() {
        val caption = "Lari pagi santai bareng teman!"
        val imageUrls = listOf(
            "https://example.com/workout-photo-1.jpg",
            "https://example.com/workout-photo-2.jpg",
        )

        assertFalse(isShortTextOnlyPost(caption, imageUrls))
        assertEquals(standardSpec, resolvePostCaptionTypography(caption, imageUrls))
    }

    @Test
    fun shortPostWithEmptyOrBlankImageUrlsListUsesEmphasizedTypography() {
        val caption = "Stretching ringan 10 menit sebelum tidur."

        assertTrue(isShortTextOnlyPost(caption, emptyList()))
        assertEquals(emphasizedSpec, resolvePostCaptionTypography(caption, emptyList()))

        assertTrue(isShortTextOnlyPost(caption, listOf("", "   ")))
        assertEquals(emphasizedSpec, resolvePostCaptionTypography(caption, listOf("", "   ")))
    }
}
