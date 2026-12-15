package com.example.olahragakuy.pages.profile.user

import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.accountSecurity
import com.example.olahragakuy.ui.i18n.auth
import com.example.olahragakuy.ui.i18n.common
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pengujian unit JUnit 4 (murni JVM) untuk seluruh logika murni Keamanan Akun (Fase 3.5):
 * deteksi provider Google vs Password, validasi Ganti Email & Ganti Kata Sandi,
 * evaluasi sinkronisasi email pending, dan pemetaan error Firebase Auth (ID ↔ EN).
 */
class AccountSecurityLogicTest {

    private val idStrings = AppStringsProvider.get(AppLanguage.ID)
    private val enStrings = AppStringsProvider.get(AppLanguage.EN)

    // =========================================================================
    // 1. Deteksi Metode Login / Provider (Google vs Password)
    // =========================================================================

    @Test
    fun resolveAccountSignInMethod_detectsPasswordGoogleCombinedAndUnknown() {
        val emailPass = resolveAccountSignInMethod(listOf("firebase", "password"))
        assertEquals(AccountSignInMethod.EMAIL_PASSWORD, emailPass)
        assertTrue(emailPass.canUsePasswordReauth)
        assertFalse(emailPass.isGoogleOnly)

        val googleOnly = resolveAccountSignInMethod(listOf("firebase", "google.com"))
        assertEquals(AccountSignInMethod.GOOGLE_ONLY, googleOnly)
        assertFalse(googleOnly.canUsePasswordReauth)
        assertTrue(googleOnly.isGoogleOnly)

        val combined = resolveAccountSignInMethod(listOf("firebase", "GOOGLE.COM", "  Password "))
        assertEquals(AccountSignInMethod.GOOGLE_AND_PASSWORD, combined)
        assertTrue(combined.canUsePasswordReauth)
        assertFalse(combined.isGoogleOnly)

        val unknownFromEmpty = resolveAccountSignInMethod(emptyList())
        assertEquals(AccountSignInMethod.UNKNOWN, unknownFromEmpty)
        assertFalse(unknownFromEmpty.canUsePasswordReauth)
        assertFalse(unknownFromEmpty.isGoogleOnly)

        val unknownFromFirebaseOnly = resolveAccountSignInMethod(listOf("firebase", "   "))
        assertEquals(AccountSignInMethod.UNKNOWN, unknownFromFirebaseOnly)
        assertFalse(unknownFromFirebaseOnly.canUsePasswordReauth)
    }

    @Test
    fun signInMethodLabel_returnsLocalizedLabelsForIdAndEn() {
        assertEquals(
            idStrings.accountSecurity.signInMethodEmailPassword,
            signInMethodLabel(AccountSignInMethod.EMAIL_PASSWORD, idStrings),
        )
        assertEquals(
            enStrings.accountSecurity.signInMethodEmailPassword,
            signInMethodLabel(AccountSignInMethod.EMAIL_PASSWORD, enStrings),
        )
        assertEquals(
            idStrings.accountSecurity.signInMethodGoogle,
            signInMethodLabel(AccountSignInMethod.GOOGLE_ONLY, idStrings),
        )
        assertEquals(
            enStrings.accountSecurity.signInMethodGoogle,
            signInMethodLabel(AccountSignInMethod.GOOGLE_ONLY, enStrings),
        )
        assertEquals(
            idStrings.accountSecurity.signInMethodGoogleAndPassword,
            signInMethodLabel(AccountSignInMethod.GOOGLE_AND_PASSWORD, idStrings),
        )
        assertEquals(
            enStrings.accountSecurity.signInMethodGoogleAndPassword,
            signInMethodLabel(AccountSignInMethod.GOOGLE_AND_PASSWORD, enStrings),
        )
        assertEquals("", signInMethodLabel(AccountSignInMethod.UNKNOWN, idStrings))
        assertEquals("", signInMethodLabel(AccountSignInMethod.UNKNOWN, enStrings))
    }

    // =========================================================================
    // 2. Validasi Ganti Email
    // =========================================================================

