package com.cgso.balaycadiznoneventsscheduler.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cgso.balaycadiznoneventsscheduler.R
import com.cgso.balaycadiznoneventsscheduler.data.model.EventBooking
import com.cgso.balaycadiznoneventsscheduler.data.model.EventCategory
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.NotificationTone
import com.cgso.balaycadiznoneventsscheduler.ui.theme.BalayCadiznonEventsSchedulerTheme
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalStatusColors
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalUiScale
import com.cgso.balaycadiznoneventsscheduler.util.Formatters

@Composable
fun CgsoLogoBadge(
    size: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    innerPadding: Dp = 6.dp
) {
    val uiScale = LocalUiScale.current
    Surface(
        modifier = modifier.size(uiScale.dp(size)),
        shape = RoundedCornerShape(uiScale.dp(cornerRadius)),
        color = Color.White,
        border = BorderStroke(1.dp, LocalStatusColors.current.cardBorder)
    ) {
        Image(
            painter = painterResource(id = R.drawable.cgso_logo),
            contentDescription = "CGSO Cadiz City Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(uiScale.dp(innerPadding))
        )
    }
}

@Composable
fun SaaSCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: Int = 16,
    content: @Composable ColumnScope.() -> Unit
) {
    val uiScale = LocalUiScale.current
    val border = BorderStroke(1.dp, LocalStatusColors.current.cardBorder)
    val shape = RoundedCornerShape(14.dp)
    val resolvedPadding = uiScale.pad(contentPadding).dp

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = MaterialTheme.colorScheme.surface,
            border = border
        ) {
            Column(
                modifier = Modifier.padding(resolvedPadding),
                content = content
            )
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = MaterialTheme.colorScheme.surface,
            border = border
        ) {
            Column(
                modifier = Modifier.padding(resolvedPadding),
                content = content
            )
        }
    }
}

@Composable
fun SummaryMetricCard(
    label: String,
    value: String,
    subtitle: String? = null,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    val uiScale = LocalUiScale.current
    SaaSCard(modifier = modifier, contentPadding = 14) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = LocalStatusColors.current.mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(uiScale.dp(6.dp)))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(uiScale.dp(2.dp)))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = LocalStatusColors.current.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EventSummaryCard(
    event: EventBooking,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDate: Boolean = true,
    compactHorizontal: Boolean = false
) {
    val uiScale = LocalUiScale.current
    val statusColors = LocalStatusColors.current
    val muted = statusColors.mutedText
    val timeText = if (showDate) {
        Formatters.formatEventDateAndTime(event.startTime, event.endTime)
    } else {
        Formatters.formatEventTimeRange(event.startTime, event.endTime)
    }

    if (compactHorizontal) {
        val accentColor = when {
            event.status == com.cgso.balaycadiznoneventsscheduler.data.model.EventStatus.CANCELLED -> statusColors.cancelled.content
            event.category == EventCategory.GOVERNMENT -> statusColors.government.content
            else -> statusColors.privateEvent.content
        }
        SaaSCard(
            modifier = modifier,
            onClick = onClick,
            contentPadding = 12
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(uiScale.dp(12.dp))
            ) {
                Box(
                    modifier = Modifier
                        .width(uiScale.dp(4.dp))
                        .height(uiScale.dp(42.dp))
                        .clip(RoundedCornerShape(999.dp))
                        .background(accentColor)
                )

                Column(
                    modifier = Modifier.weight(1.35f),
                    verticalArrangement = Arrangement.spacedBy(uiScale.dp(4.dp))
                ) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = AppIcons.Clock,
                            contentDescription = null,
                            tint = muted,
                            modifier = Modifier.size(uiScale.iconDp(13.dp))
                        )
                        Spacer(modifier = Modifier.width(uiScale.dp(5.dp)))
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        if (event.organizer.isNotBlank()) {
                            Text(
                                text = " • ${event.organizer}",
                                style = MaterialTheme.typography.bodySmall,
                                color = muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(uiScale.dp(6.dp), Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(uiScale.dp(6.dp))
                ) {
                    EventStatusBadge(status = event.status)
                    EventCategoryBadge(category = event.category)
                    PaymentStatusBadge(paymentStatus = event.paymentStatus)
                    if (event.category == EventCategory.PRIVATE || event.amountDue > 0.0) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "${Formatters.formatPeso(event.amountPaid)} / ${Formatters.formatPeso(event.amountDue)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(
                                    horizontal = uiScale.dp(8.dp),
                                    vertical = uiScale.dp(3.dp)
                                )
                            )
                        }
                    }
                    if (!event.orNumber.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "OR# ${event.orNumber}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(
                                    horizontal = uiScale.dp(8.dp),
                                    vertical = uiScale.dp(3.dp)
                                )
                            )
                        }
                    }
                }
            }
        }
        return
    }

    SaaSCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = 14
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(uiScale.dp(2.dp)))
                Text(
                    text = event.organizer,
                    style = MaterialTheme.typography.bodySmall,
                    color = muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(uiScale.dp(8.dp)))
            EventStatusBadge(status = event.status)
        }

        Spacer(modifier = Modifier.height(uiScale.dp(10.dp)))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = AppIcons.Clock,
                contentDescription = null,
                tint = muted,
                modifier = Modifier.size(uiScale.iconDp(15.dp))
            )
            Spacer(modifier = Modifier.width(uiScale.dp(6.dp)))
            Text(
                text = timeText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(uiScale.dp(10.dp)))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(6.dp)),
            verticalArrangement = Arrangement.spacedBy(uiScale.dp(6.dp))
        ) {
            EventCategoryBadge(category = event.category)
            PaymentStatusBadge(paymentStatus = event.paymentStatus)
            if (event.category == EventCategory.PRIVATE || event.amountDue > 0.0) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${Formatters.formatPeso(event.amountPaid)} / ${Formatters.formatPeso(event.amountDue)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(
                            horizontal = uiScale.dp(9.dp),
                            vertical = uiScale.dp(3.dp)
                        )
                    )
                }
            }
            if (!event.orNumber.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "OR# ${event.orNumber}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(
                            horizontal = uiScale.dp(9.dp),
                            vertical = uiScale.dp(3.dp)
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val uiScale = LocalUiScale.current
    SaaSCard(modifier = modifier, contentPadding = 24) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(uiScale.dp(6.dp)))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = LocalStatusColors.current.mutedText
            )
            if (!actionLabel.isNullOrBlank() && onAction != null) {
                Spacer(modifier = Modifier.height(uiScale.dp(14.dp)))
                OutlinedButton(
                    onClick = onAction,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = uiScale.dp(40.dp))
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun ConfirmModalDialog(
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String = "Cancel",
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val uiScale = LocalUiScale.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(16.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = LocalStatusColors.current.mutedText
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.heightIn(min = uiScale.dp(40.dp)),
                colors = if (isDestructive) {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                } else {
                    ButtonDefaults.buttonColors()
                }
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = uiScale.dp(40.dp))
            ) {
                Text(dismissLabel)
            }
        }
    )
}

