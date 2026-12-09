package com.example.olahragakuy.ui.i18n

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

/**
 * Agregator kamus string UI & sistem OlahragaKuy (ID ↔ EN).
 * Domain tambahan akan ditambahkan secara bertahap dan modular pada kloter-kloter berikutnya.
 */
data class AppStrings(
    val language: AppLanguage,
    val locale: Locale,
    val languageSectionTitle: String,
    val languageSectionSubtitle: String,
    val languageIndonesiaLabel: String,
    val languageEnglishLabel: String,
    val languageChangedToast: String,
    val commonBack: String,
    val commonCancel: String,
    val commonSave: String,
    val commonClose: String,
    val commonOk: String,
    val commonLoading: String,
    val commonRetry: String,
    val commonDefaultUserName: String,
)

val AppStringsId = AppStrings(
    language = AppLanguage.ID,
    locale = AppLanguage.ID.toLocale(),
    languageSectionTitle = "Bahasa",
    languageSectionSubtitle = "Pilih bahasa tampilan aplikasi",
    languageIndonesiaLabel = "Bahasa Indonesia",
    languageEnglishLabel = "English",
    languageChangedToast = "Bahasa diubah ke Bahasa Indonesia",
    commonBack = "Kembali",
    commonCancel = "Batal",
    commonSave = "Simpan",
    commonClose = "Tutup",
    commonOk = "OK",
    commonLoading = "Memuat...",
    commonRetry = "Coba lagi",
    commonDefaultUserName = "Pengguna",
)

val AppStringsEn = AppStrings(
    language = AppLanguage.EN,
    locale = AppLanguage.EN.toLocale(),
    languageSectionTitle = "Language",
    languageSectionSubtitle = "Choose app display language",
    languageIndonesiaLabel = "Bahasa Indonesia",
    languageEnglishLabel = "English",
    languageChangedToast = "Language changed to English",
    commonBack = "Back",
    commonCancel = "Cancel",
    commonSave = "Save",
    commonClose = "Close",
    commonOk = "OK",
    commonLoading = "Loading...",
    commonRetry = "Try again",
    commonDefaultUserName = "User",
)

/**
 * Penyedia kamus [AppStrings] untuk kode Compose maupun non-Compose (cold-start safe).
 */
object AppStringsProvider {
    fun get(language: AppLanguage): AppStrings = when (language) {
        AppLanguage.ID -> AppStringsId
        AppLanguage.EN -> AppStringsEn
    }

    fun get(context: Context): AppStrings = get(AppLanguageHolder.resolve(context))
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ID }

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { AppStringsId }
