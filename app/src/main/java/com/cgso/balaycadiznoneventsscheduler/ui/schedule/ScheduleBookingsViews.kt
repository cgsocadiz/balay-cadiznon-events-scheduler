package com.cgso.balaycadiznoneventsscheduler.ui.schedule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cgso.balaycadiznoneventsscheduler.data.model.EventBooking
import com.cgso.balaycadiznoneventsscheduler.data.model.EventCategory
import com.cgso.balaycadiznoneventsscheduler.data.model.EventStatus
import com.cgso.balaycadiznoneventsscheduler.ui.components.AppIcons
import com.cgso.balaycadiznoneventsscheduler.ui.components.EventCategoryBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.EventStatusBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.PaymentStatusBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.SaaSCard
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalStatusColors
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalUiScale
import com.cgso.balaycadiznoneventsscheduler.util.Formatters
import java.time.LocalDate
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class BookingsViewMode(val label: String) {
    CARDS("Cards"),
    TIMELINE("Timeline"),
    PIE("Pie")
}

private val LightSlicePalette = listOf(
    Color(0xFF1D4ED8), // Royal Blue
    Color(0xFF0F766E), // Teal
    Color(0xFF7C3AED), // Violet
    Color(0xFFD97706), // Amber
    Color(0xFFDB2777), // Rose
    Color(0xFF0284C7), // Sky
    Color(0xFF059669), // Emerald
    Color(0xFF4F46E5)  // Indigo
)

private val DarkSlicePalette = listOf(
    Color(0xFF60A5FA), // Sky Blue
    Color(0xFF2DD4BF), // Teal
    Color(0xFFA78BFA), // Lavender
    Color(0xFFFBBF24), // Amber
    Color(0xFFF472B6), // Pink
    Color(0xFF38BDF8), // Cyan
    Color(0xFF34D399), // Mint
    Color(0xFF818CF8)  // Indigo
)

private fun sliceColorForIndex(index: Int, isDark: Boolean): Color {
    val palette = if (isDark) DarkSlicePalette else LightSlicePalette
    return palette[index % palette.size]
}

