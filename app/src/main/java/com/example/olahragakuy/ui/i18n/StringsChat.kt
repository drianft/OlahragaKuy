package com.example.olahragakuy.ui.i18n

import java.util.Locale

/**
 * Kamus fitur Chat, Komunitas, Pesan Baru, dan Kehadiran DM (ID ↔ EN).
 */
data class ChatStrings(
    // 1. Logika & Repo Komunitas (GroupManagementLogic & GroupManagementRepository)
    val memberCountSingleTemplate: String,
    val memberCountPluralTemplate: String,
    val roleCreator: String,
    val roleAdmin: String,
    val roleMember: String,
    val fallbackUserName: String,

    val errorCommunityNameEmpty: String,
    val errorCommunityNameTooLongTemplate: String,
    val errorCommunityNameUnchanged: String,
    val errorOnlyCreatorManageAdmins: String,
    val errorOnlyAdminAddMembers: String,
    val errorSelectMinOneMember: String,
    val errorNoValidNewMembers: String,
    val errorMaxMembersExceededTemplate: String,
    val errorOnlyAdminKickMembers: String,
    val errorInvalidSelectedMember: String,
    val errorAdminCannotSelfKick: String,
    val errorNotCommunityMemberTarget: String,
    val errorCreatorCannotBeKicked: String,
    val errorAdminCannotKickPeerAdmin: String,
    val errorNotCommunityMemberSelf: String,
    val errorInvalidCreatorSuccessor: String,
    val errorNoValidCreatorSuccessor: String,

    val errorInvalidRoomOrAccount: String,
    val errorDirectHistoryOnlyPersonal: String,
    val errorNoConversationAccess: String,
    val errorDeleteDirectHistoryFailed: String,
    val errorUploadCommunityPhotoFailed: String,
    val errorInvalidCommunityOrAccount: String,
    val errorInvalidCommunityOrMember: String,
    val errorCommunityNotFoundOrDeleted: String,
    val errorRoomNotCommunity: String,
    val errorOnlyAdminRename: String,
    val errorInvalidAdminList: String,
    val errorRenameCommunityFailed: String,
    val errorPhotoUrlTooLongTemplate: String,
    val errorOnlyAdminUpdatePhoto: String,
    val errorSaveCommunityPhotoFailed: String,
    val errorAddMembersFailed: String,
    val errorAddMembersRetry: String,
    val errorKickMemberFailed: String,
    val errorKickMemberRetry: String,
    val errorUpdateAdminsFailed: String,
    val errorUpdateAdminsRetry: String,
    val errorExitCommunityRetry: String,
    val errorExitAndDeleteCommunityRetry: String,
    val errorLeaveBeforeDeleteArchive: String,
    val errorNoArchiveAccess: String,
    val errorDeleteArchiveRetry: String,
    val errorOnlyCreatorDeleteCommunity: String,
    val errorDeleteCommunityRetry: String,
    val errorPermissionDenied: String,
    val errorConnectionInterrupted: String,
    val errorConversationNotFound: String,

    // 2. Presence DM (UserPresenceManager)
    val presenceOnline: String,
    val presenceOffline: String,

    // 3. Inbox & Dropdown 7 Menu (ChatScreen)
    val inboxTitle: String,
    val filterAll: String,
    val filterUnread: String,
    val filterPeople: String,
    val filterCommunity: String,
    val filterRequests: String,
    val menuSettings: String,
    val menuMarkAllRead: String,
    val selectCategoryDesc: String,
    val activeFilterDesc: String,
    val settingsDialogTitle: String,
    val settingsDialogBody: String,
    val allMarkedReadSnackbar: String,

    // 4. Search Inbox & Empty State ala X
    val searchPlaceholder: String,
    val clearSearchDesc: String,
    val emptyWelcomeTitle: String,
    val emptyWelcomeSubtitle: String,
    val writeMessageButton: String,
    val emptySearchTitle: String,
    val emptySearchSubtitleTemplate: String,
    val emptyUnreadTitle: String,
    val emptyUnreadSubtitle: String,
    val emptyDirectTitle: String,
    val emptyDirectSubtitle: String,
    val emptyGroupsTitle: String,
    val emptyGroupsSubtitle: String,
    val emptyRequestsTitle: String,
    val emptyRequestsSubtitle: String,
    val emptyDefaultTitle: String,
    val emptyDefaultSubtitle: String,

    // 5. Multi-select Bar & Dialog Konfirmasi Hapus/Keluar
    val cancelSelectionDesc: String,
    val selectedCountTemplate: String,
    val deleteSelectedDesc: String,
    val selectedBadgeDesc: String,
    val deleteDmTitle: String,
    val deleteDmBodyTemplate: String,
    val dmHistoryDeletedFeedback: String,
    val batchDeleteSingleTitleTemplate: String,
    val batchDeleteMultiChatsTitleTemplate: String,
    val batchDeleteSelfBody: String,
    val batchExitSingleCommunityTitleTemplate: String,
    val batchExitMultiCommunitiesTitleTemplate: String,
    val batchExitCommunitiesBody: String,
    val actionExitCommunity: String,
    val actionExitAndDeleteFromChat: String,
    val batchMixedTitleTemplate: String,
    val batchMixedBodyTemplate: String,
    val batchExitedSingleFeedback: String,
    val batchExitedMultiFeedbackTemplate: String,
    val batchDeletedSingleFeedback: String,
    val batchDeletedMultiFeedbackTemplate: String,
    val batchPartialFailureTemplate: String,
    val batchProcessFailedFallback: String,
    val chooseCreatorSuccessorTitle: String,

    // 6. Ruang Chat Detail (Header, Timeline, Input, Banner Arsip, VenueInviteCard, Toast)
    val dateToday: String,
    val dateYesterday: String,
    val openCommunityInfoLabel: String,
    val openProfileLabelTemplate: String,
    val openSenderProfileLabelTemplate: String,
    val communityInfoDesc: String,
    val chatOptionsDesc: String,
    val menuDeleteChatHistory: String,
    val archivedPreviewText: String,
    val archivedReadOnlyBanner: String,
    val messageInputPlaceholder: String,
    val sendMessageDesc: String,
    val venueInviteViewButton: String,
    val openingVenueDetailTemplate: String,
    val communityDeletedFeedback: String,
    val sendErrorNotMemberToast: String,
    val sendErrorNotMemberDetailToast: String,
    val sendErrorGenericToast: String,
    val fallbackFriendName: String,
    val fallbackYouName: String,
    val createCommunityNetworkError: String,
    val createCommunityGenericError: String,

    // 7. Layar Pesan Baru & Buat Komunitas (NewChatFlowScreens)
    val newChatTitle: String,
    val newChatToLabel: String,
    val newChatSearchPlaceholder: String,
    val createCommunityTitle: String,
    val createCommunityRowSubtitle: String,
    val addMembersSubtitle: String,
    val addMembersSelectedSubtitleTemplate: String,
    val communityNamePlaceholder: String,
    val searchMembersPlaceholder: String,
    val clearTextDesc: String,
    val removeSelectedMemberDescTemplate: String,
    val contactsEmptyTitle: String,
    val contactsEmptySubtitle: String,
    val membersEmptyTitle: String,
    val membersEmptySubtitle: String,
    val contactsNotFoundTitle: String,
    val contactsNotFoundSubtitleTemplate: String,
    val resetSearchButton: String,

    // 8. Info Komunitas & Sub-Layar (GroupInfoScreen)
    val communityInfoTitle: String,
    val changePhotoButton: String,
    val uploadingPhotoLabel: String,
    val changeCommunityPhotoDesc: String,
    val renameCommunityDesc: String,
    val communityFallbackName: String,
    val communityMetaSubtitleTemplate: String,
    val youAreCreatorLabel: String,
    val youAreAdminLabel: String,
    val currentUserSuffixTemplate: String,
    val manageAdminsTitle: String,
    val manageAdminsSubtitle: String,
    val manageAdminsHelperNote: String,
    val seeAllMembersTemplate: String,
    val allMembersTitleTemplate: String,
    val kickMemberDescTemplate: String,
    val dismissErrorDesc: String,
    val deleteCommunityAction: String,
    val addButton: String,
    val sharePreviousHistoryTitle: String,
    val sharePreviousHistoryOnSubtitle: String,
    val sharePreviousHistoryOffSubtitle: String,
    val allContactsAlreadyJoinedMessage: String,
    val renameCommunityDialogTitle: String,
    val kickMemberDialogTitleTemplate: String,
    val kickMemberDialogBody: String,
    val kickMemberConfirmButton: String,
    val transferCreatorDialogTitle: String,
    val transferCreatorDialogBody: String,
    val transferAndExitButton: String,
    val exitCommunityDialogTitle: String,
    val exitCommunityLastMemberBody: String,
    val exitCommunityNormalBody: String,
    val exitConfirmButton: String,
    val deleteCommunityDialogTitleTemplate: String,
    val deleteCommunityDialogBody: String,
    val deleteArchiveDialogTitle: String,
    val deleteArchiveDialogBodyTemplate: String,
    val photoUpdatedFeedback: String,
    val waitingPhotoUploadToast: String,
    val communityRenamedFeedback: String,
    val memberAddedSingleFeedbackTemplate: String,
    val membersAddedCountFeedbackTemplate: String,
    val membersAddedShortFeedbackTemplate: String,
    val memberKickedFeedbackTemplate: String,
    val adminsListUpdatedFeedback: String,
    val adminRolesUpdatedFeedback: String,
    val adminPromotedSingleFeedback: String,
    val adminPromotedMultiFeedbackTemplate: String,
    val adminDemotedSingleFeedback: String,
    val adminDemotedMultiFeedbackTemplate: String,
    val creatorTransferredAndExitedPreviewFeedback: String,
    val creatorTransferredAndExitedFeedback: String,
    val communityDeletedNoMembersFeedback: String,
    val communityDeletedSuccessFeedback: String,
    val communityRemovedFromChatFeedback: String,
) {
    fun memberCountLabel(count: Int): String {
        val safeCount = count.coerceAtLeast(0)
        val template = if (safeCount == 1) memberCountSingleTemplate else memberCountPluralTemplate
        return String.format(Locale.ROOT, template, safeCount)
    }

    fun errorCommunityNameTooLong(maxLength: Int): String =
        String.format(Locale.ROOT, errorCommunityNameTooLongTemplate, maxLength)

    fun errorMaxMembersExceeded(maxMembers: Int): String =
        String.format(Locale.ROOT, errorMaxMembersExceededTemplate, maxMembers)

    fun errorPhotoUrlTooLong(maxLength: Int): String =
        String.format(Locale.ROOT, errorPhotoUrlTooLongTemplate, maxLength)

    fun emptySearchSubtitle(query: String): String =
        String.format(Locale.ROOT, emptySearchSubtitleTemplate, query)

    fun selectedCount(count: Int): String =
        String.format(Locale.ROOT, selectedCountTemplate, count)

    fun deleteDmBody(peerName: String): String =
        String.format(Locale.ROOT, deleteDmBodyTemplate, peerName)

    fun batchDeleteSingleTitle(roomName: String): String =
        String.format(Locale.ROOT, batchDeleteSingleTitleTemplate, roomName)

    fun batchDeleteMultiChatsTitle(count: Int): String =
        String.format(Locale.ROOT, batchDeleteMultiChatsTitleTemplate, count)

    fun batchExitSingleCommunityTitle(communityName: String): String =
        String.format(Locale.ROOT, batchExitSingleCommunityTitleTemplate, communityName)

    fun batchExitMultiCommunitiesTitle(count: Int): String =
        String.format(Locale.ROOT, batchExitMultiCommunitiesTitleTemplate, count)

    fun batchMixedTitle(totalCount: Int): String =
        String.format(Locale.ROOT, batchMixedTitleTemplate, totalCount)

    fun batchMixedBody(selfDeletableCount: Int, activeCommunityCount: Int): String =
        String.format(Locale.ROOT, batchMixedBodyTemplate, selfDeletableCount, activeCommunityCount)

    fun batchExitedMultiFeedback(count: Int): String =
        String.format(Locale.ROOT, batchExitedMultiFeedbackTemplate, count)

    fun batchDeletedMultiFeedback(count: Int): String =
        String.format(Locale.ROOT, batchDeletedMultiFeedbackTemplate, count)

    fun batchPartialFailure(successCount: Int, failureCount: Int, lastError: String): String =
        String.format(Locale.ROOT, batchPartialFailureTemplate, successCount, failureCount, lastError).trim()

    fun openProfileLabel(name: String): String =
        String.format(Locale.ROOT, openProfileLabelTemplate, name)

    fun openSenderProfileLabel(name: String): String =
        String.format(Locale.ROOT, openSenderProfileLabelTemplate, name)

    fun openingVenueDetail(venueTitle: String): String =
        String.format(Locale.ROOT, openingVenueDetailTemplate, venueTitle)

    fun addMembersSelectedSubtitle(count: Int): String =
        String.format(Locale.ROOT, addMembersSelectedSubtitleTemplate, count)

    fun removeSelectedMemberDesc(name: String): String =
        String.format(Locale.ROOT, removeSelectedMemberDescTemplate, name)

    fun contactsNotFoundSubtitle(query: String): String =
        String.format(Locale.ROOT, contactsNotFoundSubtitleTemplate, query)

    fun communityMetaSubtitle(memberCountLabel: String): String =
        String.format(Locale.ROOT, communityMetaSubtitleTemplate, memberCountLabel)

    fun withCurrentUserSuffix(name: String): String =
        String.format(Locale.ROOT, currentUserSuffixTemplate, name)

    fun seeAllMembers(memberCountLabel: String): String =
        String.format(Locale.ROOT, seeAllMembersTemplate, memberCountLabel)

    fun allMembersTitle(count: Int): String =
        String.format(Locale.ROOT, allMembersTitleTemplate, count)

    fun kickMemberDesc(name: String): String =
        String.format(Locale.ROOT, kickMemberDescTemplate, name)

    fun kickMemberDialogTitle(name: String): String =
        String.format(Locale.ROOT, kickMemberDialogTitleTemplate, name)

    fun deleteCommunityDialogTitle(name: String): String =
        String.format(Locale.ROOT, deleteCommunityDialogTitleTemplate, name)

    fun deleteArchiveDialogBody(name: String): String =
        String.format(Locale.ROOT, deleteArchiveDialogBodyTemplate, name)

    fun memberAddedSingleFeedback(name: String): String =
        String.format(Locale.ROOT, memberAddedSingleFeedbackTemplate, name)

    fun membersAddedCountFeedback(count: Int): String =
        String.format(Locale.ROOT, membersAddedCountFeedbackTemplate, count)

    fun membersAddedShortFeedback(count: Int): String =
        String.format(Locale.ROOT, membersAddedShortFeedbackTemplate, count)

    fun memberKickedFeedback(name: String): String =
        String.format(Locale.ROOT, memberKickedFeedbackTemplate, name)

    fun adminPromotedMultiFeedback(count: Int): String =
        String.format(Locale.ROOT, adminPromotedMultiFeedbackTemplate, count)

    fun adminDemotedMultiFeedback(count: Int): String =
        String.format(Locale.ROOT, adminDemotedMultiFeedbackTemplate, count)
}

