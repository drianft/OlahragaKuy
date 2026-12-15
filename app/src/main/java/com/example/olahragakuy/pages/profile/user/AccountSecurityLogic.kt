package com.example.olahragakuy.pages.profile.user

import com.example.olahragakuy.ui.i18n.AppStrings
import com.example.olahragakuy.ui.i18n.accountSecurity
import com.example.olahragakuy.ui.i18n.auth
import com.example.olahragakuy.ui.i18n.common
import java.util.Locale

const val PROVIDER_ID_PASSWORD = "password"
const val PROVIDER_ID_GOOGLE = "google.com"
const val PROVIDER_ID_FIREBASE = "firebase"
const val ACCOUNT_PASSWORD_MIN_LENGTH = 8
private const val ACCOUNT_EMAIL_MAX_LENGTH = 254

private val AccountEmailLocalRegex = Regex("^[A-Za-z0-9+_.-]+$")
private val AccountEmailDomainLabelRegex = Regex("^[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?$")
private val AccountEmailTldRegex = Regex("^[A-Za-z]{2,63}$")

/**
 * Metode autentikasi aktif akun Firebase berdasarkan daftar `providerData`.
 */
enum class AccountSignInMethod {
    EMAIL_PASSWORD,
    GOOGLE_ONLY,
    GOOGLE_AND_PASSWORD,
    UNKNOWN,
    ;

    /** True jika akun memiliki kredensial email/kata sandi lokal untuk re-authentication. */
    val canUsePasswordReauth: Boolean
        get() = this == EMAIL_PASSWORD || this == GOOGLE_AND_PASSWORD

    /** True jika akun murni login via Google Sign-In tanpa kata sandi lokal. */
    val isGoogleOnly: Boolean
        get() = this == GOOGLE_ONLY
}

/**
 * Menentukan metode masuk akun dari kumpulan `providerId` Firebase Auth.
 * Mengabaikan entri metadata `"firebase"` dan string kosong/blank.
 */
fun resolveAccountSignInMethod(providerIds: Collection<String>): AccountSignInMethod {
    val normalized = providerIds.asSequence()
        .map { it.trim().lowercase(Locale.ROOT) }
        .filter { it.isNotEmpty() && it != PROVIDER_ID_FIREBASE }
        .toSet()

    val hasPassword = PROVIDER_ID_PASSWORD in normalized
    val hasGoogle = PROVIDER_ID_GOOGLE in normalized

    return when {
        hasPassword && hasGoogle -> AccountSignInMethod.GOOGLE_AND_PASSWORD
        hasPassword -> AccountSignInMethod.EMAIL_PASSWORD
        hasGoogle -> AccountSignInMethod.GOOGLE_ONLY
        else -> AccountSignInMethod.UNKNOWN
    }
}

/**
 * Mengembalikan label dwibahasa metode masuk untuk tampilan ringkasan di pengaturan akun.
 * Mengembalikan string kosong untuk [AccountSignInMethod.UNKNOWN] agar UI tidak menampilkan klaim keliru.
 */
fun signInMethodLabel(
    method: AccountSignInMethod,
    strings: AppStrings,
): String = when (method) {
    AccountSignInMethod.EMAIL_PASSWORD -> strings.accountSecurity.signInMethodEmailPassword
    AccountSignInMethod.GOOGLE_ONLY -> strings.accountSecurity.signInMethodGoogle
    AccountSignInMethod.GOOGLE_AND_PASSWORD -> strings.accountSecurity.signInMethodGoogleAndPassword
    AccountSignInMethod.UNKNOWN -> ""
}

/**
 * Validasi format email murni Kotlin (aman untuk unit test JVM tanpa `android.util.Patterns`).
 */
fun isValidAccountEmailFormat(rawEmail: String): Boolean {
    val email = rawEmail.trim()
    if (email.isEmpty() || email.length > ACCOUNT_EMAIL_MAX_LENGTH) return false
    if (email.any { it.isWhitespace() }) return false

    val atIndex = email.indexOf('@')
    if (atIndex <= 0 || atIndex != email.lastIndexOf('@') || atIndex == email.lastIndex) {
        return false
    }

    val localPart = email.substring(0, atIndex)
    val domainPart = email.substring(atIndex + 1)

    if (localPart.length > 64) return false
    if (localPart.startsWith('.') || localPart.endsWith('.') || localPart.contains("..")) {
        return false
    }
    if (!AccountEmailLocalRegex.matches(localPart)) return false

    if (domainPart.startsWith('.') || domainPart.endsWith('.') || domainPart.contains("..")) {
        return false
    }
    val labels = domainPart.split('.')
    if (labels.size < 2) return false
    if (!labels.all { AccountEmailDomainLabelRegex.matches(it) }) return false
    if (!AccountEmailTldRegex.matches(labels.last())) return false

    return true
}

