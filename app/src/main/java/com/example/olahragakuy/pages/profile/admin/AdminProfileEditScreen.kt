package com.example.olahragakuy.pages.profile.admin

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.olahragakuy.pages.profile.user.AccountSecuritySnapshot
import com.example.olahragakuy.pages.profile.user.AccountSignInMethod
import com.example.olahragakuy.pages.profile.user.EmailSyncResult
import com.example.olahragakuy.pages.profile.user.LogoutConfirmationDialog
import com.example.olahragakuy.pages.profile.user.SettingsAccountSummaryRow
import com.example.olahragakuy.pages.profile.user.SettingsLogoutAccent
import com.example.olahragakuy.pages.profile.user.SettingsMenuRow
import com.example.olahragakuy.pages.profile.user.SettingsRowDivider
import com.example.olahragakuy.pages.profile.user.SettingsRowSubtitleColor
import com.example.olahragakuy.pages.profile.user.SettingsSectionDivider
import com.example.olahragakuy.pages.profile.user.SettingsSectionHeader
import com.example.olahragakuy.pages.profile.user.readCurrentAccountSecuritySnapshot
import com.example.olahragakuy.pages.profile.user.reloadAndSyncAccountEmail
import com.example.olahragakuy.pages.profile.user.signInMethodLabel
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.KuyLanguageSettingsRow
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.accountSecurity
import com.example.olahragakuy.ui.i18n.admin
import com.example.olahragakuy.ui.i18n.profile
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme

/**
 * Halaman pengaturan menu khusus Admin bergaya daftar baris minimalis ala X/IG di atas [HomeNavy].
 * Seragam dengan `AccountSettingsScreen` dan menyediakan akses ke Keamanan Akun (Ganti Email &
 * Ganti Kata Sandi), Pengaturan Bahasa ID ↔ EN, Riwayat Tindakan Admin, serta Keluar Akun.
 */
@Composable
fun AdminProfileEditScreen(
    onBack: () -> Unit,
    onChangeEmail: () -> Unit = {},
    onChangePassword: () -> Unit = {},
    onHistoryAction: () -> Unit = {},
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier,
    onSessionExpiredReLogin: (prefilledEmail: String, message: String) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    var securitySnapshot by remember(isPreview) {
        mutableStateOf(
            if (isPreview) {
                AccountSecuritySnapshot(
                    uid = "preview_admin",
                    currentEmail = "admin@olahragakuy.id",
                    signInMethod = AccountSignInMethod.EMAIL_PASSWORD,
                )
            } else {
                readCurrentAccountSecuritySnapshot(context)
            },
        )
    }

    LaunchedEffect(isPreview) {
        if (isPreview) return@LaunchedEffect
        securitySnapshot = readCurrentAccountSecuritySnapshot(context)
        when (val result = reloadAndSyncAccountEmail(context, signOutOnSessionRevoked = true)) {
            is EmailSyncResult.Verified -> {
                securitySnapshot = readCurrentAccountSecuritySnapshot(context).copy(
                    currentEmail = result.activeEmail,
                    pendingNewEmail = null,
                )
                Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
            }

            is EmailSyncResult.SessionExpiredReLoginRequired -> {
                onSessionExpiredReLogin(result.prefilledEmail, result.message)
            }

            is EmailSyncResult.Synced -> {
                securitySnapshot = readCurrentAccountSecuritySnapshot(context).copy(
                    currentEmail = result.activeEmail,
                )
            }

            is EmailSyncResult.StillPending -> {
                securitySnapshot = securitySnapshot.copy(
                    currentEmail = result.activeEmail,
                    pendingNewEmail = result.pendingEmail,
                )
            }

            is EmailSyncResult.Error -> Unit
        }
    }

    BackHandler {
        if (showLogoutDialog) {
            showLogoutDialog = false
        } else {
            onBack()
        }
    }

    if (showLogoutDialog) {
        LogoutConfirmationDialog(
            onDismiss = { showLogoutDialog = false },
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
        )
    }

    AdminProfileEditContent(
        securitySnapshot = securitySnapshot,
        onBack = onBack,
        onChangeEmail = onChangeEmail,
        onChangePassword = onChangePassword,
        onHistoryAction = onHistoryAction,
        onOpenLogoutDialog = { showLogoutDialog = true },
        modifier = modifier,
    )
}

