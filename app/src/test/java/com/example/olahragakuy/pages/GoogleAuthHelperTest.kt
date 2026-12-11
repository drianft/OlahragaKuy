package com.example.olahragakuy.pages

import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnknownException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.auth
import com.example.olahragakuy.ui.i18n.common
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GoogleAuthHelperTest {
    @Test
    fun generateHashedNonce_returns64CharLowercaseHexAndIsUnique() {
        val first = generateHashedNonce()
        val second = generateHashedNonce()

        assertEquals(64, first.length)
        assertEquals(64, second.length)
        assertTrue(first.matches(Regex("^[0-9a-f]{64}$")))
        assertNotEquals(first, second)
    }

    @Test
    fun isTechnicalCancellationFailure_distinguishesManualCancelFromTechnicalErrors() {
        // Pembatalan manual user -> false
        assertFalse(isTechnicalCancellationFailure(null))
        assertFalse(isTechnicalCancellationFailure(""))
        assertFalse(isTechnicalCancellationFailure("   "))
        assertFalse(isTechnicalCancellationFailure("activity is cancelled by the user"))
        assertFalse(isTechnicalCancellationFailure("User canceled the request"))

        // Kegagalan teknis Play Services / konfigurasi -> true
        assertTrue(isTechnicalCancellationFailure("[28444] Developer console is not set up correctly"))
        assertTrue(isTechnicalCancellationFailure("16: Caller has been temporarily blocked"))
        assertTrue(isTechnicalCancellationFailure("DEVELOPER_ERROR"))
        assertTrue(isTechnicalCancellationFailure("16: Cannot find a matching credential"))
    }

    @Test
    fun mapGoogleAuthError_mapsCredentialExceptionsToIndonesianMessages() {
        val idStrings = AppStringsProvider.get(AppLanguage.ID)

        assertEquals(idStrings.auth.googleErrorNoCredential, mapGoogleAuthError(NoCredentialException("No credential")))
        assertEquals(
            idStrings.auth.googleErrorInterrupted,
            mapGoogleAuthError(GetCredentialInterruptedException("Interrupted")),
        )
        assertEquals(
            idStrings.auth.googleErrorPickerFailed,
            mapGoogleAuthError(GetCredentialUnknownException("Unknown")),
        )
        assertEquals(
            idStrings.auth.googleErrorPickerFailed,
            mapGoogleAuthError(GetCredentialProviderConfigurationException("No provider")),
        )
        assertEquals(
            idStrings.auth.googleErrorPickerFailed,
            mapGoogleAuthError(GetCredentialUnsupportedException("Unsupported")),
        )
        assertEquals(
            idStrings.auth.googleErrorMissingConfig,
            mapGoogleAuthError(
                GetCredentialCancellationException("[28444] Developer console is not set up correctly"),
            ),
        )
        assertEquals(
            idStrings.auth.googleErrorPickerFailed,
            mapGoogleAuthError(
                GetCredentialCancellationException("16: Caller has been temporarily blocked"),
            ),
        )
        assertEquals(
            idStrings.common.networkError,
            mapGoogleAuthError(IOException("Offline")),
        )
        assertEquals(idStrings.auth.googleAuthFailedGeneric, mapGoogleAuthError(IllegalStateException("Boom")))
    }

    @Test
    fun mapGoogleAuthError_mapsCredentialExceptionsToEnglishMessages() {
        val enStrings = AppStringsProvider.get(AppLanguage.EN)

        assertEquals(
            enStrings.auth.googleErrorNoCredential,
            mapGoogleAuthError(NoCredentialException("No credential"), AppLanguage.EN),
        )
        assertEquals(
            enStrings.auth.googleErrorInterrupted,
            mapGoogleAuthError(GetCredentialInterruptedException("Interrupted"), AppLanguage.EN),
        )
        assertEquals(
            enStrings.auth.googleErrorPickerFailed,
            mapGoogleAuthError(GetCredentialUnknownException("Unknown"), AppLanguage.EN),
        )
        assertEquals(
            enStrings.auth.googleErrorPickerFailed,
            mapGoogleAuthError(GetCredentialProviderConfigurationException("No provider"), AppLanguage.EN),
        )
        assertEquals(
            enStrings.auth.googleErrorPickerFailed,
            mapGoogleAuthError(GetCredentialUnsupportedException("Unsupported"), AppLanguage.EN),
        )
        assertEquals(
            enStrings.auth.googleErrorMissingConfig,
            mapGoogleAuthError(
                GetCredentialCancellationException("[28444] Developer console is not set up correctly"),
                AppLanguage.EN,
            ),
        )
        assertEquals(
            enStrings.common.networkError,
            mapGoogleAuthError(IOException("Offline"), AppLanguage.EN),
        )
        assertEquals(
            enStrings.auth.googleAuthFailedGeneric,
            mapGoogleAuthError(IllegalStateException("Boom"), AppLanguage.EN),
        )
        assertEquals(enStrings.auth.googleAuthFailedGeneric, mapGoogleAuthError(null, AppLanguage.EN))

        assertNotEquals(
            mapGoogleAuthError(NoCredentialException("No credential"), AppLanguage.ID),
            mapGoogleAuthError(NoCredentialException("No credential"), AppLanguage.EN),
        )
        assertNotEquals(
            mapGoogleAuthError(GetCredentialProviderConfigurationException("No provider"), AppLanguage.ID),
            mapGoogleAuthError(GetCredentialProviderConfigurationException("No provider"), AppLanguage.EN),
        )
    }

    @Test
    fun mapFirebaseGoogleAuthErrorCode_mapsAllSupportedCodesInIdAndEn() {
        val idStrings = AppStringsProvider.get(AppLanguage.ID)
        val enStrings = AppStringsProvider.get(AppLanguage.EN)

        assertEquals(
            idStrings.auth.googleErrorMissingConfig,
            mapFirebaseGoogleAuthErrorCode("ERROR_OPERATION_NOT_ALLOWED", AppLanguage.ID),
        )
        assertEquals(
            enStrings.auth.googleErrorMissingConfig,
            mapFirebaseGoogleAuthErrorCode("ERROR_OPERATION_NOT_ALLOWED", AppLanguage.EN),
        )

        assertEquals(
            idStrings.auth.googleErrorInvalidToken,
            mapFirebaseGoogleAuthErrorCode("ERROR_INVALID_CREDENTIAL", AppLanguage.ID),
        )
        assertEquals(
            enStrings.auth.googleErrorInvalidToken,
            mapFirebaseGoogleAuthErrorCode("ERROR_INVALID_CREDENTIAL", AppLanguage.EN),
        )

        assertEquals(
            idStrings.auth.googleErrorEmailCollision,
            mapFirebaseGoogleAuthErrorCode("ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL", AppLanguage.ID),
        )
        assertEquals(
            enStrings.auth.googleErrorEmailCollision,
            mapFirebaseGoogleAuthErrorCode("ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL", AppLanguage.EN),
        )

        assertEquals(
            idStrings.auth.errorAccountDisabled,
            mapFirebaseGoogleAuthErrorCode("ERROR_USER_DISABLED", AppLanguage.ID),
        )
        assertEquals(
            enStrings.auth.errorAccountDisabled,
            mapFirebaseGoogleAuthErrorCode("ERROR_USER_DISABLED", AppLanguage.EN),
        )

        assertEquals(
            idStrings.auth.errorTooManyLoginAttempts,
            mapFirebaseGoogleAuthErrorCode("ERROR_TOO_MANY_REQUESTS", AppLanguage.ID),
        )
        assertEquals(
            enStrings.auth.errorTooManyLoginAttempts,
            mapFirebaseGoogleAuthErrorCode("ERROR_TOO_MANY_REQUESTS", AppLanguage.EN),
        )

        assertEquals(
            idStrings.common.networkError,
            mapFirebaseGoogleAuthErrorCode("ERROR_NETWORK_REQUEST_FAILED", AppLanguage.ID),
        )
        assertEquals(
            enStrings.common.networkError,
            mapFirebaseGoogleAuthErrorCode("ERROR_NETWORK_REQUEST_FAILED", AppLanguage.EN),
        )

        assertEquals(
            idStrings.auth.googleAuthFailedGeneric,
            mapFirebaseGoogleAuthErrorCode("UNKNOWN_CODE", AppLanguage.ID),
        )
        assertEquals(
            enStrings.auth.googleAuthFailedGeneric,
            mapFirebaseGoogleAuthErrorCode(null, AppLanguage.EN),
        )
    }
}
