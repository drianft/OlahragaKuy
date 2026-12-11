package com.example.olahragakuy.pages.posts

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.example.olahragakuy.pages.profile.user.DISPLAY_NAME_MAX_LENGTH
import com.example.olahragakuy.pages.profile.user.LiveAuthorProfile
import com.example.olahragakuy.pages.profile.user.ensureUserProfile
import com.example.olahragakuy.pages.profile.user.isValidUsernameFormat
import com.example.olahragakuy.pages.profile.user.normalizeDisplayName
import com.example.olahragakuy.pages.profile.user.normalizeUsername
import com.example.olahragakuy.pages.profile.user.resolveSafeUsernameFallback
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStrings
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.feed
import com.example.olahragakuy.ui.i18n.notification
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/** Batas maksimal panjang caption postingan (dipakai bersama di CreatePost, EditPost, & PostHelpers). */
const val POST_CAPTION_MAX_LENGTH = 500

/** Menampilkan feedback dwibahasa bahwa fitur bagikan postingan/komentar sedang dalam pengembangan. */
fun showSharePostInDevelopmentFeedback(context: Context) {
    Toast.makeText(
        context,
        AppStringsProvider.get(context).feed.sharePostInDevelopmentToast,
        Toast.LENGTH_SHORT,
    ).show()
}

/** Ambang batas peringatan halus counter caption (oranye) sebelum mencapai batas maksimal. */
const val POST_CAPTION_WARNING_THRESHOLD = 450

/** Jumlah baris maksimal caption pada kartu postingan mode feed (Home, Search, Profil Feed). */
const val FEED_CAPTION_MAX_LINES = 3

/** Jumlah maksimal foto yang dapat dilampirkan dalam satu postingan (Fase 3.3). */
const val POST_MAX_IMAGES = 5

/** Batas panjang maksimal setiap URL foto postingan sesuai validasi Firestore Rules. */
const val POST_IMAGE_URL_MAX_LENGTH = 1000

/** Hasil penggabungan daftar foto baru ke daftar foto terpilih dengan batas maksimal. */
data class PhotoSelectionMergeResult<T>(
    val items: List<T>,
    val addedCount: Int,
    val droppedCount: Int,
    val reachedLimit: Boolean,
)

/**
 * Menyelesaikan daftar URL foto efektif untuk satu postingan (100% backward-compatible):
 * - Membersihkan [imageUrls] (trim, buang blank & URL > [POST_IMAGE_URL_MAX_LENGTH], deduplikasi exact, maks. [maxImages]).
 * - Jika [imageUrls] bersih tidak kosong, kembalikan daftar tersebut.
 * - Jika [imageUrls] kosong/null, fallback ke [imageUrl] (dokumen legacy).
 */
fun resolvePostImageUrls(
    imageUrl: String?,
    imageUrls: List<String>? = null,
    maxImages: Int = POST_MAX_IMAGES,
): List<String> {
    val safeMax = maxImages.coerceAtLeast(0)
    if (safeMax == 0) return emptyList()

    val cleanedList = imageUrls
        .orEmpty()
        .asSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() && it.length <= POST_IMAGE_URL_MAX_LENGTH }
        .distinct()
        .take(safeMax)
        .toList()
    if (cleanedList.isNotEmpty()) return cleanedList

    val fallbackSingle = imageUrl
        ?.trim()
        ?.takeIf { it.isNotEmpty() && it.length <= POST_IMAGE_URL_MAX_LENGTH }
    return if (fallbackSingle != null) listOf(fallbackSingle) else emptyList()
}

/**
 * Ekstraksi defensif daftar URL foto dari raw field Firestore (`imageUrl` & `imageUrls`),
 * aman terhadap tipe campuran atau nilai `null`.
 */
fun parsePostImageUrlsFromRaw(
    rawImageUrl: Any?,
    rawImageUrls: Any?,
    maxImages: Int = POST_MAX_IMAGES,
): List<String> {
    val legacyUrl = rawImageUrl as? String
    val listUrls = (rawImageUrls as? List<*>)?.mapNotNull { it as? String }
    return resolvePostImageUrls(
        imageUrl = legacyUrl,
        imageUrls = listUrls,
        maxImages = maxImages,
    )
}

/**
 * Menggabungkan foto baru [incoming] ke [existing] hingga batas [maxImages],
 * melewati duplikat exact serta menghitung jumlah foto yang ditambahkan dan dilewati.
 */
fun <T> mergeSelectedPostPhotos(
    existing: List<T>,
    incoming: List<T>,
    maxImages: Int = POST_MAX_IMAGES,
): PhotoSelectionMergeResult<T> {
    val safeMax = maxImages.coerceAtLeast(0)
    val merged = existing.take(safeMax).toMutableList()
    var addedCount = 0
    var droppedCount = 0
    for (item in incoming) {
        if (item in merged) continue
        if (merged.size < safeMax) {
            merged.add(item)
            addedCount++
        } else {
            droppedCount++
        }
    }
    return PhotoSelectionMergeResult(
        items = merged.toList(),
        addedCount = addedCount,
        droppedCount = droppedCount,
        reachedLimit = merged.size >= safeMax,
    )
}

/** Menghapus foto pada posisi [index] secara aman; mengembalikan [existing] bila indeks di luar batas. */
fun <T> removeSelectedPostPhotoAt(
    existing: List<T>,
    index: Int,
): List<T> {
    if (index !in existing.indices) return existing
    return existing.filterIndexed { i, _ -> i != index }
}

/**
 * Menyusun field gambar payload Firestore untuk `posts/{postId}` (selaras `firestore.rules`):
 * - Post teks tanpa foto -> hanya `"imageUrl" to ""` (tanpa key `"imageUrls"`).
 * - Post bergambar (1..5 foto) -> `"imageUrl" to resolved.first()` (backward-compat) dan
 *   `"imageUrls" to resolved`.
 */
fun buildPostImagePayloadFields(
    imageUrl: String?,
    imageUrls: List<String> = emptyList(),
    maxImages: Int = POST_MAX_IMAGES,
): Map<String, Any> {
    val resolved = resolvePostImageUrls(
        imageUrl = imageUrl,
        imageUrls = imageUrls,
        maxImages = maxImages,
    )
    return if (resolved.isEmpty()) {
        mapOf("imageUrl" to "")
    } else {
        linkedMapOf(
            "imageUrl" to resolved.first(),
            "imageUrls" to resolved,
        )
    }
}

/** Tingkat penyorotan warna live counter panjang caption. */
enum class CaptionCounterSeverity {
    NORMAL,
    NEAR_LIMIT,
    AT_OR_OVER_LIMIT,
}

/** Mengembalikan `true` hanya bila caption setelah `trim()` berisi `1..maxLength` karakter. */
fun isValidPostCaption(
    caption: String,
    maxLength: Int = POST_CAPTION_MAX_LENGTH,
): Boolean {
    if (maxLength <= 0) return false
    return caption.trim().length in 1..maxLength
}

/**
 * Membatasi input caption di editor agar tidak melebihi [maxLength], sambil tetap mengizinkan
 * pengguna mengurangi panjang caption pada post lama (legacy) yang awalnya sudah melebihi batas.
 */
fun clampPostCaptionInput(
    previous: String,
    next: String,
    maxLength: Int = POST_CAPTION_MAX_LENGTH,
): String {
    val safeMax = maxLength.coerceAtLeast(0)
    if (next.length <= safeMax) return next
    if (previous.length > safeMax) {
        return if (next.length <= previous.length) next else previous
    }
    return next.take(safeMax)
}

/** Menentukan tingkat peringatan live counter berdasarkan panjang karakter [length]. */
fun resolveCaptionCounterSeverity(
    length: Int,
    maxLength: Int = POST_CAPTION_MAX_LENGTH,
    warningThreshold: Int = POST_CAPTION_WARNING_THRESHOLD,
): CaptionCounterSeverity = when {
    length >= maxLength -> CaptionCounterSeverity.AT_OR_OVER_LIMIT
    length >= warningThreshold -> CaptionCounterSeverity.NEAR_LIMIT
    else -> CaptionCounterSeverity.NORMAL
}

