package com.example.olahragakuy.pages.business

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyButton
import com.example.olahragakuy.ui.theme.KuyError
import com.example.olahragakuy.ui.theme.KuyNavy
import com.example.olahragakuy.ui.theme.KuyOrange
import com.example.olahragakuy.ui.theme.KuyText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

private val BusinessCardStart = Color(0xFF244872)
private val BusinessCardEnd = Color(0xFF142B45)
private val BusinessDialogBg = Color(0xFF162D48)
private val StatusActiveGreen = Color(0xFF4ADE80)
private val StatusPendingAmber = Color(0xFFFBBF24)
private val StatusRejectedRed = Color(0xFFF87171)

/**
 * Kartu menu dinamis pada halaman Pengaturan Akun untuk beralih antara
 * Akun Biasa dan Akun Bisnis. Tidak dirender jika pengguna adalah Admin.
 */
@Composable
fun BusinessAccountSwitchCard(
    currentRole: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isAdminRole(currentRole)) return

    val isBusiness = isBusinessRole(currentRole)
    val title = if (isBusiness) "Kembali ke Akun Biasa" else "Beralih ke Akun Bisnis"
    val subtitle = if (isBusiness) {
        "Fitur kelola venue disembunyikan, namun data venue & riwayat tetap aman tersimpan."
    } else {
        "Kelola & ajukan lokasi olahraga milik Anda agar tampil di peta."
    }
    val icon = if (isBusiness) Icons.Rounded.PersonOutline else Icons.Rounded.Storefront
    val borderColor = if (isBusiness) HomeBlue else HomeOrange.copy(alpha = 0.85f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(BusinessCardStart, BusinessCardEnd),
                ),
            )
            .border(
                width = 1.2.dp,
                color = borderColor,
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (isBusiness) HomeBlue.copy(alpha = 0.7f) else HomeOrange.copy(alpha = 0.2f),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isBusiness) Color.White else HomeOrange,
                    modifier = Modifier.size(24.dp),
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    color = HomeText,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                )
                Text(
                    text = subtitle,
                    color = KuyText.copy(alpha = 0.78f),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                )
            }

            Spacer(Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = if (isBusiness) HomeText.copy(alpha = 0.75f) else HomeOrange,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

/**
 * Dialog konfirmasi peralihan role akun antara Akun Biasa (`member`) dan Akun Bisnis (`business`).
 * Memanggil [switchAccountRole] saat runtime dan aman dijalankan di `@Preview`.
 */
@Composable
fun BusinessRoleSwitchDialog(
    currentRole: String?,
    initialBusinessName: String = "",
    onDismiss: () -> Unit,
    onSwitched: (newRole: String) -> Unit,
) {
    if (isAdminRole(currentRole)) return

    val isPreview = LocalInspectionMode.current
    val switchingToBusiness = !isBusinessRole(currentRole)
    val targetRole = if (switchingToBusiness) ACCOUNT_ROLE_BUSINESS else ACCOUNT_ROLE_MEMBER

    var businessNameInput by rememberSaveable(initialBusinessName) {
        mutableStateOf(initialBusinessName.take(BUSINESS_NAME_MAX_LENGTH))
    }
    var isSubmitting by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = BusinessDialogBg,
                border = BorderStroke(1.dp, HomeBlue),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(
                                if (switchingToBusiness) HomeOrange.copy(alpha = 0.18f)
                                else HomeBlue.copy(alpha = 0.55f),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (switchingToBusiness) {
                                Icons.Rounded.Storefront
                            } else {
                                Icons.Rounded.PersonOutline
                            },
                            contentDescription = null,
                            tint = if (switchingToBusiness) HomeOrange else Color.White,
                            modifier = Modifier.size(30.dp),
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = if (switchingToBusiness) {
                            "Beralih ke Akun Bisnis"
                        } else {
                            "Kembali ke Akun Biasa?"
                        },
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = if (switchingToBusiness) {
                            "Sebagai Akun Bisnis, Anda dapat mengajukan dan mengelola lokasi olahraga di peta OlahragaKuy. Setiap pengajuan baru maupun perubahan lokasi aktif akan melalui verifikasi Admin."
                        } else {
                            "Menu kelola venue di peta dan ringkasan bisnis di profil akan disembunyikan. Seluruh data lokasi dan riwayat pengajuan Anda tetap aman tersimpan di Firestore dan bisa diakses lagi kapan saja."
                        },
                        color = HomeText.copy(alpha = 0.88f),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center,
                    )

                    if (switchingToBusiness) {
                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            value = businessNameInput,
                            onValueChange = { next ->
                                if (next.length <= BUSINESS_NAME_MAX_LENGTH) {
                                    businessNameInput = next
                                    errorMessage = null
                                }
                            },
                            enabled = !isSubmitting,
                            singleLine = true,
                            label = {
                                Text(
                                    text = "Nama Bisnis / Venue Utama (Opsional)",
                                    fontFamily = Poppins,
                                    fontSize = 12.sp,
                                )
                            },
                            placeholder = {
                                Text(
                                    text = "Contoh: BolaKuy Sport Club",
                                    fontFamily = Poppins,
                                    fontSize = 13.sp,
                                    color = KuyText.copy(alpha = 0.45f),
                                )
                            },
                            supportingText = {
                                Text(
                                    text = "${businessNameInput.length}/$BUSINESS_NAME_MAX_LENGTH",
                                    fontFamily = Poppins,
                                    fontSize = 11.sp,
                                    color = KuyText.copy(alpha = 0.6f),
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.End,
                                )
                            },
                            textStyle = TextStyle(
                                color = Color.White,
                                fontFamily = Poppins,
                                fontSize = 14.sp,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HomeOrange,
                                unfocusedBorderColor = HomeBlue,
                                focusedLabelColor = HomeOrange,
                                unfocusedLabelColor = HomeText.copy(alpha = 0.7f),
                                cursorColor = HomeOrange,
                                focusedContainerColor = KuyNavy.copy(alpha = 0.55f),
                                unfocusedContainerColor = KuyNavy.copy(alpha = 0.45f),
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = errorMessage.orEmpty(),
                            color = KuyError,
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.5.dp, HomeBlue),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = HomeText,
                            ),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Text(
                                text = "Batal",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                            )
                        }

                        Button(
                            onClick = {
                                if (isSubmitting) return@Button
                                errorMessage = null
                                if (isPreview) {
                                    onSwitched(targetRole)
                                    return@Button
                                }
                                isSubmitting = true
                                switchAccountRole(
                                    targetRole = targetRole,
                                    businessName = if (switchingToBusiness) businessNameInput else null,
                                    onSuccess = {
                                        isSubmitting = false
                                        onSwitched(targetRole)
                                    },
                                    onError = { message ->
                                        isSubmitting = false
                                        errorMessage = message
                                    },
                                )
                            },
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (switchingToBusiness) HomeOrange else KuyButton,
                                contentColor = Color.White,
                                disabledContainerColor = KuyButton.copy(alpha = 0.55f),
                            ),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp),
                                )
                            } else {
                                Text(
                                    text = if (switchingToBusiness) "Aktifkan" else "Lanjutkan",
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Badge kompak `"Business Account"` untuk area header profil akun bisnis,
 * opsional menampilkan nama bisnis jika sudah diisi.
 */
@Composable
fun BusinessAccountBadge(
    modifier: Modifier = Modifier,
    businessName: String = "",
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = HomeOrange.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, HomeOrange),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = "Business Account",
                    tint = HomeOrange,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "Business Account",
                    color = HomeOrange,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                )
            }
        }

        val cleanName = businessName.trim()
        if (cleanName.isNotEmpty()) {
            Text(
                text = cleanName,
                color = HomeText.copy(alpha = 0.82f),
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Kartu ringkasan status venue milik akun bisnis (*Aktif*, *Menunggu ACC*, *Ditolak*)
 * beserta tombol pintas menuju halaman `Venue Settings`.
 */
@Composable
fun BusinessVenueSummaryCard(
    summary: BusinessVenueSummary,
    onOpenVenueSettings: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = HomeBlue.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, HomeBlue),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storefront,
                        contentDescription = null,
                        tint = KuyOrange,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Ringkasan Lokasi Bisnis",
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                    )
                }

                if (isLoading) {
                    CircularProgressIndicator(
                        color = HomeOrange,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BusinessVenueMetricPill(
                    label = "Aktif",
                    count = summary.activeCount,
                    accentColor = StatusActiveGreen,
                    modifier = Modifier.weight(1f),
                )
                BusinessVenueMetricPill(
                    label = "Menunggu ACC",
                    count = summary.pendingCount,
                    accentColor = StatusPendingAmber,
                    modifier = Modifier.weight(1f),
                )
                BusinessVenueMetricPill(
                    label = "Ditolak",
                    count = summary.rejectedCount,
                    accentColor = StatusRejectedRed,
                    modifier = Modifier.weight(1f),
                )
            }

            Button(
                onClick = onOpenVenueSettings,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HomeOrange,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Venue Settings",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                )
            }
        }
    }
}