    @Test
    fun isValidAccountEmailFormat_validatesCommonAndEdgeCases() {
        assertTrue(isValidAccountEmailFormat("budi@olahragakuy.id"))
        assertTrue(isValidAccountEmailFormat("  budi.siregar+fit@sub.example.co.id  "))
        assertFalse(isValidAccountEmailFormat(""))
        assertFalse(isValidAccountEmailFormat("   "))
        assertFalse(isValidAccountEmailFormat("tanpa-at.com"))
        assertFalse(isValidAccountEmailFormat("dua@@example.com"))
        assertFalse(isValidAccountEmailFormat(".awal@example.com"))
        assertFalse(isValidAccountEmailFormat("akhir.@example.com"))
        assertFalse(isValidAccountEmailFormat("titik..ganda@example.com"))
        assertFalse(isValidAccountEmailFormat("spasi nama@example.com"))
        assertFalse(isValidAccountEmailFormat("budi@localhost"))
        assertFalse(isValidAccountEmailFormat("budi@domain.1"))
    }

    @Test
    fun validateChangeEmailInput_checksEmptyInvalidSameAndPasswordInIdAndEn() {
        // Kosong keduanya
        val emptyId = validateChangeEmailInput("lama@example.com", "   ", "", idStrings)
        assertFalse(emptyId.isValid)
        assertEquals(idStrings.auth.errorEmailEmpty, emptyId.newEmailError)
        assertEquals(idStrings.accountSecurity.errorCurrentPasswordEmpty, emptyId.currentPasswordError)

        val emptyEn = validateChangeEmailInput("old@example.com", "", "", enStrings)
        assertFalse(emptyEn.isValid)
        assertEquals(enStrings.auth.errorEmailEmpty, emptyEn.newEmailError)
        assertEquals(enStrings.accountSecurity.errorCurrentPasswordEmpty, emptyEn.currentPasswordError)

        // Format tidak valid
        val invalidId = validateChangeEmailInput("lama@example.com", "bukan-email", "Rahasia1", idStrings)
        assertFalse(invalidId.isValid)
        assertEquals(idStrings.auth.errorEmailInvalid, invalidId.newEmailError)
        assertNull(invalidId.currentPasswordError)

        // Sama dengan email aktif (beda kapitalisasi & spasi)
        val sameId = validateChangeEmailInput(
            currentEmail = "Budi@Example.com",
            newEmail = "  budi@example.com  ",
            currentPassword = "Rahasia1",
            strings = idStrings,
        )
        assertFalse(sameId.isValid)
        assertEquals(idStrings.accountSecurity.errorNewEmailSameAsCurrent, sameId.newEmailError)
        assertNull(sameId.currentPasswordError)

        val sameEn = validateChangeEmailInput(
            currentEmail = "budi@example.com",
            newEmail = "BUDI@EXAMPLE.COM",
            currentPassword = "Secret12",
            strings = enStrings,
        )
        assertEquals(enStrings.accountSecurity.errorNewEmailSameAsCurrent, sameEn.newEmailError)

        // Valid
        val valid = validateChangeEmailInput(
            currentEmail = "lama@example.com",
            newEmail = "  baru@example.com  ",
            currentPassword = "Password1",
            strings = idStrings,
        )
        assertTrue(valid.isValid)
        assertEquals("baru@example.com", valid.normalizedNewEmail)
        assertNull(valid.newEmailError)
        assertNull(valid.currentPasswordError)
    }

    // =========================================================================
    // 3. Validasi Ganti Kata Sandi (Konsisten dengan RegisterScreen)
    // =========================================================================