/**
 * Aturan kekuatan kata sandi yang 100% konsisten dengan `RegisterScreen.kt`:
 * minimal 8 karakter, mengandung minimal 1 huruf dan 1 angka.
 */
fun meetsAccountPasswordRequirements(password: String): Boolean =
    password.length >= ACCOUNT_PASSWORD_MIN_LENGTH &&
        password.any { it.isLetter() } &&
        password.any { it.isDigit() }

data class ChangeEmailValidationResult(
    val normalizedNewEmail: String,
    val newEmailError: String? = null,
    val currentPasswordError: String? = null,
) {
    val isValid: Boolean
        get() = newEmailError == null && currentPasswordError == null
}

/**
 * Memvalidasi input form Ganti Email secara murni (ID ↔ EN).
 */
fun validateChangeEmailInput(
    currentEmail: String?,
    newEmail: String,
    currentPassword: String,
    strings: AppStrings,
): ChangeEmailValidationResult {
    val trimmedNewEmail = newEmail.trim()
    val trimmedCurrentEmail = currentEmail?.trim().orEmpty()

    val newEmailError = when {
        trimmedNewEmail.isEmpty() -> strings.auth.errorEmailEmpty
        !isValidAccountEmailFormat(trimmedNewEmail) -> strings.auth.errorEmailInvalid
        trimmedCurrentEmail.isNotEmpty() &&
            trimmedNewEmail.equals(trimmedCurrentEmail, ignoreCase = true) ->
            strings.accountSecurity.errorNewEmailSameAsCurrent
        else -> null
    }

    val currentPasswordError = if (currentPassword.isEmpty()) {
        strings.accountSecurity.errorCurrentPasswordEmpty
    } else {
        null
    }

    return ChangeEmailValidationResult(
        normalizedNewEmail = trimmedNewEmail,
        newEmailError = newEmailError,
        currentPasswordError = currentPasswordError,
    )
}

data class ChangePasswordValidationResult(
    val currentPasswordError: String? = null,
    val newPasswordError: String? = null,
    val confirmPasswordError: String? = null,
) {
    val isValid: Boolean
        get() = currentPasswordError == null &&
            newPasswordError == null &&
            confirmPasswordError == null
}

/**
 * Memvalidasi input form Ganti Kata Sandi secara murni (100% konsisten dengan `RegisterScreen.kt`).
 */
fun validateChangePasswordInput(
    currentPassword: String,
    newPassword: String,
    confirmNewPassword: String,
    strings: AppStrings,
): ChangePasswordValidationResult {
    val currentPasswordError = if (currentPassword.isEmpty()) {
        strings.accountSecurity.errorCurrentPasswordEmpty
    } else {
        null
    }

    val newPasswordError = when {
        newPassword.isEmpty() -> strings.auth.errorPasswordEmpty
        !meetsAccountPasswordRequirements(newPassword) -> strings.auth.errorPasswordRequirements
        currentPassword.isNotEmpty() && newPassword == currentPassword ->
            strings.accountSecurity.errorNewPasswordSameAsCurrent
        else -> null
    }

    val confirmPasswordError = when {
        confirmNewPassword.isEmpty() -> strings.auth.errorConfirmPasswordEmpty
        newPassword != confirmNewPassword -> strings.auth.errorPasswordsMismatch
        else -> null
    }

    return ChangePasswordValidationResult(
        currentPasswordError = currentPasswordError,
        newPasswordError = newPasswordError,
        confirmPasswordError = confirmPasswordError,
    )
}

/**
 * Hasil evaluasi perbandingan email aktif Firebase Auth dengan email pending lokal.
 */
enum class EmailSyncEvaluation {
    NO_PENDING,
    STILL_PENDING,
    VERIFIED_MATCH,
}

/**
 * Mengevaluasi apakah proses `verifyBeforeUpdateEmail` telah terverifikasi pada Firebase Auth.
 */
