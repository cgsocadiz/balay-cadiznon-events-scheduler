package com.cgso.balaycadiznoneventsscheduler.ui.payments

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cgso.balaycadiznoneventsscheduler.data.model.EventBooking
import com.cgso.balaycadiznoneventsscheduler.data.model.PaymentStatus
import com.cgso.balaycadiznoneventsscheduler.ui.components.EmptyStateCard
import com.cgso.balaycadiznoneventsscheduler.ui.components.EventCategoryBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.PaymentStatusBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.SaaSCard
import com.cgso.balaycadiznoneventsscheduler.ui.components.SummaryMetricCard
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.PaymentFilter
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.ScheduleUiState
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalStatusColors
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalUiScale
import com.cgso.balaycadiznoneventsscheduler.util.Formatters
import com.google.firebase.Timestamp

@Composable
fun PaymentsScreen(
    uiState: ScheduleUiState,
    canManage: Boolean,
    onSelectPaymentFilter: (PaymentFilter) -> Unit,
    onEventClick: (String) -> Unit,
    onRecordPayment: (
        EventBooking,
        Double,
        Double,
        PaymentStatus,
        String?,
        Timestamp?,
        () -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var activePaymentEvent by remember { mutableStateOf<EventBooking?>(null) }
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = uiScale.dp(880.dp))
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = uiScale.dp(16.dp),
                end = uiScale.dp(16.dp),
                top = uiScale.dp(12.dp),
                bottom = uiScale.dp(96.dp)
            ),
            verticalArrangement = Arrangement.spacedBy(uiScale.dp(12.dp))
        ) {
            item {
                Column {
                    Text(
                        text = "Payment Tracker",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Track private booking collections, balances & OR numbers",
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColors.mutedText
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(uiScale.dp(10.dp))
                ) {
                    SummaryMetricCard(
                        label = "Collected",
                        value = Formatters.formatPeso(uiState.totalCollected),
                        subtitle = "Active events",
                        valueColor = statusColors.paid.content,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricCard(
                        label = "Balance Due",
                        value = Formatters.formatPeso(uiState.totalOutstandingBalance),
                        subtitle = "${uiState.pendingPaymentsCount} pending",
                        valueColor = if (uiState.totalOutstandingBalance > 0) {
                            statusColors.unpaid.content
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(uiScale.dp(8.dp))
                ) {
                    PaymentFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = uiState.paymentFilter == filter,
                            onClick = { onSelectPaymentFilter(filter) },
                            label = { Text(filter.label) },
                            modifier = Modifier.heightIn(min = uiScale.dp(34.dp))
                        )
                    }
                }
            }

            val items = uiState.filteredPaymentEvents
            if (items.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No payment records found",
                        subtitle = "Bookings matching \"${uiState.paymentFilter.label}\" will appear here."
                    )
                }
            } else {
                items(items, key = { it.id }) { event ->
                    PaymentLedgerCard(
                        event = event,
                        canManage = canManage,
                        onOpenDetails = { onEventClick(event.id) },
                        onRecordPaymentClick = { activePaymentEvent = event }
                    )
                }
            }
        }
    }

    activePaymentEvent?.let { target ->
        RecordPaymentDialog(
            event = target,
            isSaving = uiState.isMutating,
            onSave = { due, paid, status, orNo, date ->
                onRecordPayment(target, due, paid, status, orNo, date) {
                    activePaymentEvent = null
                }
            },
            onDismiss = { activePaymentEvent = null }
        )
    }
}

@Composable
private fun PaymentLedgerCard(
    event: EventBooking,
    canManage: Boolean,
    onOpenDetails: () -> Unit,
    onRecordPaymentClick: () -> Unit
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current

    SaaSCard(onClick = onOpenDetails, contentPadding = 14) {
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(uiScale.dp(2.dp)))
                Text(
                    text = "${event.organizer} • ${Formatters.formatTimestampDate(event.startTime)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(uiScale.dp(8.dp)))
            PaymentStatusBadge(paymentStatus = event.paymentStatus)
        }

        Spacer(modifier = Modifier.height(uiScale.dp(10.dp)))
        HorizontalDivider(color = statusColors.cardBorder)
        Spacer(modifier = Modifier.height(uiScale.dp(10.dp)))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Paid / Due",
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColors.mutedText
                )
                Text(
                    text = "${Formatters.formatPeso(event.amountPaid)} / ${Formatters.formatPeso(event.amountDue)}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (!event.orNumber.isNullOrBlank()) "OR# ${event.orNumber}" else "Balance",
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColors.mutedText
                )
                Text(
                    text = if (event.balanceDue > 0) {
                        Formatters.formatPeso(event.balanceDue)
                    } else {
                        "Settled"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (event.balanceDue > 0) statusColors.unpaid.content else statusColors.paid.content
                )
            }
        }

        Spacer(modifier = Modifier.height(uiScale.dp(10.dp)))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EventCategoryBadge(category = event.category)

            if (canManage) {
                OutlinedButton(
                    onClick = onRecordPaymentClick,
                    shape = RoundedCornerShape(9.dp),
                    contentPadding = PaddingValues(
                        horizontal = uiScale.dp(12.dp),
                        vertical = uiScale.dp(4.dp)
                    ),
                    modifier = Modifier.heightIn(min = uiScale.dp(38.dp))
                ) {
                    Text(
                        text = if (event.paymentStatus.requiresCollection) "Record Payment" else "Update",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
