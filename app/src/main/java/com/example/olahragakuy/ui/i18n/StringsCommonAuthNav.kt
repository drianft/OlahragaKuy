package com.example.olahragakuy.ui.i18n

import java.util.Locale

/**
 * Kamus istilah umum lintas layar (ID ↔ EN).
 */
data class CommonStrings(
    val back: String,
    val cancel: String,
    val save: String,
    val close: String,
    val delete: String,
    val edit: String,
    val share: String,
    val copy: String,
    val copied: String,
    val done: String,
    val next: String,
    val continueAction: String,
    val confirm: String,
    val yes: String,
    val no: String,
    val ok: String,
    val gotIt: String,
    val retry: String,
    val loading: String,
    val processing: String,
    val sending: String,
    val send: String,
    val search: String,
    val all: String,
    val showMore: String,
    val showLess: String,
    val information: String,
    val genericError: String,
    val networkError: String,
    val pullToRefreshHint: String,
    val refreshing: String,
    val refreshUpdated: String,
)

val CommonStringsId = CommonStrings(
    back = "Kembali",
    cancel = "Batal",
    save = "Simpan",
    close = "Tutup",
    delete = "Hapus",
    edit = "Edit",
    share = "Bagikan",
    copy = "Salin",
    copied = "Disalin",
    done = "Selesai",
    next = "Lanjut",
    continueAction = "Lanjutkan",
    confirm = "Konfirmasi",
    yes = "Ya",
    no = "Tidak",
    ok = "OK",
    gotIt = "Mengerti",
    retry = "Coba lagi",
    loading = "Memuat...",
    processing = "Memproses...",
    sending = "Mengirim...",
    send = "Kirim",
    search = "Cari",
    all = "Semua",
    showMore = "Tampilkan lainnya",
    showLess = "Tampilkan lebih sedikit",
    information = "Informasi",
    genericError = "Terjadi kesalahan. Silakan coba lagi.",
    networkError = "Koneksi internet bermasalah. Periksa jaringan Anda.",
    pullToRefreshHint = "Tarik untuk memuat ulang",
    refreshing = "Memuat ulang...",
    refreshUpdated = "Diperbarui",
)

val CommonStringsEn = CommonStrings(
    back = "Back",
    cancel = "Cancel",
    save = "Save",
    close = "Close",
    delete = "Delete",
    edit = "Edit",
    share = "Share",
    copy = "Copy",
    copied = "Copied",
    done = "Done",
    next = "Next",
    continueAction = "Continue",
    confirm = "Confirm",
    yes = "Yes",
    no = "No",
    ok = "OK",
    gotIt = "Got it",
    retry = "Try again",
    loading = "Loading...",
    processing = "Processing...",
    sending = "Sending...",
    send = "Send",
    search = "Search",
    all = "All",
    showMore = "Show more",
    showLess = "Show less",
    information = "Information",
    genericError = "Something went wrong. Please try again.",
    networkError = "Internet connection issue. Please check your network.",
    pullToRefreshHint = "Pull to refresh",
    refreshing = "Refreshing...",
    refreshUpdated = "Updated",
)

val AppStrings.common: CommonStrings
    get() = if (language == AppLanguage.EN) CommonStringsEn else CommonStringsId

/**
 * Kamus navigasi utama (`KuyBottomNavBar`, `KuyHomeTopBar`, tombol kembali, dan placeholder).
 */
data class NavStrings(
    val tabHome: String,
    val tabSearch: String,
    val tabTraining: String,
    val tabVenue: String,
    val tabChat: String,
    val profileDesc: String,
    val notificationsDesc: String,
    val backDesc: String,
    val brandLogoDesc: String,
    val streakDaysTemplate: String,
    val unreadBadgeTemplate: String,
    val inProgressTitle: String,
    val inProgressMessage: String,
) {
    fun streakDaysDesc(count: Int): String =
        String.format(Locale.ROOT, streakDaysTemplate, count)

    fun withUnreadBadge(label: String, badgeText: String): String =
        String.format(Locale.ROOT, unreadBadgeTemplate, label, badgeText)
}

