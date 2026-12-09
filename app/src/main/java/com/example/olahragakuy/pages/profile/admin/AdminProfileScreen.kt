package com.example.olahragakuy.pages.profile.admin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import com.example.olahragakuy.pages.profile.user.ProfileScreen
import com.example.olahragakuy.pages.profile.user.UserPost
import com.example.olahragakuy.pages.venuefinder.observePendingBusinessNameRequests
import com.example.olahragakuy.ui.components.HomeNavTab
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.adminReport
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme

private enum class AdminProfileSubScreen {
    PROFILE,
    DASHBOARD_REPORT,
    PROFILE_EDIT,
    HISTORY_ACTION,
}

/**
 * Halaman Profil khusus pengguna dengan role Admin.
 * Menggunakan struktur yang sama dengan [ProfileScreen] (termasuk
 * [com.example.olahragakuy.pages.profile.user.EditProfileScreen] untuk
 * pemisahan Nama Tampilan & `@username` unik), dengan tambahan:
 * - Tombol Permintaan Ubah Nama Bisnis (`Storefront` + badge merah) di kiri tombol Laporan.
 * - Tombol Dashboard Laporan di kanan atas yang mengarah ke [AdminDashboardReportScreen].
 * - Tombol Menu (kanan atas paling ujung) yang mengarah ke [AdminProfileEditScreen] ->
 *   [AdminHistoryActionScreen] -> [AdminHistoryActionDetailScreen].
 *
 * Jika [onOpenDashboardReport] tidak diberikan (seperti pada saat Preview atau testing),
 * halaman ini secara otomatis mengelola perpindahan ke [AdminDashboardReportScreen] dan
 * menyinkronkan aksi preview ke riwayat aksi lokal.
 */
