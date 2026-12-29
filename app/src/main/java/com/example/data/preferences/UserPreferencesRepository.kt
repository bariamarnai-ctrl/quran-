package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "al_quran_preferences"
)

enum class AppThemeStyle(val label: String, val subtitle: String) {
    PREMIUM_ISLAMIC("Premium Islamic", "Deep emerald, burnished gold & geometric artistry"),
    SIMPLE_CLEAN("Simple & Clean", "Pure crisp white, soft neutrals & distraction-free reading")
}

enum class AppearanceMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class ArabicFontOption(val label: String, val sampleText: String) {
    AMIRI("Amiri Calligraphic", "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ"),
    NOTO_NASKH("Noto Naskh Arabic", "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ")
}

data class UserPreferences(
    val themeStyle: AppThemeStyle = AppThemeStyle.PREMIUM_ISLAMIC,
    val appearanceMode: AppearanceMode = AppearanceMode.SYSTEM,
    val arabicFont: ArabicFontOption = ArabicFontOption.AMIRI,
    val arabicFontSizeSp: Float = 28f,
    val translationFontSizeSp: Float = 15f,
    val primaryLanguageCode: String = "bn",
    val secondaryLanguageCode: String = "en",
    val showDualTranslation: Boolean = true,
    val showArabicText: Boolean = true,
    val showPrimaryTranslation: Boolean = true,
    val dailyAyahGoal: Int = 20,
    val tasbihHapticsEnabled: Boolean = true,
    val preferredQariId: String = "alafasy",
    val playbackSpeed: Float = 1.0f,
    val repeatMode: String = "NONE", // "NONE", "VERSE", "SURAH"
    val remindersEnabled: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_STYLE = stringPreferencesKey("theme_style")
        val APPEARANCE_MODE = stringPreferencesKey("appearance_mode")
        val ARABIC_FONT = stringPreferencesKey("arabic_font")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val TRANSLATION_FONT_SIZE = floatPreferencesKey("translation_font_size")
        val PRIMARY_LANG = stringPreferencesKey("primary_lang")
        val SECONDARY_LANG = stringPreferencesKey("secondary_lang")
        val SHOW_DUAL_TRANS = booleanPreferencesKey("show_dual_translation")
        val SHOW_ARABIC = booleanPreferencesKey("show_arabic")
        val SHOW_PRIMARY_TRANS = booleanPreferencesKey("show_primary_trans")
        val DAILY_GOAL = intPreferencesKey("daily_ayah_goal")
        val TASBIH_HAPTICS = booleanPreferencesKey("tasbih_haptics")
        val PREFERRED_QARI = stringPreferencesKey("preferred_qari")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val REPEAT_MODE = stringPreferencesKey("repeat_mode")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
    }

    val preferencesFlow: Flow<UserPreferences> = context.userPreferencesDataStore.data.map { prefs ->
        UserPreferences(
            themeStyle = prefs[Keys.THEME_STYLE]
                ?.let { runCatching { AppThemeStyle.valueOf(it) }.getOrNull() }
                ?: AppThemeStyle.PREMIUM_ISLAMIC,
            appearanceMode = prefs[Keys.APPEARANCE_MODE]
                ?.let { runCatching { AppearanceMode.valueOf(it) }.getOrNull() }
                ?: AppearanceMode.SYSTEM,
            arabicFont = prefs[Keys.ARABIC_FONT]
                ?.let { runCatching { ArabicFontOption.valueOf(it) }.getOrNull() }
                ?: ArabicFontOption.AMIRI,
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 28f,
            translationFontSizeSp = prefs[Keys.TRANSLATION_FONT_SIZE] ?: 15f,
            primaryLanguageCode = prefs[Keys.PRIMARY_LANG] ?: "bn",
            secondaryLanguageCode = prefs[Keys.SECONDARY_LANG] ?: "en",
            showDualTranslation = prefs[Keys.SHOW_DUAL_TRANS] ?: true,
            showArabicText = prefs[Keys.SHOW_ARABIC] ?: true,
            showPrimaryTranslation = prefs[Keys.SHOW_PRIMARY_TRANS] ?: true,
            dailyAyahGoal = prefs[Keys.DAILY_GOAL] ?: 20,
            tasbihHapticsEnabled = prefs[Keys.TASBIH_HAPTICS] ?: true,
            preferredQariId = prefs[Keys.PREFERRED_QARI] ?: "alafasy",
            playbackSpeed = prefs[Keys.PLAYBACK_SPEED] ?: 1.0f,
            repeatMode = prefs[Keys.REPEAT_MODE] ?: "NONE",
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: false
        )
    }

    suspend fun setThemeStyle(style: AppThemeStyle) {
        context.userPreferencesDataStore.edit { it[Keys.THEME_STYLE] = style.name }
    }

    suspend fun setAppearanceMode(mode: AppearanceMode) {
        context.userPreferencesDataStore.edit { it[Keys.APPEARANCE_MODE] = mode.name }
    }

    suspend fun setArabicFont(font: ArabicFontOption) {
        context.userPreferencesDataStore.edit { it[Keys.ARABIC_FONT] = font.name }
    }

    suspend fun setArabicFontSize(sizeSp: Float) {
        context.userPreferencesDataStore.edit {
            it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(18f, 44f)
        }
    }

    suspend fun setTranslationFontSize(sizeSp: Float) {
        context.userPreferencesDataStore.edit {
            it[Keys.TRANSLATION_FONT_SIZE] = sizeSp.coerceIn(12f, 24f)
        }
    }

    suspend fun setPrimaryLanguage(code: String) {
        context.userPreferencesDataStore.edit { it[Keys.PRIMARY_LANG] = code }
    }

    suspend fun setSecondaryLanguage(code: String) {
        context.userPreferencesDataStore.edit { it[Keys.SECONDARY_LANG] = code }
    }

    suspend fun setShowDualTranslation(show: Boolean) {
        context.userPreferencesDataStore.edit { it[Keys.SHOW_DUAL_TRANS] = show }
    }

    suspend fun setDailyAyahGoal(goal: Int) {
        context.userPreferencesDataStore.edit { it[Keys.DAILY_GOAL] = goal.coerceIn(5, 200) }
    }

    suspend fun setTasbihHaptics(enabled: Boolean) {
        context.userPreferencesDataStore.edit { it[Keys.TASBIH_HAPTICS] = enabled }
    }

    suspend fun setPreferredQari(qariId: String) {
        context.userPreferencesDataStore.edit { it[Keys.PREFERRED_QARI] = qariId }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        context.userPreferencesDataStore.edit { it[Keys.PLAYBACK_SPEED] = speed }
    }

    suspend fun setRepeatMode(mode: String) {
        context.userPreferencesDataStore.edit { it[Keys.REPEAT_MODE] = mode }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.userPreferencesDataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled }
    }
}
