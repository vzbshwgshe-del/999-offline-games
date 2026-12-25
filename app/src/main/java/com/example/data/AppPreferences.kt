package com.example.data

import android.content.Context
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class FrameRateOption(val fps: Int?) {
    AUTO(null),
    FPS_30(30),
    FPS_60(60),
    FPS_90(90);

    companion object {
        fun fromStoredValue(value: String?): FrameRateOption =
            entries.firstOrNull { it.name == value } ?: AUTO
    }
}

enum class GraphicsQuality {
    LOW,
    BALANCED,
    HIGH;

    companion object {
        fun fromStoredValue(value: String?): GraphicsQuality =
            entries.firstOrNull { it.name == value } ?: BALANCED
    }
}

enum class AppLanguage(val languageTag: String?) {
    SYSTEM(null),
    ENGLISH("en"),
    HINDI("hi");

    companion object {
        fun fromStoredValue(value: String?): AppLanguage =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

@Immutable
data class SettingsState(
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val frameRate: FrameRateOption = FrameRateOption.AUTO,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.BALANCED,
    val language: AppLanguage = AppLanguage.SYSTEM
)

class AppPreferences(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(
        "offline_games_prefs",
        Context.MODE_PRIVATE
    )

    private val _settings = MutableStateFlow(
        SettingsState(
            soundEnabled = prefs.getBoolean(KEY_SOUND, true),
            hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
            frameRate = FrameRateOption.fromStoredValue(prefs.getString(KEY_FRAME_RATE, null)),
            graphicsQuality = GraphicsQuality.fromStoredValue(prefs.getString(KEY_GRAPHICS_QUALITY, null)),
            language = AppLanguage.fromStoredValue(prefs.getString(KEY_LANGUAGE, null))
        )
    )
    val settings: StateFlow<SettingsState> = _settings.asStateFlow()

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply()
        _settings.value = _settings.value.copy(soundEnabled = enabled)
    }

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTICS, enabled).apply()
        _settings.value = _settings.value.copy(hapticsEnabled = enabled)
    }

    fun setFrameRate(option: FrameRateOption) {
        prefs.edit().putString(KEY_FRAME_RATE, option.name).apply()
        _settings.value = _settings.value.copy(frameRate = option)
    }

    fun setGraphicsQuality(quality: GraphicsQuality) {
        prefs.edit().putString(KEY_GRAPHICS_QUALITY, quality.name).apply()
        _settings.value = _settings.value.copy(graphicsQuality = quality)
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.name).apply()
        _settings.value = _settings.value.copy(language = language)
    }

    companion object {
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_FRAME_RATE = "frame_rate"
        private const val KEY_GRAPHICS_QUALITY = "graphics_quality"
        private const val KEY_LANGUAGE = "language"

        fun languageFrom(context: Context): AppLanguage {
            val stored = context.applicationContext.getSharedPreferences(
                "offline_games_prefs",
                Context.MODE_PRIVATE
            ).getString(KEY_LANGUAGE, null)
            return AppLanguage.fromStoredValue(stored)
        }
    }
}