/** Pilihan topik cepat kanonis (disimpan ke `posts.category` di Firestore). */
val DefaultPostCategories = listOf(
    "Makanan Sehat",
    "Foto Orang",
    "Olahraga Pagi",
    "Bulking",
    "Kardio",
)

/** Mengembalikan label tampilan terlokalisasi untuk kategori post kanonis (fallback ke nilai asli bila kustom). */
fun localizedPostCategoryLabel(
    canonicalCategory: String,
    strings: AppStrings,
): String {
    val trimmed = canonicalCategory.trim()
    if (trimmed.isEmpty()) return ""
    return when (trimmed.lowercase(Locale.ROOT)) {
        "makanan sehat" -> strings.feed.categoryHealthyFood
        "foto orang" -> strings.feed.categoryPeoplePhotos
        "olahraga pagi" -> strings.feed.categoryMorningWorkout
        "bulking" -> strings.feed.categoryBulking
        "kardio" -> strings.feed.categoryCardio
        else -> trimmed
    }
}

/** Jenis notifikasi aktivitas postingan, laporan pengguna, & peringatan admin. */
enum class NotificationType(val code: String, val message: String) {
    LIKE("LIKE", "menyukai postingan anda"),
    COMMENT("COMMENT", "mengomentari postingan anda"),
    TAG("TAG", "menandai anda di sebuah postingan"),
    WARNING("WARNING", "mengirim peringatan admin"),
    REPORT_SENT("REPORT_SENT", "laporan anda berhasil dikirim dan akan segera ditindaklanjuti");

    companion object {
        fun fromCode(raw: String?): NotificationType =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: LIKE
    }
}

/** Mengembalikan teks aktivitas notifikasi sesuai bahasa aktif tanpa mengubah nilai kanonis [NotificationType.message]. */
fun NotificationType.localizedMessage(strings: AppStrings): String = when (this) {
    NotificationType.LIKE -> strings.notification.activityLike
    NotificationType.COMMENT -> strings.notification.activityComment
    NotificationType.TAG -> strings.notification.activityTag
    NotificationType.WARNING -> strings.notification.activityWarning
    NotificationType.REPORT_SENT -> strings.notification.activityReportSent
}

/** Representasi UI satu item notifikasi. */
data class NotificationUiModel(
    val id: String,
    val actorId: String,
    val actorName: String,
    val type: NotificationType,
    val postId: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val title: String = "",
    val description: String = "",
)

/** Representasi UI satu postingan di beranda, pencarian, dan detail notifikasi. */
data class PostUiModel(
    val id: String,
    val authorId: String = "",
    val authorName: String,
    val time: String,
    val caption: String,
    val imageUrl: String? = null,
    val category: String = "",
    val searchKeywords: List<String> = emptyList(),
    val taggedNames: List<String> = emptyList(),
    val taggedFriends: List<FollowingFriend> = emptyList(),
    val likesCount: Long = 0L,
    val likedByIds: List<String> = emptyList(),
    val likedByNames: List<String> = emptyList(),
    val commentsCount: Long = 0L,
    val sharesCount: Long = 0L,
    val authorDisplayName: String = authorName,
    val authorUsername: String = resolveSafeUsernameFallback(
        rawUsername = null,
        rawDisplayName = authorName,
    ),
    val compactTimeLabel: String = time,
    val authorPhotoUrl: String = "",
    val imageUrls: List<String> = emptyList(),
) {
    val effectiveImageUrls: List<String>
        get() = resolvePostImageUrls(imageUrl = imageUrl, imageUrls = imageUrls)

    val primaryImageUrl: String?
        get() = effectiveImageUrls.firstOrNull()
}

/**
 * Menimpa informasi penulis & teman yang ditandai pada [post] dengan profil live terkini
 * dari [profiles] (tanpa menimpa field yang kosong/blank).
 */
fun hydratePostWithLiveProfiles(
    post: PostUiModel,
    profiles: Map<String, LiveAuthorProfile>,
): PostUiModel {
    if (profiles.isEmpty()) return post

    val authorLive = post.authorId.trim().takeIf { it.isNotEmpty() }?.let { profiles[it] }
    val liveDisplayName = authorLive?.displayName?.trim()?.takeIf { it.isNotEmpty() }
    val liveUsername = authorLive?.username?.trim()?.takeIf { it.isNotEmpty() }
    val livePhotoUrl = authorLive?.photoUrl?.trim()?.takeIf { it.isNotEmpty() }

    val updatedTaggedFriends = if (post.taggedFriends.isNotEmpty()) {
        post.taggedFriends.map { friend ->
            val friendLive = friend.uid.trim().takeIf { it.isNotEmpty() }?.let { profiles[it] }
            if (friendLive == null) {
                friend
            } else {
                val nextDisplayName = friendLive.displayName.trim().ifEmpty { friend.displayName }
                val nextUsername = friendLive.username.trim().ifEmpty { friend.username }
                val nextPhotoUrl = friendLive.photoUrl.trim().takeIf { it.isNotEmpty() } ?: friend.photoUrl
                friend.copy(
                    displayName = nextDisplayName,
                    username = nextUsername,
                    photoUrl = nextPhotoUrl,
                )
            }
        }
    } else {
        post.taggedFriends
    }

    val taggedNamesChanged = post.taggedFriends.zip(updatedTaggedFriends).any { (old, updated) ->
        old.displayName != updated.displayName
    }
    val updatedTaggedNames = if (taggedNamesChanged) {
        if (post.taggedNames.size == updatedTaggedFriends.size || post.taggedNames.isEmpty()) {
            updatedTaggedFriends.map { it.displayName }
        } else {
            val renamedByOld = post.taggedFriends.zip(updatedTaggedFriends)
                .filter { (old, updated) -> old.displayName != updated.displayName }
                .associate { (old, updated) -> old.displayName to updated.displayName }
            post.taggedNames.map { renamedByOld[it] ?: it }
        }
    } else {
        post.taggedNames
    }

    return post.copy(
        authorName = liveDisplayName ?: post.authorName,
        authorDisplayName = liveDisplayName ?: post.authorDisplayName,
        authorUsername = liveUsername ?: post.authorUsername,
        authorPhotoUrl = livePhotoUrl ?: post.authorPhotoUrl,
        taggedFriends = updatedTaggedFriends,
        taggedNames = updatedTaggedNames,
    )
}

/**
 * Guard pusat untuk mencegah self-notification pada interaksi sosial
 * (`LIKE`, `COMMENT`, `TAG`), sambil tetap mengizinkan notifikasi sistem
 * (`WARNING`, `REPORT_SENT`).
 */
fun shouldSendOrShowSocialNotification(
    type: NotificationType,
    actorId: String,
    recipientUid: String,
): Boolean = when (type) {
    NotificationType.LIKE,
    NotificationType.COMMENT,
    NotificationType.TAG,
    -> {
        val cleanActor = actorId.trim()
        val cleanRecipient = recipientUid.trim()
        !(cleanActor.isNotEmpty() && cleanRecipient.isNotEmpty() && cleanActor == cleanRecipient)
    }
    NotificationType.WARNING,
    NotificationType.REPORT_SENT,
    -> true
}

/**
 * Memformat timestamp postingan menjadi label waktu ringkas ala X:
 * - ID: `< 1 menit` -> `"Baru"`, `< 60 menit` -> `"12m"`, `< 24 jam` -> `"2j"`,
 *   `< 7 hari` -> `"3h"`, tahun sama -> `"2 Des"`, beda tahun -> `"2 Des 25"`.
 * - EN: `< 1 min` -> `"Just now"`, `< 60 min` -> `"12m"`, `< 24 hr` -> `"2h"`,
 *   `< 7 days` -> `"3d"`, same year -> `"2 Dec"`, different year -> `"2 Dec 25"`.
 */
