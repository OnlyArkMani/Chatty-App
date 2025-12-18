package com.securechat.chatty.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate

class ThemeManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
        private const val MODE_LIGHT = 0
        private const val MODE_DARK = 1
    }

    fun getThemeMode(): Int {
        return when (prefs.getInt(KEY_THEME_MODE, MODE_LIGHT)) {
            MODE_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_NO
        }
    }

    fun toggleTheme() {
        val currentMode = prefs.getInt(KEY_THEME_MODE, MODE_LIGHT)
        val newMode = if (currentMode == MODE_LIGHT) MODE_DARK else MODE_LIGHT
        prefs.edit().putInt(KEY_THEME_MODE, newMode).apply()
    }

    fun isDarkMode(): Boolean {
        return prefs.getInt(KEY_THEME_MODE, MODE_LIGHT) == MODE_DARK
    }
}



