package com.example.olahragakuy.pages.profile.user

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FollowListLogicTest {

    @Test
    fun parseFollowListTab_handlesCaseWhitespaceAndInvalidFallback() {
        assertEquals(FollowListTab.FOLLOWERS, parseFollowListTab("followers"))
        assertEquals(FollowListTab.FOLLOWING, parseFollowListTab("following"))
        assertEquals(FollowListTab.FOLLOWING, parseFollowListTab("  FOLLOWING  "))
        assertEquals(FollowListTab.FOLLOWERS, parseFollowListTab("  Followers "))
        assertEquals(FollowListTab.FOLLOWERS, parseFollowListTab(null))
        assertEquals(FollowListTab.FOLLOWERS, parseFollowListTab(""))
        assertEquals(FollowListTab.FOLLOWERS, parseFollowListTab("   "))
        assertEquals(FollowListTab.FOLLOWERS, parseFollowListTab("unknown_tab"))
    }

    @Test
    fun filterFollowAccounts_matchesDisplayNameAndUsernameWithOrWithoutAtPrefix() {
        val accounts = listOf(
            FollowListAccount(uid = "u1", displayName = "Sinta Dewi", username = "sintadewi.fit"),
            FollowListAccount(uid = "u2", displayName = "Budi Santoso", username = "budi_jogging"),
            FollowListAccount(uid = "u3", displayName = "Nadia Putri", username = "nadia.yoga"),
        )

        // Blank / whitespace-only returns full list
        assertEquals(accounts, filterFollowAccounts(accounts, ""))
        assertEquals(accounts, filterFollowAccounts(accounts, "   "))

        // Match by display name (case-insensitive)
        assertEquals(listOf("u2"), filterFollowAccounts(accounts, "budi").map { it.uid })
        assertEquals(listOf("u2"), filterFollowAccounts(accounts, "  SANTOSO ").map { it.uid })

        // Match by username without '@'
        assertEquals(listOf("u1"), filterFollowAccounts(accounts, "sintadewi.fit").map { it.uid })
        assertEquals(listOf("u3"), filterFollowAccounts(accounts, "YOGA").map { it.uid })

        // Match by username with '@'
        assertEquals(listOf("u1"), filterFollowAccounts(accounts, "@sinta").map { it.uid })
        assertEquals(listOf("u2"), filterFollowAccounts(accounts, "  @BUDI_JOGGING ").map { it.uid })

        // Query without any match
        assertTrue(filterFollowAccounts(accounts, "tidakada").isEmpty())
        assertTrue(filterFollowAccounts(accounts, "@tidakada").isEmpty())
    }

    @Test
    fun sortFollowListAccounts_ordersByCreatedAtDescThenDeterministicTieBreakersAndDeduplicates() {
        val unsorted = listOf(
            FollowListAccount(uid = "u_b", displayName = "Budi", username = "budi_run", createdAtMillis = 1000L),
            FollowListAccount(uid = "u_a2", displayName = "Andi", username = "andi_z", createdAtMillis = 1000L),
            FollowListAccount(uid = "u_a1", displayName = "Andi", username = "andi_a", createdAtMillis = 1000L),
            FollowListAccount(uid = "u_new", displayName = "Zara", username = "zara_fit", createdAtMillis = 5000L),
            // Duplicate UID with newer timestamp should win
            FollowListAccount(uid = "u_b", displayName = "Budi Updated", username = "budi_run", createdAtMillis = 6000L),
        )

        val sorted = sortFollowListAccounts(unsorted)

        assertEquals(listOf("u_b", "u_new", "u_a1", "u_a2"), sorted.map { it.uid })
        assertEquals("Budi Updated", sorted.first().displayName)
    }

    @Test
    fun buildAndHydrateFollowListAccounts_normalizesFallbacksAndAppliesLiveProfileCache() {
        assertNull(buildFollowListAccount(uid = "   "))

        val rawMissingName = buildFollowListAccount(
            uid = "u1",
            rawDisplayName = "   ",
            rawName = null,
            rawUsername = "@pelari.pagi",
            rawPhotoUrl = "  ",
            createdAtMillis = -50L,
            fallbackDisplayName = "Pengguna",
        )
        requireNotNull(rawMissingName)
        assertEquals("pelari.pagi", rawMissingName.displayName)
        assertEquals("pelari.pagi", rawMissingName.username)
        assertNull(rawMissingName.photoUrl)
        assertEquals(0L, rawMissingName.createdAtMillis)

        val rawEmptyIdentity = buildFollowListAccount(
            uid = "u2",
            rawDisplayName = "",
            rawName = "",
            rawUsername = "",
            fallbackDisplayName = "User",
        )
        requireNotNull(rawEmptyIdentity)
        assertEquals("User", rawEmptyIdentity.displayName)
        assertEquals("user", rawEmptyIdentity.username)

        val hydrated = hydrateFollowListAccounts(
            accounts = listOf(rawMissingName, rawEmptyIdentity),
            liveProfiles = mapOf(
                "u1" to LiveAuthorProfile(
                    uid = "u1",
                    displayName = "  Pelari   Pagi  ",
                    username = "pelari_pagi_live",
                    photoUrl = "https://cdn.example.com/u1.jpg",
                ),
            ),
            fallbackDisplayName = "User",
        )

        assertEquals("Pelari Pagi", hydrated[0].displayName)
        assertEquals("pelari_pagi_live", hydrated[0].username)
        assertEquals("https://cdn.example.com/u1.jpg", hydrated[0].photoUrl)
        assertEquals("User", hydrated[1].displayName)
    }

    @Test
    fun resolveFollowListTopBarTitle_prefersUsernameHandleThenDisplayNameFallback() {
        assertEquals(
            "@pecinta.jogging",
            resolveFollowListTopBarTitle(
                profileUsername = " @Pecinta.Jogging ",
                profileDisplayName = "Pecinta Jogging",
                fallbackDisplayName = "Pengguna",
            ),
        )
        assertEquals(
            "Pecinta Jogging",
            resolveFollowListTopBarTitle(
                profileUsername = "   ",
                profileDisplayName = "  Pecinta   Jogging ",
                fallbackDisplayName = "Pengguna",
            ),
        )
        assertEquals(
            "User",
            resolveFollowListTopBarTitle(
                profileUsername = "",
                profileDisplayName = "",
                fallbackDisplayName = "User",
            ),
        )
    }
}
