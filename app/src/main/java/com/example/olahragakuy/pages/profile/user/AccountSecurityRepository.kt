package com.example.olahragakuy.pages.profile.user

import android.content.Context
import android.util.Log
import androidx.core.content.edit
import com.example.olahragakuy.ui.i18n.AppStrings
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.accountSecurity
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine

private const val TAG = "AccountSecurityRepo"
private const val PREFS_NAME = "olahragakuy_account_security_prefs"
private const val KEY_PENDING_EMAIL_PREFIX = "pending_email_"

/**
 * Penyimpanan ringan lokal per-UID untuk melacak alamat email baru yang menunggu verifikasi
 * tautan `verifyBeforeUpdateEmail` tanpa menulis field `email` ke Firestore.
 */
object PendingEmailChangeStore {
    private fun keyFor(uid: String): String = "$KEY_PENDING_EMAIL_PREFIX${uid.trim()}"

    fun getPendingEmail(context: Context, uid: String): String? {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return null
        return runCatching {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(keyFor(cleanUid), null)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
        }.getOrNull()
    }

    fun savePendingEmail(context: Context, uid: String, email: String) {
        val cleanUid = uid.trim()
        val cleanEmail = email.trim()
        if (cleanUid.isEmpty() || cleanEmail.isEmpty()) return
        runCatching {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit {
                    putString(keyFor(cleanUid), cleanEmail)
                }
        }
    }

    fun clearPendingEmail(context: Context, uid: String) {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return
        runCatching {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit {
                    remove(keyFor(cleanUid))
                }
        }
    }
}

/**
 * Ringkasan status keamanan akun yang dibaca langsung dari [FirebaseAuth] dan [PendingEmailChangeStore].
 */
data class AccountSecuritySnapshot(
    val uid: String = "",
    val currentEmail: String = "",
    val pendingNewEmail: String? = null,
    val signInMethod: AccountSignInMethod = AccountSignInMethod.UNKNOWN,
) {
    val canUsePasswordReauth: Boolean
        get() = signInMethod.canUsePasswordReauth

    val isGoogleOnly: Boolean
        get() = signInMethod.isGoogleOnly
}

/**
 * Membaca snapshot keamanan akun aktif dari [FirebaseAuth.getCurrentUser] + [PendingEmailChangeStore].
 * Otomatis membersihkan status pending jika email Firebase Auth sudah cocok dengan email pending.
 */
fun readCurrentAccountSecuritySnapshot(
    context: Context,
    auth: FirebaseAuth = FirebaseAuth.getInstance(),
): AccountSecuritySnapshot {
    val user = runCatching { auth.currentUser }.getOrNull() ?: return AccountSecuritySnapshot()
    val uid = user.uid.trim()
    val currentEmail = user.email?.trim().orEmpty()
    val providerIds = runCatching {
        user.providerData.mapNotNull { it?.providerId }
    }.getOrDefault(emptyList())
    val signInMethod = resolveAccountSignInMethod(providerIds)

    val storedPending = PendingEmailChangeStore.getPendingEmail(context, uid)
    val effectivePending = when (evaluatePendingEmailSync(currentEmail, storedPending)) {
        EmailSyncEvaluation.VERIFIED_MATCH -> {
            PendingEmailChangeStore.clearPendingEmail(context, uid)
            null
        }
        EmailSyncEvaluation.STILL_PENDING -> storedPending
        EmailSyncEvaluation.NO_PENDING -> null
    }

    return AccountSecuritySnapshot(
        uid = uid,
        currentEmail = currentEmail,
        pendingNewEmail = effectivePending,
        signInMethod = signInMethod,
    )
}

sealed interface ChangeEmailResult {
    data class Success(val sentToEmail: String) : ChangeEmailResult
    data class ValidationError(val validation: ChangeEmailValidationResult) : ChangeEmailResult
    data class AuthError(
        val message: String,
        val requiresReLogin: Boolean = false,
        val isCurrentPasswordError: Boolean = false,
        val isNewEmailError: Boolean = false,
    ) : ChangeEmailResult
}

sealed interface ChangePasswordResult {
    data object Success : ChangePasswordResult
    data class ValidationError(val validation: ChangePasswordValidationResult) : ChangePasswordResult
    data class AuthError(
        val message: String,
        val requiresReLogin: Boolean = false,
        val isCurrentPasswordError: Boolean = false,
        val isNewPasswordError: Boolean = false,
    ) : ChangePasswordResult
}

sealed interface EmailSyncResult {
    data class Synced(val activeEmail: String) : EmailSyncResult
    data class Verified(val activeEmail: String, val message: String) : EmailSyncResult
    data class StillPending(
        val activeEmail: String,
        val pendingEmail: String,
        val message: String,
    ) : EmailSyncResult

    data class SessionExpiredReLoginRequired(
        val prefilledEmail: String,
        val message: String,
    ) : EmailSyncResult

    data class Error(val message: String) : EmailSyncResult
}

/**
 * Memetakan [Throwable] Firebase Auth ke pesan error terlokalisasi (ID ↔ EN).
 */
