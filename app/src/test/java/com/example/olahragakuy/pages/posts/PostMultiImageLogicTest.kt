package com.example.olahragakuy.pages.posts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PostMultiImageLogicTest {

    @Test
    fun resolvePostImageUrls_handlesLegacyFallbackMultiPhotosSanitizationAndLimit() {
        // Legacy post (hanya imageUrl)
        assertEquals(
            listOf("https://res.cloudinary.com/demo/image/upload/legacy.jpg"),
            resolvePostImageUrls(
                imageUrl = "  https://res.cloudinary.com/demo/image/upload/legacy.jpg  ",
                imageUrls = null,
            ),
        )

        // Multi-foto 1..5 dengan trim, buang blank, buang URL > 1000 karakter, deduplikasi exact, potong maks 5
        val tooLongUrl = "https://example.com/" + "a".repeat(POST_IMAGE_URL_MAX_LENGTH)
        val rawUrls = listOf(
            "  https://cdn.example.com/1.jpg  ",
            "",
            "   ",
            "https://cdn.example.com/2.jpg",
            "https://cdn.example.com/1.jpg", // duplikat exact
            tooLongUrl,
            "https://cdn.example.com/3.jpg",
            "https://cdn.example.com/4.jpg",
            "https://cdn.example.com/5.jpg",
            "https://cdn.example.com/6.jpg", // melewati batas 5
        )
        assertEquals(
            listOf(
                "https://cdn.example.com/1.jpg",
                "https://cdn.example.com/2.jpg",
                "https://cdn.example.com/3.jpg",
                "https://cdn.example.com/4.jpg",
                "https://cdn.example.com/5.jpg",
            ),
            resolvePostImageUrls(
                imageUrl = "https://cdn.example.com/legacy-ignored.jpg",
                imageUrls = rawUrls,
            ),
        )

        // Prioritas imageUrls ketika valid, fallback ke imageUrl ketika imageUrls kosong/blank saja
        assertEquals(
            listOf("https://cdn.example.com/fallback.jpg"),
            resolvePostImageUrls(
                imageUrl = "https://cdn.example.com/fallback.jpg",
                imageUrls = listOf("", "   ", tooLongUrl),
            ),
        )

        // Text-only (keduanya kosong/blank/terlalu panjang)
        assertEquals(emptyList<String>(), resolvePostImageUrls(imageUrl = null, imageUrls = null))
        assertEquals(emptyList<String>(), resolvePostImageUrls(imageUrl = "   ", imageUrls = emptyList()))
        assertEquals(emptyList<String>(), resolvePostImageUrls(imageUrl = tooLongUrl, imageUrls = null))
        assertEquals(5, POST_MAX_IMAGES)
        assertEquals(1000, POST_IMAGE_URL_MAX_LENGTH)
    }

    @Test
    fun parsePostImageUrlsFromRaw_handlesMixedTypesAndNullSafely() {
        val mixedRawList: List<Any?> = listOf(
            123,
            null,
            mapOf("url" to "ignored"),
            "  https://cdn.example.com/p1.jpg ",
            "   ",
            "https://cdn.example.com/p2.jpg",
            true,
        )
        assertEquals(
            listOf("https://cdn.example.com/p1.jpg", "https://cdn.example.com/p2.jpg"),
            parsePostImageUrlsFromRaw(
                rawImageUrl = "https://cdn.example.com/legacy.jpg",
                rawImageUrls = mixedRawList,
            ),
        )

        // Fallback saat rawImageUrls bukan List (mis. Int / null)
        assertEquals(
            listOf("https://cdn.example.com/legacy.jpg"),
            parsePostImageUrlsFromRaw(
                rawImageUrl = "https://cdn.example.com/legacy.jpg",
                rawImageUrls = "not-a-list",
            ),
        )

        // Aman saat keduanya null atau tipe salah
        assertEquals(
            emptyList<String>(),
            parsePostImageUrlsFromRaw(rawImageUrl = 42, rawImageUrls = null),
        )
    }

    @Test
    fun mergeSelectedPostPhotos_enforcesMaxLimitDeduplicatesAndTracksCounts() {
        // Tambah bertahap di bawah batas 5
        val step1 = mergeSelectedPostPhotos(
            existing = listOf("u1", "u2"),
            incoming = listOf("u3"),
        )
        assertEquals(listOf("u1", "u2", "u3"), step1.items)
        assertEquals(1, step1.addedCount)
        assertEquals(0, step1.droppedCount)
        assertFalse(step1.reachedLimit)

        // Duplikat exact dilewati tanpa menambah maupun masuk droppedCount
        val withDup = mergeSelectedPostPhotos(
            existing = step1.items,
            incoming = listOf("u2", "u4", "u4"),
        )
        assertEquals(listOf("u1", "u2", "u3", "u4"), withDup.items)
        assertEquals(1, withDup.addedCount)
        assertEquals(0, withDup.droppedCount)
        assertFalse(withDup.reachedLimit)

        // Overflow melewati batas 5 -> 1 masuk, 2 terpotong
        val overflow = mergeSelectedPostPhotos(
            existing = withDup.items,
            incoming = listOf("u5", "u6", "u7"),
        )
        assertEquals(listOf("u1", "u2", "u3", "u4", "u5"), overflow.items)
        assertEquals(1, overflow.addedCount)
        assertEquals(2, overflow.droppedCount)
        assertTrue(overflow.reachedLimit)

        // Saat sudah penuh (5/5), semua incoming unik masuk droppedCount
        val alreadyFull = mergeSelectedPostPhotos(
            existing = overflow.items,
            incoming = listOf("u8", "u9", "u1"),
        )
        assertEquals(listOf("u1", "u2", "u3", "u4", "u5"), alreadyFull.items)
        assertEquals(0, alreadyFull.addedCount)
        assertEquals(2, alreadyFull.droppedCount)
        assertTrue(alreadyFull.reachedLimit)
    }

    @Test
    fun removeSelectedPostPhotoAt_removesValidIndexAndSafelyIgnoresInvalidBounds() {
        val photos = listOf("p1", "p2", "p3")

        assertEquals(listOf("p2", "p3"), removeSelectedPostPhotoAt(photos, 0))
        assertEquals(listOf("p1", "p3"), removeSelectedPostPhotoAt(photos, 1))
        assertEquals(listOf("p1", "p2"), removeSelectedPostPhotoAt(photos, 2))

        // Indeks negatif atau out-of-bounds aman tanpa crash
        assertEquals(photos, removeSelectedPostPhotoAt(photos, -1))
        assertEquals(photos, removeSelectedPostPhotoAt(photos, 3))
        assertEquals(emptyList<String>(), removeSelectedPostPhotoAt(emptyList<String>(), 0))
    }

    @Test
    fun postUiModelAndParsePostUiModel_supportLegacySingleAndNewMultiImageDocuments() {
        // Dokumen legacy (hanya imageUrl)
        val legacyModel = parsePostUiModel(
            id = "legacy-post",
            data = mapOf(
                "authorName" to "Budi",
                "caption" to "Lari pagi santai",
                "imageUrl" to "https://cdn.example.com/legacy.jpg",
            ),
        )
        assertEquals("https://cdn.example.com/legacy.jpg", legacyModel.imageUrl)
        assertEquals(listOf("https://cdn.example.com/legacy.jpg"), legacyModel.imageUrls)
        assertEquals(listOf("https://cdn.example.com/legacy.jpg"), legacyModel.effectiveImageUrls)
        assertEquals("https://cdn.example.com/legacy.jpg", legacyModel.primaryImageUrl)

        // Dokumen baru (imageUrls 3 foto)
        val multiModel = parsePostUiModel(
            id = "multi-post",
            data = mapOf(
                "authorName" to "Sari",
                "caption" to "Dokumentasi gowes Minggu pagi",
                "imageUrl" to "https://cdn.example.com/1.jpg",
                "imageUrls" to listOf(
                    "https://cdn.example.com/1.jpg",
                    "https://cdn.example.com/2.jpg",
                    "https://cdn.example.com/3.jpg",
                ),
            ),
        )
        assertEquals("https://cdn.example.com/1.jpg", multiModel.imageUrl)
        assertEquals(
            listOf(
                "https://cdn.example.com/1.jpg",
                "https://cdn.example.com/2.jpg",
                "https://cdn.example.com/3.jpg",
            ),
            multiModel.imageUrls,
        )
        assertEquals(multiModel.imageUrls, multiModel.effectiveImageUrls)
        assertEquals("https://cdn.example.com/1.jpg", multiModel.primaryImageUrl)
        assertTrue(matchesPostQuery(multiModel, "foto"))

        // Konstruksi PostUiModel langsung hanya mengisi imageUrls (imageUrl = null)
        val directMultiOnly = PostUiModel(
            id = "direct-multi",
            authorName = "Andi",
            time = "Baru",
            caption = "Tiga foto yoga",
            imageUrl = null,
            imageUrls = listOf("https://cdn.example.com/y1.jpg", "https://cdn.example.com/y2.jpg"),
        )
        assertNull(directMultiOnly.imageUrl)
        assertEquals(
            listOf("https://cdn.example.com/y1.jpg", "https://cdn.example.com/y2.jpg"),
            directMultiOnly.effectiveImageUrls,
        )
        assertEquals("https://cdn.example.com/y1.jpg", directMultiOnly.primaryImageUrl)
        assertTrue(matchesPostQuery(directMultiOnly, "gambar"))
    }

    @Test
    fun buildPostImagePayloadFields_producesBackwardCompatiblePayloadsForTextSingleAndMultiPhoto() {
        // 1. Post teks tanpa gambar -> hanya "imageUrl" to "" tanpa key "imageUrls"
        val textNullPayload = buildPostImagePayloadFields(imageUrl = null, imageUrls = emptyList())
        assertEquals(mapOf<String, Any>("imageUrl" to ""), textNullPayload)
        assertFalse(textNullPayload.containsKey("imageUrls"))

        val textBlankPayload = buildPostImagePayloadFields(imageUrl = "   ", imageUrls = listOf("", " "))
        assertEquals(mapOf<String, Any>("imageUrl" to ""), textBlankPayload)
        assertFalse(textBlankPayload.containsKey("imageUrls"))

        // 2. Post legacy 1 foto (hanya imageUrl terisi)
        val legacyPayload = buildPostImagePayloadFields(
            imageUrl = "  https://cdn.example.com/solo.jpg  ",
            imageUrls = emptyList(),
        )
        assertEquals("https://cdn.example.com/solo.jpg", legacyPayload["imageUrl"])
        assertEquals(listOf("https://cdn.example.com/solo.jpg"), legacyPayload["imageUrls"])

        // 3. Post multi-foto 3 gambar (imageUrls berisi 3 URL valid sesuai urutan)
        val threeUrls = listOf(
            "https://cdn.example.com/1.jpg",
            "https://cdn.example.com/2.jpg",
            "https://cdn.example.com/3.jpg",
        )
        val multiPayload = buildPostImagePayloadFields(
            imageUrl = null,
            imageUrls = threeUrls,
        )
        assertEquals("https://cdn.example.com/1.jpg", multiPayload["imageUrl"])
        assertEquals(threeUrls, multiPayload["imageUrls"])

        // 4. Post > 5 foto + blank + invalid (> 1000 chars) -> pangkas bersih ke 5 URL valid
        val tooLongUrl = "https://cdn.example.com/" + "x".repeat(POST_IMAGE_URL_MAX_LENGTH)
        val noisyUrls = listOf(
            "",
            tooLongUrl,
            "  https://cdn.example.com/a.jpg ",
            "https://cdn.example.com/b.jpg",
            "https://cdn.example.com/a.jpg", // duplikat
            "   ",
            "https://cdn.example.com/c.jpg",
            "https://cdn.example.com/d.jpg",
            "https://cdn.example.com/e.jpg",
            "https://cdn.example.com/f.jpg", // ke-6 -> terpotong
        )
        val trimmedPayload = buildPostImagePayloadFields(
            imageUrl = "https://cdn.example.com/ignored-legacy.jpg",
            imageUrls = noisyUrls,
        )
        val expectedFive = listOf(
            "https://cdn.example.com/a.jpg",
            "https://cdn.example.com/b.jpg",
            "https://cdn.example.com/c.jpg",
            "https://cdn.example.com/d.jpg",
            "https://cdn.example.com/e.jpg",
        )
        assertEquals("https://cdn.example.com/a.jpg", trimmedPayload["imageUrl"])
        assertEquals(expectedFive, trimmedPayload["imageUrls"])
    }
}
