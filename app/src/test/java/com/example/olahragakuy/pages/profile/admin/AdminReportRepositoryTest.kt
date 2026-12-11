package com.example.olahragakuy.pages.profile.admin

import com.example.olahragakuy.pages.posts.NotificationType
import com.example.olahragakuy.pages.posts.parseNotificationUiModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminReportRepositoryTest {

    @Test
    fun parseAdminReportItemMapsAllFieldsAndLastHourFlag() {
        val nowMillis = 1_760_000_000_000L
        val thirtyMinutesAgo = nowMillis - 30L * 60L * 1000L

        val item = parseAdminReportItem(
            id = "rep-123",
            data = mapOf(
                "type" to "POST",
                "reportedUserId" to "uid-bibi",
                "reportedUsername" to "BibiOlahraga",
                "reporterUsername" to "PecintaJogging",
                "reportCategory" to "Aktivitas ilegal",
                "reportDescription" to "Konten melanggar pedoman komunitas.",
                "contentPreview" to "Always on Proces",
                "thumbnailUrl" to "https://example.com/photo.jpg",
                "postDocumentId" to "post-77",
                "postTime" to "2 jam lalu",
                "likesCount" to 12L,
                "commentsCount" to 3L,
                "sharesCount" to 1L,
                "createdAtMillis" to thirtyMinutesAgo,
            ),
            nowMillis = nowMillis,
        )

        assertEquals("rep-123", item.id)
        assertEquals(AdminReportType.POST, item.type)
        assertEquals("uid-bibi", item.reportedUserId)
        assertEquals("BibiOlahraga", item.reportedUsername)
        assertEquals("PecintaJogging", item.reporterUsername)
        assertEquals("Aktivitas ilegal", item.reportCategory)
        assertEquals("Konten melanggar pedoman komunitas.", item.reportDescription)
        assertEquals("Always on Proces", item.contentPreview)
        assertEquals("https://example.com/photo.jpg", item.thumbnailUrl)
        assertEquals("post-77", item.postDocumentId)
        assertEquals(12, item.likesCount)
        assertEquals(3, item.commentsCount)
        assertEquals(1, item.sharesCount)
        assertTrue(item.withinLastHour)
    }

    @Test
    fun isWithinLastHourHandlesOlderAndMissingTimestamps() {
        val now = 1_760_000_000_000L
        assertTrue(isWithinLastHour(now - 59L * 60L * 1000L, now))
        assertFalse(isWithinLastHour(now - 61L * 60L * 1000L, now))
        assertFalse(isWithinLastHour(0L, now))
    }

    @Test
    fun buildCreateReportPayloadMatchesAllowedSchemaAndBounds() {
        val payload = buildCreateReportPayload(
            type = AdminReportType.POST,
            reportedUserId = "uid-target",
            reportedUsername = "  BibiOlahraga  ",
            reporterUserId = "uid-reporter",
            reporterUsername = "PecintaJogging",
            reportCategory = "Hoax atau informasi palsu",
            reportDescription = "  Informasi menyesatkan  ",
            contentPreview = "Caption postingan",
            thumbnailUrl = null,
            postDocumentId = "post-99",
            postTime = "1 jam lalu",
            likesCount = -5,
            commentsCount = 2,
            sharesCount = 1,
            createdAt = "SERVER_TIME",
        )

        assertEquals("POST", payload["type"])
        assertEquals(REPORT_STATUS_PENDING, payload["status"])
        assertEquals("uid-target", payload["reportedUserId"])
        assertEquals("BibiOlahraga", payload["reportedUsername"])
        assertEquals("uid-reporter", payload["reporterUserId"])
        assertEquals("PecintaJogging", payload["reporterUsername"])
        assertEquals("Hoax atau informasi palsu", payload["reportCategory"])
        assertEquals("Informasi menyesatkan", payload["reportDescription"])
        assertEquals("post-99", payload["postDocumentId"])
        assertEquals(0, payload["likesCount"])
        assertNull(payload["thumbnailUrl"])
        assertEquals("SERVER_TIME", payload["createdAt"])
    }

    @Test
    fun buildResolveReportAndWarningPayloadsMatchExpectedStructure() {
        val resolve = buildResolveReportPayload(
            status = REPORT_STATUS_RESOLVED_WARNED,
            resolvedBy = "uid-admin",
            resolvedByName = "AdminUtama",
            warningTitle = "Peringatan Keras",
            warningDescription = "Harap patuhi aturan komunitas.",
            warningNotificationId = "notif-123",
            warningRecipientUid = "uid-user",
            resolvedAt = "SERVER_TIME",
        )
        assertEquals(REPORT_STATUS_RESOLVED_WARNED, resolve["status"])
        assertEquals("uid-admin", resolve["resolvedBy"])
        assertEquals("AdminUtama", resolve["resolvedByName"])
        assertEquals("Peringatan Keras", resolve["warningTitle"])
        assertEquals("Harap patuhi aturan komunitas.", resolve["warningDescription"])
        assertEquals("notif-123", resolve["warningNotificationId"])
        assertEquals("uid-user", resolve["warningRecipientUid"])

        val warningNotif = buildAdminWarningNotificationPayload(
            adminUid = "uid-admin",
            adminDisplayName = "Admin Utama",
            postId = "post-99",
            title = "  ",
            description = "Konten Anda melanggar aturan.",
            createdAt = "SERVER_TIME",
        )
        assertEquals("uid-admin", warningNotif["actorId"])
        assertEquals("Admin Utama", warningNotif["actorName"])
        assertEquals("post-99", warningNotif["postId"])
        assertEquals(NotificationType.WARNING.code, warningNotif["type"])
        assertEquals("Notifikasi Warning", warningNotif["title"])
        assertEquals("Konten Anda melanggar aturan.", warningNotif["description"])
    }

    @Test
    fun parseAdminActionHistoryItemMapsResolvedReportsAcrossAdminsAndSkipsPending() {
        assertNull(
            parseAdminActionHistoryItem(
                id = "pending-1",
                data = mapOf("status" to REPORT_STATUS_PENDING),
            ),
        )

        val deletedHistory = parseAdminActionHistoryItem(
            id = "hist-del",
            data = mapOf(
                "type" to "POST",
                "status" to REPORT_STATUS_RESOLVED_DELETED,
                "reportedUserId" to "uid-bibi",
                "reportedUsername" to "BibiOlahraga",
                "reporterUsername" to "PecintaJogging",
                "reportCategory" to "Kekerasan, kebencian atau eksploitasi",
                "reportDescription" to "Deskripsi laporan",
                "contentPreview" to "Always on Proces",
                "postDocumentId" to "post-42",
                "createdAtMillis" to 1_794_268_800_000L,
                "resolvedAtMillis" to 1_795_478_400_000L,
                "resolvedBy" to "uid-admin-2",
                "resolvedByName" to "AdminLain",
                "deletedPostBackup" to mapOf(
                    "authorId" to "uid-bibi",
                    "authorName" to "BibiOlahraga",
                    "caption" to "Always on Proces",
                    "likes" to 57L,
                ),
            ),
        )
        assertNotNull(deletedHistory)
        assertEquals("Removed Post", deletedHistory!!.actionLabel)
        assertEquals("AdminLain", deletedHistory.resolvedByName)
        assertEquals("uid-admin-2", deletedHistory.resolvedByUid)
        assertEquals("Always on Proces", deletedHistory.deletedPostBackup?.get("caption"))

        val warnedHistory = parseAdminActionHistoryItem(
            id = "hist-warn",
            data = mapOf(
                "type" to "POST",
                "status" to REPORT_STATUS_RESOLVED_WARNED,
                "reportedUsername" to "BibiOlahraga",
                "reporterUsername" to "PecintaJogging",
                "reportCategory" to "Aktivitas ilegal",
                "resolvedByName" to "BibiAdmin",
                "warningTitle" to "Vulgaritas",
                "warningNotificationId" to "notif-77",
                "warningRecipientUid" to "uid-bibi",
            ),
        )
        assertEquals("Warning sent", warnedHistory?.actionLabel)
        assertEquals("Vulgaritas", warnedHistory?.warningTitle)
        assertEquals("notif-77", warnedHistory?.warningNotificationId)
        assertEquals("Removed Comment", formatAdminActionLabel(REPORT_STATUS_RESOLVED_DELETED, AdminReportType.COMMENT))
        assertEquals("Removed Location", formatAdminActionLabel(REPORT_STATUS_RESOLVED_DELETED, AdminReportType.LOCATION))
        assertEquals("Ignored Report", formatAdminActionLabel(REPORT_STATUS_IGNORED, AdminReportType.POST))
    }

    @Test
    fun buildRestorePostPayloadUsesBackupAndFallsBackToReportFields() {
        val withBackup = SampleAdminHistoryItems.first().copy(
            report = SampleAdminHistoryItems.first().report.copy(
                reportedUserId = "uid-bibi",
                postDocumentId = "post-42",
            ),
            deletedPostBackup = mapOf(
                "authorId" to "uid-bibi",
                "authorName" to "BibiOlahraga",
                "caption" to "Caption Asli",
                "category" to "Kardio",
                "likes" to 57L,
            ),
        )
        val restoredFromBackup = buildRestorePostPayload(withBackup, restoredAt = "SERVER_TIME")
        assertNotNull(restoredFromBackup)
        assertEquals("uid-bibi", restoredFromBackup!!["authorId"])
        assertEquals("Caption Asli", restoredFromBackup["caption"])
        assertEquals("Kardio", restoredFromBackup["category"])
        assertEquals(57L, restoredFromBackup["likes"])
        assertEquals("SERVER_TIME", restoredFromBackup["createdAt"])

        val fallbackOnly = SampleAdminHistoryItems.first().copy(
            report = SampleAdminHistoryItems.first().report.copy(
                reportedUserId = "uid-bibi",
                postDocumentId = "post-42",
            ),
            deletedPostBackup = null,
        )
        val restoredFallback = buildRestorePostPayload(fallbackOnly, restoredAt = "SERVER_TIME")
        assertNotNull(restoredFallback)
        assertEquals("Always on Proces", restoredFallback!!["caption"])
        assertEquals(57L, restoredFallback["likes"])

        val restoreReportPayload = buildRestoreReportPayload()
        assertEquals(REPORT_STATUS_PENDING, restoreReportPayload["status"])
        assertTrue(restoreReportPayload.containsKey("resolvedBy"))
        assertTrue(restoreReportPayload.containsKey("deletedPostBackup"))
    }

    @Test
    fun parseNotificationUiModelSupportsAdminWarning() {
        val notif = parseNotificationUiModel(
            id = "warn-1",
            data = mapOf(
                "actorId" to "uid-admin",
                "actorName" to "Admin OlahragaKuy",
                "postId" to "post-99",
                "type" to "WARNING",
                "title" to "Notifikasi Warning",
                "description" to "Postingan Anda mengandung ujaran kebencian.",
                "createdAtMillis" to 1_760_000_000_000L,
            ),
        )
        assertEquals(NotificationType.WARNING, notif?.type)
        assertEquals("Notifikasi Warning", notif?.title)
        assertEquals("Postingan Anda mengandung ujaran kebencian.", notif?.description)
        assertEquals("post-99", notif?.postId)
    }

    @Test
    fun buildAndParseReportSubmittedNotificationMatchesExpectedSchema() {
        val payload = buildReportSubmittedNotificationPayload(
            reporterUid = "uid-reporter",
            reportedUsername = "BibiOlahraga",
            postId = "post-77",
            reportCategory = "Penipuan, penggelapan atau spam",
            createdAt = "SERVER_TIME",
        )
        assertEquals("uid-reporter", payload["actorId"])
        assertEquals("Admin OlahragaKuy", payload["actorName"])
        assertEquals("post-77", payload["postId"])
        assertEquals(NotificationType.REPORT_SENT.code, payload["type"])
        assertEquals("Laporan Berhasil Dikirim", payload["title"])
        assertTrue((payload["description"] as String).contains("@BibiOlahraga"))
        assertEquals("SERVER_TIME", payload["createdAt"])

        val parsed = parseNotificationUiModel(
            id = "report_sent_rep1",
            data = payload + ("createdAtMillis" to 1_760_000_000_000L),
        )
        assertEquals(NotificationType.REPORT_SENT, parsed?.type)
        assertEquals("Laporan Berhasil Dikirim", parsed?.title)
        assertEquals("post-77", parsed?.postId)
    }

    @Test
    fun excludeSelfReportedAdminReportsHidesOwnReportsButShowsToOtherAdmins() {
        val jamesReport = AdminReportItem(
            id = "rep-james",
            reportedUserId = "uid-james",
            reportedUsername = "James",
            reporterUsername = "ian",
            reportCategory = "Penipuan, penggelapan atau spam",
            reportDate = "28 November 2026",
        )
        val otherUserReport = AdminReportItem(
            id = "rep-other",
            reportedUserId = "uid-budi",
            reportedUsername = "Budi",
            reporterUsername = "ian",
            reportCategory = "Aktivitas ilegal",
            reportDate = "28 November 2026",
        )
        val legacyJamesReport = AdminReportItem(
            id = "rep-james-legacy",
            reportedUserId = "",
            reportedUsername = "james",
            reporterUsername = "ian",
            reportCategory = "Aktivitas ilegal",
            reportDate = "28 November 2026",
        )

        val allReports = listOf(jamesReport, otherUserReport, legacyJamesReport)

        // Saat James login sebagai admin, laporan atas dirinya disembunyikan
        val visibleToJames = excludeSelfReportedAdminReports(
            reports = allReports,
            currentAdminUid = "uid-james",
            currentAdminUsernames = setOf("James"),
        )
        assertEquals(listOf("rep-other"), visibleToJames.map { it.id })

        // Saat admin lain (ian) login, semua laporan termasuk milik James tetap muncul
        val visibleToOtherAdmin = excludeSelfReportedAdminReports(
            reports = allReports,
            currentAdminUid = "uid-ian",
            currentAdminUsernames = setOf("ian"),
        )
        assertEquals(listOf("rep-james", "rep-other", "rep-james-legacy"), visibleToOtherAdmin.map { it.id })

        // Riwayat aksi terhadap diri sendiri juga disembunyikan dari admin bersangkutan
        val historyItems = listOf(
            SampleAdminHistoryItems.first().copy(id = "h-james", report = jamesReport),
            SampleAdminHistoryItems.first().copy(id = "h-other", report = otherUserReport),
        )
        val historyForJames = excludeSelfReportedAdminHistory(
            items = historyItems,
            currentAdminUid = "uid-james",
            currentAdminUsernames = setOf("James"),
        )
        assertEquals(listOf("h-other"), historyForJames.map { it.id })
    }

    @Test
    fun sanitizePostBackupMapPreservesAndNormalizesMultiPhotoAndLegacyFields() {
        val overlongUrl = "https://example.com/" + "a".repeat(1005)
        val sanitizedMulti = sanitizePostBackupMap(
            mapOf(
                "authorId" to "uid-bibi",
                "caption" to "Lari pagi 5 foto",
                "imageUrl" to "https://example.com/legacy.jpg",
                "imageUrls" to listOf(
                    "  https://example.com/1.jpg  ",
                    "   ",
                    123,
                    "https://example.com/1.jpg",
                    "https://example.com/2.jpg",
                    overlongUrl,
                    "https://example.com/3.jpg",
                    "https://example.com/4.jpg",
                    "https://example.com/5.jpg",
                    "https://example.com/6.jpg",
                ),
                "disallowedField" to "should-be-dropped",
            ),
        )
        assertNotNull(sanitizedMulti)
        assertFalse("disallowedField" in sanitizedMulti!!)
        assertEquals("https://example.com/1.jpg", sanitizedMulti["imageUrl"])
        assertEquals(
            listOf(
                "https://example.com/1.jpg",
                "https://example.com/2.jpg",
                "https://example.com/3.jpg",
                "https://example.com/4.jpg",
                "https://example.com/5.jpg",
            ),
            sanitizedMulti["imageUrls"],
        )

        val sanitizedLegacy = sanitizePostBackupMap(
            mapOf(
                "authorId" to "uid-bibi",
                "caption" to "Legacy 1 foto",
                "imageUrl" to "  https://example.com/single.jpg  ",
            ),
        )
        assertNotNull(sanitizedLegacy)
        assertEquals("https://example.com/single.jpg", sanitizedLegacy!!["imageUrl"])
        assertEquals(listOf("https://example.com/single.jpg"), sanitizedLegacy["imageUrls"])

        val sanitizedTextOnly = sanitizePostBackupMap(
            mapOf(
                "authorId" to "uid-bibi",
                "caption" to "Teks saja",
                "imageUrl" to "",
                "imageUrls" to emptyList<String>(),
            ),
        )
        assertNotNull(sanitizedTextOnly)
        assertEquals("Teks saja", sanitizedTextOnly!!["caption"])
        assertFalse("imageUrl" in sanitizedTextOnly)
        assertFalse("imageUrls" in sanitizedTextOnly)
    }

    @Test
    fun buildRestorePostPayloadRestoresMultiPhotoLegacyFallbackAndTextOnlyPosts() {
        val baseItem = SampleAdminHistoryItems.first().copy(
            report = SampleAdminHistoryItems.first().report.copy(
                reportedUserId = "uid-bibi",
                postDocumentId = "post-multi",
                thumbnailUrl = null,
            ),
        )

        // 1. Multi-foto backup (> 5 foto + duplikat + blank) -> dipulihkan maks 5 & sinkron imageUrl
        val restoredMulti = buildRestorePostPayload(
            item = baseItem.copy(
                deletedPostBackup = mapOf(
                    "authorId" to "uid-bibi",
                    "authorName" to "BibiOlahraga",
                    "caption" to "Multi foto",
                    "imageUrls" to listOf(
                        "https://example.com/a.jpg",
                        "https://example.com/b.jpg",
                        "https://example.com/c.jpg",
                        "https://example.com/d.jpg",
                        "https://example.com/e.jpg",
                        "https://example.com/f.jpg",
                    ),
                ),
            ),
            restoredAt = "SERVER_TIME",
        )
        assertNotNull(restoredMulti)
        assertEquals("https://example.com/a.jpg", restoredMulti!!["imageUrl"])
        assertEquals(
            listOf(
                "https://example.com/a.jpg",
                "https://example.com/b.jpg",
                "https://example.com/c.jpg",
                "https://example.com/d.jpg",
                "https://example.com/e.jpg",
            ),
            restoredMulti["imageUrls"],
        )

        // 2. Legacy 1-foto backup (hanya imageUrl)
        val restoredLegacy = buildRestorePostPayload(
            item = baseItem.copy(
                deletedPostBackup = mapOf(
                    "authorId" to "uid-bibi",
                    "authorName" to "BibiOlahraga",
                    "caption" to "Legacy foto",
                    "imageUrl" to "https://example.com/legacy.jpg",
                ),
            ),
            restoredAt = "SERVER_TIME",
        )
        assertNotNull(restoredLegacy)
        assertEquals("https://example.com/legacy.jpg", restoredLegacy!!["imageUrl"])
        assertEquals(listOf("https://example.com/legacy.jpg"), restoredLegacy["imageUrls"])

        // 3. Fallback ke report.thumbnailUrl saat backup null
        val restoredThumbnailFallback = buildRestorePostPayload(
            item = baseItem.copy(
                report = baseItem.report.copy(thumbnailUrl = "https://example.com/thumb.jpg"),
                deletedPostBackup = null,
            ),
            restoredAt = "SERVER_TIME",
        )
        assertNotNull(restoredThumbnailFallback)
        assertEquals("https://example.com/thumb.jpg", restoredThumbnailFallback!!["imageUrl"])
        assertEquals(listOf("https://example.com/thumb.jpg"), restoredThumbnailFallback["imageUrls"])

        // 4. Post teks saja (tanpa gambar di backup & thumbnailUrl) -> imageUrl = "", tanpa key imageUrls
        val restoredTextOnly = buildRestorePostPayload(
            item = baseItem.copy(
                report = baseItem.report.copy(thumbnailUrl = null),
                deletedPostBackup = mapOf(
                    "authorId" to "uid-bibi",
                    "authorName" to "BibiOlahraga",
                    "caption" to "Post teks saja",
                ),
            ),
            restoredAt = "SERVER_TIME",
        )
        assertNotNull(restoredTextOnly)
        assertEquals("", restoredTextOnly!!["imageUrl"])
        assertFalse("imageUrls" in restoredTextOnly)
    }

    @Test
    fun parseAdminActionHistoryItemFallsBackToBackupThumbnailForMultiPhotoPost() {
        val history = parseAdminActionHistoryItem(
            id = "hist-multi-thumb",
            data = mapOf(
                "type" to "POST",
                "status" to REPORT_STATUS_RESOLVED_DELETED,
                "reportedUserId" to "uid-bibi",
                "reportedUsername" to "BibiOlahraga",
                "reporterUsername" to "PecintaJogging",
                "reportCategory" to "Aktivitas ilegal",
                "postDocumentId" to "post-multi-1",
                "deletedPostBackup" to mapOf(
                    "authorId" to "uid-bibi",
                    "caption" to "Backup multi foto",
                    "imageUrls" to listOf(
                        "https://example.com/first.jpg",
                        "https://example.com/second.jpg",
                    ),
                ),
            ),
        )
        assertNotNull(history)
        assertEquals("https://example.com/first.jpg", history!!.report.thumbnailUrl)
        assertEquals(
            listOf("https://example.com/first.jpg", "https://example.com/second.jpg"),
            history.report.imageUrls,
        )
    }

    @Test
    fun resolveNormalizedImageUrlsTrimsDeduplicatesAndFallsBackToThumbnail() {
        val multi = resolveNormalizedImageUrls(
            rawImageUrls = listOf(
                "  https://example.com/1.jpg  ",
                "",
                "   ",
                123,
                "https://example.com/2.jpg",
                "https://example.com/1.jpg",
                " https://example.com/3.jpg ",
            ),
            fallbackThumbnailUrl = "https://example.com/thumb.jpg",
        )
        assertEquals(
            listOf(
                "https://example.com/1.jpg",
                "https://example.com/2.jpg",
                "https://example.com/3.jpg",
            ),
            multi,
        )

        val fallbackOnly = resolveNormalizedImageUrls(
            rawImageUrls = listOf("", "   ", null),
            fallbackThumbnailUrl = "  https://example.com/thumb.jpg  ",
        )
        assertEquals(listOf("https://example.com/thumb.jpg"), fallbackOnly)

        val nullFallback = resolveNormalizedImageUrls(
            rawImageUrls = null,
            fallbackThumbnailUrl = "https://example.com/only.jpg",
        )
        assertEquals(listOf("https://example.com/only.jpg"), nullFallback)

        val empty = resolveNormalizedImageUrls(
            rawImageUrls = emptyList<String>(),
            fallbackThumbnailUrl = "   ",
        )
        assertTrue(empty.isEmpty())
    }

    @Test
    fun parseAdminReportItemPopulatesImageUrlsWithFallbackToThumbnail() {
        val fromThumbnail = parseAdminReportItem(
            id = "rep-thumb",
            data = mapOf(
                "type" to "POST",
                "reportedUsername" to "BibiOlahraga",
                "reporterUsername" to "PecintaJogging",
                "thumbnailUrl" to "https://example.com/single.jpg",
            ),
        )
        assertEquals(listOf("https://example.com/single.jpg"), fromThumbnail.imageUrls)

        val fromMultiList = parseAdminReportItem(
            id = "rep-multi",
            data = mapOf(
                "type" to "POST",
                "reportedUsername" to "BibiOlahraga",
                "reporterUsername" to "PecintaJogging",
                "thumbnailUrl" to "https://example.com/1.jpg",
                "imageUrls" to listOf(" https://example.com/1.jpg ", "https://example.com/2.jpg"),
            ),
        )
        assertEquals(
            listOf("https://example.com/1.jpg", "https://example.com/2.jpg"),
            fromMultiList.imageUrls,
        )
    }

    @Test
    fun parseAdminActionHistoryItemExtractsLegacySingleBackupImageUrlIntoImageUrls() {
        val history = parseAdminActionHistoryItem(
            id = "hist-legacy-img",
            data = mapOf(
                "type" to "POST",
                "status" to REPORT_STATUS_RESOLVED_DELETED,
                "reportedUserId" to "uid-bibi",
                "reportedUsername" to "BibiOlahraga",
                "reporterUsername" to "PecintaJogging",
                "reportCategory" to "Aktivitas ilegal",
                "deletedPostBackup" to mapOf(
                    "authorId" to "uid-bibi",
                    "imageUrl" to "  https://example.com/legacy.jpg  ",
                ),
            ),
        )
        assertNotNull(history)
        assertEquals("https://example.com/legacy.jpg", history!!.report.thumbnailUrl)
        assertEquals(listOf("https://example.com/legacy.jpg"), history.report.imageUrls)
    }
}