fun formatCompactPostTime(
    timestampMillis: Long,
    nowMillis: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault(),
    language: AppLanguage = AppLanguage.ID,
): String {
    val feed = AppStringsProvider.get(language).feed
    if (timestampMillis <= 0L) return feed.timeJustNow
    val diffMillis = (nowMillis - timestampMillis).coerceAtLeast(0L)
    val diffMinutes = diffMillis / 60_000L
    val diffHours = diffMillis / 3_600_000L
    val diffDays = diffMillis / 86_400_000L
    return when {
        diffMinutes < 1L -> feed.timeJustNow
        diffMinutes < 60L -> "${diffMinutes}${feed.timeMinuteSuffix}"
        diffHours < 24L -> "${diffHours}${feed.timeHourSuffix}"
        diffDays < 7L -> "${diffDays}${feed.timeDaySuffix}"
        else -> {
            val postCal = Calendar.getInstance(timeZone).apply { timeInMillis = timestampMillis }
            val nowCal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
            val day = postCal.get(Calendar.DAY_OF_MONTH)
            val month = feed.shortMonths[postCal.get(Calendar.MONTH).coerceIn(0, 11)]
            val postYear = postCal.get(Calendar.YEAR)
            val nowYear = nowCal.get(Calendar.YEAR)
            if (postYear == nowYear) {
                "$day $month"
            } else {
                val shortYear = (postYear % 100).toString().padStart(2, '0')
                "$day $month $shortYear"
            }
        }
    }
}

private val COMPACT_TIME_SHORT_ID_REGEX = Regex("^(\\d+)([mjh])$", RegexOption.IGNORE_CASE)
private val COMPACT_TIME_SHORT_EN_DAY_REGEX = Regex("^(\\d+)d$", RegexOption.IGNORE_CASE)
private val COMPACT_DATE_ID_REGEX = Regex(
    "^\\d{1,2}\\s+(Jan|Feb|Mar|Apr|Mei|Jun|Jul|Agu|Sep|Okt|Nov|Des)(?:\\s+\\d{2})?$",
    RegexOption.IGNORE_CASE,
)
private val COMPACT_DATE_EN_REGEX = Regex(
    "^\\d{1,2}\\s+(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)(?:\\s+\\d{2})?$",
    RegexOption.IGNORE_CASE,
)
private val RELATIVE_MINUTES_ID_REGEX = Regex("^(\\d+)\\s+menit(?:\\s+yang)?\\s+lalu$", RegexOption.IGNORE_CASE)
private val RELATIVE_HOURS_ID_REGEX = Regex("^(\\d+)\\s+jam(?:\\s+yang)?\\s+lalu$", RegexOption.IGNORE_CASE)
private val RELATIVE_DAYS_ID_REGEX = Regex("^(\\d+)\\s+hari(?:\\s+yang)?\\s+lalu$", RegexOption.IGNORE_CASE)

private val RAW_POST_DATE_PATTERNS = listOf(
    "MMM d, yyyy h:mm a",
    "MMM d, yyyy, h:mm a",
    "MMM d, yyyy HH:mm",
    "MMM d, yyyy, HH:mm",
    "d MMM yyyy HH:mm",
    "d MMM yyyy, HH.mm",
    "d MMM yyyy HH.mm",
    "d MMM yyyy h:mm a",
    "d MMM yyyy, h:mm a",
)

private val ID_TO_EN_MONTH_TOKENS = listOf(
    Regex("\\bMei\\b", RegexOption.IGNORE_CASE) to "May",
    Regex("\\bAgu\\b", RegexOption.IGNORE_CASE) to "Aug",
    Regex("\\bOkt\\b", RegexOption.IGNORE_CASE) to "Oct",
    Regex("\\bDes\\b", RegexOption.IGNORE_CASE) to "Dec",
)

/**
 * Meringkas daftar nama teman yang ditandai pada postingan:
 * - 0 nama -> `""`
 * - 1 nama -> `"Evan"`
 * - 2 nama -> `"Evan & Farel"`
 * - >= 3 nama -> `"Evan, Farel & 3 lainnya"` (ID) / `"Evan, Farel & 3 others"` (EN)
 */
fun formatTaggedFriendsSummary(
    names: List<String>,
    language: AppLanguage = AppLanguage.ID,
): String {
    val clean = names.map { it.trim() }.filter { it.isNotEmpty() }
    val feed = AppStringsProvider.get(language).feed
    return when (clean.size) {
        0 -> ""
        1 -> clean[0]
        2 -> "${clean[0]} & ${clean[1]}"
        else -> "${clean[0]}, ${clean[1]} ${feed.taggedFriendsMore(clean.size - 2)}"
    }
}

/**
 * Memformat kategori/topik postingan yang dipisahkan koma menjadi daftar hashtag halus
 * (mis. `"Foto Orang, Kardio"` -> `"#Foto Orang  #Kardio"`).
 * Jika [strings] diberikan, kategori standar akan diterjemahkan lewat [localizedPostCategoryLabel].
 */
fun formatPostTopicHashtags(
    rawCategory: String,
    strings: AppStrings? = null,
): String {
    val cleanTags = rawCategory
        .split(",", ";")
        .map { it.trim().trimStart('#').trim() }
        .filter { it.isNotEmpty() }
        .distinctBy { it.lowercase(Locale.ROOT) }
    if (cleanTags.isEmpty()) return ""
    return cleanTags.joinToString("  ") { tag ->
        val displayTag = if (strings != null) localizedPostCategoryLabel(tag, strings) else tag
        "#$displayTag"
    }
}

/**
 * Mengonversi timestamp atau label waktu mentah postingan menjadi format ringkas ala X
 * (`Baru`/`Just now`, `12m`, `2j`/`2h`, `6h`/`6d`, `4 Des`/`4 Dec`).
 */
fun formatCompactPostTimeFromRawLabel(
    rawLabel: String,
    createdAtMillis: Long = 0L,
    nowMillis: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault(),
    language: AppLanguage = AppLanguage.ID,
): String {
    if (createdAtMillis > 0L) {
        return formatCompactPostTime(
            timestampMillis = createdAtMillis,
            nowMillis = nowMillis,
            timeZone = timeZone,
            language = language,
        )
    }
    val feed = AppStringsProvider.get(language).feed
    val trimmed = rawLabel
        .replace('\u00A0', ' ')
        .replace('\u202F', ' ')
        .trim()
    if (trimmed.isEmpty()) return feed.timeJustNow
    if (
        trimmed.equals("Baru", ignoreCase = true) ||
        trimmed.equals("Baru saja", ignoreCase = true) ||
        trimmed.equals("Just now", ignoreCase = true)
    ) {
        return feed.timeJustNow
    }
    COMPACT_TIME_SHORT_ID_REGEX.matchEntire(trimmed)?.let { match ->
        if (language == AppLanguage.ID) return trimmed
        val value = match.groupValues[1]
        val suffix = when (match.groupValues[2].lowercase(Locale.ROOT)) {
            "m" -> feed.timeMinuteSuffix
            "j" -> feed.timeHourSuffix
            "h" -> feed.timeDaySuffix
            else -> match.groupValues[2]
        }
        return "$value$suffix"
    }
    if (language == AppLanguage.EN && COMPACT_TIME_SHORT_EN_DAY_REGEX.matches(trimmed)) {
        return trimmed
    }
    if (COMPACT_DATE_ID_REGEX.matches(trimmed)) {
        if (language == AppLanguage.ID) return trimmed
        return ID_TO_EN_MONTH_TOKENS.fold(trimmed) { acc, (regex, replacement) ->
            regex.replace(acc, replacement)
        }
    }
    if (language == AppLanguage.EN && COMPACT_DATE_EN_REGEX.matches(trimmed)) {
        return trimmed
    }
    RELATIVE_MINUTES_ID_REGEX.matchEntire(trimmed)?.let {
        return "${it.groupValues[1]}${feed.timeMinuteSuffix}"
    }
    RELATIVE_HOURS_ID_REGEX.matchEntire(trimmed)?.let {
        return "${it.groupValues[1]}${feed.timeHourSuffix}"
    }
    RELATIVE_DAYS_ID_REGEX.matchEntire(trimmed)?.let {
        return "${it.groupValues[1]}${feed.timeDaySuffix}"
    }

    val normalizedForUsParse = ID_TO_EN_MONTH_TOKENS.fold(trimmed) { acc, (regex, replacement) ->
        regex.replace(acc, replacement)
    }.replace(Regex("\\s+"), " ")

    for (pattern in RAW_POST_DATE_PATTERNS) {
        val parsed = runCatching {
            SimpleDateFormat(pattern, Locale.US).apply {
                isLenient = false
                this.timeZone = timeZone
            }.parse(normalizedForUsParse)
        }.getOrNull()
        if (parsed != null) {
            return formatCompactPostTime(
                timestampMillis = parsed.time,
                nowMillis = nowMillis,
                timeZone = timeZone,
                language = language,
            )
        }
    }

    val fallbackParsed = runCatching {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).apply {
            this.timeZone = timeZone
        }.parse(trimmed)
    }.getOrNull()
    if (fallbackParsed != null) {
        return formatCompactPostTime(
            timestampMillis = fallbackParsed.time,
            nowMillis = nowMillis,
            timeZone = timeZone,
            language = language,
        )
    }

    return trimmed
}

