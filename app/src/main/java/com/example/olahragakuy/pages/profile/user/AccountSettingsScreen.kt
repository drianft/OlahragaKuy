package com.example.olahragakuy.pages.profile.user

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.pages.business.ACCOUNT_ROLE_BUSINESS
import com.example.olahragakuy.pages.business.ACCOUNT_ROLE_MEMBER
import com.example.olahragakuy.pages.business.BusinessAccountSwitchCard
import com.example.olahragakuy.pages.business.BusinessNameChangeRequest
import com.example.olahragakuy.pages.business.BusinessNameChangeRequestDialog
import com.example.olahragakuy.pages.business.BusinessNameChangeSettingsCard
import com.example.olahragakuy.pages.business.BusinessNameRequestStatus
import com.example.olahragakuy.pages.business.BusinessRoleSwitchDialog
import com.example.olahragakuy.pages.business.isAdminRole
import com.example.olahragakuy.pages.business.isBusinessRole
import com.example.olahragakuy.pages.business.observeMyBusinessNameRequests
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.google.firebase.auth.FirebaseAuth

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

    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    var showRoleSwitchDialog by rememberSaveable { mutableStateOf(false) }
    var showBusinessNameChangeDialog by rememberSaveable { mutableStateOf(false) }
    var latestNameRequest by remember(previewLatestNameRequest) {
        mutableStateOf(previewLatestNameRequest)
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
            }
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
                    val toastText = if (isBusinessRole(newRole)) {
                        "Berhasil beralih ke Akun Bisnis"
                    } else {
                        "Berhasil kembali ke Akun Biasa"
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
                        "Pengajuan ubah nama bisnis dikirim ke Admin",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            },
        )
    }

    Scaffold(
        containerColor = NavyDark,
        topBar = {
            KuySubScreenTopBar(
                title = "Pengaturan Akun",
                onBackClick = onBack,
                containerColor = NavyDark,
                showDivider = true,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Kartu Ganti Email
                SettingsGradientCard(
                    icon = Icons.Default.Email,
                    title = "Ganti Email",
                    onClick = onChangeEmail
                )

                // Kartu Ganti Password
                SettingsGradientCard(
                    icon = Icons.Default.Lock,
                    title = "Ganti Password",
                    onClick = onChangePassword
                )

                if (isBusiness) {
                    BusinessNameChangeSettingsCard(
                        currentBusinessName = currentBusinessName,
                        latestRequest = latestNameRequest,
                        onRequestChangeClick = { showBusinessNameChangeDialog = true },
                    )
                }

                if (!isAdminRole(currentRole)) {
                    BusinessAccountSwitchCard(
                        currentRole = currentRole,
                        onClick = { showRoleSwitchDialog = true },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Tombol Keluar Akun (Merah)
            Button(
                onClick = { showLogoutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RedLogout)
            ) {
                Text(
                    text = "Keluar Akun",
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsGradientCard(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(BlueCardStart, BlueCardEnd)
                )
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(34.dp)
            )
            Spacer(Modifier.width(20.dp))
            Text(
                text = title,
                color = TextWhite,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

@Preview(name = "Pengaturan akun", showBackground = true)
@Composable
private fun AccountSettingsScreenPreview() {
    AccountSettingsScreen(
        onBack = {},
        onChangeEmail = {},
        onChangePassword = {},
        onLogout = {}
    )
}

@Preview(name = "Pengaturan akun (Bisnis - Pending)", showBackground = true)
@Composable
private fun AccountSettingsBusinessPreview() {
    AccountSettingsScreen(
        onBack = {},
        onChangeEmail = {},
        onChangePassword = {},
        onLogout = {},
        currentRole = ACCOUNT_ROLE_BUSINESS,
        currentBusinessName = "BolaKuy Sport Club",
        previewLatestNameRequest = BusinessNameChangeRequest(
            id = "req_preview",
            userId = "uid_preview",
            userDisplayName = "Budi Santoso",
            currentBusinessName = "BolaKuy Sport Club",
            requestedBusinessName = "BolaKuy Arena Medan",
            status = BusinessNameRequestStatus.PENDING,
        ),
    )
}
