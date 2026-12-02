package com.example.olahragakuy.pages.profile.user

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountSecurityLogicTest {

    @Test
    fun emailValidationAcceptsStandardEmailsAndRejectsInvalidOnes() {
        assertTrue(isValidAccountEmail("bibi@olahragakuy.id"))
        assertTrue(isValidAccountEmail("  user.name+1@sub.domain.co.id  "))
        assertFalse(isValidAccountEmail(""))
        assertFalse(isValidAccountEmail("   "))
        assertFalse(isValidAccountEmail("tanpa-at.com"))
        assertFalse(isValidAccountEmail("user@domain"))
        assertFalse(isValidAccountEmail("user..dua@domain.com"))
        assertFalse(isValidAccountEmail(".awal@domain.com"))
        assertFalse(isValidAccountEmail("user @domain.com"))
    }

    @Test
    fun detectsEmailPasswordProviderCorrectly() {
        assertTrue(hasEmailPasswordProvider(listOf("firebase", "password")))
        assertTrue(hasEmailPasswordProvider(listOf("google.com", "password")))
        assertFalse(hasEmailPasswordProvider(listOf("firebase", "google.com")))
        assertFalse(hasEmailPasswordProvider(emptyList()))
    }

    @Test
    fun changeEmailRejectsBlankInvalidSameEmailAndMissingPassword() {
        val empty = validateChangeEmailInput("lama@mail.com", "", "")
        assertFalse(empty.isValid)
        assertNotNull(empty.newEmailError)
        assertNotNull(empty.currentPasswordError)

        val invalid = validateChangeEmailInput("lama@mail.com", "bukan-email", "Rahasia123")
        assertFalse(invalid.isValid)
        assertNotNull(invalid.newEmailError)
        assertNull(invalid.currentPasswordError)

        val sameCaseInsensitive = validateChangeEmailInput(
            currentEmail = "Lama@Mail.com",
            newEmail = "  lama@mail.com ",
            currentPassword = "Rahasia123",
        )
        assertFalse(sameCaseInsensitive.isValid)
        assertEquals(
            "Email baru tidak boleh sama dengan email saat ini.",
            sameCaseInsensitive.newEmailError,
        )
        assertNull(sameCaseInsensitive.currentPasswordError)
    }

    @Test
    fun changeEmailAcceptsValidNewEmailAndCurrentPassword() {
        val valid = validateChangeEmailInput(
            currentEmail = "lama@mail.com",
            newEmail = "baru@mail.com",
            currentPassword = "Rahasia123",
        )
        assertTrue(valid.isValid)
        assertNull(valid.newEmailError)
        assertNull(valid.currentPasswordError)
    }

    @Test
    fun passwordResetEmailValidationWorks() {
        assertNotNull(validatePasswordResetEmail(""))
        assertNotNull(validatePasswordResetEmail("invalid@"))
        assertNull(validatePasswordResetEmail("bibi@olahragakuy.id"))
    }

    @Test
    fun errorMappingReturnsFriendlyIndonesianMessages() {
        assertEquals(
            "Kata sandi saat ini salah.",
            mapAccountSecurityErrorMessage(
                errorCode = "ERROR_WRONG_PASSWORD",
                isNetworkError = false,
                isTooManyRequests = false,
                action = AccountSecurityAction.REAUTHENTICATE,
            ),
        )
        assertEquals(
            "Email baru sudah digunakan oleh akun lain.",
            mapAccountSecurityErrorMessage(
                errorCode = "ERROR_EMAIL_ALREADY_IN_USE",
                isNetworkError = false,
                isTooManyRequests = false,
                action = AccountSecurityAction.CHANGE_EMAIL,
            ),
        )
        assertEquals(
            "Sesi login sudah terlalu lama. Silakan keluar lalu masuk kembali sebelum mengganti email.",
            mapAccountSecurityErrorMessage(
                errorCode = "ERROR_REQUIRES_RECENT_LOGIN",
                isNetworkError = false,
                isTooManyRequests = false,
                action = AccountSecurityAction.CHANGE_EMAIL,
            ),
        )
        assertEquals(
            "Koneksi internet bermasalah. Periksa jaringan Anda.",
            mapAccountSecurityErrorMessage(
                errorCode = null,
                isNetworkError = true,
                isTooManyRequests = false,
                action = AccountSecurityAction.PASSWORD_RESET,
            ),
        )
        assertEquals(
            "Terlalu banyak permintaan. Coba lagi nanti.",
            mapAccountSecurityErrorMessage(
                errorCode = null,
                isNetworkError = false,
                isTooManyRequests = true,
                action = AccountSecurityAction.PASSWORD_RESET,
            ),
        )
    }
}
