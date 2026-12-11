package com.example.olahragakuy.ui.i18n

import java.util.Locale

/**
 * Kamus profil pengguna, kebijakan username, store profil/sosial, pengaturan akun,
 * dan dialog keluar akun (ID ↔ EN).
 */
data class ProfileStrings(
    // 1. AccountSettingsScreen (eksisting)
    val accountSettingsTitle: String,
    val changeEmailTitle: String,
    val changePasswordTitle: String,
    val logoutButton: String,
    val switchedToBusinessToast: String,
    val switchedToMemberToast: String,
    val businessNameRequestSubmittedToast: String,

    // 2. LogoutConfirmationDialog (eksisting)
    val logoutIllustrationDesc: String,
    val logoutDialogTitle: String,
    val logoutDialogMessage: String,
    val logoutDialogCancel: String,
    val logoutDialogConfirm: String,

    // 3. Kebijakan Nama Tampilan & Username (UsernamePolicy)
    val usernameTakenTemplate: String,
    val errorDisplayNameEmpty: String,
    val errorDisplayNameTooLongTemplate: String,
    val errorUsernameEmpty: String,
    val errorUsernameTooShortTemplate: String,
    val errorUsernameTooLongTemplate: String,
    val errorUsernameInvalidChars: String,
    val errorUsernameDotEdges: String,
    val errorUsernameConsecutiveDots: String,
    val errorUsernameReserved: String,

    // 4. Store Profil & Sosial (UserProfileStore)
    val defaultUserName: String,
    val errorCheckUsernameFailed: String,
    val noCaptionFallback: String,
    val timeJustNowFallback: String,
    val errorSetupProfileFailed: String,
    val errorProfileRulesDenied: String,
    val errorSaveProfileFailed: String,
    val errorCannotFollowAccount: String,
    val errorFollowRulesDenied: String,
    val errorUpdateFollowFailed: String,
    val errorInvalidPostId: String,
    val errorDeletePostRulesDenied: String,
    val errorDeletePostFailed: String,
    val errorPostCaptionEmpty: String,
    val errorEditPostRulesDenied: String,
    val errorUpdatePostCaptionFailed: String,

    // 5. Header, Statistik, Tab & Tombol Aksi Profil (persiapan Kloter 16–18)
    val statPostsLabel: String,
    val statFollowersLabel: String,
    val statFollowingLabel: String,
    val tabFeedDesc: String,
    val tabGridDesc: String,
    val tabTaggedDesc: String,
    val editProfileButton: String,
    val shareProfileButton: String,
    val settingsButton: String,
    val followButton: String,
    val followingButton: String,
    val messageButton: String,
    val sendMessageButton: String,
    val shareButton: String,
    val profilePhotoDesc: String,
    val avatarDesc: String,
    val menuDesc: String,
    val adminDashboardDesc: String,
    val adminBusinessNameRequestsDesc: String,

    // 6. Form & Dialog Edit Profil (persiapan Kloter 16–18)
    val editProfileTitle: String,
    val editPhotoButton: String,
    val changePhotoButton: String,
    val displayNameLabel: String,
    val displayNamePlaceholder: String,
    val displayNameHelper: String,
    val usernameLabel: String,
    val usernamePlaceholder: String,
    val usernameHelper: String,
    val usernameCheckingStatus: String,
    val usernameAvailableStatus: String,
    val usernameTakenStatus: String,
    val usernameRuleInfo: String,
    val bioLabel: String,
    val bioPlaceholder: String,
    val saveChangesButton: String,
    val savingChangesLabel: String,
    val profileUpdatedToast: String,
    val profileUpdateFailedToast: String,
    val discardChangesDialogTitle: String,
    val discardChangesDialogMessage: String,
    val discardChangesConfirmButton: String,
    val keepEditingButton: String,

    // 7. Empty States, Sheet Pengikut/Mengikuti & Aksi Feed Profil (persiapan Kloter 16–18)
    val emptyPostsMessage: String,
    val emptyTaggedPostsMessage: String,
    val emptyPhotosMessage: String,
    val emptyFollowersMessage: String,
    val emptyFollowingMessage: String,
    val userNotFoundMessage: String,
    val followersSheetTitle: String,
    val followingSheetTitle: String,
    val profileLoadErrorTitle: String,
    val ownProfileLoadErrorMessage: String,
    val otherProfileLoadErrorMessage: String,
    val updateDataErrorTitle: String,
    val signInToFollowError: String,
    val postOptionsDesc: String,
    val menuEditCaption: String,
    val menuCopyCaption: String,
    val menuDeletePost: String,
    val menuReportPost: String,
    val captionLabel: String,
    val captionCopiedToast: String,
    val sharePostChooserTitle: String,
    val reportRecordedFallback: String,
    val deletePostDialogTitle: String,
    val deletePostDialogMessage: String,
    val postPhotoByAuthorDescTemplate: String,
    val postPhotoLoadFailed: String,
    val actionCommentDesc: String,
    val actionLikeDesc: String,
    val actionShareDesc: String,

    // 8. Redesign Profile Ala IG, Business Dashboard Strip & Share Profile (Fase 3.1)
    val tabPhotosLabel: String,
    val tabFeedLabel: String,
    val tabTagLabel: String,
    val businessDashboardTitle: String,
    val businessDashboardEmptySubtitle: String,
    val businessDashboardSingleVenueTemplate: String,
    val businessDashboardPluralVenueTemplate: String,
    val shareProfileChooserTitle: String,
    val shareProfileTextTemplate: String,

    // 9. Halaman Daftar Pengikut & Mengikuti (FollowListScreen - Fase 3.4)
    val followListSearchPlaceholder: String,
    val followListSearchDesc: String,
    val followListEmptySearchTemplate: String,
    val followListLoadError: String,
    val followListResetSearch: String,
    val followListYouBadge: String,
) {
    fun usernameTakenError(username: String): String =
        String.format(Locale.ROOT, usernameTakenTemplate, username)

    fun errorDisplayNameTooLong(maxLength: Int): String =
        String.format(Locale.ROOT, errorDisplayNameTooLongTemplate, maxLength)

    fun errorUsernameTooShort(minLength: Int): String =
        String.format(Locale.ROOT, errorUsernameTooShortTemplate, minLength)

    fun errorUsernameTooLong(maxLength: Int): String =
        String.format(Locale.ROOT, errorUsernameTooLongTemplate, maxLength)

    fun postPhotoByAuthorDesc(authorName: String): String =
        String.format(Locale.ROOT, postPhotoByAuthorDescTemplate, authorName)

    fun businessDashboardVenueSummary(count: Int): String = when {
        count <= 0 -> businessDashboardEmptySubtitle
        count == 1 -> String.format(Locale.ROOT, businessDashboardSingleVenueTemplate, count)
        else -> String.format(Locale.ROOT, businessDashboardPluralVenueTemplate, count)
    }

    fun shareProfileText(displayName: String, usernameHandle: String): String {
        val cleanName = displayName.trim().ifEmpty { defaultUserName }
        val cleanHandle = usernameHandle.trim().let {
            if (it.isEmpty() || it.startsWith("@")) it else "@$it"
        }
        return String.format(Locale.ROOT, shareProfileTextTemplate, cleanName, cleanHandle)
    }

    fun followListEmptySearch(query: String): String =
        String.format(Locale.ROOT, followListEmptySearchTemplate, query.trim())
}

