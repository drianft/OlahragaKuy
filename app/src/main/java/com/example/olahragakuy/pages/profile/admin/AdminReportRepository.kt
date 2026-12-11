package com.example.olahragakuy.pages.profile.admin

import com.example.olahragakuy.pages.posts.LocalNotifications
import com.example.olahragakuy.pages.posts.NotificationType
import com.example.olahragakuy.pages.posts.NotificationUiModel
import com.example.olahragakuy.pages.posts.PostUiModel
import com.example.olahragakuy.pages.posts.buildPostImagePayloadFields
import com.example.olahragakuy.pages.posts.currentUserOrNull
import com.example.olahragakuy.pages.posts.parsePostImageUrlsFromRaw
import com.example.olahragakuy.pages.posts.resolveDisplayName
import com.example.olahragakuy.pages.posts.resolvePostImageUrls
import com.example.olahragakuy.pages.profile.user.UserPost
import com.example.olahragakuy.pages.profile.user.isValidUsernameFormat
import com.example.olahragakuy.pages.profile.user.normalizeDisplayName
import com.example.olahragakuy.pages.profile.user.normalizeUsername
import com.example.olahragakuy.pages.profile.user.validateDisplayName
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.adminReport
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val REPORTS_COLLECTION = "reports"
const val REPORT_STATUS_PENDING = "PENDING"
const val REPORT_STATUS_IGNORED = "IGNORED"
const val REPORT_STATUS_RESOLVED_DELETED = "RESOLVED_DELETED"
const val REPORT_STATUS_RESOLVED_WARNED = "RESOLVED_WARNED"

val RESOLVED_REPORT_STATUSES = listOf(
    REPORT_STATUS_IGNORED,
    REPORT_STATUS_RESOLVED_DELETED,
    REPORT_STATUS_RESOLVED_WARNED,
)

private const val ONE_HOUR_MILLIS = 60L * 60L * 1000L

/**
 * Representasi satu item riwayat tindakan admin (gabungan dari seluruh akun ber-role admin).
 */
data class AdminActionHistoryItem(
    val id: String,
    val report: AdminReportItem,
    val actionStatus: String,
    val actionLabel: String,
    val actionDateShort: String,
    val actionDateLong: String,
    val actionTimestampMillis: Long = 0L,
    val resolvedByUid: String = "",
    val resolvedByName: String = "Admin",
    val warningTitle: String = "",
    val warningDescription: String = "",
    val warningNotificationId: String = "",
    val warningRecipientUid: String = "",
    val deletedPostBackup: Map<String, Any?>? = null,
)

val SampleAdminHistoryItems = listOf(
    AdminActionHistoryItem(
        id = "history-1",
        report = AdminReportItem(
            id = "history-1",
            reportedUsername = "BibiOlahraga",
            reporterUsername = "PecintaJogging",
            reportCategory = "Kekerasan, kebencian atau eksploitasi",
            reportDate = "10 November 2026",
            type = AdminReportType.POST,
            contentPreview = "Always on Proces",
            postTime = "2 jam lalu",
            likesCount = 57,
            commentsCount = 4,
            sharesCount = 8,
            reportDescription = "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis...",
            postDocumentId = "sample-post-1",
        ),
        actionStatus = REPORT_STATUS_RESOLVED_DELETED,
        actionLabel = "Removed Post",
        actionDateShort = "24/11/2026",
        actionDateLong = "24 November 2026",
        actionTimestampMillis = 1_795_478_400_000L,
        resolvedByName = "BibiOlahraga",
    ),
    AdminActionHistoryItem(
        id = "history-2",
        report = AdminReportItem(
            id = "history-2",
            reportedUsername = "BolaKuy",
            reporterUsername = "RunnerBandung",
            reportCategory = "Hoax atau informasi palsu",
            reportDate = "12 November 2026",
            type = AdminReportType.LOCATION,
            contentPreview = "BolaKuy adalah ruang berkumpulnya para pemain...",
            postTime = "5 jam lalu",
            likesCount = 24,
            commentsCount = 2,
            sharesCount = 3,
            reportDescription = "Alamat lokasi tidak sesuai dengan titik peta sebenarnya.",
        ),
        actionStatus = REPORT_STATUS_RESOLVED_DELETED,
        actionLabel = "Removed Location",
        actionDateShort = "24/11/2026",
        actionDateLong = "24 November 2026",
        actionTimestampMillis = 1_795_474_800_000L,
        resolvedByName = "AdminLapangan",
    ),
    AdminActionHistoryItem(
        id = "history-3",
        report = AdminReportItem(
            id = "history-3",
            reportedUsername = "BibiOlahraga",
            reporterUsername = "PecintaJogging",
            reportCategory = "Kekerasan, kebencian atau eksploitasi",
            reportDate = "15 November 2026",
            type = AdminReportType.POST,
            contentPreview = "Always on Proces",
            postTime = "2 jam lalu",
            likesCount = 57,
            commentsCount = 4,
            sharesCount = 8,
            reportDescription = "Konten mengandung unsur vulgaritas yang perlu diperingatkan.",
            postDocumentId = "sample-post-3",
        ),
        actionStatus = REPORT_STATUS_RESOLVED_WARNED,
        actionLabel = "Warning sent",
        actionDateShort = "24/11/2026",
        actionDateLong = "24 November 2026",
        actionTimestampMillis = 1_795_471_200_000L,
        resolvedByName = "BibiOlahraga",
        warningTitle = "Vulgaritas",
        warningDescription = "Mohon jaga kesopanan konten sesuai pedoman komunitas.",
    ),
    AdminActionHistoryItem(
        id = "history-4",
        report = AdminReportItem(
            id = "history-4",
            reportedUsername = "KenanganIndah",
            reporterUsername = "BibiOlahraga",
            reportCategory = "Penipuan, penggelapan atau spam",
            reportDate = "18 November 2026",
            type = AdminReportType.COMMENT,
            contentPreview = "Ketika kalian jooging jangan lupa untuk abadikan moment saat kalian bersama ya...",
            postTime = "1 hari lalu",
            likesCount = 12,
            commentsCount = 1,
            sharesCount = 0,
            reportDescription = "Komentar berulang bersifat spam pada beberapa postingan.",
        ),
        actionStatus = REPORT_STATUS_RESOLVED_DELETED,
        actionLabel = "Removed Comment",
        actionDateShort = "20/11/2026",
        actionDateLong = "20 November 2026",
        actionTimestampMillis = 1_795_132_800_000L,
        resolvedByName = "AdminKomunitas",
    ),
)