@Composable
internal fun AdminProfileEditContent(
    securitySnapshot: AccountSecuritySnapshot,
    onBack: () -> Unit,
    onChangeEmail: () -> Unit,
    onChangePassword: () -> Unit,
    onHistoryAction: () -> Unit,
    onOpenLogoutDialog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val securityStrings = strings.accountSecurity

    val pendingEmail = securitySnapshot.pendingNewEmail?.trim().orEmpty()
    val changeEmailSubtitle = when {
        securitySnapshot.isGoogleOnly -> securityStrings.managedByGoogleSubtitle
        pendingEmail.isNotEmpty() -> securityStrings.changeEmailRowSubtitlePending(pendingEmail)
        securitySnapshot.currentEmail.isNotBlank() -> securitySnapshot.currentEmail
        else -> securityStrings.changeEmailRowSubtitleDefault
    }
    val changeEmailSubtitleColor = if (!securitySnapshot.isGoogleOnly && pendingEmail.isNotEmpty()) {
        HomeOrange
    } else {
        SettingsRowSubtitleColor
    }
    val changePasswordSubtitle = if (securitySnapshot.isGoogleOnly) {
        securityStrings.managedByGoogleSubtitle
    } else {
        securityStrings.changePasswordRowSubtitleDefault
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = HomeNavy,
        contentColor = HomeText,
        topBar = {
            KuySubScreenTopBar(
                title = strings.admin.adminSettingsTitle,
                onBackClick = onBack,
                containerColor = HomeNavy,
                showDivider = true,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
        ) {
            // 1. Seksi Keamanan Akun
            SettingsSectionHeader(title = securityStrings.sectionAccountSecurity)
            SettingsAccountSummaryRow(
                email = securitySnapshot.currentEmail.ifBlank { securityStrings.emailNotAvailable },
                signInMethodLabel = signInMethodLabel(securitySnapshot.signInMethod, strings),
                isGoogleOnly = securitySnapshot.isGoogleOnly,
            )
            SettingsRowDivider()
            SettingsMenuRow(
                icon = Icons.Rounded.MailOutline,
                title = strings.profile.changeEmailTitle,
                subtitle = changeEmailSubtitle,
                subtitleColor = changeEmailSubtitleColor,
                onClick = onChangeEmail,
            )
            SettingsRowDivider()
            SettingsMenuRow(
                icon = Icons.Rounded.LockReset,
                title = strings.profile.changePasswordTitle,
                subtitle = changePasswordSubtitle,
                onClick = onChangePassword,
            )

            SettingsSectionDivider()

            // 2. Seksi Preferensi
            SettingsSectionHeader(title = securityStrings.sectionPreferences)
            KuyLanguageSettingsRow()

            SettingsSectionDivider()

            // 3. Seksi Moderasi
            SettingsSectionHeader(title = securityStrings.sectionModeration)
            SettingsMenuRow(
                icon = Icons.Rounded.History,
                iconTint = HomeOrange,
                iconContainerColor = HomeOrange.copy(alpha = 0.14f),
                title = strings.admin.historyActionTitle,
                subtitle = securityStrings.historyActionSubtitle,
                onClick = onHistoryAction,
            )

            SettingsSectionDivider()

            // 4. Seksi Sesi
            SettingsSectionHeader(title = securityStrings.sectionSession)
            SettingsMenuRow(
                icon = Icons.AutoMirrored.Rounded.Logout,
                iconTint = SettingsLogoutAccent,
                iconContainerColor = SettingsLogoutAccent.copy(alpha = 0.13f),
                title = strings.profile.logoutButton,
                titleColor = SettingsLogoutAccent,
                subtitle = securityStrings.logoutRowSubtitle,
                showChevron = false,
                onClick = onOpenLogoutDialog,
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// Previews (ID & EN)
// ---------------------------------------------------------------------------

@Preview(name = "Pengaturan Admin (ID)", showBackground = true, widthDp = 393, heightDp = 851)
@Composable
private fun AdminProfileEditIdPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminProfileEditContent(
            securitySnapshot = AccountSecuritySnapshot(
                uid = "uid_admin",
                currentEmail = "admin@olahragakuy.id",
                signInMethod = AccountSignInMethod.EMAIL_PASSWORD,
            ),
            onBack = {},
            onChangeEmail = {},
            onChangePassword = {},
            onHistoryAction = {},
            onOpenLogoutDialog = {},
        )
    }
}

@Preview(name = "Admin Settings (EN)", showBackground = true, widthDp = 393, heightDp = 851)
@Composable
private fun AdminProfileEditEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AdminProfileEditContent(
            securitySnapshot = AccountSecuritySnapshot(
                uid = "uid_admin",
                currentEmail = "admin@olahragakuy.id",
                pendingNewEmail = "admin.new@olahragakuy.id",
                signInMethod = AccountSignInMethod.EMAIL_PASSWORD,
            ),
            onBack = {},
            onChangeEmail = {},
            onChangePassword = {},
            onHistoryAction = {},
            onOpenLogoutDialog = {},
        )
    }
}
