package com.cgso.balaycadiznoneventsscheduler.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalStatusColors
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalThemeController
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalUiScale
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalUiScaleController
import com.cgso.balaycadiznoneventsscheduler.ui.theme.ThemeMode
import com.cgso.balaycadiznoneventsscheduler.ui.theme.UiScale

/**
 * Compact sun/moon button for headers. Tapping flips between Light and Dark instantly.
 * Automatically scales its touch target and icon with [LocalUiScale].
 */
@Composable
fun ThemeToggleButton(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val controller = LocalThemeController.current
    val uiScale = LocalUiScale.current
    val label = if (controller.isDark) "Switch to light mode" else "Switch to dark mode"

    Surface(
        onClick = { controller.toggle() },
        modifier = modifier
            .size(uiScale.dp(size))
            .semantics { contentDescription = label },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, LocalStatusColors.current.cardBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Crossfade(
                targetState = controller.isDark,
                animationSpec = tween(180, easing = FastOutSlowInEasing),
                label = "themeIcon"
            ) { dark ->
                Icon(
                    imageVector = if (dark) AppIcons.Sun else AppIcons.Moon,
                    contentDescription = null,
                    modifier = Modifier.size(uiScale.iconDp(20.dp))
                )
            }
        }
    }
}

/**
 * Three-way System / Light / Dark segmented selector for the Settings screen.
 * Segments share width equally so it stays tidy on phones, foldables, and tablets.
 */
@Composable
fun ThemeModeSelector(modifier: Modifier = Modifier) {
    val controller = LocalThemeController.current
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, statusColors.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(uiScale.dp(4.dp)),
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(4.dp))
        ) {
            ThemeMode.entries.forEach { mode ->
                ThemeSegment(
                    mode = mode,
                    icon = when (mode) {
                        ThemeMode.SYSTEM -> AppIcons.Phone
                        ThemeMode.LIGHT -> AppIcons.Sun
                        ThemeMode.DARK -> AppIcons.Moon
                    },
                    selected = controller.mode == mode,
                    onClick = { controller.setMode(mode) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Three-way Small / Medium / Large display size selector for the entire app UI.
 */
@Composable
fun UiScaleSelector(modifier: Modifier = Modifier) {
    val controller = LocalUiScaleController.current
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, statusColors.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(uiScale.dp(4.dp)),
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(4.dp))
        ) {
            UiScale.entries.forEach { option ->
                UiScaleSegment(
                    option = option,
                    selected = controller.scale == option,
                    onClick = { controller.setScale(option) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ThemeSegment(
    mode: ThemeMode,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiScale = LocalUiScale.current
    val containerColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "themeSegmentBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "themeSegmentFg"
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = uiScale.dp(44.dp))
            .semantics {
                role = Role.RadioButton
                this.selected = selected
            },
        shape = RoundedCornerShape(9.dp),
        color = containerColor,
        contentColor = contentColor,
        border = if (selected) BorderStroke(1.dp, LocalStatusColors.current.cardBorder) else null
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = uiScale.dp(8.dp),
                vertical = uiScale.dp(10.dp)
            ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(uiScale.iconDp(16.dp))
            )
            Spacer(modifier = Modifier.width(uiScale.dp(6.dp)))
            Text(
                text = mode.label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun UiScaleSegment(
    option: UiScale,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiScale = LocalUiScale.current
    val containerColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "scaleSegmentBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "scaleSegmentFg"
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = uiScale.dp(50.dp))
            .semantics {
                role = Role.RadioButton
                this.selected = selected
            },
        shape = RoundedCornerShape(9.dp),
        color = containerColor,
        contentColor = contentColor,
        border = if (selected) BorderStroke(1.dp, LocalStatusColors.current.cardBorder) else null
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = uiScale.dp(8.dp),
                vertical = uiScale.dp(8.dp)
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = option.label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = option.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                } else {
                    LocalStatusColors.current.mutedText
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
