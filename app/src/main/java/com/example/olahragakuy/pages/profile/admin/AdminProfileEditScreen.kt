package com.example.olahragakuy.pages.profile.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.pages.profile.user.AccountAuthInfo
import com.example.olahragakuy.pages.profile.user.AccountSecurityDialogHost
import com.example.olahragakuy.pages.profile.user.AccountSecurityDialogType
import com.example.olahragakuy.pages.profile.user.LogoutConfirmationDialog
import com.example.olahragakuy.pages.profile.user.refreshCurrentAccountAuthInfo
import com.example.olahragakuy.pages.profile.user.resolveCurrentAccountAuthInfo
import com.example.olahragakuy.ui.components.KuyBackButton
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

private val AdminSettingsCardStart = Color(0xFF244872)
private val AdminSettingsCardEnd = Color(0xFF142B45)
private val AdminRedLogout = Color(0xFFE53935)

/**
 * Halaman pengaturan menu khusus Admin yang dibuka dari tombol menu kanan atas pada [AdminProfileScreen].
 * Menyediakan akses ke Ganti Email, Ganti Password, History Action, dan Keluar Akun.
 */
@Composable
fun AdminProfileEditScreen(
    onBack: () -> Unit,
    onChangeEmail: (() -> Unit)? = null,
    onChangePassword: (() -> Unit)? = null,
    onHistoryAction: () -> Unit = {},
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val isPreview = LocalInspectionMode.current
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    var activeSecurityDialog by rememberSaveable { mutableStateOf<AccountSecurityDialogType?>(null) }
    var authInfo by remember {
        mutableStateOf(
            if (isPreview) {
                AccountAuthInfo(email = "admin@olahragakuy.id", hasPasswordProvider = true)
            } else {
                resolveCurrentAccountAuthInfo()
            },
        )
    }

    if (!isPreview) {
        LaunchedEffect(Unit) {
            refreshCurrentAccountAuthInfo { updated ->
                authInfo = updated
            }
        }
    }

    BackHandler {
        when {
            activeSecurityDialog != null -> activeSecurityDialog = null
            showLogoutDialog -> showLogoutDialog = false
            else -> onBack()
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

    AccountSecurityDialogHost(
        activeDialog = activeSecurityDialog,
        currentEmail = authInfo.email,
        hasPasswordProvider = authInfo.hasPasswordProvider,
        onOpenDialog = { activeSecurityDialog = it },
        onRefreshAuthInfo = {
            if (!isPreview) {
                refreshCurrentAccountAuthInfo { updated ->
                    authInfo = updated
                }
            }
        },
    )

    Scaffold(
        modifier = modifier,
        containerColor = HomeNavy,
        contentColor = HomeText,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KuyBackButton(onClick = onBack)
            }

            Spacer(Modifier.height(28.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AdminSettingsGradientCard(
                    icon = Icons.Default.Email,
                    title = "Ganti Email",
                    subtitle = authInfo.email.takeIf { it.isNotBlank() },
                    onClick = {
                        if (onChangeEmail != null) {
                            onChangeEmail()
                        } else {
                            activeSecurityDialog = AccountSecurityDialogType.CHANGE_EMAIL
                        }
                    },
                )

                Spacer(Modifier.height(20.dp))

                AdminSettingsGradientCard(
                    icon = Icons.Default.Lock,
                    title = "Ganti Password",
                    onClick = {
                        if (onChangePassword != null) {
                            onChangePassword()
                        } else {
                            activeSecurityDialog = AccountSecurityDialogType.CHANGE_PASSWORD
                        }
                    },
                )

                Spacer(Modifier.height(20.dp))

                AdminSettingsGradientCard(
                    icon = Icons.Default.History,
                    title = "History Action",
                    onClick = onHistoryAction,
                )

                Spacer(Modifier.height(20.dp))
            }

            Button(
                onClick = { showLogoutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AdminRedLogout),
            ) {
                Text(
                    text = "Keluar Akun",
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AdminSettingsGradientCard(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(AdminSettingsCardStart, AdminSettingsCardEnd),
                ),
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(34.dp),
            )
            Spacer(Modifier.width(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = HomeText,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        color = HomeText.copy(alpha = 0.72f),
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
}

@Preview(name = "Admin Profile Edit", showBackground = true, showSystemUi = true)
@Composable
private fun AdminProfileEditScreenPreview() {
    OlahragaKuyTheme {
        AdminProfileEditScreen(
            onBack = {},
            onHistoryAction = {},
            onLogout = {},
        )
    }
}