    @Test
    fun validateChangePasswordInput_enforcesAllRulesInIdAndEn() {
        // Semua kosong
        val allEmptyId = validateChangePasswordInput("", "", "", idStrings)
        assertFalse(allEmptyId.isValid)
        assertEquals(idStrings.accountSecurity.errorCurrentPasswordEmpty, allEmptyId.currentPasswordError)
        assertEquals(idStrings.auth.errorPasswordEmpty, allEmptyId.newPasswordError)
        assertEquals(idStrings.auth.errorConfirmPasswordEmpty, allEmptyId.confirmPasswordError)

        // Kurang dari 8 karakter
        val tooShort = validateChangePasswordInput("Lama1234", "Baru123", "Baru123", idStrings)
        assertFalse(tooShort.isValid)
        assertNull(tooShort.currentPasswordError)
        assertEquals(idStrings.auth.errorPasswordRequirements, tooShort.newPasswordError)
        assertNull(tooShort.confirmPasswordError)

        // Tanpa angka
        val noDigit = validateChangePasswordInput("Lama1234", "abcdefgh", "abcdefgh", enStrings)
        assertFalse(noDigit.isValid)
        assertEquals(enStrings.auth.errorPasswordRequirements, noDigit.newPasswordError)

        // Tanpa huruf
        val noLetter = validateChangePasswordInput("Lama1234", "12345678", "12345678", enStrings)
        assertFalse(noLetter.isValid)
        assertEquals(enStrings.auth.errorPasswordRequirements, noLetter.newPasswordError)

        // Sama dengan kata sandi saat ini
        val sameAsCurrentId = validateChangePasswordInput("Sandi123", "Sandi123", "Sandi123", idStrings)
        assertFalse(sameAsCurrentId.isValid)
        assertEquals(idStrings.accountSecurity.errorNewPasswordSameAsCurrent, sameAsCurrentId.newPasswordError)

        val sameAsCurrentEn = validateChangePasswordInput("Secret12", "Secret12", "Secret12", enStrings)
        assertEquals(enStrings.accountSecurity.errorNewPasswordSameAsCurrent, sameAsCurrentEn.newPasswordError)

        // Konfirmasi tidak cocok
        val mismatch = validateChangePasswordInput("Lama1234", "Baru1234", "Beda1234", idStrings)
        assertFalse(mismatch.isValid)
        assertNull(mismatch.newPasswordError)
        assertEquals(idStrings.auth.errorPasswordsMismatch, mismatch.confirmPasswordError)

        // Valid
        val valid = validateChangePasswordInput("Lama1234", "Baru5678", "Baru5678", enStrings)
        assertTrue(valid.isValid)
        assertNull(valid.currentPasswordError)
        assertNull(valid.newPasswordError)
        assertNull(valid.confirmPasswordError)
    }

    // =========================================================================
    // 4. Evaluasi Sinkronisasi Email Pasca-Verifikasi
    // =========================================================================

    @Test
    fun evaluatePendingEmailSync_handlesNoPendingStillPendingAndVerifiedMatch() {
        assertEquals(
            EmailSyncEvaluation.NO_PENDING,
            evaluatePendingEmailSync("lama@example.com", null),
        )
        assertEquals(
            EmailSyncEvaluation.NO_PENDING,
            evaluatePendingEmailSync("lama@example.com", "   "),
        )
        assertEquals(
            EmailSyncEvaluation.STILL_PENDING,
            evaluatePendingEmailSync("lama@example.com", "baru@example.com"),
        )
        assertEquals(
            EmailSyncEvaluation.STILL_PENDING,
            evaluatePendingEmailSync(null, "baru@example.com"),
        )
        assertEquals(
            EmailSyncEvaluation.VERIFIED_MATCH,
            evaluatePendingEmailSync("  Baru@Example.com ", "baru@example.com"),
        )
    }

    // =========================================================================
    // 5. Pemetaan Error Firebase Auth & Deteksi Sesi Dicabut (ID ↔ EN)
    // =========================================================================

    @Test
    fun isSessionRevokedAuthError_detectsRevokedCodesAndInvalidUserException() {
        assertTrue(isSessionRevokedAuthError("ERROR_USER_TOKEN_EXPIRED", false))
        assertTrue(isSessionRevokedAuthError("error_invalid_user_token", false))
        assertTrue(isSessionRevokedAuthError("ERROR_USER_NOT_FOUND", false))
        assertTrue(isSessionRevokedAuthError("ERROR_USER_DISABLED", false))
        assertTrue(isSessionRevokedAuthError(null, true))

        assertFalse(isSessionRevokedAuthError("ERROR_WRONG_PASSWORD", false))
        assertFalse(isSessionRevokedAuthError("ERROR_REQUIRES_RECENT_LOGIN", false))
        assertFalse(isSessionRevokedAuthError(null, false))
    }

