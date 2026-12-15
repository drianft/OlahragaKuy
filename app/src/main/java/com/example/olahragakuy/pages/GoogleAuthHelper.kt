package com.example.olahragakuy.pages

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.olahragakuy.R
import com.example.olahragakuy.pages.profile.user.ensureUserProfile
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.auth
import com.example.olahragakuy.ui.i18n.common
import com.google.android.gms.tasks.Task
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.GoogleAuthProvider
import java.io.IOException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine

private const val TAG = "GoogleAuthHelper"

private val DEVELOPER_CONFIG_ERROR_MARKERS = listOf(
    "[28444]",
    "developer console",
    "developer_error",
    "misconfigured",
)

private val TECHNICAL_CANCELLATION_MARKERS = DEVELOPER_CONFIG_ERROR_MARKERS + listOf(
    "16:",
    "caller has been temporarily blocked",
    "reauth failed",
    "unable to get sync account",
    "cannot find a matching credential",
)

internal sealed interface GoogleSignInResult {
    data class Success(val role: String, val isNewUser: Boolean) : GoogleSignInResult
    data object Cancelled : GoogleSignInResult
    data class Error(val message: String) : GoogleSignInResult
}

internal fun generateHashedNonce(random: SecureRandom = SecureRandom()): String {
    val rawBytes = ByteArray(32)
    random.nextBytes(rawBytes)
    val digest = MessageDigest.getInstance("SHA-256").digest(rawBytes)
    return digest.joinToString(separator = "") { byte -> "%02x".format(byte) }
}

internal fun resolveGoogleWebClientId(context: Context): String? =
    runCatching {
        context.getString(R.string.default_web_client_id)
    }.getOrNull()
        ?.trim()
        ?.takeIf { it.isNotEmpty() }

internal fun isDeveloperConfigErrorMessage(errorMessage: String?): Boolean {
    val normalized = errorMessage?.trim()?.lowercase(Locale.ROOT).orEmpty()
    return normalized.isNotEmpty() &&
        DEVELOPER_CONFIG_ERROR_MARKERS.any { marker -> normalized.contains(marker) }
}

/**
 * Membedakan `GetCredentialCancellationException` yang merupakan pembatalan manual user
 * vs kegagalan konfigurasi/teknis Google Play Services (mis. `[28444]`, `DEVELOPER_ERROR`, `16:`).
 */
internal fun isTechnicalCancellationFailure(errorMessage: String?): Boolean {
    val normalized = errorMessage?.trim()?.lowercase(Locale.ROOT).orEmpty()
    return normalized.isNotEmpty() &&
        TECHNICAL_CANCELLATION_MARKERS.any { marker -> normalized.contains(marker) }
}

internal fun mapFirebaseGoogleAuthErrorCode(
    errorCode: String?,
    language: AppLanguage = AppLanguage.ID,
): String {
    val strings = AppStringsProvider.get(language)
    return when (errorCode?.trim()?.uppercase(Locale.ROOT)) {
        "ERROR_OPERATION_NOT_ALLOWED" -> strings.auth.googleErrorMissingConfig
        "ERROR_INVALID_CREDENTIAL" -> strings.auth.googleErrorInvalidToken
        "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" -> strings.auth.googleErrorEmailCollision
        "ERROR_USER_DISABLED" -> strings.auth.errorAccountDisabled
        "ERROR_TOO_MANY_REQUESTS" -> strings.auth.errorTooManyLoginAttempts
        "ERROR_NETWORK_REQUEST_FAILED" -> strings.common.networkError
        else -> strings.auth.googleAuthFailedGeneric
    }
}