val ProfileStringsId = ProfileStrings(
    // 1. AccountSettingsScreen
    accountSettingsTitle = "Pengaturan Akun",
    changeEmailTitle = "Ganti Email",
    changePasswordTitle = "Ganti Password",
    logoutButton = "Keluar Akun",
    switchedToBusinessToast = "Berhasil beralih ke Akun Bisnis",
    switchedToMemberToast = "Berhasil kembali ke Akun Biasa",
    businessNameRequestSubmittedToast = "Pengajuan ubah nama bisnis dikirim ke Admin",

    // 2. LogoutConfirmationDialog
    logoutIllustrationDesc = "Ilustrasi Keluar",
    logoutDialogTitle = "Keluar?",
    logoutDialogMessage = "apakah anda yakin ingin keluar dari akun?",
    logoutDialogCancel = "Kembali",
    logoutDialogConfirm = "Yakin",

    // 3. Kebijakan Nama Tampilan & Username
    usernameTakenTemplate = "Username @%s sudah digunakan.",
    errorDisplayNameEmpty = "Nama tampilan tidak boleh kosong.",
    errorDisplayNameTooLongTemplate = "Nama tampilan maksimal %d karakter.",
    errorUsernameEmpty = "Username tidak boleh kosong.",
    errorUsernameTooShortTemplate = "Username minimal %d karakter.",
    errorUsernameTooLongTemplate = "Username maksimal %d karakter.",
    errorUsernameInvalidChars = "Username hanya boleh huruf kecil, angka, titik (.), atau underscore (_) tanpa spasi.",
    errorUsernameDotEdges = "Username tidak boleh diawali atau diakhiri dengan titik (.).",
    errorUsernameConsecutiveDots = "Username tidak boleh mengandung dua titik berurutan (..).",
    errorUsernameReserved = "Username ini tidak dapat digunakan.",

    // 4. Store Profil & Sosial
    defaultUserName = "Pengguna",
    errorCheckUsernameFailed = "Gagal memeriksa ketersediaan username.",
    noCaptionFallback = "(Tanpa caption)",
    timeJustNowFallback = "Baru saja",
    errorSetupProfileFailed = "Gagal menyiapkan profil pengguna.",
    errorProfileRulesDenied = "Perubahan profil ditolak oleh Firestore Rules. Pastikan aturan koleksi users & usernames terbaru sudah dipublikasikan.",
    errorSaveProfileFailed = "Gagal menyimpan perubahan profil ke Firestore.",
    errorCannotFollowAccount = "Akun ini belum dapat diikuti.",
    errorFollowRulesDenied = "Izin update pengikut ditolak oleh Firestore Rules. Publikasikan aturan Firestore terbaru lalu coba lagi.",
    errorUpdateFollowFailed = "Gagal memperbarui status mengikuti.",
    errorInvalidPostId = "ID postingan tidak valid.",
    errorDeletePostRulesDenied = "Hapus postingan ditolak oleh Firestore Rules. Pastikan aturan delete pada koleksi posts sudah dipublikasikan.",
    errorDeletePostFailed = "Gagal menghapus postingan.",
    errorPostCaptionEmpty = "Caption postingan tidak boleh kosong.",
    errorEditPostRulesDenied = "Edit postingan ditolak oleh Firestore Rules. Pastikan aturan update pada koleksi posts sudah dipublikasikan.",
    errorUpdatePostCaptionFailed = "Gagal memperbarui caption postingan.",

    // 5. Header, Statistik, Tab & Tombol Aksi Profil
    statPostsLabel = "Postingan",
    statFollowersLabel = "Pengikut",
    statFollowingLabel = "Mengikuti",
    tabFeedDesc = "Postingan",
    tabGridDesc = "Galeri",
    tabTaggedDesc = "Ditandai",
    editProfileButton = "Edit Profil",
    shareProfileButton = "Bagikan Profil",
    settingsButton = "Pengaturan",
    followButton = "Ikuti",
    followingButton = "Mengikuti",
    messageButton = "Pesan",
    sendMessageButton = "Kirim Pesan",
    shareButton = "Bagikan",
    profilePhotoDesc = "Foto profil",
    avatarDesc = "Avatar",
    menuDesc = "Menu",
    adminDashboardDesc = "Dashboard Laporan",
    adminBusinessNameRequestsDesc = "Permintaan Ubah Nama Bisnis",

    // 6. Form & Dialog Edit Profil
    editProfileTitle = "Edit Profil",
    editPhotoButton = "Edit Foto",
    changePhotoButton = "Ubah Foto Profil",
    displayNameLabel = "Nama Lengkap",
    displayNamePlaceholder = "Masukkan nama lengkap",
    displayNameHelper = "1–50 karakter, boleh spasi & huruf besar/kecil",
    usernameLabel = "Username",
    usernamePlaceholder = "username",
    usernameHelper = "Unik global • 3–24 karakter (a-z, 0-9, titik, atau underscore)",
    usernameCheckingStatus = "Memeriksa...",
    usernameAvailableStatus = "Username tersedia",
    usernameTakenStatus = "Username sudah digunakan",
    usernameRuleInfo = "Username harus unik global dan hanya boleh berisi huruf kecil, angka, titik (.), atau underscore (_).",
    bioLabel = "Bio profil",
    bioPlaceholder = "Ceritakan singkat tentang aktivitas olahragamu",
    saveChangesButton = "Simpan Perubahan",
    savingChangesLabel = "Menyimpan...",
    profileUpdatedToast = "Profil berhasil diperbarui",
    profileUpdateFailedToast = "Gagal memperbarui profil",
    discardChangesDialogTitle = "Buang perubahan?",
    discardChangesDialogMessage = "Perubahan yang belum disimpan akan hilang.",
    discardChangesConfirmButton = "Buang",
    keepEditingButton = "Lanjut Edit",

    // 7. Empty States, Sheet Pengikut/Mengikuti & Aksi Feed Profil
    emptyPostsMessage = "Belum ada postingan",
    emptyTaggedPostsMessage = "Tidak ada postingan yang ditandai",
    emptyPhotosMessage = "Belum ada foto",
    emptyFollowersMessage = "Belum ada pengikut",
    emptyFollowingMessage = "Belum mengikuti siapa pun",
    userNotFoundMessage = "Pengguna tidak ditemukan",
    followersSheetTitle = "Pengikut",
    followingSheetTitle = "Mengikuti",
    profileLoadErrorTitle = "Profil belum dapat dimuat",
    ownProfileLoadErrorMessage = "Data profil terbaru belum tersedia. Nama akun dari Firebase Authentication digunakan jika data profil belum pernah dimuat.",
    otherProfileLoadErrorMessage = "Data profil pengguna belum tersedia. Periksa koneksi internet lalu coba lagi.",
    updateDataErrorTitle = "Gagal memperbarui data",
    signInToFollowError = "Silakan masuk untuk mengikuti akun ini.",
    postOptionsDesc = "Opsi postingan",
    menuEditCaption = "Edit Caption",
    menuCopyCaption = "Salin Caption",
    menuDeletePost = "Hapus Postingan",
    menuReportPost = "Laporkan Postingan",
    captionLabel = "Caption",
    captionCopiedToast = "Caption disalin",
    sharePostChooserTitle = "Bagikan postingan",
    reportRecordedFallback = "Terima kasih, laporan untuk postingan ini telah dicatat.",
    deletePostDialogTitle = "Hapus Postingan?",
    deletePostDialogMessage = "Postingan ini akan dihapus secara permanen dan tidak dapat dikembalikan.",
    postPhotoByAuthorDescTemplate = "Foto postingan oleh %s",
    postPhotoLoadFailed = "Foto gagal dimuat",
    actionCommentDesc = "Komentar",
    actionLikeDesc = "Suka",
    actionShareDesc = "Bagikan",

    // 8. Redesign Profile Ala IG, Business Dashboard Strip & Share Profile (Fase 3.1)
    tabPhotosLabel = "Foto",
    tabFeedLabel = "Feed",
    tabTagLabel = "Ditandai",
    businessDashboardTitle = "Dashboard Bisnis",
    businessDashboardEmptySubtitle = "Kelola lokasi bisnismu",
    businessDashboardSingleVenueTemplate = "%d lokasi dikelola",
    businessDashboardPluralVenueTemplate = "%d lokasi dikelola",
    shareProfileChooserTitle = "Bagikan Profil",
    shareProfileTextTemplate = "Lihat profil %1\$s (%2\$s) di OlahragaKuy!",

    // 9. Halaman Daftar Pengikut & Mengikuti (FollowListScreen - Fase 3.4)
    followListSearchPlaceholder = "Cari nama atau @username",
    followListSearchDesc = "Cari akun",
    followListEmptySearchTemplate = "Tidak ada akun untuk \"%s\"",
    followListLoadError = "Gagal memuat daftar akun.",
    followListResetSearch = "Reset pencarian",
    followListYouBadge = "Anda",
)

