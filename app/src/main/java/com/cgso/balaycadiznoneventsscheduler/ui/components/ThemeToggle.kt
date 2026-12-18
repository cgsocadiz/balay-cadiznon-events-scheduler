package com.cgso.balaycadiznoneventsscheduler.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import com.cgso.balaycadiznoneventsscheduler.ui.theme.ThemeMode

/**
 * Compact sun/moon button for headers. Tapping flips between Light and Dark instantly.
 * Uses a 44dp touch target so it's comfortable on every screen size.
 */
@Composable
fun ThemeToggleButton(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val controller = LocalThemeController.current
    val label = if (controller.isDark) "Switch to light mode" else "Switch to dark mode"

    Surface(
        onClick = { controller.toggle() },
        modifier = modifier
            .size(size)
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
                    modifier = Modifier.size(20.dp)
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

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, statusColors.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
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

@Composable
private fun ThemeSegment(
    mode: ThemeMode,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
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
            .heightIn(min = 44.dp)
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
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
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