internal fun mapGoogleAuthError(
    exception: Throwable?,
    language: AppLanguage = AppLanguage.ID,
): String {
    val strings = AppStringsProvider.get(language)
    return when (exception) {
        is NoCredentialException -> strings.auth.googleErrorNoCredential
        is GetCredentialInterruptedException -> strings.auth.googleErrorInterrupted
        is GetCredentialProviderConfigurationException,
        is GetCredentialUnsupportedException,
        -> strings.auth.googleErrorPickerFailed
        is GetCredentialCancellationException ->
            if (isDeveloperConfigErrorMessage(exception.errorMessage?.toString() ?: exception.message)) {
                strings.auth.googleErrorMissingConfig
            } else {
                strings.auth.googleErrorPickerFailed
            }
        is GetCredentialException ->
            if (isDeveloperConfigErrorMessage(exception.errorMessage?.toString() ?: exception.message)) {
                strings.auth.googleErrorMissingConfig
            } else {
                strings.auth.googleErrorPickerFailed
            }
        is GoogleIdTokenParsingException -> strings.auth.googleErrorInvalidToken
        is FirebaseAuthUserCollisionException -> strings.auth.googleErrorEmailCollision
        is FirebaseAuthException -> mapFirebaseGoogleAuthErrorCode(exception.errorCode, language)
        is FirebaseNetworkException,
        is IOException,
        -> strings.common.networkError
        is FirebaseTooManyRequestsException -> strings.auth.errorTooManyLoginAttempts
        else -> strings.auth.googleAuthFailedGeneric
    }
}