val NavStringsId = NavStrings(
    tabHome = "Beranda",
    tabSearch = "Cari",
    tabTraining = "Latihan",
    tabVenue = "Lokasi",
    tabChat = "Pesan",
    profileDesc = "Profil",
    notificationsDesc = "Notifikasi",
    backDesc = "Kembali",
    brandLogoDesc = "OlahragaKUY",
    streakDaysTemplate = "Streak %d hari",
    unreadBadgeTemplate = "%1\$s (%2\$s baru)",
    inProgressTitle = "Segera Hadir",
    inProgressMessage = "Fitur ini sedang dalam pengembangan.",
)

val NavStringsEn = NavStrings(
    tabHome = "Home",
    tabSearch = "Search",
    tabTraining = "Training",
    tabVenue = "Venues",
    tabChat = "Messages",
    profileDesc = "Profile",
    notificationsDesc = "Notifications",
    backDesc = "Back",
    brandLogoDesc = "OlahragaKUY",
    streakDaysTemplate = "%d-day streak",
    unreadBadgeTemplate = "%1\$s (%2\$s new)",
    inProgressTitle = "Coming Soon",
    inProgressMessage = "This feature is currently under development.",
)

val AppStrings.nav: NavStrings
    get() = if (language == AppLanguage.EN) NavStringsEn else NavStringsId

/**
 * Kamus autentikasi & onboarding (`OpeningScreen`, `LoginScreen`, `RegisterScreen`, `GoogleAuthHelper`).
 */
data class AuthStrings(
    // Opening / Onboarding
    val openingLogoDesc: String,
    val openingWordmarkDesc: String,
    val openingStartJourneyCta: String,
    val openingIllustrationDesc: String,
    val openingTagline: String,
    val loginButton: String,
    val registerButton: String,

    // Login
    val loginHeading: String,
    val loginSubtitle: String,
    val emailLabel: String,
    val passwordLabel: String,
    val forgotPasswordLink: String,
    val noAccountPrompt: String,
    val orLoginWith: String,
    val loginWithGoogle: String,
    val loginSuccessTitle: String,
    val loginSuccessSubtitle: String,

    // Register
    val registerHeading: String,
    val registerSubtitle: String,
    val displayNameLabel: String,
    val displayNameHelper: String,
    val usernameLabel: String,
    val usernamePlaceholder: String,
    val usernameHelper: String,
    val passwordHelper: String,
    val confirmPasswordLabel: String,
    val alreadyHaveAccountPrompt: String,
    val registerSuccessTitle: String,
    val registerSuccessSubtitle: String,
    val googleRegisterSuccessSubtitle: String,
    val googleLoginSuccessSubtitle: String,

    // Register Partial Creation Notice
    val registerPartialCreatedPrefix: String,
    val registerPartialFirestoreFailed: String,
    val registerPartialProfileFailed: String,
    val registerPartialVerificationFailed: String,
    val registerPartialCheckEmail: String,

    // Validation & Auth Errors
    val errorEmailEmpty: String,
    val errorEmailInvalidForLogin: String,
    val errorEmailInvalidForRegister: String,
    val errorEmailInvalid: String,
    val errorPasswordEmpty: String,
    val errorPasswordRequirements: String,
    val errorConfirmPasswordEmpty: String,
    val errorPasswordsMismatch: String,
    val errorUsernameTakenTemplate: String,
    val errorEmailAlreadyRegistered: String,
    val errorWeakPassword: String,
    val errorAccountDisabled: String,
    val errorWrongCredentials: String,
    val errorTooManyLoginAttempts: String,
    val errorTooManyRegisterAttempts: String,
    val errorLoginFailedGeneric: String,
    val errorRegisterFailedGeneric: String,
    val errorProfileSetupFailed: String,

    // Google Auth Errors
    val googleErrorNoCredential: String,
    val googleErrorInterrupted: String,
    val googleErrorPickerFailed: String,
    val googleErrorInvalidToken: String,
    val googleErrorEmailCollision: String,
    val googleErrorMissingConfig: String,
    val googleErrorUnrecognizedCredential: String,
    val googleErrorProfileSetupFailed: String,
    val googleAuthFailedGeneric: String,

    // Email Verification Notice
    val verifyEmailTitle: String,
    val verifyEmailSentMessage: String,
    val verifyEmailSendFailedMessage: String,

    // Forgot Password Dialog
    val forgotPasswordDialogTitle: String,
    val forgotPasswordDialogMessage: String,
    val resetEmailSentTitle: String,
    val resetEmailSentMessageTemplate: String,
    val errorTooManyRequests: String,
    val errorResetPasswordFailedGeneric: String,

    // Auth Modern Polish (Fase 3.1)
    val orDivider: String,
    val continueWithGoogle: String,
    val authBackDesc: String,
) {
    fun resetEmailSentMessage(email: String): String =
        String.format(Locale.ROOT, resetEmailSentMessageTemplate, email)

    fun usernameTakenError(username: String): String =
        String.format(Locale.ROOT, errorUsernameTakenTemplate, username)
}

