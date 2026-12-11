package com.example.olahragakuy.pages.profile.user

import com.example.olahragakuy.pages.posts.FollowingFriend
import com.example.olahragakuy.pages.posts.formatCompactPostTimeFromRawLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class UserProfileFieldsTest {
    @Test fun registrationUsesRequestedNameAndOnlyAllowedFields() {
        val fields = initialProfileFields(" ian ", null, "ian@example.com", null)
        assertEquals(
            mapOf(
                "username" to "ian",
                "usernameLower" to "ian",
                "displayName" to "ian",
                "name" to "ian",
                "followersCount" to 0,
                "followingCount" to 0,
                "postsCount" to 0,
            ),
            fields,
        )
        assertFalse(fields.keys.any { it in listOf("uid", "email", "password", "role", "createdAt", "bio") })
    }

    @Test fun oldAccountUsesAuthNameAndPhotoAndLowercaseUsername() {
        val fields = initialProfileFields(null, " Ian Pratama ", "ian@example.com", "https://example.com/photo")
        assertEquals("ian_pratama", fields["username"])
        assertEquals("ian_pratama", fields["usernameLower"])
        assertEquals("Ian Pratama", fields["displayName"])
        assertEquals("Ian Pratama", fields["name"])
        assertEquals("https://example.com/photo", fields["photoUrl"])
        assertFalse(fields.containsKey("role"))
    }

    @Test fun missingNameFallsBackToEmailThenGenericName() {
        val fromEmail = initialProfileFields(null, " ", "ian@example.com", "")
        assertEquals("ian", fromEmail["username"])
        assertEquals("ian", fromEmail["usernameLower"])
        assertEquals("ian", fromEmail["displayName"])

        val generic = initialProfileFields(null, null, null, null)
        assertEquals("pengguna", generic["username"])
        assertEquals("pengguna", generic["usernameLower"])
        assertEquals("Pengguna", generic["displayName"])
    }

    @Test fun preferredUsernameDoesNotReplaceAuthDisplayName() {
        val fields = initialProfileFields("Ian_123", "Ian Pratama", null, null)
        assertEquals("ian_123", fields["username"])
        assertEquals("ian_123", fields["usernameLower"])
        assertEquals("Ian Pratama", fields["displayName"])
        assertEquals("Ian Pratama", fields["name"])
    }

    @Test fun updatedProfileFieldsSeparatesDisplayNameAndUsernameWithFallbacks() {
        val separated = updatedProfileFields(
            username = "  @Bibi.Baru  ",
            bio = "  Semangat olahraga!  ",
            fallbackUsername = "bibilama",
            displayName = "  Bibi   Olahraga  ",
            fallbackDisplayName = "Bibi Lama",
        )
        assertEquals(
            mapOf(
                "username" to "bibi.baru",
                "usernameLower" to "bibi.baru",
                "displayName" to "Bibi Olahraga",
                "name" to "Bibi Olahraga",
                "bio" to "Semangat olahraga!",
            ),
            separated,
        )

        val legacyCall = updatedProfileFields("  BibiBaru  ", "  Semangat olahraga!  ", "BibiLama")
        assertEquals(
            mapOf(
                "username" to "bibibaru",
                "usernameLower" to "bibibaru",
                "displayName" to "BibiBaru",
                "name" to "BibiBaru",
                "bio" to "Semangat olahraga!",
            ),
            legacyCall,
        )

        val fallbackFields = updatedProfileFields("   ", "Bio", "BibiLama")
        assertEquals("bibilama", fallbackFields["username"])
        assertEquals("bibilama", fallbackFields["usernameLower"])
        assertEquals("BibiLama", fallbackFields["displayName"])
    }

    @Test fun parseAndSortUserPostsOrdersNewestFirstAndKeepsImageUrl() {
        val posts = parseAndSortUserPosts(
            records = listOf(
                "older" to mapOf("caption" to "Lama", "createdAt" to 1000L),
                "newer" to mapOf(
                    "caption" to "Baru",
                    "createdAt" to 2000L,
                    "imageUrl" to "https://example.com/img.jpg",
                ),
            ),
            formatTime = { "t=$it" },
        )
        assertEquals(2, posts.size)
        assertEquals("newer", posts[0].documentId)
        assertEquals("Baru", posts[0].caption)
        assertEquals("t=2000", posts[0].time)
        assertEquals("https://example.com/img.jpg", posts[0].imageUrl)
        assertEquals("older", posts[1].documentId)
        assertNull(posts[1].imageUrl)
    }

    @Test fun parseUserProfileSnapshotReadsNewAndLegacyDocuments() {
        val modern = parseUserProfileSnapshot(
            data = mapOf(
                "username" to "pecinta.jogging",
                "usernameLower" to "pecinta.jogging",
                "displayName" to "Pecinta Jogging",
                "bio" to "Be yourself and Never Surrender",
                "photoUrl" to "https://example.com/avatar.png",
                "followersCount" to 24L,
                "followingCount" to 42L,
                "postsCount" to 10L,
            ),
            fallbackName = "Fallback",
        )
        assertEquals("pecinta.jogging", modern.username)
        assertEquals("Pecinta Jogging", modern.displayName)
        assertEquals("Be yourself and Never Surrender", modern.bio)
        assertEquals("https://example.com/avatar.png", modern.photoUrl)
        assertEquals(24, modern.followersCount)
        assertEquals(42, modern.followingCount)
        assertEquals(10, modern.postsCount)

        // Dokumen lama tanpa usernameLower dan memakai avatarUrl
        val legacy = parseUserProfileSnapshot(
            data = mapOf(
                "name" to "Pecinta Jogging",
                "avatarUrl" to "https://example.com/old-avatar.png",
            ),
            fallbackName = "Fallback",
        )
        assertEquals("pecinta_jogging", legacy.username)
        assertEquals("Pecinta Jogging", legacy.displayName)
        assertEquals("https://example.com/old-avatar.png", legacy.photoUrl)
    }

    @Test fun parseUserProfileSnapshotFallsBackWhenMissing() {
        val summary = parseUserProfileSnapshot(emptyMap(), "Pecinta Jogging")
        assertEquals("pecinta_jogging", summary.username)
        assertEquals("Pecinta Jogging", summary.displayName)
        assertEquals("", summary.bio)
        assertNull(summary.photoUrl)
        assertEquals(0, summary.followersCount)
        assertEquals(0, summary.followingCount)
        assertEquals(0, summary.postsCount)
    }

    @Test fun calculateFollowerDisplayCountAdjustsOptimistically() {
        assertEquals(25, calculateFollowerDisplayCount(24, wasInitiallyFollowing = false, isCurrentlyFollowing = true))
        assertEquals(24, calculateFollowerDisplayCount(24, wasInitiallyFollowing = false, isCurrentlyFollowing = false))
        assertEquals(23, calculateFollowerDisplayCount(24, wasInitiallyFollowing = true, isCurrentlyFollowing = false))
        assertEquals(0, calculateFollowerDisplayCount(0, wasInitiallyFollowing = true, isCurrentlyFollowing = false))
        assertEquals(1, calculateFollowerDisplayCount(0, wasInitiallyFollowing = true, isCurrentlyFollowing = true))
    }

    @Test fun shouldShowProfileLoadErrorIgnoresPermissionDenied() {
        assertFalse(shouldShowProfileLoadError(null))
        assertFalse(shouldShowProfileLoadError("PERMISSION_DENIED"))
        assertTrue(shouldShowProfileLoadError("UNAVAILABLE"))
    }

    @Test fun updatedPostCaptionFieldsTrimsAndRejectsBlank() {
        assertEquals(mapOf("caption" to "Lari pagi"), updatedPostCaptionFields("  Lari pagi  "))
        assertNull(updatedPostCaptionFields("   "))
        assertNull(updatedPostCaptionFields(""))
    }

    @Test fun formatCompactPostTimeFromRawLabelConvertsRawDatesToCompactXStyle() {
        val utc = TimeZone.getTimeZone("UTC")
        val nowMillis = Calendar.getInstance(utc).apply {
            set(2026, Calendar.DECEMBER, 7, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        assertEquals(
            "2h",
            formatCompactPostTimeFromRawLabel(
                rawLabel = "Dec 4, 2026 11:14 PM",
                nowMillis = nowMillis,
                timeZone = utc,
            ),
        )
        assertEquals(
            "24 Nov",
            formatCompactPostTimeFromRawLabel(
                rawLabel = "Nov 24, 2026 10:37 AM",
                nowMillis = nowMillis,
                timeZone = utc,
            ),
        )
        assertEquals(
            "4 Des 25",
            formatCompactPostTimeFromRawLabel(
                rawLabel = "Dec 4, 2025 11:14 PM",
                nowMillis = nowMillis,
                timeZone = utc,
            ),
        )
        assertEquals(
            "4 Des",
            formatCompactPostTimeFromRawLabel(
                rawLabel = "4 Des 2026 09.15",
                nowMillis = Calendar.getInstance(utc).apply {
                    set(2026, Calendar.DECEMBER, 20, 12, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis,
                timeZone = utc,
            ),
        )
    }

    @Test fun formatCompactPostTimeFromRawLabelHandlesRelativeCompactAndEpochMillis() {
        val utc = TimeZone.getTimeZone("UTC")
        val nowMillis = Calendar.getInstance(utc).apply {
            set(2026, Calendar.DECEMBER, 7, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        assertEquals("Baru", formatCompactPostTimeFromRawLabel("Baru saja", nowMillis = nowMillis, timeZone = utc))
        assertEquals("15m", formatCompactPostTimeFromRawLabel("15 menit lalu", nowMillis = nowMillis, timeZone = utc))
        assertEquals("2j", formatCompactPostTimeFromRawLabel("2 jam lalu", nowMillis = nowMillis, timeZone = utc))
        assertEquals("3h", formatCompactPostTimeFromRawLabel("3 hari lalu", nowMillis = nowMillis, timeZone = utc))
        assertEquals("6h", formatCompactPostTimeFromRawLabel("6h", nowMillis = nowMillis, timeZone = utc))
        assertEquals("Baru", formatCompactPostTimeFromRawLabel("Baru", nowMillis = nowMillis, timeZone = utc))
        assertEquals(
            "12m",
            formatCompactPostTimeFromRawLabel(
                rawLabel = "Dec 4, 2026 11:14 PM",
                createdAtMillis = nowMillis - (12L * 60_000L),
                nowMillis = nowMillis,
                timeZone = utc,
            ),
        )
        assertEquals(
            "2j",
            formatCompactPostTimeFromRawLabel(
                rawLabel = "",
                createdAtMillis = nowMillis - (2L * 3_600_000L),
                nowMillis = nowMillis,
                timeZone = utc,
            ),
        )
        assertEquals(
            "Baru",
            formatCompactPostTimeFromRawLabel(
                rawLabel = "",
                createdAtMillis = nowMillis - 20_000L,
                nowMillis = nowMillis,
                timeZone = utc,
            ),
        )
    }

    @Test fun parseAndSortUserPostsPopulatesCompactTimeMillisAndTaggedFriends() {
        val utc = TimeZone.getTimeZone("UTC")
        val nowMillis = Calendar.getInstance(utc).apply {
            set(2026, Calendar.DECEMBER, 7, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val twoHoursAgo = nowMillis - (2L * 3_600_000L)
        val fourDaysAgo = nowMillis - (4L * 86_400_000L)

        val posts = parseAndSortUserPosts(
            records = listOf(
                "older" to mapOf(
                    "caption" to "Lari sore",
                    "createdAt" to fourDaysAgo,
                    "category" to "Kardio",
                ),
                "newer" to mapOf(
                    "caption" to "Jogging bareng",
                    "createdAt" to twoHoursAgo,
                    "category" to "Foto Orang, Kardio",
                    "taggedFriends" to listOf(
                        mapOf("uid" to "u1", "displayName" to "Evan", "username" to "evan.fit"),
                        mapOf("uid" to "u2", "displayName" to "Farel"),
                    ),
                ),
            ),
            formatTime = { "Dec 4, 2026 11:14 PM" },
            nowMillis = nowMillis,
        )

        assertEquals(2, posts.size)
        val newest = posts[0]
        assertEquals("newer", newest.documentId)
        assertEquals(twoHoursAgo, newest.createdAtMillis)
        assertEquals("2j", newest.compactTimeLabel)
        assertEquals("Foto Orang, Kardio", newest.category)
        assertEquals(listOf("Evan", "Farel"), newest.taggedNames)
        assertEquals(
            listOf(
                FollowingFriend(uid = "u1", displayName = "Evan", photoUrl = null, username = "evan.fit"),
                FollowingFriend(uid = "u2", displayName = "Farel", photoUrl = null, username = ""),
            ),
            newest.taggedFriends,
        )

        val older = posts[1]
        assertEquals("older", older.documentId)
        assertEquals(fourDaysAgo, older.createdAtMillis)
        assertEquals("4h", older.compactTimeLabel)

        val legacyPost = UserPost(
            id = 99,
            caption = "Legacy",
            time = "Nov 24, 2026 10:37 AM",
        )
        assertEquals(0L, legacyPost.createdAtMillis)
        assertEquals("", legacyPost.compactTimeLabel)
        assertEquals(
            "24 Nov",
            toCompactProfilePostTime(
                rawTime = legacyPost.time,
                createdAtMillis = legacyPost.createdAtMillis,
                compactTimeLabel = legacyPost.compactTimeLabel,
                nowMillis = nowMillis,
            ),
        )
    }

    @Test fun parseAndSortUserPostsParsesModernAuthorAndInteractionFieldsAndSafelyFallsBackOnLegacy() {
        val nowMillis = 1_765_000_000_000L
        val posts = parseAndSortUserPosts(
            records = listOf(
                "modern" to mapOf(
                    "caption" to "Lari pagi 5K",
                    "createdAt" to (nowMillis - 60_000L),
                    "imageUrl" to "https://cdn.example.com/run.jpg",
                    "authorId" to "  uid_raka  ",
                    "authorDisplayName" to "  Raka   Pratama ",
                    "authorUsername" to "  @Raka.Run ",
                    "authorPhotoUrl" to " https://cdn.example.com/raka.jpg ",
                    "likes" to 1L,
                    "likedByIds" to listOf("uid_a", "uid_b", "  "),
                    "comment" to 7L,
                    "Share" to 3L,
                ),
                "legacy_minimal" to mapOf(
                    "caption" to "Post lama",
                    "createdAt" to (nowMillis - 120_000L),
                ),
                "legacy_author_name_only" to mapOf(
                    "caption" to "Post semi-lama",
                    "createdAt" to (nowMillis - 90_000L),
                    "authorName" to "Siti Rahma",
                    "likesCount" to 4,
                    "commentsCount" to 2,
                    "sharesCount" to 1,
                ),
            ),
            nowMillis = nowMillis,
        )

        assertEquals(3, posts.size)

        val modern = posts[0]
        assertEquals("modern", modern.documentId)
        assertEquals("uid_raka", modern.authorId)
        assertEquals("Raka Pratama", modern.authorDisplayName)
        assertEquals("raka.run", modern.authorUsername)
        assertEquals("https://cdn.example.com/raka.jpg", modern.authorPhotoUrl)
        assertEquals(listOf("uid_a", "uid_b"), modern.likedByIds)
        assertEquals(2, modern.likesCount) // maxOf(1, likedByIds.size = 2)
        assertEquals(7, modern.commentsCount)
        assertEquals(3, modern.sharesCount)

        val semiLegacy = posts[1]
        assertEquals("legacy_author_name_only", semiLegacy.documentId)
        assertEquals("Siti Rahma", semiLegacy.authorDisplayName)
        assertEquals("siti_rahma", semiLegacy.authorUsername)
        assertEquals(null, semiLegacy.authorPhotoUrl)
        assertEquals(4, semiLegacy.likesCount)
        assertEquals(2, semiLegacy.commentsCount)
        assertEquals(1, semiLegacy.sharesCount)

        val legacy = posts[2]
        assertEquals("legacy_minimal", legacy.documentId)
        assertEquals("", legacy.authorId)
        assertEquals("", legacy.authorDisplayName)
        assertEquals("", legacy.authorUsername)
        assertEquals(null, legacy.authorPhotoUrl)
        assertEquals(0, legacy.likesCount)
        assertEquals(emptyList<String>(), legacy.likedByIds)
        assertEquals(0, legacy.commentsCount)
        assertEquals(0, legacy.sharesCount)
    }

    @Test fun hydrateUserPostWithLiveProfilesUpdatesAuthorAndTaggedFriendsSafely() {
        val original = UserPost(
            id = 10,
            caption = "Latihan bersama!",
            time = "1j",
            documentId = "post_10",
            authorId = "uid_author",
            authorDisplayName = "Nama Lama",
            authorUsername = "nama.lama",
            authorPhotoUrl = "https://cdn.example.com/old.jpg",
            taggedNames = listOf("Teman Lama", "Teman Tetap"),
            taggedFriends = listOf(
                FollowingFriend(uid = "uid_t1", displayName = "Teman Lama", photoUrl = null, username = "lama"),
                FollowingFriend(uid = "uid_t2", displayName = "Teman Tetap", photoUrl = null, username = "tetap"),
            ),
        )

        val profiles = mapOf(
            "uid_author" to LiveAuthorProfile(
                uid = "uid_author",
                displayName = "Nama Baru",
                username = "nama.baru",
                photoUrl = "https://cdn.example.com/new.jpg",
            ),
            "uid_t1" to LiveAuthorProfile(
                uid = "uid_t1",
                displayName = "Teman Baru",
                username = "teman.baru",
                photoUrl = "https://cdn.example.com/t1.jpg",
            ),
        )

        val hydrated = hydrateUserPostWithLiveProfiles(original, profiles)
        assertEquals("Nama Baru", hydrated.authorDisplayName)
        assertEquals("nama.baru", hydrated.authorUsername)
        assertEquals("https://cdn.example.com/new.jpg", hydrated.authorPhotoUrl)
        assertEquals(listOf("Teman Baru", "Teman Tetap"), hydrated.taggedNames)
        assertEquals(
            FollowingFriend(
                uid = "uid_t1",
                displayName = "Teman Baru",
                photoUrl = "https://cdn.example.com/t1.jpg",
                username = "teman.baru",
            ),
            hydrated.taggedFriends[0],
        )
        assertEquals(original.taggedFriends[1], hydrated.taggedFriends[1])

        // Aman ketika cache kosong atau UID tidak ditemukan
        assertEquals(original, hydrateUserPostWithLiveProfiles(original, emptyMap()))
        assertEquals(
            original,
            hydrateUserPostWithLiveProfiles(
                original,
                mapOf("uid_other" to LiveAuthorProfile("uid_other", "Orang Lain", "lain", "")),
            ),
        )
    }

    @Test fun filterPhotoGridPostsKeepsOnlyValidImageUrls() {
        val withImage1 = UserPost(1, "Foto 1", "1m", imageUrl = "https://cdn.example.com/1.jpg")
        val textOnlyNull = UserPost(2, "Teks saja", "2m", imageUrl = null)
        val textOnlyEmpty = UserPost(3, "Kosong", "3m", imageUrl = "")
        val textOnlyBlank = UserPost(4, "Spasi", "4m", imageUrl = "   ")
        val withImage2 = UserPost(5, "Foto 2", "5m", imageUrl = "https://cdn.example.com/2.jpg")

        val filtered = filterPhotoGridPosts(
            listOf(withImage1, textOnlyNull, textOnlyEmpty, textOnlyBlank, withImage2),
        )

        assertEquals(listOf(withImage1, withImage2), filtered)
        assertEquals(emptyList<UserPost>(), filterPhotoGridPosts(listOf(textOnlyNull, textOnlyEmpty, textOnlyBlank)))
    }

    @Test fun multiImageUserPostEffectiveUrlsParseAndFilterPhotoGrid() {
        val legacyOnly = UserPost(
            id = 10,
            caption = "Post legacy 1 foto",
            time = "1m",
            imageUrl = "https://cdn.example.com/legacy.jpg",
        )
        val multiOnly = UserPost(
            id = 11,
            caption = "Post multi foto tanpa imageUrl eksplisit",
            time = "2m",
            imageUrl = null,
            imageUrls = listOf(
                "https://cdn.example.com/m1.jpg",
                "https://cdn.example.com/m2.jpg",
                "https://cdn.example.com/m3.jpg",
            ),
        )
        val textOnly = UserPost(
            id = 12,
            caption = "Post teks saja",
            time = "3m",
            imageUrl = null,
            imageUrls = listOf("   "),
        )

        assertEquals(listOf("https://cdn.example.com/legacy.jpg"), legacyOnly.effectiveImageUrls)
        assertEquals(
            listOf(
                "https://cdn.example.com/m1.jpg",
                "https://cdn.example.com/m2.jpg",
                "https://cdn.example.com/m3.jpg",
            ),
            multiOnly.effectiveImageUrls,
        )
        assertEquals(emptyList<String>(), textOnly.effectiveImageUrls)

        // parseAndSortUserPosts membaca dokumen multi-foto & fallback legacy
        val parsed = parseAndSortUserPosts(
            records = listOf(
                "doc-legacy" to mapOf(
                    "caption" to "Legacy",
                    "createdAt" to 1000L,
                    "imageUrl" to "https://cdn.example.com/old.jpg",
                ),
                "doc-multi" to mapOf(
                    "caption" to "Multi",
                    "createdAt" to 2000L,
                    "imageUrl" to "https://cdn.example.com/a.jpg",
                    "imageUrls" to listOf(
                        "https://cdn.example.com/a.jpg",
                        "https://cdn.example.com/b.jpg",
                    ),
                ),
            ),
        )
        assertEquals(2, parsed.size)
        assertEquals("doc-multi", parsed[0].documentId)
        assertEquals("https://cdn.example.com/a.jpg", parsed[0].imageUrl)
        assertEquals(
            listOf("https://cdn.example.com/a.jpg", "https://cdn.example.com/b.jpg"),
            parsed[0].imageUrls,
        )
        assertEquals("doc-legacy", parsed[1].documentId)
        assertEquals("https://cdn.example.com/old.jpg", parsed[1].imageUrl)
        assertEquals(listOf("https://cdn.example.com/old.jpg"), parsed[1].imageUrls)

        // filterPhotoGridPosts menyertakan post legacy 1 foto & multi-foto, menolak post teks
        assertEquals(
            listOf(legacyOnly, multiOnly),
            filterPhotoGridPosts(listOf(legacyOnly, textOnly, multiOnly)),
        )
    }
}
