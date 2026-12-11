package com.example.olahragakuy.pages.profile.user

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.R
import com.example.olahragakuy.pages.business.ACCOUNT_ROLE_BUSINESS
import com.example.olahragakuy.pages.business.ACCOUNT_ROLE_MEMBER
import com.example.olahragakuy.pages.business.BusinessNameChangeRequest
import com.example.olahragakuy.pages.business.BusinessNameChangeRequestDialog
import com.example.olahragakuy.pages.business.BusinessNameRequestStatus
import com.example.olahragakuy.pages.business.BusinessRoleSwitchDialog
import com.example.olahragakuy.pages.business.isAdminRole
import com.example.olahragakuy.pages.business.isBusinessRole
import com.example.olahragakuy.pages.business.observeMyBusinessNameRequests
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.KuyLanguageSettingsRow
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.accountSecurity
import com.example.olahragakuy.ui.i18n.business
import com.example.olahragakuy.ui.i18n.profile
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import com.google.firebase.auth.FirebaseAuth

internal val SettingsRowIconBg = Color.White.copy(alpha = 0.08f)
internal val SettingsRowSubtitleColor = Color.White.copy(alpha = 0.64f)
internal val SettingsSectionLabelColor = Color.White.copy(alpha = 0.56f)
internal val SettingsDividerColor = Color.White.copy(alpha = 0.08f)
internal val SettingsSectionDividerColor = Color.White.copy(alpha = 0.11f)
internal val SettingsChevronColor = Color.White.copy(alpha = 0.42f)
internal val SettingsLogoutAccent = Color(0xFFFF6B6B)
internal val SettingsPendingAmber = Color(0xFFFFB74D)
internal val SettingsRejectedRed = Color(0xFFEF5350)

