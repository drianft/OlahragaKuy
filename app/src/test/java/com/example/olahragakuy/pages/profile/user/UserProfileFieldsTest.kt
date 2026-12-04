package com.example.olahragakuy.pages.profile.user

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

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
}
