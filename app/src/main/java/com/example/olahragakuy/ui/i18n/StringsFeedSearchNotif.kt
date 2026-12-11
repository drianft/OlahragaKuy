package com.example.olahragakuy.ui.i18n

import java.util.Locale

/**
 * Kamus feed, kategori post, formatter waktu/tag, dan pelaporan postingan (ID ↔ EN).
 */
data class FeedStrings(
    // Formatter waktu ringkas & nama bulan singkat
    val timeJustNow: String,
    val timeMinuteSuffix: String,
    val timeHourSuffix: String,
    val timeDaySuffix: String,
    val shortMonths: List<String>,

    // Ringkasan tag teman
    val taggedFriendsMoreTemplate: String,

    // Label tampilan kategori post kanonis (DefaultPostCategories)
    val categoryHealthyFood: String,
    val categoryPeoplePhotos: String,
    val categoryMorningWorkout: String,
    val categoryBulking: String,
    val categoryCardio: String,

    // Pelaporan postingan (PostReportReason & UI/validasi)
    val reportReasonSpam: String,
    val reportReasonHarassment: String,
    val reportReasonBodyShaming: String,
    val reportReasonMisinformation: String,
    val reportReasonPrivacy: String,
    val reportReasonInappropriate: String,
    val reportReasonOther: String,
    val reportSheetTitle: String,
    val reportSheetSubtitle: String,
    val reportDetailPlaceholder: String,
    val reportSubmitButton: String,
    val reportErrorSignInRequired: String,
    val reportErrorInvalidPost: String,
    val reportErrorOwnPost: String,
    val reportErrorSelectReason: String,
    val reportErrorOtherDetailRequired: String,
    val reportErrorDetailTooLongTemplate: String,
    val reportErrorAlreadyReported: String,
    val reportSuccessMessage: String,
    val reportRecordedFallbackMessage: String,
    val reportErrorSubmitFailed: String,

    // Error umum operasi post (PostHelpers)
    val errorUpdateLikeFailed: String,
    val errorSavePostFailedTemplate: String,
    val errorSavePostGeneric: String,
    val errorUserIdNotFound: String,
    val errorAnonymousLoginFailedTemplate: String,
    val errorProfileSyncFailed: String,
    val errorLoadAccountsFailed: String,

    // Upload foto Cloudinary (PostPhotoUploader)
    val uploadErrorMissingConfig: String,
    val uploadErrorReadFileFailed: String,
    val uploadErrorMissingUrl: String,
    val uploadErrorFailedTemplate: String,
    val uploadErrorFailedGeneric: String,
    val uploadErrorExceptionTemplate: String,
    val uploadErrorNetworkTimeout: String,

    // Kartu Post, Menu Opsi, Sheet & Dialog (PostComponents)
    val streakBannerTitle: String,
    val streakBannerButton: String,
    val streakBannerIllustrationDesc: String,
    val createPostPromptClickLabel: String,
    val createPostPromptAvatarPlaceholder: String,
    val createPostPromptPlaceholderTemplate: String,
    val createPostPromptPhotoLabel: String,
    val openProfileClickLabelTemplate: String,
    val postOptionsDesc: String,
    val postMenuUnavailable: String,
    val menuEditPost: String,
    val menuCopyText: String,
    val menuShare: String,
    val menuDeletePost: String,
    val menuReportPost: String,
    val menuAlreadyReported: String,
    val postPhotoDescTemplate: String,
    val postPhotoLoadFailed: String,
    val actionCommentDesc: String,
    val actionLikeDesc: String,
    val actionShareDesc: String,
    val actionLikeUnavailable: String,
    val actionShareUnavailable: String,
    val viewTaggedFriendsClickLabel: String,
    val taggedFriendsDesc: String,
    val taggedFriendsSheetTitle: String,
    val taggedFriendsCountSingleTemplate: String,
    val taggedFriendsCountPluralTemplate: String,
    val taggedFriendsEmpty: String,
    val selectedPhotoTitle: String,
    val selectedPhotoPreviewDesc: String,
    val changePhotoButton: String,
    val selectedPhotoUploadHint: String,
    val taggedWithLabel: String,
    val topicInputTitle: String,
    val topicInputPlaceholder: String,
    val searchBarPlaceholder: String,
    val searchPostsDesc: String,
    val reportDialogDescriptionTemplate: String,
    val reportDetailRequiredLabel: String,
    val reportDetailOptionalLabel: String,

    // Dialog Hapus & Home Feed (disiapkan untuk Kloter 8B)
    val deletePostDialogTitle: String,
    val deletePostDialogMessage: String,
    val toastCaptionCopied: String,
    val sharePostChooserTitle: String,
    val createPostFabDesc: String,
    val homePreparingPhotos: String,
    val homePhotosLoadPartialFailed: String,
    val homeLoadPostsFailedTemplate: String,
    val homeFetchPostsError: String,
    val homeConnectFirebaseError: String,
    val homeEmptyFeed: String,
    val homeSignInToLike: String,
    val homeSignInToDelete: String,
    val inProgressBadge: String,
    val inProgressPageTitleTemplate: String,
    val inProgressFeatureMessageTemplate: String,

    // Buat Postingan (CreatePostScreen)
    val createPostTitle: String,
    val createPostButton: String,
    val createPostSavingButton: String,
    val createPostCaptionPlaceholder: String,
    val createPostAddPhotoCardLabel: String,
    val createPostTagFriendsCardLabel: String,
    val createPostPhotoSheetTitle: String,
    val createPostChooseFromGallery: String,
    val createPostUploadWaitingNotice: String,
    val createPostSuccessSubtitle: String,
    val createPostDefaultFriendName: String,

    // Edit Postingan & Tandai Teman (disiapkan untuk Kloter 9)
    val editPostTitle: String,
    val editPostSaveButton: String,
    val editPostSaveChangesButton: String,
    val editPostSavingButton: String,
    val editPostSuccessSubtitle: String,
    val editPostCaptionEmptyError: String,
    val editPostCaptionTooLongError: String,
    val editPostInvalidIdError: String,
    val editPostCaptionLengthErrorTemplate: String,
    val editPostRulesDeniedError: String,
    val editPostTagsRulesDeniedError: String,
    val editPostUpdateFailed: String,
    val editPostPhotoSectionTitle: String,
    val editPostPhotoLockedPreview: String,
    val editPostPhotoLockedDesc: String,
    val editPostPhotoLoadFailed: String,
    val editPostReadOnlyTopicsTitle: String,
    val tagFriendsTitle: String,
    val tagFriendsSelectedCountTemplate: String,
    val tagFriendsSearchPlaceholder: String,
    val tagFriendsSearchDesc: String,
    val tagFriendsEmptyFollowing: String,
    val tagFriendsNotFoundTemplate: String,
    val tagFriendsResetSearch: String,

    // Komentar (CommentOverlay)
    val commentTitle: String,
    val commentLoading: String,
    val commentLoadErrorTapRetry: String,
    val commentEmpty: String,
    val commentReplyButton: String,
    val commentReplyingToTemplate: String,
    val commentHideReplies: String,
    val commentViewRepliesSingleTemplate: String,
    val commentViewRepliesPluralTemplate: String,
    val commentSending: String,
    val commentInputPlaceholder: String,
    val commentSendDesc: String,
    val commentSignInRequired: String,
    val commentMaxLengthErrorTemplate: String,
    val commentSendFailed: String,
    val commentShareFooter: String,
    val commentShareChooserTitle: String,
    val commentNoShareAppError: String,
    val commentLikeLoadFailed: String,
    val commentLikeToggleFailed: String,
    val commentUnlikeDesc: String,
    val commentLikeDesc: String,

    // Detail Postingan Tunggal (PostDetailScreen - Fase 3.1)
    val postDetailTitle: String,
    val postDetailCommentsHeader: String,
    val postDetailCommentsCountTemplate: String,
    val postDetailNotFoundTitle: String,
    val postDetailNotFoundSubtitle: String,
    val postDetailLoadError: String,
    val postDetailBackButton: String,
    val postDetailDeletedMessage: String,

    // Fullscreen Image Viewer (KuyFullscreenImageViewer - Fase 3.1)
    val imageViewerCloseDesc: String,
    val imageViewerImageDesc: String,
    val imageViewerLikeDesc: String,
    val imageViewerUnlikeDesc: String,
    val imageViewerCommentDesc: String,
    val imageViewerShareDesc: String,

    // Caption 3 Baris, Batas 500 Karakter, & Reply Composer Ala X (Fase 3.2)
    val captionShowMore: String,
    val postCaptionTooLongTemplate: String,
    val postDetailReplyTriggerPlaceholder: String,
    val replyComposerSubmitLabel: String,
    val replyComposerSubmittingLabel: String,
    val replyComposerReplyingToTemplate: String,
    val replyComposerCloseDesc: String,
    val replyComposerPhotoOnlyFallback: String,

    // Multi-Foto pada Postingan (Fase 3.3)
    val createPostAddPhotoCountTemplate: String,
    val createPostPhotoSheetGallery: String,
    val createPostPhotoSheetCamera: String,
    val createPostAddPhotoStripDesc: String,
    val createPostRemovePhotoDescTemplate: String,
    val createPostMaxPhotosReachedTemplate: String,
    val createPostPhotosTrimmedToLimitTemplate: String,
    val createPostCameraOpenError: String,
    val createPostUploadingPhotoProgressTemplate: String,
    val postPhotoPositionTemplate: String,
    val postMultiPhotoBadgeDescTemplate: String,
    val editPostLockedPhotosCountTemplate: String,

    // Interaksi Sosial & Polish Composer Ala X (Fase 3.4)
    val sharePostInDevelopmentToast: String,
    val tagFriendsDoneButton: String,
    val tagFriendsDoneCountTemplate: String,
    val tagFriendsRemoveChipDescTemplate: String,
    val composerActionPhotoDesc: String,
    val composerActionTagFriendsDesc: String,
    val composerActionTopicDesc: String,
    val composerTopicToggleLabel: String,
) {
    fun taggedFriendsMore(count: Int): String =
        String.format(Locale.ROOT, taggedFriendsMoreTemplate, count)

    fun reportErrorDetailTooLong(maxLength: Int): String =
        String.format(Locale.ROOT, reportErrorDetailTooLongTemplate, maxLength)

    fun errorSavePostFailed(detail: String?): String {
        val clean = detail?.trim().orEmpty()
        return if (clean.isNotEmpty()) {
            String.format(Locale.ROOT, errorSavePostFailedTemplate, clean)
        } else {
            errorSavePostGeneric
        }
    }

    fun errorAnonymousLoginFailed(detail: String?): String =
        String.format(Locale.ROOT, errorAnonymousLoginFailedTemplate, detail?.trim().orEmpty())

    fun uploadErrorFailed(detail: String?): String {
        val clean = detail?.trim().orEmpty()
        return if (clean.isNotEmpty()) {
            String.format(Locale.ROOT, uploadErrorFailedTemplate, clean)
        } else {
            uploadErrorFailedGeneric
        }
    }

    fun uploadErrorException(detail: String?): String {
        val clean = detail?.trim().orEmpty()
        return if (clean.isNotEmpty()) {
            String.format(Locale.ROOT, uploadErrorExceptionTemplate, clean)
        } else {
            uploadErrorFailedGeneric
        }
    }

    fun createPostPromptPlaceholder(userDisplayName: String): String =
        String.format(Locale.ROOT, createPostPromptPlaceholderTemplate, userDisplayName)

    fun openProfileClickLabel(displayName: String): String =
        String.format(Locale.ROOT, openProfileClickLabelTemplate, displayName)

    fun postPhotoDesc(displayName: String): String =
        String.format(Locale.ROOT, postPhotoDescTemplate, displayName)

    fun taggedFriendsCountLabel(count: Int): String {
        val template = if (count == 1) {
            taggedFriendsCountSingleTemplate
        } else {
            taggedFriendsCountPluralTemplate
        }
        return String.format(Locale.ROOT, template, count)
    }

    fun reportDialogDescription(authorName: String): String =
        String.format(Locale.ROOT, reportDialogDescriptionTemplate, authorName)

    fun homeLoadPostsFailed(detail: String): String =
        String.format(Locale.ROOT, homeLoadPostsFailedTemplate, detail)

    fun inProgressPageTitle(tabLabel: String): String =
        String.format(Locale.ROOT, inProgressPageTitleTemplate, tabLabel)

    fun inProgressFeatureMessage(tabLabel: String): String =
        String.format(Locale.ROOT, inProgressFeatureMessageTemplate, tabLabel)

    fun editPostCaptionLengthError(maxLength: Int): String =
        String.format(Locale.ROOT, editPostCaptionLengthErrorTemplate, maxLength)

    fun tagFriendsSelectedCount(count: Int): String =
        String.format(Locale.ROOT, tagFriendsSelectedCountTemplate, count)

    fun tagFriendsNotFound(query: String): String =
        String.format(Locale.ROOT, tagFriendsNotFoundTemplate, query)

    fun commentReplyingTo(name: String): String =
        String.format(Locale.ROOT, commentReplyingToTemplate, name)

    fun commentViewReplies(count: Int): String {
        val template = if (count == 1) {
            commentViewRepliesSingleTemplate
        } else {
            commentViewRepliesPluralTemplate
        }
        return String.format(Locale.ROOT, template, count)
    }

    fun commentMaxLengthError(maxLength: Int): String =
        String.format(Locale.ROOT, commentMaxLengthErrorTemplate, maxLength)

    fun postDetailCommentsCount(count: Int): String =
        String.format(Locale.ROOT, postDetailCommentsCountTemplate, count.coerceAtLeast(0))

    fun formatPostCaptionTooLong(maxLength: Int = 500): String =
        String.format(Locale.ROOT, postCaptionTooLongTemplate, maxLength)

    fun formatReplyingTo(handle: String): String {
        val normalized = handle.trim().let { raw ->
            if (raw.isEmpty() || raw.startsWith("@")) raw else "@$raw"
        }
        return String.format(Locale.ROOT, replyComposerReplyingToTemplate, normalized)
    }

    fun formatAddPhotoWithCount(selected: Int, max: Int): String =
        String.format(Locale.ROOT, createPostAddPhotoCountTemplate, selected.coerceAtLeast(0), max.coerceAtLeast(1))

    fun formatRemovePhotoDesc(index: Int): String =
        String.format(Locale.ROOT, createPostRemovePhotoDescTemplate, index.coerceAtLeast(1))

    fun formatMaxPhotosReached(max: Int): String =
        String.format(Locale.ROOT, createPostMaxPhotosReachedTemplate, max.coerceAtLeast(1))

    fun formatPhotosTrimmedToLimit(max: Int): String =
        String.format(Locale.ROOT, createPostPhotosTrimmedToLimitTemplate, max.coerceAtLeast(1))

    fun formatUploadingPhotoProgress(current: Int, total: Int): String =
        String.format(
            Locale.ROOT,
            createPostUploadingPhotoProgressTemplate,
            current.coerceAtLeast(1),
            total.coerceAtLeast(1),
        )

    fun formatPhotoPosition(current: Int, total: Int): String =
        String.format(
            Locale.ROOT,
            postPhotoPositionTemplate,
            current.coerceAtLeast(1),
            total.coerceAtLeast(1),
        )

    fun formatMultiPhotoBadgeDesc(count: Int): String =
        String.format(Locale.ROOT, postMultiPhotoBadgeDescTemplate, count.coerceAtLeast(1))

    fun formatLockedPhotosCount(count: Int): String =
        String.format(Locale.ROOT, editPostLockedPhotosCountTemplate, count.coerceAtLeast(1))

    fun tagFriendsDoneLabel(count: Int): String =
        if (count > 0) {
            String.format(Locale.ROOT, tagFriendsDoneCountTemplate, count)
        } else {
            tagFriendsDoneButton
        }

    fun tagFriendsRemoveChipDesc(name: String): String =
        String.format(Locale.ROOT, tagFriendsRemoveChipDescTemplate, name.trim())
}