@Composable
fun AccountSettingsScreen(
    onBack: () -> Unit,
    onChangeEmail: () -> Unit = {},
    onChangePassword: () -> Unit = {},
    onLogout: () -> Unit = {},
    currentRole: String = ACCOUNT_ROLE_MEMBER,
    currentBusinessName: String = "",
    onRoleChanged: ((String) -> Unit)? = null,
    currentUid: String = "",
    previewLatestNameRequest: BusinessNameChangeRequest? = null,
    onSessionExpiredReLogin: (prefilledEmail: String, message: String) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val isBusiness = isBusinessRole(currentRole)
    val resolvedUid = remember(currentUid, isPreview) {
        when {
            currentUid.isNotBlank() -> currentUid.trim()
            isPreview -> ""
            else -> runCatching { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }
                .getOrDefault("")
        }
    }

    var securitySnapshot by remember(resolvedUid, isPreview) {
        mutableStateOf(
            if (isPreview) {
                AccountSecuritySnapshot(
                    uid = "preview_uid",
                    currentEmail = "budi@olahragakuy.id",
                    signInMethod = AccountSignInMethod.EMAIL_PASSWORD,
                )
            } else {
                readCurrentAccountSecuritySnapshot(context)
            },
        )
    }

    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    var showRoleSwitchDialog by rememberSaveable { mutableStateOf(false) }
    var showBusinessNameChangeDialog by rememberSaveable { mutableStateOf(false) }
    var latestNameRequest by remember(previewLatestNameRequest) {
        mutableStateOf(previewLatestNameRequest)
    }

    LaunchedEffect(resolvedUid, isPreview) {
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

    DisposableEffect(resolvedUid, isBusiness, isPreview, previewLatestNameRequest) {
        if (isPreview || previewLatestNameRequest != null) {
            latestNameRequest = previewLatestNameRequest
            return@DisposableEffect onDispose {}
        }
        if (!isBusiness || resolvedUid.isBlank()) {
            latestNameRequest = null
            return@DisposableEffect onDispose {}
        }
        val registration = observeMyBusinessNameRequests(
            uid = resolvedUid,
            onUpdate = { requests ->
                latestNameRequest = requests.firstOrNull()
            },
        )
        onDispose {
            registration?.remove()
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

    if (showRoleSwitchDialog && !isAdminRole(currentRole)) {
        BusinessRoleSwitchDialog(
            currentRole = currentRole,
            initialBusinessName = currentBusinessName,
            onDismiss = { showRoleSwitchDialog = false },
            onSwitched = { newRole ->
                showRoleSwitchDialog = false
                if (!isPreview) {
                    val currentProfileStrings = AppStringsProvider.get(context).profile
                    val toastText = if (isBusinessRole(newRole)) {
                        currentProfileStrings.switchedToBusinessToast
                    } else {
                        currentProfileStrings.switchedToMemberToast
                    }
                    Toast.makeText(context, toastText, Toast.LENGTH_SHORT).show()
                }
                onRoleChanged?.invoke(newRole)
            },
        )
    }

    if (showBusinessNameChangeDialog && isBusiness) {
        BusinessNameChangeRequestDialog(
            currentBusinessName = currentBusinessName,
            onDismiss = { showBusinessNameChangeDialog = false },
            onSubmitted = {
                showBusinessNameChangeDialog = false
                if (!isPreview) {
                    Toast.makeText(
                        context,
                        AppStringsProvider.get(context).profile.businessNameRequestSubmittedToast,
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            },
        )
    }

    AccountSettingsContent(
        securitySnapshot = securitySnapshot,
        currentRole = currentRole,
        currentBusinessName = currentBusinessName,
        latestNameRequest = latestNameRequest,
        onBack = onBack,
        onChangeEmail = onChangeEmail,
        onChangePassword = onChangePassword,
        onOpenBusinessNameChange = { showBusinessNameChangeDialog = true },
        onOpenRoleSwitch = { showRoleSwitchDialog = true },
        onOpenLogoutDialog = { showLogoutDialog = true },
    )
}

@Composable
internal fun AccountSettingsContent(
    securitySnapshot: AccountSecuritySnapshot,
    currentRole: String,
    currentBusinessName: String,
    latestNameRequest: BusinessNameChangeRequest?,
    onBack: () -> Unit,
    onChangeEmail: () -> Unit,
    onChangePassword: () -> Unit,
    onOpenBusinessNameChange: () -> Unit,
    onOpenRoleSwitch: () -> Unit,
    onOpenLogoutDialog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val securityStrings = strings.accountSecurity
    val isBusiness = isBusinessRole(currentRole)
    val isAdmin = isAdminRole(currentRole)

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

    val pendingNameReq = latestNameRequest?.takeIf { it.status == BusinessNameRequestStatus.PENDING }
    val rejectedNameReq = latestNameRequest?.takeIf { it.status == BusinessNameRequestStatus.REJECTED }
    val businessBadgeText = when {
        pendingNameReq != null -> securityStrings.businessNamePendingBadge(pendingNameReq.requestedBusinessName)
        rejectedNameReq != null -> {
            val detail = rejectedNameReq.rejectionReason.trim()
                .ifEmpty { rejectedNameReq.requestedBusinessName }
            securityStrings.businessNameRejectedBadge(detail)
        }
        else -> null
    }
    val businessBadgeColor = when {
        pendingNameReq != null -> SettingsPendingAmber
        rejectedNameReq != null -> SettingsRejectedRed
        else -> HomeOrange
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = HomeNavy,
        contentColor = HomeText,
        topBar = {
            KuySubScreenTopBar(
                title = strings.profile.accountSettingsTitle,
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

            // 3. Seksi Akun Bisnis (non-admin)
            if (!isAdmin) {
                SettingsSectionDivider()
                SettingsSectionHeader(title = securityStrings.sectionBusinessAccount)

                if (isBusiness) {
                    SettingsMenuRow(
                        icon = Icons.Rounded.Storefront,
                        iconTint = HomeOrange,
                        iconContainerColor = HomeOrange.copy(alpha = 0.14f),
                        title = securityStrings.businessNameRowTitle,
                        subtitle = currentBusinessName.trim().ifEmpty {
                            securityStrings.businessNameNotRegistered
                        },
                        badgeText = businessBadgeText,
                        badgeColor = businessBadgeColor,
                        onClick = onOpenBusinessNameChange,
                    )
                    SettingsRowDivider()
                }

                SettingsMenuRow(
                    icon = if (isBusiness) Icons.Rounded.PersonOutline else Icons.Rounded.Storefront,
                    iconTint = if (isBusiness) HomeText else HomeOrange,
                    iconContainerColor = if (isBusiness) SettingsRowIconBg else HomeOrange.copy(alpha = 0.14f),
                    title = if (isBusiness) {
                        strings.business.switchToRegularTitle
                    } else {
                        strings.business.switchToBusinessTitle
                    },
                    subtitle = if (isBusiness) {
                        securityStrings.switchToRegularSubtitle
                    } else {
                        securityStrings.switchToBusinessSubtitle
                    },
                    onClick = onOpenRoleSwitch,
                )
            }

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

@Composable
internal fun SettingsSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        color = SettingsSectionLabelColor,
        fontFamily = Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.5.sp,
        letterSpacing = 0.8.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 6.dp),
    )
}

@Composable
internal fun SettingsRowDivider() {
    HorizontalDivider(
        thickness = 0.6.dp,
        color = SettingsDividerColor,
        modifier = Modifier.padding(start = 72.dp, end = 20.dp),
    )
}

@Composable
internal fun SettingsSectionDivider() {
    HorizontalDivider(
        thickness = 0.8.dp,
        color = SettingsSectionDividerColor,
        modifier = Modifier.padding(top = 6.dp),
    )
}

@Composable
internal fun SettingsAccountSummaryRow(
    email: String,
    signInMethodLabel: String,
    isGoogleOnly: Boolean,
    modifier: Modifier = Modifier,
) {
    val securityStrings = LocalAppStrings.current.accountSecurity
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (isGoogleOnly) Color.White else HomeOrange.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            if (isGoogleOnly) {
                Image(
                    painter = painterResource(id = R.drawable.login_google),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.AlternateEmail,
                    contentDescription = null,
                    tint = HomeOrange,
                    modifier = Modifier.size(19.dp),
                )
            }
        }

        Spacer(Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = securityStrings.activeEmailLabel,
                color = SettingsSectionLabelColor,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
                maxLines = 1,
            )
            Text(
                text = email,
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (signInMethodLabel.isNotBlank()) {
                Text(
                    text = signInMethodLabel,
                    color = SettingsRowSubtitleColor,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
internal fun SettingsMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = HomeText,
    iconContainerColor: Color = SettingsRowIconBg,
    titleColor: Color = Color.White,
    subtitleColor: Color = SettingsRowSubtitleColor,
    badgeText: String? = null,
    badgeColor: Color = HomeOrange,
    showChevron: Boolean = true,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(iconContainerColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = title,
                color = titleColor,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = subtitleColor,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!badgeText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor.copy(alpha = 0.13f),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f)),
                    modifier = Modifier.padding(top = 3.dp),
                ) {
                    Text(
                        text = badgeText,
                        color = badgeColor,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }

        if (showChevron) {
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = SettingsChevronColor,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Previews (ID, EN, Business Pending, Google-only)
// ---------------------------------------------------------------------------

@Preview(name = "Pengaturan Akun (ID)", showBackground = true, widthDp = 393, heightDp = 851)
@Composable
private fun AccountSettingsIdPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AccountSettingsContent(
            securitySnapshot = AccountSecuritySnapshot(
                uid = "uid_member",
                currentEmail = "budi.lari@olahragakuy.id",
                signInMethod = AccountSignInMethod.EMAIL_PASSWORD,
            ),
            currentRole = ACCOUNT_ROLE_MEMBER,
            currentBusinessName = "",
            latestNameRequest = null,
            onBack = {},
            onChangeEmail = {},
            onChangePassword = {},
            onOpenBusinessNameChange = {},
            onOpenRoleSwitch = {},
            onOpenLogoutDialog = {},
        )
    }
}

@Preview(name = "Account Settings (EN)", showBackground = true, widthDp = 393, heightDp = 851)
@Composable
private fun AccountSettingsEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AccountSettingsContent(
            securitySnapshot = AccountSecuritySnapshot(
                uid = "uid_member",
                currentEmail = "alex.runner@olahragakuy.id",
                pendingNewEmail = "alex.new@olahragakuy.id",
                signInMethod = AccountSignInMethod.EMAIL_PASSWORD,
            ),
            currentRole = ACCOUNT_ROLE_MEMBER,
            currentBusinessName = "",
            latestNameRequest = null,
            onBack = {},
            onChangeEmail = {},
            onChangePassword = {},
            onOpenBusinessNameChange = {},
            onOpenRoleSwitch = {},
            onOpenLogoutDialog = {},
        )
    }
}

@Preview(name = "Pengaturan Akun (Bisnis - Pending)", showBackground = true, widthDp = 393, heightDp = 851)
@Composable
private fun AccountSettingsBusinessPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AccountSettingsContent(
            securitySnapshot = AccountSecuritySnapshot(
                uid = "uid_business",
                currentEmail = "owner@bolakuy.id",
                signInMethod = AccountSignInMethod.EMAIL_PASSWORD,
            ),
            currentRole = ACCOUNT_ROLE_BUSINESS,
            currentBusinessName = "BolaKuy Sport Club",
            latestNameRequest = BusinessNameChangeRequest(
                id = "req_preview",
                userId = "uid_business",
                userDisplayName = "Budi Santoso",
                currentBusinessName = "BolaKuy Sport Club",
                requestedBusinessName = "BolaKuy Arena Medan",
                status = BusinessNameRequestStatus.PENDING,
            ),
            onBack = {},
            onChangeEmail = {},
            onChangePassword = {},
            onOpenBusinessNameChange = {},
            onOpenRoleSwitch = {},
            onOpenLogoutDialog = {},
        )
    }
}

@Preview(name = "Pengaturan Akun (Google-only)", showBackground = true, widthDp = 393, heightDp = 851)
@Composable
private fun AccountSettingsGoogleOnlyPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AccountSettingsContent(
            securitySnapshot = AccountSecuritySnapshot(
                uid = "uid_google",
                currentEmail = "sari.google@gmail.com",
                signInMethod = AccountSignInMethod.GOOGLE_ONLY,
            ),
            currentRole = ACCOUNT_ROLE_MEMBER,
            currentBusinessName = "",
            latestNameRequest = null,
            onBack = {},
            onChangeEmail = {},
            onChangePassword = {},
            onOpenBusinessNameChange = {},
            onOpenRoleSwitch = {},
            onOpenLogoutDialog = {},
        )
    }
}