@Composable
fun AdminProfileScreen(
    initialUsername: String = "BibiOlahraga",
    initialDisplayName: String = initialUsername,
    followers: Int = 4,
    following: Int = 5,
    initialBio: String = "You Can Do it",
    initialTab: Int = 0,
    feedPosts: List<UserPost> = listOf(
        UserPost(1, "Always on Proces", "2 jam lalu"),
    ),
    gridPosts: List<UserPost> = listOf(
        UserPost(1, "Always on Proces", "2 jam lalu"),
    ),
    taggedPosts: List<UserPost> = emptyList(),
    onBack: () -> Unit = {},
    onLogout: () -> Unit = {},
    onPostClick: (UserPost) -> Unit = {},
    onHomeClick: () -> Unit = {},
    onTabSelected: (HomeNavTab) -> Unit = {},
    onProfileSaved: (username: String, bio: String) -> Unit = { _, _ -> },
    onDeletePost: ((UserPost) -> Unit)? = null,
    onOpenEditPost: ((UserPost) -> Unit)? = null,
    onEditPost: ((UserPost, String) -> Unit)? = null,
    onOpenDashboardReport: (() -> Unit)? = null,
    onOpenAdminBusinessNameRequests: (() -> Unit)? = null,
    previewPendingBusinessNameCount: Int = 0,
    photoUrl: String? = null,
    unreadChatCount: Int = 0,
    onProfileSavedWithResult: ((
        displayName: String,
        username: String,
        bio: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) -> Unit)? = null,
    onTaggedFriendClick: ((userId: String, displayName: String) -> Unit)? = null,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val currentLanguage by rememberUpdatedState(LocalAppLanguage.current)
    var activeSubScreen by rememberSaveable { mutableStateOf(AdminProfileSubScreen.PROFILE) }
    var deletedPostKeys by rememberSaveable { mutableStateOf(listOf<String>()) }
    var pendingBusinessNameRequestCount by remember(previewPendingBusinessNameCount) {
        mutableIntStateOf(if (isPreview) previewPendingBusinessNameCount else 0)
    }
    val previewHistoryItems = remember {
        mutableStateListOf<AdminActionHistoryItem>().apply {
            addAll(SampleAdminHistoryItems)
        }
    }

    if (!isPreview) {
        DisposableEffect(Unit) {
            val registration = observePendingBusinessNameRequests(
                onUpdate = { requests ->
                    pendingBusinessNameRequestCount = requests.size
                },
                language = AppLanguageHolder.resolve(context),
            )
            onDispose {
                registration?.remove()
            }
        }
    }

    val recordPreviewHistory: (AdminReportItem, String, String, String) -> Unit =
        { report, status, warningTitle, warningDescription ->
            if (isPreview) {
                val now = System.currentTimeMillis()
                previewHistoryItems.removeAll { it.id == report.id }
                previewHistoryItems.add(
                    0,
                    AdminActionHistoryItem(
                        id = report.id,
                        report = report,
                        actionStatus = status,
                        actionLabel = formatAdminActionLabel(status, report.type),
                        actionDateShort = formatReportDateShort(now),
                        actionDateLong = formatReportDateIndonesian(now),
                        actionTimestampMillis = now,
                        resolvedByName = initialDisplayName.ifBlank {
                            initialUsername.ifBlank { strings.adminReport.defaultAdminFallback }
                        },
                        warningTitle = warningTitle,
                        warningDescription = warningDescription,
                    ),
                )
            }
        }

    val safeDisplayName = initialDisplayName.ifBlank {
        initialUsername.ifBlank {
            AppStringsProvider.get(currentLanguage).adminReport.defaultAdminActorBrand
        }
    }

    val visibleFeedPosts = feedPosts.filterNot { post ->
        post.documentId in deletedPostKeys || post.caption.lowercase() in deletedPostKeys
    }
    val visibleGridPosts = gridPosts.filterNot { post ->
        post.documentId in deletedPostKeys || post.caption.lowercase() in deletedPostKeys
    }

    when (activeSubScreen) {
        AdminProfileSubScreen.DASHBOARD_REPORT -> {
            AdminDashboardReportScreen(
                onBack = { activeSubScreen = AdminProfileSubScreen.PROFILE },
                onIgnoreReport = { report ->
                    recordPreviewHistory(report, REPORT_STATUS_IGNORED, "", "")
                },
                onDeleteReportedPost = { report ->
                    recordPreviewHistory(report, REPORT_STATUS_RESOLVED_DELETED, "", "")
                    val keysToAdd = buildList {
                        report.postDocumentId?.takeIf { it.isNotBlank() }?.let { add(it) }
                        if (report.reportedUsername.equals(initialUsername, ignoreCase = true) &&
                            report.contentPreview.isNotBlank()
                        ) {
                            add(report.contentPreview.lowercase())
                        }
                    }
                    if (keysToAdd.isNotEmpty()) {
                        deletedPostKeys = deletedPostKeys + keysToAdd
                    }
                    val matchingPost = visibleFeedPosts.firstOrNull { post ->
                        (report.postDocumentId != null && post.documentId == report.postDocumentId) ||
                            (report.reportedUsername.equals(initialUsername, ignoreCase = true) &&
                                post.caption.equals(report.contentPreview, ignoreCase = true))
                    }
                    if (matchingPost != null) {
                        onDeletePost?.invoke(matchingPost)
                    }
                },
                onSendWarning = { report, title, description ->
                    recordPreviewHistory(report, REPORT_STATUS_RESOLVED_WARNED, title, description)
                },
            )
        }

        AdminProfileSubScreen.PROFILE_EDIT -> {
            AdminProfileEditScreen(
                onBack = { activeSubScreen = AdminProfileSubScreen.PROFILE },
                onChangeEmail = { /* Aksi ganti email */ },
                onChangePassword = { /* Aksi ganti password */ },
                onHistoryAction = { activeSubScreen = AdminProfileSubScreen.HISTORY_ACTION },
                onLogout = {
                    activeSubScreen = AdminProfileSubScreen.PROFILE
                    onLogout()
                },
            )
        }

        AdminProfileSubScreen.HISTORY_ACTION -> {
            AdminHistoryActionScreen(
                onBack = { activeSubScreen = AdminProfileSubScreen.PROFILE_EDIT },
                historyItems = if (isPreview) previewHistoryItems.toList() else null,
                onPermanentDelete = { item ->
                    if (isPreview) {
                        previewHistoryItems.removeAll { it.id == item.id }
                    }
                },
                onRestore = { item ->
                    if (isPreview) {
                        previewHistoryItems.removeAll { it.id == item.id }
                    }
                },
            )
        }

        AdminProfileSubScreen.PROFILE -> {
            ProfileScreen(
                initialUsername = initialUsername,
                initialDisplayName = safeDisplayName,
                followers = followers,
                following = following,
                initialBio = initialBio,
                initialTab = initialTab,
                feedPosts = visibleFeedPosts,
                gridPosts = visibleGridPosts,
                taggedPosts = taggedPosts,
                onBack = onBack,
                onLogout = onLogout,
                onPostClick = onPostClick,
                onHomeClick = onHomeClick,
                onTabSelected = onTabSelected,
                onProfileSaved = onProfileSaved,
                onDeletePost = onDeletePost,
                onOpenEditPost = onOpenEditPost,
                onEditPost = onEditPost,
                showAdminDashboard = true,
                onAdminDashboardClick = {
                    if (onOpenDashboardReport != null) {
                        onOpenDashboardReport()
                    } else {
                        activeSubScreen = AdminProfileSubScreen.DASHBOARD_REPORT
                    }
                },
                showAdminBusinessNameButton = onOpenAdminBusinessNameRequests != null,
                pendingBusinessNameRequestCount = pendingBusinessNameRequestCount,
                onOpenAdminBusinessNameRequests = onOpenAdminBusinessNameRequests,
                onMenuClick = {
                    activeSubScreen = AdminProfileSubScreen.PROFILE_EDIT
                },
                photoUrl = photoUrl,
                showBackButton = false,
                unreadChatCount = unreadChatCount,
                onProfileSavedWithResult = onProfileSavedWithResult,
                onTaggedFriendClick = onTaggedFriendClick,
            )
        }
    }
}

@Preview(name = "Admin Profile - Feed (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun AdminProfileFeedPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminProfileScreen(
            initialUsername = "admin.olahragakuy",
            initialDisplayName = "Admin OlahragaKuy",
            initialTab = 0,
            onOpenAdminBusinessNameRequests = {},
            previewPendingBusinessNameCount = 4,
            unreadChatCount = 2,
        )
    }
}

@Preview(name = "Admin Profile - Feed (EN)", showBackground = true, showSystemUi = true)
@Composable
private fun AdminProfileScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AdminProfileScreen(
            initialUsername = "admin.olahragakuy",
            initialDisplayName = "OlahragaKuy Admin",
            initialBio = "Keeping the fitness community safe and supportive!",
            initialTab = 0,
            feedPosts = listOf(
                UserPost(1, "Morning 5K run done!", "2 jam lalu", category = "Kardio"),
            ),
            gridPosts = listOf(
                UserPost(1, "Morning 5K run done!", "2 jam lalu", category = "Kardio"),
            ),
            onOpenAdminBusinessNameRequests = {},
            previewPendingBusinessNameCount = 4,
            unreadChatCount = 2,
        )
    }
}

@Preview(name = "Admin Profile - Grid (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun AdminProfileGridPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminProfileScreen(
            initialUsername = "admin.olahragakuy",
            initialDisplayName = "Admin OlahragaKuy",
            initialTab = 1,
        )
    }
}
