package com.example.olahragakuy.pages.profile.user

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException

private val AccountEmailRegex =
    Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")

internal const val EMAIL_PASSWORD_PROVIDER_ID = "password"

enum class AccountSecurityAction {
    REAUTHENTICATE,
    CHANGE_EMAIL,
    PASSWORD_RESET,
}

data class AccountAuthInfo(
    val email: String = "",
    val hasPasswordProvider: Boolean = true,
)

data class ChangeEmailValidationResult(
    val newEmailError: String? = null,
    val currentPasswordError: String? = null,
) {
    val isValid: Boolean
        get() = (newEmailError == null) && (currentPasswordError == null)
}

sealed interface AccountSecurityResult {
    data class Success(
        val title: String,
        val message: String,
    ) : AccountSecurityResult

    data class Failure(
        val message: String,
    ) : AccountSecurityResult
}

fun isValidAccountEmail(email: String): Boolean {
    val trimmed = email.trim()
    if (trimmed.isEmpty() || trimmed.length > 254) return false
    if (trimmed.contains("..") || trimmed.startsWith('.') || trimmed.endsWith('.')) return false
    val localPart = trimmed.substringBefore('@', missingDelimiterValue = "")
    return localPart.isNotEmpty() &&
        localPart.length <= 64 &&
        !localPart.endsWith('.') &&
        AccountEmailRegex.matches(trimmed)
}

fun hasEmailPasswordProvider(providerIds: Collection<String>): Boolean =
    providerIds.any { it.equals(EMAIL_PASSWORD_PROVIDER_ID, ignoreCase = true) }

fun validateChangeEmailInput(
    currentEmail: String,
    newEmail: String,
    currentPassword: String,
): ChangeEmailValidationResult {
    val trimmedCurrent = currentEmail.trim()
    val trimmedNew = newEmail.trim()

    val newEmailError = when {
        trimmedNew.isEmpty() -> "Isi email baru terlebih dahulu."
        !isValidAccountEmail(trimmedNew) -> "Masukkan format email baru yang valid."
        trimmedCurrent.isNotEmpty() && trimmedNew.equals(trimmedCurrent, ignoreCase = true) ->
            "Email baru tidak boleh sama dengan email saat ini."
        else -> null
    }

    val currentPasswordError = when {
        currentPassword.isEmpty() -> "Masukkan kata sandi saat ini untuk verifikasi."
        else -> null
    }

    return ChangeEmailValidationResult(
        newEmailError = newEmailError,
        currentPasswordError = currentPasswordError,
    )
}

fun validatePasswordResetEmail(email: String): String? {
    val trimmed = email.trim()
    return when {
        trimmed.isEmpty() -> "Isi email terlebih dahulu."
        !isValidAccountEmail(trimmed) -> "Masukkan format email yang valid."
        else -> null
    }
}

fun mapAccountSecurityErrorMessage(
    errorCode: String?,
    isNetworkError: Boolean,
    isTooManyRequests: Boolean,
    action: AccountSecurityAction,
): String {
    if (isNetworkError) {
        return "Koneksi internet bermasalah. Periksa jaringan Anda."
    }
    if (isTooManyRequests) {
        return "Terlalu banyak permintaan. Coba lagi nanti."
    }

    return when (errorCode?.trim().orEmpty().uppercase()) {
        "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" -> when (action) {
            AccountSecurityAction.REAUTHENTICATE -> "Kata sandi saat ini salah."
            AccountSecurityAction.CHANGE_EMAIL -> "Format email baru tidak valid."
            AccountSecurityAction.PASSWORD_RESET -> "Masukkan format email yang valid."
        }
        "ERROR_INVALID_EMAIL" -> "Masukkan format email yang valid."
        "ERROR_EMAIL_ALREADY_IN_USE" -> "Email baru sudah digunakan oleh akun lain."
        "ERROR_REQUIRES_RECENT_LOGIN" ->
            "Sesi login sudah terlalu lama. Silakan keluar lalu masuk kembali sebelum mengganti email."
        "ERROR_USER_DISABLED" -> "Akun dengan email ini telah dinonaktifkan."
        "ERROR_USER_NOT_FOUND", "ERROR_USER_TOKEN_EXPIRED", "ERROR_INVALID_USER_TOKEN" ->
            "Sesi akun tidak valid. Silakan keluar lalu masuk kembali."
        "ERROR_OPERATION_NOT_ALLOWED" -> when (action) {
            AccountSecurityAction.CHANGE_EMAIL ->
                "Penggantian email belum diaktifkan pada konfigurasi autentikasi proyek."
            else -> "Aksi ini tidak diizinkan pada konfigurasi autentikasi saat ini."
        }
        else -> when (action) {
            AccountSecurityAction.REAUTHENTICATE ->
                "Verifikasi kata sandi saat ini gagal. Periksa kembali kata sandi Anda."
            AccountSecurityAction.CHANGE_EMAIL ->
                "Gagal mengirim verifikasi ganti email. Coba lagi beberapa saat."
            AccountSecurityAction.PASSWORD_RESET ->
                "Gagal mengirim email pemulihan. Periksa kembali email Anda."
        }
    }
}