@Composable
fun BookingsViewModeToggle(
    selectedMode: BookingsViewMode,
    onSelectMode: (BookingsViewMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, statusColors.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(uiScale.dp(3.dp)),
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(2.dp)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookingsViewMode.entries.forEach { mode ->
                val isSelected = mode == selectedMode
                val icon = when (mode) {
                    BookingsViewMode.CARDS -> AppIcons.ViewCards
                    BookingsViewMode.TIMELINE -> AppIcons.Timeline
                    BookingsViewMode.PIE -> AppIcons.PieChart
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                    border = if (isSelected) BorderStroke(1.dp, statusColors.cardBorder) else null,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelectMode(mode) }
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = uiScale.dp(9.dp),
                            vertical = uiScale.dp(5.dp)
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(uiScale.dp(5.dp))
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = mode.label,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else statusColors.mutedText,
                            modifier = Modifier.size(uiScale.iconDp(14.dp))
                        )
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else statusColors.mutedText
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScheduleTimelineView(
    events: List<EventBooking>,
    selectedDate: LocalDate?,
    onEventClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColors = LocalStatusColors.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    if (selectedDate != null) {
        val projection = remember(events, selectedDate) {
            ScheduleProjection.projectDay(events, selectedDate)
        }
        val overlapCount = projection.activeEvents.count { it.overlapsPrevious }

        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Day projection header strip
            SaaSCard(contentPadding = 12) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Day Sequence • ${Formatters.formatFullDate(selectedDate)}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val freeMinutes = (1440 - projection.totalBookedMinutes).coerceAtLeast(0)
                        Text(
                            text = "${projection.activeEvents.size} active • ${ScheduleProjection.formatDuration(projection.totalBookedMinutes)} booked • ${ScheduleProjection.formatDuration(freeMinutes)} open",
                            style = MaterialTheme.typography.bodySmall,
                            color = statusColors.mutedText
                        )
                    }
                    if (overlapCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = statusColors.tentative.container,
                            border = BorderStroke(1.dp, statusColors.tentative.border)
                        ) {
                            Text(
                                text = "$overlapCount overlap${if (overlapCount > 1) "s" else ""}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = statusColors.tentative.content,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            projection.activeEvents.forEachIndexed { idx, item ->
                val sliceColor = sliceColorForIndex(idx, isDark)
                if (idx > 0 && item.gapFromPreviousMinutes != null) {
                    TimelineConnectorStrip(
                        gapMinutes = item.gapFromPreviousMinutes,
                        gapStartMinute = item.gapStartMinute,
                        gapEndMinute = item.gapEndMinute
                    )
                }

                TimelineEventRow(
                    sequenceNumber = item.sequenceNumber,
                    startLabel = ScheduleProjection.formatMinuteOfDay(item.startMinute),
                    endLabel = ScheduleProjection.formatMinuteOfDay(item.endMinute),
                    durationLabel = ScheduleProjection.formatDuration(item.durationMinutes),
                    event = item.event,
                    accentColor = sliceColor,
                    hasNext = idx < projection.activeEvents.lastIndex,
                    onClick = { onEventClick(item.event.id) }
                )
            }

            if (projection.cancelledEvents.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Cancelled (${projection.cancelledEvents.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = statusColors.mutedText
                )
                projection.cancelledEvents.forEach { cancelled ->
                    TimelineEventRow(
                        sequenceNumber = null,
                        startLabel = Formatters.formatTime(cancelled.startLocalDateTime().toLocalTime()),
                        endLabel = Formatters.formatTime(cancelled.endLocalDateTime().toLocalTime()),
                        durationLabel = "Cancelled",
                        event = cancelled,
                        accentColor = statusColors.cancelled.content,
                        hasNext = false,
                        onClick = { onEventClick(cancelled.id) }
                    )
                }
            }
        }
    } else {
        // Grouped chronological timeline across dates
        val grouped = remember(events) {
            events.sortedBy { it.startTime.seconds }
                .groupBy { it.startLocalDate() }
        }
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            grouped.forEach { (date, dayEvents) ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = Formatters.formatFullDate(date),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${dayEvents.size} event${if (dayEvents.size == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                dayEvents.forEachIndexed { idx, event ->
                    val accent = if (event.status == EventStatus.CANCELLED) {
                        statusColors.cancelled.content
                    } else {
                        sliceColorForIndex(idx, isDark)
                    }
                    val startDt = event.startLocalDateTime()
                    val endDt = event.endLocalDateTime()
                    val mins = java.time.Duration.between(startDt, endDt).toMinutes().toInt().coerceAtLeast(1)
                    TimelineEventRow(
                        sequenceNumber = if (event.status == EventStatus.CANCELLED) null else idx + 1,
                        startLabel = Formatters.formatTime(startDt.toLocalTime()),
                        endLabel = Formatters.formatTime(endDt.toLocalTime()),
                        durationLabel = if (event.status == EventStatus.CANCELLED) "Cancelled" else ScheduleProjection.formatDuration(mins),
                        event = event,
                        accentColor = accent,
                        hasNext = idx < dayEvents.lastIndex,
                        onClick = { onEventClick(event.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineConnectorStrip(
    gapMinutes: Int,
    gapStartMinute: Int?,
    gapEndMinute: Int?
) {
    val statusColors = LocalStatusColors.current
    val isOverlap = gapMinutes < 0
    val rangeText = if (gapStartMinute != null && gapEndMinute != null) {
        " (${ScheduleProjection.formatMinuteOfDay(gapStartMinute)} – ${ScheduleProjection.formatMinuteOfDay(gapEndMinute)})"
    } else {
        ""
    }
    val text = when {
        isOverlap -> "Overlaps previous by ${ScheduleProjection.formatDuration(-gapMinutes)}$rangeText"
        gapMinutes == 0 -> "Back-to-back • 0m gap"
        else -> "Free window: ${ScheduleProjection.formatDuration(gapMinutes)}$rangeText"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 78.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(20.dp)
                .background(
                    if (isOverlap) statusColors.tentative.content else statusColors.cardBorder
                )
        )
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = if (isOverlap) {
                statusColors.tentative.container
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            },
            border = BorderStroke(
                1.dp,
                if (isOverlap) statusColors.tentative.border else statusColors.cardBorder
            )
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isOverlap) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (isOverlap) statusColors.tentative.content else statusColors.mutedText,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TimelineEventRow(
    sequenceNumber: Int?,
    startLabel: String,
    endLabel: String,
    durationLabel: String,
    event: EventBooking,
    accentColor: Color,
    hasNext: Boolean,
    onClick: () -> Unit
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.Top
    ) {
        // Left Time Column
        Column(
            modifier = Modifier
                .width(uiScale.dp(72.dp))
                .padding(top = uiScale.dp(6.dp), end = uiScale.dp(6.dp)),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = startLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = endLabel,
                style = MaterialTheme.typography.labelSmall,
                color = statusColors.mutedText,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(3.dp))
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = accentColor.copy(alpha = 0.14f)
            ) {
                Text(
                    text = durationLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = accentColor,
                    modifier = Modifier.padding(
                        horizontal = uiScale.dp(5.dp),
                        vertical = uiScale.dp(1.dp)
                    ),
                    maxLines = 1
                )
            }
        }

        // Timeline Spine & Node
        Column(
            modifier = Modifier
                .width(uiScale.dp(24.dp))
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(uiScale.dp(6.dp)))
            Box(
                modifier = Modifier
                    .size(uiScale.dp(22.dp))
                    .clip(CircleShape)
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = sequenceNumber?.toString() ?: "×",
                    fontSize = uiScale.sp(11f),
                    fontWeight = FontWeight.Bold,
                    color = if (accentColor.luminance() > 0.55f) Color(0xFF0F172A) else Color.White
                )
            }
            if (hasNext) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .padding(top = 4.dp)
                        .background(statusColors.cardBorder)
                )
            }
        }

        Spacer(modifier = Modifier.width(uiScale.dp(8.dp)))

        // Event Details Card
        SaaSCard(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 2.dp),
            onClick = onClick,
            contentPadding = 12
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (event.organizer.isNotBlank()) {
                        Text(
                            text = event.organizer,
                            style = MaterialTheme.typography.bodySmall,
                            color = statusColors.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                EventStatusBadge(status = event.status)
            }
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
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
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SchedulePieView(
    events: List<EventBooking>,
    selectedDate: LocalDate?,
    onEventClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColors = LocalStatusColors.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    if (selectedDate != null) {
        val projection = remember(events, selectedDate) {
            ScheduleProjection.projectDay(events, selectedDate)
        }
        val active = projection.activeEvents

        SaaSCard(modifier = modifier, contentPadding = 14) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "24-Hour Sequence Dial",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${Formatters.formatFullDate(selectedDate)} • Clockwise from 12:00 MN",
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColors.mutedText
                    )
                }
                val bookedPct = ((projection.totalBookedMinutes / 1440.0) * 100.0).roundToInt()
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "$bookedPct% of day",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val sideBySide = maxWidth >= 500.dp
                if (sideBySide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DayClockPieChart(
                            projectedEvents = active,
                            totalBookedMinutes = projection.totalBookedMinutes,
                            dateLabel = Formatters.formatShortDate(selectedDate),
                            isDark = isDark
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PieSequenceList(
                                projectedEvents = active,
                                isDark = isDark,
                                onEventClick = onEventClick
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        DayClockPieChart(
                            projectedEvents = active,
                            totalBookedMinutes = projection.totalBookedMinutes,
                            dateLabel = Formatters.formatShortDate(selectedDate),
                            isDark = isDark
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PieSequenceList(
                                projectedEvents = active,
                                isDark = isDark,
                                onEventClick = onEventClick
                            )
                        }
                    }
                }
            }
        }
    } else {
        // Overview Pie when no date is selected (Category & Status shares + ordered list)
        val sorted = remember(events) { events.sortedBy { it.startTime.seconds } }
        val govConfirmed = sorted.count { it.category == EventCategory.GOVERNMENT && it.status == EventStatus.CONFIRMED }
        val govTentative = sorted.count { it.category == EventCategory.GOVERNMENT && it.status == EventStatus.TENTATIVE }
        val privConfirmed = sorted.count { it.category == EventCategory.PRIVATE && it.status == EventStatus.CONFIRMED }
        val privTentative = sorted.count { it.category == EventCategory.PRIVATE && it.status == EventStatus.TENTATIVE }
        val cancelled = sorted.count { it.status == EventStatus.CANCELLED }

        val slices = buildList {
            if (govConfirmed > 0) add(Triple("Gov • Confirmed", govConfirmed, statusColors.government.content))
            if (govTentative > 0) add(Triple("Gov • Tentative", govTentative, statusColors.tentative.content))
            if (privConfirmed > 0) add(Triple("Private • Confirmed", privConfirmed, statusColors.privateEvent.content))
            if (privTentative > 0) add(Triple("Private • Tentative", privTentative, Color(0xFFEC4899)))
            if (cancelled > 0) add(Triple("Cancelled", cancelled, statusColors.cancelled.content))
        }

        SaaSCard(modifier = modifier, contentPadding = 14) {
            Text(
                text = "Bookings Breakdown Pie",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Select a date on the calendar to project its 24-hour event sequence dial.",
                style = MaterialTheme.typography.bodySmall,
                color = statusColors.mutedText
            )
            Spacer(modifier = Modifier.height(14.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val sideBySide = maxWidth >= 500.dp
                if (sideBySide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryDonutChart(
                            slices = slices,
                            totalCount = sorted.size,
                            isDark = isDark
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            slices.forEach { (label, count, color) ->
                                CategorySliceLegendRow(label = label, count = count, total = sorted.size, color = color)
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CategoryDonutChart(
                            slices = slices,
                            totalCount = sorted.size,
                            isDark = isDark
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            slices.forEach { (label, count, color) ->
                                CategorySliceLegendRow(label = label, count = count, total = sorted.size, color = color)
                            }
                        }
                    }
                }
            }

            if (sorted.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = statusColors.cardBorder)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Chronological Sequence (${sorted.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = statusColors.mutedText
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    sorted.forEachIndexed { idx, event ->
                        val accent = if (event.status == EventStatus.CANCELLED) {
                            statusColors.cancelled.content
                        } else {
                            sliceColorForIndex(idx, isDark)
                        }
                        SequenceCompactRow(
                            sequenceNumber = idx + 1,
                            color = accent,
                            title = event.title,
                            subtitle = Formatters.formatEventDateAndTime(event.startTime, event.endTime),
                            event = event,
                            onClick = { onEventClick(event.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayClockPieChart(
    projectedEvents: List<ProjectedDayEvent>,
    totalBookedMinutes: Int,
    dateLabel: String,
    isDark: Boolean
) {
    val trackColor = if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val tickColor = if (isDark) Color(0xFF475569) else Color(0xFF94A3B8)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val muted = LocalStatusColors.current.mutedText

    val uiScale = LocalUiScale.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(uiScale.dp(230.dp, maxMultiplier = 1.24f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "12a",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = muted,
                modifier = Modifier.align(Alignment.TopCenter)
            )
            Text(
                text = "6a",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = muted,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
            Text(
                text = "12p",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = muted,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
            Text(
                text = "6p",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = muted,
                modifier = Modifier.align(Alignment.CenterStart)
            )

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                val outerStroke = 28.dp.toPx()
                val innerStroke = 16.dp.toPx()
                val outerInset = outerStroke / 2f
                val outerSize = Size(size.width - outerStroke, size.height - outerStroke)
                val outerTopLeft = Offset(outerInset, outerInset)

                // Full 24h free time ring
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = outerTopLeft,
                    size = outerSize,
                    style = Stroke(width = outerStroke)
                )

                // 3-hour tick marks inside rim
                val center = Offset(size.width / 2f, size.height / 2f)
                val radiusOuter = size.minDimension / 2f
                for (hour in 0 until 24 step 3) {
                    val angleRad = Math.toRadians((hour / 24.0) * 360.0 - 90.0)
                    val len = if (hour % 6 == 0) 6.dp.toPx() else 3.5.dp.toPx()
                    val startPt = Offset(
                        x = center.x + ((radiusOuter - len) * cos(angleRad)).toFloat(),
                        y = center.y + ((radiusOuter - len) * sin(angleRad)).toFloat()
                    )
                    val endPt = Offset(
                        x = center.x + (radiusOuter * cos(angleRad)).toFloat(),
                        y = center.y + (radiusOuter * sin(angleRad)).toFloat()
                    )
                    drawLine(
                        color = tickColor,
                        start = startPt,
                        end = endPt,
                        strokeWidth = 1.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Draw ring 0 (main sequence)
                projectedEvents.filter { it.ringLevel == 0 }.forEach { item ->
                    val color = sliceColorForIndex(item.sequenceNumber - 1, isDark)
                    val startAngle = (item.startMinute / 1440f) * 360f - 90f
                    val sweep = ((item.durationMinutes / 1440f) * 360f).coerceAtLeast(3f)
                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = outerTopLeft,
                        size = outerSize,
                        style = Stroke(width = outerStroke, cap = StrokeCap.Butt)
                    )
                    // Separator hairline at slice start
                    val rad = Math.toRadians(startAngle.toDouble())
                    val r1 = radiusOuter - outerStroke
                    drawLine(
                        color = surfaceColor,
                        start = Offset(
                            center.x + (r1 * cos(rad)).toFloat(),
                            center.y + (r1 * sin(rad)).toFloat()
                        ),
                        end = Offset(
                            center.x + (radiusOuter * cos(rad)).toFloat(),
                            center.y + (radiusOuter * sin(rad)).toFloat()
                        ),
                        strokeWidth = 2.dp.toPx()
                    )
                }

                // Draw ring 1 (overlapping events on inner ring so both slices remain visible)
                val innerGap = outerStroke + 4.dp.toPx() + innerStroke / 2f
                val innerSize = Size(
                    (size.width - innerGap * 2f).coerceAtLeast(10f),
                    (size.height - innerGap * 2f).coerceAtLeast(10f)
                )
                val innerTopLeft = Offset(innerGap, innerGap)

                projectedEvents.filter { it.ringLevel > 0 }.forEach { item ->
                    val color = sliceColorForIndex(item.sequenceNumber - 1, isDark)
                    val startAngle = (item.startMinute / 1440f) * 360f - 90f
                    val sweep = ((item.durationMinutes / 1440f) * 360f).coerceAtLeast(3f)
                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = innerTopLeft,
                        size = innerSize,
                        style = Stroke(width = innerStroke, cap = StrokeCap.Butt)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (totalBookedMinutes == 0) "Open" else ScheduleProjection.formatDuration(totalBookedMinutes),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (projectedEvents.isEmpty()) dateLabel else "${projectedEvents.size} event${if (projectedEvents.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = muted,
                    textAlign = TextAlign.Center
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(sliceColorForIndex(0, isDark))
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text("Booked", style = MaterialTheme.typography.labelSmall, color = muted)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(trackColor)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text("Open hours", style = MaterialTheme.typography.labelSmall, color = muted)
            }
        }
    }
}

@Composable
private fun PieSequenceList(
    projectedEvents: List<ProjectedDayEvent>,
    isDark: Boolean,
    onEventClick: (String) -> Unit
) {
    val statusColors = LocalStatusColors.current
    if (projectedEvents.isEmpty()) {
        Text(
            text = "All 24 hours are open on this date.",
            style = MaterialTheme.typography.bodySmall,
            color = statusColors.mutedText
        )
        return
    }

    projectedEvents.forEachIndexed { idx, item ->
        val color = sliceColorForIndex(item.sequenceNumber - 1, isDark)
        if (idx > 0 && item.gapFromPreviousMinutes != null) {
            val gapText = when {
                item.overlapsPrevious -> "Overlaps #${idx} by ${ScheduleProjection.formatDuration(-item.gapFromPreviousMinutes)}"
                item.gapFromPreviousMinutes == 0 -> "Starts right after #${idx}"
                else -> "${ScheduleProjection.formatDuration(item.gapFromPreviousMinutes)} open before #${item.sequenceNumber}"
            }
            Text(
                text = "↳ $gapText",
                style = MaterialTheme.typography.labelSmall,
                color = if (item.overlapsPrevious) statusColors.tentative.content else statusColors.mutedText,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        val timeSummary = "${ScheduleProjection.formatMinuteOfDay(item.startMinute)} – ${ScheduleProjection.formatMinuteOfDay(item.endMinute)} • ${ScheduleProjection.formatDuration(item.durationMinutes)}"
        SequenceCompactRow(
            sequenceNumber = item.sequenceNumber,
            color = color,
            title = item.event.title,
            subtitle = timeSummary,
            event = item.event,
            onClick = { onEventClick(item.event.id) }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SequenceCompactRow(
    sequenceNumber: Int,
    color: Color,
    title: String,
    subtitle: String,
    event: EventBooking,
    onClick: () -> Unit
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, statusColors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = uiScale.dp(10.dp),
                vertical = uiScale.dp(8.dp)
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(10.dp))
        ) {
            Box(
                modifier = Modifier
                    .size(uiScale.dp(24.dp))
                    .clip(CircleShape)
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = sequenceNumber.toString(),
                    fontSize = uiScale.sp(11f),
                    fontWeight = FontWeight.Bold,
                    color = if (color.luminance() > 0.55f) Color(0xFF0F172A) else Color.White
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                EventStatusBadge(status = event.status)
                EventCategoryBadge(category = event.category)
            }
        }
    }
}

@Composable
private fun CategoryDonutChart(
    slices: List<Triple<String, Int, Color>>,
    totalCount: Int,
    isDark: Boolean
) {
    val trackColor = if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val muted = LocalStatusColors.current.mutedText

    Box(
        modifier = Modifier.size(180.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            val strokeWidth = 26.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(inset, inset)

            if (totalCount == 0 || slices.isEmpty()) {
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )
            } else {
                var currentStart = -90f
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerRadius = size.minDimension / 2f
                val innerRadius = outerRadius - strokeWidth

                slices.forEach { (_, count, color) ->
                    val sweep = (count.toFloat() / totalCount.toFloat()) * 360f
                    drawArc(
                        color = color,
                        startAngle = currentStart,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                    if (slices.size > 1) {
                        val rad = Math.toRadians(currentStart.toDouble())
                        drawLine(
                            color = surfaceColor,
                            start = Offset(
                                center.x + (innerRadius * cos(rad)).toFloat(),
                                center.y + (innerRadius * sin(rad)).toFloat()
                            ),
                            end = Offset(
                                center.x + (outerRadius * cos(rad)).toFloat(),
                                center.y + (outerRadius * sin(rad)).toFloat()
                            ),
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                    currentStart += sweep
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = totalCount.toString(),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "bookings",
                style = MaterialTheme.typography.labelSmall,
                color = muted
            )
        }
    }
}

@Composable
private fun CategorySliceLegendRow(
    label: String,
    count: Int,
    total: Int,
    color: Color
) {
    val pct = if (total > 0) ((count.toFloat() / total) * 100f).roundToInt() else 0
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = "$count ($pct%)",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = LocalStatusColors.current.mutedText
        )
    }
}