fun mapAccountSecurityThrowable(
    exception: Throwable?,
    action: AccountSecurityAction,
    strings: AppStrings,
): String {
    val errorCode = extractFirebaseAuthErrorCode(exception)
    val isNetwork = exception is FirebaseNetworkException
    val isInvalidUser = exception is FirebaseAuthInvalidUserException
    return mapAccountSecurityAuthError(
        errorCode = errorCode,
        isNetworkError = isNetwork,
        isInvalidUserOrToken = isSessionRevokedAuthError(errorCode, isInvalidUser),
        action = action,
        strings = strings,
    )
}

/**
 * Menjalankan alur penuh Ganti Email:
 * validasi provider → validasi input → `reauthenticate` → `verifyBeforeUpdateEmail` → simpan pending lokal.
 */
suspend fun submitChangeEmail(
    context: Context,
    newEmail: String,
    currentPassword: String,
    auth: FirebaseAuth = FirebaseAuth.getInstance(),
): ChangeEmailResult {
    val strings = AppStringsProvider.get(context)
    val user = runCatching { auth.currentUser }.getOrNull()
        ?: return ChangeEmailResult.AuthError(
            message = strings.accountSecurity.errorSessionExpiredReLogin,
            requiresReLogin = true,
        )

    val signInMethod = resolveAccountSignInMethod(
        runCatching { user.providerData.mapNotNull { it?.providerId } }.getOrDefault(emptyList()),
    )
    if (!signInMethod.canUsePasswordReauth) {
        return ChangeEmailResult.AuthError(
            message = strings.accountSecurity.googleEmailManagedDescription,
        )
    }

    val currentEmail = user.email?.trim().orEmpty()
    if (currentEmail.isEmpty()) {
        return ChangeEmailResult.AuthError(
            message = strings.accountSecurity.errorChangeEmailFailedGeneric,
        )
    }

    val validation = validateChangeEmailInput(
        currentEmail = currentEmail,
        newEmail = newEmail,
        currentPassword = currentPassword,
        strings = strings,
    )
    if (!validation.isValid) {
        return ChangeEmailResult.ValidationError(validation)
    }

    return try {
        val credential = EmailAuthProvider.getCredential(currentEmail, currentPassword)
        user.reauthenticate(credential).awaitSecurityTask()
        user.verifyBeforeUpdateEmail(validation.normalizedNewEmail).awaitSecurityTask()
        PendingEmailChangeStore.savePendingEmail(context, user.uid, validation.normalizedNewEmail)
        ChangeEmailResult.Success(sentToEmail = validation.normalizedNewEmail)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "submitChangeEmail failed", e)
        val callbackStrings = AppStringsProvider.get(context)
        val errorCode = extractFirebaseAuthErrorCode(e)
        val normalizedCode = errorCode?.uppercase(Locale.ROOT).orEmpty()
        val isRevoked = isSessionRevokedAuthError(errorCode, e is FirebaseAuthInvalidUserException)
        ChangeEmailResult.AuthError(
            message = mapAccountSecurityThrowable(e, AccountSecurityAction.CHANGE_EMAIL, callbackStrings),
            requiresReLogin = isRevoked || normalizedCode == "ERROR_REQUIRES_RECENT_LOGIN",
            isCurrentPasswordError = normalizedCode in CURRENT_PASSWORD_ERROR_CODES,
            isNewEmailError = normalizedCode in NEW_EMAIL_ERROR_CODES,
        )
    }
}

/**
 * Menjalankan alur penuh Ganti Kata Sandi:
 * validasi provider → validasi input → `reauthenticate` → `updatePassword`.
 */
suspend fun submitChangePassword(
    context: Context,
    currentPassword: String,
    newPassword: String,
    confirmNewPassword: String,
    auth: FirebaseAuth = FirebaseAuth.getInstance(),
): ChangePasswordResult {
    val strings = AppStringsProvider.get(context)
    val user = runCatching { auth.currentUser }.getOrNull()
        ?: return ChangePasswordResult.AuthError(
            message = strings.accountSecurity.errorSessionExpiredReLogin,
            requiresReLogin = true,
        )

    val signInMethod = resolveAccountSignInMethod(
        runCatching { user.providerData.mapNotNull { it?.providerId } }.getOrDefault(emptyList()),
    )
    if (!signInMethod.canUsePasswordReauth) {
        return ChangePasswordResult.AuthError(
            message = strings.accountSecurity.googlePasswordManagedDescription,
        )
    }

    val currentEmail = user.email?.trim().orEmpty()
    if (currentEmail.isEmpty()) {
        return ChangePasswordResult.AuthError(
            message = strings.accountSecurity.errorChangePasswordFailedGeneric,
        )
    }

    val validation = validateChangePasswordInput(
        currentPassword = currentPassword,
        newPassword = newPassword,
        confirmNewPassword = confirmNewPassword,
        strings = strings,
    )
    if (!validation.isValid) {
        return ChangePasswordResult.ValidationError(validation)
    }

    return try {
        val credential = EmailAuthProvider.getCredential(currentEmail, currentPassword)
        user.reauthenticate(credential).awaitSecurityTask()
        user.updatePassword(newPassword).awaitSecurityTask()
        ChangePasswordResult.Success
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "submitChangePassword failed", e)
        val callbackStrings = AppStringsProvider.get(context)
        val errorCode = extractFirebaseAuthErrorCode(e)
        val normalizedCode = errorCode?.uppercase(Locale.ROOT).orEmpty()
        val isRevoked = isSessionRevokedAuthError(errorCode, e is FirebaseAuthInvalidUserException)
        ChangePasswordResult.AuthError(
            message = mapAccountSecurityThrowable(e, AccountSecurityAction.CHANGE_PASSWORD, callbackStrings),
            requiresReLogin = isRevoked || normalizedCode == "ERROR_REQUIRES_RECENT_LOGIN",
            isCurrentPasswordError = normalizedCode in CURRENT_PASSWORD_ERROR_CODES,
            isNewPasswordError = normalizedCode == "ERROR_WEAK_PASSWORD",
        )
    }
}