val FeedStringsId = FeedStrings(
    timeJustNow = "Baru",
    timeMinuteSuffix = "m",
    timeHourSuffix = "j",
    timeDaySuffix = "h",
    shortMonths = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des",
    ),

    taggedFriendsMoreTemplate = "& %d lainnya",

    categoryHealthyFood = "Makanan Sehat",
    categoryPeoplePhotos = "Foto Orang",
    categoryMorningWorkout = "Olahraga Pagi",
    categoryBulking = "Bulking",
    categoryCardio = "Kardio",

    reportReasonSpam = "Spam atau promosi berlebihan",
    reportReasonHarassment = "Perundungan, ejekan, atau bahasa kasar",
    reportReasonBodyShaming = "Body shaming atau merendahkan pemula",
    reportReasonMisinformation = "Info olahraga/kesehatan menyesatkan",
    reportReasonPrivacy = "Membagikan privasi atau lokasi tanpa izin",
    reportReasonInappropriate = "Konten tidak pantas",
    reportReasonOther = "Lainnya",
    reportSheetTitle = "Laporkan Postingan",
    reportSheetSubtitle = "Bantu jaga komunitas OlahragaKuy tetap positif dan ramah pemula.",
    reportDetailPlaceholder = "Tambahkan catatan singkat (wajib jika memilih Lainnya)",
    reportSubmitButton = "Kirim Laporan",
    reportErrorSignInRequired = "Silakan masuk untuk melaporkan postingan.",
    reportErrorInvalidPost = "Postingan tidak valid untuk dilaporkan.",
    reportErrorOwnPost = "Kamu tidak dapat melaporkan postingan milik sendiri.",
    reportErrorSelectReason = "Pilih alasan pelaporan terlebih dahulu.",
    reportErrorOtherDetailRequired = "Mohon jelaskan singkat alasan pelaporan.",
    reportErrorDetailTooLongTemplate = "Catatan tambahan maksimal %d karakter.",
    reportErrorAlreadyReported = "Kamu sudah melaporkan postingan ini sebelumnya.",
    reportSuccessMessage = "Laporan berhasil dikirim. Terima kasih telah membantu menjaga komunitas OlahragaKuy tetap positif.",
    reportRecordedFallbackMessage = "Terima kasih, laporan untuk postingan ini telah dicatat.",
    reportErrorSubmitFailed = "Gagal mengirim laporan. Silakan coba lagi.",

    errorUpdateLikeFailed = "Gagal memperbarui suka.",
    errorSavePostFailedTemplate = "Gagal menyimpan postingan: %s",
    errorSavePostGeneric = "Gagal menyimpan postingan.",
    errorUserIdNotFound = "ID pengguna tidak ditemukan.",
    errorAnonymousLoginFailedTemplate = "Login gagal: %s",
    errorProfileSyncFailed = "Profil belum tersimpan di Firestore. Periksa koneksi dan izin database, lalu buka kembali beranda.",
    errorLoadAccountsFailed = "Gagal memuat daftar akun dari Firebase.",

    uploadErrorMissingConfig = "Konfigurasi unggah foto belum lengkap.",
    uploadErrorReadFileFailed = "Gagal membaca file gambar.",
    uploadErrorMissingUrl = "Gagal mendapatkan URL foto dari hasil upload.",
    uploadErrorFailedTemplate = "Upload gagal: %s",
    uploadErrorFailedGeneric = "Gagal mengunggah foto.",
    uploadErrorExceptionTemplate = "Gagal mengunggah foto: %s",
    uploadErrorNetworkTimeout = "Koneksi lambat atau terputus saat mengunggah foto. Silakan coba lagi.",

    streakBannerTitle = "Pertahankan Streak anda!",
    streakBannerButton = "Pergi",
    streakBannerIllustrationDesc = "Ilustrasi olahraga bersama",
    createPostPromptClickLabel = "Buat postingan",
    createPostPromptAvatarPlaceholder = "Isi avatar\ndi sini",
    createPostPromptPlaceholderTemplate = "Apa yang anda pikirkan, %s?",
    createPostPromptPhotoLabel = "Foto +",
    openProfileClickLabelTemplate = "Buka profil %s",
    postOptionsDesc = "Opsi postingan",
    postMenuUnavailable = "Menu postingan belum tersedia.",
    menuEditPost = "Edit Postingan",
    menuCopyText = "Salin Teks",
    menuShare = "Bagikan",
    menuDeletePost = "Hapus Postingan",
    menuReportPost = "Laporkan Postingan",
    menuAlreadyReported = "Sudah Dilaporkan",
    postPhotoDescTemplate = "Foto postingan oleh %s",
    postPhotoLoadFailed = "Foto gagal dimuat",
    actionCommentDesc = "Komentar",
    actionLikeDesc = "Suka",
    actionShareDesc = "Bagikan",
    actionLikeUnavailable = "Fitur suka belum tersedia.",
    actionShareUnavailable = "Fitur bagikan belum tersedia.",
    viewTaggedFriendsClickLabel = "Lihat daftar teman yang ditandai",
    taggedFriendsDesc = "Teman yang ditandai",
    taggedFriendsSheetTitle = "Teman yang Ditandai",
    taggedFriendsCountSingleTemplate = "%d orang",
    taggedFriendsCountPluralTemplate = "%d orang",
    taggedFriendsEmpty = "Belum ada teman yang ditandai.",
    selectedPhotoTitle = "Foto yang dipilih",
    selectedPhotoPreviewDesc = "Preview foto postingan",
    changePhotoButton = "Ganti Foto",
    selectedPhotoUploadHint = "Foto akan diunggah saat kamu menekan Posting.",
    taggedWithLabel = "Bersama",
    topicInputTitle = "Topik / Kata Kunci Pencarian",
    topicInputPlaceholder = "Misal: Makanan Sehat, Foto Orang, Bulking...",
    searchBarPlaceholder = "Cari..",
    searchPostsDesc = "Cari postingan",
    reportDialogDescriptionTemplate = "Pilih alasan melaporkan postingan dari %s. Laporanmu bersifat rahasia.",
    reportDetailRequiredLabel = "Jelaskan alasan laporan *",
    reportDetailOptionalLabel = "Catatan tambahan (opsional)",

    deletePostDialogTitle = "Hapus Postingan?",
    deletePostDialogMessage = "Postingan ini akan dihapus secara permanen dan tidak dapat dikembalikan.",
    toastCaptionCopied = "Caption disalin",
    sharePostChooserTitle = "Bagikan postingan",
    createPostFabDesc = "Buat Postingan",
    homePreparingPhotos = "Menyiapkan foto postingan…",
    homePhotosLoadPartialFailed = "Beberapa foto belum berhasil dimuat",
    homeLoadPostsFailedTemplate = "Gagal memuat postingan: %s",
    homeFetchPostsError = "Gagal mengambil postingan.",
    homeConnectFirebaseError = "Gagal menghubungkan Firebase.",
    homeEmptyFeed = "Belum ada postingan.",
    homeSignInToLike = "Silakan masuk untuk menyukai postingan.",
    homeSignInToDelete = "Silakan masuk untuk menghapus postingan.",
    inProgressBadge = "Masih Dalam Proses",
    inProgressPageTitleTemplate = "Halaman %s",
    inProgressFeatureMessageTemplate = "Fitur %s saat ini masih dalam tahap pengembangan dan akan segera hadir.",

    createPostTitle = "Buat Postingan",
    createPostButton = "Posting",
    createPostSavingButton = "Menyimpan...",
    createPostCaptionPlaceholder = "Apa yang anda pikirkan",
    createPostAddPhotoCardLabel = "Tambah\nFoto",
    createPostTagFriendsCardLabel = "Tandai Teman",
    createPostPhotoSheetTitle = "Tambah Foto",
    createPostChooseFromGallery = "Pilih dari Galeri",
    createPostUploadWaitingNotice = "Upload tertunda. Akan dicoba lagi saat koneksi tersedia.",
    createPostSuccessSubtitle = "Postingan anda berhasil dibuat",
    createPostDefaultFriendName = "Teman",

    editPostTitle = "Edit Postingan",
    editPostSaveButton = "Simpan",
    editPostSaveChangesButton = "Simpan Perubahan",
    editPostSavingButton = "Menyimpan...",
    editPostSuccessSubtitle = "Postingan anda berhasil diperbarui",
    editPostCaptionEmptyError = "Caption tidak boleh kosong",
    editPostCaptionTooLongError = "Melebihi batas maksimal karakter",
    editPostInvalidIdError = "ID postingan tidak valid.",
    editPostCaptionLengthErrorTemplate = "Caption harus berisi 1 sampai %d karakter.",
    editPostRulesDeniedError = "Edit postingan ditolak oleh Firestore Rules. Publikasikan firestore.rules terbaru di Firebase Console.",
    editPostTagsRulesDeniedError = "Simpan perubahan tag teman ditolak oleh Firestore Rules. Publikasikan firestore.rules terbaru di Firebase Console agar update taggedFriendIds & taggedFriends diizinkan.",
    editPostUpdateFailed = "Gagal memperbarui postingan.",
    editPostPhotoSectionTitle = "Foto Postingan",
    editPostPhotoLockedPreview = "Preview foto postingan (tidak dapat diubah)",
    editPostPhotoLockedDesc = "Foto postingan (tidak dapat diubah)",
    editPostPhotoLoadFailed = "Foto tidak dapat dimuat",
    editPostReadOnlyTopicsTitle = "Topik / Kata Kunci",
    tagFriendsTitle = "Tandai Teman",
    tagFriendsSelectedCountTemplate = "%d dipilih",
    tagFriendsSearchPlaceholder = "Cari nama atau @username...",
    tagFriendsSearchDesc = "Cari teman",
    tagFriendsEmptyFollowing = "Kamu belum mengikuti siapa pun.\nIkuti teman agar bisa menandai mereka.",
    tagFriendsNotFoundTemplate = "Teman dengan nama atau username \"%s\" tidak ditemukan.",
    tagFriendsResetSearch = "Reset pencarian",

    commentTitle = "Komentar",
    commentLoading = "Memuat komentar...",
    commentLoadErrorTapRetry = "Komentar gagal dimuat. Ketuk untuk mencoba lagi.",
    commentEmpty = "Belum ada komentar. Jadilah yang pertama!",
    commentReplyButton = "Balas",
    commentReplyingToTemplate = "Membalas @%s",
    commentHideReplies = "Sembunyikan balasan",
    commentViewRepliesSingleTemplate = "Lihat %d balasan",
    commentViewRepliesPluralTemplate = "Lihat %d balasan",
    commentSending = "Mengirim komentar...",
    commentInputPlaceholder = "Tulis komentar...",
    commentSendDesc = "Kirim komentar",
    commentSignInRequired = "Silakan masuk kembali untuk mengirim komentar.",
    commentMaxLengthErrorTemplate = "Komentar maksimal %d karakter.",
    commentSendFailed = "Komentar gagal dikirim. Coba lagi.",
    commentShareFooter = "Dibagikan dari OlahragaKuy",
    commentShareChooserTitle = "Bagikan komentar",
    commentNoShareAppError = "Tidak ada aplikasi untuk membagikan komentar.",
    commentLikeLoadFailed = "Suka gagal dimuat. Ketuk untuk mencoba lagi.",
    commentLikeToggleFailed = "Gagal mengubah suka. Ketuk untuk mencoba lagi.",
    commentUnlikeDesc = "Batal suka",
    commentLikeDesc = "Suka komentar",

    postDetailTitle = "Postingan",
    postDetailCommentsHeader = "Komentar",
    postDetailCommentsCountTemplate = "Komentar (%d)",
    postDetailNotFoundTitle = "Postingan tidak ditemukan",
    postDetailNotFoundSubtitle = "Postingan ini mungkin sudah dihapus oleh pemiliknya.",
    postDetailLoadError = "Gagal memuat postingan. Periksa koneksi lalu coba lagi.",
    postDetailBackButton = "Kembali",
    postDetailDeletedMessage = "Postingan berhasil dihapus",

    imageViewerCloseDesc = "Tutup tampilan gambar",
    imageViewerImageDesc = "Foto postingan layar penuh",
    imageViewerLikeDesc = "Suka",
    imageViewerUnlikeDesc = "Batal suka",
    imageViewerCommentDesc = "Komentar",
    imageViewerShareDesc = "Bagikan",

    captionShowMore = "Lihat selengkapnya",
    postCaptionTooLongTemplate = "Caption maksimal %d karakter",
    postDetailReplyTriggerPlaceholder = "Tulis balasan...",
    replyComposerSubmitLabel = "Balas",
    replyComposerSubmittingLabel = "Mengirim...",
    replyComposerReplyingToTemplate = "Membalas %s",
    replyComposerCloseDesc = "Tutup balasan",
    replyComposerPhotoOnlyFallback = "Postingan foto",

    createPostAddPhotoCountTemplate = "Foto (%d/%d)",
    createPostPhotoSheetGallery = "Pilih dari Galeri",
    createPostPhotoSheetCamera = "Ambil Foto",
    createPostAddPhotoStripDesc = "Tambah foto",
    createPostRemovePhotoDescTemplate = "Hapus foto %d",
    createPostMaxPhotosReachedTemplate = "Maksimal %d foto per postingan",
    createPostPhotosTrimmedToLimitTemplate = "Hanya %d foto pertama yang dipilih",
    createPostCameraOpenError = "Gagal membuka kamera",
    createPostUploadingPhotoProgressTemplate = "Mengunggah foto %d/%d...",
    postPhotoPositionTemplate = "Foto %d dari %d",
    postMultiPhotoBadgeDescTemplate = "Postingan dengan %d foto",
    editPostLockedPhotosCountTemplate = "Foto Postingan (%d) · Tidak dapat diubah",

    sharePostInDevelopmentToast = "Fitur bagikan sedang dalam pengembangan",
    tagFriendsDoneButton = "Selesai",
    tagFriendsDoneCountTemplate = "Selesai (%d)",
    tagFriendsRemoveChipDescTemplate = "Hapus tanda %s",
    composerActionPhotoDesc = "Tambah foto",
    composerActionTagFriendsDesc = "Tandai teman",
    composerActionTopicDesc = "Pilih topik",
    composerTopicToggleLabel = "Topik",
)