/** Membentuk daftar kata kunci pencarian dari caption, kategori/topik, penulis, username, teman, dan status foto. */
fun buildSearchKeywords(
    caption: String,
    category: String,
    authorName: String,
    taggedFriends: List<FollowingFriend> = emptyList(),
    hasPhoto: Boolean = false,
    authorUsername: String = "",
): List<String> {
    val phrases = mutableSetOf<String>()
    category.split(",", ";")
        .map { it.trim().lowercase() }
        .filter { it.isNotEmpty() }
        .forEach { phrases.add(it) }

    val normalizedUsername = normalizeUsername(authorUsername)
    if (normalizedUsername.isNotEmpty()) {
        phrases.add(normalizedUsername)
        phrases.add("@$normalizedUsername")
    }

    val rawText = buildString {
        append(caption).append(' ')
        append(category).append(' ')
        append(authorName).append(' ')
        if (normalizedUsername.isNotEmpty()) append(normalizedUsername).append(' ')
        taggedFriends.forEach { append(it.displayName).append(' ') }
    }
    rawText.lowercase()
        .split(Regex("[^\\p{L}\\p{N}]+"))
        .filter { it.length >= 2 }
        .forEach { phrases.add(it) }

    if (hasPhoto) {
        phrases.add("foto")
        phrases.add("gambar")
    }
    return phrases.toList().take(100)
}

