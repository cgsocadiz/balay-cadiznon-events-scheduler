package com.cgso.balaycadiznoneventsscheduler.ui.dashboard

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cgso.balaycadiznoneventsscheduler.data.model.EventBooking
import com.cgso.balaycadiznoneventsscheduler.data.model.EventCategory
import com.cgso.balaycadiznoneventsscheduler.data.model.EventStatus
import com.cgso.balaycadiznoneventsscheduler.data.model.MemberRole
import com.cgso.balaycadiznoneventsscheduler.data.model.OfficeMember
import com.cgso.balaycadiznoneventsscheduler.data.model.PaymentStatus
import com.cgso.balaycadiznoneventsscheduler.data.model.Venue
import com.cgso.balaycadiznoneventsscheduler.ui.components.AppIcons
import com.cgso.balaycadiznoneventsscheduler.ui.components.CgsoLogoBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.EventCategoryBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.EventStatusBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.MemberRoleBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.PaymentStatusBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.SaaSCard
import com.cgso.balaycadiznoneventsscheduler.ui.components.ThemeToggleButton
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.DashboardProjection
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.DashboardSnapshot
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.ScheduleProjection
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.ScheduleUiState
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.TodayEventPhase
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.TodayScheduleItem
import com.cgso.balaycadiznoneventsscheduler.ui.theme.BalayCadiznonEventsSchedulerTheme
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalStatusColors
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalUiScale
import com.cgso.balaycadiznoneventsscheduler.ui.theme.UiScale
import com.cgso.balaycadiznoneventsscheduler.util.Formatters
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.time.Duration.Companion.seconds

@Composable
fun DashboardScreen(
    uiState: ScheduleUiState,
    currentMember: OfficeMember,
    onEventClick: (String) -> Unit,
    onOpenScheduleForDate: (LocalDate?) -> Unit,
    onOpenPayments: () -> Unit,
    onCreateEventClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRetry: () -> Unit = {},
    nowOverride: LocalDateTime? = null
) {
    val liveNow by produceState(initialValue = nowOverride ?: LocalDateTime.now(), key1 = nowOverride) {
        if (nowOverride != null) {
            value = nowOverride
        } else {
            while (true) {
                delay(30.seconds)
                value = LocalDateTime.now()
            }
        }
    }

    val snapshot = remember(uiState.events, liveNow) {
        DashboardProjection.build(events = uiState.events, now = liveNow)
    }

    val uiScale = LocalUiScale.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWide = maxWidth >= if (uiScale == UiScale.LARGE) 920.dp else 840.dp
        val useFourColumns = maxWidth >= if (uiScale == UiScale.LARGE) 740.dp else 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = uiScale.dp(if (isWide) 20.dp else 16.dp),
                    end = uiScale.dp(if (isWide) 20.dp else 16.dp),
                    top = uiScale.dp(if (isWide) 16.dp else 12.dp),
                    bottom = uiScale.dp(96.dp)
                ),
            verticalArrangement = Arrangement.spacedBy(uiScale.dp(14.dp))
        ) {
            DashboardHeader(
                today = snapshot.today,
                venueName = uiState.primaryVenue.name,
                currentMember = currentMember
            )

            if (!uiState.errorMessage.isNullOrBlank()) {
                DashboardErrorBanner(
                    message = uiState.errorMessage,
                    onRetry = onRetry
                )
            }

            if (uiState.isLoading && uiState.events.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = uiScale.dp(48.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(strokeWidth = 2.5.dp)
                }
            } else {
                LiveVenueHeroCard(
                    snapshot = snapshot,
                    now = liveNow,
                    canManage = currentMember.canManage,
                    onEventClick = onEventClick,
                    onCreateEventClick = onCreateEventClick
                )

                DashboardKpiGrid(
                    snapshot = snapshot,
                    outstandingBalance = uiState.totalOutstandingBalance,
                    pendingAccountsCount = uiState.pendingPaymentsCount,
                    useFourColumns = useFourColumns,
                    onTodayClick = { onOpenScheduleForDate(snapshot.today) },
                    onWeekClick = { onOpenScheduleForDate(null) },
                    onPaymentsClick = onOpenPayments
                )

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(uiScale.dp(16.dp)),
                        verticalAlignment = Alignment.Top
                    ) {
                        TodayScheduleCard(
                            snapshot = snapshot,
                            canManage = currentMember.canManage,
                            onEventClick = onEventClick,
                            onOpenCalendar = { onOpenScheduleForDate(snapshot.today) },
                            onCreateEventClick = onCreateEventClick,
                            modifier = Modifier.weight(1.2f)
                        )

                        Column(
                            modifier = Modifier.weight(0.85f),
                            verticalArrangement = Arrangement.spacedBy(uiScale.dp(14.dp))
                        ) {
                            UpcomingBookingsCard(
                                upcomingEvents = snapshot.upcomingAfterToday,
                                onEventClick = onEventClick,
                                onOpenSchedule = { onOpenScheduleForDate(null) }
                            )
                            VenueCollectionSnapshotCard(
                                uiState = uiState
                            )
                        }
                    }
                } else {
                    TodayScheduleCard(
                        snapshot = snapshot,
                        canManage = currentMember.canManage,
                        onEventClick = onEventClick,
                        onOpenCalendar = { onOpenScheduleForDate(snapshot.today) },
                        onCreateEventClick = onCreateEventClick
                    )
                    UpcomingBookingsCard(
                        upcomingEvents = snapshot.upcomingAfterToday,
                        onEventClick = onEventClick,
                        onOpenSchedule = { onOpenScheduleForDate(null) }
                    )
                    VenueCollectionSnapshotCard(
                        uiState = uiState
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardHeader(
    today: LocalDate,
    venueName: String,
    currentMember: OfficeMember
) {
    val uiScale = LocalUiScale.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(12.dp))
        ) {
            CgsoLogoBadge(
                size = 42.dp,
                cornerRadius = 12.dp,
                innerPadding = 4.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Dashboard",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${Formatters.formatFullDate(today)} • $venueName",
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalStatusColors.current.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.width(uiScale.dp(8.dp)))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(8.dp))
        ) {
            MemberRoleBadge(role = currentMember.role)
            ThemeToggleButton()
        }
    }
}