val FeedStringsEn = FeedStrings(
    timeJustNow = "Just now",
    timeMinuteSuffix = "m",
    timeHourSuffix = "h",
    timeDaySuffix = "d",
    shortMonths = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
    ),

    taggedFriendsMoreTemplate = "& %d others",

    categoryHealthyFood = "Healthy Food",
    categoryPeoplePhotos = "People Photos",
    categoryMorningWorkout = "Morning Workout",
    categoryBulking = "Bulking",
    categoryCardio = "Cardio",

    reportReasonSpam = "Spam or excessive promotion",
    reportReasonHarassment = "Harassment, mockery, or abusive language",
    reportReasonBodyShaming = "Body shaming or demeaning beginners",
    reportReasonMisinformation = "Misleading fitness or health information",
    reportReasonPrivacy = "Sharing privacy or location without consent",
    reportReasonInappropriate = "Inappropriate content",
    reportReasonOther = "Other",
    reportSheetTitle = "Report Post",
    reportSheetSubtitle = "Help keep the OlahragaKuy community positive and beginner-friendly.",
    reportDetailPlaceholder = "Add a brief note (required when selecting Other)",
    reportSubmitButton = "Submit Report",
    reportErrorSignInRequired = "Please log in to report a post.",
    reportErrorInvalidPost = "This post is not valid to report.",
    reportErrorOwnPost = "You cannot report your own post.",
    reportErrorSelectReason = "Please select a reason for reporting first.",
    reportErrorOtherDetailRequired = "Please briefly explain the reason for your report.",
    reportErrorDetailTooLongTemplate = "Additional note can be at most %d characters.",
    reportErrorAlreadyReported = "You have already reported this post.",
    reportSuccessMessage = "Report submitted. Thank you for helping keep the OlahragaKuy community positive.",
    reportRecordedFallbackMessage = "Thank you, your report for this post has been recorded.",
    reportErrorSubmitFailed = "Failed to submit report. Please try again.",

    errorUpdateLikeFailed = "Failed to update like.",
    errorSavePostFailedTemplate = "Failed to save post: %s",
    errorSavePostGeneric = "Failed to save post.",
    errorUserIdNotFound = "User ID not found.",
    errorAnonymousLoginFailedTemplate = "Sign-in failed: %s",
    errorProfileSyncFailed = "Profile has not been saved to Firestore yet. Check your connection and database permissions, then reopen Home.",
    errorLoadAccountsFailed = "Failed to load accounts from Firebase.",

    uploadErrorMissingConfig = "Photo upload configuration is incomplete.",
    uploadErrorReadFileFailed = "Failed to read image file.",
    uploadErrorMissingUrl = "Failed to get photo URL from upload result.",
    uploadErrorFailedTemplate = "Upload failed: %s",
    uploadErrorFailedGeneric = "Failed to upload photo.",
    uploadErrorExceptionTemplate = "Failed to upload photo: %s",
    uploadErrorNetworkTimeout = "Network error or timeout while uploading photo. Please try again.",

    streakBannerTitle = "Keep your streak going!",
    streakBannerButton = "Go",
    streakBannerIllustrationDesc = "Workout together illustration",
    createPostPromptClickLabel = "Create post",
    createPostPromptAvatarPlaceholder = "Add avatar\nhere",
    createPostPromptPlaceholderTemplate = "What's on your mind, %s?",
    createPostPromptPhotoLabel = "Photo +",
    openProfileClickLabelTemplate = "Open %s's profile",
    postOptionsDesc = "Post options",
    postMenuUnavailable = "Post menu is not available yet.",
    menuEditPost = "Edit Post",
    menuCopyText = "Copy Text",
    menuShare = "Share",
    menuDeletePost = "Delete Post",
    menuReportPost = "Report Post",
    menuAlreadyReported = "Already Reported",
    postPhotoDescTemplate = "Post photo by %s",
    postPhotoLoadFailed = "Failed to load photo",
    actionCommentDesc = "Comment",
    actionLikeDesc = "Like",
    actionShareDesc = "Share",
    actionLikeUnavailable = "Like feature is not available yet.",
    actionShareUnavailable = "Share feature is not available yet.",
    viewTaggedFriendsClickLabel = "View tagged friends list",
    taggedFriendsDesc = "Tagged friends",
    taggedFriendsSheetTitle = "Tagged Friends",
    taggedFriendsCountSingleTemplate = "%d person",
    taggedFriendsCountPluralTemplate = "%d people",
    taggedFriendsEmpty = "No tagged friends yet.",
    selectedPhotoTitle = "Selected photo",
    selectedPhotoPreviewDesc = "Post photo preview",
    changePhotoButton = "Change Photo",
    selectedPhotoUploadHint = "The photo will be uploaded when you tap Post.",
    taggedWithLabel = "With",
    topicInputTitle = "Topic / Search Keywords",
    topicInputPlaceholder = "e.g. Healthy Food, People Photos, Bulking...",
    searchBarPlaceholder = "Search..",
    searchPostsDesc = "Search posts",
    reportDialogDescriptionTemplate = "Select a reason for reporting %s's post. Your report is confidential.",
    reportDetailRequiredLabel = "Explain the reason for reporting *",
    reportDetailOptionalLabel = "Additional note (optional)",

    deletePostDialogTitle = "Delete Post?",
    deletePostDialogMessage = "This post will be permanently deleted and cannot be undone.",
    toastCaptionCopied = "Caption copied",
    sharePostChooserTitle = "Share post",
    createPostFabDesc = "Create Post",
    homePreparingPhotos = "Preparing post photos…",
    homePhotosLoadPartialFailed = "Some photos couldn't be loaded",
    homeLoadPostsFailedTemplate = "Failed to load posts: %s",
    homeFetchPostsError = "Failed to fetch posts.",
    homeConnectFirebaseError = "Failed to connect to Firebase.",
    homeEmptyFeed = "No posts yet.",
    homeSignInToLike = "Please log in to like posts.",
    homeSignInToDelete = "Please log in to delete posts.",
    inProgressBadge = "In Progress",
    inProgressPageTitleTemplate = "%s Page",
    inProgressFeatureMessageTemplate = "The %s feature is currently under development and will be available soon.",

    createPostTitle = "Create Post",
    createPostButton = "Post",
    createPostSavingButton = "Posting...",
    createPostCaptionPlaceholder = "What's on your mind?",
    createPostAddPhotoCardLabel = "Add\nPhoto",
    createPostTagFriendsCardLabel = "Tag Friends",
    createPostPhotoSheetTitle = "Add Photo",
    createPostChooseFromGallery = "Choose from Gallery",
    createPostUploadWaitingNotice = "Upload paused. Will retry automatically when connected.",
    createPostSuccessSubtitle = "Your post has been created",
    createPostDefaultFriendName = "Friend",

    editPostTitle = "Edit Post",
    editPostSaveButton = "Save",
    editPostSaveChangesButton = "Save Changes",
    editPostSavingButton = "Saving...",
    editPostSuccessSubtitle = "Your post has been updated",
    editPostCaptionEmptyError = "Caption cannot be empty",
    editPostCaptionTooLongError = "Exceeds maximum character limit",
    editPostInvalidIdError = "Invalid post ID.",
    editPostCaptionLengthErrorTemplate = "Caption must be between 1 and %d characters.",
    editPostRulesDeniedError = "Post edit was denied by Firestore Rules. Please publish the latest firestore.rules in Firebase Console.",
    editPostTagsRulesDeniedError = "Saving tagged friends changes was denied by Firestore Rules. Please publish the latest firestore.rules in Firebase Console to allow updating taggedFriendIds & taggedFriends.",
    editPostUpdateFailed = "Failed to update post.",
    editPostPhotoSectionTitle = "Post Photo",
    editPostPhotoLockedPreview = "Post photo preview (cannot be changed)",
    editPostPhotoLockedDesc = "Post photo (cannot be changed)",
    editPostPhotoLoadFailed = "Unable to load photo",
    editPostReadOnlyTopicsTitle = "Topics / Keywords",
    tagFriendsTitle = "Tag Friends",
    tagFriendsSelectedCountTemplate = "%d selected",
    tagFriendsSearchPlaceholder = "Search name or @username...",
    tagFriendsSearchDesc = "Search friends",
    tagFriendsEmptyFollowing = "You aren't following anyone yet.\nFollow friends so you can tag them.",
    tagFriendsNotFoundTemplate = "No friends found matching \"%s\".",
    tagFriendsResetSearch = "Reset search",

    commentTitle = "Comments",
    commentLoading = "Loading comments...",
    commentLoadErrorTapRetry = "Failed to load comments. Tap to try again.",
    commentEmpty = "No comments yet. Be the first!",
    commentReplyButton = "Reply",
    commentReplyingToTemplate = "Replying to @%s",
    commentHideReplies = "Hide replies",
    commentViewRepliesSingleTemplate = "View %d reply",
    commentViewRepliesPluralTemplate = "View %d replies",
    commentSending = "Sending comment...",
    commentInputPlaceholder = "Write a comment...",
    commentSendDesc = "Send comment",
    commentSignInRequired = "Please log in again to post a comment.",
    commentMaxLengthErrorTemplate = "Comment can be at most %d characters.",
    commentSendFailed = "Failed to send comment. Please try again.",
    commentShareFooter = "Shared from OlahragaKuy",
    commentShareChooserTitle = "Share comment",
    commentNoShareAppError = "No app available to share this comment.",
    commentLikeLoadFailed = "Failed to load likes. Tap to try again.",
    commentLikeToggleFailed = "Failed to update like. Tap to try again.",
    commentUnlikeDesc = "Unlike comment",
    commentLikeDesc = "Like comment",

    postDetailTitle = "Post",
    postDetailCommentsHeader = "Comments",
    postDetailCommentsCountTemplate = "Comments (%d)",
    postDetailNotFoundTitle = "Post not found",
    postDetailNotFoundSubtitle = "This post may have been deleted by its author.",
    postDetailLoadError = "Failed to load post. Check your connection and try again.",
    postDetailBackButton = "Go Back",
    postDetailDeletedMessage = "Post deleted",

    imageViewerCloseDesc = "Close image viewer",
    imageViewerImageDesc = "Fullscreen post image",
    imageViewerLikeDesc = "Like",
    imageViewerUnlikeDesc = "Unlike",
    imageViewerCommentDesc = "Comment",
    imageViewerShareDesc = "Share",

    captionShowMore = "Show more",
    postCaptionTooLongTemplate = "Caption can be at most %d characters",
    postDetailReplyTriggerPlaceholder = "Post your reply",
    replyComposerSubmitLabel = "Reply",
    replyComposerSubmittingLabel = "Replying...",
    replyComposerReplyingToTemplate = "Replying to %s",
    replyComposerCloseDesc = "Close reply",
    replyComposerPhotoOnlyFallback = "Photo post",

    createPostAddPhotoCountTemplate = "Photos (%d/%d)",
    createPostPhotoSheetGallery = "Choose from Gallery",
    createPostPhotoSheetCamera = "Take Photo",
    createPostAddPhotoStripDesc = "Add photo",
    createPostRemovePhotoDescTemplate = "Remove photo %d",
    createPostMaxPhotosReachedTemplate = "Up to %d photos per post",
    createPostPhotosTrimmedToLimitTemplate = "Only the first %d photos were kept",
    createPostCameraOpenError = "Unable to open camera",
    createPostUploadingPhotoProgressTemplate = "Uploading photo %d/%d...",
    postPhotoPositionTemplate = "Photo %d of %d",
    postMultiPhotoBadgeDescTemplate = "Post with %d photos",
    editPostLockedPhotosCountTemplate = "Post Photos (%d) · Locked",

    sharePostInDevelopmentToast = "Share feature is currently in development",
    tagFriendsDoneButton = "Done",
    tagFriendsDoneCountTemplate = "Done (%d)",
    tagFriendsRemoveChipDescTemplate = "Remove tag %s",
    composerActionPhotoDesc = "Add photos",
    composerActionTagFriendsDesc = "Tag friends",
    composerActionTopicDesc = "Choose topics",
    composerTopicToggleLabel = "Topics",
)

