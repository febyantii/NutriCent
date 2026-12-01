package com.nutricent.app.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

private object FontScaleStorageConfig {
    const val PREFS_NAME = "nutricent_font_scale_prefs"
    const val KEY_FONT_SCALE_MODE = "selected_font_scale_mode"
}

enum class FontScaleMode(
    val storageKey: String,
    val label: String,
    val description: String,
    val multiplier: Float
) {
    NORMAL(
        storageKey = "normal",
        label = "Normal",
        description = "Ukuran standar nyaman untuk penggunaan harian",
        multiplier = 1.0f
    ),
    LARGE(
        storageKey = "large",
        label = "Besar",
        description = "Lebih mudah dibaca tanpa mengubah tata letak terlalu jauh",
        multiplier = 1.15f
    ),
    ELDERLY(
        storageKey = "elderly",
        label = "Lansia",
        description = "Teks ekstra besar dan jelas khusus lansia",
        multiplier = 1.3f
    );

    companion object {
        fun fromStorageKey(rawKey: String?): FontScaleMode {
            return entries.firstOrNull { it.storageKey == rawKey } ?: NORMAL
        }
    }
}

object FontScalePreferences {
    var mode by mutableStateOf(FontScaleMode.NORMAL)
        private set

    @Volatile
    private var isInitialized = false

    fun initialize(context: Context) {
        if (isInitialized) return
        synchronized(this) {
            if (isInitialized) return
            val appContext = context.applicationContext
            val prefs = appContext.getSharedPreferences(
                FontScaleStorageConfig.PREFS_NAME,
                Context.MODE_PRIVATE
            )
            val savedKey = prefs.getString(
                FontScaleStorageConfig.KEY_FONT_SCALE_MODE,
                FontScaleMode.NORMAL.storageKey
            )
            mode = FontScaleMode.fromStorageKey(savedKey)
            isInitialized = true
        }
    }

    fun setMode(context: Context, newMode: FontScaleMode) {
        mode = newMode
        val appContext = context.applicationContext
        appContext.getSharedPreferences(
            FontScaleStorageConfig.PREFS_NAME,
            Context.MODE_PRIVATE
        ).edit()
            .putString(FontScaleStorageConfig.KEY_FONT_SCALE_MODE, newMode.storageKey)
            .apply()
        isInitialized = true
    }
}