val ChatStringsId = ChatStrings(
    memberCountSingleTemplate = "%d anggota",
    memberCountPluralTemplate = "%d anggota",
    roleCreator = "Creator",
    roleAdmin = "Admin",
    roleMember = "Anggota",
    fallbackUserName = "Pengguna",

    errorCommunityNameEmpty = "Nama komunitas tidak boleh kosong.",
    errorCommunityNameTooLongTemplate = "Nama komunitas maksimal %d karakter.",
    errorCommunityNameUnchanged = "Nama komunitas tidak berubah.",
    errorOnlyCreatorManageAdmins = "Hanya Creator yang dapat mengelola Admin komunitas",
    errorOnlyAdminAddMembers = "Hanya admin komunitas yang dapat menambahkan anggota.",
    errorSelectMinOneMember = "Pilih minimal satu anggota untuk ditambahkan.",
    errorNoValidNewMembers = "Tidak ada anggota baru yang valid untuk ditambahkan.",
    errorMaxMembersExceededTemplate = "Jumlah anggota komunitas maksimal %d orang.",
    errorOnlyAdminKickMembers = "Hanya admin komunitas yang dapat mengeluarkan anggota.",
    errorInvalidSelectedMember = "Anggota yang dipilih tidak valid.",
    errorAdminCannotSelfKick = "Admin tidak dapat mengeluarkan diri sendiri. Gunakan opsi Keluar dari komunitas.",
    errorNotCommunityMemberTarget = "Pengguna tersebut bukan anggota komunitas ini.",
    errorCreatorCannotBeKicked = "Creator komunitas tidak dapat dikeluarkan",
    errorAdminCannotKickPeerAdmin = "Admin tidak dapat mengeluarkan sesama Admin",
    errorNotCommunityMemberSelf = "Anda bukan anggota komunitas ini.",
    errorInvalidCreatorSuccessor = "Penerus Creator harus berasal dari anggota aktif yang tersisa.",
    errorNoValidCreatorSuccessor = "Tidak ditemukan penerus Creator yang valid.",

    errorInvalidRoomOrAccount = "Data ruang obrolan atau akun tidak valid.",
    errorDirectHistoryOnlyPersonal = "Fitur hapus riwayat chat hanya tersedia untuk obrolan personal.",
    errorNoConversationAccess = "Anda tidak memiliki akses ke percakapan ini.",
    errorDeleteDirectHistoryFailed = "Gagal menghapus riwayat percakapan. Coba lagi.",
    errorUploadCommunityPhotoFailed = "Gagal mengunggah foto komunitas. Coba lagi.",
    errorInvalidCommunityOrAccount = "Data komunitas atau akun tidak valid.",
    errorInvalidCommunityOrMember = "Data komunitas atau anggota tidak valid.",
    errorCommunityNotFoundOrDeleted = "Komunitas tidak ditemukan atau sudah dihapus.",
    errorRoomNotCommunity = "Ruang obrolan ini bukan komunitas.",
    errorOnlyAdminRename = "Hanya admin komunitas yang dapat mengganti nama.",
    errorInvalidAdminList = "Daftar admin komunitas tidak valid.",
    errorRenameCommunityFailed = "Gagal mengganti nama komunitas. Coba lagi.",
    errorPhotoUrlTooLongTemplate = "URL foto komunitas melebihi batas %d karakter.",
    errorOnlyAdminUpdatePhoto = "Hanya admin komunitas yang dapat mengganti foto.",
    errorSaveCommunityPhotoFailed = "Gagal menyimpan foto komunitas. Coba lagi.",
    errorAddMembersFailed = "Gagal menambahkan anggota komunitas.",
    errorAddMembersRetry = "Gagal menambahkan anggota. Coba lagi.",
    errorKickMemberFailed = "Gagal mengeluarkan anggota komunitas.",
    errorKickMemberRetry = "Gagal mengeluarkan anggota. Coba lagi.",
    errorUpdateAdminsFailed = "Gagal memperbarui daftar Admin komunitas.",
    errorUpdateAdminsRetry = "Gagal memperbarui daftar Admin. Coba lagi.",
    errorExitCommunityRetry = "Gagal keluar dari komunitas. Coba lagi.",
    errorExitAndDeleteCommunityRetry = "Gagal keluar dan menghapus komunitas dari daftar chat. Coba lagi.",
    errorLeaveBeforeDeleteArchive = "Keluar dari komunitas terlebih dahulu sebelum menghapusnya dari daftar chat.",
    errorNoArchiveAccess = "Anda tidak memiliki akses ke arsip komunitas ini.",
    errorDeleteArchiveRetry = "Gagal menghapus komunitas dari daftar chat. Coba lagi.",
    errorOnlyCreatorDeleteCommunity = "Hanya Creator yang dapat menghapus komunitas secara permanen",
    errorDeleteCommunityRetry = "Gagal menghapus komunitas. Coba lagi.",
    errorPermissionDenied = "Anda tidak memiliki izin untuk melakukan aksi ini.",
    errorConnectionInterrupted = "Koneksi terganggu. Periksa internet Anda lalu coba lagi.",
    errorConversationNotFound = "Data percakapan tidak ditemukan atau sudah dihapus.",

    presenceOnline = "Online",
    presenceOffline = "Offline",

    inboxTitle = "Pesan",
    filterAll = "Semua",
    filterUnread = "Belum dibaca",
    filterPeople = "Orang",
    filterCommunity = "Komunitas",
    filterRequests = "Permintaan",
    menuSettings = "Pengaturan",
    menuMarkAllRead = "Tandai semua dibaca",
    selectCategoryDesc = "Pilih kategori pesan",
    activeFilterDesc = "Aktif",
    settingsDialogTitle = "Pengaturan Pesan",
    settingsDialogBody = "Fitur pengaturan pesan masih dalam tahap pengembangan.",
    allMarkedReadSnackbar = "Semua pesan ditandai telah dibaca",

    searchPlaceholder = "Cari pesan",
    clearSearchDesc = "Hapus pencarian",
    emptyWelcomeTitle = "Selamat datang di kotak masuk!",
    emptyWelcomeSubtitle = "Mulai percakapan, bagikan lokasi olahraga, atau buat komunitas baru dengan temanmu.",
    writeMessageButton = "Tulis pesan",
    emptySearchTitle = "Tidak ditemukan",
    emptySearchSubtitleTemplate = "Tidak ada obrolan yang cocok dengan \"%s\".",
    emptyUnreadTitle = "Semua pesan sudah dibaca",
    emptyUnreadSubtitle = "Kamu tidak memiliki pesan yang belum dibaca saat ini.",
    emptyDirectTitle = "Belum ada percakapan personal",
    emptyDirectSubtitle = "Ketuk tombol pesan baru di kanan bawah untuk mulai chat dengan temanmu.",
    emptyGroupsTitle = "Belum ada komunitas",
    emptyGroupsSubtitle = "Buat komunitas baru untuk olahraga bareng temanmu.",
    emptyRequestsTitle = "Belum ada permintaan pesan",
    emptyRequestsSubtitle = "Pesan masuk dari pengguna yang belum kamu ikuti akan tampil di sini.",
    emptyDefaultTitle = "Belum ada percakapan",
    emptyDefaultSubtitle = "Mulai percakapan baru dengan teman olahragamu.",

    cancelSelectionDesc = "Batalkan pilihan",
    selectedCountTemplate = "%d dipilih",
    deleteSelectedDesc = "Hapus percakapan terpilih",
    selectedBadgeDesc = "Terpilih",
    deleteDmTitle = "Hapus riwayat chat?",
    deleteDmBodyTemplate = "Percakapan dengan %s hanya akan dihapus dari akunmu. Lawan bicara tetap dapat melihat riwayat chat ini.",
    dmHistoryDeletedFeedback = "Riwayat chat dihapus",
    batchDeleteSingleTitleTemplate = "Hapus \"%s\"?",
    batchDeleteMultiChatsTitleTemplate = "Hapus %d chat?",
    batchDeleteSelfBody = "Percakapan terpilih hanya akan dihapus dari daftar chat akunmu. Riwayat pesan di akun pengguna lain tidak akan terhapus.",
    batchExitSingleCommunityTitleTemplate = "Keluar dari \"%s\"?",
    batchExitMultiCommunitiesTitleTemplate = "Keluar dari %d komunitas?",
    batchExitCommunitiesBody = "Pilih keluar saja agar riwayat pesan sebelumnya tetap tersimpan di chatmu, atau keluar sekaligus menghapusnya dari daftar chat akunmu saja. Komunitas di akun anggota lain tidak akan terhapus.",
    actionExitCommunity = "Keluar dari komunitas",
    actionExitAndDeleteFromChat = "Keluar & hapus dari chat",
    batchMixedTitleTemplate = "Hapus %d percakapan?",
    batchMixedBodyTemplate = "%1\$d chat akan dihapus dari akunmu, dan kamu akan keluar sekaligus menghapus %2\$d komunitas aktif dari daftar chat akunmu saja. Komunitas dan pesan di akun lain tidak akan terhapus.",
    batchExitedSingleFeedback = "Berhasil keluar dari komunitas",
    batchExitedMultiFeedbackTemplate = "Berhasil keluar dari %d komunitas",
    batchDeletedSingleFeedback = "Percakapan dihapus dari daftar chat",
    batchDeletedMultiFeedbackTemplate = "%d percakapan dihapus dari daftar chat",
    batchPartialFailureTemplate = "%1\$d berhasil diproses, %2\$d gagal. %3\$s",
    batchProcessFailedFallback = "Gagal memproses percakapan terpilih. Coba lagi.",
    chooseCreatorSuccessorTitle = "Pilih penerus Creator",

    dateToday = "Hari ini",
    dateYesterday = "Kemarin",
    openCommunityInfoLabel = "Buka Info Komunitas",
    openProfileLabelTemplate = "Buka Profil %s",
    openSenderProfileLabelTemplate = "Buka profil %s",
    communityInfoDesc = "Info Komunitas",
    chatOptionsDesc = "Opsi chat",
    menuDeleteChatHistory = "Hapus riwayat chat",
    archivedPreviewText = "Kamu bukan lagi anggota komunitas ini",
    archivedReadOnlyBanner = "Kamu tidak lagi dapat mengirim pesan karena bukan lagi anggota komunitas ini.",
    messageInputPlaceholder = "Tulis pesan...",
    sendMessageDesc = "Kirim pesan",
    venueInviteViewButton = "Lihat",
    openingVenueDetailTemplate = "Membuka detail lokasi %s.",
    communityDeletedFeedback = "Komunitas ini telah dihapus",
    sendErrorNotMemberToast = "Kamu bukan lagi anggota komunitas ini",
    sendErrorNotMemberDetailToast = "Gagal mengirim pesan: kamu bukan lagi anggota komunitas ini",
    sendErrorGenericToast = "Gagal mengirim pesan. Silakan coba lagi.",
    fallbackFriendName = "Teman",
    fallbackYouName = "Anda",
    createCommunityNetworkError = "Gagal membuat komunitas. Periksa koneksi lalu coba lagi.",
    createCommunityGenericError = "Gagal membuat komunitas. Coba lagi.",

    newChatTitle = "Pesan baru",
    newChatToLabel = "Kepada:",
    newChatSearchPlaceholder = "Nama atau @username",
    createCommunityTitle = "Buat komunitas",
    createCommunityRowSubtitle = "Mulai obrolan grup dengan teman",
    addMembersSubtitle = "Tambah anggota",
    addMembersSelectedSubtitleTemplate = "Tambah anggota · %d dipilih",
    communityNamePlaceholder = "Nama komunitas",
    searchMembersPlaceholder = "Cari anggota",
    clearTextDesc = "Hapus teks",
    removeSelectedMemberDescTemplate = "Hapus %s",
    contactsEmptyTitle = "Belum ada kontak tersedia",
    contactsEmptySubtitle = "Ikuti pengguna lain agar bisa langsung memulai percakapan.",
    membersEmptyTitle = "Belum ada anggota tersedia",
    membersEmptySubtitle = "Daftar teman akan muncul di sini untuk ditambahkan ke komunitas.",
    contactsNotFoundTitle = "Kontak tidak ditemukan",
    contactsNotFoundSubtitleTemplate = "Tidak ada pengguna yang cocok dengan \"%s\".",
    resetSearchButton = "Reset pencarian",

    communityInfoTitle = "Info Komunitas",
    changePhotoButton = "Ubah foto",
    uploadingPhotoLabel = "Mengunggah foto...",
    changeCommunityPhotoDesc = "Ubah foto komunitas",
    renameCommunityDesc = "Ganti nama komunitas",
    communityFallbackName = "Komunitas",
    communityMetaSubtitleTemplate = "Komunitas · %s",
    youAreCreatorLabel = "Anda adalah Creator",
    youAreAdminLabel = "Anda adalah Admin",
    currentUserSuffixTemplate = "%s (Anda)",
    manageAdminsTitle = "Kelola Admin",
    manageAdminsSubtitle = "Angkat atau cabut admin komunitas",
    manageAdminsHelperNote = "Pilih anggota yang diberi peran Admin. Creator selalu mempertahankan seluruh wewenang dan tidak dapat dicabut.",
    seeAllMembersTemplate = "Lihat semua (%s)",
    allMembersTitleTemplate = "Semua Anggota (%d)",
    kickMemberDescTemplate = "Keluarkan %s",
    dismissErrorDesc = "Tutup pesan error",
    deleteCommunityAction = "Hapus komunitas",
    addButton = "Tambah",
    sharePreviousHistoryTitle = "Bagikan riwayat chat sebelumnya",
    sharePreviousHistoryOnSubtitle = "Anggota baru dapat membaca riwayat pesan sebelumnya",
    sharePreviousHistoryOffSubtitle = "Anggota baru hanya melihat pesan mulai sejak bergabung",
    allContactsAlreadyJoinedMessage = "Semua kontak sudah tergabung di komunitas ini.",
    renameCommunityDialogTitle = "Ganti nama komunitas",
    kickMemberDialogTitleTemplate = "Keluarkan %s?",
    kickMemberDialogBody = "Anggota ini akan dikeluarkan dari komunitas dan tidak lagi dapat mengirim atau menerima pesan di sini.",
    kickMemberConfirmButton = "Keluarkan",
    transferCreatorDialogTitle = "Pindahkan peran Creator ke:",
    transferCreatorDialogBody = "Pilih anggota yang akan meneruskan peran Creator sebelum kamu keluar dari komunitas ini.",
    transferAndExitButton = "Pindahkan & Keluar",
    exitCommunityDialogTitle = "Keluar dari komunitas?",
    exitCommunityLastMemberBody = "Kamu adalah satu-satunya anggota tersisa. Keluar akan menghapus komunitas ini secara permanen.",
    exitCommunityNormalBody = "Kamu akan keluar dari komunitas ini. Kamu tetap bisa membaca chat sebelumnya, tetapi tidak lagi menerima atau dapat mengirim pesan baru.",
    exitConfirmButton = "Keluar",
    deleteCommunityDialogTitleTemplate = "Hapus komunitas \"%s\"?",
    deleteCommunityDialogBody = "Komunitas ini akan dihapus permanen untuk seluruh anggota dan tindakan ini tidak dapat dibatalkan.",
    deleteArchiveDialogTitle = "Hapus komunitas dari chat?",
    deleteArchiveDialogBodyTemplate = "Komunitas \"%s\" hanya akan dihapus dari daftar chat akunmu. Komunitas dan riwayat pesan di akun anggota lain tidak akan terhapus.",
    photoUpdatedFeedback = "Foto komunitas diperbarui",
    waitingPhotoUploadToast = "Menunggu koneksi untuk mengunggah foto...",
    communityRenamedFeedback = "Nama komunitas diperbarui",
    memberAddedSingleFeedbackTemplate = "%s ditambahkan ke komunitas",
    membersAddedCountFeedbackTemplate = "%d anggota ditambahkan ke komunitas",
    membersAddedShortFeedbackTemplate = "%d anggota ditambahkan",
    memberKickedFeedbackTemplate = "%s dikeluarkan dari komunitas",
    adminsListUpdatedFeedback = "Daftar Admin diperbarui",
    adminRolesUpdatedFeedback = "Peran Admin diperbarui",
    adminPromotedSingleFeedback = "1 anggota diangkat menjadi Admin",
    adminPromotedMultiFeedbackTemplate = "%d anggota diangkat menjadi Admin",
    adminDemotedSingleFeedback = "Peran Admin dicabut dari 1 anggota",
    adminDemotedMultiFeedbackTemplate = "Peran Admin dicabut dari %d anggota",
    creatorTransferredAndExitedPreviewFeedback = "Peran Creator dipindahkan & kamu keluar dari komunitas",
    creatorTransferredAndExitedFeedback = "Peran Creator dipindahkan & berhasil keluar dari komunitas",
    communityDeletedNoMembersFeedback = "Komunitas dihapus karena tidak ada anggota tersisa",
    communityDeletedSuccessFeedback = "Komunitas berhasil dihapus",
    communityRemovedFromChatFeedback = "Komunitas dihapus dari daftar chatmu",
)