val AppStrings.feed: FeedStrings
    get() = if (language == AppLanguage.EN) FeedStringsEn else FeedStringsId

/**
 * Kamus halaman Search Explore (`SearchPostScreen`) (ID ↔ EN).
 */
data class SearchStrings(
    val placeholder: String,
    val tabAll: String,
    val tabText: String,
    val tabPhoto: String,
    val tabAccounts: String,
    val sectionWhoToFollow: String,
    val sectionWhatsHappening: String,
    val sectionPostsForYou: String,
    val emptyGuideTitle: String,
    val emptyGuideSubtitle: String,
    val noResultsTitle: String,
    val noResultsSubtitle: String,
    val clearSearchDesc: String,
    val cancelButton: String,
    val showMore: String,
    val promptHint: String,
    val searchIconDesc: String,
    val quickFillSuggestionLabelTemplate: String,
    val quickFillSuggestionDesc: String,
    val resetSearchButton: String,
    val exploreLoadFailed: String,
    val exploreEmpty: String,
    val exploreTextEmpty: String,
    val explorePhotoEmpty: String,
    val exploreAccountsEmpty: String,
    val loadAccountsFailedTemplate: String,
    val activeResultsLoadFailed: String,
    val activeAllNoMatchTemplate: String,
    val activeTextNoMatchTemplate: String,
    val activePhotoNoMatchTemplate: String,
    val activeAccountsNoMatchTemplate: String,
) {
    fun quickFillSuggestionLabel(text: String): String =
        String.format(Locale.ROOT, quickFillSuggestionLabelTemplate, text)

    fun loadAccountsFailed(detail: String): String =
        String.format(Locale.ROOT, loadAccountsFailedTemplate, detail)

    fun activeAllNoMatch(query: String): String =
        String.format(Locale.ROOT, activeAllNoMatchTemplate, query)

    fun activeTextNoMatch(query: String): String =
        String.format(Locale.ROOT, activeTextNoMatchTemplate, query)

    fun activePhotoNoMatch(query: String): String =
        String.format(Locale.ROOT, activePhotoNoMatchTemplate, query)

    fun activeAccountsNoMatch(query: String): String =
        String.format(Locale.ROOT, activeAccountsNoMatchTemplate, query)
}

