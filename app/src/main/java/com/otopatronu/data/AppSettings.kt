package com.otopatronu.data

import android.content.Context

data class AppSettings(
    val soundEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
    val tipsEnabled: Boolean = true
)

interface SettingsStorage {
    fun load(): AppSettings
    fun save(settings: AppSettings)
}

class SharedPrefsSettingsStorage(context: Context) : SettingsStorage {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): AppSettings = AppSettings(
        soundEnabled = prefs.getBoolean(KEY_SOUND, true),
        hapticEnabled = prefs.getBoolean(KEY_HAPTIC, true),
        tipsEnabled = prefs.getBoolean(KEY_TIPS, true)
    )

    override fun save(settings: AppSettings) {
        prefs.edit()
            .putBoolean(KEY_SOUND, settings.soundEnabled)
            .putBoolean(KEY_HAPTIC, settings.hapticEnabled)
            .putBoolean(KEY_TIPS, settings.tipsEnabled)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "oto_patronu_settings"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_HAPTIC = "haptic_enabled"
        private const val KEY_TIPS = "tips_enabled"
    }
}