val ProfileStringsEn = ProfileStrings(
    // 1. AccountSettingsScreen
    accountSettingsTitle = "Account Settings",
    changeEmailTitle = "Change Email",
    changePasswordTitle = "Change Password",
    logoutButton = "Log Out",
    switchedToBusinessToast = "Successfully switched to Business Account",
    switchedToMemberToast = "Successfully switched back to Regular Account",
    businessNameRequestSubmittedToast = "Business name change request sent to Admin",

    // 2. LogoutConfirmationDialog
    logoutIllustrationDesc = "Log Out Illustration",
    logoutDialogTitle = "Log Out?",
    logoutDialogMessage = "Are you sure you want to log out of your account?",
    logoutDialogCancel = "Back",
    logoutDialogConfirm = "Log Out",

    // 3. Kebijakan Nama Tampilan & Username
    usernameTakenTemplate = "Username @%s is already taken.",
    errorDisplayNameEmpty = "Display name cannot be empty.",
    errorDisplayNameTooLongTemplate = "Display name can be at most %d characters.",
    errorUsernameEmpty = "Username cannot be empty.",
    errorUsernameTooShortTemplate = "Username must be at least %d characters.",
    errorUsernameTooLongTemplate = "Username can be at most %d characters.",
    errorUsernameInvalidChars = "Username can only contain lowercase letters, numbers, dots (.), or underscores (_) with no spaces.",
    errorUsernameDotEdges = "Username cannot start or end with a dot (.).",
    errorUsernameConsecutiveDots = "Username cannot contain consecutive dots (..).",
    errorUsernameReserved = "This username is reserved and cannot be used.",

    // 4. Store Profil & Sosial
    defaultUserName = "User",
    errorCheckUsernameFailed = "Failed to check username availability.",
    noCaptionFallback = "(No caption)",
    timeJustNowFallback = "Just now",
    errorSetupProfileFailed = "Failed to set up user profile.",
    errorProfileRulesDenied = "Profile update was denied by Firestore Rules. Make sure the latest users & usernames collection rules are published.",
    errorSaveProfileFailed = "Failed to save profile changes to Firestore.",
    errorCannotFollowAccount = "This account cannot be followed yet.",
    errorFollowRulesDenied = "Follower update was denied by Firestore Rules. Publish the latest Firestore rules and try again.",
    errorUpdateFollowFailed = "Failed to update follow status.",
    errorInvalidPostId = "Invalid post ID.",
    errorDeletePostRulesDenied = "Deleting post was denied by Firestore Rules. Make sure delete rules for the posts collection are published.",
    errorDeletePostFailed = "Failed to delete post.",
    errorPostCaptionEmpty = "Post caption cannot be empty.",
    errorEditPostRulesDenied = "Editing post was denied by Firestore Rules. Make sure update rules for the posts collection are published.",
    errorUpdatePostCaptionFailed = "Failed to update post caption.",

    // 5. Header, Statistik, Tab & Tombol Aksi Profil
    statPostsLabel = "Posts",
    statFollowersLabel = "Followers",
    statFollowingLabel = "Following",
    tabFeedDesc = "Posts",
    tabGridDesc = "Grid",
    tabTaggedDesc = "Tagged",
    editProfileButton = "Edit Profile",
    shareProfileButton = "Share Profile",
    settingsButton = "Settings",
    followButton = "Follow",
    followingButton = "Following",
    messageButton = "Message",
    sendMessageButton = "Send Message",
    shareButton = "Share",
    profilePhotoDesc = "Profile photo",
    avatarDesc = "Avatar",
    menuDesc = "Menu",
    adminDashboardDesc = "Report Dashboard",
    adminBusinessNameRequestsDesc = "Business Name Change Requests",

    // 6. Form & Dialog Edit Profil
    editProfileTitle = "Edit Profile",
    editPhotoButton = "Edit Photo",
    changePhotoButton = "Change Profile Photo",
    displayNameLabel = "Full Name",
    displayNamePlaceholder = "Enter full name",
    displayNameHelper = "1–50 characters, spaces & uppercase/lowercase allowed",
    usernameLabel = "Username",
    usernamePlaceholder = "username",
    usernameHelper = "Globally unique • 3–24 characters (a-z, 0-9, dot, or underscore)",
    usernameCheckingStatus = "Checking...",
    usernameAvailableStatus = "Username is available",
    usernameTakenStatus = "Username is already taken",
    usernameRuleInfo = "Username must be globally unique and can only contain lowercase letters, numbers, dots (.), or underscores (_).",
    bioLabel = "Profile bio",
    bioPlaceholder = "Tell a bit about your fitness journey",
    saveChangesButton = "Save Changes",
    savingChangesLabel = "Saving...",
    profileUpdatedToast = "Profile updated successfully",
    profileUpdateFailedToast = "Failed to update profile",
    discardChangesDialogTitle = "Discard changes?",
    discardChangesDialogMessage = "Unsaved changes will be lost.",
    discardChangesConfirmButton = "Discard",
    keepEditingButton = "Keep Editing",

    // 7. Empty States, Sheet Pengikut/Mengikuti & Aksi Feed Profil
    emptyPostsMessage = "No posts yet",
    emptyTaggedPostsMessage = "No tagged posts yet",
    emptyPhotosMessage = "No photos yet",
    emptyFollowersMessage = "No followers yet",
    emptyFollowingMessage = "Not following anyone yet",
    userNotFoundMessage = "User not found",
    followersSheetTitle = "Followers",
    followingSheetTitle = "Following",
    profileLoadErrorTitle = "Unable to load profile",
    ownProfileLoadErrorMessage = "Latest profile data is not available yet. Your Firebase Authentication name is used if profile data has not been loaded before.",
    otherProfileLoadErrorMessage = "User profile data is not available yet. Please check your internet connection and try again.",
    updateDataErrorTitle = "Failed to update data",
    signInToFollowError = "Please sign in to follow this account.",
    postOptionsDesc = "Post options",
    menuEditCaption = "Edit Caption",
    menuCopyCaption = "Copy Caption",
    menuDeletePost = "Delete Post",
    menuReportPost = "Report Post",
    captionLabel = "Caption",
    captionCopiedToast = "Caption copied",
    sharePostChooserTitle = "Share post",
    reportRecordedFallback = "Thank you, your report for this post has been recorded.",
    deletePostDialogTitle = "Delete Post?",
    deletePostDialogMessage = "This post will be permanently deleted and cannot be undone.",
    postPhotoByAuthorDescTemplate = "Post photo by %s",
    postPhotoLoadFailed = "Failed to load photo",
    actionCommentDesc = "Comment",
    actionLikeDesc = "Like",
    actionShareDesc = "Share",

    // 8. Redesign Profile Ala IG, Business Dashboard Strip & Share Profile (Fase 3.1)
    tabPhotosLabel = "Photos",
    tabFeedLabel = "Feed",
    tabTagLabel = "Tagged",
    businessDashboardTitle = "Business Dashboard",
    businessDashboardEmptySubtitle = "Manage your business venues",
    businessDashboardSingleVenueTemplate = "%d managed venue",
    businessDashboardPluralVenueTemplate = "%d managed venues",
    shareProfileChooserTitle = "Share Profile",
    shareProfileTextTemplate = "Check out %1\$s (%2\$s) on OlahragaKuy!",

    // 9. Halaman Daftar Pengikut & Mengikuti (FollowListScreen - Fase 3.4)
    followListSearchPlaceholder = "Search name or @username",
    followListSearchDesc = "Search accounts",
    followListEmptySearchTemplate = "No accounts found for \"%s\"",
    followListLoadError = "Failed to load account list.",
    followListResetSearch = "Reset search",
    followListYouBadge = "You",
)

