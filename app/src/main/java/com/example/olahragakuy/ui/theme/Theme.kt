package com.example.olahragakuy.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings

private val KuyColors = darkColorScheme(
    primary = KuyOrange,
    onPrimary = KuyNavy,
    secondary = KuyBlue,
    background = KuyNavy,
    surface = KuyNavy,
    onBackground = KuyText,
    onSurface = KuyText,
    error = KuyError,
)

@Composable
fun OlahragaKuyTheme(
    language: AppLanguage? = null,
    content: @Composable () -> Unit,
) {
    val isPreview = LocalInspectionMode.current
    val resolvedLanguage = if (isPreview) {
        language ?: AppLanguage.ID
    } else {
        AppLanguageHolder.ensureInitialized(LocalContext.current)
        language ?: AppLanguageHolder.currentLanguage
    }
    val appStrings = AppStringsProvider.get(resolvedLanguage)

    CompositionLocalProvider(
        LocalAppLanguage provides resolvedLanguage,
        LocalAppStrings provides appStrings,
    ) {
        MaterialTheme(colorScheme = KuyColors, typography = Typography) {
            CompositionLocalProvider(
                LocalContentColor provides KuyText,
                content = content,
            )
        }
    }
}
