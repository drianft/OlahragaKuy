package com.example.olahragakuy.ui.i18n

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

private val PillContainerColor = Color(0xFF13263B)
private val PillBorderColor = Color.White.copy(alpha = 0.16f)
private val SettingsCardGradientStart = Color(0xFF244872)
private val SettingsCardGradientEnd = Color(0xFF142B45)
private val SettingsOptionInactiveBg = Color(0xFF0E2238)

/**
 * Tombol pill ringkas `ID | EN` untuk sudut atas layar Opening & Login.
 * Aman di mode `@Preview` (`LocalInspectionMode.current`).
 */
@Composable
fun KuyLanguagePillSwitcher(
    modifier: Modifier = Modifier,
    selectedLanguage: AppLanguage = LocalAppLanguage.current,
    onLanguageSelected: ((AppLanguage) -> Unit)? = null,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current

    Surface(
        modifier = modifier.height(34.dp),
        shape = CircleShape,
        color = PillContainerColor.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, PillBorderColor),
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            AppLanguage.entries.forEach { language ->
                val isSelected = language == selectedLanguage
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(if (isSelected) HomeOrange else Color.Transparent)
                        .semantics {
                            selected = isSelected
                            contentDescription = language.nativeLabel
                        }
                        .clickable(role = Role.RadioButton) {
                            if (!isSelected) {
                                if (onLanguageSelected != null) {
                                    onLanguageSelected(language)
                                } else if (!isPreview) {
                                    AppLanguageHolder.setLanguage(context, language)
                                }
                            }
                        }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = language.shortLabel,
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.72f),
                        fontFamily = Poppins,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * Kartu pengatur Bahasa (`Bahasa Indonesia` | `English`) yang selaras dengan kartu pengaturan
 * pada `AccountSettingsScreen` dan `AdminProfileEditScreen`.
 * Mengganti bahasa secara instan tanpa restart Activity dan aman di mode `@Preview`.
 */
@Composable
fun KuyLanguageSettingsCard(
    modifier: Modifier = Modifier,
    selectedLanguage: AppLanguage = LocalAppLanguage.current,
    onLanguageSelected: ((AppLanguage) -> Unit)? = null,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(SettingsCardGradientStart, SettingsCardGradientEnd),
                ),
            )
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = strings.languageSectionTitle,
                tint = Color.White,
                modifier = Modifier.size(30.dp),
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.languageSectionTitle,
                    color = HomeText,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
                Text(
                    text = strings.languageSectionSubtitle,
                    color = HomeText.copy(alpha = 0.78f),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LanguageOptionButton(
                label = strings.languageIndonesiaLabel,
                isSelected = selectedLanguage == AppLanguage.ID,
                onClick = {
                    if (selectedLanguage != AppLanguage.ID) {
                        if (onLanguageSelected != null) {
                            onLanguageSelected(AppLanguage.ID)
                        } else if (!isPreview) {
                            AppLanguageHolder.setLanguage(context, AppLanguage.ID)
                        }
                    }
                },
                modifier = Modifier.weight(1f),
            )
            LanguageOptionButton(
                label = strings.languageEnglishLabel,
                isSelected = selectedLanguage == AppLanguage.EN,
                onClick = {
                    if (selectedLanguage != AppLanguage.EN) {
                        if (onLanguageSelected != null) {
                            onLanguageSelected(AppLanguage.EN)
                        } else if (!isPreview) {
                            AppLanguageHolder.setLanguage(context, AppLanguage.EN)
                        }
                    }
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun LanguageOptionButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(42.dp)
            .semantics { selected = isSelected },
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) HomeOrange else SettingsOptionInactiveBg.copy(alpha = 0.80f),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) Color.White.copy(alpha = 0.28f) else PillBorderColor,
        ),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = label,
                color = if (isSelected) Color.White else HomeText.copy(alpha = 0.82f),
                fontFamily = Poppins,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Varian baris pengaturan bahasa minimalis ala X/IG di atas kanvas [HomeNavy].
 * Menampilkan ikon bahasa di kiri, judul & subjudul di tengah, serta pill `ID | EN` instan di kanan
 * tanpa restart Activity dan 100% aman untuk `@Preview` (`LocalInspectionMode.current`).
 */
@Composable
fun KuyLanguageSettingsRow(
    modifier: Modifier = Modifier,
    selectedLanguage: AppLanguage = LocalAppLanguage.current,
    onLanguageSelected: ((AppLanguage) -> Unit)? = null,
) {
    val strings = LocalAppStrings.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = strings.languageSectionTitle,
                tint = HomeText,
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = strings.languageSectionTitle,
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = strings.languageSectionSubtitle,
                color = Color.White.copy(alpha = 0.64f),
                fontFamily = Poppins,
                fontWeight = FontWeight.Normal,
                fontSize = 12.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.width(12.dp))

        KuyLanguagePillSwitcher(
            selectedLanguage = selectedLanguage,
            onLanguageSelected = onLanguageSelected,
        )
    }
}

@Preview(name = "Language Pill (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun LanguagePillSwitcherIdPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(
            modifier = Modifier
                .background(HomeNavy)
                .padding(16.dp),
        ) {
            KuyLanguagePillSwitcher()
        }
    }
}

@Preview(name = "Language Pill (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun LanguagePillSwitcherEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Box(
            modifier = Modifier
                .background(HomeNavy)
                .padding(16.dp),
        ) {
            KuyLanguagePillSwitcher()
        }
    }
}

@Preview(name = "Language Settings Card (ID)", showBackground = true, widthDp = 360)
@Composable
private fun LanguageSettingsCardIdPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(
            modifier = Modifier
                .background(HomeNavy)
                .padding(16.dp),
        ) {
            KuyLanguageSettingsCard()
        }
    }
}

@Preview(name = "Language Settings Card (EN)", showBackground = true, widthDp = 360)
@Composable
private fun LanguageSettingsCardEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Box(
            modifier = Modifier
                .background(HomeNavy)
                .padding(16.dp),
        ) {
            KuyLanguageSettingsCard()
        }
    }
}

@Preview(name = "Language Settings Row (ID)", showBackground = true, widthDp = 393)
@Composable
private fun LanguageSettingsRowIdPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(modifier = Modifier.background(HomeNavy)) {
            KuyLanguageSettingsRow()
        }
    }
}

@Preview(name = "Language Settings Row (EN)", showBackground = true, widthDp = 393)
@Composable
private fun LanguageSettingsRowEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Box(modifier = Modifier.background(HomeNavy)) {
            KuyLanguageSettingsRow()
        }
    }
}