val SearchStringsId = SearchStrings(
    placeholder = "Cari di OlahragaKuy",
    tabAll = "Semua",
    tabText = "Teks",
    tabPhoto = "Foto",
    tabAccounts = "Akun",
    sectionWhoToFollow = "Siapa yang diikuti",
    sectionWhatsHappening = "Sedang hangat",
    sectionPostsForYou = "Postingan untukmu",
    emptyGuideTitle = "Temukan teman & inspirasi olahraga",
    emptyGuideSubtitle = "Cari postingan, topik olahraga, atau akun dengan @username.",
    noResultsTitle = "Tidak ada hasil ditemukan",
    noResultsSubtitle = "Coba kata kunci lain atau periksa ejaan pencarianmu.",
    clearSearchDesc = "Hapus pencarian",
    cancelButton = "Batal",
    showMore = "Tampilkan lainnya",
    promptHint = "Coba cari akun, topik, atau kata kunci",
    searchIconDesc = "Cari",
    quickFillSuggestionLabelTemplate = "Isi kata kunci %s",
    quickFillSuggestionDesc = "Isi kata kunci",
    resetSearchButton = "Reset pencarian",
    exploreLoadFailed = "Gagal memuat halaman jelajah.",
    exploreEmpty = "Belum ada konten untuk dijelajahi.",
    exploreTextEmpty = "Belum ada postingan teks untuk ditampilkan.",
    explorePhotoEmpty = "Belum ada postingan foto untuk ditampilkan.",
    exploreAccountsEmpty = "Belum ada akun pengguna yang ditemukan.",
    loadAccountsFailedTemplate = "Gagal memuat daftar akun: %s",
    activeResultsLoadFailed = "Gagal memuat hasil pencarian.",
    activeAllNoMatchTemplate = "Tidak ada akun atau postingan yang cocok dengan \"%s\".",
    activeTextNoMatchTemplate = "Tidak ada postingan teks yang cocok dengan \"%s\".",
    activePhotoNoMatchTemplate = "Tidak ada postingan foto yang cocok dengan \"%s\".",
    activeAccountsNoMatchTemplate = "Tidak ada akun dengan nama atau username \"%s\".",
)