internal fun parseAdminReportType(raw: String?): AdminReportType =
    AdminReportType.entries.firstOrNull {
        it.name.equals(raw?.trim(), ignoreCase = true) ||
            it.label.equals(raw?.trim(), ignoreCase = true)
    } ?: AdminReportType.POST

internal fun isWithinLastHour(
    createdAtMillis: Long,
    nowMillis: Long = System.currentTimeMillis(),
): Boolean {
    if (createdAtMillis <= 0L) return false
    val diff = nowMillis - createdAtMillis
    return diff in 0L..ONE_HOUR_MILLIS
}

internal fun formatReportDateIndonesian(
    millis: Long,
    language: AppLanguage = AppLanguage.ID,
): String {
    if (millis <= 0L) return "-"
    val locale = if (language == AppLanguage.EN) Locale.ENGLISH else Locale.forLanguageTag("id-ID")
    val formatter = SimpleDateFormat("d MMMM yyyy", locale)
    return formatter.format(Date(millis))
}

internal fun formatReportDateShort(
    millis: Long,
    language: AppLanguage = AppLanguage.ID,
): String {
    if (millis <= 0L) return "-"
    val locale = if (language == AppLanguage.EN) Locale.ENGLISH else Locale.forLanguageTag("id-ID")
    val formatter = SimpleDateFormat("dd/MM/yyyy", locale)
    return formatter.format(Date(millis))
}

internal fun formatAdminActionLabel(
    status: String,
    type: AdminReportType,
    language: AppLanguage? = null,
): String {
    if (language == null) {
        return when (status.trim().uppercase()) {
            REPORT_STATUS_RESOLVED_DELETED -> when (type) {
                AdminReportType.POST -> "Removed Post"
                AdminReportType.COMMENT -> "Removed Comment"
                AdminReportType.LOCATION -> "Removed Location"
                AdminReportType.ACCOUNT -> "Removed Account"
            }
            REPORT_STATUS_RESOLVED_WARNED -> "Warning sent"
            REPORT_STATUS_IGNORED -> "Ignored Report"
            else -> "Handled"
        }
    }
    val reportStrings = AppStringsProvider.get(language).adminReport
    return when (status.trim().uppercase()) {
        REPORT_STATUS_RESOLVED_DELETED -> when (type) {
            AdminReportType.POST -> reportStrings.actionRemovedPost
            AdminReportType.COMMENT -> reportStrings.actionRemovedComment
            AdminReportType.LOCATION -> reportStrings.actionRemovedLocation
            AdminReportType.ACCOUNT -> reportStrings.actionRemovedAccount
        }
        REPORT_STATUS_RESOLVED_WARNED -> reportStrings.actionWarningSent
        REPORT_STATUS_IGNORED -> reportStrings.actionIgnoredReport
        else -> reportStrings.actionHandledFallback
    }
}