class AppSnackbarVisuals(
    override val message: String,
    val tone: NotificationTone = NotificationTone.INFO,
    override val actionLabel: String? = null,
    override val withDismissAction: Boolean = true,
    override val duration: SnackbarDuration = SnackbarDuration.Short
) : SnackbarVisuals

@Composable
fun AppFloatingSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier
    ) { snackbarData ->
        AppFloatingToast(snackbarData = snackbarData)
    }
}

@Composable
private fun AppFloatingToastCard(
    message: String,
    tone: NotificationTone,
    actionLabel: String? = null,
    withDismissAction: Boolean = true,
    onAction: () -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    val uiScale = LocalUiScale.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val containerColor = when (tone) {
        NotificationTone.SUCCESS -> if (isDark) Color(0xFF064E3B) else Color(0xFF065F46)
        NotificationTone.ERROR -> if (isDark) Color(0xFF7F1D1D) else Color(0xFF991B1B)
        NotificationTone.INFO -> if (isDark) Color(0xFF1E293B) else Color(0xFF0F172A)
    }
    val borderColor = when (tone) {
        NotificationTone.SUCCESS -> if (isDark) Color(0xFF34D399) else Color(0xFF10B981)
        NotificationTone.ERROR -> Color(0xFFF87171)
        NotificationTone.INFO -> if (isDark) Color(0xFF60A5FA) else Color(0xFF3B82F6)
    }
    val badgeColor = when (tone) {
        NotificationTone.SUCCESS -> Color(0xFF059669)
        NotificationTone.ERROR -> Color(0xFFDC2626)
        NotificationTone.INFO -> Color(0xFF2563EB)
    }
    val icon = when (tone) {
        NotificationTone.SUCCESS -> AppIcons.Check
        NotificationTone.ERROR -> AppIcons.Warning
        NotificationTone.INFO -> AppIcons.Calendar
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = uiScale.dp(540.dp))
                .fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = containerColor,
            border = BorderStroke(1.5.dp, borderColor),
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = uiScale.dp(14.dp),
                    vertical = uiScale.dp(12.dp)
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(uiScale.dp(12.dp))
            ) {
                Box(
                    modifier = Modifier
                        .size(uiScale.dp(30.dp))
                        .clip(CircleShape)
                        .background(badgeColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(uiScale.iconDp(16.dp))
                    )
                }

                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )

                if (!actionLabel.isNullOrBlank()) {
                    TextButton(onClick = onAction) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }

                if (withDismissAction) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(uiScale.dp(28.dp))
                    ) {
                        Icon(
                            imageVector = AppIcons.Close,
                            contentDescription = "Dismiss notification",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(uiScale.iconDp(16.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppFloatingToast(
    snackbarData: SnackbarData
) {
    val visuals = snackbarData.visuals
    val tone = (visuals as? AppSnackbarVisuals)?.tone ?: NotificationTone.INFO
    AppFloatingToastCard(
        message = visuals.message,
        tone = tone,
        actionLabel = visuals.actionLabel,
        withDismissAction = visuals.withDismissAction,
        onAction = { snackbarData.performAction() },
        onDismiss = { snackbarData.dismiss() }
    )
}

@Preview(name = "Toasts Light", showBackground = true)
@Preview(name = "Toasts Dark", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun AppFloatingToastPreview() {
    BalayCadiznonEventsSchedulerTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(vertical = 8.dp)
        ) {
            AppFloatingToastCard(
                message = "Event scheduled successfully.",
                tone = NotificationTone.SUCCESS
            )
            AppFloatingToastCard(
                message = "Permission denied saving booking.",
                tone = NotificationTone.ERROR
            )
            AppFloatingToastCard(
                message = "Calendar synced with CGSO office.",
                tone = NotificationTone.INFO
            )
        }
    }
}
