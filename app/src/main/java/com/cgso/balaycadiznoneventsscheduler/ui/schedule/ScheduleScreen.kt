package com.cgso.balaycadiznoneventsscheduler.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cgso.balaycadiznoneventsscheduler.data.model.EventBooking
import com.cgso.balaycadiznoneventsscheduler.data.model.EventCategory
import com.cgso.balaycadiznoneventsscheduler.data.model.EventStatus
import com.cgso.balaycadiznoneventsscheduler.data.model.OfficeMember
import com.cgso.balaycadiznoneventsscheduler.ui.components.AppIcons
import com.cgso.balaycadiznoneventsscheduler.ui.components.CgsoLogoBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.ThemeToggleButton
import com.cgso.balaycadiznoneventsscheduler.ui.components.EmptyStateCard
import com.cgso.balaycadiznoneventsscheduler.ui.components.EventSummaryCard
import com.cgso.balaycadiznoneventsscheduler.ui.components.MemberRoleBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.SaaSCard
import com.cgso.balaycadiznoneventsscheduler.ui.components.SummaryMetricCard
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalStatusColors
import com.cgso.balaycadiznoneventsscheduler.util.Formatters
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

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
                    modifier = Modifier.weight(0.95f),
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
                        onSelectDate = onSelectDate,
                        onChangeMonth = onChangeMonth,
                        onResetToToday = onResetToToday
                    )
                }

                LazyColumn(
                    modifier = Modifier.weight(1.25f),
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
                        onSelectDate = onSelectDate,
                        onChangeMonth = onChangeMonth,
                        onResetToToday = onResetToToday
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
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onRetry) {
                        Text(
                            text = "Retry",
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

@Composable
private fun MonthCalendarCard(
    selectedMonth: YearMonth,
    selectedDate: LocalDate?,
    eventsByDate: Map<LocalDate, List<EventBooking>>,
    onSelectDate: (LocalDate?) -> Unit,
    onChangeMonth: (Long) -> Unit,
    onResetToToday: () -> Unit
) {
    val today = LocalDate.now()
    val statusColors = LocalStatusColors.current
    val firstDayOfMonth = selectedMonth.atDay(1)
    val daysInMonth = selectedMonth.lengthOfMonth()
    // Sunday = 0 .. Saturday = 6
    val leadingEmptyDays = if (firstDayOfMonth.dayOfWeek == DayOfWeek.SUNDAY) 0 else firstDayOfMonth.dayOfWeek.value
    val totalCells = leadingEmptyDays + daysInMonth
    val rows = (totalCells + 6) / 7

    SaaSCard(contentPadding = 12) {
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
                    style = MaterialTheme.typography.titleMedium,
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

            TextButton(onClick = onResetToToday) {
                Text(
                    text = if (selectedDate != null) "Show All" else "Today",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        val weekdays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        Row(modifier = Modifier.fillMaxWidth()) {
            weekdays.forEach { day ->
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColors.mutedText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        for (row in 0 until rows) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            ) {
                for (col in 0 until 7) {
                    val cellIndex = row * 7 + col
                    val dayNumber = cellIndex - leadingEmptyDays + 1
                    if (dayNumber in 1..daysInMonth) {
                        val date = selectedMonth.atDay(dayNumber)
                        val dayEvents = eventsByDate[date].orEmpty()
                        val isSelected = selectedDate == date
                        val isToday = today == date
                        val hasGov = dayEvents.any { it.category == EventCategory.GOVERNMENT }
                        val hasPrivate = dayEvents.any { it.category == EventCategory.PRIVATE }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .padding(horizontal = 2.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                )
                                .then(
                                    if (isToday && !isSelected) {
                                        Modifier.border(
                                            1.dp,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                            RoundedCornerShape(10.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { onSelectDate(date) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = dayNumber.toString(),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = if (isSelected || isToday || dayEvents.isNotEmpty()) {
                                            FontWeight.SemiBold
                                        } else {
                                            FontWeight.Normal
                                        }
                                    ),
                                    color = when {
                                        isSelected -> MaterialTheme.colorScheme.onPrimary
                                        isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                if (hasGov || hasPrivate) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        if (hasGov) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                        else statusColors.government.content
                                                    )
                                            )
                                        }
                                        if (hasPrivate) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                        else statusColors.privateEvent.content
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(color = statusColors.government.content, label = "Government")
            LegendDot(color = statusColors.privateEvent.content, label = "Private")
        }
    }
}

@Composable
private fun LegendDot(
    color: androidx.compose.ui.graphics.Color,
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