@Composable
private fun BusinessVenueMetricPill(
    label: String,
    count: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(HomeNavy.copy(alpha = 0.72f))
            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = count.toString(),
            color = accentColor,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
        )
        Text(
            text = label,
            color = HomeText.copy(alpha = 0.86f),
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 10.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(name = "Switch Card - User & Business", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessAccountSwitchCardPreview() {
    OlahragaKuyTheme {
        Column(
            modifier = Modifier
                .background(HomeNavy)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            BusinessAccountSwitchCard(
                currentRole = ACCOUNT_ROLE_MEMBER,
                onClick = {},
            )
            BusinessAccountSwitchCard(
                currentRole = ACCOUNT_ROLE_BUSINESS,
                onClick = {},
            )
        }
    }
}

@Preview(name = "Badge & Summary Card", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessBadgeAndSummaryPreview() {
    OlahragaKuyTheme {
        Column(
            modifier = Modifier
                .background(HomeNavy)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            BusinessAccountBadge(businessName = "BolaKuy Sport Club")
            BusinessVenueSummaryCard(
                summary = summarizeBusinessVenues(SampleBusinessVenues),
                onOpenVenueSettings = {},
            )
        }
    }
}

@Preview(name = "Dialog Beralih ke Bisnis", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessRoleSwitchToBusinessDialogPreview() {
    OlahragaKuyTheme {
        Box(modifier = Modifier.background(HomeNavy)) {
            BusinessRoleSwitchDialog(
                currentRole = ACCOUNT_ROLE_MEMBER,
                onDismiss = {},
                onSwitched = {},
            )
        }
    }
}

@Preview(name = "Dialog Kembali ke Biasa", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessRoleSwitchToRegularDialogPreview() {
    OlahragaKuyTheme {
        Box(modifier = Modifier.background(HomeNavy)) {
            BusinessRoleSwitchDialog(
                currentRole = ACCOUNT_ROLE_BUSINESS,
                onDismiss = {},
                onSwitched = {},
            )
        }
    }
}
