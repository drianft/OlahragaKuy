package com.example.olahragakuy.pages.profile.admin

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.pages.profile.user.LogoutConfirmationDialog
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.KuyLanguageSettingsCard
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.admin
import com.example.olahragakuy.ui.i18n.profile
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

private val AdminSettingsCardStart = Color(0xFF244872)
private val AdminSettingsCardEnd = Color(0xFF142B45)
private val AdminRedLogout = Color(0xFFE53935)

/**
 * Halaman pengaturan menu khusus Admin yang dibuka dari tombol menu kanan atas pada [AdminProfileScreen].
 * Menyediakan akses ke Ganti Email, Ganti Password, History Action, Pengaturan Bahasa, dan Keluar Akun.
 */
@Composable
fun AdminProfileEditScreen(
    onBack: () -> Unit,
    onChangeEmail: () -> Unit = {},
    onChangePassword: () -> Unit = {},
    onHistoryAction: () -> Unit = {},
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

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

    Scaffold(
        modifier = modifier,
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
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                AdminSettingsGradientCard(
                    icon = Icons.Default.Email,
                    title = strings.profile.changeEmailTitle,
                    onClick = onChangeEmail,
                )

                AdminSettingsGradientCard(
                    icon = Icons.Default.Lock,
                    title = strings.profile.changePasswordTitle,
                    onClick = onChangePassword,
                )

                AdminSettingsGradientCard(
                    icon = Icons.Default.History,
                    title = strings.admin.historyActionTitle,
                    onClick = onHistoryAction,
                )

                KuyLanguageSettingsCard()
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = { showLogoutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AdminRedLogout),
            ) {
                Text(
                    text = strings.profile.logoutButton,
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
            Text(
                text = title,
                color = HomeText,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            )
        }
    }
}

@Preview(name = "Admin Profile Edit (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun AdminProfileEditScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminProfileEditScreen(
            onBack = {},
            onChangeEmail = {},
            onChangePassword = {},
            onHistoryAction = {},
            onLogout = {},
        )
    }
}

@Preview(name = "Admin Profile Edit (EN)", showBackground = true, showSystemUi = true)
@Composable
private fun AdminProfileEditScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AdminProfileEditScreen(
            onBack = {},
            onChangeEmail = {},
            onChangePassword = {},
            onHistoryAction = {},
            onLogout = {},
        )
    }
}