val AppStrings.profile: ProfileStrings
    get() = if (language == AppLanguage.EN) ProfileStringsEn else ProfileStringsId

/**
 * Kamus pengaturan dan fitur khusus Admin (ID ↔ EN).
 */
data class AdminStrings(
    val adminSettingsTitle: String,
    val historyActionTitle: String,
)

val AdminStringsId = AdminStrings(
    adminSettingsTitle = "Pengaturan Admin",
    historyActionTitle = "History Action",
)

val AdminStringsEn = AdminStrings(
    adminSettingsTitle = "Admin Settings",
    historyActionTitle = "Action History",
)

val AppStrings.admin: AdminStrings
    get() = if (language == AppLanguage.EN) AdminStringsEn else AdminStringsId

/**
 * Kamus khusus moderasi laporan Admin, dialog pelaporan konten, dashboard laporan,
 * detail laporan, serta riwayat tindakan Admin (ID ↔ EN).
 * Dipisahkan dari [ProfileStrings] agar jumlah parameter konstruktor tetap jauh di bawah batas 255 JVM.
 */
data class AdminReportStrings(
    // 1. Peran & Fallback Umum Admin
    val defaultUserFallback: String,
    val defaultAdminFallback: String,
    val defaultAdminActorBrand: String,
    val noAdditionalDescriptionFallback: String,
    val defaultWarningTitle: String,
    val actionErrorDialogTitle: String,

    // 2. Tipe & Kategori Laporan Kanonis (ID ↔ EN)
    val typePost: String,
    val typeComment: String,
    val typeLocation: String,
    val typeAccount: String,
    val categoryViolenceHate: String,
    val categoryIllegalActivity: String,
    val categoryHoaxMisinfo: String,
    val categoryFraudSpam: String,
    val categoryCopyright: String,
    val postReasonSpam: String,
    val postReasonHarassment: String,
    val postReasonBodyShaming: String,
    val postReasonMisinformation: String,
    val postReasonPrivacy: String,
    val postReasonInappropriate: String,
    val postReasonOther: String,

    // 3. Label Aksi Moderasi (AdminReportRepository & History)
    val actionRemovedPost: String,
    val actionRemovedComment: String,
    val actionRemovedLocation: String,
    val actionRemovedAccount: String,
    val actionWarningSent: String,
    val actionIgnoredReport: String,
    val actionHandledFallback: String,

    // 4. Notifikasi & Error Repositori Laporan Admin
    val reportSubmittedTitle: String,
    val reportSubmittedNotifBodyTemplate: String,
    val errPermissionDeniedAdmin: String,
    val errSelfModeration: String,
    val errLoadReports: String,
    val errLoadHistory: String,
    val errSignInToReport: String,
    val errSubmitReportServer: String,
    val errAdminSessionExpired: String,
    val errIgnoreReport: String,
    val errDeleteReportedPost: String,
    val errSendWarning: String,
    val errPermanentDeleteHistory: String,
    val errRestoreHistory: String,
    val errMissingReportedUserId: String,
    val errTargetUserNotFoundTemplate: String,
    val errFindTargetUser: String,

    // 5. Dialog Pelaporan Postingan (ReportPostDialog)
    val reportDialogTitle: String,
    val reportDialogPromptTemplate: String,
    val reportDialogDescriptionLabel: String,
    val reportDialogSubmitButton: String,
    val reportSubmittedIconDesc: String,
    val reportSubmittedBodyTemplate: String,
    val reportCategoryPrefixTemplate: String,

    // 6. Dashboard Laporan Admin (AdminDashboardReportScreen)
    val dashboardTitle: String,
    val searchReportsPlaceholder: String,
    val filterChipLabel: String,
    val allCategoriesLabel: String,
    val selectedCategoriesCountTemplate: String,
    val lastHourLabel: String,
    val removeFilterDescTemplate: String,
    val filterSectionTypeTitle: String,
    val filterSectionCategoryTitle: String,
    val filterSectionTimeTitle: String,
    val filterSelectAll: String,
    val applyFilterButton: String,
    val loadReportsErrorTitle: String,
    val emptyReportsTitle: String,
    val emptyReportsBody: String,
    val emptyFilteredReportsTitle: String,
    val emptyFilteredReportsBody: String,
    val reportedByTemplate: String,
    val cardReportCategoryTemplate: String,
    val cardReportDateTemplate: String,
    val viewReportDetailDesc: String,
    val reportedContentThumbnailDesc: String,
    val feedbackReportIgnoredTemplate: String,
    val feedbackPostDeletedTemplate: String,
    val feedbackWarningSentTemplate: String,

    // 7. Detail Laporan & Overlay Moderasi (AdminReportDetailScreen)
    val detailReportTitle: String,
    val detailLabelReporter: String,
    val detailLabelReportDate: String,
    val detailLabelReportCategory: String,
    val detailLabelDescription: String,
    val ignoreButton: String,
    val takeActionButton: String,
    val actionDeletePost: String,
    val actionGiveWarning: String,
    val confirmDeleteTitle: String,
    val warningCardTitle: String,
    val warningDescriptionPlaceholder: String,

    // 8. Riwayat Aksi & Detail Riwayat (AdminHistoryActionScreen & AdminHistoryActionDetailScreen)
    val searchHistoryPlaceholder: String,
    val historyFilterAll: String,
    val historyFilterDeleted: String,
    val historyFilterWarned: String,
    val historyFilterIgnored: String,
    val loadHistoryErrorTitle: String,
    val emptyHistoryTitle: String,
    val emptyHistoryBody: String,
    val emptyFilteredHistoryTitle: String,
    val emptyFilteredHistoryBody: String,
    val historyByAdminTemplate: String,
    val viewHistoryDetailDesc: String,
    val historyThumbnailDesc: String,
    val feedbackHistoryDeletedTemplate: String,
    val feedbackHistoryRestoredTemplate: String,
    val detailActionTitle: String,
    val detailLabelAction: String,
    val detailLabelAdmin: String,
    val detailLabelActionDate: String,
    val detailLabelWarningTitle: String,
    val detailLabelWarningDescription: String,
    val permanentDeleteButton: String,
    val restoreButton: String,
    val confirmPermanentDeleteTitle: String,
    val confirmPermanentDeleteMessage: String,
    val confirmRestoreTitle: String,
    val confirmRestoreMessage: String,
) {
    fun formatReportSubmittedNotifBody(reportedUsername: String, category: String): String =
        String.format(Locale.ROOT, reportSubmittedNotifBodyTemplate, reportedUsername, category)

    fun formatTargetUserNotFound(username: String): String =
        String.format(Locale.ROOT, errTargetUserNotFoundTemplate, username)

    fun formatReportDialogPrompt(reportedUsername: String): String =
        String.format(Locale.ROOT, reportDialogPromptTemplate, reportedUsername)

    fun formatReportSubmittedBody(reportedUsername: String): String =
        String.format(Locale.ROOT, reportSubmittedBodyTemplate, reportedUsername)

    fun formatReportCategoryPrefix(category: String): String =
        String.format(Locale.ROOT, reportCategoryPrefixTemplate, category)

    fun formatSelectedCategoriesCount(count: Int): String =
        String.format(Locale.ROOT, selectedCategoriesCountTemplate, count)

    fun formatRemoveFilterDesc(label: String): String =
        String.format(Locale.ROOT, removeFilterDescTemplate, label)

    fun formatReportedBy(reporterUsername: String): String =
        String.format(Locale.ROOT, reportedByTemplate, reporterUsername)

    fun formatCardReportCategory(category: String): String =
        String.format(Locale.ROOT, cardReportCategoryTemplate, category)

    fun formatCardReportDate(date: String): String =
        String.format(Locale.ROOT, cardReportDateTemplate, date)

    fun formatFeedbackReportIgnored(username: String): String =
        String.format(Locale.ROOT, feedbackReportIgnoredTemplate, username)

    fun formatFeedbackPostDeleted(username: String): String =
        String.format(Locale.ROOT, feedbackPostDeletedTemplate, username)

    fun formatFeedbackWarningSent(title: String, username: String): String =
        String.format(Locale.ROOT, feedbackWarningSentTemplate, title, username)

    fun formatHistoryByAdmin(adminName: String): String =
        String.format(Locale.ROOT, historyByAdminTemplate, adminName)

    fun formatFeedbackHistoryDeleted(username: String): String =
        String.format(Locale.ROOT, feedbackHistoryDeletedTemplate, username)

    fun formatFeedbackHistoryRestored(username: String): String =
        String.format(Locale.ROOT, feedbackHistoryRestoredTemplate, username)

    /**
     * Memetakan kategori laporan kanonis Firestore (baik dari `DefaultAdminReportCategories`
     * maupun `PostReportReason.label`) ke label tampilan sesuai bahasa aktif,
     * dengan fallback aman ke nilai asli bila kategori bersifat kustom.
     */
    fun localizeReportCategory(canonical: String): String {
        val normalized = canonical.trim().lowercase(Locale.ROOT)
        return when (normalized) {
            "kekerasan, kebencian atau eksploitasi",
            "violence, hate speech, or exploitation",
            -> categoryViolenceHate

            "aktivitas ilegal",
            "illegal activity",
            -> categoryIllegalActivity

            "hoax atau informasi palsu",
            "hoax or false information",
            -> categoryHoaxMisinfo

            "penipuan, penggelapan atau spam",
            "fraud, scam, or spam",
            -> categoryFraudSpam

            "pelanggaran hak cipta",
            "copyright infringement",
            -> categoryCopyright

            "spam atau promosi berlebihan",
            "spam or excessive promotion",
            -> postReasonSpam

            "perundungan, ejekan, atau bahasa kasar",
            "bullying, mockery, or abusive language",
            -> postReasonHarassment

            "body shaming atau merendahkan pemula",
            "body shaming or belittling beginners",
            -> postReasonBodyShaming

            "info olahraga/kesehatan menyesatkan",
            "misleading fitness or health information",
            -> postReasonMisinformation

            "membagikan privasi atau lokasi tanpa izin",
            "sharing private info or location without consent",
            -> postReasonPrivacy

            "konten tidak pantas",
            "inappropriate content",
            -> postReasonInappropriate

            "lainnya",
            "other",
            -> postReasonOther

            else -> canonical
        }
    }
}

