package com.cgso.balaycadiznoneventsscheduler.ui.theme

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import kotlin.math.roundToInt

/**
 * User-selectable global UI density & element size.
 * SMALL is the compact default; MEDIUM and LARGE scale typography, icons,
 * calendar cells, sidebar tabs, and interactive hit targets proportionally.
 */
@Immutable
enum class UiScale(
    val label: String,
    val subtitle: String,
    val textMultiplier: Float,
    val dimenMultiplier: Float,
    val iconMultiplier: Float
) {
    SMALL(
        label = "Small",
        subtitle = "Default",
        textMultiplier = 1.0f,
        dimenMultiplier = 1.0f,
        iconMultiplier = 1.0f
    ),
    MEDIUM(
        label = "Medium",
        subtitle = "Tablet balanced",
        textMultiplier = 1.18f,
        dimenMultiplier = 1.16f,
        iconMultiplier = 1.18f
    ),
    LARGE(
        label = "Large",
        subtitle = "Extra spacious",
        textMultiplier = 1.36f,
        dimenMultiplier = 1.32f,
        iconMultiplier = 1.35f
    );

    fun dp(base: Dp, maxMultiplier: Float = dimenMultiplier): Dp {
        val factor = minOf(dimenMultiplier, maxMultiplier)
        return (base.value * factor).dp
    }

    fun iconDp(base: Dp, maxMultiplier: Float = iconMultiplier): Dp {
        val factor = minOf(iconMultiplier, maxMultiplier)
        return (base.value * factor).dp
    }

    fun sp(base: Float, maxMultiplier: Float = textMultiplier): TextUnit {
        val factor = minOf(textMultiplier, maxMultiplier)
        return (base * factor).sp
    }

    fun pad(baseDp: Int, maxMultiplier: Float = dimenMultiplier): Int {
        val factor = minOf(dimenMultiplier, maxMultiplier)
        return (baseDp * factor).roundToInt()
    }

    companion object {
        fun fromName(name: String?): UiScale =
            entries.firstOrNull { it.name == name } ?: SMALL
    }
}

object UiScalePreferences {
    private const val PREFS_NAME = "balay_cadiznon_prefs"
    private const val KEY_UI_SCALE = "ui_scale"

    fun load(context: Context): UiScale {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return UiScale.fromName(prefs.getString(KEY_UI_SCALE, null))
    }

    fun save(context: Context, scale: UiScale) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_UI_SCALE, scale.name)
        }
    }
}

@Immutable
data class UiScaleController(
    val scale: UiScale,
    val setScale: (UiScale) -> Unit
)

val LocalUiScale = staticCompositionLocalOf { UiScale.SMALL }

val LocalUiScaleController = staticCompositionLocalOf {
    UiScaleController(scale = UiScale.SMALL, setScale = {})
}
