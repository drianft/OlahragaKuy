package com.example.olahragakuy.pages.posts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    // =========================================================================
    // Explore Tab Semua — 3 Seksi Terpisah (buildSearchExploreAllSections)
    // =========================================================================

    private fun sampleAccount(index: Int): SearchAccountItem = SearchAccountItem(
        uid = "acc-$index",
        displayName = "Pengguna $index",
        username = "pengguna_$index",
    )

    private fun samplePhotoPost(index: Int): PostUiModel = PostUiModel(
        id = "photo-$index",
        authorName = "Fotografer $index",
        authorDisplayName = "Fotografer $index",
        authorUsername = "foto_$index",
        time = "${index}j",
        caption = "Post foto ke-$index",
        imageUrl = "https://example.com/photo-$index.jpg",
        category = "Lari",
    )

    @Test
    fun buildSearchExploreAllSectionsCapsAccountsAtThreeAndSetsHasMoreFlag() {
        val fiveAccounts = (1..5).map(::sampleAccount)
        val moreResult = buildSearchExploreAllSections(
            accounts = fiveAccounts,
            posts = emptyList(),
        )
        assertEquals(listOf("acc-1", "acc-2", "acc-3"), moreResult.accounts.map { it.uid })
        assertTrue(moreResult.hasMoreAccounts)

        val threeAccounts = (1..3).map(::sampleAccount)
        val exactResult = buildSearchExploreAllSections(
            accounts = threeAccounts,
            posts = emptyList(),
        )
        assertEquals(listOf("acc-1", "acc-2", "acc-3"), exactResult.accounts.map { it.uid })
        assertFalse(exactResult.hasMoreAccounts)

        val twoAccounts = (1..2).map(::sampleAccount)
        val fewerResult = buildSearchExploreAllSections(
            accounts = twoAccounts,
            posts = emptyList(),
        )
        assertEquals(listOf("acc-1", "acc-2"), fewerResult.accounts.map { it.uid })
        assertFalse(fewerResult.hasMoreAccounts)
    }

    @Test
    fun buildSearchExploreAllSectionsCapsTextOnlyPostsAtThreeAndSetsHasMoreFlag() {
        val fourthTextPost = textPostNullImage.copy(
            id = "p-text-4",
            imageUrl = null,
            caption = "Postingan teks keempat untuk menguji batas 3",
        )
        val mixedMorePosts = listOf(
            textPostNullImage,
            photoPost1,
            textPostEmptyImage,
            textPostBlankImage,
            photoPost2,
            fourthTextPost,
        )
        val moreResult = buildSearchExploreAllSections(
            accounts = emptyList(),
            posts = mixedMorePosts,
        )
        assertEquals(
            listOf("p-text-null", "p-text-empty", "p-text-blank"),
            moreResult.textPosts.map { it.id },
        )
        assertTrue(moreResult.hasMoreTextPosts)

        val exactThreeTextPosts = listOf(
            textPostNullImage,
            textPostEmptyImage,
            textPostBlankImage,
            photoPost1,
        )
        val exactResult = buildSearchExploreAllSections(
            accounts = emptyList(),
            posts = exactThreeTextPosts,
        )
        assertEquals(
            listOf("p-text-null", "p-text-empty", "p-text-blank"),
            exactResult.textPosts.map { it.id },
        )
        assertFalse(exactResult.hasMoreTextPosts)
    }

    @Test
    fun buildSearchExploreAllSectionsKeepsAllPhotoPostsUncappedAndExcludesTextPosts() {
        val fivePhotoPosts = (1..5).map(::samplePhotoPost)
        val mixedPosts = listOf(
            textPostNullImage,
            fivePhotoPosts[0],
            textPostEmptyImage,
            fivePhotoPosts[1],
            textPostBlankImage,
            fivePhotoPosts[2],
            fivePhotoPosts[3],
            fivePhotoPosts[4],
        )
        val result = buildSearchExploreAllSections(
            accounts = (1..4).map(::sampleAccount),
            posts = mixedPosts,
        )

        assertEquals(
            listOf("photo-1", "photo-2", "photo-3", "photo-4", "photo-5"),
            result.photoPosts.map { it.id },
        )
        assertTrue(result.photoPosts.all { !it.imageUrl.isNullOrBlank() })
        assertTrue(result.textPosts.all { it.imageUrl.isNullOrBlank() })
    }

    @Test
    fun buildSearchExploreAllSectionsHandlesEmptyInputsSafely() {
        val result = buildSearchExploreAllSections(
            accounts = emptyList(),
            posts = emptyList(),
        )
        assertTrue(result.accounts.isEmpty())
        assertFalse(result.hasMoreAccounts)
        assertTrue(result.textPosts.isEmpty())
        assertFalse(result.hasMoreTextPosts)
        assertTrue(result.photoPosts.isEmpty())
    }
}