private fun mapFirebaseException(
    exception: Exception?,
    action: AccountSecurityAction,
): String {
    val authCode = when (exception) {
        is FirebaseAuthUserCollisionException -> "ERROR_EMAIL_ALREADY_IN_USE"
        is FirebaseAuthRecentLoginRequiredException -> "ERROR_REQUIRES_RECENT_LOGIN"
        is FirebaseAuthInvalidUserException -> exception.errorCode.ifBlank { "ERROR_USER_NOT_FOUND" }
        is FirebaseAuthInvalidCredentialsException -> exception.errorCode.ifBlank {
            if (action == AccountSecurityAction.REAUTHENTICATE) {
                "ERROR_WRONG_PASSWORD"
            } else {
                "ERROR_INVALID_EMAIL"
            }
        }
        is FirebaseAuthException -> exception.errorCode
        else -> null
    }
    return mapAccountSecurityErrorMessage(
        errorCode = authCode,
        isNetworkError = exception is FirebaseNetworkException,
        isTooManyRequests = exception is FirebaseTooManyRequestsException,
        action = action,
    )
}

fun resolveCurrentAccountAuthInfo(auth: FirebaseAuth = FirebaseAuth.getInstance()): AccountAuthInfo {
    val user = auth.currentUser ?: return AccountAuthInfo()
    val providerIds = user.providerData.map { it.providerId }
    return AccountAuthInfo(
        email = user.email?.trim().orEmpty(),
        hasPasswordProvider = hasEmailPasswordProvider(providerIds),
    )
}

fun refreshCurrentAccountAuthInfo(
    auth: FirebaseAuth = FirebaseAuth.getInstance(),
    onUpdated: (AccountAuthInfo) -> Unit,
) {
    val user = auth.currentUser
    if (user == null) {
        onUpdated(AccountAuthInfo())
        return
    }
    onUpdated(resolveCurrentAccountAuthInfo(auth))
    user.reload().addOnCompleteListener {
        onUpdated(resolveCurrentAccountAuthInfo(auth))
    }
}

fun requestAccountEmailChange(
    newEmail: String,
    currentPassword: String,
    auth: FirebaseAuth = FirebaseAuth.getInstance(),
    onResult: (AccountSecurityResult) -> Unit,
) {
    val user = auth.currentUser
    val currentEmail = user?.email?.trim().orEmpty()
    if (user == null || currentEmail.isEmpty()) {
        onResult(AccountSecurityResult.Failure("Sesi login tidak ditemukan. Silakan masuk kembali."))
        return
    }
    if (!hasEmailPasswordProvider(user.providerData.map { it.providerId })) {
        onResult(
            AccountSecurityResult.Failure(
                "Akun ini masuk menggunakan Google. Pengelolaan email dilakukan melalui akun Google Anda.",
            ),
        )
        return
    }

    val trimmedNewEmail = newEmail.trim()
    val validation = validateChangeEmailInput(
        currentEmail = currentEmail,
        newEmail = trimmedNewEmail,
        currentPassword = currentPassword,
    )
    if (!validation.isValid) {
        onResult(
            AccountSecurityResult.Failure(
                validation.newEmailError ?: validation.currentPasswordError ?: "Periksa kembali data Anda.",
            ),
        )
        return
    }

    val credential = EmailAuthProvider.getCredential(currentEmail, currentPassword)
    user.reauthenticate(credential)
        .addOnSuccessListener {
            user.verifyBeforeUpdateEmail(trimmedNewEmail)
                .addOnSuccessListener {
                    onResult(
                        AccountSecurityResult.Success(
                            title = "Email Terkirim",
                            message = "Tautan verifikasi telah dikirim ke $trimmedNewEmail. Silakan periksa kotak masuk atau folder spam email baru Anda untuk menyelesaikan penggantian email.",
                        ),
                    )
                }
                .addOnFailureListener { error ->
                    onResult(
                        AccountSecurityResult.Failure(
                            mapFirebaseException(error, AccountSecurityAction.CHANGE_EMAIL),
                        ),
                    )
                }
        }
        .addOnFailureListener { error ->
            onResult(
                AccountSecurityResult.Failure(
                    mapFirebaseException(error, AccountSecurityAction.REAUTHENTICATE),
                ),
            )
        }
}

fun requestAccountPasswordReset(
    email: String,
    auth: FirebaseAuth = FirebaseAuth.getInstance(),
    onResult: (AccountSecurityResult) -> Unit,
) {
    val trimmedEmail = email.trim()
    val emailError = validatePasswordResetEmail(trimmedEmail)
    if (emailError != null) {
        onResult(AccountSecurityResult.Failure(emailError))
        return
    }

    auth.sendPasswordResetEmail(trimmedEmail)
        .addOnCompleteListener { task ->
            val exception = task.exception
            val isNotDisabledMissingUser = exception is FirebaseAuthInvalidUserException &&
                exception.errorCode != "ERROR_USER_DISABLED"
            if (task.isSuccessful || isNotDisabledMissingUser) {
                onResult(
                    AccountSecurityResult.Success(
                        title = "Email Terkirim",
                        message = "Jika email terdaftar, tautan pemulihan kata sandi telah dikirim ke $trimmedEmail. Silakan periksa kotak masuk atau folder spam Anda.",
                    ),
                )
            } else {
                onResult(
                    AccountSecurityResult.Failure(
                        mapFirebaseException(exception, AccountSecurityAction.PASSWORD_RESET),
                    ),
                )
            }
        }
}