val AuthStringsId = AuthStrings(
    openingLogoDesc = "Logo OlahragaKuy",
    openingWordmarkDesc = "OlahragaKuy",
    openingStartJourneyCta = "Mulai Perjalanan",
    openingIllustrationDesc = "Ilustrasi dua orang sedang berlari",
    openingTagline = "Mulailah Kehidupan Olahraga yang\nMenyenangkan Bersama Ribuan Orang",
    loginButton = "Masuk",
    registerButton = "Daftar",

    loginHeading = "MASUK",
    loginSubtitle = "Selamat kembali\nkami sangat merindukanmu",
    emailLabel = "Email",
    passwordLabel = "Kata Sandi",
    forgotPasswordLink = "Lupa Kata Sandi?",
    noAccountPrompt = "Belum Mempunyai Akun?",
    orLoginWith = "Atau Masuk Dengan",
    loginWithGoogle = "Masuk dengan Google",
    loginSuccessTitle = "Selamat",
    loginSuccessSubtitle = "proses masuk akun berhasil",

    registerHeading = "DAFTAR",
    registerSubtitle = "Selamat datang\njelajahi dunia olahraga",
    displayNameLabel = "Nama Lengkap",
    displayNameHelper = "1–50 karakter, bebas spasi & huruf besar/kecil",
    usernameLabel = "Username",
    usernamePlaceholder = "budisiregar",
    usernameHelper = "Unik global • 3–24 karakter (a-z, 0-9, titik, atau underscore)",
    passwordHelper = "Min. 8 karakter dengan kombinasi huruf dan angka",
    confirmPasswordLabel = "Konfirmasi Kata Sandi",
    alreadyHaveAccountPrompt = "Sudah Mempunyai Akun?",
    registerSuccessTitle = "Selamat",
    registerSuccessSubtitle = "akun berhasil didaftarkan, cek email anda untuk verifikasi",
    googleRegisterSuccessSubtitle = "akun Google Anda berhasil didaftarkan",
    googleLoginSuccessSubtitle = "proses masuk dengan Google berhasil",

    registerPartialCreatedPrefix = "Akun sudah dibuat. Jangan daftar ulang. ",
    registerPartialFirestoreFailed = "Profil belum tersimpan di Firestore; coba masuk kembali untuk mengulang penyimpanan. ",
    registerPartialProfileFailed = "Nama akun belum tersimpan di Authentication. ",
    registerPartialVerificationFailed = "Email verifikasi belum terkirim; coba masuk untuk mengirim ulang.",
    registerPartialCheckEmail = "Periksa email untuk verifikasi akun.",

    errorEmailEmpty = "Isi email terlebih dahulu.",
    errorEmailInvalidForLogin = "Masukkan format email yang valid untuk masuk.",
    errorEmailInvalidForRegister = "Masukkan format email yang valid untuk mendaftar.",
    errorEmailInvalid = "Masukkan format email yang valid.",
    errorPasswordEmpty = "Isi kata sandi terlebih dahulu.",
    errorPasswordRequirements = "Kata sandi minimal 8 karakter dengan kombinasi huruf dan angka.",
    errorConfirmPasswordEmpty = "Isi konfirmasi kata sandi terlebih dahulu.",
    errorPasswordsMismatch = "Kedua kata sandi harus sama.",
    errorUsernameTakenTemplate = "Username @%s sudah digunakan.",
    errorEmailAlreadyRegistered = "Email sudah terdaftar. Silakan masuk atau gunakan email lain.",
    errorWeakPassword = "Kata sandi terlalu lemah. Gunakan minimal 8 karakter dengan kombinasi huruf dan angka.",
    errorAccountDisabled = "Akun dengan email ini telah dinonaktifkan.",
    errorWrongCredentials = "Email atau kata sandi yang Anda masukkan salah.",
    errorTooManyLoginAttempts = "Terlalu banyak percobaan masuk. Coba lagi nanti.",
    errorTooManyRegisterAttempts = "Terlalu banyak percobaan pendaftaran. Coba lagi nanti.",
    errorLoginFailedGeneric = "Gagal masuk. Periksa email dan kata sandi Anda.",
    errorRegisterFailedGeneric = "Pendaftaran gagal. Periksa email dan kata sandi, lalu coba lagi.",
    errorProfileSetupFailed = "Akun berhasil diautentikasi, tetapi profil Firestore belum dapat disiapkan. Periksa koneksi dan izin database, lalu coba masuk lagi.",

    googleErrorNoCredential = "Tidak ada akun Google yang tersedia di perangkat ini. Masuk ke akun Google di Pengaturan perangkat terlebih dahulu.",
    googleErrorInterrupted = "Proses masuk dengan Google terganggu. Silakan coba lagi.",
    googleErrorPickerFailed = "Gagal membuka pilihan akun Google. Pastikan Google Play Services aktif dan koneksi internet lancar.",
    googleErrorInvalidToken = "Token akun Google tidak valid. Silakan coba lagi.",
    googleErrorEmailCollision = "Email ini sudah terdaftar dengan metode masuk lain.",
    googleErrorMissingConfig = "Konfigurasi Google Sign-In belum lengkap. Pastikan google-services.json sudah diperbarui.",
    googleErrorUnrecognizedCredential = "Jenis kredensial Google tidak dikenali. Silakan coba lagi.",
    googleErrorProfileSetupFailed = "Akun Google berhasil diautentikasi, tetapi profil Firestore belum dapat disiapkan. Periksa koneksi dan izin database, lalu coba masuk lagi.",
    googleAuthFailedGeneric = "Gagal masuk dengan Google. Silakan coba lagi.",

    verifyEmailTitle = "Verifikasi Email Diperlukan",
    verifyEmailSentMessage = "Tautan verifikasi telah dikirim. Periksa kotak masuk atau folder spam, lalu masuk kembali setelah verifikasi.",
    verifyEmailSendFailedMessage = "Email belum diverifikasi dan tautan belum berhasil dikirim. Periksa koneksi lalu coba masuk kembali.",

    forgotPasswordDialogTitle = "Lupa Kata Sandi",
    forgotPasswordDialogMessage = "Masukkan email akun Anda untuk menerima kode/tautan pemulihan kata sandi.",
    resetEmailSentTitle = "Email Terkirim",
    resetEmailSentMessageTemplate = "Jika email terdaftar, tautan pemulihan kata sandi telah dikirim ke %s. Silakan periksa kotak masuk atau folder spam Anda.",
    errorTooManyRequests = "Terlalu banyak permintaan. Coba lagi nanti.",
    errorResetPasswordFailedGeneric = "Gagal mengirim email pemulihan. Periksa kembali email Anda.",

    orDivider = "atau",
    continueWithGoogle = "Lanjutkan dengan Google",
    authBackDesc = "Kembali",
)