val SearchStringsEn = SearchStrings(
    placeholder = "Search OlahragaKuy",
    tabAll = "All",
    tabText = "Text",
    tabPhoto = "Photo",
    tabAccounts = "Accounts",
    sectionWhoToFollow = "Who to follow",
    sectionWhatsHappening = "What's happening",
    sectionPostsForYou = "Posts for you",
    emptyGuideTitle = "Discover friends & workout inspiration",
    emptyGuideSubtitle = "Search posts, workout topics, or accounts with @username.",
    noResultsTitle = "No results found",
    noResultsSubtitle = "Try a different keyword or check your spelling.",
    clearSearchDesc = "Clear search",
    cancelButton = "Cancel",
    showMore = "Show more",
    promptHint = "Try searching for accounts, topics, or keywords",
    searchIconDesc = "Search",
    quickFillSuggestionLabelTemplate = "Fill keyword %s",
    quickFillSuggestionDesc = "Fill keyword",
    resetSearchButton = "Reset search",
    exploreLoadFailed = "Failed to load explore feed.",
    exploreEmpty = "No content to explore yet.",
    exploreTextEmpty = "No text posts to display yet.",
    explorePhotoEmpty = "No photo posts to display yet.",
    exploreAccountsEmpty = "No user accounts found yet.",
    loadAccountsFailedTemplate = "Failed to load accounts: %s",
    activeResultsLoadFailed = "Failed to load search results.",
    activeAllNoMatchTemplate = "No accounts or posts matching \"%s\".",
    activeTextNoMatchTemplate = "No text posts matching \"%s\".",
    activePhotoNoMatchTemplate = "No photo posts matching \"%s\".",
    activeAccountsNoMatchTemplate = "No accounts found matching \"%s\".",
)

