package com.example.olahragakuy.pages.profile.user

const val USERNAMES_COLLECTION = "usernames"
const val DISPLAY_NAME_MIN_LENGTH = 1
const val DISPLAY_NAME_MAX_LENGTH = 50
const val USERNAME_MIN_LENGTH = 3
const val USERNAME_MAX_LENGTH = 24

private const val DEFAULT_USERNAME_FALLBACK = "pengguna"
private val WHITESPACE_COLLAPSE_REGEX = Regex("\\s+")
private val USERNAME_ALLOWED_REGEX = Regex("^[a-z0-9._]+$")
private val NON_USERNAME_CHARS_REGEX = Regex("[^a-z0-9._]+")
private val MULTI_UNDERSCORE_REGEX = Regex("_{2,}")
private val MULTI_DOT_REGEX = Regex("\\.{2,}")
private val NON_ALPHANUMERIC_REGEX = Regex("[^a-z0-9]")

/** Dilempar saat klaim atomik `usernames/{usernameLower}` gagal karena sudah dimiliki akun lain. */
class UsernameTakenException(
    val attemptedUsername: String,
    message: String = "Username @$attemptedUsername sudah digunakan.",
) : Exception(message)

/** Merapikan spasi tepi dan spasi ganda pada Display Name tanpa mengubah huruf besar/kecil. */
fun normalizeDisplayName(raw: String): String =
    raw.trim().replace(WHITESPACE_COLLAPSE_REGEX, " ")

/** Memvalidasi Display Name (1..50 karakter, bebas spasi & kapitalisasi, boleh kembar). */
fun validateDisplayName(raw: String): String? {
    val normalized = normalizeDisplayName(raw)
    return when {
        normalized.length < DISPLAY_NAME_MIN_LENGTH -> "Nama tampilan tidak boleh kosong."
        normalized.length > DISPLAY_NAME_MAX_LENGTH ->
            "Nama tampilan maksimal $DISPLAY_NAME_MAX_LENGTH karakter."
        else -> null
    }
}

/** Menormalisasi input username menjadi huruf kecil tanpa spasi tepi dan tanpa prefix `@`. */
fun normalizeUsername(raw: String): String =
    raw.trim().removePrefix("@").lowercase()

/**
 * Memeriksa apakah username yang sudah dinormalisasi memenuhi aturan ketat global:
 * panjang 3..24, hanya `[a-z0-9._]`, tidak diawali/diakhiri `.`, dan tidak mengandung `..`.
 */
fun isValidUsernameFormat(normalized: String): Boolean =
    normalized.length in USERNAME_MIN_LENGTH..USERNAME_MAX_LENGTH &&
        USERNAME_ALLOWED_REGEX.matches(normalized) &&
        !normalized.startsWith('.') &&
        !normalized.endsWith('.') &&
        !normalized.contains("..")

/** Memvalidasi input username dan mengembalikan pesan error ramah bahasa Indonesia bila tidak valid. */
fun validateUsername(raw: String): String? {
    val normalized = normalizeUsername(raw)
    return when {
        normalized.isEmpty() -> "Username tidak boleh kosong."
        normalized.length < USERNAME_MIN_LENGTH ->
            "Username minimal $USERNAME_MIN_LENGTH karakter."
        normalized.length > USERNAME_MAX_LENGTH ->
            "Username maksimal $USERNAME_MAX_LENGTH karakter."
        !USERNAME_ALLOWED_REGEX.matches(normalized) ->
            "Username hanya boleh huruf kecil, angka, titik (.), atau underscore (_) tanpa spasi."
        normalized.startsWith('.') || normalized.endsWith('.') ->
            "Username tidak boleh diawali atau diakhiri dengan titik (.)."
        normalized.contains("..") ->
            "Username tidak boleh mengandung dua titik berurutan (..)."
        else -> null
    }
}

/**
 * Menghasilkan kandidat base username huruf kecil valid dari nama tampilan atau email.
 * Dijamin selalu memenuhi [isValidUsernameFormat].
 */
fun suggestUsernameBaseFromName(nameOrEmail: String): String {
    val trimmed = nameOrEmail.trim()
    val rawSource = when {
        trimmed.isEmpty() -> ""
        trimmed.contains('@') && !trimmed.startsWith('@') -> trimmed.substringBefore('@')
        else -> trimmed.removePrefix("@")
    }
    var cleaned = rawSource
        .lowercase()
        .replace(NON_USERNAME_CHARS_REGEX, "_")
        .replace(MULTI_DOT_REGEX, ".")
        .replace(MULTI_UNDERSCORE_REGEX, "_")
        .replace("._", "_")
        .replace("_.", "_")
        .trim('.', '_')

    if (cleaned.length > USERNAME_MAX_LENGTH) {
        cleaned = cleaned.take(USERNAME_MAX_LENGTH).trimEnd('.', '_')
    }

    val padded = when (cleaned.length) {
        0 -> DEFAULT_USERNAME_FALLBACK
        1 -> "${cleaned}_01"
        2 -> "${cleaned}_1"
        else -> cleaned
    }

    val finalCandidate = padded.take(USERNAME_MAX_LENGTH).trimEnd('.')
    return if (isValidUsernameFormat(finalCandidate)) finalCandidate else DEFAULT_USERNAME_FALLBACK
}

/**
 * Menggabungkan base username dan suffix dengan pemisah `_` sambil menjamin total `<= 24` karakter
 * dan memenuhi [isValidUsernameFormat].
 */
fun buildUsernameCandidateWithSuffix(base: String, suffix: String): String {
    val cleanBase = suggestUsernameBaseFromName(base)
    val cleanSuffix = suffix.lowercase().replace(NON_ALPHANUMERIC_REGEX, "")
    if (cleanSuffix.isEmpty()) return cleanBase

    val boundedSuffix = cleanSuffix.take(USERNAME_MAX_LENGTH - 2)
    val maxBaseLength = (USERNAME_MAX_LENGTH - boundedSuffix.length - 1).coerceAtLeast(1)
    val trimmedBase = cleanBase.take(maxBaseLength).trimEnd('.', '_').ifEmpty { "u" }
    val combined = "${trimmedBase}_${boundedSuffix}".take(USERNAME_MAX_LENGTH).trimEnd('.')

    return when {
        isValidUsernameFormat(combined) -> combined
        combined.length < USERNAME_MIN_LENGTH -> suggestUsernameBaseFromName(combined)
        else -> DEFAULT_USERNAME_FALLBACK
    }
}

/**
 * Mengembalikan username huruf kecil yang aman & valid untuk dokumen baru maupun lama.
 * Jika [rawUsername] sudah valid, nilai normalized-nya dipakai; bila tidak, disanitasi dari fallback.
 */
fun resolveSafeUsernameFallback(
    rawUsername: String?,
    rawDisplayName: String?,
    rawEmail: String? = null,
): String {
    if (!rawUsername.isNullOrBlank()) {
        val normalized = normalizeUsername(rawUsername)
        if (isValidUsernameFormat(normalized)) return normalized
    }
    val fallbackSource = listOf(rawUsername, rawDisplayName, rawEmail)
        .firstOrNull { !it.isNullOrBlank() }
        .orEmpty()
    return suggestUsernameBaseFromName(fallbackSource)
}

/** Memformat handle tampilan agar selalu diawali tepat satu `@` tanpa `@@` ganda. */
fun formatUsernameHandle(
    rawUsername: String?,
    fallbackDisplayName: String? = null,
): String {
    val handle = resolveSafeUsernameFallback(
        rawUsername = rawUsername,
        rawDisplayName = fallbackDisplayName,
    )
    return "@$handle"
}
