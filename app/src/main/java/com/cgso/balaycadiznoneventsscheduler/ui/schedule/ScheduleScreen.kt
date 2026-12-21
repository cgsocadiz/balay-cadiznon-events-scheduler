package com.cgso.balaycadiznoneventsscheduler.ui.schedule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cgso.balaycadiznoneventsscheduler.data.model.EventBooking
import com.cgso.balaycadiznoneventsscheduler.data.model.EventCategory
import com.cgso.balaycadiznoneventsscheduler.data.model.EventStatus
import com.cgso.balaycadiznoneventsscheduler.data.model.MemberRole
import com.cgso.balaycadiznoneventsscheduler.data.model.OfficeMember
import com.cgso.balaycadiznoneventsscheduler.data.model.PaymentStatus
import com.cgso.balaycadiznoneventsscheduler.ui.components.AppIcons
import com.cgso.balaycadiznoneventsscheduler.ui.components.CgsoLogoBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.EmptyStateCard
import com.cgso.balaycadiznoneventsscheduler.ui.components.EventSummaryCard
import com.cgso.balaycadiznoneventsscheduler.ui.components.MemberRoleBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.SaaSCard
import com.cgso.balaycadiznoneventsscheduler.ui.components.SummaryMetricCard
import com.cgso.balaycadiznoneventsscheduler.ui.components.ThemeToggleButton
import com.cgso.balaycadiznoneventsscheduler.ui.theme.BalayCadiznonEventsSchedulerTheme
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalStatusColors
import com.cgso.balaycadiznoneventsscheduler.util.Formatters
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun ScheduleScreen(
    uiState: ScheduleUiState,
    currentMember: OfficeMember,
    onSelectDate: (LocalDate?) -> Unit,
    onChangeMonth: (Long) -> Unit,
    onResetToToday: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategoryFilter: (EventCategory?) -> Unit,
    onSelectStatusFilter: (EventStatus?) -> Unit,
    onEventClick: (String) -> Unit,
    onCreateEventClick: () -> Unit,
    onRetry: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWide = maxWidth >= 840.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ScheduleHeader(
                        venueName = uiState.primaryVenue.name,
                        currentMember = currentMember
                    )
                    ScheduleMetricsRow(uiState = uiState)
                    MonthCalendarCard(
                        selectedMonth = uiState.selectedMonth,
                        selectedDate = uiState.selectedDate,
                        eventsByDate = uiState.eventsByDate,
                        canManage = currentMember.canManage,
                        onSelectDate = onSelectDate,
                        onChangeMonth = onChangeMonth,
                        onResetToToday = onResetToToday,
                        onCreateEventForDate = onCreateEventClick
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                LazyColumn(
                    modifier = Modifier.weight(1.15f),
                    contentPadding = PaddingValues(bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        ScheduleSearchAndFilters(
                            uiState = uiState,
                            onSearchQueryChange = onSearchQueryChange,
                            onSelectCategoryFilter = onSelectCategoryFilter,
                            onSelectStatusFilter = onSelectStatusFilter,
                            onClearDateFilter = { onSelectDate(null) }
                        )
                    }
                    scheduleEventListItems(
                        uiState = uiState,
                        canManage = currentMember.canManage,
                        onEventClick = onEventClick,
                        onCreateEventClick = onCreateEventClick,
                        onRetry = onRetry
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ScheduleHeader(
                        venueName = uiState.primaryVenue.name,
                        currentMember = currentMember
                    )
                }
                item {
                    ScheduleMetricsRow(uiState = uiState)
                }
                item {
                    MonthCalendarCard(
                        selectedMonth = uiState.selectedMonth,
                        selectedDate = uiState.selectedDate,
                        eventsByDate = uiState.eventsByDate,
                        canManage = currentMember.canManage,
                        onSelectDate = onSelectDate,
                        onChangeMonth = onChangeMonth,
                        onResetToToday = onResetToToday,
                        onCreateEventForDate = onCreateEventClick
                    )
                }
                item {
                    ScheduleSearchAndFilters(
                        uiState = uiState,
                        onSearchQueryChange = onSearchQueryChange,
                        onSelectCategoryFilter = onSelectCategoryFilter,
                        onSelectStatusFilter = onSelectStatusFilter,
                        onClearDateFilter = { onSelectDate(null) }
                    )
                }
                scheduleEventListItems(
                    uiState = uiState,
                    canManage = currentMember.canManage,
                    onEventClick = onEventClick,
                    onCreateEventClick = onCreateEventClick,
                    onRetry = onRetry
                )
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.scheduleEventListItems(
    uiState: ScheduleUiState,
    canManage: Boolean,
    onEventClick: (String) -> Unit,
    onCreateEventClick: () -> Unit,
    onRetry: () -> Unit
) {
    if (uiState.isLoading) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 36.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(strokeWidth = 2.5.dp)
            }
        }
        return
    }

    if (!uiState.errorMessage.isNullOrBlank()) {
        item {
            val statusColors = LocalStatusColors.current
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(1.5.dp, statusColors.cancelled.border),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = AppIcons.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = onRetry,
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.45f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Retry",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
        return
    }

    val filtered = uiState.filteredScheduleEvents
    if (filtered.isEmpty()) {
        item {
            val emptyTitle = if (uiState.selectedDate != null) {
                "No events on ${Formatters.formatDate(uiState.selectedDate)}"
            } else {
                "No scheduled events"
            }
            val emptySubtitle = if (uiState.searchQuery.isNotBlank() ||
                uiState.categoryFilter != null ||
                uiState.statusFilter != null
            ) {
                "Try clearing your active search or filters."
            } else if (canManage) {
                "Tap Schedule Event to add a government or private booking."
            } else {
                "Upcoming bookings for Balay Cadiznon will appear here."
            }
            EmptyStateCard(
                title = emptyTitle,
                subtitle = emptySubtitle,
                actionLabel = if (canManage) "Schedule Event" else null,
                onAction = if (canManage) onCreateEventClick else null
            )
        }
    } else {
        item {
            val headerText = if (uiState.selectedDate != null) {
                "Bookings on ${Formatters.formatFullDate(uiState.selectedDate)} (${filtered.size})"
            } else {
                "All Scheduled Bookings (${filtered.size})"
            }
            Text(
                text = headerText,
                style = MaterialTheme.typography.labelLarge,
                color = LocalStatusColors.current.mutedText,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        items(filtered, key = { it.id }) { event ->
            EventSummaryCard(
                event = event,
                onClick = { onEventClick(event.id) },
                showDate = uiState.selectedDate == null
            )
        }
    }
}

@Composable
private fun ScheduleHeader(
    venueName: String,
    currentMember: OfficeMember
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CgsoLogoBadge(
                size = 44.dp,
                cornerRadius = 11.dp,
                innerPadding = 3.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = venueName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "CGSO Events Schedule",
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalStatusColors.current.mutedText
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        MemberRoleBadge(role = currentMember.role)
        Spacer(modifier = Modifier.width(8.dp))
        ThemeToggleButton(size = 40.dp)
    }
}

@Composable
private fun ScheduleMetricsRow(uiState: ScheduleUiState) {
    val statusColors = LocalStatusColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SummaryMetricCard(
            label = "Upcoming",
            value = uiState.upcomingActiveCount.toString(),
            subtitle = "Active",
            modifier = Modifier.weight(1f)
        )
        SummaryMetricCard(
            label = "Government",
            value = uiState.governmentActiveCount.toString(),
            subtitle = "Official",
            valueColor = statusColors.government.content,
            modifier = Modifier.weight(1f)
        )
        SummaryMetricCard(
            label = "Private",
            value = uiState.privateActiveCount.toString(),
            subtitle = "Paid",
            valueColor = statusColors.privateEvent.content,
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonthCalendarCard(
    selectedMonth: YearMonth,
    selectedDate: LocalDate?,
    eventsByDate: Map<LocalDate, List<EventBooking>>,
    canManage: Boolean,
    onSelectDate: (LocalDate?) -> Unit,
    onChangeMonth: (Long) -> Unit,
    onResetToToday: () -> Unit,
    onCreateEventForDate: () -> Unit
) {
    val today = LocalDate.now()
    val statusColors = LocalStatusColors.current
    val firstDayOfMonth = selectedMonth.atDay(1)
    val daysInMonth = selectedMonth.lengthOfMonth()
    // Sunday = 0 .. Saturday = 6
    val leadingEmptyDays = if (firstDayOfMonth.dayOfWeek == DayOfWeek.SUNDAY) 0 else firstDayOfMonth.dayOfWeek.value
    val totalCells = leadingEmptyDays + daysInMonth
    val rows = (totalCells + 6) / 7

    val monthEvents = remember(selectedMonth, eventsByDate, daysInMonth) {
        (1..daysInMonth)
            .flatMap { day -> eventsByDate[selectedMonth.atDay(day)].orEmpty() }
            .distinctBy { it.id }
    }
    val monthGovCount = remember(monthEvents) { monthEvents.count { it.category == EventCategory.GOVERNMENT } }
    val monthPrivateCount = remember(monthEvents) { monthEvents.count { it.category == EventCategory.PRIVATE } }
    val monthTentativeCount = remember(monthEvents) { monthEvents.count { it.status == EventStatus.TENTATIVE } }

    SaaSCard(contentPadding = 12) {
        // Month navigation & quick actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onChangeMonth(-1) },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = AppIcons.ChevronLeft,
                        contentDescription = "Previous month",
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = Formatters.formatMonthYear(selectedMonth),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = { onChangeMonth(1) },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = AppIcons.ChevronRight,
                        contentDescription = "Next month",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectedDate != null) {
                    TextButton(
                        onClick = { onSelectDate(null) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Show All",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                if (selectedMonth != YearMonth.now() || selectedDate != today) {
                    TextButton(
                        onClick = {
                            if (selectedMonth != YearMonth.now()) {
                                onResetToToday()
                            } else {
                                onSelectDate(today)
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Today",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Monthly Booking Summary Strip
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val monthShort = selectedMonth.month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                Text(
                    text = if (monthEvents.isEmpty()) {
                        "No bookings in $monthShort"
                    } else {
                        "${monthEvents.size} booking${if (monthEvents.size == 1) "" else "s"} in $monthShort"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (monthEvents.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (monthGovCount > 0) {
                            LegendDot(color = statusColors.government.content, label = "$monthGovCount Gov")
                        }
                        if (monthPrivateCount > 0) {
                            LegendDot(color = statusColors.privateEvent.content, label = "$monthPrivateCount Priv")
                        }
                        if (monthTentativeCount > 0) {
                            LegendDot(color = statusColors.tentative.content, label = "$monthTentativeCount Tent.")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val weekdays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        Row(modifier = Modifier.fillMaxWidth()) {
            weekdays.forEachIndexed { index, day ->
                val isWeekend = index == 0 || index == 6
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isWeekend) statusColors.mutedText.copy(alpha = 0.78f) else statusColors.mutedText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val showEventTitles = maxWidth >= 480.dp
            val cellHeight = if (showEventTitles) 70.dp else 54.dp

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (row in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNumber = cellIndex - leadingEmptyDays + 1
                            if (dayNumber in 1..daysInMonth) {
                                val date = selectedMonth.atDay(dayNumber)
                                val dayEvents = eventsByDate[date].orEmpty()
                                val isSelected = selectedDate == date
                                val isToday = today == date

                                CalendarDayCell(
                                    dayNumber = dayNumber,
                                    dayEvents = dayEvents,
                                    isSelected = isSelected,
                                    isToday = isToday,
                                    showEventTitles = showEventTitles,
                                    cellHeight = cellHeight,
                                    onClick = { onSelectDate(date) },
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Selected Date Details Strip
        if (selectedDate != null) {
            val selectedDayEvents = eventsByDate[selectedDate].orEmpty()
            val govCount = selectedDayEvents.count { it.category == EventCategory.GOVERNMENT }
            val privCount = selectedDayEvents.count { it.category == EventCategory.PRIVATE }

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = Formatters.formatFullDate(selectedDate),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val summaryLine = if (selectedDayEvents.isEmpty()) {
                            "Available • No bookings on this date"
                        } else {
                            val parts = buildList {
                                if (govCount > 0) add("$govCount Gov")
                                if (privCount > 0) add("$privCount Private")
                            }.joinToString(", ")
                            val first = selectedDayEvents.first()
                            "${selectedDayEvents.size} booking${if (selectedDayEvents.size == 1) "" else "s"} ($parts) • ${first.title}"
                        }
                        Text(
                            text = summaryLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = statusColors.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (canManage) {
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onCreateEventForDate,
                            shape = RoundedCornerShape(9.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.Add,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Book",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = statusColors.cardBorder.copy(alpha = 0.7f))
        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            LegendDot(color = statusColors.government.content, label = "Government")
            LegendDot(color = statusColors.privateEvent.content, label = "Private")
            LegendDot(color = statusColors.tentative.content, label = "Tentative")
            Text(
                text = "Badge = Events",
                style = MaterialTheme.typography.labelSmall,
                color = statusColors.mutedText
            )
        }
    }
}

@Composable
private fun CalendarDayCell(
    dayNumber: Int,
    dayEvents: List<EventBooking>,
    isSelected: Boolean,
    isToday: Boolean,
    showEventTitles: Boolean,
    cellHeight: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColors = LocalStatusColors.current
    val hasEvents = dayEvents.isNotEmpty()
    val hasTentative = dayEvents.any { it.status == EventStatus.TENTATIVE }

    val cellBackground = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        hasEvents -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.surface
    }
    val cellBorderColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
        hasEvents -> statusColors.cardBorder
        else -> statusColors.cardBorder.copy(alpha = 0.45f)
    }

    Column(
        modifier = modifier
            .height(cellHeight)
            .clip(RoundedCornerShape(10.dp))
            .background(cellBackground)
            .border(
                width = if (isToday && !isSelected) 1.5.dp else 1.dp,
                color = cellBorderColor,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = if (showEventTitles) 6.dp else 4.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top row: Day number + Event count badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dayNumber.toString(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected || isToday || hasEvents) FontWeight.Bold else FontWeight.Medium
                ),
                color = when {
                    isSelected -> MaterialTheme.colorScheme.onPrimary
                    isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )

            if (hasEvents) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.24f)
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            }
                        )
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dayEvents.size.toString(),
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        }
                    )
                }
            }
        }

        // Bottom area: Event previews (Tablet) or Category bars + status (Phone)
        if (hasEvents) {
            if (showEventTitles) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    dayEvents.take(2).forEach { event ->
                        val catStyle = if (event.category == EventCategory.GOVERNMENT) {
                            statusColors.government
                        } else {
                            statusColors.privateEvent
                        }
                        val statusDotColor = if (event.status == EventStatus.TENTATIVE) {
                            statusColors.tentative.content
                        } else {
                            statusColors.confirmed.content
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f)
                                    } else {
                                        catStyle.container
                                    }
                                )
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.onPrimary else statusDotColor
                                    )
                            )
                            Text(
                                text = event.title,
                                fontSize = 9.5.sp,
                                lineHeight = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else catStyle.content,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (dayEvents.size > 2) {
                        Text(
                            text = "+${dayEvents.size - 2} more",
                            fontSize = 9.sp,
                            lineHeight = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                            } else {
                                statusColors.mutedText
                            },
                            maxLines = 1
                        )
                    }
                }
            } else {
                // Compact visual bars + tentative alert dot for phones
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        dayEvents.take(3).forEach { event ->
                            val barColor = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else if (event.category == EventCategory.GOVERNMENT) {
                                statusColors.government.content
                            } else {
                                statusColors.privateEvent.content
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(barColor)
                            )
                        }
                        if (hasTentative) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.onPrimary
                                        else statusColors.tentative.content
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(
    color: Color,
    label: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = LocalStatusColors.current.mutedText
        )
    }
}

@Composable
private fun ScheduleSearchAndFilters(
    uiState: ScheduleUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategoryFilter: (EventCategory?) -> Unit,
    onSelectStatusFilter: (EventStatus?) -> Unit,
    onClearDateFilter: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search event, organizer, or OR#…") },
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = AppIcons.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = AppIcons.Close,
                            contentDescription = "Clear search",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (uiState.selectedDate != null) {
                FilterChip(
                    selected = true,
                    onClick = onClearDateFilter,
                    label = { Text("${Formatters.formatShortDate(uiState.selectedDate)} ×") }
                )
            }
            FilterChip(
                selected = uiState.categoryFilter == null && uiState.statusFilter == null,
                onClick = {
                    onSelectCategoryFilter(null)
                    onSelectStatusFilter(null)
                },
                label = { Text("All") }
            )
            FilterChip(
                selected = uiState.categoryFilter == EventCategory.GOVERNMENT,
                onClick = {
                    onSelectCategoryFilter(
                        if (uiState.categoryFilter == EventCategory.GOVERNMENT) null else EventCategory.GOVERNMENT
                    )
                },
                label = { Text("Government") }
            )
            FilterChip(
                selected = uiState.categoryFilter == EventCategory.PRIVATE,
                onClick = {
                    onSelectCategoryFilter(
                        if (uiState.categoryFilter == EventCategory.PRIVATE) null else EventCategory.PRIVATE
                    )
                },
                label = { Text("Private") }
            )
            FilterChip(
                selected = uiState.statusFilter == EventStatus.CONFIRMED,
                onClick = {
                    onSelectStatusFilter(
                        if (uiState.statusFilter == EventStatus.CONFIRMED) null else EventStatus.CONFIRMED
                    )
                },
                label = { Text("Confirmed") }
            )
            FilterChip(
                selected = uiState.statusFilter == EventStatus.TENTATIVE,
                onClick = {
                    onSelectStatusFilter(
                        if (uiState.statusFilter == EventStatus.TENTATIVE) null else EventStatus.TENTATIVE
                    )
                },
                label = { Text("Tentative") }
            )
        }
    }
}

@Preview(name = "Tablet Landscape", widthDp = 1280, heightDp = 800, showBackground = true)
@Preview(name = "Tablet Portrait", widthDp = 800, heightDp = 1280, showBackground = true)
@Preview(name = "Phone", widthDp = 411, heightDp = 891, showBackground = true)
@Composable
private fun ScheduleScreenPreview() {
    val d1 = LocalDate.of(2026, 12, 21)
    val d2 = LocalDate.of(2026, 12, 22)
    val d3 = LocalDate.of(2026, 12, 24)
    val sampleEvents = listOf(
        EventBooking(
            id = "1",
            title = "City Budget Hearing",
            organizer = "City Budget Office",
            category = EventCategory.GOVERNMENT,
            status = EventStatus.CONFIRMED,
            paymentStatus = PaymentStatus.EXEMPT,
            startTime = Formatters.localDateTimeToTimestamp(d1, LocalTime.of(8, 0)),
            endTime = Formatters.localDateTimeToTimestamp(d1, LocalTime.of(12, 0))
        ),
        EventBooking(
            id = "2",
            title = "Dela Cruz Wedding Reception",
            organizer = "Dela Cruz Family",
            category = EventCategory.PRIVATE,
            status = EventStatus.CONFIRMED,
            paymentStatus = PaymentStatus.PARTIAL,
            amountDue = 15000.0,
            amountPaid = 5000.0,
            startTime = Formatters.localDateTimeToTimestamp(d1, LocalTime.of(14, 0)),
            endTime = Formatters.localDateTimeToTimestamp(d1, LocalTime.of(21, 0))
        ),
        EventBooking(
            id = "3",
            title = "DRRMO Quarterly Assembly",
            organizer = "CDRRMO Cadiz",
            category = EventCategory.GOVERNMENT,
            status = EventStatus.TENTATIVE,
            paymentStatus = PaymentStatus.EXEMPT,
            startTime = Formatters.localDateTimeToTimestamp(d1, LocalTime.of(18, 0)),
            endTime = Formatters.localDateTimeToTimestamp(d1, LocalTime.of(20, 0))
        ),
        EventBooking(
            id = "4",
            title = "Barangay Secretaries Summit",
            organizer = "DILG Cadiz",
            category = EventCategory.GOVERNMENT,
            status = EventStatus.CONFIRMED,
            paymentStatus = PaymentStatus.EXEMPT,
            startTime = Formatters.localDateTimeToTimestamp(d2, LocalTime.of(9, 0)),
            endTime = Formatters.localDateTimeToTimestamp(d2, LocalTime.of(16, 0))
        ),
        EventBooking(
            id = "5",
            title = "Reyes Anniversary Gala",
            organizer = "Reyes Family",
            category = EventCategory.PRIVATE,
            status = EventStatus.TENTATIVE,
            paymentStatus = PaymentStatus.UNPAID,
            amountDue = 15000.0,
            startTime = Formatters.localDateTimeToTimestamp(d3, LocalTime.of(17, 0)),
            endTime = Formatters.localDateTimeToTimestamp(d3, LocalTime.of(22, 0))
        )
    )
    BalayCadiznonEventsSchedulerTheme {
        ScheduleScreen(
            uiState = ScheduleUiState(
                isLoading = false,
                events = sampleEvents,
                selectedMonth = YearMonth.of(2026, 12),
                selectedDate = d1
            ),
            currentMember = OfficeMember(
                uid = "1",
                fullName = "CGSO Admin",
                email = "cgsocadiz@gmail.com",
                role = MemberRole.ADMIN,
                isActive = true
            ),
            onSelectDate = {},
            onChangeMonth = {},
            onResetToToday = {},
            onSearchQueryChange = {},
            onSelectCategoryFilter = {},
            onSelectStatusFilter = {},
            onEventClick = {},
            onCreateEventClick = {}
        )
    }
}