internal fun parseAdminReportItem(
    id: String,
    data: Map<String, Any?>,
    nowMillis: Long = System.currentTimeMillis(),
    language: AppLanguage = AppLanguage.ID,
): AdminReportItem {
    val reportStrings = AppStringsProvider.get(language).adminReport
    val createdAtMillis = (data["createdAt"] as? Timestamp)?.toDate()?.time
        ?: (data["createdAtMillis"] as? Number)?.toLong()
        ?: 0L
    val reportedUserId = (data["reportedUserId"] as? String)?.trim().orEmpty()
    val reportedUsername = (data["reportedUsername"] as? String)?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?: reportStrings.defaultUserFallback
    val reporterUsername = (data["reporterUsername"] as? String)?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?: reportStrings.defaultUserFallback
    val reportCategory = (data["reportCategory"] as? String)?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?: DefaultAdminReportCategories.first()
    val reportDescription = (data["reportDescription"] as? String)?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?: reportStrings.noAdditionalDescriptionFallback
    val contentPreview = (data["contentPreview"] as? String)?.trim().orEmpty()
    val thumbnailUrl = (data["thumbnailUrl"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
    val imageUrls = resolveNormalizedImageUrls(
        rawImageUrls = data["imageUrls"],
        fallbackThumbnailUrl = thumbnailUrl.orEmpty(),
    )
    val postDocumentId = (data["postDocumentId"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
    val postTime = (data["postTime"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: "-"
    val likesCount = (data["likesCount"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0
    val commentsCount = (data["commentsCount"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0
    val sharesCount = (data["sharesCount"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0

    return AdminReportItem(
        id = id,
        reportedUserId = reportedUserId,
        reportedUsername = reportedUsername,
        reporterUsername = reporterUsername,
        reportCategory = reportCategory,
        reportDate = formatReportDateIndonesian(createdAtMillis, language),
        type = parseAdminReportType(data["type"] as? String),
        withinLastHour = isWithinLastHour(createdAtMillis, nowMillis),
        thumbnailUrl = thumbnailUrl,
        contentPreview = contentPreview,
        postTime = postTime,
        likesCount = likesCount,
        commentsCount = commentsCount,
        sharesCount = sharesCount,
        reportDescription = reportDescription,
        postDocumentId = postDocumentId,
        createdAtMillis = createdAtMillis,
        imageUrls = imageUrls,
    )
}

/**
 * Menormalisasi daftar URL foto (dari `List<*>` Firestore atau list lokal):
 * memangkas spasi, membuang string kosong/blank, mempertahankan urutan sambil deduplikasi,
 * dan fallback aman ke [fallbackThumbnailUrl] bila daftar utama kosong.
 */
internal fun resolveNormalizedImageUrls(
    rawImageUrls: Any?,
    fallbackThumbnailUrl: String = "",
): List<String> {
    val normalized = (rawImageUrls as? List<*>)
        .orEmpty()
        .mapNotNull { entry -> (entry as? String)?.trim()?.takeIf { it.isNotEmpty() } }
        .distinct()
    if (normalized.isNotEmpty()) return normalized
    val cleanFallback = fallbackThumbnailUrl.trim()
    return if (cleanFallback.isNotEmpty()) listOf(cleanFallback) else emptyList()
}

internal fun parseAdminActionHistoryItem(
    id: String,
    data: Map<String, Any?>,
    nowMillis: Long = System.currentTimeMillis(),
    language: AppLanguage? = null,
): AdminActionHistoryItem? {
    val status = (data["status"] as? String)?.trim().orEmpty()
    if (status !in RESOLVED_REPORT_STATUSES) return null

    val effectiveLanguage = language ?: AppLanguage.ID
    val reportStrings = AppStringsProvider.get(effectiveLanguage).adminReport
    val report = parseAdminReportItem(
        id = id,
        data = data,
        nowMillis = nowMillis,
        language = effectiveLanguage,
    )
    val resolvedAtMillis = (data["resolvedAt"] as? Timestamp)?.toDate()?.time
        ?: (data["resolvedAtMillis"] as? Number)?.toLong()
        ?: report.createdAtMillis
    val resolvedByUid = (data["resolvedBy"] as? String)?.trim().orEmpty()
    val resolvedByName = (data["resolvedByName"] as? String)?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?: reportStrings.defaultAdminFallback
    val warningTitle = (data["warningTitle"] as? String)?.trim().orEmpty()
    val warningDescription = (data["warningDescription"] as? String)?.trim().orEmpty()
    val warningNotificationId = (data["warningNotificationId"] as? String)?.trim().orEmpty()
    val warningRecipientUid = (data["warningRecipientUid"] as? String)?.trim().orEmpty()

    @Suppress("UNCHECKED_CAST")
    val deletedPostBackup = (data["deletedPostBackup"] as? Map<*, *>)
        ?.entries
        ?.mapNotNull { (k, v) -> (k as? String)?.let { key -> key to v } }
        ?.toMap()

    val backupImages = deletedPostBackup?.let { backup ->
        resolveNormalizedImageUrls(
            rawImageUrls = backup["imageUrls"],
            fallbackThumbnailUrl = (backup["imageUrl"] as? String).orEmpty(),
        )
    }.orEmpty()
    val mergedImageUrls = if (backupImages.isNotEmpty()) {
        backupImages
    } else {
        resolveNormalizedImageUrls(
            rawImageUrls = report.imageUrls,
            fallbackThumbnailUrl = report.thumbnailUrl.orEmpty(),
        )
    }
    val resolvedThumbnail = report.thumbnailUrl ?: mergedImageUrls.firstOrNull()
    val resolvedReport = report.copy(
        thumbnailUrl = resolvedThumbnail,
        imageUrls = mergedImageUrls,
    )

    return AdminActionHistoryItem(
        id = id,
        report = resolvedReport,
        actionStatus = status,
        actionLabel = formatAdminActionLabel(status, resolvedReport.type, language),
        actionDateShort = formatReportDateShort(resolvedAtMillis, effectiveLanguage),
        actionDateLong = formatReportDateIndonesian(resolvedAtMillis, effectiveLanguage),
        actionTimestampMillis = resolvedAtMillis,
        resolvedByUid = resolvedByUid,
        resolvedByName = resolvedByName,
        warningTitle = warningTitle,
        warningDescription = warningDescription,
        warningNotificationId = warningNotificationId,
        warningRecipientUid = warningRecipientUid,
        deletedPostBackup = deletedPostBackup,
    )
}

internal fun buildCreateReportPayload(
    type: AdminReportType,
    reportedUserId: String,
    reportedUsername: String,
    reporterUserId: String,
    reporterUsername: String,
    reportCategory: String,
    reportDescription: String,
    contentPreview: String,
    thumbnailUrl: String? = null,
    postDocumentId: String? = null,
    postTime: String = "",
    likesCount: Int = 0,
    commentsCount: Int = 0,
    sharesCount: Int = 0,
    createdAt: Any = FieldValue.serverTimestamp(),
    language: AppLanguage = AppLanguage.ID,
): Map<String, Any> {
    val defaultUser = AppStringsProvider.get(language).adminReport.defaultUserFallback
    val cleanReportedUsername = reportedUsername.trim().ifEmpty { defaultUser }.take(100)
    val cleanReporterUsername = reporterUsername.trim().ifEmpty { defaultUser }.take(100)
    val cleanCategory = reportCategory.trim().ifEmpty { DefaultAdminReportCategories.first() }.take(120)
    val cleanDescription = reportDescription.trim().take(1000)
    val cleanPreview = contentPreview.trim().take(500)

    return buildMap {
        put("type", type.name)
        put("status", REPORT_STATUS_PENDING)
        put("reportedUserId", reportedUserId.trim().take(128))
        put("reportedUsername", cleanReportedUsername)
        put("reporterUserId", reporterUserId.trim())
        put("reporterUsername", cleanReporterUsername)
        put("reportCategory", cleanCategory)
        put("reportDescription", cleanDescription)
        put("contentPreview", cleanPreview)
        if (!thumbnailUrl.isNullOrBlank()) {
            put("thumbnailUrl", thumbnailUrl.trim().take(1000))
        }
        if (!postDocumentId.isNullOrBlank()) {
            put("postDocumentId", postDocumentId.trim().take(128))
        }
        if (postTime.isNotBlank()) {
            put("postTime", postTime.trim().take(64))
        }
        put("likesCount", likesCount.coerceAtLeast(0))
        put("commentsCount", commentsCount.coerceAtLeast(0))
        put("sharesCount", sharesCount.coerceAtLeast(0))
        put("createdAt", createdAt)
    }
}

internal fun buildResolveReportPayload(
    status: String,
    resolvedBy: String,
    resolvedByName: String = "Admin",
    warningTitle: String? = null,
    warningDescription: String? = null,
    warningNotificationId: String? = null,
    warningRecipientUid: String? = null,
    deletedPostBackup: Map<String, Any>? = null,
    resolvedAt: Any = FieldValue.serverTimestamp(),
    language: AppLanguage = AppLanguage.ID,
): Map<String, Any> = buildMap {
    val defaultAdmin = AppStringsProvider.get(language).adminReport.defaultAdminFallback
    put("status", status)
    put("resolvedBy", resolvedBy.trim())
    put("resolvedByName", resolvedByName.trim().ifEmpty { defaultAdmin }.take(100))
    put("resolvedAt", resolvedAt)
    if (warningTitle != null) {
        put("warningTitle", warningTitle.trim().take(120))
    }
    if (warningDescription != null) {
        put("warningDescription", warningDescription.trim().take(1000))
    }
    if (!warningNotificationId.isNullOrBlank()) {
        put("warningNotificationId", warningNotificationId.trim().take(128))
    }
    if (!warningRecipientUid.isNullOrBlank()) {
        put("warningRecipientUid", warningRecipientUid.trim().take(128))
    }
    if (!deletedPostBackup.isNullOrEmpty()) {
        put("deletedPostBackup", deletedPostBackup)
    }
}

internal fun sanitizePostBackupMap(raw: Map<String, Any?>?): Map<String, Any>? {
    if (raw.isNullOrEmpty()) return null
    val allowedNonImageKeys = setOf(
        "authorId", "authorName", "authorDisplayName", "authorUsername",
        "caption", "category", "searchKeywords",
        "taggedFriendIds", "taggedFriends",
        "likes", "likedByIds", "likedByNames", "comment", "Share",
    )
    val resolvedImages = parsePostImageUrlsFromRaw(
        rawImageUrl = raw["imageUrl"],
        rawImageUrls = raw["imageUrls"],
    )
    return buildMap {
        raw.forEach { (key, value) ->
            if (key in allowedNonImageKeys && value != null) {
                put(key, value)
            }
        }
        if (resolvedImages.isNotEmpty()) {
            put("imageUrl", resolvedImages.first())
            put("imageUrls", resolvedImages)
        }
    }.takeIf { it.isNotEmpty() }
}

internal fun buildRestorePostPayload(
    item: AdminActionHistoryItem,
    restoredAt: Any = FieldValue.serverTimestamp(),
    language: AppLanguage = AppLanguage.ID,
): Map<String, Any>? {
    val postId = item.report.postDocumentId?.trim().orEmpty()
    if (postId.isEmpty()) return null

    val defaultUser = AppStringsProvider.get(language).adminReport.defaultUserFallback
    val backup = item.deletedPostBackup
    val authorId = ((backup?.get("authorId") as? String)?.trim()?.takeIf { it.isNotEmpty() })
        ?: item.report.reportedUserId.trim()
    val authorName = ((backup?.get("authorName") as? String)?.trim()?.takeIf { it.isNotEmpty() })
        ?: item.report.reportedUsername.trim().ifEmpty { defaultUser }
    val caption = ((backup?.get("caption") as? String) ?: item.report.contentPreview).take(2000)

    if (authorId.isEmpty()) return null

    val restoredDisplayName = (backup?.get("authorDisplayName") as? String)
        ?.let(::normalizeDisplayName)
        ?.takeIf { validateDisplayName(it) == null }
    val restoredUsername = (backup?.get("authorUsername") as? String)
        ?.let(::normalizeUsername)
        ?.takeIf(::isValidUsernameFormat)

    return buildMap {
        put("authorId", authorId.take(128))
        put("authorName", authorName.take(100))
        if (restoredDisplayName != null) {
            put("authorDisplayName", restoredDisplayName)
        }
        if (restoredUsername != null) {
            put("authorUsername", restoredUsername)
        }
        put("caption", caption)
        (backup?.get("category") as? String)?.takeIf { it.isNotBlank() }?.let {
            put("category", it.take(200))
        }
        (backup?.get("searchKeywords") as? List<*>)
            ?.mapNotNull { (it as? String)?.takeIf { s -> s.isNotBlank() } }
            ?.take(100)
            ?.takeIf { it.isNotEmpty() }
            ?.let { put("searchKeywords", it) }
        val resolvedImages = parsePostImageUrlsFromRaw(
            rawImageUrl = backup?.get("imageUrl"),
            rawImageUrls = backup?.get("imageUrls"),
        ).ifEmpty {
            resolvePostImageUrls(imageUrl = item.report.thumbnailUrl)
        }
        putAll(
            buildPostImagePayloadFields(
                imageUrl = resolvedImages.firstOrNull(),
                imageUrls = resolvedImages,
            ),
        )
        (backup?.get("taggedFriendIds") as? List<*>)
            ?.mapNotNull { it as? String }
            ?.take(50)
            ?.takeIf { it.isNotEmpty() }
            ?.let { put("taggedFriendIds", it) }
        (backup?.get("taggedFriends") as? List<*>)
            ?.filterIsInstance<Map<*, *>>()
            ?.take(50)
            ?.takeIf { it.isNotEmpty() }
            ?.let { put("taggedFriends", it) }
        put("likes", ((backup?.get("likes") as? Number)?.toLong() ?: item.report.likesCount.toLong()).coerceAtLeast(0L))
        (backup?.get("likedByIds") as? List<*>)
            ?.mapNotNull { it as? String }
            ?.take(500)
            ?.let { put("likedByIds", it) }
        (backup?.get("likedByNames") as? List<*>)
            ?.mapNotNull { it as? String }
            ?.take(500)
            ?.let { put("likedByNames", it) }
        put("comment", ((backup?.get("comment") as? Number)?.toLong() ?: item.report.commentsCount.toLong()).coerceAtLeast(0L))
        put("Share", ((backup?.get("Share") as? Number)?.toLong() ?: item.report.sharesCount.toLong()).coerceAtLeast(0L))
        put("createdAt", restoredAt)
    }
}

internal fun buildRestoreReportPayload(): Map<String, Any> = mapOf(
    "status" to REPORT_STATUS_PENDING,
    "resolvedBy" to FieldValue.delete(),
    "resolvedByName" to FieldValue.delete(),
    "resolvedAt" to FieldValue.delete(),
    "warningTitle" to FieldValue.delete(),
    "warningDescription" to FieldValue.delete(),
    "warningNotificationId" to FieldValue.delete(),
    "warningRecipientUid" to FieldValue.delete(),
    "deletedPostBackup" to FieldValue.delete(),
)

internal fun buildAdminWarningNotificationPayload(
    adminUid: String,
    adminDisplayName: String,
    postId: String?,
    title: String,
    description: String,
    createdAt: Any = FieldValue.serverTimestamp(),
    language: AppLanguage = AppLanguage.ID,
): Map<String, Any> {
    val reportStrings = AppStringsProvider.get(language).adminReport
    val cleanTitle = title.trim().ifEmpty { reportStrings.defaultWarningTitle }.take(120)
    val cleanDescription = description.trim().take(1000)
    val cleanAdminName = adminDisplayName.trim().ifEmpty { reportStrings.defaultAdminFallback }.take(100)
    return buildMap {
        put("actorId", adminUid.trim())
        put("actorName", cleanAdminName)
        if (!postId.isNullOrBlank()) {
            put("postId", postId.trim().take(100))
        }
        put("type", NotificationType.WARNING.code)
        put("title", cleanTitle)
        put("description", cleanDescription)
        put("createdAt", createdAt)
    }
}

internal fun buildReportSubmittedNotificationPayload(
    reporterUid: String,
    reportedUsername: String,
    postId: String?,
    reportCategory: String,
    createdAt: Any = FieldValue.serverTimestamp(),
    language: AppLanguage = AppLanguage.ID,
): Map<String, Any> {
    val reportStrings = AppStringsProvider.get(language).adminReport
    val cleanReported = reportedUsername.trim().ifEmpty { reportStrings.defaultUserFallback }.take(100)
    val cleanCategory = reportCategory.trim().ifEmpty { DefaultAdminReportCategories.first() }.take(120)
    val localizedCategory = reportStrings.localizeReportCategory(cleanCategory)
    val description = reportStrings.formatReportSubmittedNotifBody(cleanReported, localizedCategory)
    return buildMap {
        put("actorId", reporterUid.trim())
        put("actorName", reportStrings.defaultAdminActorBrand)
        if (!postId.isNullOrBlank()) {
            put("postId", postId.trim().take(100))
        }
        put("type", NotificationType.REPORT_SENT.code)
        put("title", reportStrings.reportSubmittedTitle)
        put("description", description.take(1000))
        put("createdAt", createdAt)
    }
}

internal fun recordReportSubmittedNotification(
    db: FirebaseFirestore,
    reporterUid: String,
    reportDocId: String,
    reportedUsername: String,
    postId: String?,
    reportCategory: String,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val cleanUid = reporterUid.trim()
    if (cleanUid.isEmpty()) return
    val reportStrings = AppStringsProvider.get(language).adminReport
    val cleanReported = reportedUsername.trim().ifEmpty { reportStrings.defaultUserFallback }.take(100)
    val cleanCategory = reportCategory.trim().ifEmpty { DefaultAdminReportCategories.first() }.take(120)
    val localizedCategory = reportStrings.localizeReportCategory(cleanCategory)
    val notifId = "report_sent_${reportDocId.ifBlank { System.currentTimeMillis().toString() }}"
    val title = reportStrings.reportSubmittedTitle
    val description = reportStrings.formatReportSubmittedNotifBody(cleanReported, localizedCategory)

    LocalNotifications.removeAll { it.id == notifId }
    LocalNotifications.add(
        0,
        NotificationUiModel(
            id = notifId,
            actorId = cleanUid,
            actorName = reportStrings.defaultAdminActorBrand,
            type = NotificationType.REPORT_SENT,
            postId = postId?.trim().orEmpty(),
            createdAtMillis = System.currentTimeMillis(),
            title = title,
            description = description,
        ),
    )

    val payload = buildReportSubmittedNotificationPayload(
        reporterUid = cleanUid,
        reportedUsername = cleanReported,
        postId = postId,
        reportCategory = cleanCategory,
        language = language,
    )
    db.collection("users")
        .document(cleanUid)
        .collection("notifications")
        .document(notifId)
        .set(payload)
}

internal fun mapAdminFirestoreError(
    error: Throwable,
    fallback: String,
    language: AppLanguage = AppLanguage.ID,
): String {
    val isDenied = (error as? FirebaseFirestoreException)?.code ==
        FirebaseFirestoreException.Code.PERMISSION_DENIED ||
        error.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true
    return if (isDenied) {
        AppStringsProvider.get(language).adminReport.errPermissionDeniedAdmin
    } else {
        error.localizedMessage?.takeIf { it.isNotBlank() } ?: fallback
    }
}

/**
 * Menentukan apakah sebuah laporan menargetkan akun/postingan milik admin yang sedang login.
 * Jika `reportedUserId` tersedia, pencocokan dilakukan langsung dengan UID; jika kosong (data lama),
 * dilakukan fallback pencocokan username/displayName secara case-insensitive.
 */
internal fun isSelfReportedByAdmin(
    report: AdminReportItem,
    currentAdminUid: String?,
    currentAdminUsernames: Set<String> = emptySet(),
): Boolean {
    val cleanUid = currentAdminUid?.trim().orEmpty()
    val reportedUid = report.reportedUserId.trim()
    if (cleanUid.isNotEmpty() && reportedUid.isNotEmpty()) {
        return reportedUid == cleanUid
    }
    if (reportedUid.isEmpty() && currentAdminUsernames.isNotEmpty()) {
        val reportedName = report.reportedUsername.trim()
        if (reportedName.isNotEmpty() &&
            currentAdminUsernames.any { it.equals(reportedName, ignoreCase = true) }
        ) {
            return true
        }
    }
    return false
}

internal fun excludeSelfReportedAdminReports(
    reports: List<AdminReportItem>,
    currentAdminUid: String?,
    currentAdminUsernames: Set<String> = emptySet(),
): List<AdminReportItem> =
    reports.filterNot { isSelfReportedByAdmin(it, currentAdminUid, currentAdminUsernames) }

internal fun excludeSelfReportedAdminHistory(
    items: List<AdminActionHistoryItem>,
    currentAdminUid: String?,
    currentAdminUsernames: Set<String> = emptySet(),
): List<AdminActionHistoryItem> =
    items.filterNot { isSelfReportedByAdmin(it.report, currentAdminUid, currentAdminUsernames) }

private fun initialAdminAliases(admin: FirebaseUser?): Set<String> =
    buildSet {
        admin?.displayName?.trim()?.takeIf { it.isNotEmpty() }?.let { add(it) }
        admin?.email?.substringBefore("@")?.trim()?.takeIf { it.isNotEmpty() }?.let { add(it) }
    }

private fun resolveAdminActorName(
    db: FirebaseFirestore,
    admin: FirebaseUser,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
    onResolved: (String) -> Unit,
) {
    val fallback = admin.resolveDisplayName(
        AppStringsProvider.get(language).adminReport.defaultAdminFallback,
    )
    db.collection("users")
        .document(admin.uid)
        .get()
        .addOnSuccessListener { doc ->
            val name = doc.getString("username")?.trim()?.takeIf { it.isNotEmpty() }
                ?: doc.getString("displayName")?.trim()?.takeIf { it.isNotEmpty() }
                ?: fallback
            onResolved(name)
        }
        .addOnFailureListener {
            onResolved(fallback)
        }
}

/**
 * Mengamati daftar laporan berstatus PENDING dari Firestore secara real-time.
 * Laporan terhadap akun/postingan milik admin yang sedang login otomatis dikecualikan agar
 * hanya dapat ditinjau dan ditindak oleh admin lain.
 */
fun observePendingAdminReports(
    db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    onReportsChanged: (List<AdminReportItem>) -> Unit,
    onError: (String) -> Unit,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
): ListenerRegistration {
    val currentAdmin = currentUserOrNull()
    val currentAdminUid = currentAdmin?.uid
    var adminAliases = initialAdminAliases(currentAdmin)
    var latestRawItems: List<AdminReportItem>? = null
    var disposed = false

    if (currentAdmin != null) {
        db.collection("users")
            .document(currentAdmin.uid)
            .get()
            .addOnSuccessListener { doc ->
                if (disposed) return@addOnSuccessListener
                val fetchedAliases = buildSet {
                    addAll(adminAliases)
                    doc.getString("username")?.trim()?.takeIf { it.isNotEmpty() }?.let { add(it) }
                    doc.getString("displayName")?.trim()?.takeIf { it.isNotEmpty() }?.let { add(it) }
                    doc.getString("name")?.trim()?.takeIf { it.isNotEmpty() }?.let { add(it) }
                }
                if (fetchedAliases != adminAliases) {
                    adminAliases = fetchedAliases
                    latestRawItems?.let { raw ->
                        onReportsChanged(
                            excludeSelfReportedAdminReports(raw, currentAdminUid, adminAliases),
                        )
                    }
                }
            }
    }

    val registration = db.collection(REPORTS_COLLECTION)
        .whereEqualTo("status", REPORT_STATUS_PENDING)
        .addSnapshotListener { snapshot, error ->
            if (disposed) return@addSnapshotListener
            if (error != null) {
                val reportStrings = AppStringsProvider.get(language).adminReport
                onError(mapAdminFirestoreError(error, reportStrings.errLoadReports, language))
                return@addSnapshotListener
            }
            val nowMillis = System.currentTimeMillis()
            val rawItems = snapshot?.documents.orEmpty()
                .map { doc -> parseAdminReportItem(doc.id, doc.data.orEmpty(), nowMillis, language) }
                .sortedByDescending { it.createdAtMillis }
            latestRawItems = rawItems
            onReportsChanged(
                excludeSelfReportedAdminReports(rawItems, currentAdminUid, adminAliases),
            )
        }

    return ListenerRegistration {
        disposed = true
        registration.remove()
    }
}

/**
 * Mengamati riwayat aksi moderasi dari SELURUH pengguna dengan role admin secara real-time.
 * Riwayat laporan yang menargetkan akun/postingan milik admin yang sedang login dikecualikan
 * agar admin tidak dapat memulihkan atau menghapus tindakan moderasi terhadap dirinya sendiri.
 */
fun observeAdminActionHistory(
    db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    onHistoryChanged: (List<AdminActionHistoryItem>) -> Unit,
    onError: (String) -> Unit,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
): ListenerRegistration {
    val currentAdmin = currentUserOrNull()
    val currentAdminUid = currentAdmin?.uid
    var adminAliases = initialAdminAliases(currentAdmin)
    var latestRawItems: List<AdminActionHistoryItem>? = null
    var disposed = false

    if (currentAdmin != null) {
        db.collection("users")
            .document(currentAdmin.uid)
            .get()
            .addOnSuccessListener { doc ->
                if (disposed) return@addOnSuccessListener
                val fetchedAliases = buildSet {
                    addAll(adminAliases)
                    doc.getString("username")?.trim()?.takeIf { it.isNotEmpty() }?.let { add(it) }
                    doc.getString("displayName")?.trim()?.takeIf { it.isNotEmpty() }?.let { add(it) }
                    doc.getString("name")?.trim()?.takeIf { it.isNotEmpty() }?.let { add(it) }
                }
                if (fetchedAliases != adminAliases) {
                    adminAliases = fetchedAliases
                    latestRawItems?.let { raw ->
                        onHistoryChanged(
                            excludeSelfReportedAdminHistory(raw, currentAdminUid, adminAliases),
                        )
                    }
                }
            }
    }

    val registration = db.collection(REPORTS_COLLECTION)
        .whereIn("status", RESOLVED_REPORT_STATUSES)
        .addSnapshotListener { snapshot, error ->
            if (disposed) return@addSnapshotListener
            if (error != null) {
                val reportStrings = AppStringsProvider.get(language).adminReport
                onError(mapAdminFirestoreError(error, reportStrings.errLoadHistory, language))
                return@addSnapshotListener
            }
            val nowMillis = System.currentTimeMillis()
            val rawItems = snapshot?.documents.orEmpty()
                .mapNotNull { doc ->
                    parseAdminActionHistoryItem(doc.id, doc.data.orEmpty(), nowMillis, language)
                }
                .sortedByDescending { it.actionTimestampMillis }
            latestRawItems = rawItems
            onHistoryChanged(
                excludeSelfReportedAdminHistory(rawItems, currentAdminUid, adminAliases),
            )
        }

    return ListenerRegistration {
        disposed = true
        registration.remove()
    }
}

/** Mengirim laporan baru untuk sebuah [PostUiModel] ke koleksi `reports`. */
fun submitPostReport(
    post: PostUiModel,
    reportCategory: String,
    reportDescription: String,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val reportStrings = AppStringsProvider.get(language).adminReport
    val user = currentUserOrNull()
    if (user == null) {
        onError(reportStrings.errSignInToReport)
        return
    }
    val payload = buildCreateReportPayload(
        type = AdminReportType.POST,
        reportedUserId = post.authorId,
        reportedUsername = post.authorName,
        reporterUserId = user.uid,
        reporterUsername = user.resolveDisplayName(reportStrings.defaultUserFallback),
        reportCategory = reportCategory,
        reportDescription = reportDescription,
        contentPreview = post.caption,
        thumbnailUrl = post.primaryImageUrl,
        postDocumentId = post.id,
        postTime = post.time,
        likesCount = post.likesCount.toInt(),
        commentsCount = post.commentsCount.toInt(),
        sharesCount = post.sharesCount.toInt(),
        language = language,
    )
    db.collection(REPORTS_COLLECTION)
        .add(payload)
        .addOnSuccessListener { docRef ->
            recordReportSubmittedNotification(
                db = db,
                reporterUid = user.uid,
                reportDocId = docRef.id,
                reportedUsername = post.authorName,
                postId = post.id,
                reportCategory = reportCategory,
                language = language,
            )
            onSuccess()
        }
        .addOnFailureListener { e ->
            onError(e.localizedMessage ?: reportStrings.errSubmitReportServer)
        }
}

/** Mengirim laporan baru untuk sebuah [UserPost] (dari halaman profil pengguna lain). */
fun submitUserPostReport(
    post: UserPost,
    reportedUserId: String,
    reportedUsername: String,
    reportCategory: String,
    reportDescription: String,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val reportStrings = AppStringsProvider.get(language).adminReport
    val user = currentUserOrNull()
    if (user == null) {
        onError(reportStrings.errSignInToReport)
        return
    }
    val payload = buildCreateReportPayload(
        type = AdminReportType.POST,
        reportedUserId = reportedUserId,
        reportedUsername = reportedUsername,
        reporterUserId = user.uid,
        reporterUsername = user.resolveDisplayName(reportStrings.defaultUserFallback),
        reportCategory = reportCategory,
        reportDescription = reportDescription,
        contentPreview = post.caption,
        thumbnailUrl = post.effectiveImageUrls.firstOrNull(),
        postDocumentId = post.documentId,
        postTime = post.time,
        language = language,
    )
    db.collection(REPORTS_COLLECTION)
        .add(payload)
        .addOnSuccessListener { docRef ->
            recordReportSubmittedNotification(
                db = db,
                reporterUid = user.uid,
                reportDocId = docRef.id,
                reportedUsername = reportedUsername,
                postId = post.documentId,
                reportCategory = reportCategory,
                language = language,
            )
            onSuccess()
        }
        .addOnFailureListener { e ->
            onError(e.localizedMessage ?: reportStrings.errSubmitReportServer)
        }
}

/** Mengabaikan laporan dengan memperbarui status menjadi `IGNORED` dan mencatat pelaksana admin. */
fun ignoreAdminReport(
    report: AdminReportItem,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val reportStrings = AppStringsProvider.get(language).adminReport
    val admin = currentUserOrNull()
    if (admin == null) {
        onError(reportStrings.errAdminSessionExpired)
        return
    }
    if (isSelfReportedByAdmin(report, admin.uid, initialAdminAliases(admin))) {
        onError(reportStrings.errSelfModeration)
        return
    }
    resolveAdminActorName(db, admin, language) { adminName ->
        val updates = buildResolveReportPayload(
            status = REPORT_STATUS_IGNORED,
            resolvedBy = admin.uid,
            resolvedByName = adminName,
            language = language,
        )
        db.collection(REPORTS_COLLECTION)
            .document(report.id)
            .update(updates)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e ->
                onError(mapAdminFirestoreError(e, reportStrings.errIgnoreReport, language))
            }
    }
}

/**
 * Menghapus postingan yang dilaporkan sekaligus menandai laporan sebagai `RESOLVED_DELETED`
 * secara atomik menggunakan WriteBatch. Snapshot data postingan disimpan agar bisa dipulihkan
 * lewat halaman History Action.
 */
fun deleteReportedPost(
    report: AdminReportItem,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val reportStrings = AppStringsProvider.get(language).adminReport
    val admin = currentUserOrNull()
    if (admin == null) {
        onError(reportStrings.errAdminSessionExpired)
        return
    }
    if (isSelfReportedByAdmin(report, admin.uid, initialAdminAliases(admin))) {
        onError(reportStrings.errSelfModeration)
        return
    }
    val postId = report.postDocumentId?.trim().orEmpty()

    fun commitDelete(adminName: String, backup: Map<String, Any>?) {
        val batch = db.batch()
        if (postId.isNotEmpty()) {
            batch.delete(db.collection("posts").document(postId))
        }
        val reportRef = db.collection(REPORTS_COLLECTION).document(report.id)
        batch.update(
            reportRef,
            buildResolveReportPayload(
                status = REPORT_STATUS_RESOLVED_DELETED,
                resolvedBy = admin.uid,
                resolvedByName = adminName,
                deletedPostBackup = backup,
                language = language,
            ),
        )
        batch.commit()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e ->
                onError(mapAdminFirestoreError(e, reportStrings.errDeleteReportedPost, language))
            }
    }

    resolveAdminActorName(db, admin, language) { adminName ->
        if (postId.isEmpty()) {
            commitDelete(adminName, null)
        } else {
            db.collection("posts")
                .document(postId)
                .get()
                .addOnSuccessListener { postDoc ->
                    val backup = sanitizePostBackupMap(postDoc.data)
                    commitDelete(adminName, backup)
                }
                .addOnFailureListener {
                    commitDelete(adminName, null)
                }
        }
    }
}

/**
 * Mengirim notifikasi peringatan ke `users/{reportedUserId}/notifications` sekaligus
 * menandai laporan sebagai `RESOLVED_WARNED` secara atomik.
 */
fun sendAdminWarningNotification(
    report: AdminReportItem,
    title: String,
    description: String,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val reportStrings = AppStringsProvider.get(language).adminReport
    val admin = currentUserOrNull()
    if (admin == null) {
        onError(reportStrings.errAdminSessionExpired)
        return
    }
    if (isSelfReportedByAdmin(report, admin.uid, initialAdminAliases(admin))) {
        onError(reportStrings.errSelfModeration)
        return
    }

    resolveAdminActorName(db, admin, language) { adminName ->
        fun commitWarningForUser(targetUid: String) {
            if (targetUid.trim() == admin.uid) {
                onError(reportStrings.errSelfModeration)
                return
            }
            val batch = db.batch()
            val notifRef = db.collection("users")
                .document(targetUid)
                .collection("notifications")
                .document()
            val notifPayload = buildAdminWarningNotificationPayload(
                adminUid = admin.uid,
                adminDisplayName = adminName,
                postId = report.postDocumentId,
                title = title,
                description = description,
                language = language,
            )
            batch.set(notifRef, notifPayload)

            val reportRef = db.collection(REPORTS_COLLECTION).document(report.id)
            batch.update(
                reportRef,
                buildResolveReportPayload(
                    status = REPORT_STATUS_RESOLVED_WARNED,
                    resolvedBy = admin.uid,
                    resolvedByName = adminName,
                    warningTitle = title,
                    warningDescription = description,
                    warningNotificationId = notifRef.id,
                    warningRecipientUid = targetUid,
                    language = language,
                ),
            )
            batch.commit()
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { e ->
                    onError(mapAdminFirestoreError(e, reportStrings.errSendWarning, language))
                }
        }

        val directUid = report.reportedUserId.trim()
        if (directUid.isNotEmpty()) {
            commitWarningForUser(directUid)
            return@resolveAdminActorName
        }

        // Fallback 1: cari authorId dari dokumen postingan jika tersedia
        val postId = report.postDocumentId?.trim().orEmpty()
        if (postId.isNotEmpty()) {
            db.collection("posts")
                .document(postId)
                .get()
                .addOnSuccessListener { postDoc ->
                    val authorId = postDoc.getString("authorId")?.trim().orEmpty()
                    if (authorId.isNotEmpty()) {
                        commitWarningForUser(authorId)
                    } else {
                        resolveUserIdByUsername(
                            db,
                            report.reportedUsername,
                            ::commitWarningForUser,
                            onError,
                            language,
                        )
                    }
                }
                .addOnFailureListener {
                    resolveUserIdByUsername(
                        db,
                        report.reportedUsername,
                        ::commitWarningForUser,
                        onError,
                        language,
                    )
                }
        } else {
            resolveUserIdByUsername(
                db,
                report.reportedUsername,
                ::commitWarningForUser,
                onError,
                language,
            )
        }
    }
}

/**
 * Menghapus permanen dokumen riwayat aksi dari koleksi `reports`.
 */
fun permanentlyDeleteAdminHistoryItem(
    item: AdminActionHistoryItem,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val reportStrings = AppStringsProvider.get(language).adminReport
    val admin = currentUserOrNull()
    if (admin == null) {
        onError(reportStrings.errAdminSessionExpired)
        return
    }
    if (isSelfReportedByAdmin(item.report, admin.uid, initialAdminAliases(admin))) {
        onError(reportStrings.errSelfModeration)
        return
    }
    val batch = db.batch()
    batch.delete(db.collection(REPORTS_COLLECTION).document(item.id))
    val postId = item.report.postDocumentId?.trim().orEmpty()
    if (item.actionStatus == REPORT_STATUS_RESOLVED_DELETED && postId.isNotEmpty()) {
        batch.delete(db.collection("posts").document(postId))
    }
    batch.commit()
        .addOnSuccessListener { onSuccess() }
        .addOnFailureListener { e ->
            onError(mapAdminFirestoreError(e, reportStrings.errPermanentDeleteHistory, language))
        }
}

/**
 * Memulihkan item riwayat aksi:
 * - Jika `RESOLVED_DELETED` dan memiliki data postingan: membuat ulang dokumen di `posts/{postId}`.
 * - Jika `RESOLVED_WARNED` dan memiliki ID notifikasi: menghapus notifikasi peringatan tersebut.
 * - Mengembalikan status dokumen laporan menjadi `PENDING` sehingga kembali muncul di Dashboard Report.
 */
fun restoreAdminHistoryItem(
    item: AdminActionHistoryItem,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val reportStrings = AppStringsProvider.get(language).adminReport
    val admin = currentUserOrNull()
    if (admin == null) {
        onError(reportStrings.errAdminSessionExpired)
        return
    }
    if (isSelfReportedByAdmin(item.report, admin.uid, initialAdminAliases(admin))) {
        onError(reportStrings.errSelfModeration)
        return
    }
    val batch = db.batch()
    if (item.actionStatus == REPORT_STATUS_RESOLVED_DELETED) {
        val postId = item.report.postDocumentId?.trim().orEmpty()
        val restorePayload = buildRestorePostPayload(item, language = language)
        if (postId.isNotEmpty() && restorePayload != null) {
            batch.set(db.collection("posts").document(postId), restorePayload)
        }
    }
    if (item.actionStatus == REPORT_STATUS_RESOLVED_WARNED) {
        val notifId = item.warningNotificationId.trim()
        val recipientUid = item.warningRecipientUid.trim().ifEmpty { item.report.reportedUserId.trim() }
        if (notifId.isNotEmpty() && recipientUid.isNotEmpty()) {
            batch.delete(
                db.collection("users")
                    .document(recipientUid)
                    .collection("notifications")
                    .document(notifId),
            )
        }
    }
    batch.update(
        db.collection(REPORTS_COLLECTION).document(item.id),
        buildRestoreReportPayload(),
    )
    batch.commit()
        .addOnSuccessListener { onSuccess() }
        .addOnFailureListener { e ->
            onError(mapAdminFirestoreError(e, reportStrings.errRestoreHistory, language))
        }
}

private fun resolveUserIdByUsername(
    db: FirebaseFirestore,
    username: String,
    onFound: (String) -> Unit,
    onError: (String) -> Unit,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val reportStrings = AppStringsProvider.get(language).adminReport
    val cleanName = username.trim()
    if (cleanName.isEmpty()) {
        onError(reportStrings.errMissingReportedUserId)
        return
    }
    db.collection("users")
        .whereEqualTo("username", cleanName)
        .limit(1)
        .get()
        .addOnSuccessListener { snap ->
            val foundId = snap.documents.firstOrNull()?.id
            if (!foundId.isNullOrBlank()) {
                onFound(foundId)
            } else {
                db.collection("users")
                    .whereEqualTo("displayName", cleanName)
                    .limit(1)
                    .get()
                    .addOnSuccessListener { displaySnap ->
                        val fallbackId = displaySnap.documents.firstOrNull()?.id
                        if (!fallbackId.isNullOrBlank()) {
                            onFound(fallbackId)
                        } else {
                            onError(reportStrings.formatTargetUserNotFound(cleanName))
                        }
                    }
                    .addOnFailureListener { e ->
                        onError(mapAdminFirestoreError(e, reportStrings.errFindTargetUser, language))
                    }
            }
        }
        .addOnFailureListener { e ->
            onError(mapAdminFirestoreError(e, reportStrings.errFindTargetUser, language))
        }
}

/**
 * Membaca daftar foto (`imageUrls` / `imageUrl`) secara read-only dari `posts/{postDocumentId}`
 * sekali (`get()`) untuk keperluan pratinjau multi-foto di layar detail admin.
 * Jika dokumen sudah dihapus, offline, atau tidak memiliki `imageUrls`, otomatis fallback aman
 * ke [fallbackThumbnailUrl]. Tidak mengubah skema maupun dokumen Firestore.
 */
internal fun fetchReportedPostImageUrls(
    postDocumentId: String?,
    fallbackThumbnailUrl: String = "",
    onResult: (List<String>) -> Unit,
    db: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
    val fallback = resolveNormalizedImageUrls(
        rawImageUrls = null,
        fallbackThumbnailUrl = fallbackThumbnailUrl,
    )
    val cleanPostId = postDocumentId?.trim().orEmpty()
    if (cleanPostId.isEmpty()) {
        onResult(fallback)
        return
    }
    db.collection("posts")
        .document(cleanPostId)
        .get()
        .addOnSuccessListener { snap ->
            if (!snap.exists()) {
                onResult(fallback)
                return@addOnSuccessListener
            }
            val fromPost = resolveNormalizedImageUrls(
                rawImageUrls = snap.get("imageUrls"),
                fallbackThumbnailUrl = snap.getString("imageUrl").orEmpty(),
            )
            onResult(if (fromPost.isNotEmpty()) fromPost else fallback)
        }
        .addOnFailureListener {
            onResult(fallback)
        }
}