fun evaluatePendingEmailSync(
    currentAuthEmail: String?,
    pendingNewEmail: String?,
): EmailSyncEvaluation {
    val cleanPending = pendingNewEmail?.trim().orEmpty()
    if (cleanPending.isEmpty()) return EmailSyncEvaluation.NO_PENDING

    val cleanCurrent = currentAuthEmail?.trim().orEmpty()
    return if (cleanCurrent.equals(cleanPending, ignoreCase = true)) {
        EmailSyncEvaluation.VERIFIED_MATCH
    } else {
        EmailSyncEvaluation.STILL_PENDING
    }
}

/**
 * Konteks operasi keamanan akun untuk pemetaan pesan error Firebase Auth.
 */
enum class AccountSecurityAction {
    CHANGE_EMAIL,
    CHANGE_PASSWORD,
    RELOAD_EMAIL,
}

/**
 * Mendeteksi apakah error Firebase Auth menandakan sesi/token telah dicabut
 * (misalnya setelah tautan verifikasi email baru diklik atau akun tidak valid).
 */
fun isSessionRevokedAuthError(
    errorCode: String?,
    isInvalidUserException: Boolean,
): Boolean {
    val normalizedCode = errorCode?.trim()?.uppercase(Locale.ROOT).orEmpty()
    if (normalizedCode in SESSION_REVOKED_ERROR_CODES) return true
    return isInvalidUserException
}

/**
 * Memetakan kode error Firebase Auth menjadi pesan ramah terlokalisasi (ID ↔ EN).
 */
fun mapAccountSecurityAuthError(
    errorCode: String?,
    isNetworkError: Boolean,
    isInvalidUserOrToken: Boolean,
    action: AccountSecurityAction,
    strings: AppStrings,
): String {
    if (isNetworkError) return strings.common.networkError

    val normalizedCode = errorCode?.trim()?.uppercase(Locale.ROOT).orEmpty()
    return when (normalizedCode) {
        "ERROR_WRONG_PASSWORD",
        "ERROR_INVALID_CREDENTIAL",
        "ERROR_INVALID_LOGIN_CREDENTIALS",
        -> strings.accountSecurity.errorCurrentPasswordWrong

        "ERROR_EMAIL_ALREADY_IN_USE" -> strings.auth.errorEmailAlreadyRegistered
        "ERROR_INVALID_EMAIL" -> strings.auth.errorEmailInvalid
        "ERROR_WEAK_PASSWORD" -> strings.auth.errorWeakPassword
        "ERROR_TOO_MANY_REQUESTS" -> strings.auth.errorTooManyRequests
        "ERROR_REQUIRES_RECENT_LOGIN" -> strings.accountSecurity.errorRequiresRecentLogin
        "ERROR_OPERATION_NOT_ALLOWED" -> when (action) {
            AccountSecurityAction.CHANGE_EMAIL -> strings.accountSecurity.errorEmailChangeNotAllowed
            AccountSecurityAction.CHANGE_PASSWORD -> strings.accountSecurity.errorChangePasswordFailedGeneric
            AccountSecurityAction.RELOAD_EMAIL -> strings.accountSecurity.errorReloadEmailStatusFailed
        }

        "ERROR_USER_DISABLED" -> strings.auth.errorAccountDisabled
        "ERROR_USER_TOKEN_EXPIRED",
        "ERROR_INVALID_USER_TOKEN",
        "ERROR_USER_NOT_FOUND",
        -> strings.accountSecurity.errorSessionExpiredReLogin

        else -> {
            if (isInvalidUserOrToken) {
                strings.accountSecurity.errorSessionExpiredReLogin
            } else {
                when (action) {
                    AccountSecurityAction.CHANGE_EMAIL -> strings.accountSecurity.errorChangeEmailFailedGeneric
                    AccountSecurityAction.CHANGE_PASSWORD -> strings.accountSecurity.errorChangePasswordFailedGeneric
                    AccountSecurityAction.RELOAD_EMAIL -> strings.accountSecurity.errorReloadEmailStatusFailed
                }
            }
        }
    }
}

private val SESSION_REVOKED_ERROR_CODES = setOf(
    "ERROR_USER_TOKEN_EXPIRED",
    "ERROR_INVALID_USER_TOKEN",
    "ERROR_USER_NOT_FOUND",
    "ERROR_USER_DISABLED",
)
