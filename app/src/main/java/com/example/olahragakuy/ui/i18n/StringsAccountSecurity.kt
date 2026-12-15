package com.example.olahragakuy.ui.i18n

import java.util.Locale

/**
 * Kamus khusus keamanan akun (Change Email, Change Password, deteksi metode masuk Google/Password,
 * sinkronisasi email pasca-verifikasi, serta seksi & baris pengaturan ala X/IG) dalam bahasa ID ↔ EN.
 * Dipisahkan dari [ProfileStrings] agar tidak duplikat dengan kamus auth/profil eksisting
 * dan tetap jauh di bawah batas 255 parameter konstruktor JVM.
 */
data class AccountSecurityStrings(
    // 1. Seksi & baris pengaturan (AccountSettingsScreen & AdminProfileEditScreen)
    val sectionAccountSecurity: String,
    val sectionPreferences: String,
    val sectionBusinessAccount: String,
    val sectionModeration: String,
    val sectionSession: String,
    val activeEmailLabel: String,
    val emailNotAvailable: String,
    val signInMethodEmailPassword: String,
    val signInMethodGoogle: String,
    val signInMethodGoogleAndPassword: String,
    val changeEmailRowSubtitleDefault: String,
    val changeEmailRowSubtitlePendingTemplate: String,
    val changePasswordRowSubtitleDefault: String,
    val managedByGoogleSubtitle: String,
    val businessNameRowTitle: String,
    val businessNameNotRegistered: String,
    val businessNamePendingBadgeTemplate: String,
    val businessNameRejectedBadgeTemplate: String,
    val switchToBusinessSubtitle: String,
    val switchToRegularSubtitle: String,
    val historyActionSubtitle: String,
    val logoutRowSubtitle: String,

    // 2. Layar Ganti Email (ChangeEmailScreen)
    val changeEmailScreenSubtitle: String,
    val currentEmailLabel: String,
    val newEmailLabel: String,
    val newEmailPlaceholder: String,
    val currentPasswordLabel: String,
    val sendVerificationLinkButton: String,
    val verificationSentTitle: String,
    val verificationSentMessageTemplate: String,
    val checkVerificationStatusButton: String,
    val emailSyncVerifiedMessageTemplate: String,
    val emailSyncStillPendingMessage: String,
    val googleEmailManagedTitle: String,
    val googleEmailManagedDescription: String,

    // 3. Layar Ganti Kata Sandi (ChangePasswordScreen)
    val changePasswordScreenSubtitle: String,
    val newPasswordLabel: String,
    val confirmNewPasswordLabel: String,
    val saveNewPasswordButton: String,
    val passwordUpdatedTitle: String,
    val passwordUpdatedMessage: String,
    val googlePasswordManagedTitle: String,
    val googlePasswordManagedDescription: String,

    // 4. Error validasi & Firebase Auth keamanan akun
    val errorNewEmailSameAsCurrent: String,
    val errorCurrentPasswordEmpty: String,
    val errorCurrentPasswordWrong: String,
    val errorNewPasswordSameAsCurrent: String,
    val errorRequiresRecentLogin: String,
    val errorSessionExpiredReLogin: String,
    val errorChangeEmailFailedGeneric: String,
    val errorChangePasswordFailedGeneric: String,
    val errorEmailChangeNotAllowed: String,
    val errorReloadEmailStatusFailed: String,
) {
    fun changeEmailRowSubtitlePending(pendingEmail: String): String =
        String.format(Locale.ROOT, changeEmailRowSubtitlePendingTemplate, pendingEmail.trim())

    fun businessNamePendingBadge(requestedName: String): String =
        String.format(Locale.ROOT, businessNamePendingBadgeTemplate, requestedName.trim())

    fun businessNameRejectedBadge(reason: String): String =
        String.format(Locale.ROOT, businessNameRejectedBadgeTemplate, reason.trim())

    fun verificationSentMessage(newEmail: String): String =
        String.format(Locale.ROOT, verificationSentMessageTemplate, newEmail.trim())

    fun emailSyncVerifiedMessage(newEmail: String): String =
        String.format(Locale.ROOT, emailSyncVerifiedMessageTemplate, newEmail.trim())
}

