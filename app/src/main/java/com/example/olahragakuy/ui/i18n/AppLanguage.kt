package com.example.olahragakuy.ui.i18n

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Bahasa tampilan aplikasi yang didukung oleh OlahragaKuy.
 */
enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val shortLabel: String,
) {
    ID(
        code = "id",
        nativeLabel = "Bahasa Indonesia",
        shortLabel = "ID",
    ),
    EN(
        code = "en",
        nativeLabel = "English",
        shortLabel = "EN",
    ),
    ;

    fun toLocale(): Locale = when (this) {
        ID -> Locale.forLanguageTag("id-ID")
        EN -> Locale.US
    }

    companion object {
        fun fromCodeOrNull(raw: String?): AppLanguage? {
            val normalized = raw?.trim()?.lowercase(Locale.ROOT).orEmpty()
            if (normalized.isEmpty()) return null
            return entries.firstOrNull { it.code == normalized }
        }
    }
}

/**
 * Menentukan bahasa default dari kode bahasa sistem perangkat.
 * Diawali `"en"` (mis. `"en"`, `"en-US"`, `"en_GB"`) -> [AppLanguage.EN], selain itu -> [AppLanguage.ID].
 */
fun resolveSystemDefaultLanguage(systemLanguageCode: String?): AppLanguage {
    val normalized = systemLanguageCode?.trim()?.lowercase(Locale.ROOT).orEmpty()
    return if (normalized.startsWith("en")) AppLanguage.EN else AppLanguage.ID
}

/**
 * Menentukan bahasa efektif aplikasi: pilihan manual tersimpan selalu menang atas bahasa sistem HP.
 */
fun resolveEffectiveLanguage(
    persistedCode: String?,
    systemLanguageCode: String?,
): AppLanguage {
    return AppLanguage.fromCodeOrNull(persistedCode)
        ?: resolveSystemDefaultLanguage(systemLanguageCode)
}

/**
 * Penyimpanan persisten preferensi bahasa aplikasi di [SharedPreferences].
 */
object LanguageStorage {
    const val PREFS_NAME = "olahragakuy_language_prefs"
    const val KEY_SELECTED_LANGUAGE = "selected_app_language"

    private fun preferences(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadPersistedLanguageOrNull(context: Context): AppLanguage? {
        val persisted = runCatching {
            preferences(context).getString(KEY_SELECTED_LANGUAGE, null)
        }.getOrNull()
        return AppLanguage.fromCodeOrNull(persisted)
    }

    fun saveLanguage(context: Context, language: AppLanguage) {
        runCatching {
            preferences(context).edit {
                putString(KEY_SELECTED_LANGUAGE, language.code)
            }
        }
    }

    fun clearManualSelection(context: Context) {
        runCatching {
            preferences(context).edit {
                remove(KEY_SELECTED_LANGUAGE)
            }
        }
    }

    fun resolveLanguage(
        context: Context,
        systemLanguageCode: String = Locale.getDefault().language,
    ): AppLanguage {
        val persistedCode = runCatching {
            preferences(context).getString(KEY_SELECTED_LANGUAGE, null)
        }.getOrNull()
        return resolveEffectiveLanguage(
            persistedCode = persistedCode,
            systemLanguageCode = systemLanguageCode,
        )
    }
}

/**
 * Pemegang state bahasa aktif yang reaktif untuk Jetpack Compose sekaligus aman dibaca secara
 * lazy dari `BroadcastReceiver` / `ForegroundService` tanpa membutuhkan `MainActivity`.
 */
object AppLanguageHolder {
    private var languageState by mutableStateOf(AppLanguage.ID)
    private val initLock = Any()
    private val languageChangeListeners =
        ConcurrentHashMap<String, (Context, AppLanguage) -> Unit>()

    @Volatile
    private var initialized: Boolean = false

    val currentLanguage: AppLanguage
        get() = languageState

    fun ensureInitialized(context: Context): AppLanguage {
        if (initialized) return languageState
        synchronized(initLock) {
            if (!initialized) {
                val resolved = LanguageStorage.resolveLanguage(context.applicationContext)
                if (languageState != resolved) {
                    languageState = resolved
                }
                initialized = true
            }
            return languageState
        }
    }

    fun resolve(context: Context): AppLanguage = ensureInitialized(context)

    fun setLanguage(context: Context, language: AppLanguage) {
        val appContext = context.applicationContext
        LanguageStorage.saveLanguage(appContext, language)
        synchronized(initLock) {
            languageState = language
            initialized = true
        }
        languageChangeListeners.values.forEach { listener ->
            runCatching { listener(appContext, language) }
        }
    }

    fun registerLanguageChangeListener(
        key: String,
        listener: (Context, AppLanguage) -> Unit,
    ) {
        val normalizedKey = key.trim()
        if (normalizedKey.isEmpty()) return
        languageChangeListeners[normalizedKey] = listener
    }

    internal fun resetForTesting(defaultLanguage: AppLanguage = AppLanguage.ID) {
        synchronized(initLock) {
            languageState = defaultLanguage
            initialized = false
            languageChangeListeners.clear()
        }
    }
}