val ChatStringsEn = ChatStrings(
    memberCountSingleTemplate = "%d member",
    memberCountPluralTemplate = "%d members",
    roleCreator = "Creator",
    roleAdmin = "Admin",
    roleMember = "Member",
    fallbackUserName = "User",

    errorCommunityNameEmpty = "Community name cannot be empty.",
    errorCommunityNameTooLongTemplate = "Community name can be at most %d characters.",
    errorCommunityNameUnchanged = "Community name has not changed.",
    errorOnlyCreatorManageAdmins = "Only the Creator can manage community Admins",
    errorOnlyAdminAddMembers = "Only community admins can add members.",
    errorSelectMinOneMember = "Select at least one member to add.",
    errorNoValidNewMembers = "No valid new members to add.",
    errorMaxMembersExceededTemplate = "A community can have at most %d members.",
    errorOnlyAdminKickMembers = "Only community admins can remove members.",
    errorInvalidSelectedMember = "Selected member is invalid.",
    errorAdminCannotSelfKick = "Admins cannot remove themselves. Use the Leave community option instead.",
    errorNotCommunityMemberTarget = "That user is not a member of this community.",
    errorCreatorCannotBeKicked = "The community Creator cannot be removed",
    errorAdminCannotKickPeerAdmin = "Admins cannot remove fellow Admins",
    errorNotCommunityMemberSelf = "You are not a member of this community.",
    errorInvalidCreatorSuccessor = "The Creator successor must be an active remaining member.",
    errorNoValidCreatorSuccessor = "No valid Creator successor was found.",

    errorInvalidRoomOrAccount = "Invalid chat room or account data.",
    errorDirectHistoryOnlyPersonal = "Clear chat history is only available for direct chats.",
    errorNoConversationAccess = "You don't have access to this conversation.",
    errorDeleteDirectHistoryFailed = "Failed to clear chat history. Please try again.",
    errorUploadCommunityPhotoFailed = "Failed to upload community photo. Please try again.",
    errorInvalidCommunityOrAccount = "Invalid community or account data.",
    errorInvalidCommunityOrMember = "Invalid community or member data.",
    errorCommunityNotFoundOrDeleted = "Community not found or has been deleted.",
    errorRoomNotCommunity = "This chat room is not a community.",
    errorOnlyAdminRename = "Only community admins can rename the community.",
    errorInvalidAdminList = "Invalid community admin list.",
    errorRenameCommunityFailed = "Failed to rename community. Please try again.",
    errorPhotoUrlTooLongTemplate = "Community photo URL exceeds the %d-character limit.",
    errorOnlyAdminUpdatePhoto = "Only community admins can change the photo.",
    errorSaveCommunityPhotoFailed = "Failed to save community photo. Please try again.",
    errorAddMembersFailed = "Failed to add community members.",
    errorAddMembersRetry = "Failed to add members. Please try again.",
    errorKickMemberFailed = "Failed to remove community member.",
    errorKickMemberRetry = "Failed to remove member. Please try again.",
    errorUpdateAdminsFailed = "Failed to update community Admin list.",
    errorUpdateAdminsRetry = "Failed to update Admin list. Please try again.",
    errorExitCommunityRetry = "Failed to leave the community. Please try again.",
    errorExitAndDeleteCommunityRetry = "Failed to leave and remove the community from your chat list. Please try again.",
    errorLeaveBeforeDeleteArchive = "Leave the community first before removing it from your chat list.",
    errorNoArchiveAccess = "You don't have access to this community archive.",
    errorDeleteArchiveRetry = "Failed to remove the community from your chat list. Please try again.",
    errorOnlyCreatorDeleteCommunity = "Only the Creator can permanently delete this community",
    errorDeleteCommunityRetry = "Failed to delete community. Please try again.",
    errorPermissionDenied = "You don't have permission to perform this action.",
    errorConnectionInterrupted = "Connection interrupted. Check your internet and try again.",
    errorConversationNotFound = "Conversation not found or has been deleted.",

    presenceOnline = "Online",
    presenceOffline = "Offline",

    inboxTitle = "Chat",
    filterAll = "All",
    filterUnread = "Unread",
    filterPeople = "People",
    filterCommunity = "Community",
    filterRequests = "Requests",
    menuSettings = "Settings",
    menuMarkAllRead = "Mark all as read",
    selectCategoryDesc = "Select message category",
    activeFilterDesc = "Active",
    settingsDialogTitle = "Message Settings",
    settingsDialogBody = "Message settings are currently under development.",
    allMarkedReadSnackbar = "All messages marked as read",

    searchPlaceholder = "Search messages",
    clearSearchDesc = "Clear search",
    emptyWelcomeTitle = "Welcome to your inbox!",
    emptyWelcomeSubtitle = "Start a conversation, share a workout venue, or create a new community with your friends.",
    writeMessageButton = "Write a message",
    emptySearchTitle = "No results",
    emptySearchSubtitleTemplate = "No chats matching \"%s\".",
    emptyUnreadTitle = "All caught up",
    emptyUnreadSubtitle = "You have no unread messages right now.",
    emptyDirectTitle = "No direct chats yet",
    emptyDirectSubtitle = "Tap the new message button at the bottom right to start chatting with a friend.",
    emptyGroupsTitle = "No communities yet",
    emptyGroupsSubtitle = "Create a new community to work out together with your friends.",
    emptyRequestsTitle = "No message requests yet",
    emptyRequestsSubtitle = "Incoming messages from people you don't follow will appear here.",
    emptyDefaultTitle = "No conversations yet",
    emptyDefaultSubtitle = "Start a new conversation with your workout friends.",

    cancelSelectionDesc = "Cancel selection",
    selectedCountTemplate = "%d selected",
    deleteSelectedDesc = "Delete selected conversations",
    selectedBadgeDesc = "Selected",
    deleteDmTitle = "Clear chat history?",
    deleteDmBodyTemplate = "Your conversation with %s will only be removed from your account. The other person will still be able to see this chat history.",
    dmHistoryDeletedFeedback = "Chat history cleared",
    batchDeleteSingleTitleTemplate = "Delete \"%s\"?",
    batchDeleteMultiChatsTitleTemplate = "Delete %d chats?",
    batchDeleteSelfBody = "Selected conversations will only be removed from your chat list. Message history on other users' accounts won't be deleted.",
    batchExitSingleCommunityTitleTemplate = "Leave \"%s\"?",
    batchExitMultiCommunitiesTitleTemplate = "Leave %d communities?",
    batchExitCommunitiesBody = "Choose Leave community to keep previous messages in your chat, or Leave & delete from chat to remove it from your chat list only. The community won't be deleted for other members.",
    actionExitCommunity = "Leave community",
    actionExitAndDeleteFromChat = "Leave & delete from chat",
    batchMixedTitleTemplate = "Delete %d conversations?",
    batchMixedBodyTemplate = "%1\$d chat(s) will be removed from your account, and you will leave and remove %2\$d active community(ies) from your chat list only. Communities and messages on other accounts won't be deleted.",
    batchExitedSingleFeedback = "Left the community",
    batchExitedMultiFeedbackTemplate = "Left %d communities",
    batchDeletedSingleFeedback = "Conversation removed from chat list",
    batchDeletedMultiFeedbackTemplate = "%d conversations removed from chat list",
    batchPartialFailureTemplate = "%1\$d succeeded, %2\$d failed. %3\$s",
    batchProcessFailedFallback = "Failed to process selected conversations. Please try again.",
    chooseCreatorSuccessorTitle = "Choose Creator successor",

    dateToday = "Today",
    dateYesterday = "Yesterday",
    openCommunityInfoLabel = "Open Community Info",
    openProfileLabelTemplate = "Open %s's Profile",
    openSenderProfileLabelTemplate = "Open %s's profile",
    communityInfoDesc = "Community Info",
    chatOptionsDesc = "Chat options",
    menuDeleteChatHistory = "Clear chat history",
    archivedPreviewText = "You are no longer a member of this community",
    archivedReadOnlyBanner = "You can no longer send messages because you are no longer a member of this community.",
    messageInputPlaceholder = "Write a message...",
    sendMessageDesc = "Send message",
    venueInviteViewButton = "View",
    openingVenueDetailTemplate = "Opening venue details for %s.",
    communityDeletedFeedback = "This community has been deleted",
    sendErrorNotMemberToast = "You are no longer a member of this community",
    sendErrorNotMemberDetailToast = "Failed to send message: you are no longer a member of this community",
    sendErrorGenericToast = "Failed to send message. Please try again.",
    fallbackFriendName = "Friend",
    fallbackYouName = "You",
    createCommunityNetworkError = "Failed to create community. Check your connection and try again.",
    createCommunityGenericError = "Failed to create community. Please try again.",

    newChatTitle = "New message",
    newChatToLabel = "To:",
    newChatSearchPlaceholder = "Name or @username",
    createCommunityTitle = "Create community",
    createCommunityRowSubtitle = "Start a group chat with friends",
    addMembersSubtitle = "Add members",
    addMembersSelectedSubtitleTemplate = "Add members · %d selected",
    communityNamePlaceholder = "Community name",
    searchMembersPlaceholder = "Search members",
    clearTextDesc = "Clear text",
    removeSelectedMemberDescTemplate = "Remove %s",
    contactsEmptyTitle = "No contacts available yet",
    contactsEmptySubtitle = "Follow other users to start a conversation right away.",
    membersEmptyTitle = "No members available yet",
    membersEmptySubtitle = "Your friends list will appear here to add to the community.",
    contactsNotFoundTitle = "No contacts found",
    contactsNotFoundSubtitleTemplate = "No users matching \"%s\".",
    resetSearchButton = "Reset search",

    communityInfoTitle = "Community Info",
    changePhotoButton = "Change photo",
    uploadingPhotoLabel = "Uploading photo...",
    changeCommunityPhotoDesc = "Change community photo",
    renameCommunityDesc = "Rename community",
    communityFallbackName = "Community",
    communityMetaSubtitleTemplate = "Community · %s",
    youAreCreatorLabel = "You are the Creator",
    youAreAdminLabel = "You are an Admin",
    currentUserSuffixTemplate = "%s (You)",
    manageAdminsTitle = "Manage Admins",
    manageAdminsSubtitle = "Promote or demote community admins",
    manageAdminsHelperNote = "Select members to assign the Admin role. The Creator always retains full permissions and cannot be demoted.",
    seeAllMembersTemplate = "See all (%s)",
    allMembersTitleTemplate = "All Members (%d)",
    kickMemberDescTemplate = "Remove %s",
    dismissErrorDesc = "Dismiss error message",
    deleteCommunityAction = "Delete community",
    addButton = "Add",
    sharePreviousHistoryTitle = "Share previous chat history",
    sharePreviousHistoryOnSubtitle = "New members can read previous chat messages",
    sharePreviousHistoryOffSubtitle = "New members will only see messages sent after joining",
    allContactsAlreadyJoinedMessage = "All contacts are already in this community.",
    renameCommunityDialogTitle = "Rename community",
    kickMemberDialogTitleTemplate = "Remove %s?",
    kickMemberDialogBody = "This member will be removed from the community and will no longer be able to send or receive messages here.",
    kickMemberConfirmButton = "Remove",
    transferCreatorDialogTitle = "Transfer Creator role to:",
    transferCreatorDialogBody = "Choose a member to take over the Creator role before you leave this community.",
    transferAndExitButton = "Transfer & Leave",
    exitCommunityDialogTitle = "Leave community?",
    exitCommunityLastMemberBody = "You are the only remaining member. Leaving will permanently delete this community.",
    exitCommunityNormalBody = "You will leave this community. You can still read previous messages, but you will no longer receive or be able to send new messages.",
    exitConfirmButton = "Leave",
    deleteCommunityDialogTitleTemplate = "Delete community \"%s\"?",
    deleteCommunityDialogBody = "This community will be permanently deleted for all members and this action cannot be undone.",
    deleteArchiveDialogTitle = "Remove community from chat?",
    deleteArchiveDialogBodyTemplate = "\"%s\" will only be removed from your chat list. The community and message history on other members' accounts won't be deleted.",
    photoUpdatedFeedback = "Community photo updated",
    waitingPhotoUploadToast = "Waiting for connection to upload photo...",
    communityRenamedFeedback = "Community name updated",
    memberAddedSingleFeedbackTemplate = "%s was added to the community",
    membersAddedCountFeedbackTemplate = "%d members added to the community",
    membersAddedShortFeedbackTemplate = "%d members added",
    memberKickedFeedbackTemplate = "%s was removed from the community",
    adminsListUpdatedFeedback = "Admin list updated",
    adminRolesUpdatedFeedback = "Admin roles updated",
    adminPromotedSingleFeedback = "1 member promoted to Admin",
    adminPromotedMultiFeedbackTemplate = "%d members promoted to Admin",
    adminDemotedSingleFeedback = "Admin role removed from 1 member",
    adminDemotedMultiFeedbackTemplate = "Admin role removed from %d members",
    creatorTransferredAndExitedPreviewFeedback = "Creator role transferred & you left the community",
    creatorTransferredAndExitedFeedback = "Creator role transferred & left the community",
    communityDeletedNoMembersFeedback = "Community deleted as no members remain",
    communityDeletedSuccessFeedback = "Community deleted",
    communityRemovedFromChatFeedback = "Community removed from your chat list",
)

val AppStrings.chat: ChatStrings
    get() = if (language == AppLanguage.EN) ChatStringsEn else ChatStringsId