val AccountSecurityStringsId = AccountSecurityStrings(
    // 1. Seksi & baris pengaturan
    sectionAccountSecurity = "KEAMANAN AKUN",
    sectionPreferences = "PREFERENSI",
    sectionBusinessAccount = "AKUN BISNIS",
    sectionModeration = "MODERASI",
    sectionSession = "SESI",
    activeEmailLabel = "Email aktif",
    emailNotAvailable = "Email belum tersedia",
    signInMethodEmailPassword = "Masuk dengan Email & Kata Sandi",
    signInMethodGoogle = "Masuk dengan Google",
    signInMethodGoogleAndPassword = "Google & Kata Sandi",
    changeEmailRowSubtitleDefault = "Perbarui alamat email akun Anda",
    changeEmailRowSubtitlePendingTemplate = "Menunggu verifikasi ke %s",
    changePasswordRowSubtitleDefault = "Perbarui kata sandi secara berkala",
    managedByGoogleSubtitle = "Dikelola melalui Akun Google Anda",
    businessNameRowTitle = "Nama Bisnis",
    businessNameNotRegistered = "Belum terdaftar",
    businessNamePendingBadgeTemplate = "Menunggu ACC Admin: %s",
    businessNameRejectedBadgeTemplate = "Pengajuan ditolak: %s",
    switchToBusinessSubtitle = "Kelola & ajukan lokasi olahraga milik Anda agar tampil di peta.",
    switchToRegularSubtitle = "Fitur kelola venue disembunyikan, data venue & riwayat tetap aman tersimpan.",
    historyActionSubtitle = "Lihat riwayat tindakan moderasi admin",
    logoutRowSubtitle = "Keluar dari akun ini di perangkat Anda",

    // 2. Layar Ganti Email
    changeEmailScreenSubtitle = "Masukkan alamat email baru dan kata sandi saat ini untuk verifikasi keamanan.",
    currentEmailLabel = "Email Saat Ini",
    newEmailLabel = "Email Baru",
    newEmailPlaceholder = "nama@contoh.com",
    currentPasswordLabel = "Kata Sandi Saat Ini",
    sendVerificationLinkButton = "Kirim Tautan Verifikasi",
    verificationSentTitle = "Tautan Verifikasi Terkirim",
    verificationSentMessageTemplate = "Kami telah mengirim tautan verifikasi ke %s. Perubahan email baru akan aktif setelah Anda mengklik tautan tersebut di kotak masuk atau folder spam.",
    checkVerificationStatusButton = "Periksa Status Verifikasi",
    emailSyncVerifiedMessageTemplate = "Email akun Anda kini aktif menggunakan %s.",
    emailSyncStillPendingMessage = "Email baru belum terverifikasi. Klik tautan di kotak masuk email baru Anda lalu coba periksa lagi.",
    googleEmailManagedTitle = "Email Dikelola oleh Google",
    googleEmailManagedDescription = "Akun ini masuk menggunakan Google Sign-In. Untuk mengganti alamat email, ubah langsung melalui Pengaturan Akun Google Anda.",

    // 3. Layar Ganti Kata Sandi
    changePasswordScreenSubtitle = "Pastikan kata sandi baru Anda kuat dan belum pernah digunakan sebelumnya.",
    newPasswordLabel = "Kata Sandi Baru",
    confirmNewPasswordLabel = "Konfirmasi Kata Sandi Baru",
    saveNewPasswordButton = "Simpan Kata Sandi Baru",
    passwordUpdatedTitle = "Kata Sandi Diperbarui",
    passwordUpdatedMessage = "Kata sandi akun Anda berhasil diperbarui. Gunakan kata sandi baru saat masuk berikutnya.",
    googlePasswordManagedTitle = "Kata Sandi Dikelola oleh Google",
    googlePasswordManagedDescription = "Akun ini masuk menggunakan Google Sign-In tanpa kata sandi lokal. Kelola keamanan dan kata sandi Anda langsung melalui Pengaturan Akun Google.",

    // 4. Error validasi & Firebase Auth
    errorNewEmailSameAsCurrent = "Email baru harus berbeda dari email saat ini.",
    errorCurrentPasswordEmpty = "Masukkan kata sandi saat ini terlebih dahulu.",
    errorCurrentPasswordWrong = "Kata sandi saat ini tidak sesuai.",
    errorNewPasswordSameAsCurrent = "Kata sandi baru harus berbeda dari kata sandi saat ini.",
    errorRequiresRecentLogin = "Demi keamanan, silakan keluar lalu masuk kembali sebelum melanjutkan perubahan ini.",
    errorSessionExpiredReLogin = "Sesi akun Anda telah diperbarui atau berakhir. Silakan masuk kembali.",
    errorChangeEmailFailedGeneric = "Gagal memproses perubahan email. Periksa data Anda lalu coba lagi.",
    errorChangePasswordFailedGeneric = "Gagal memperbarui kata sandi. Silakan coba lagi.",
    errorEmailChangeNotAllowed = "Perubahan email tidak diizinkan untuk akun ini atau belum diaktifkan pada layanan autentikasi.",
    errorReloadEmailStatusFailed = "Gagal memeriksa status verifikasi email. Periksa koneksi internet Anda lalu coba lagi.",
)