    @Test
    fun mapAccountSecurityAuthError_mapsAllKnownCodesNetworkAndFallbacksInIdAndEn() {
        listOf(idStrings, enStrings).forEach { s ->
            // Network error selalu diprioritaskan
            assertEquals(
                s.common.networkError,
                mapAccountSecurityAuthError(
                    errorCode = "ERROR_WRONG_PASSWORD",
                    isNetworkError = true,
                    isInvalidUserOrToken = false,
                    action = AccountSecurityAction.CHANGE_EMAIL,
                    strings = s,
                ),
            )

            // Kredensial / sandi saat ini salah
            assertEquals(
                s.accountSecurity.errorCurrentPasswordWrong,
                mapAccountSecurityAuthError("ERROR_WRONG_PASSWORD", false, false, AccountSecurityAction.CHANGE_EMAIL, s),
            )
            assertEquals(
                s.accountSecurity.errorCurrentPasswordWrong,
                mapAccountSecurityAuthError("ERROR_INVALID_CREDENTIAL", false, false, AccountSecurityAction.CHANGE_PASSWORD, s),
            )
            assertEquals(
                s.accountSecurity.errorCurrentPasswordWrong,
                mapAccountSecurityAuthError("ERROR_INVALID_LOGIN_CREDENTIALS", false, false, AccountSecurityAction.CHANGE_PASSWORD, s),
            )

            // Email sudah dipakai & format invalid
            assertEquals(
                s.auth.errorEmailAlreadyRegistered,
                mapAccountSecurityAuthError("ERROR_EMAIL_ALREADY_IN_USE", false, false, AccountSecurityAction.CHANGE_EMAIL, s),
            )
            assertEquals(
                s.auth.errorEmailInvalid,
                mapAccountSecurityAuthError("ERROR_INVALID_EMAIL", false, false, AccountSecurityAction.CHANGE_EMAIL, s),
            )

            // Sandi lemah, rate limit, recent login, operation not allowed
            assertEquals(
                s.auth.errorWeakPassword,
                mapAccountSecurityAuthError("ERROR_WEAK_PASSWORD", false, false, AccountSecurityAction.CHANGE_PASSWORD, s),
            )
            assertEquals(
                s.auth.errorTooManyRequests,
                mapAccountSecurityAuthError("ERROR_TOO_MANY_REQUESTS", false, false, AccountSecurityAction.CHANGE_EMAIL, s),
            )
            assertEquals(
                s.accountSecurity.errorRequiresRecentLogin,
                mapAccountSecurityAuthError("ERROR_REQUIRES_RECENT_LOGIN", false, false, AccountSecurityAction.CHANGE_EMAIL, s),
            )
            assertEquals(
                s.accountSecurity.errorEmailChangeNotAllowed,
                mapAccountSecurityAuthError("ERROR_OPERATION_NOT_ALLOWED", false, false, AccountSecurityAction.CHANGE_EMAIL, s),
            )
            assertEquals(
                s.accountSecurity.errorChangePasswordFailedGeneric,
                mapAccountSecurityAuthError("ERROR_OPERATION_NOT_ALLOWED", false, false, AccountSecurityAction.CHANGE_PASSWORD, s),
            )

            // Sesi dicabut / akun dinonaktifkan
            assertEquals(
                s.auth.errorAccountDisabled,
                mapAccountSecurityAuthError("ERROR_USER_DISABLED", false, true, AccountSecurityAction.RELOAD_EMAIL, s),
            )
            assertEquals(
                s.accountSecurity.errorSessionExpiredReLogin,
                mapAccountSecurityAuthError("ERROR_USER_TOKEN_EXPIRED", false, true, AccountSecurityAction.RELOAD_EMAIL, s),
            )
            assertEquals(
                s.accountSecurity.errorSessionExpiredReLogin,
                mapAccountSecurityAuthError(null, false, true, AccountSecurityAction.CHANGE_EMAIL, s),
            )

            // Fallback generik per aksi
            assertEquals(
                s.accountSecurity.errorChangeEmailFailedGeneric,
                mapAccountSecurityAuthError("ERROR_UNKNOWN", false, false, AccountSecurityAction.CHANGE_EMAIL, s),
            )
            assertEquals(
                s.accountSecurity.errorChangePasswordFailedGeneric,
                mapAccountSecurityAuthError(null, false, false, AccountSecurityAction.CHANGE_PASSWORD, s),
            )
            assertEquals(
                s.accountSecurity.errorReloadEmailStatusFailed,
                mapAccountSecurityAuthError(null, false, false, AccountSecurityAction.RELOAD_EMAIL, s),
            )
        }

        // Pastikan hasil ID dan EN benar-benar berbeda
        assertNotEquals(
            mapAccountSecurityAuthError("ERROR_WRONG_PASSWORD", false, false, AccountSecurityAction.CHANGE_EMAIL, idStrings),
            mapAccountSecurityAuthError("ERROR_WRONG_PASSWORD", false, false, AccountSecurityAction.CHANGE_EMAIL, enStrings),
        )
    }
}
