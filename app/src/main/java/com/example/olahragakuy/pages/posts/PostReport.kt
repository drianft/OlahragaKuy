package com.example.olahragakuy.pages.posts

import androidx.compose.runtime.mutableStateMapOf
import com.example.olahragakuy.pages.profile.admin.recordReportSubmittedNotification
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStrings
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.feed
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException

const val MAX_POST_REPORT_DETAIL_LENGTH = 300

/**
 * Pilihan alasan pelaporan postingan yang selaras dengan nilai komunitas OlahragaKuy.
 * Properti [label] adalah nilai kanonis yang ditulis ke `reports.reportCategory` di Firestore;
 * gunakan [localizedLabel] untuk merender teks tampilan UI sesuai bahasa aktif.
 */
enum class PostReportReason(val label: String) {
    SPAM("Spam atau promosi berlebihan"),
    HARASSMENT("Perundungan, ejekan, atau bahasa kasar"),
    BODY_SHAMING("Body shaming atau merendahkan pemula"),
    MISINFORMATION("Info olahraga/kesehatan menyesatkan"),
    PRIVACY("Membagikan privasi atau lokasi tanpa izin"),
    INAPPROPRIATE("Konten tidak pantas"),
    OTHER("Lainnya"),
}

/** Mengembalikan label tampilan UI alasan laporan sesuai [strings] tanpa mengubah [PostReportReason.label]. */
fun PostReportReason.localizedLabel(strings: AppStrings): String = when (this) {
    PostReportReason.SPAM -> strings.feed.reportReasonSpam
    PostReportReason.HARASSMENT -> strings.feed.reportReasonHarassment
    PostReportReason.BODY_SHAMING -> strings.feed.reportReasonBodyShaming
    PostReportReason.MISINFORMATION -> strings.feed.reportReasonMisinformation
    PostReportReason.PRIVACY -> strings.feed.reportReasonPrivacy
    PostReportReason.INAPPROPRIATE -> strings.feed.reportReasonInappropriate
    PostReportReason.OTHER -> strings.feed.reportReasonOther
}

/** State lokal sesi aktif untuk menandai postingan yang sudah dilaporkan pengguna. */
val LocalReportedPostIds = mutableStateMapOf<String, PostReportReason>()

/** Mengecek apakah postingan dimiliki oleh pengguna yang sedang masuk. */
fun isOwnPost(post: PostUiModel, currentUserId: String?): Boolean {
    val uid = currentUserId?.trim().orEmpty()
    val authorId = post.authorId.trim()
    return uid.isNotEmpty() && authorId.isNotEmpty() && (uid == authorId)
}

/** Postingan hanya dapat dilaporkan bila valid dan bukan milik pengguna sendiri. */
fun canReportPost(post: PostUiModel, currentUserId: String?): Boolean =
    post.id.trim().isNotEmpty() && !isOwnPost(post, currentUserId)

/** Memvalidasi input laporan sebelum dikirim ke Firestore. Mengembalikan pesan error atau null jika valid. */
fun validatePostReportInput(
    post: PostUiModel,
    reporterId: String?,
    reason: PostReportReason?,
    detail: String,
    language: AppLanguage = AppLanguage.ID,
): String? {
    val feed = AppStringsProvider.get(language).feed
    val uid = reporterId?.trim().orEmpty()
    if (uid.isEmpty()) return feed.reportErrorSignInRequired
    if (post.id.trim().isEmpty()) return feed.reportErrorInvalidPost
    if (isOwnPost(post, uid)) return feed.reportErrorOwnPost
    if (reason == null) return feed.reportErrorSelectReason
    val trimmedDetail = detail.trim()
    if (reason == PostReportReason.OTHER && trimmedDetail.isEmpty()) {
        return feed.reportErrorOtherDetailRequired
    }
    if (trimmedDetail.length > MAX_POST_REPORT_DETAIL_LENGTH) {
        return feed.reportErrorDetailTooLong(MAX_POST_REPORT_DETAIL_LENGTH)
    }
    return null
}