val AuthStringsEn = AuthStrings(
    openingLogoDesc = "OlahragaKuy Logo",
    openingWordmarkDesc = "OlahragaKuy",
    openingStartJourneyCta = "Start Your Journey",
    openingIllustrationDesc = "Illustration of two people running",
    openingTagline = "Start a Fun Fitness Journey\nTogether with Thousands of People",
    loginButton = "Log In",
    registerButton = "Sign Up",

    loginHeading = "LOG IN",
    loginSubtitle = "Welcome back\nwe really missed you",
    emailLabel = "Email",
    passwordLabel = "Password",
    forgotPasswordLink = "Forgot Password?",
    noAccountPrompt = "Don't have an account?",
    orLoginWith = "Or Log In With",
    loginWithGoogle = "Sign in with Google",
    loginSuccessTitle = "Welcome",
    loginSuccessSubtitle = "account sign-in successful",

    registerHeading = "SIGN UP",
    registerSubtitle = "Welcome\nexplore the world of sports",
    displayNameLabel = "Full Name",
    displayNameHelper = "1–50 characters, spaces & uppercase/lowercase allowed",
    usernameLabel = "Username",
    usernamePlaceholder = "alexrunner",
    usernameHelper = "Globally unique • 3–24 characters (a-z, 0-9, dot, or underscore)",
    passwordHelper = "Min. 8 characters with letters and numbers",
    confirmPasswordLabel = "Confirm Password",
    alreadyHaveAccountPrompt = "Already have an account?",
    registerSuccessTitle = "Congratulations",
    registerSuccessSubtitle = "account registered successfully, check your email to verify",
    googleRegisterSuccessSubtitle = "your Google account has been registered",
    googleLoginSuccessSubtitle = "signed in with Google successfully",

    registerPartialCreatedPrefix = "Account created. Do not sign up again. ",
    registerPartialFirestoreFailed = "Profile was not saved to Firestore yet; try logging in again to retry saving. ",
    registerPartialProfileFailed = "Account name was not saved in Authentication. ",
    registerPartialVerificationFailed = "Verification email was not sent yet; try logging in to resend it.",
    registerPartialCheckEmail = "Please check your email to verify your account.",

    errorEmailEmpty = "Please enter your email first.",
    errorEmailInvalidForLogin = "Enter a valid email address to log in.",
    errorEmailInvalidForRegister = "Enter a valid email address to sign up.",
    errorEmailInvalid = "Please enter a valid email address.",
    errorPasswordEmpty = "Please enter your password first.",
    errorPasswordRequirements = "Password must be at least 8 characters with a mix of letters and numbers.",
    errorConfirmPasswordEmpty = "Please confirm your password first.",
    errorPasswordsMismatch = "Both passwords must match.",
    errorUsernameTakenTemplate = "Username @%s is already taken.",
    errorEmailAlreadyRegistered = "This email is already registered. Please log in or use another email.",
    errorWeakPassword = "Password is too weak. Use at least 8 characters with a mix of letters and numbers.",
    errorAccountDisabled = "The account with this email has been disabled.",
    errorWrongCredentials = "The email or password you entered is incorrect.",
    errorTooManyLoginAttempts = "Too many login attempts. Please try again later.",
    errorTooManyRegisterAttempts = "Too many sign-up attempts. Please try again later.",
    errorLoginFailedGeneric = "Failed to log in. Please check your email and password.",
    errorRegisterFailedGeneric = "Sign-up failed. Please check your email and password, then try again.",
    errorProfileSetupFailed = "Account authenticated, but your Firestore profile could not be set up. Check your connection and database permissions, then try logging in again.",

    googleErrorNoCredential = "No Google account is available on this device. Please sign in to a Google account in device Settings first.",
    googleErrorInterrupted = "Google sign-in was interrupted. Please try again.",
    googleErrorPickerFailed = "Failed to open Google account picker. Make sure Google Play Services is enabled and your internet connection is stable.",
    googleErrorInvalidToken = "Invalid Google account token. Please try again.",
    googleErrorEmailCollision = "This email is already registered with another sign-in method.",
    googleErrorMissingConfig = "Google Sign-In configuration is incomplete. Please make sure google-services.json is up to date.",
    googleErrorUnrecognizedCredential = "Unrecognized Google credential type. Please try again.",
    googleErrorProfileSetupFailed = "Google account authenticated, but your Firestore profile could not be set up. Check your connection and database permissions, then try signing in again.",
    googleAuthFailedGeneric = "Failed to sign in with Google. Please try again.",

    verifyEmailTitle = "Email Verification Required",
    verifyEmailSentMessage = "A verification link has been sent. Check your inbox or spam folder, then log in again after verifying.",
    verifyEmailSendFailedMessage = "Your email is not verified yet and the link could not be sent. Check your connection and try logging in again.",

    forgotPasswordDialogTitle = "Forgot Password",
    forgotPasswordDialogMessage = "Enter your account email to receive a password recovery code/link.",
    resetEmailSentTitle = "Email Sent",
    resetEmailSentMessageTemplate = "If this email is registered, a password reset link has been sent to %s. Please check your inbox or spam folder.",
    errorTooManyRequests = "Too many requests. Please try again later.",
    errorResetPasswordFailedGeneric = "Failed to send recovery email. Please double-check your email.",

    orDivider = "or",
    continueWithGoogle = "Continue with Google",
    authBackDesc = "Back",
)

val AppStrings.auth: AuthStrings
    get() = if (language == AppLanguage.EN) AuthStringsEn else AuthStringsId
