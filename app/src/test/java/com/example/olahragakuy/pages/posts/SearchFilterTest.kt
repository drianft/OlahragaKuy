package com.example.olahragakuy.pages.posts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchFilterTest {

    private val textPostNullImage = PostUiModel(
        id = "p-text-null",
        authorName = "Raka Pratama",
        authorDisplayName = "Raka Pratama",
        authorUsername = "raka.lari",
        time = "10m",
        caption = "Jogging ringan 3 km pagi ini terasa segar sekali",
        imageUrl = null,
        category = "Lari",
    )

    private val textPostEmptyImage = PostUiModel(
        id = "p-text-empty",
        authorName = "Nadia Kusuma",
        authorDisplayName = "Nadia Kusuma",
        authorUsername = "nadia_yoga",
        time = "1j",
        caption = "Stretching rutin 15 menit setelah kerja",
        imageUrl = "",
        category = "Yoga",
    )

    private val textPostBlankImage = PostUiModel(
        id = "p-text-blank",
        authorName = "Budi Siregar",
        authorDisplayName = "Budi Siregar",
        authorUsername = "budi_sehat",
        time = "2j",
        caption = "Minum air putih yang cukup sebelum lari sore",
        imageUrl = "   \t  ",
        category = "Kardio",
    )

    private val photoPost1 = PostUiModel(
        id = "p-photo-1",
        authorName = "Raka Pratama",
        authorDisplayName = "Raka Pratama",
        authorUsername = "raka.lari",
        time = "3j",
        caption = "Jogging bareng komunitas di taman kota",
        imageUrl = "https://example.com/jogging.jpg",
        category = "Lari",
    )

    private val photoPost2 = PostUiModel(
        id = "p-photo-2",
        authorName = "Dina Lestari",
        authorDisplayName = "Dina Lestari",
        authorUsername = "dina_fit",
        time = "5j",
        caption = "Latihan kekuatan pemula di rumah",
        imageUrl = "https://example.com/home-workout.jpg",
        category = "Strength",
    )

    private val samplePosts = listOf(
        textPostNullImage,
        textPostEmptyImage,
        textPostBlankImage,
        photoPost1,
        photoPost2,
    )

    @Test
    fun filterSearchPostsByTabSemuaReturnsAllPosts() {
        val result = filterSearchPostsByTab(samplePosts, SearchSubTab.SEMUA)
        assertEquals(samplePosts, result)
    }

    @Test
    fun filterSearchPostsByTabTeksReturnsOnlyNullEmptyOrBlankImagePosts() {
        val result = filterSearchPostsByTab(samplePosts, SearchSubTab.TEKS)
        assertEquals(
            listOf("p-text-null", "p-text-empty", "p-text-blank"),
            result.map { it.id },
        )
    }

    @Test
    fun filterSearchPostsByTabFotoReturnsOnlyNonBlankImagePosts() {
        val result = filterSearchPostsByTab(samplePosts, SearchSubTab.FOTO)
        assertEquals(
            listOf("p-photo-1", "p-photo-2"),
            result.map { it.id },
        )
    }

    @Test
    fun filterSearchPostsByTabAkunReturnsEmptyList() {
        val result = filterSearchPostsByTab(samplePosts, SearchSubTab.AKUN)
        assertTrue(result.isEmpty())
    }

    @Test
    fun combinedMatchesPostQueryAndTabFilterSupportsCaptionAndAtUsername() {
        val joggingMatches = samplePosts.filter { matchesPostQuery(it, "jogging") }
        assertEquals(
            listOf("p-text-null"),
            filterSearchPostsByTab(joggingMatches, SearchSubTab.TEKS).map { it.id },
        )
        assertEquals(
            listOf("p-photo-1"),
            filterSearchPostsByTab(joggingMatches, SearchSubTab.FOTO).map { it.id },
        )

        val handleMatches = samplePosts.filter { matchesPostQuery(it, "@raka.lari") }
        assertEquals(
            listOf("p-text-null"),
            filterSearchPostsByTab(handleMatches, SearchSubTab.TEKS).map { it.id },
        )
        assertEquals(
            listOf("p-photo-1"),
            filterSearchPostsByTab(handleMatches, SearchSubTab.FOTO).map { it.id },
        )
    }
}