val AccountSecurityStringsEn = AccountSecurityStrings(
    // 1. Seksi & baris pengaturan
    sectionAccountSecurity = "ACCOUNT SECURITY",
    sectionPreferences = "PREFERENCES",
    sectionBusinessAccount = "BUSINESS ACCOUNT",
    sectionModeration = "MODERATION",
    sectionSession = "SESSION",
    activeEmailLabel = "Active email",
    emailNotAvailable = "Email unavailable",
    signInMethodEmailPassword = "Signed in with Email & Password",
    signInMethodGoogle = "Signed in with Google",
    signInMethodGoogleAndPassword = "Google & Password",
    changeEmailRowSubtitleDefault = "Update your account email address",
    changeEmailRowSubtitlePendingTemplate = "Awaiting verification for %s",
    changePasswordRowSubtitleDefault = "Update your password regularly",
    managedByGoogleSubtitle = "Managed through your Google Account",
    businessNameRowTitle = "Business Name",
    businessNameNotRegistered = "Not registered yet",
    businessNamePendingBadgeTemplate = "Pending Admin approval: %s",
    businessNameRejectedBadgeTemplate = "Request rejected: %s",
    switchToBusinessSubtitle = "Manage and submit your sports venues to appear on the map.",
    switchToRegularSubtitle = "Venue management tools will be hidden, while your venue data and history remain safely saved.",
    historyActionSubtitle = "View admin moderation action history",
    logoutRowSubtitle = "Sign out of this account on your device",

    // 2. Layar Ganti Email
    changeEmailScreenSubtitle = "Enter your new email address and current password to verify your identity.",
    currentEmailLabel = "Current Email",
    newEmailLabel = "New Email",
    newEmailPlaceholder = "name@example.com",
    currentPasswordLabel = "Current Password",
    sendVerificationLinkButton = "Send Verification Link",
    verificationSentTitle = "Verification Link Sent",
    verificationSentMessageTemplate = "We sent a verification link to %s. Your new email will take effect after you click the link in your inbox or spam folder.",
    checkVerificationStatusButton = "Check Verification Status",
    emailSyncVerifiedMessageTemplate = "Your account email is now active as %s.",
    emailSyncStillPendingMessage = "Your new email has not been verified yet. Click the link in your new inbox, then check again.",
    googleEmailManagedTitle = "Email Managed by Google",
    googleEmailManagedDescription = "This account uses Google Sign-In. To change your email address, update it directly in your Google Account settings.",

    // 3. Layar Ganti Kata Sandi
    changePasswordScreenSubtitle = "Choose a strong new password that you haven't used before.",
    newPasswordLabel = "New Password",
    confirmNewPasswordLabel = "Confirm New Password",
    saveNewPasswordButton = "Save New Password",
    passwordUpdatedTitle = "Password Updated",
    passwordUpdatedMessage = "Your account password has been updated. Use your new password next time you sign in.",
    googlePasswordManagedTitle = "Password Managed by Google",
    googlePasswordManagedDescription = "This account uses Google Sign-In without a local password. Manage your security and password directly in your Google Account settings.",

    // 4. Error validasi & Firebase Auth
    errorNewEmailSameAsCurrent = "New email must be different from your current email.",
    errorCurrentPasswordEmpty = "Please enter your current password first.",
    errorCurrentPasswordWrong = "The current password you entered is incorrect.",
    errorNewPasswordSameAsCurrent = "New password must be different from your current password.",
    errorRequiresRecentLogin = "For your security, please log out and sign in again before making this change.",
    errorSessionExpiredReLogin = "Your account session has changed or expired. Please sign in again.",
    errorChangeEmailFailedGeneric = "Failed to process your email change. Please check your details and try again.",
    errorChangePasswordFailedGeneric = "Failed to update your password. Please try again.",
    errorEmailChangeNotAllowed = "Email change is not allowed for this account or is not enabled in authentication settings.",
    errorReloadEmailStatusFailed = "Failed to check email verification status. Check your connection and try again.",
)

val AppStrings.accountSecurity: AccountSecurityStrings
    get() = if (language == AppLanguage.EN) AccountSecurityStringsEn else AccountSecurityStringsId