/** Mengubah map dokumen Firestore menjadi [PostUiModel] secara aman (kompatibel dokumen lama & baru). */
fun parsePostUiModel(
    id: String,
    data: Map<String, Any?>,
    formattedTime: String = "",
    compactTime: String = formattedTime,
): PostUiModel {
    val authorId = (data["authorId"] as? String)?.trim().orEmpty()
    val authorDisplayName = (data["authorDisplayName"] as? String)
        ?.let(::normalizeDisplayName)
        ?.takeIf { it.isNotEmpty() }
        ?: (data["authorName"] as? String)
            ?.let(::normalizeDisplayName)
            ?.takeIf { it.isNotEmpty() }
        ?: "Pengguna"
    val authorUsername = resolveSafeUsernameFallback(
        rawUsername = (data["authorUsername"] as? String)?.trim(),
        rawDisplayName = authorDisplayName,
    )
    val caption = (data["caption"] as? String) ?: "(Tanpa caption)"
    val resolvedImageUrls = parsePostImageUrlsFromRaw(
        rawImageUrl = data["imageUrl"],
        rawImageUrls = data["imageUrls"],
    )
    val imageUrl = resolvedImageUrls.firstOrNull()
    val category = (data["category"] as? String)?.trim().orEmpty()
    val storedKeywords = (data["searchKeywords"] as? List<*>)
        .orEmpty()
        .mapNotNull { (it as? String)?.trim()?.lowercase()?.takeIf { s -> s.isNotEmpty() } }
    val likedByIds = (data["likedByIds"] as? List<*>)
        .orEmpty()
        .mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotEmpty() } }
    val likedByNames = (data["likedByNames"] as? List<*>)
        .orEmpty()
        .mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotEmpty() } }
    val rawLikes = (data["likes"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L

    return PostUiModel(
        id = id,
        authorId = authorId,
        authorName = authorDisplayName,
        time = formattedTime,
        caption = caption,
        imageUrl = imageUrl,
        category = category,
        searchKeywords = storedKeywords,
        taggedNames = taggedFriendNamesFrom(data["taggedFriends"]),
        taggedFriends = taggedFriendsFrom(data["taggedFriends"]),
        likesCount = maxOf(rawLikes, likedByIds.size.toLong()),
        likedByIds = likedByIds,
        likedByNames = likedByNames,
        commentsCount = (data["comment"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L,
        sharesCount = (data["Share"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L,
        authorDisplayName = authorDisplayName,
        authorUsername = authorUsername,
        compactTimeLabel = compactTime.ifBlank { formattedTime.ifBlank { "Baru" } },
        authorPhotoUrl = (data["authorPhotoUrl"] as? String)?.trim().orEmpty(),
        imageUrls = resolvedImageUrls,
    )
}

/** Mengubah map dokumen `users/{uid}/notifications/{id}` menjadi [NotificationUiModel]. */
fun parseNotificationUiModel(
    id: String,
    data: Map<String, Any?>,
    fallbackMillis: Long = 0L,
): NotificationUiModel? {
    val postId = (data["postId"] as? String)?.trim().orEmpty()
    val actorName = (data["actorName"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: "Nama Pengguna"
    val actorId = (data["actorId"] as? String)?.trim().orEmpty()
    val type = NotificationType.fromCode(data["type"] as? String)
    val timestampMillis = (data["createdAt"] as? Timestamp)?.toDate()?.time
        ?: (data["createdAtMillis"] as? Number)?.toLong()
        ?: fallbackMillis
    val title = (data["title"] as? String)?.trim().orEmpty()
    val description = (data["description"] as? String)?.trim().orEmpty()
    if (id.isBlank()) return null
    return NotificationUiModel(
        id = id,
        actorId = actorId,
        actorName = actorName,
        type = type,
        postId = postId,
        createdAtMillis = timestampMillis,
        title = title,
        description = description,
    )
}

/** Mengelompokkan notifikasi ke periode 7 hari terakhir dan 30 hari terakhir sesuai desain Figma. */
fun groupNotificationsByPeriod(
    notifications: List<NotificationUiModel>,
    nowMillis: Long = System.currentTimeMillis(),
    language: AppLanguage = AppLanguage.ID,
): List<Pair<String, List<NotificationUiModel>>> {
    val notifStrings = AppStringsProvider.get(language).notification
    val sevenDaysMs = 7L * 24 * 60 * 60 * 1000
    val sorted = notifications.sortedByDescending { it.createdAtMillis }
    val recent7 = sorted.filter { nowMillis - it.createdAtMillis <= sevenDaysMs }
    val older30 = sorted.filter { nowMillis - it.createdAtMillis > sevenDaysMs }

    return buildList {
        if (recent7.isNotEmpty()) add(notifStrings.periodLast7Days to recent7)
        if (older30.isNotEmpty()) add(notifStrings.periodLast30Days to older30)
    }
}

/** Mengecek apakah postingan cocok dengan kata kunci pencarian (display name, @username, caption, kategori, foto, dll.). */
fun matchesPostQuery(post: PostUiModel, rawQuery: String): Boolean {
    val normalizedQuery = rawQuery.trim().lowercase()
    if (normalizedQuery.isEmpty()) return true
    val queryWithoutAt = normalizedQuery.removePrefix("@")

    val normalizedUsername = post.authorUsername.lowercase()
    val searchableBlob = buildString {
        append(post.caption.lowercase()).append(' ')
        append(post.category.lowercase()).append(' ')
        append(post.authorName.lowercase()).append(' ')
        append(post.authorDisplayName.lowercase()).append(' ')
        if (normalizedUsername.isNotEmpty()) {
            append(normalizedUsername).append(' ')
            append('@').append(normalizedUsername).append(' ')
        }
        post.taggedNames.forEach { append(it.lowercase()).append(' ') }
        post.searchKeywords.forEach { append(it.lowercase()).append(' ') }
        if (post.effectiveImageUrls.isNotEmpty()) append("foto gambar ")
    }

    if (searchableBlob.contains(normalizedQuery)) return true
    if (queryWithoutAt.isNotEmpty() && searchableBlob.contains(queryWithoutAt)) return true

    val tokens = normalizedQuery
        .split(Regex("\\s+"))
        .map { it.removePrefix("@").trim() }
        .flatMap { part ->
            if (part.isEmpty()) emptyList()
            else if (part.contains('.') || part.contains('_')) listOf(part)
            else part.split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotEmpty() }
        }
        .filter { it.isNotEmpty() }
    return tokens.isNotEmpty() && tokens.all { token -> searchableBlob.contains(token) }
}

/** Menghasilkan daftar saran pencarian berdasarkan daftar postingan dan input pengguna. */
fun suggestPostQueries(posts: List<PostUiModel>, rawQuery: String): List<String> {
    val fromPosts = posts
        .flatMap { post ->
            post.category.split(",", ";").map { it.trim() }
        }
        .filter { it.isNotEmpty() }

    val candidates = (DefaultPostCategories + fromPosts)
        .distinctBy { it.lowercase() }

    val q = rawQuery.trim().lowercase()
    if (q.isEmpty()) return candidates
    val filtered = candidates.filter { it.lowercase().contains(q) }
    return if (filtered.isNotEmpty()) filtered else listOf(rawQuery.trim())
}

/** Menambah atau menghapus satu kategori pada string kategori yang dipisahkan koma. */
fun toggleCategoryTag(currentCategory: String, tag: String): String {
    val items = currentCategory.split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
    val exists = items.any { it.equals(tag, ignoreCase = true) }
    val updated = if (exists) {
        items.filterNot { it.equals(tag, ignoreCase = true) }
    } else {
        items + tag
    }
    return updated.joinToString(", ")
}

/** Ekstensi pembacaan [DocumentSnapshot] menjadi [PostUiModel]. */
fun DocumentSnapshot.toPostUiModel(): PostUiModel {
    val createdAt = (get("createdAt") as? Timestamp)?.toDate()
    val formattedTime = createdAt?.let {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(it)
    }.orEmpty()
    val compactTime = createdAt?.let { formatCompactPostTime(it.time) } ?: "Baru"
    return parsePostUiModel(
        id = id,
        data = data.orEmpty(),
        formattedTime = formattedTime,
        compactTime = compactTime,
    )
}

/** Mengambil pengguna Firebase aktif dengan aman (misal pada mode Preview). */
fun currentUserOrNull(): FirebaseUser? =
    try {
        FirebaseAuth.getInstance().currentUser
    } catch (_: Exception) {
        null
    }

/** Mengambil nama tampilan pengguna dari displayName atau prefix email. */
fun FirebaseUser?.resolveDisplayName(fallback: String = "Teman"): String =
    this?.displayName?.takeIf { it.isNotBlank() }
        ?: this?.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
        ?: fallback

/** State lokal sesi aktif agar suka/notifikasi/kategori langsung tampil walau Firestore Rules belum diperbarui. */
val LocalNotifications = mutableStateListOf<NotificationUiModel>()
val LocalLikedByIds = mutableStateMapOf<String, List<String>>()
val LocalLikedByNames = mutableStateMapOf<String, List<String>>()
val LocalPostCategories = mutableStateMapOf<String, String>()

/** Menggabungkan state Firestore dengan state sesi lokal (optimistic update / fallback). */
fun PostUiModel.withLocalState(): PostUiModel {
    val mergedLikedIds = LocalLikedByIds[id] ?: likedByIds
    val mergedLikedNames = LocalLikedByNames[id] ?: likedByNames
    val mergedCategory = category.ifBlank { LocalPostCategories[id].orEmpty() }
    val deltaLikes = mergedLikedIds.size - likedByIds.size
    val mergedLikesCount = (likesCount + deltaLikes).coerceAtLeast(mergedLikedIds.size.toLong())
    return copy(
        category = mergedCategory,
        likesCount = mergedLikesCount,
        likedByIds = mergedLikedIds,
        likedByNames = mergedLikedNames,
    )
}

/** Mencatat dokumen notifikasi pada state lokal dan sub-koleksi `users/{recipientUid}/notifications`. */
fun sendPostNotification(
    db: FirebaseFirestore,
    recipientUid: String,
    actorId: String,
    actorName: String,
    postId: String,
    type: NotificationType,
    deterministicId: String? = null,
) {
    if (recipientUid.isBlank() || postId.isBlank()) return
    if (!shouldSendOrShowSocialNotification(type = type, actorId = actorId, recipientUid = recipientUid)) {
        return
    }
    val localId = deterministicId ?: "${type.code.lowercase()}_${postId}_${System.currentTimeMillis()}"
    LocalNotifications.removeAll { it.id == localId }
    LocalNotifications.add(
        0,
        NotificationUiModel(
            id = localId,
            actorId = actorId,
            actorName = actorName,
            type = type,
            postId = postId,
            createdAtMillis = System.currentTimeMillis(),
        ),
    )

    val notifCollection = db.collection("users").document(recipientUid).collection("notifications")
    val docRef = if (deterministicId != null) {
        notifCollection.document(deterministicId)
    } else {
        notifCollection.document()
    }
    val payload = mapOf(
        "actorId" to actorId,
        "actorName" to actorName,
        "postId" to postId,
        "type" to type.code,
        "createdAt" to FieldValue.serverTimestamp(),
    )
    docRef.set(payload, SetOptions.merge())
}

/** Menyukai atau batal menyukai postingan, sekaligus mengirim notifikasi ke pemilik postingan. */
fun togglePostLike(
    post: PostUiModel,
    onAuthRequired: () -> Unit = {},
    onError: (String) -> Unit = {},
) {
    val user = currentUserOrNull()
    if (user == null) {
        onAuthRequired()
        return
    }
    val effectivePost = post.withLocalState()
    val db = FirebaseFirestore.getInstance()
    val actorName = user.resolveDisplayName("Pengguna")
    val postRef = db.collection("posts").document(effectivePost.id)
    val alreadyLiked = user.uid in effectivePost.likedByIds
    val likeDocId = "like_${effectivePost.id}_${user.uid}"
    val recipientUid = effectivePost.authorId.trim()
    val canNotifyOwner = recipientUid.isNotEmpty() &&
        shouldSendOrShowSocialNotification(
            type = NotificationType.LIKE,
            actorId = user.uid,
            recipientUid = recipientUid,
        )

    // Optimistic update agar UI dan halaman Notifikasi langsung ter-update
    if (alreadyLiked) {
        LocalLikedByIds[effectivePost.id] = effectivePost.likedByIds - user.uid
        LocalLikedByNames[effectivePost.id] = effectivePost.likedByNames - actorName
        LocalNotifications.removeAll { it.id == likeDocId }
    } else {
        LocalLikedByIds[effectivePost.id] = (effectivePost.likedByIds + user.uid).distinct()
        LocalLikedByNames[effectivePost.id] = (effectivePost.likedByNames + actorName).distinct()
        if (canNotifyOwner) {
            LocalNotifications.removeAll { it.id == likeDocId }
            LocalNotifications.add(
                0,
                NotificationUiModel(
                    id = likeDocId,
                    actorId = user.uid,
                    actorName = actorName,
                    type = NotificationType.LIKE,
                    postId = effectivePost.id,
                    createdAtMillis = System.currentTimeMillis(),
                ),
            )
        }
    }

    val updates = if (alreadyLiked) {
        mapOf(
            "likes" to (effectivePost.likesCount - 1L).coerceAtLeast(0L),
            "likedByIds" to FieldValue.arrayRemove(user.uid),
            "likedByNames" to FieldValue.arrayRemove(actorName),
        )
    } else {
        mapOf(
            "likes" to effectivePost.likesCount + 1L,
            "likedByIds" to FieldValue.arrayUnion(user.uid),
            "likedByNames" to FieldValue.arrayUnion(actorName),
        )
    }

    if (canNotifyOwner) {
        if (alreadyLiked) {
            db.collection("users")
                .document(recipientUid)
                .collection("notifications")
                .document(likeDocId)
                .delete()
        } else {
            sendPostNotification(
                db = db,
                recipientUid = recipientUid,
                actorId = user.uid,
                actorName = actorName,
                postId = effectivePost.id,
                type = NotificationType.LIKE,
                deterministicId = likeDocId,
            )
        }
    }

    postRef.update(updates)
        .addOnFailureListener { e ->
            val isPermissionDenied = (e as? FirebaseFirestoreException)?.code ==
                FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                e.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true
            if (!isPermissionDenied) {
                val fallbackError = AppStringsProvider.get(AppLanguageHolder.currentLanguage)
                    .feed
                    .errorUpdateLikeFailed
                onError(e.localizedMessage ?: fallbackError)
            }
        }
}

/**
 * Mengunggah foto (bila ada) dan menyimpan dokumen postingan ke koleksi `posts`,
 * serta mengirim notifikasi ke teman yang ditandai.
 */
fun submitNewPost(
    context: Context,
    auth: FirebaseAuth,
    db: FirebaseFirestore,
    authorName: String,
    caption: String,
    category: String = "",
    photoUri: Uri?,
    taggedFriends: List<FollowingFriend>,
    onWaitingUpload: () -> Unit,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    authorUsername: String? = null,
    photoUris: List<Uri> = emptyList(),
    onUploadProgress: (current: Int, total: Int) -> Unit = { _, _ -> },
    imageUrls: List<String> = emptyList(),
) {
    val trimmedCategory = category.trim()
    val feedStrings = AppStringsProvider.get(context).feed
    val trimmedCaption = caption.trim()
    if (trimmedCaption.length > POST_CAPTION_MAX_LENGTH) {
        onError(feedStrings.formatPostCaptionTooLong(POST_CAPTION_MAX_LENGTH))
        return
    }

    fun savePostForUser(
        uid: String,
        resolvedDisplayName: String,
        resolvedUsername: String?,
    ) {
        val postRef = db.collection("posts").document()
        val safeDisplayName = normalizeDisplayName(resolvedDisplayName)
            .ifEmpty { "Pengguna" }
            .take(DISPLAY_NAME_MAX_LENGTH)
        val safeUsername = resolvedUsername
            ?.let(::normalizeUsername)
            ?.takeIf(::isValidUsernameFormat)

        fun notifyTaggedFriendsAndComplete() {
            if (trimmedCategory.isNotEmpty()) {
                LocalPostCategories[postRef.id] = trimmedCategory
            }
            taggedFriends.forEach { friend ->
                if (shouldSendOrShowSocialNotification(NotificationType.TAG, uid, friend.uid)) {
                    sendPostNotification(
                        db = db,
                        recipientUid = friend.uid,
                        actorId = uid,
                        actorName = safeDisplayName,
                        postId = postRef.id,
                        type = NotificationType.TAG,
                        deterministicId = "tag_${postRef.id}_${friend.uid}",
                    )
                }
            }
            onSuccess()
        }

        fun writeDocument(
            primaryImageUrl: String? = null,
            finalImageUrls: List<String> = emptyList(),
        ) {
            val resolvedImageUrls = resolvePostImageUrls(
                imageUrl = primaryImageUrl,
                imageUrls = finalImageUrls,
            )
            val imageFields = buildPostImagePayloadFields(
                imageUrl = primaryImageUrl,
                imageUrls = finalImageUrls,
            )
            val keywords = buildSearchKeywords(
                caption = caption,
                category = trimmedCategory,
                authorName = safeDisplayName,
                taggedFriends = taggedFriends,
                hasPhoto = resolvedImageUrls.isNotEmpty(),
                authorUsername = safeUsername.orEmpty(),
            )
            val basePost = hashMapOf<String, Any>(
                "authorId" to uid,
                "authorName" to safeDisplayName,
                "caption" to caption,
                "imageUrl" to resolvedImageUrls.firstOrNull().orEmpty(),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            basePost.putAll(taggedFriendsFields(taggedFriends))

            val fullPost = HashMap(basePost).apply {
                putAll(imageFields)
                put("authorDisplayName", safeDisplayName)
                if (safeUsername != null) put("authorUsername", safeUsername)
                put("searchKeywords", keywords)
                if (trimmedCategory.isNotEmpty()) put("category", trimmedCategory)
            }

            postRef.set(fullPost)
                .addOnSuccessListener {
                    notifyTaggedFriendsAndComplete()
                }
                .addOnFailureListener { error ->
                    val isPermissionDenied = (error as? FirebaseFirestoreException)?.code ==
                        FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                        error.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true
                    if (isPermissionDenied) {
                        // Fallback jika Firestore Rules di server belum mengizinkan field baru (mis. imageUrls)
                        postRef.set(basePost)
                            .addOnSuccessListener { notifyTaggedFriendsAndComplete() }
                            .addOnFailureListener { fallbackError ->
                                onError(feedStrings.errorSavePostFailed(fallbackError.localizedMessage))
                            }
                    } else {
                        onError(feedStrings.errorSavePostFailed(error.localizedMessage))
                    }
                }
        }

        val targetUris = buildList {
            if (photoUris.isNotEmpty()) {
                addAll(photoUris)
            } else if (photoUri != null) {
                add(photoUri)
            }
        }.take(POST_MAX_IMAGES)

        if (targetUris.isEmpty()) {
            val preResolvedUrls = resolvePostImageUrls(imageUrl = null, imageUrls = imageUrls)
            writeDocument(
                primaryImageUrl = preResolvedUrls.firstOrNull(),
                finalImageUrls = preResolvedUrls,
            )
            return
        }

        PostPhotoUploader.uploadMultiple(
            context = context,
            uris = targetUris,
            onProgress = onUploadProgress,
            onWaiting = { _, _ -> onWaitingUpload() },
            onSuccess = { uploaded ->
                val combinedUrls = resolvePostImageUrls(
                    imageUrl = null,
                    imageUrls = imageUrls + uploaded,
                )
                writeDocument(
                    primaryImageUrl = combinedUrls.firstOrNull(),
                    finalImageUrls = combinedUrls,
                )
            },
            onError = onError,
        )
    }

    fun resolveAuthorAndSave(user: FirebaseUser) {
        val fallbackDisplay = normalizeDisplayName(authorName)
            .ifEmpty { user.resolveDisplayName("Pengguna") }
            .take(DISPLAY_NAME_MAX_LENGTH)
        val preResolvedUsername = authorUsername
            ?.let(::normalizeUsername)
            ?.takeIf(::isValidUsernameFormat)

        if (preResolvedUsername != null) {
            savePostForUser(user.uid, fallbackDisplay, preResolvedUsername)
            return
        }

        db.collection("users")
            .document(user.uid)
            .get()
            .addOnSuccessListener { doc ->
                val displayFromDoc = doc?.getString("displayName")
                    ?.let(::normalizeDisplayName)
                    ?.takeIf { it.isNotEmpty() }
                    ?: doc?.getString("name")
                        ?.let(::normalizeDisplayName)
                        ?.takeIf { it.isNotEmpty() }
                    ?: fallbackDisplay
                val usernameFromDoc = resolveSafeUsernameFallback(
                    rawUsername = doc?.getString("usernameLower")?.takeIf { it.isNotBlank() }
                        ?: doc?.getString("username"),
                    rawDisplayName = displayFromDoc,
                    rawEmail = user.email,
                )
                savePostForUser(user.uid, displayFromDoc, usernameFromDoc)
            }
            .addOnFailureListener {
                val fallbackUsername = resolveSafeUsernameFallback(
                    rawUsername = null,
                    rawDisplayName = fallbackDisplay,
                    rawEmail = user.email,
                )
                savePostForUser(user.uid, fallbackDisplay, fallbackUsername)
            }
    }

    val currentUser = auth.currentUser
    if (currentUser != null) {
        resolveAuthorAndSave(currentUser)
    } else {
        auth.signInAnonymously()
            .addOnSuccessListener { result ->
                val user = result.user
                if (user != null) resolveAuthorAndSave(user)
                else onError(feedStrings.errorUserIdNotFound)
            }
            .addOnFailureListener { error ->
                onError(feedStrings.errorAnonymousLoginFailed(error.message))
            }
    }
}

/** Membuat profil akun lama bila belum tersedia tanpa menimpa profil yang sudah diedit. */
fun syncCurrentUserToFirestore(onError: (String) -> Unit = {}) {
    val user = currentUserOrNull() ?: return
    ensureUserProfile(user).addOnFailureListener {
        if (currentUserOrNull()?.uid == user.uid) {
            val message = AppStringsProvider.get(AppLanguageHolder.currentLanguage)
                .feed
                .errorProfileSyncFailed
            onError(message)
        }
    }
}

private var hasSeededCurrentSession = false

/**
 * Mengisi otomatis koleksi awal di Firestore (`users`, `users/{uid}/following`,
 * `users/{uid}/notifications`, `posts`, dan `chats` beserta `messages`) untuk akun
 * yang sedang login apabila masih kosong, sehingga pengguna tidak perlu input manual di Firebase Console.
 */
fun seedInitialFirestoreCollectionsIfNeeded(onComplete: () -> Unit = {}) {
    val user = currentUserOrNull() ?: return
    if (hasSeededCurrentSession) return
    hasSeededCurrentSession = true

    val uid = user.uid
    val myName = user.resolveDisplayName("Anda")
    val db = FirebaseFirestore.getInstance()

    val seedFriends = listOf(
        FollowingFriend(uid = "user_monster_basket", displayName = "Monster Basket"),
        FollowingFriend(uid = "user_kenangan_terindah", displayName = "KenanganTerindah"),
        FollowingFriend(uid = "user_sayur_olahraga", displayName = "SayurOlahraga"),
        FollowingFriend(uid = "user_bibi_olahraga", displayName = "BibiOlahraga"),
        FollowingFriend(uid = "user_gurita_bola", displayName = "Gurita bola"),
        FollowingFriend(uid = "user_kucing_padel", displayName = "Kucing padel"),
    )

    try {
        // 1. Pastikan dokumen users/{uid} milik pengguna aktif memiliki counter & profil lengkap
        val myUserRef = db.collection("users").document(uid)
        myUserRef.get().addOnSuccessListener { doc ->
            val updates = hashMapOf<String, Any>(
                "displayName" to myName,
                "username" to myName,
                "name" to myName,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (doc == null || !doc.exists() || doc.get("followingCount") == null) {
                updates["followersCount"] = 12L
                updates["followingCount"] = seedFriends.size.toLong()
                updates["postsCount"] = 2L
            }
            myUserRef.set(updates, SetOptions.merge())
        }

        // 2. Isi sub-koleksi users/{uid}/following bila masih kosong & daftarkan profil teman di koleksi users
        val followingCol = myUserRef.collection("following")
        followingCol.limit(1).get().addOnSuccessListener { snap ->
            if (snap != null && snap.isEmpty) {
                seedFriends.forEach { friend ->
                    followingCol.document(friend.uid).set(
                        mapOf(
                            "uid" to friend.uid,
                            "displayName" to friend.displayName,
                            "name" to friend.displayName,
                            "username" to friend.displayName,
                            "createdAt" to FieldValue.serverTimestamp(),
                        ),
                        SetOptions.merge(),
                    )
                    db.collection("users").document(friend.uid).set(
                        mapOf(
                            "displayName" to friend.displayName,
                            "username" to friend.displayName,
                            "name" to friend.displayName,
                            "followersCount" to 24L,
                            "followingCount" to 18L,
                            "postsCount" to 3L,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                        SetOptions.merge(),
                    )
                }
            }
        }

        // 3. Isi postingan awal di koleksi posts bila koleksi posts masih kosong
        val postsCol = db.collection("posts")
        postsCol.limit(1).get().addOnSuccessListener { postSnap ->
            if (postSnap != null && postSnap.isEmpty) {
                val post1Id = "seed_post_sayur"
                val post2Id = "seed_post_jogging"
                val post3Id = "seed_post_gym"

                val post1 = hashMapOf<String, Any>(
                    "authorId" to uid,
                    "authorName" to "SayurOlahraga",
                    "caption" to "Ayo mulai konsumsi sayur supaya harimu makin sehat",
                    "category" to "Makanan Sehat",
                    "searchKeywords" to buildSearchKeywords(
                        caption = "Ayo mulai konsumsi sayur supaya harimu makin sehat",
                        category = "Makanan Sehat",
                        authorName = "SayurOlahraga",
                    ),
                    "likes" to 57L,
                    "likedByIds" to listOf("user_monster_basket"),
                    "likedByNames" to listOf("Monster Basket"),
                    "comment" to 1L,
                    "Share" to 8L,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
                val post2 = hashMapOf<String, Any>(
                    "authorId" to uid,
                    "authorName" to "KenanganTerindah",
                    "caption" to "Jogging santuy lagi guys with my bestie",
                    "category" to "Olahraga Pagi, Kardio",
                    "searchKeywords" to buildSearchKeywords(
                        caption = "Jogging santuy lagi guys with my bestie",
                        category = "Olahraga Pagi, Kardio",
                        authorName = "KenanganTerindah",
                        taggedFriends = listOf(FollowingFriend(uid, myName)),
                    ),
                    "taggedFriendIds" to listOf(uid),
                    "taggedFriends" to listOf(mapOf("uid" to uid, "displayName" to myName)),
                    "likes" to 57L,
                    "likedByIds" to listOf("user_monster_basket"),
                    "likedByNames" to listOf("Monster Basket"),
                    "comment" to 0L,
                    "Share" to 8L,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
                val post3 = hashMapOf<String, Any>(
                    "authorId" to uid,
                    "authorName" to "BibiOlahraga",
                    "caption" to "Always on Proces",
                    "category" to "Bulking, Foto Orang",
                    "searchKeywords" to buildSearchKeywords(
                        caption = "Always on Proces",
                        category = "Bulking, Foto Orang",
                        authorName = "BibiOlahraga",
                    ),
                    "likes" to 57L,
                    "likedByIds" to listOf("user_kenangan_terindah", "user_monster_basket"),
                    "likedByNames" to listOf("NamaPengguna", "Monster Basket"),
                    "comment" to 0L,
                    "Share" to 8L,
                    "createdAt" to FieldValue.serverTimestamp(),
                )

                postsCol.document(post1Id).set(post1, SetOptions.merge())
                postsCol.document(post2Id).set(post2, SetOptions.merge())
                postsCol.document(post3Id).set(post3, SetOptions.merge())
            }
        }

        // 4. Isi sub-koleksi users/{uid}/notifications bila masih kosong
        val notifCol = myUserRef.collection("notifications")
        notifCol.limit(1).get().addOnSuccessListener { notifSnap ->
            if (notifSnap != null && notifSnap.isEmpty) {
                notifCol.document("seed_notif_like_monster").set(
                    mapOf(
                        "actorId" to uid,
                        "actorName" to "Monster Basket",
                        "postId" to "seed_post_gym",
                        "type" to NotificationType.LIKE.code,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                    SetOptions.merge(),
                )
                notifCol.document("seed_notif_tag_kenangan").set(
                    mapOf(
                        "actorId" to uid,
                        "actorName" to "KenanganTerindah",
                        "postId" to "seed_post_jogging",
                        "type" to NotificationType.TAG.code,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                    SetOptions.merge(),
                )
                notifCol.document("seed_notif_comment_sayur").set(
                    mapOf(
                        "actorId" to uid,
                        "actorName" to "SayurOlahraga",
                        "postId" to "seed_post_sayur",
                        "type" to NotificationType.COMMENT.code,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                    SetOptions.merge(),
                )
            }
        }

        // 5. Isi koleksi chats & sub-koleksi messages bila masih kosong
        val chatsCol = db.collection("chats")
        chatsCol.limit(1).get().addOnSuccessListener { chatSnap ->
            if (chatSnap != null && chatSnap.isEmpty) {
                val dmMonsterId = directChatRoomId(uid, "user_monster_basket")
                val dmKenanganId = directChatRoomId(uid, "user_kenangan_terindah")
                val groupGymId = "group_gymclub"

                val monsterChatRef = chatsCol.document(dmMonsterId)
                monsterChatRef.set(
                    mapOf(
                        "name" to "Monster Basket",
                        "isGroup" to false,
                        "statusOrMembers" to "aktif 2 jam lalu",
                        "lastMessage" to "Ayo bro",
                        "dateLabel" to "4/11",
                        "participantIds" to listOf(uid, "user_monster_basket"),
                        "participantNames" to listOf(myName, "Monster Basket"),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                    SetOptions.merge(),
                )
                monsterChatRef.collection("messages").document("m1").set(
                    mapOf(
                        "senderId" to "user_monster_basket",
                        "senderName" to "Monster Basket",
                        "text" to "Bro nanti olahraga bareng dong, kepengen banget main basket gue",
                        "timeText" to "11:20",
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
                monsterChatRef.collection("messages").document("m2").set(
                    mapOf(
                        "senderId" to uid,
                        "senderName" to myName,
                        "text" to "Kapan kapan gas bro",
                        "timeText" to "11:21",
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )

                val kenanganChatRef = chatsCol.document(dmKenanganId)
                kenanganChatRef.set(
                    mapOf(
                        "name" to "KenanganTerindah",
                        "isGroup" to false,
                        "statusOrMembers" to "aktif 1 jam lalu",
                        "lastMessage" to "Ayok olahraga bareng temannn",
                        "dateLabel" to "4/11",
                        "participantIds" to listOf(uid, "user_kenangan_terindah"),
                        "participantNames" to listOf(myName, "KenanganTerindah"),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                    SetOptions.merge(),
                )
                kenanganChatRef.collection("messages").document("k1").set(
                    mapOf(
                        "senderId" to "user_kenangan_terindah",
                        "senderName" to "KenanganTerindah",
                        "text" to "Ayok olahraga bareng temannn",
                        "timeText" to "11:22",
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )

                val gymGroupRef = chatsCol.document(groupGymId)
                gymGroupRef.set(
                    mapOf(
                        "name" to "GymClub",
                        "isGroup" to true,
                        "statusOrMembers" to "Anda,Monster Basket,KenanganTerindah",
                        "lastMessage" to "Monster Basket: Siapa mau gym soree",
                        "dateLabel" to "4/11",
                        "participantIds" to listOf(uid, "user_monster_basket", "user_kenangan_terindah"),
                        "participantNames" to listOf(myName, "Monster Basket", "KenanganTerindah"),
                        "createdBy" to uid,
                        "ownerId" to uid,
                        "adminIds" to listOf(uid),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                    SetOptions.merge(),
                )
                gymGroupRef.collection("messages").document("g1").set(
                    mapOf(
                        "senderId" to "user_monster_basket",
                        "senderName" to "Monster Basket",
                        "text" to "Siapa mau gym soree",
                        "timeText" to "11:20",
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            onComplete()
        }
    } catch (_: Exception) {
    }
}

/**
 * Memuat daftar teman/akun dari Firebase:
 * 1. Sub-koleksi `users/{uid}/following`
 * 2. Field `following` pada dokumen `users/{uid}` (bila ada)
 * 3. Koleksi `users` dan penulis unik pada koleksi `posts` (selain akun yang sedang login)
 */
fun loadFirebaseFriends(
    uid: String?,
    currentUserName: String = "",
    onResult: (List<FollowingFriend>) -> Unit,
    onError: (String) -> Unit = {},
) {
    val db = FirebaseFirestore.getInstance()
    val collected = mutableListOf<FollowingFriend>()

    fun publishMerged() {
        val filtered = collected.filterNot { friend ->
            (uid != null && friend.uid == uid) ||
                (currentUserName.isNotBlank() && friend.displayName.equals(currentUserName, ignoreCase = true))
        }
        onResult(sortFollowingFriends(filtered))
    }

    fun fetchFromUsersAndPosts() {
        db.collection("users")
            .limit(50)
            .get()
            .addOnSuccessListener { usersSnap ->
                usersSnap.documents.forEach { doc ->
                    followingFriendFrom(doc.id, doc.data.orEmpty())?.let { collected.add(it) }
                }
                publishMerged()
            }
            .addOnCompleteListener {
                db.collection("posts")
                    .limit(50)
                    .get()
                    .addOnSuccessListener { postsSnap ->
                        postsSnap.documents.forEach { doc ->
                            val authorName = doc.getString("authorName")?.trim().orEmpty()
                            val authorId = doc.getString("authorId")?.trim().orEmpty()
                                .ifEmpty { "author_${authorName.lowercase()}" }
                            if (authorName.isNotEmpty()) {
                                collected.add(FollowingFriend(uid = authorId, displayName = authorName))
                            }
                            val taggedRaw = doc.get("taggedFriends") as? List<*>
                            taggedRaw.orEmpty().forEach { item ->
                                val map = item as? Map<*, *> ?: return@forEach
                                val tUid = (map["uid"] as? String)?.trim().orEmpty()
                                val tName = (map["displayName"] as? String)?.trim().orEmpty()
                                if (tUid.isNotEmpty() && tName.isNotEmpty()) {
                                    collected.add(FollowingFriend(uid = tUid, displayName = tName))
                                }
                            }
                        }
                        publishMerged()
                    }
                    .addOnFailureListener { err ->
                        if (collected.isEmpty()) {
                            val fallbackError = AppStringsProvider.get(AppLanguageHolder.currentLanguage)
                                .feed
                                .errorLoadAccountsFailed
                            onError(err.localizedMessage ?: fallbackError)
                        } else {
                            publishMerged()
                        }
                    }
            }
    }

    if (uid == null) {
        fetchFromUsersAndPosts()
        return
    }

    db.collection("users")
        .document(uid)
        .collection("following")
        .get()
        .addOnSuccessListener { snap ->
            snap.documents.forEach { doc ->
                followingFriendFrom(doc.id, doc.data.orEmpty())?.let { collected.add(it) }
            }
            publishMerged()
        }
        .addOnCompleteListener {
            db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener { userDoc ->
                    val rawFollowing = userDoc.get("following") as? List<*>
                    rawFollowing.orEmpty().forEachIndexed { idx, entry ->
                        when (entry) {
                            is String -> if (entry.isNotBlank()) {
                                collected.add(FollowingFriend(uid = entry.trim(), displayName = entry.trim()))
                            }
                            is Map<*, *> -> {
                                @Suppress("UNCHECKED_CAST")
                                followingFriendFrom(
                                    documentId = (entry["uid"] as? String) ?: "follow_$idx",
                                    data = entry as Map<String, Any?>,
                                )?.let { collected.add(it) }
                            }
                        }
                    }
                    publishMerged()
                }
                .addOnCompleteListener {
                    fetchFromUsersAndPosts()
                }
        }
}