/**
 * Memuat ulang profil `FirebaseAuth.currentUser` dan mengevaluasi status verifikasi email pending.
 * Tidak menulis field `email` ke Firestore demi privasi akun.
 */
suspend fun reloadAndSyncAccountEmail(
    context: Context,
    auth: FirebaseAuth = FirebaseAuth.getInstance(),
    signOutOnSessionRevoked: Boolean = true,
): EmailSyncResult {
    val strings = AppStringsProvider.get(context)
    val user = runCatching { auth.currentUser }.getOrNull()
        ?: return EmailSyncResult.SessionExpiredReLoginRequired(
            prefilledEmail = "",
            message = strings.accountSecurity.errorSessionExpiredReLogin,
        )

    val uid = user.uid.trim()
    val lastKnownEmail = user.email?.trim().orEmpty()
    val pendingBefore = PendingEmailChangeStore.getPendingEmail(context, uid)

    return try {
        user.reload().awaitSecurityTask()
        val callbackStrings = AppStringsProvider.get(context)
        val activeEmail = auth.currentUser?.email?.trim().orEmpty()
            .ifEmpty { user.email?.trim().orEmpty() }

        when (evaluatePendingEmailSync(activeEmail, pendingBefore)) {
            EmailSyncEvaluation.VERIFIED_MATCH -> {
                PendingEmailChangeStore.clearPendingEmail(context, uid)
                EmailSyncResult.Verified(
                    activeEmail = activeEmail,
                    message = callbackStrings.accountSecurity.emailSyncVerifiedMessage(activeEmail),
                )
            }

            EmailSyncEvaluation.STILL_PENDING -> {
                EmailSyncResult.StillPending(
                    activeEmail = activeEmail,
                    pendingEmail = pendingBefore.orEmpty(),
                    message = callbackStrings.accountSecurity.emailSyncStillPendingMessage,
                )
            }

            EmailSyncEvaluation.NO_PENDING -> {
                EmailSyncResult.Synced(activeEmail = activeEmail)
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "reloadAndSyncAccountEmail failed", e)
        val callbackStrings = AppStringsProvider.get(context)
        val errorCode = extractFirebaseAuthErrorCode(e)
        if (isSessionRevokedAuthError(errorCode, e is FirebaseAuthInvalidUserException)) {
            PendingEmailChangeStore.clearPendingEmail(context, uid)
            if (signOutOnSessionRevoked) {
                runCatching { auth.signOut() }
            }
            EmailSyncResult.SessionExpiredReLoginRequired(
                prefilledEmail = pendingBefore?.takeIf { it.isNotBlank() } ?: lastKnownEmail,
                message = callbackStrings.accountSecurity.errorSessionExpiredReLogin,
            )
        } else {
            EmailSyncResult.Error(
                message = mapAccountSecurityThrowable(e, AccountSecurityAction.RELOAD_EMAIL, callbackStrings),
            )
        }
    }
}

private fun extractFirebaseAuthErrorCode(exception: Throwable?): String? = when (exception) {
    is FirebaseTooManyRequestsException -> "ERROR_TOO_MANY_REQUESTS"
    is FirebaseAuthException -> exception.errorCode
    else -> null
}

private suspend fun <T> Task<T>.awaitSecurityTask(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result ->
        if (cont.isActive) cont.resume(result)
    }
    addOnFailureListener { exception ->
        if (cont.isActive) cont.resumeWithException(exception)
    }
    addOnCanceledListener {
        cont.cancel()
    }
}

private val CURRENT_PASSWORD_ERROR_CODES = setOf(
    "ERROR_WRONG_PASSWORD",
    "ERROR_INVALID_CREDENTIAL",
    "ERROR_INVALID_LOGIN_CREDENTIALS",
)

private val NEW_EMAIL_ERROR_CODES = setOf(
    "ERROR_EMAIL_ALREADY_IN_USE",
    "ERROR_INVALID_EMAIL",
)