val AppStrings.search: SearchStrings
    get() = if (language == AppLanguage.EN) SearchStringsEn else SearchStringsId

/**
 * Kamus halaman & aktivitas Notifikasi serta notifikasi sistem realtime (ID ↔ EN).
 */
data class NotificationStrings(
    val title: String,
    val emptyTitle: String,
    val emptySubtitle: String,
    val periodLast7Days: String,
    val periodLast30Days: String,
    val activityLike: String,
    val activityComment: String,
    val activityTag: String,
    val activityWarning: String,
    val activityReportSent: String,

    // Detail Postingan & Dialog Notifikasi (disiapkan untuk Kloter 11)
    val postDetailTitle: String,
    val periodEarlier: String,
    val postNotFoundOrDeleted: String,
    val loadErrorGeneric: String,
    val loadErrorTemplate: String,
    val postDeletedToast: String,
    val warningDialogTitle: String,
    val warningDefaultTitle: String,
    val warningDefaultBody: String,
    val reportSentTitle: String,
    val reportSentDefaultBody: String,
    val viewPostButton: String,
    val postPhotoPreviewDesc: String,
    val postPhotoDesc: String,

    // Channel & Teks Notifikasi Sistem Realtime (RealtimeSystemNotifier)
    val channelChatName: String,
    val channelChatDesc: String,
    val channelSocialName: String,
    val channelSocialDesc: String,
    val fallbackFriendName: String,
    val fallbackGroupName: String,
    val fallbackSomeoneName: String,
    val chatVenueInviteTemplate: String,
    val chatNewMessageFallback: String,
    val socialTagTitle: String,
    val socialTagBodyTemplate: String,
    val socialCommentTitle: String,
    val socialCommentBodyTemplate: String,
    val socialLikeTitle: String,
    val socialLikeBodyTemplate: String,
    val socialWarningTitle: String,
    val socialWarningBody: String,
    val socialReportSentTitle: String,
    val socialReportSentBody: String,
) {
    fun loadError(detail: String): String =
        String.format(Locale.ROOT, loadErrorTemplate, detail)

    fun chatVenueInvite(venueTitle: String): String =
        String.format(Locale.ROOT, chatVenueInviteTemplate, venueTitle)

    fun socialTagBody(actorName: String): String =
        String.format(Locale.ROOT, socialTagBodyTemplate, actorName)

    fun socialCommentBody(actorName: String): String =
        String.format(Locale.ROOT, socialCommentBodyTemplate, actorName)

    fun socialLikeBody(actorName: String): String =
        String.format(Locale.ROOT, socialLikeBodyTemplate, actorName)
}