@Composable
private fun DashboardErrorBanner(
    message: String,
    onRetry: () -> Unit
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        border = BorderStroke(1.5.dp, statusColors.cancelled.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = uiScale.dp(14.dp), vertical = uiScale.dp(12.dp)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(10.dp))
        ) {
            Icon(
                imageVector = AppIcons.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(uiScale.iconDp(18.dp))
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onRetry,
                modifier = Modifier.heightIn(min = uiScale.dp(38.dp))
            ) {
                Text(
                    text = "Retry",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LiveVenueHeroCard(
    snapshot: DashboardSnapshot,
    now: LocalDateTime,
    canManage: Boolean,
    onEventClick: (String) -> Unit,
    onCreateEventClick: () -> Unit
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current
    val liveItems = snapshot.liveNowItems

    if (liveItems.isNotEmpty()) {
        val primaryLive = liveItems.first()
        val liveEvent = primaryLive.event
        val endTimeText = Formatters.formatTime(liveEvent.endLocalDateTime().toLocalTime())
        val elapsedPercent = (primaryLive.progressFraction * 100f).toInt()

        Surface(
            onClick = { onEventClick(liveEvent.id) },
            shape = RoundedCornerShape(16.dp),
            color = statusColors.confirmed.container.copy(alpha = 0.52f),
            border = BorderStroke(1.5.dp, statusColors.confirmed.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(uiScale.dp(16.dp)),
                verticalArrangement = Arrangement.spacedBy(uiScale.dp(10.dp))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = statusColors.confirmed.content
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = uiScale.dp(10.dp),
                                vertical = uiScale.dp(4.dp)
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(6.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(uiScale.dp(7.dp))
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                            Text(
                                text = if (liveItems.size > 1) {
                                    "LIVE NOW • ${liveItems.size} EVENTS"
                                } else {
                                    "HAPPENING LIVE NOW"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, statusColors.confirmed.border)
                    ) {
                        Text(
                            text = "${ScheduleProjection.formatDuration(primaryLive.remainingMinutes.toInt())} left",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = statusColors.confirmed.content,
                            modifier = Modifier.padding(
                                horizontal = uiScale.dp(10.dp),
                                vertical = uiScale.dp(4.dp)
                            )
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(uiScale.dp(4.dp))) {
                    Text(
                        text = liveEvent.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${liveEvent.organizer} • ${Formatters.formatEventTimeRange(liveEvent.startTime, liveEvent.endTime)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(uiScale.dp(6.dp)),
                    verticalArrangement = Arrangement.spacedBy(uiScale.dp(6.dp))
                ) {
                    EventCategoryBadge(category = liveEvent.category)
                    EventStatusBadge(status = liveEvent.status)
                    PaymentStatusBadge(paymentStatus = liveEvent.paymentStatus)
                }

                Column(verticalArrangement = Arrangement.spacedBy(uiScale.dp(5.dp))) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$elapsedPercent% elapsed",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = statusColors.confirmed.content
                        )
                        Text(
                            text = "Ends at $endTimeText • Tap for details",
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColors.mutedText
                        )
                    }
                    LinearProgressIndicator(
                        progress = { primaryLive.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(uiScale.dp(7.dp))
                            .clip(RoundedCornerShape(999.dp)),
                        color = statusColors.confirmed.content,
                        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                    )
                }

                if (liveItems.size > 1) {
                    HorizontalDivider(color = statusColors.confirmed.border.copy(alpha = 0.6f))
                    liveItems.drop(1).forEach { secondary ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = uiScale.dp(36.dp))
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onEventClick(secondary.event.id) }
                                .padding(vertical = uiScale.dp(4.dp), horizontal = uiScale.dp(2.dp)),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Also live: ${secondary.event.title}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(uiScale.dp(8.dp)))
                            Text(
                                text = "${ScheduleProjection.formatDuration(secondary.remainingMinutes.toInt())} left",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = statusColors.confirmed.content
                            )
                        }
                    }
                }
            }
        }
        return
    }

    // No event happening right now
    val nextEvent = snapshot.nextUpcomingEvent
    SaaSCard(
        onClick = nextEvent?.let { { onEventClick(it.id) } },
        contentPadding = 16
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = uiScale.dp(10.dp),
                        vertical = uiScale.dp(4.dp)
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(uiScale.dp(6.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .size(uiScale.dp(7.dp))
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Text(
                        text = "VENUE CLEAR RIGHT NOW",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            if (nextEvent != null && snapshot.minutesUntilNextUpcoming != null) {
                val nextStartDate = nextEvent.startLocalDateTime().toLocalDate()
                val chipLabel = if (nextStartDate == now.toLocalDate()) {
                    "Starts in ${ScheduleProjection.formatDuration(snapshot.minutesUntilNextUpcoming.toInt())}"
                } else {
                    Formatters.formatShortDate(nextStartDate)
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = chipLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(
                            horizontal = uiScale.dp(10.dp),
                            vertical = uiScale.dp(4.dp)
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(uiScale.dp(10.dp)))

        if (nextEvent != null) {
            Text(
                text = "Next up: ${nextEvent.title}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(uiScale.dp(3.dp)))
            Text(
                text = "${nextEvent.organizer} • ${Formatters.formatEventDateAndTime(nextEvent.startTime, nextEvent.endTime)}",
                style = MaterialTheme.typography.bodySmall,
                color = statusColors.mutedText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "No active event right now",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(uiScale.dp(2.dp)))
                    Text(
                        text = "Balay Cadiznon has no upcoming bookings scheduled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColors.mutedText
                    )
                }
                if (canManage) {
                    Spacer(modifier = Modifier.width(uiScale.dp(12.dp)))
                    Button(
                        onClick = onCreateEventClick,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = uiScale.dp(42.dp))
                    ) {
                        Text("New Event")
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardKpiGrid(
    snapshot: DashboardSnapshot,
    outstandingBalance: Double,
    pendingAccountsCount: Int,
    useFourColumns: Boolean,
    onTodayClick: () -> Unit,
    onWeekClick: () -> Unit,
    onPaymentsClick: () -> Unit
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current
    val todaySubtitle = if (snapshot.todayItems.isEmpty()) {
        "Clear schedule"
    } else {
        "${snapshot.liveNowItems.size} live • ${snapshot.upcomingTodayItems.size} upcoming"
    }
    val tentativeColor = if (snapshot.tentativeActiveCount > 0) {
        statusColors.tentative.content
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val balanceColor = if (outstandingBalance > 0.0) {
        statusColors.unpaid.content
    } else {
        statusColors.paid.content
    }

    if (useFourColumns) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(12.dp))
        ) {
            DashboardKpiCard(
                label = "Today's Events",
                value = snapshot.todayItems.size.toString(),
                subtitle = todaySubtitle,
                valueColor = MaterialTheme.colorScheme.primary,
                onClick = onTodayClick,
                modifier = Modifier.weight(1f)
            )
            DashboardKpiCard(
                label = "Next 7 Days",
                value = snapshot.next7DaysCount.toString(),
                subtitle = "${snapshot.thisMonthCount} this month",
                onClick = onWeekClick,
                modifier = Modifier.weight(1f)
            )
            DashboardKpiCard(
                label = "Pending Confirm",
                value = snapshot.tentativeActiveCount.toString(),
                subtitle = "Tentative slots",
                valueColor = tentativeColor,
                onClick = onWeekClick,
                modifier = Modifier.weight(1f)
            )
            DashboardKpiCard(
                label = "Balance Due",
                value = Formatters.formatPeso(outstandingBalance),
                subtitle = "$pendingAccountsCount pending acct${if (pendingAccountsCount == 1) "" else "s"}",
                valueColor = balanceColor,
                onClick = onPaymentsClick,
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(uiScale.dp(10.dp))) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(uiScale.dp(10.dp))
            ) {
                DashboardKpiCard(
                    label = "Today's Events",
                    value = snapshot.todayItems.size.toString(),
                    subtitle = todaySubtitle,
                    valueColor = MaterialTheme.colorScheme.primary,
                    onClick = onTodayClick,
                    modifier = Modifier.weight(1f)
                )
                DashboardKpiCard(
                    label = "Next 7 Days",
                    value = snapshot.next7DaysCount.toString(),
                    subtitle = "${snapshot.thisMonthCount} this month",
                    onClick = onWeekClick,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(uiScale.dp(10.dp))
            ) {
                DashboardKpiCard(
                    label = "Pending Confirm",
                    value = snapshot.tentativeActiveCount.toString(),
                    subtitle = "Tentative slots",
                    valueColor = tentativeColor,
                    onClick = onWeekClick,
                    modifier = Modifier.weight(1f)
                )
                DashboardKpiCard(
                    label = "Balance Due",
                    value = Formatters.formatPeso(outstandingBalance),
                    subtitle = "$pendingAccountsCount pending acct${if (pendingAccountsCount == 1) "" else "s"}",
                    valueColor = balanceColor,
                    onClick = onPaymentsClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DashboardKpiCard(
    label: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: (() -> Unit)? = null
) {
    val uiScale = LocalUiScale.current
    SaaSCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = 14
    ) {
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

@Composable
private fun TodayScheduleCard(
    snapshot: DashboardSnapshot,
    canManage: Boolean,
    onEventClick: (String) -> Unit,
    onOpenCalendar: () -> Unit,
    onCreateEventClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current

    SaaSCard(modifier = modifier, contentPadding = 16) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(uiScale.dp(8.dp))
            ) {
                Text(
                    text = "Today's Overall Schedule",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = snapshot.todayItems.size.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(
                            horizontal = uiScale.dp(8.dp),
                            vertical = uiScale.dp(2.dp)
                        )
                    )
                }
            }

            TextButton(
                onClick = onOpenCalendar,
                contentPadding = PaddingValues(horizontal = uiScale.dp(8.dp), vertical = uiScale.dp(2.dp)),
                modifier = Modifier.heightIn(min = uiScale.dp(38.dp))
            ) {
                Text("Calendar →", style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(modifier = Modifier.height(uiScale.dp(10.dp)))

        if (snapshot.todayItems.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                border = BorderStroke(1.dp, statusColors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(uiScale.dp(20.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(uiScale.dp(6.dp))
                ) {
                    Text(
                        text = "No events scheduled for today",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "The hall is open and available for bookings today.",
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColors.mutedText
                    )
                    if (canManage) {
                        Spacer(modifier = Modifier.height(uiScale.dp(4.dp)))
                        OutlinedButton(
                            onClick = onCreateEventClick,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = uiScale.dp(40.dp))
                        ) {
                            Text("Schedule Event")
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(uiScale.dp(10.dp))) {
                snapshot.todayItems.forEach { item ->
                    TodayScheduleRow(
                        item = item,
                        onClick = { onEventClick(item.event.id) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TodayScheduleRow(
    item: TodayScheduleItem,
    onClick: () -> Unit
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current
    val event = item.event
    val startTime = Formatters.formatTime(event.startLocalDateTime().toLocalTime())
    val endTime = Formatters.formatTime(event.endLocalDateTime().toLocalTime())
    val durationMins = Duration.between(event.startLocalDateTime(), event.endLocalDateTime())
        .toMinutes()
        .coerceAtLeast(1L)
        .toInt()

    val (phaseLabel, phaseContainer, phaseContent) = when (item.phase) {
        TodayEventPhase.LIVE -> Triple(
            "LIVE",
            statusColors.confirmed.content,
            Color.White
        )
        TodayEventPhase.UPCOMING -> Triple(
            "IN ${ScheduleProjection.formatDuration(item.minutesUntilStart.toInt())}",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer
        )
        TodayEventPhase.COMPLETED -> Triple(
            "DONE",
            MaterialTheme.colorScheme.surfaceVariant,
            statusColors.mutedText
        )
    }

    val accentColor = when (item.phase) {
        TodayEventPhase.LIVE -> statusColors.confirmed.content
        TodayEventPhase.UPCOMING -> if (event.category == EventCategory.GOVERNMENT) {
            statusColors.government.content
        } else {
            statusColors.privateEvent.content
        }
        TodayEventPhase.COMPLETED -> statusColors.mutedText.copy(alpha = 0.5f)
    }

    val rowBackground = if (item.phase == TodayEventPhase.LIVE) {
        statusColors.confirmed.container.copy(alpha = 0.3f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f)
    }

    val rowBorder = if (item.phase == TodayEventPhase.LIVE) {
        BorderStroke(1.25.dp, statusColors.confirmed.border)
    } else {
        BorderStroke(1.dp, statusColors.cardBorder)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = rowBackground,
        border = rowBorder,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = uiScale.dp(12.dp),
                vertical = uiScale.dp(10.dp)
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(10.dp))
        ) {
            Box(
                modifier = Modifier
                    .width(uiScale.dp(4.dp))
                    .height(uiScale.dp(44.dp))
                    .clip(RoundedCornerShape(999.dp))
                    .background(accentColor)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(uiScale.dp(4.dp))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(uiScale.dp(8.dp)))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = phaseContainer
                    ) {
                        Text(
                            text = phaseLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = phaseContent,
                            modifier = Modifier.padding(
                                horizontal = uiScale.dp(8.dp),
                                vertical = uiScale.dp(2.dp)
                            )
                        )
                    }
                }

                Text(
                    text = "$startTime – $endTime (${ScheduleProjection.formatDuration(durationMins)}) • ${event.organizer}",
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(uiScale.dp(6.dp)),
                    verticalArrangement = Arrangement.spacedBy(uiScale.dp(4.dp))
                ) {
                    EventCategoryBadge(category = event.category)
                    EventStatusBadge(status = event.status)
                    PaymentStatusBadge(paymentStatus = event.paymentStatus)
                }
            }
        }
    }
}

@Composable
private fun UpcomingBookingsCard(
    upcomingEvents: List<EventBooking>,
    onEventClick: (String) -> Unit,
    onOpenSchedule: () -> Unit
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current

    SaaSCard(contentPadding = 16) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Coming Up Next",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            TextButton(
                onClick = onOpenSchedule,
                contentPadding = PaddingValues(horizontal = uiScale.dp(8.dp), vertical = uiScale.dp(2.dp)),
                modifier = Modifier.heightIn(min = uiScale.dp(38.dp))
            ) {
                Text("View All →", style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(modifier = Modifier.height(uiScale.dp(8.dp)))

        if (upcomingEvents.isEmpty()) {
            Text(
                text = "No upcoming bookings after today.",
                style = MaterialTheme.typography.bodySmall,
                color = statusColors.mutedText
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(uiScale.dp(8.dp))) {
                upcomingEvents.take(4).forEach { event ->
                    val dateChip = Formatters.formatShortDate(event.startLocalDate())
                    val timeRange = Formatters.formatEventTimeRange(event.startTime, event.endTime)
                    Surface(
                        onClick = { onEventClick(event.id) },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = BorderStroke(1.dp, statusColors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = uiScale.dp(10.dp),
                                vertical = uiScale.dp(9.dp)
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(10.dp))
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = dateChip,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(
                                        horizontal = uiScale.dp(8.dp),
                                        vertical = uiScale.dp(5.dp)
                                    )
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = event.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$timeRange • ${event.organizer}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = statusColors.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            EventStatusBadge(status = event.status)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VenueCollectionSnapshotCard(
    uiState: ScheduleUiState
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current
    val collected = uiState.totalCollected
    val outstanding = uiState.totalOutstandingBalance
    val totalBilled = collected + outstanding
    val collectionFraction = if (totalBilled > 0.0) {
        (collected / totalBilled).toFloat().coerceIn(0f, 1f)
    } else {
        1f
    }

    val govCount = uiState.governmentActiveCount
    val privCount = uiState.privateActiveCount
    val totalActive = govCount + privCount
    val govFraction = if (totalActive > 0) {
        (govCount.toFloat() / totalActive.toFloat()).coerceIn(0f, 1f)
    } else {
        0.5f
    }

    SaaSCard(contentPadding = 16) {
        Text(
            text = "Venue & Collection Snapshot",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(uiScale.dp(12.dp)))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Collected: ${Formatters.formatPeso(collected)}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = statusColors.paid.content
            )
            Text(
                text = "Due: ${Formatters.formatPeso(outstanding)}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (outstanding > 0.0) statusColors.unpaid.content else statusColors.mutedText
            )
        }
        Spacer(modifier = Modifier.height(uiScale.dp(5.dp)))
        LinearProgressIndicator(
            progress = { collectionFraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(uiScale.dp(7.dp))
                .clip(RoundedCornerShape(999.dp)),
            color = statusColors.paid.content,
            trackColor = if (outstanding > 0.0) {
                statusColors.unpaid.container
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )

        Spacer(modifier = Modifier.height(uiScale.dp(14.dp)))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Government: $govCount",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = statusColors.government.content
            )
            Text(
                text = "Private: $privCount",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = statusColors.privateEvent.content
            )
        }
        Spacer(modifier = Modifier.height(uiScale.dp(5.dp)))
        LinearProgressIndicator(
            progress = { govFraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(uiScale.dp(7.dp))
                .clip(RoundedCornerShape(999.dp)),
            color = statusColors.government.content,
            trackColor = statusColors.privateEvent.content.copy(alpha = 0.35f)
        )

        Spacer(modifier = Modifier.height(uiScale.dp(14.dp)))
        HorizontalDivider(color = statusColors.cardBorder)
        Spacer(modifier = Modifier.height(uiScale.dp(10.dp)))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = uiState.primaryVenue.name,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${uiState.primaryVenue.capacity} pax • ${Formatters.formatPeso(uiState.primaryVenue.defaultRate)}",
                style = MaterialTheme.typography.labelSmall,
                color = statusColors.mutedText
            )
        }
    }
}

private fun previewDashboardEvents(today: LocalDate): List<EventBooking> {
    val tomorrow = today.plusDays(1)
    val inThreeDays = today.plusDays(3)
    return listOf(
        EventBooking(
            id = "d1",
            title = "City Budget & Planning Assembly",
            organizer = "City Budget Office",
            category = EventCategory.GOVERNMENT,
            status = EventStatus.CONFIRMED,
            paymentStatus = PaymentStatus.EXEMPT,
            startTime = Formatters.localDateTimeToTimestamp(today, LocalTime.of(8, 0)),
            endTime = Formatters.localDateTimeToTimestamp(today, LocalTime.of(12, 0))
        ),
        EventBooking(
            id = "d2",
            title = "Dela Cruz Wedding Reception",
            organizer = "Dela Cruz Family",
            category = EventCategory.PRIVATE,
            status = EventStatus.CONFIRMED,
            paymentStatus = PaymentStatus.PARTIAL,
            amountDue = 15000.0,
            amountPaid = 5000.0,
            startTime = Formatters.localDateTimeToTimestamp(today, LocalTime.of(13, 0)),
            endTime = Formatters.localDateTimeToTimestamp(today, LocalTime.of(17, 0))
        ),
        EventBooking(
            id = "d3",
            title = "DRRMO Evening Briefing",
            organizer = "CDRRMO Cadiz",
            category = EventCategory.GOVERNMENT,
            status = EventStatus.TENTATIVE,
            paymentStatus = PaymentStatus.EXEMPT,
            startTime = Formatters.localDateTimeToTimestamp(today, LocalTime.of(18, 30)),
            endTime = Formatters.localDateTimeToTimestamp(today, LocalTime.of(21, 0))
        ),
        EventBooking(
            id = "d4",
            title = "Barangay Secretaries Summit",
            organizer = "DILG Cadiz",
            category = EventCategory.GOVERNMENT,
            status = EventStatus.CONFIRMED,
            paymentStatus = PaymentStatus.EXEMPT,
            startTime = Formatters.localDateTimeToTimestamp(tomorrow, LocalTime.of(9, 0)),
            endTime = Formatters.localDateTimeToTimestamp(tomorrow, LocalTime.of(16, 0))
        ),
        EventBooking(
            id = "d5",
            title = "Reyes Silver Anniversary Gala",
            organizer = "Reyes Family",
            category = EventCategory.PRIVATE,
            status = EventStatus.TENTATIVE,
            paymentStatus = PaymentStatus.UNPAID,
            amountDue = 15000.0,
            startTime = Formatters.localDateTimeToTimestamp(inThreeDays, LocalTime.of(17, 0)),
            endTime = Formatters.localDateTimeToTimestamp(inThreeDays, LocalTime.of(22, 0))
        )
    )
}

@Preview(name = "Dashboard Tablet Landscape Light", widthDp = 1280, heightDp = 800, showBackground = true)
@Preview(name = "Dashboard Tablet Landscape Dark", widthDp = 1280, heightDp = 800, showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Dashboard Tablet Portrait", widthDp = 800, heightDp = 1280, showBackground = true)
@Preview(name = "Dashboard Phone", widthDp = 411, heightDp = 891, showBackground = true)
@Composable
private fun DashboardScreenPreview() {
    val today = LocalDate.of(2026, 12, 21)
    val now = LocalDateTime.of(today, LocalTime.of(14, 15))
    BalayCadiznonEventsSchedulerTheme {
        DashboardScreen(
            uiState = ScheduleUiState(
                isLoading = false,
                events = previewDashboardEvents(today),
                venues = listOf(Venue.Default)
            ),
            currentMember = OfficeMember(
                uid = "1",
                fullName = "CGSO Admin",
                email = "cgsocadiz@gmail.com",
                role = MemberRole.ADMIN,
                isActive = true
            ),
            onEventClick = {},
            onOpenScheduleForDate = {},
            onOpenPayments = {},
            onCreateEventClick = {},
            nowOverride = now
        )
    }
}

@Preview(name = "Dashboard Tablet Landscape Large", widthDp = 1280, heightDp = 800, showBackground = true)
@Preview(name = "Dashboard Phone Large", widthDp = 411, heightDp = 891, showBackground = true)
@Composable
private fun DashboardScreenLargePreview() {
    val today = LocalDate.of(2026, 12, 21)
    val now = LocalDateTime.of(today, LocalTime.of(14, 15))
    BalayCadiznonEventsSchedulerTheme(uiScale = UiScale.LARGE) {
        DashboardScreen(
            uiState = ScheduleUiState(
                isLoading = false,
                events = previewDashboardEvents(today),
                venues = listOf(Venue.Default)
            ),
            currentMember = OfficeMember(
                uid = "1",
                fullName = "CGSO Admin",
                email = "cgsocadiz@gmail.com",
                role = MemberRole.ADMIN,
                isActive = true
            ),
            onEventClick = {},
            onOpenScheduleForDate = {},
            onOpenPayments = {},
            onCreateEventClick = {},
            nowOverride = now
        )
    }
}
