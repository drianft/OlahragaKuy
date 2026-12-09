package com.example.olahragakuy.pages

import android.annotation.SuppressLint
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
import androidx.credentials.exceptions.NoCredentialException
import com.example.olahragakuy.pages.profile.user.ensureUserProfile
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.auth
import com.example.olahragakuy.ui.i18n.common
import com.google.android.gms.tasks.Task
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.GoogleAuthProvider
import java.security.MessageDigest
import java.security.SecureRandom
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine

private const val TAG = "GoogleAuthHelper"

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

@SuppressLint("DiscouragedApi")
internal fun resolveGoogleWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    if (resId == 0) return null
    return context.getString(resId).trim().takeIf { it.isNotEmpty() }
}

internal fun mapGoogleAuthError(
    exception: Throwable?,
    language: AppLanguage = AppLanguage.ID,
): String {
    val strings = AppStringsProvider.get(language)
    return when (exception) {
        is NoCredentialException -> strings.auth.googleErrorNoCredential
        is GetCredentialInterruptedException -> strings.auth.googleErrorInterrupted
        is GetCredentialException -> strings.auth.googleErrorPickerFailed
        is GoogleIdTokenParsingException -> strings.auth.googleErrorInvalidToken
        is FirebaseAuthInvalidUserException ->
            if (exception.errorCode == "ERROR_USER_DISABLED") {
                strings.auth.errorAccountDisabled
            } else {
                strings.auth.googleAuthFailedGeneric
            }
        is FirebaseAuthUserCollisionException -> strings.auth.googleErrorEmailCollision
        is FirebaseNetworkException -> strings.common.networkError
        is FirebaseTooManyRequestsException -> strings.auth.errorTooManyLoginAttempts
        else -> strings.auth.googleAuthFailedGeneric
    }
}

internal suspend fun signInWithGoogle(context: Context): GoogleSignInResult {
    val webClientId = resolveGoogleWebClientId(context)
        ?: return GoogleSignInResult.Error(
            AppStringsProvider.get(context).auth.googleErrorMissingConfig,
        )

    val credentialContext = context.findActivity() ?: context
    val credentialManager = CredentialManager.create(credentialContext)
    val googleOption = GetSignInWithGoogleOption.Builder(serverClientId = webClientId)
        .setNonce(generateHashedNonce())
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleOption)
        .build()

    val idToken = try {
        val response = credentialManager.getCredential(
            context = credentialContext,
            request = request,
        )
        val credential = response.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            GoogleIdTokenCredential.createFrom(credential.data).idToken
        } else {
            return GoogleSignInResult.Error(
                AppStringsProvider.get(context).auth.googleErrorUnrecognizedCredential,
            )
        }
    } catch (_: GetCredentialCancellationException) {
        return GoogleSignInResult.Cancelled
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "Google Credential Manager failed", e)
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
    } catch (e: Exception) {
        Log.w(TAG, "Firebase Google signInWithCredential failed", e)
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
        Log.w(TAG, "ensureUserProfile failed after Google sign-in", e)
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