val NotificationStringsId = NotificationStrings(
    title = "Notifikasi",
    emptyTitle = "Belum ada notifikasi",
    emptySubtitle = "Aktivitas suka, komentar, penandaan, dan info penting akan muncul di sini.",
    periodLast7Days = "7 hari terakhir",
    periodLast30Days = "30 hari terakhir",
    activityLike = "menyukai postingan anda",
    activityComment = "mengomentari postingan anda",
    activityTag = "menandai anda di sebuah postingan",
    activityWarning = "mengirim peringatan admin",
    activityReportSent = "laporan anda berhasil dikirim dan akan segera ditindaklanjuti",

    postDetailTitle = "Detail Postingan",
    periodEarlier = "Lebih lama",
    postNotFoundOrDeleted = "Postingan tidak ditemukan atau telah dihapus.",
    loadErrorGeneric = "Gagal memuat notifikasi.",
    loadErrorTemplate = "Gagal memuat notifikasi: %s",
    postDeletedToast = "Postingan dihapus",
    warningDialogTitle = "Notifikasi Peringatan",
    warningDefaultTitle = "Peringatan Admin",
    warningDefaultBody = "Admin mengirimkan peringatan terkait aktivitas akun atau postingan Anda.",
    reportSentTitle = "Laporan Berhasil Dikirim",
    reportSentDefaultBody = "Laporanmu telah diterima dan akan segera ditinjau serta ditindaklanjuti oleh Admin.",
    viewPostButton = "Lihat Postingan",
    postPhotoPreviewDesc = "Preview foto postingan",
    postPhotoDesc = "Foto postingan",

    channelChatName = "Pesan Chat",
    channelChatDesc = "Notifikasi pesan masuk dan ajakan olahraga di chat",
    channelSocialName = "Aktivitas Sosial",
    channelSocialDesc = "Notifikasi saat ditandai di postingan, dikomentari, atau disukai",
    fallbackFriendName = "Teman",
    fallbackGroupName = "Grup Olahraga",
    fallbackSomeoneName = "Seseorang",
    chatVenueInviteTemplate = "Mengirim ajakan olahraga di %s",
    chatNewMessageFallback = "Mengirim pesan baru",
    socialTagTitle = "Ditandai di Postingan",
    socialTagBodyTemplate = "%s menandai Anda di sebuah postingan.",
    socialCommentTitle = "Komentar Baru",
    socialCommentBodyTemplate = "%s mengomentari postingan Anda.",
    socialLikeTitle = "Suka Baru",
    socialLikeBodyTemplate = "%s menyukai postingan Anda.",
    socialWarningTitle = "Peringatan Admin",
    socialWarningBody = "Admin mengirimkan peringatan terkait postingan atau akun Anda.",
    socialReportSentTitle = "Laporan Berhasil Dikirim",
    socialReportSentBody = "Laporan Anda telah diterima dan akan segera ditinjau oleh Admin.",
)

val NotificationStringsEn = NotificationStrings(
    title = "Notifications",
    emptyTitle = "No notifications yet",
    emptySubtitle = "Likes, comments, tags, and important updates will appear here.",
    periodLast7Days = "Last 7 days",
    periodLast30Days = "Last 30 days",
    activityLike = "liked your post",
    activityComment = "commented on your post",
    activityTag = "tagged you in a post",
    activityWarning = "sent an admin warning",
    activityReportSent = "your report has been submitted and will be reviewed shortly",

    postDetailTitle = "Post Detail",
    periodEarlier = "Earlier",
    postNotFoundOrDeleted = "Post not found or has been deleted.",
    loadErrorGeneric = "Failed to load notifications.",
    loadErrorTemplate = "Failed to load notifications: %s",
    postDeletedToast = "Post deleted",
    warningDialogTitle = "Warning Notification",
    warningDefaultTitle = "Admin Warning",
    warningDefaultBody = "An admin sent a warning regarding your account activity or post.",
    reportSentTitle = "Report Submitted",
    reportSentDefaultBody = "Your report has been received and will be reviewed and followed up by an Admin shortly.",
    viewPostButton = "View Post",
    postPhotoPreviewDesc = "Post photo preview",
    postPhotoDesc = "Post photo",

    channelChatName = "Chat Messages",
    channelChatDesc = "Notifications for incoming messages and workout invites in chat",
    channelSocialName = "Social Activity",
    channelSocialDesc = "Notifications when tagged in a post, commented on, or liked",
    fallbackFriendName = "Friend",
    fallbackGroupName = "Sports Group",
    fallbackSomeoneName = "Someone",
    chatVenueInviteTemplate = "Sent a workout invite at %s",
    chatNewMessageFallback = "Sent a new message",
    socialTagTitle = "Tagged in a Post",
    socialTagBodyTemplate = "%s tagged you in a post.",
    socialCommentTitle = "New Comment",
    socialCommentBodyTemplate = "%s commented on your post.",
    socialLikeTitle = "New Like",
    socialLikeBodyTemplate = "%s liked your post.",
    socialWarningTitle = "Admin Warning",
    socialWarningBody = "An admin sent a warning regarding your post or account.",
    socialReportSentTitle = "Report Submitted",
    socialReportSentBody = "Your report has been received and will be reviewed by an Admin shortly.",
)

val AppStrings.notification: NotificationStrings
    get() = if (language == AppLanguage.EN) NotificationStringsEn else NotificationStringsId
