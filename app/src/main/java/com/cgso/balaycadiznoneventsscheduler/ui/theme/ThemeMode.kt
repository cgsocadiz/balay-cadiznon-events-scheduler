package com.cgso.balaycadiznoneventsscheduler.ui.theme

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.core.content.edit

/** User-selectable appearance. SYSTEM follows the phone's Light/Dark setting. */
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromName(name: String?): ThemeMode =
            entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}

/** Lightweight SharedPreferences store so the choice survives app restarts and in-app updates. */
object ThemePreferences {
    private const val PREFS_NAME = "balay_cadiznon_prefs"
    private const val KEY_THEME_MODE = "theme_mode"

    fun load(context: Context): ThemeMode {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return ThemeMode.fromName(prefs.getString(KEY_THEME_MODE, null))
    }

    fun save(context: Context, mode: ThemeMode) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_THEME_MODE, mode.name)
        }
    }
}

/** Exposes the current theme state and a setter to any composable in the tree. */
data class ThemeController(
    val mode: ThemeMode,
    val isDark: Boolean,
    val setMode: (ThemeMode) -> Unit
) {
    /** Quick toggle: flips between explicit Light and Dark based on what's currently shown. */
    fun toggle() = setMode(if (isDark) ThemeMode.LIGHT else ThemeMode.DARK)
}

val LocalThemeController = staticCompositionLocalOf {
    ThemeController(mode = ThemeMode.SYSTEM, isDark = false, setMode = {})
}
