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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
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
import androidx.compose.ui.platform.LocalContext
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
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.business
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.i18n.profile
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
private val BusinessStripBg = Color(0xFF13263D)
private val BusinessStripBorder = Color.White.copy(alpha = 0.14f)
private val BusinessStripMuted = Color(0xFF9EB3C8)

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

    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val isBusiness = isBusinessRole(currentRole)
    val title = if (isBusiness) {
        strings.business.switchToRegularTitle
    } else {
        strings.business.switchToBusinessTitle
    }
    val subtitle = if (isBusiness) {
        if (language == AppLanguage.EN) {
            "Venue management tools will be hidden, while your venue data and history remain safely saved."
        } else {
            "Fitur kelola venue disembunyikan, namun data venue & riwayat tetap aman tersimpan."
        }
    } else {
        if (language == AppLanguage.EN) {
            "Manage and submit your sports venues to appear on the map."
        } else {
            "Kelola & ajukan lokasi olahraga milik Anda agar tampil di peta."
        }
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
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val switchingToBusiness = !isBusinessRole(currentRole)
    val targetRole = if (switchingToBusiness) ACCOUNT_ROLE_BUSINESS else ACCOUNT_ROLE_MEMBER
    val trimmedExistingBusinessName = initialBusinessName.trim()
    val hasLockedBusinessName = trimmedExistingBusinessName.isNotEmpty()

    var businessNameInput by rememberSaveable(initialBusinessName) {
        mutableStateOf(
            if (hasLockedBusinessName) {
                trimmedExistingBusinessName.take(BUSINESS_NAME_MAX_LENGTH)
            } else {
                ""
            },
        )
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
                        .verticalScroll(rememberScrollState())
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
                            strings.business.switchToBusinessTitle
                        } else {
                            "${strings.business.switchToRegularTitle}?"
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
                            if (language == AppLanguage.EN) {
                                "As a Business Account, you can submit and manage sports venues on the OlahragaKuy map. Every new submission or edit to an active venue will go through Admin verification."
                            } else {
                                "Sebagai Akun Bisnis, Anda dapat mengajukan dan mengelola lokasi olahraga di peta OlahragaKuy. Setiap pengajuan baru maupun perubahan lokasi aktif akan melalui verifikasi Admin."
                            }
                        } else {
                            if (language == AppLanguage.EN) {
                                "Venue management on the map and the business summary on your profile will be hidden. All of your venue data, business name, and submission history stay safely saved and can be accessed again anytime."
                            } else {
                                "Menu kelola venue di peta dan ringkasan bisnis di profil akan disembunyikan. Seluruh data lokasi, nama bisnis, dan riwayat pengajuan Anda tetap aman tersimpan di Firestore dan bisa diakses lagi kapan saja."
                            }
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

                        if (hasLockedBusinessName) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = KuyNavy.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, HomeOrange.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = HomeOrange,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = if (language == AppLanguage.EN) {
                                                "Registered Business Name"
                                            } else {
                                                "Nama Bisnis Terdaftar"
                                            },
                                            color = HomeOrange,
                                            fontFamily = Poppins,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.5.sp,
                                        )
                                    }
                                    Text(
                                        text = trimmedExistingBusinessName,
                                        color = Color.White,
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                    )
                                    Text(
                                        text = if (language == AppLanguage.EN) {
                                            "This business name is already registered and will be reactivated automatically. To change it, submit a request via Account Settings."
                                        } else {
                                            "Nama bisnis ini sudah terdaftar dan otomatis aktif kembali. Jika ingin mengubahnya, ajukan perubahan melalui Pengaturan Akun."
                                        },
                                        color = HomeText.copy(alpha = 0.78f),
                                        fontFamily = Poppins,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp,
                                    )
                                }
                            }
                        } else {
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
                                isError = !errorMessage.isNullOrBlank(),
                                label = {
                                    Text(
                                        text = if (language == AppLanguage.EN) {
                                            "Business Name *"
                                        } else {
                                            "Nama Bisnis *"
                                        },
                                        fontFamily = Poppins,
                                        fontSize = 12.sp,
                                    )
                                },
                                placeholder = {
                                    Text(
                                        text = if (language == AppLanguage.EN) {
                                            "Example: BolaKuy Sport Club"
                                        } else {
                                            "Contoh: BolaKuy Sport Club"
                                        },
                                        fontFamily = Poppins,
                                        fontSize = 13.sp,
                                        color = KuyText.copy(alpha = 0.45f),
                                    )
                                },
                                supportingText = {
                                    Text(
                                        text = "${businessNameInput.trim().length}/$BUSINESS_NAME_MAX_LENGTH",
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
                                    errorBorderColor = KuyError,
                                    focusedLabelColor = HomeOrange,
                                    unfocusedLabelColor = HomeText.copy(alpha = 0.7f),
                                    errorLabelColor = KuyError,
                                    cursorColor = HomeOrange,
                                    focusedContainerColor = KuyNavy.copy(alpha = 0.55f),
                                    unfocusedContainerColor = KuyNavy.copy(alpha = 0.45f),
                                    errorContainerColor = KuyNavy.copy(alpha = 0.55f),
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )

                            Spacer(Modifier.height(6.dp))

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = HomeBlue.copy(alpha = 0.3f),
                                border = BorderStroke(1.dp, HomeBlue.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = HomeOrange,
                                        modifier = Modifier
                                            .padding(top = 1.dp)
                                            .size(16.dp),
                                    )
                                    Text(
                                        text = if (language == AppLanguage.EN) {
                                            "Business name is required and will be locked once registered. Any future name changes require Admin approval."
                                        } else {
                                            "Nama bisnis wajib diisi dan akan terkunci setelah didaftarkan. Perubahan nama selanjutnya hanya dapat dilakukan lewat persetujuan Admin."
                                        },
                                        color = HomeText.copy(alpha = 0.84f),
                                        fontFamily = Poppins,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp,
                                    )
                                }
                            }
                        }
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
                                text = strings.common.cancel,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                            )
                        }

                        Button(
                            onClick = {
                                if (isSubmitting) return@Button
                                errorMessage = null

                                val submittedBusinessName = if (switchingToBusiness && !hasLockedBusinessName) {
                                    val cleanName = businessNameInput.trim()
                                    when {
                                        cleanName.isEmpty() -> {
                                            errorMessage = strings.business.repoFirstBusinessNameRequired
                                            return@Button
                                        }
                                        cleanName.length > BUSINESS_NAME_MAX_LENGTH -> {
                                            errorMessage = strings.business.formatBusinessNameMaxLength(BUSINESS_NAME_MAX_LENGTH)
                                            return@Button
                                        }
                                        else -> cleanName
                                    }
                                } else {
                                    null
                                }

                                if (isPreview) {
                                    onSwitched(targetRole)
                                    return@Button
                                }
                                isSubmitting = true
                                switchAccountRole(
                                    targetRole = targetRole,
                                    businessName = submittedBusinessName,
                                    onSuccess = {
                                        isSubmitting = false
                                        onSwitched(targetRole)
                                    },
                                    onError = { message ->
                                        isSubmitting = false
                                        errorMessage = message
                                    },
                                    language = AppLanguageHolder.resolve(context),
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
                                    text = if (switchingToBusiness) {
                                        if (language == AppLanguage.EN) "Activate" else "Aktifkan"
                                    } else {
                                        strings.common.continueAction
                                    },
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
 * Kartu pengaturan untuk melihat nama bisnis yang terkunci serta mengajukan perubahan
 * nama bisnis ke Admin beserta status real-time ([BusinessNameChangeRequest]).
 */
@Composable
fun BusinessNameChangeSettingsCard(
    currentBusinessName: String,
    latestRequest: BusinessNameChangeRequest?,
    onRequestChangeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val cleanCurrentName = currentBusinessName.trim()
    val pendingRequest = latestRequest?.takeIf { it.status == BusinessNameRequestStatus.PENDING }
    val rejectedRequest = latestRequest?.takeIf { it.status == BusinessNameRequestStatus.REJECTED }
    val isPending = pendingRequest != null

    Column(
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
                color = if (isPending) StatusPendingAmber.copy(alpha = 0.75f) else HomeOrange.copy(alpha = 0.75f),
                shape = RoundedCornerShape(18.dp),
            )
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(HomeOrange.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = if (language == AppLanguage.EN) "Business Name" else "Nama Bisnis",
                    tint = HomeOrange,
                    modifier = Modifier.size(24.dp),
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = if (language == AppLanguage.EN) "Active Business Name" else "Nama Bisnis Aktif",
                    color = KuyText.copy(alpha = 0.75f),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                )
                Text(
                    text = cleanCurrentName.ifEmpty {
                        if (language == AppLanguage.EN) "Not registered yet" else "Belum terdaftar"
                    },
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (pendingRequest != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StatusPendingAmber.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, StatusPendingAmber.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HourglassTop,
                        contentDescription = null,
                        tint = StatusPendingAmber,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(16.dp),
                    )
                    Text(
                        text = if (language == AppLanguage.EN) {
                            "Pending Admin approval: ${pendingRequest.requestedBusinessName}"
                        } else {
                            "Menunggu ACC Admin: ${pendingRequest.requestedBusinessName}"
                        },
                        color = StatusPendingAmber,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                }
            }
        } else if (rejectedRequest != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StatusRejectedRed.copy(alpha = 0.13f),
                border = BorderStroke(1.dp, StatusRejectedRed.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = StatusRejectedRed,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(16.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (language == AppLanguage.EN) {
                                "Request to change to \"${rejectedRequest.requestedBusinessName}\" was rejected"
                            } else {
                                "Pengajuan ubah ke \"${rejectedRequest.requestedBusinessName}\" ditolak"
                            },
                            color = StatusRejectedRed,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                        )
                        if (rejectedRequest.rejectionReason.isNotBlank()) {
                            Text(
                                text = if (language == AppLanguage.EN) {
                                    "Reason: ${rejectedRequest.rejectionReason}"
                                } else {
                                    "Alasan: ${rejectedRequest.rejectionReason}"
                                },
                                color = HomeText.copy(alpha = 0.85f),
                                fontFamily = Poppins,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = onRequestChangeClick,
            enabled = !isPending && cleanCurrentName.isNotEmpty(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = HomeOrange,
                contentColor = Color.White,
                disabledContainerColor = HomeBlue.copy(alpha = 0.5f),
                disabledContentColor = HomeText.copy(alpha = 0.55f),
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = strings.business.requestBusinessNameChangeButton,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
            )
        }
    }
}

/**
 * Dialog pengajuan perubahan nama bisnis oleh Akun Bisnis yang akan dimoderasi Admin.
 * Menggunakan [validateBusinessNameChangeInput] dan [submitBusinessNameChangeRequest],
 * serta aman dijalankan di `@Preview`.
 */
@Composable
fun BusinessNameChangeRequestDialog(
    currentBusinessName: String,
    onDismiss: () -> Unit,
    onSubmitted: () -> Unit,
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val cleanCurrentName = currentBusinessName.trim()

    var requestedNameInput by rememberSaveable(cleanCurrentName) { mutableStateOf("") }
    var reasonInput by rememberSaveable { mutableStateOf("") }
    var requestedNameError by rememberSaveable { mutableStateOf<String?>(null) }
    var reasonError by rememberSaveable { mutableStateOf<String?>(null) }
    var submitError by rememberSaveable { mutableStateOf<String?>(null) }
    var isSubmitting by rememberSaveable { mutableStateOf(false) }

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
                shape = RoundedCornerShape(26.dp),
                color = BusinessDialogBg,
                border = BorderStroke(1.dp, HomeBlue),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 22.dp, vertical = 22.dp),
                ) {
                    Text(
                        text = strings.business.requestBusinessNameChangeButton,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = if (language == AppLanguage.EN) {
                            "Changing your business name requires Admin approval. Once approved, the owner name across all of your venues will be updated automatically."
                        } else {
                            "Perubahan nama bisnis memerlukan persetujuan Admin. Setelah disetujui, nama pemilik pada seluruh venue Anda akan ikut diperbarui."
                        },
                        color = HomeText.copy(alpha = 0.84f),
                        fontFamily = Poppins,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                    )

                    Spacer(Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = KuyNavy.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, HomeBlue.copy(alpha = 0.75f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = if (language == AppLanguage.EN) {
                                    "Current Business Name"
                                } else {
                                    "Nama Bisnis Saat Ini"
                                },
                                color = KuyText.copy(alpha = 0.65f),
                                fontFamily = Poppins,
                                fontSize = 11.sp,
                            )
                            Text(
                                text = cleanCurrentName.ifEmpty { "-" },
                                color = Color.White,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value = requestedNameInput,
                        onValueChange = { next ->
                            if (next.length <= BUSINESS_NAME_MAX_LENGTH) {
                                requestedNameInput = next
                                requestedNameError = null
                                submitError = null
                            }
                        },
                        enabled = !isSubmitting,
                        singleLine = true,
                        isError = !requestedNameError.isNullOrBlank(),
                        label = {
                            Text(
                                text = if (language == AppLanguage.EN) {
                                    "New Business Name *"
                                } else {
                                    "Nama Bisnis Baru *"
                                },
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                            )
                        },
                        placeholder = {
                            Text(
                                text = if (language == AppLanguage.EN) {
                                    "Example: Arena BolaKuy Medan"
                                } else {
                                    "Contoh: Arena BolaKuy Medan"
                                },
                                fontFamily = Poppins,
                                fontSize = 13.sp,
                                color = KuyText.copy(alpha = 0.45f),
                            )
                        },
                        supportingText = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = requestedNameError.orEmpty(),
                                    color = KuyError,
                                    fontFamily = Poppins,
                                    fontSize = 11.sp,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${requestedNameInput.trim().length}/$BUSINESS_NAME_MAX_LENGTH",
                                    color = KuyText.copy(alpha = 0.6f),
                                    fontFamily = Poppins,
                                    fontSize = 11.sp,
                                )
                            }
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
                            errorBorderColor = KuyError,
                            focusedLabelColor = HomeOrange,
                            unfocusedLabelColor = HomeText.copy(alpha = 0.7f),
                            errorLabelColor = KuyError,
                            cursorColor = HomeOrange,
                            focusedContainerColor = KuyNavy.copy(alpha = 0.55f),
                            unfocusedContainerColor = KuyNavy.copy(alpha = 0.45f),
                            errorContainerColor = KuyNavy.copy(alpha = 0.55f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = reasonInput,
                        onValueChange = { next ->
                            if (next.length <= BUSINESS_NAME_REQUEST_REASON_MAX_LENGTH) {
                                reasonInput = next
                                reasonError = null
                                submitError = null
                            }
                        },
                        enabled = !isSubmitting,
                        minLines = 2,
                        maxLines = 4,
                        isError = !reasonError.isNullOrBlank(),
                        label = {
                            Text(
                                text = if (language == AppLanguage.EN) {
                                    "Reason for Change (Optional)"
                                } else {
                                    "Alasan Perubahan (Opsional)"
                                },
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                            )
                        },
                        placeholder = {
                            Text(
                                text = if (language == AppLanguage.EN) {
                                    "Example: Official business rebranding"
                                } else {
                                    "Contoh: Rebranding nama usaha resmi"
                                },
                                fontFamily = Poppins,
                                fontSize = 13.sp,
                                color = KuyText.copy(alpha = 0.45f),
                            )
                        },
                        supportingText = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = reasonError.orEmpty(),
                                    color = KuyError,
                                    fontFamily = Poppins,
                                    fontSize = 11.sp,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${reasonInput.trim().length}/$BUSINESS_NAME_REQUEST_REASON_MAX_LENGTH",
                                    color = KuyText.copy(alpha = 0.6f),
                                    fontFamily = Poppins,
                                    fontSize = 11.sp,
                                )
                            }
                        },
                        textStyle = TextStyle(
                            color = Color.White,
                            fontFamily = Poppins,
                            fontSize = 13.5.sp,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HomeOrange,
                            unfocusedBorderColor = HomeBlue,
                            errorBorderColor = KuyError,
                            focusedLabelColor = HomeOrange,
                            unfocusedLabelColor = HomeText.copy(alpha = 0.7f),
                            errorLabelColor = KuyError,
                            cursorColor = HomeOrange,
                            focusedContainerColor = KuyNavy.copy(alpha = 0.55f),
                            unfocusedContainerColor = KuyNavy.copy(alpha = 0.45f),
                            errorContainerColor = KuyNavy.copy(alpha = 0.55f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (!submitError.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = submitError.orEmpty(),
                            color = KuyError,
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.5.dp, HomeBlue),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = HomeText),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                        ) {
                            Text(
                                text = strings.common.cancel,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                            )
                        }

                        Button(
                            onClick = {
                                if (isSubmitting) return@Button
                                val validation = validateBusinessNameChangeInput(
                                    currentName = cleanCurrentName,
                                    requestedName = requestedNameInput,
                                    reason = reasonInput,
                                    language = language,
                                )
                                requestedNameError = validation.requestedNameError
                                reasonError = validation.reasonError
                                submitError = null
                                if (!validation.isValid) return@Button

                                if (isPreview) {
                                    onSubmitted()
                                    return@Button
                                }

                                isSubmitting = true
                                submitBusinessNameChangeRequest(
                                    currentBusinessName = cleanCurrentName,
                                    requestedBusinessName = requestedNameInput.trim(),
                                    reason = reasonInput.trim(),
                                    onSuccess = {
                                        isSubmitting = false
                                        onSubmitted()
                                    },
                                    onError = { message ->
                                        isSubmitting = false
                                        submitError = message
                                    },
                                    language = AppLanguageHolder.resolve(context),
                                )
                            },
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HomeOrange,
                                contentColor = Color.White,
                                disabledContainerColor = KuyButton.copy(alpha = 0.55f),
                            ),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Text(
                                    text = strings.common.send,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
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
    val strings = LocalAppStrings.current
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
                    contentDescription = strings.business.businessAccountBadge,
                    tint = HomeOrange,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = strings.business.businessAccountBadge,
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
 * Strip tipis kompak bergaya profesional ala Instagram untuk header profil Akun Bisnis.
 * Menampilkan ringkasan jumlah lokasi dikelola + indikator kecil jika ada pengajuan menunggu ACC,
 * dan langsung membuka Pengaturan Lokasi / Business Hub saat diklik.
 */
@Composable
fun BusinessDashboardStrip(
    summary: BusinessVenueSummary,
    onOpenVenueSettings: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
) {
    val profileStrings = LocalAppStrings.current.profile
    val stripShape = RoundedCornerShape(10.dp)
    Surface(
        onClick = onOpenVenueSettings,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 42.dp),
        shape = stripShape,
        color = BusinessStripBg,
        border = BorderStroke(1.dp, BusinessStripBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Storefront,
                contentDescription = null,
                tint = HomeOrange,
                modifier = Modifier.size(18.dp),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = profileStrings.businessDashboardTitle,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    lineHeight = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = profileStrings.businessDashboardVenueSummary(summary.totalManagedCount),
                    color = BusinessStripMuted,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (isLoading) {
                CircularProgressIndicator(
                    color = HomeOrange,
                    strokeWidth = 1.8.dp,
                    modifier = Modifier.size(15.dp),
                )
            } else if (summary.pendingCount > 0) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(StatusPendingAmber.copy(alpha = 0.16f))
                        .border(0.75.dp, StatusPendingAmber.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(StatusPendingAmber),
                    )
                    Text(
                        text = summary.pendingCount.toString(),
                        color = StatusPendingAmber,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.5.sp,
                        lineHeight = 13.sp,
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.55f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * Kartu ringkasan status venue milik akun bisnis (*Aktif*, *Menunggu ACC*, *Ditolak*)
 * beserta tombol pintas menuju halaman `Pengaturan Lokasi` / `Venue Settings`.
 */
@Composable
fun BusinessVenueSummaryCard(
    summary: BusinessVenueSummary,
    onOpenVenueSettings: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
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
                        text = if (language == AppLanguage.EN) {
                            "Business Venue Summary"
                        } else {
                            "Ringkasan Lokasi Bisnis"
                        },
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
                    label = strings.business.activeSummaryLabel,
                    count = summary.activeCount,
                    accentColor = StatusActiveGreen,
                    modifier = Modifier.weight(1f),
                )
                BusinessVenueMetricPill(
                    label = if (language == AppLanguage.EN) {
                        "Pending"
                    } else {
                        strings.business.pendingSummaryLabel
                    },
                    count = summary.pendingCount,
                    accentColor = StatusPendingAmber,
                    modifier = Modifier.weight(1f),
                )
                BusinessVenueMetricPill(
                    label = strings.business.rejectedSummaryLabel,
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
                    text = strings.business.venueSettingsTitle,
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

@Preview(name = "Switch Card - ID", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessAccountSwitchCardPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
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

@Preview(name = "Switch Card - EN", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessAccountSwitchCardEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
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

@Preview(name = "Badge & Summary Card - ID", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessBadgeAndSummaryPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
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

@Preview(name = "Badge & Summary Card - EN", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessBadgeAndSummaryEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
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

@Preview(name = "Dialog Beralih ke Bisnis (Baru) - ID", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessRoleSwitchToBusinessDialogPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(modifier = Modifier.background(HomeNavy)) {
            BusinessRoleSwitchDialog(
                currentRole = ACCOUNT_ROLE_MEMBER,
                initialBusinessName = "",
                onDismiss = {},
                onSwitched = {},
            )
        }
    }
}

@Preview(name = "Switch to Business Dialog (New) - EN", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessRoleSwitchToBusinessDialogEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Box(modifier = Modifier.background(HomeNavy)) {
            BusinessRoleSwitchDialog(
                currentRole = ACCOUNT_ROLE_MEMBER,
                initialBusinessName = "",
                onDismiss = {},
                onSwitched = {},
            )
        }
    }
}

@Preview(name = "Dialog Beralih ke Bisnis (Terkunci) - ID", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessRoleSwitchToBusinessLockedDialogPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(modifier = Modifier.background(HomeNavy)) {
            BusinessRoleSwitchDialog(
                currentRole = ACCOUNT_ROLE_MEMBER,
                initialBusinessName = "BolaKuy Sport Club",
                onDismiss = {},
                onSwitched = {},
            )
        }
    }
}

@Preview(name = "Dialog Kembali ke Biasa - ID", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessRoleSwitchToRegularDialogPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(modifier = Modifier.background(HomeNavy)) {
            BusinessRoleSwitchDialog(
                currentRole = ACCOUNT_ROLE_BUSINESS,
                initialBusinessName = "BolaKuy Sport Club",
                onDismiss = {},
                onSwitched = {},
            )
        }
    }
}

@Preview(name = "Kartu Ubah Nama Bisnis - ID", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessNameChangeSettingsCardsPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Column(
            modifier = Modifier
                .background(HomeNavy)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            BusinessNameChangeSettingsCard(
                currentBusinessName = "BolaKuy Sport Club",
                latestRequest = null,
                onRequestChangeClick = {},
            )
            BusinessNameChangeSettingsCard(
                currentBusinessName = "BolaKuy Sport Club",
                latestRequest = BusinessNameChangeRequest(
                    id = "req_pending",
                    userId = "uid_1",
                    userDisplayName = "Budi Santoso",
                    currentBusinessName = "BolaKuy Sport Club",
                    requestedBusinessName = "BolaKuy Arena Medan",
                    status = BusinessNameRequestStatus.PENDING,
                ),
                onRequestChangeClick = {},
            )
            BusinessNameChangeSettingsCard(
                currentBusinessName = "BolaKuy Sport Club",
                latestRequest = BusinessNameChangeRequest(
                    id = "req_rejected",
                    userId = "uid_1",
                    userDisplayName = "Budi Santoso",
                    currentBusinessName = "BolaKuy Sport Club",
                    requestedBusinessName = "Super Sport 999",
                    status = BusinessNameRequestStatus.REJECTED,
                    rejectionReason = "Nama terlalu umum, mohon cantumkan nama lokasi atau klub resmi.",
                ),
                onRequestChangeClick = {},
            )
        }
    }
}

@Preview(name = "Business Name Change Cards - EN", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessNameChangeSettingsCardsEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Column(
            modifier = Modifier
                .background(HomeNavy)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            BusinessNameChangeSettingsCard(
                currentBusinessName = "BolaKuy Sport Club",
                latestRequest = null,
                onRequestChangeClick = {},
            )
            BusinessNameChangeSettingsCard(
                currentBusinessName = "BolaKuy Sport Club",
                latestRequest = BusinessNameChangeRequest(
                    id = "req_pending",
                    userId = "uid_1",
                    userDisplayName = "Budi Santoso",
                    currentBusinessName = "BolaKuy Sport Club",
                    requestedBusinessName = "BolaKuy Arena Medan",
                    status = BusinessNameRequestStatus.PENDING,
                ),
                onRequestChangeClick = {},
            )
            BusinessNameChangeSettingsCard(
                currentBusinessName = "BolaKuy Sport Club",
                latestRequest = BusinessNameChangeRequest(
                    id = "req_rejected",
                    userId = "uid_1",
                    userDisplayName = "Budi Santoso",
                    currentBusinessName = "BolaKuy Sport Club",
                    requestedBusinessName = "Super Sport 999",
                    status = BusinessNameRequestStatus.REJECTED,
                    rejectionReason = "Name is too generic, please include the venue or official club name.",
                ),
                onRequestChangeClick = {},
            )
        }
    }
}

@Preview(name = "Dialog Ajukan Ubah Nama Bisnis - ID", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessNameChangeRequestDialogPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(modifier = Modifier.background(HomeNavy)) {
            BusinessNameChangeRequestDialog(
                currentBusinessName = "BolaKuy Sport Club",
                onDismiss = {},
                onSubmitted = {},
            )
        }
    }
}

@Preview(name = "Business Name Change Request Dialog - EN", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessNameChangeRequestDialogEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Box(modifier = Modifier.background(HomeNavy)) {
            BusinessNameChangeRequestDialog(
                currentBusinessName = "BolaKuy Sport Club",
                onDismiss = {},
                onSubmitted = {},
            )
        }
    }
}

@Preview(name = "Business Dashboard Strip - ID", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessDashboardStripPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Column(
            modifier = Modifier
                .background(HomeNavy)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BusinessDashboardStrip(
                summary = BusinessVenueSummary(activeCount = 2, pendingCount = 1),
                onOpenVenueSettings = {},
            )
            BusinessDashboardStrip(
                summary = BusinessVenueSummary(),
                onOpenVenueSettings = {},
            )
        }
    }
}

@Preview(name = "Business Dashboard Strip - EN", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessDashboardStripEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Column(
            modifier = Modifier
                .background(HomeNavy)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BusinessDashboardStrip(
                summary = BusinessVenueSummary(activeCount = 2, pendingCount = 1),
                onOpenVenueSettings = {},
            )
            BusinessDashboardStrip(
                summary = BusinessVenueSummary(),
                onOpenVenueSettings = {},
            )
        }
    }
}