internal suspend fun signInWithGoogle(context: Context): GoogleSignInResult {
    val webClientId = resolveGoogleWebClientId(context)
    if (webClientId == null) {
        Log.w(TAG, "signInWithGoogle aborted: default_web_client_id resource is missing or blank")
        return GoogleSignInResult.Error(
            AppStringsProvider.get(context).auth.googleErrorMissingConfig,
        )
    }

    val activity = context.findActivity()
    if (activity == null) {
        Log.w(TAG, "signInWithGoogle aborted: unable to resolve Activity from ${context::class.java.name}")
        return GoogleSignInResult.Error(
            AppStringsProvider.get(context).auth.googleErrorPickerFailed,
        )
    }

    val credentialManager = CredentialManager.create(activity)
    val hashedNonce = generateHashedNonce()
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(
            GetSignInWithGoogleOption.Builder(serverClientId = webClientId)
                .setNonce(hashedNonce)
                .build(),
        )
        .build()

    val credentialResponse = try {
        credentialManager.getCredential(
            context = activity,
            request = primaryRequest,
        )
    } catch (e: GetCredentialCancellationException) {
        val errMsg = e.errorMessage?.toString() ?: e.message
        Log.w(TAG, "Primary GetSignInWithGoogleOption cancelled (type=${e.type}, message=$errMsg)", e)
        if (isTechnicalCancellationFailure(errMsg)) {
            return GoogleSignInResult.Error(
                mapGoogleAuthError(e, AppLanguageHolder.resolve(context)),
            )
        }
        return GoogleSignInResult.Cancelled
    } catch (e: CancellationException) {
        throw e
    } catch (primaryError: GetCredentialException) {
        val primaryMsg = primaryError.errorMessage?.toString() ?: primaryError.message
        Log.w(
            TAG,
            "Primary GetSignInWithGoogleOption failed (type=${primaryError.type}, message=$primaryMsg); retrying with GetGoogleIdOption",
            primaryError,
        )
        val fallbackRequest = GetCredentialRequest.Builder()
            .addCredentialOption(
                GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .setAutoSelectEnabled(false)
                    .setNonce(hashedNonce)
                    .build(),
            )
            .build()
        try {
            credentialManager.getCredential(
                context = activity,
                request = fallbackRequest,
            )
        } catch (e: GetCredentialCancellationException) {
            val errMsg = e.errorMessage?.toString() ?: e.message
            Log.w(TAG, "Fallback GetGoogleIdOption cancelled (type=${e.type}, message=$errMsg)", e)
            if (isTechnicalCancellationFailure(errMsg)) {
                return GoogleSignInResult.Error(
                    mapGoogleAuthError(e, AppLanguageHolder.resolve(context)),
                )
            }
            return GoogleSignInResult.Cancelled
        } catch (e: CancellationException) {
            throw e
        } catch (fallbackError: GetCredentialException) {
            val fallbackMsg = fallbackError.errorMessage?.toString() ?: fallbackError.message
            Log.w(
                TAG,
                "Fallback GetGoogleIdOption failed (type=${fallbackError.type}, message=$fallbackMsg)",
                fallbackError,
            )
            return GoogleSignInResult.Error(
                mapGoogleAuthError(fallbackError, AppLanguageHolder.resolve(context)),
            )
        } catch (fallbackError: Exception) {
            Log.w(
                TAG,
                "Fallback GetGoogleIdOption unexpected failure (${fallbackError::class.java.simpleName}: ${fallbackError.message})",
                fallbackError,
            )
            return GoogleSignInResult.Error(
                mapGoogleAuthError(fallbackError, AppLanguageHolder.resolve(context)),
            )
        }
    } catch (e: Exception) {
        Log.w(TAG, "Google Credential Manager unexpected failure (${e::class.java.simpleName}: ${e.message})", e)
        return GoogleSignInResult.Error(
            mapGoogleAuthError(e, AppLanguageHolder.resolve(context)),
        )
    }

    val idToken = try {
        val credential = credentialResponse.credential
        if ((credential is CustomCredential) &&
            (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)
        ) {
            GoogleIdTokenCredential.createFrom(credential.data).idToken
        } else {
            Log.w(TAG, "Unrecognized credential returned (type=${credential.type})")
            return GoogleSignInResult.Error(
                AppStringsProvider.get(context).auth.googleErrorUnrecognizedCredential,
            )
        }
    } catch (e: GoogleIdTokenParsingException) {
        Log.w(TAG, "Failed to parse Google ID token credential: ${e.message}", e)
        return GoogleSignInResult.Error(
            mapGoogleAuthError(e, AppLanguageHolder.resolve(context)),
        )
    }

    val auth = FirebaseAuth.getInstance()
    val authResult = try {
        val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(firebaseCredential).awaitTask()
    } catch (e: CancellationException) {
        throw e
    } catch (e: FirebaseAuthException) {
        Log.w(TAG, "Firebase Google signInWithCredential failed (code=${e.errorCode}, message=${e.message})", e)
        return GoogleSignInResult.Error(
            mapGoogleAuthError(e, AppLanguageHolder.resolve(context)),
        )
    } catch (e: Exception) {
        Log.w(TAG, "Firebase Google signInWithCredential failed (${e::class.java.simpleName}: ${e.message})", e)
        return GoogleSignInResult.Error(
            mapGoogleAuthError(e, AppLanguageHolder.resolve(context)),
        )
    }

    val user = authResult.user
        ?: return GoogleSignInResult.Error(
            AppStringsProvider.get(context).auth.googleAuthFailedGeneric,
        )
    val isNewUser = authResult.additionalUserInfo?.isNewUser == true

    return try {
        val preferredDisplayName = user.displayName
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: user.email?.substringBefore("@")?.trim()?.takeIf { it.isNotEmpty() }
        val role = ensureUserProfile(
            user = user,
            preferredUsername = null,
            preferredDisplayName = preferredDisplayName,
            strictPreferredUsername = false,
        ).awaitTask()
        if (auth.currentUser?.uid != user.uid) {
            GoogleSignInResult.Cancelled
        } else {
            GoogleSignInResult.Success(role = role, isNewUser = isNewUser)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "ensureUserProfile failed after Google sign-in (${e::class.java.simpleName}: ${e.message})", e)
        if (auth.currentUser?.uid == user.uid) {
            auth.signOut()
        }
        GoogleSignInResult.Error(
            AppStringsProvider.get(context).auth.googleErrorProfileSetupFailed,
        )
    }
}

internal suspend fun clearGoogleCredentialState(context: Context) {
    runCatching {
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
    }.onFailure { e ->
        Log.w(TAG, "Failed to clear Credential Manager state on logout", e)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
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