val AdminReportStringsId = AdminReportStrings(
    // 1. Peran & Fallback Umum Admin
    defaultUserFallback = "Pengguna",
    defaultAdminFallback = "Admin",
    defaultAdminActorBrand = "Admin OlahragaKuy",
    noAdditionalDescriptionFallback = "Tidak ada deskripsi tambahan.",
    defaultWarningTitle = "Notifikasi Warning",
    actionErrorDialogTitle = "Gagal memproses tindakan",

    // 2. Tipe & Kategori Laporan Kanonis
    typePost = "Postingan",
    typeComment = "Komentar",
    typeLocation = "Lokasi",
    typeAccount = "Akun",
    categoryViolenceHate = "Kekerasan, kebencian atau eksploitasi",
    categoryIllegalActivity = "Aktivitas ilegal",
    categoryHoaxMisinfo = "Hoax atau informasi palsu",
    categoryFraudSpam = "Penipuan, penggelapan atau spam",
    categoryCopyright = "Pelanggaran hak cipta",
    postReasonSpam = "Spam atau promosi berlebihan",
    postReasonHarassment = "Perundungan, ejekan, atau bahasa kasar",
    postReasonBodyShaming = "Body shaming atau merendahkan pemula",
    postReasonMisinformation = "Info olahraga/kesehatan menyesatkan",
    postReasonPrivacy = "Membagikan privasi atau lokasi tanpa izin",
    postReasonInappropriate = "Konten tidak pantas",
    postReasonOther = "Lainnya",

    // 3. Label Aksi Moderasi
    actionRemovedPost = "Postingan Dihapus",
    actionRemovedComment = "Komentar Dihapus",
    actionRemovedLocation = "Lokasi Dihapus",
    actionRemovedAccount = "Akun Dihapus",
    actionWarningSent = "Peringatan Dikirim",
    actionIgnoredReport = "Laporan Diabaikan",
    actionHandledFallback = "Ditangani",

    // 4. Notifikasi & Error Repositori Laporan Admin
    reportSubmittedTitle = "Laporan Berhasil Dikirim",
    reportSubmittedNotifBodyTemplate = "Laporanmu terhadap postingan @%1\$s (%2\$s) telah diterima dan akan segera ditinjau serta ditindaklanjuti oleh Admin.",
    errPermissionDeniedAdmin = "Akses ditolak oleh Firestore. Pastikan akun memiliki role 'admin' dan Firestore Rules terbaru sudah dipublikasikan.",
    errSelfModeration = "Anda tidak dapat menindak laporan terhadap akun atau postingan Anda sendiri. Laporan ini hanya dapat ditinjau oleh admin lain.",
    errLoadReports = "Gagal memuat daftar laporan.",
    errLoadHistory = "Gagal memuat riwayat aksi admin.",
    errSignInToReport = "Silakan masuk terlebih dahulu untuk melaporkan postingan.",
    errSubmitReportServer = "Gagal mengirim laporan ke server.",
    errAdminSessionExpired = "Sesi admin tidak ditemukan. Silakan masuk kembali.",
    errIgnoreReport = "Gagal mengabaikan laporan.",
    errDeleteReportedPost = "Gagal menghapus postingan yang dilaporkan.",
    errSendWarning = "Gagal mengirim notifikasi peringatan.",
    errPermanentDeleteHistory = "Gagal menghapus riwayat secara permanen.",
    errRestoreHistory = "Gagal memulihkan tindakan admin.",
    errMissingReportedUserId = "Akun pengguna yang dilaporkan tidak memiliki ID tujuan.",
    errTargetUserNotFoundTemplate = "Akun @%s tidak ditemukan di database untuk menerima peringatan.",
    errFindTargetUser = "Gagal mencari akun tujuan peringatan.",

    // 5. Dialog Pelaporan Postingan
    reportDialogTitle = "Laporkan Postingan",
    reportDialogPromptTemplate = "Pilih alasan pelaporan untuk postingan @%s:",
    reportDialogDescriptionLabel = "Deskripsi tambahan (opsional)",
    reportDialogSubmitButton = "Kirim Laporan",
    reportSubmittedIconDesc = "Laporan terkirim",
    reportSubmittedBodyTemplate = "Terima kasih telah membantu menjaga komunitas tetap aman dan suportif. Laporanmu terhadap postingan @%s telah diterima dan akan segera ditinjau serta ditindaklanjuti oleh Admin.",
    reportCategoryPrefixTemplate = "Kategori: %s",

    // 6. Dashboard Laporan Admin
    dashboardTitle = "Dashboard Laporan",
    searchReportsPlaceholder = "Cari..",
    filterChipLabel = "Filter",
    allCategoriesLabel = "Semua Kategori",
    selectedCategoriesCountTemplate = "%d Kategori",
    lastHourLabel = "1 Jam terakhir",
    removeFilterDescTemplate = "Hapus filter %s",
    filterSectionTypeTitle = "Jenis Laporan",
    filterSectionCategoryTitle = "Kategori Laporan",
    filterSectionTimeTitle = "Waktu Laporan",
    filterSelectAll = "Pilih Semua",
    applyFilterButton = "Terapkan Filter",
    loadReportsErrorTitle = "Gagal memuat laporan",
    emptyReportsTitle = "Belum ada laporan masuk",
    emptyReportsBody = "Semua laporan pending sudah selesai ditangani.",
    emptyFilteredReportsTitle = "Tidak ada laporan yang cocok",
    emptyFilteredReportsBody = "Coba ubah kata kunci pencarian atau filter aktif.",
    reportedByTemplate = "Dilaporkan oleh: @%s",
    cardReportCategoryTemplate = "Jenis Laporan: %s",
    cardReportDateTemplate = "Tanggal Laporan: %s",
    viewReportDetailDesc = "Lihat detail laporan",
    reportedContentThumbnailDesc = "Cuplikan konten dilaporkan",
    feedbackReportIgnoredTemplate = "Laporan terhadap @%s diabaikan",
    feedbackPostDeletedTemplate = "Postingan @%s berhasil dihapus",
    feedbackWarningSentTemplate = "Peringatan \"%1\$s\" dikirim ke @%2\$s",

    // 7. Detail Laporan & Overlay Moderasi
    detailReportTitle = "Detail Laporan",
    detailLabelReporter = "Pelapor",
    detailLabelReportDate = "Tanggal laporan",
    detailLabelReportCategory = "Jenis laporan",
    detailLabelDescription = "Deskripsi",
    ignoreButton = "Abaikan",
    takeActionButton = "Tindakan",
    actionDeletePost = "Hapus Postingan",
    actionGiveWarning = "Beri Peringatan",
    confirmDeleteTitle = "Yakin ingin menghapus?",
    warningCardTitle = "Notifikasi Warning",
    warningDescriptionPlaceholder = "Tulis deskripsi peringatan di sini...",

    // 8. Riwayat Aksi & Detail Riwayat
    searchHistoryPlaceholder = "Cari riwayat aksi..",
    historyFilterAll = "Semua",
    historyFilterDeleted = "Dihapus",
    historyFilterWarned = "Peringatan",
    historyFilterIgnored = "Diabaikan",
    loadHistoryErrorTitle = "Gagal memuat riwayat aksi",
    emptyHistoryTitle = "Belum ada riwayat tindakan",
    emptyHistoryBody = "Riwayat moderasi dari seluruh admin akan muncul di sini.",
    emptyFilteredHistoryTitle = "Tidak ada riwayat yang cocok",
    emptyFilteredHistoryBody = "Coba ubah kata kunci pencarian atau filter status.",
    historyByAdminTemplate = "oleh @%s",
    viewHistoryDetailDesc = "Lihat detail riwayat",
    historyThumbnailDesc = "Cuplikan konten riwayat",
    feedbackHistoryDeletedTemplate = "Riwayat tindakan @%s dihapus permanen",
    feedbackHistoryRestoredTemplate = "Tindakan terhadap @%s berhasil dipulihkan",
    detailActionTitle = "Detail Tindakan",
    detailLabelAction = "Tindakan",
    detailLabelAdmin = "Admin",
    detailLabelActionDate = "Tanggal tindakan",
    detailLabelWarningTitle = "Judul peringatan",
    detailLabelWarningDescription = "Isi peringatan",
    permanentDeleteButton = "Hapus Permanen",
    restoreButton = "Pulihkan",
    confirmPermanentDeleteTitle = "Hapus Permanen?",
    confirmPermanentDeleteMessage = "Riwayat tindakan ini akan dihapus permanen dan tidak dapat dipulihkan lagi.",
    confirmRestoreTitle = "Pulihkan Tindakan?",
    confirmRestoreMessage = "Laporan akan dikembalikan ke Dashboard Report dengan status pending.",
)

