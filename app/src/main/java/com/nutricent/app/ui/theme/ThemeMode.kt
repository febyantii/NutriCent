package com.nutricent.app.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class ThemeMode {
    LIGHT,
    DARK
}

object ThemePreferences {

    private const val PREF_FILE = "nutricent_theme_preferences"
    private const val KEY_THEME_MODE = "theme_mode"

    private var initialized = false

    // Default tetap Light agar pengguna baru mendapatkan tampilan NutriCent yang sudah ada.
    var mode by mutableStateOf(ThemeMode.LIGHT)
        private set

    fun initialize(context: Context) {
        if (initialized) return

        val saved = context.applicationContext
            .getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
            .getString(KEY_THEME_MODE, ThemeMode.LIGHT.name)

        mode = when (saved) {
            ThemeMode.DARK.name -> ThemeMode.DARK
            else -> ThemeMode.LIGHT
        }

        initialized = true
    }

    fun setMode(context: Context, newMode: ThemeMode) {
        initialize(context)
        mode = newMode

        context.applicationContext
            .getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_MODE, newMode.name)
            .apply()
    }
}