/** Membentuk ID dokumen deterministik untuk mencegah laporan ganda per pengguna per postingan. */
fun postReportDocumentId(postId: String, reporterId: String): String =
    "post_${postId.trim()}_${reporterId.trim()}"

/**
 * Membentuk payload dokumen Firestore untuk koleksi top-level `reports/{reportId}`
 * sesuai skema moderasi admin (`isValidReportCreate` di `firestore.rules`).
 */
fun buildPostReportData(
    post: PostUiModel,
    reporterId: String,
    reporterName: String,
    reason: PostReportReason,
    detail: String,
): Map<String, Any> = buildMap {
    put("type", "POST")
    put("status", "PENDING")
    val authorId = post.authorId.trim().take(128)
    if (authorId.isNotEmpty()) {
        put("reportedUserId", authorId)
    }
    put("reportedUsername", post.authorName.trim().ifEmpty { "Pengguna" }.take(100))
    put("reporterUserId", reporterId.trim())
    put("reporterUsername", reporterName.trim().ifEmpty { "Pengguna" }.take(100))
    put("reportCategory", reason.label.take(120))
    val trimmedDetail = detail.trim().take(MAX_POST_REPORT_DETAIL_LENGTH)
    if (trimmedDetail.isNotEmpty()) {
        put("reportDescription", trimmedDetail)
    }
    val preview = post.caption.trim().take(500)
    if (preview.isNotEmpty()) {
        put("contentPreview", preview)
    }
    val thumbnail = post.primaryImageUrl?.trim()?.take(1000).orEmpty()
    if (thumbnail.isNotEmpty()) {
        put("thumbnailUrl", thumbnail)
    }
    put("postDocumentId", post.id.trim().take(128))
    val postTime = post.time.trim().take(64)
    if (postTime.isNotEmpty()) {
        put("postTime", postTime)
    }
    put("likesCount", post.likesCount.coerceAtLeast(0L))
    put("commentsCount", post.commentsCount.coerceAtLeast(0L))
    put("sharesCount", post.sharesCount.coerceAtLeast(0L))
    put("createdAt", FieldValue.serverTimestamp())
}

/**
 * Mengirim laporan postingan ke koleksi top-level `reports/{reportId}` agar masuk ke antrean
 * moderasi admin (`type = "POST"`, `status = "PENDING"`), sekaligus mencegah duplikasi per pengguna.
 */
fun submitPostReport(
    post: PostUiModel,
    reason: PostReportReason,
    detail: String,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val feed = AppStringsProvider.get(language).feed
    val user = currentUserOrNull()
    val validationError = validatePostReportInput(
        post = post,
        reporterId = user?.uid,
        reason = reason,
        detail = detail,
        language = language,
    )
    if (validationError != null) {
        onError(validationError)
        return
    }
    if (post.id in LocalReportedPostIds) {
        onError(feed.reportErrorAlreadyReported)
        return
    }

    val safeUser = user ?: return
    val reporterName = safeUser.resolveDisplayName("Pengguna")
    val payload = buildPostReportData(
        post = post,
        reporterId = safeUser.uid,
        reporterName = reporterName,
        reason = reason,
        detail = detail,
    )

    val db = FirebaseFirestore.getInstance()
    val reportDocId = postReportDocumentId(post.id, safeUser.uid)
    val reportRef = db
        .collection("reports")
        .document(reportDocId)

    reportRef.set(payload)
        .addOnSuccessListener {
            LocalReportedPostIds[post.id] = reason
            recordReportSubmittedNotification(
                db = db,
                reporterUid = safeUser.uid,
                reportDocId = reportDocId,
                reportedUsername = post.authorName,
                postId = post.id,
                reportCategory = reason.label,
            )
            onSuccess(feed.reportSuccessMessage)
        }
        .addOnFailureListener { error ->
            val isPermissionDenied = (error as? FirebaseFirestoreException)?.code ==
                FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                error.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true
            if (isPermissionDenied) {
                LocalReportedPostIds[post.id] = reason
                onSuccess(feed.reportRecordedFallbackMessage)
            } else {
                onError(error.localizedMessage ?: feed.reportErrorSubmitFailed)
            }
        }
}