val AdminReportStringsEn = AdminReportStrings(
    // 1. Peran & Fallback Umum Admin
    defaultUserFallback = "User",
    defaultAdminFallback = "Admin",
    defaultAdminActorBrand = "OlahragaKuy Admin",
    noAdditionalDescriptionFallback = "No additional description.",
    defaultWarningTitle = "Warning Notification",
    actionErrorDialogTitle = "Failed to process action",

    // 2. Tipe & Kategori Laporan Kanonis
    typePost = "Post",
    typeComment = "Comment",
    typeLocation = "Location",
    typeAccount = "Account",
    categoryViolenceHate = "Violence, hate speech, or exploitation",
    categoryIllegalActivity = "Illegal activity",
    categoryHoaxMisinfo = "Hoax or false information",
    categoryFraudSpam = "Fraud, scam, or spam",
    categoryCopyright = "Copyright infringement",
    postReasonSpam = "Spam or excessive promotion",
    postReasonHarassment = "Bullying, mockery, or abusive language",
    postReasonBodyShaming = "Body shaming or belittling beginners",
    postReasonMisinformation = "Misleading fitness or health information",
    postReasonPrivacy = "Sharing private info or location without consent",
    postReasonInappropriate = "Inappropriate content",
    postReasonOther = "Other",

    // 3. Label Aksi Moderasi
    actionRemovedPost = "Removed Post",
    actionRemovedComment = "Removed Comment",
    actionRemovedLocation = "Removed Location",
    actionRemovedAccount = "Removed Account",
    actionWarningSent = "Warning Sent",
    actionIgnoredReport = "Ignored Report",
    actionHandledFallback = "Handled",

    // 4. Notifikasi & Error Repositori Laporan Admin
    reportSubmittedTitle = "Report Submitted",
    reportSubmittedNotifBodyTemplate = "Your report on @%1\$s's post (%2\$s) has been received and will soon be reviewed and handled by an Admin.",
    errPermissionDeniedAdmin = "Access denied by Firestore. Make sure your account has the 'admin' role and the latest Firestore Rules are published.",
    errSelfModeration = "You cannot moderate reports targeting your own account or post. Only another admin can review this report.",
    errLoadReports = "Failed to load report list.",
    errLoadHistory = "Failed to load admin action history.",
    errSignInToReport = "Please sign in first to report a post.",
    errSubmitReportServer = "Failed to submit report to server.",
    errAdminSessionExpired = "Admin session not found. Please sign in again.",
    errIgnoreReport = "Failed to ignore report.",
    errDeleteReportedPost = "Failed to delete the reported post.",
    errSendWarning = "Failed to send warning notification.",
    errPermanentDeleteHistory = "Failed to permanently delete history item.",
    errRestoreHistory = "Failed to restore admin action.",
    errMissingReportedUserId = "The reported user account has no valid target ID.",
    errTargetUserNotFoundTemplate = "Account @%s was not found in the database to receive a warning.",
    errFindTargetUser = "Failed to find target account for warning.",

    // 5. Dialog Pelaporan Postingan
    reportDialogTitle = "Report Post",
    reportDialogPromptTemplate = "Select a reason for reporting @%s's post:",
    reportDialogDescriptionLabel = "Additional description (optional)",
    reportDialogSubmitButton = "Submit Report",
    reportSubmittedIconDesc = "Report submitted",
    reportSubmittedBodyTemplate = "Thank you for helping keep the community safe and supportive. Your report on @%s's post has been received and will soon be reviewed and handled by an Admin.",
    reportCategoryPrefixTemplate = "Category: %s",

    // 6. Dashboard Laporan Admin
    dashboardTitle = "Report Dashboard",
    searchReportsPlaceholder = "Search..",
    filterChipLabel = "Filter",
    allCategoriesLabel = "All Categories",
    selectedCategoriesCountTemplate = "%d Categories",
    lastHourLabel = "Last 1 hour",
    removeFilterDescTemplate = "Remove %s filter",
    filterSectionTypeTitle = "Report Type",
    filterSectionCategoryTitle = "Report Category",
    filterSectionTimeTitle = "Report Time",
    filterSelectAll = "Select All",
    applyFilterButton = "Apply Filter",
    loadReportsErrorTitle = "Failed to load reports",
    emptyReportsTitle = "No incoming reports yet",
    emptyReportsBody = "All pending reports have been handled.",
    emptyFilteredReportsTitle = "No matching reports",
    emptyFilteredReportsBody = "Try changing your search keywords or active filters.",
    reportedByTemplate = "Reported by: @%s",
    cardReportCategoryTemplate = "Report Type: %s",
    cardReportDateTemplate = "Report Date: %s",
    viewReportDetailDesc = "View report details",
    reportedContentThumbnailDesc = "Reported content preview",
    feedbackReportIgnoredTemplate = "Report on @%s ignored",
    feedbackPostDeletedTemplate = "Post by @%s deleted",
    feedbackWarningSentTemplate = "Warning \"%1\$s\" sent to @%2\$s",

    // 7. Detail Laporan & Overlay Moderasi
    detailReportTitle = "Report Details",
    detailLabelReporter = "Reporter",
    detailLabelReportDate = "Report date",
    detailLabelReportCategory = "Report category",
    detailLabelDescription = "Description",
    ignoreButton = "Ignore",
    takeActionButton = "Take Action",
    actionDeletePost = "Delete Post",
    actionGiveWarning = "Send Warning",
    confirmDeleteTitle = "Are you sure?",
    warningCardTitle = "Warning Notification",
    warningDescriptionPlaceholder = "Type your description here...",

    // 8. Riwayat Aksi & Detail Riwayat
    searchHistoryPlaceholder = "Search action history..",
    historyFilterAll = "All",
    historyFilterDeleted = "Deleted",
    historyFilterWarned = "Warned",
    historyFilterIgnored = "Ignored",
    loadHistoryErrorTitle = "Failed to load action history",
    emptyHistoryTitle = "No action history yet",
    emptyHistoryBody = "Moderation history from all admins will appear here.",
    emptyFilteredHistoryTitle = "No matching history",
    emptyFilteredHistoryBody = "Try changing your search keywords or status filter.",
    historyByAdminTemplate = "by @%s",
    viewHistoryDetailDesc = "View history details",
    historyThumbnailDesc = "History content preview",
    feedbackHistoryDeletedTemplate = "Action history for @%s permanently deleted",
    feedbackHistoryRestoredTemplate = "Action on @%s restored successfully",
    detailActionTitle = "Action Details",
    detailLabelAction = "Action",
    detailLabelAdmin = "Admin",
    detailLabelActionDate = "Action date",
    detailLabelWarningTitle = "Warning title",
    detailLabelWarningDescription = "Warning message",
    permanentDeleteButton = "Delete Permanently",
    restoreButton = "Restore",
    confirmPermanentDeleteTitle = "Delete Permanently?",
    confirmPermanentDeleteMessage = "This action history will be permanently deleted and cannot be recovered.",
    confirmRestoreTitle = "Restore Action?",
    confirmRestoreMessage = "The report will be returned to the Report Dashboard with pending status.",
)

val AppStrings.adminReport: AdminReportStrings
    get() = if (language == AppLanguage.EN) AdminReportStringsEn else AdminReportStringsId
