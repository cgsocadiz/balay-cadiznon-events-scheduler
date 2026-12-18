package com.cgso.balaycadiznoneventsscheduler.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cgso.balaycadiznoneventsscheduler.data.model.EventBooking
import com.cgso.balaycadiznoneventsscheduler.data.model.EventStatus
import com.cgso.balaycadiznoneventsscheduler.data.model.PaymentStatus
import com.cgso.balaycadiznoneventsscheduler.ui.components.AppIcons
import com.cgso.balaycadiznoneventsscheduler.ui.components.ConfirmModalDialog
import com.cgso.balaycadiznoneventsscheduler.ui.components.EventCategoryBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.EventStatusBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.PaymentStatusBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.SaaSCard
import com.cgso.balaycadiznoneventsscheduler.ui.payments.RecordPaymentDialog
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalStatusColors
import com.cgso.balaycadiznoneventsscheduler.util.Formatters
import com.google.firebase.Timestamp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EventDetailScreen(
    event: EventBooking?,
    canManage: Boolean,
    isMutating: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onUpdateStatus: (EventBooking, EventStatus) -> Unit,
    onRecordPayment: (
        EventBooking,
        Double,
        Double,
        PaymentStatus,
        String?,
        Timestamp?,
        () -> Unit
    ) -> Unit,
    onDelete: (String) -> Unit
) {
    var showPaymentModal by remember { mutableStateOf(false) }
    var showCancelModal by remember { mutableStateOf(false) }
    var showDeleteModal by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = AppIcons.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                title = {
                    Text(
                        text = "Booking Details",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = {
                    if (canManage && event != null) {
                        IconButton(onClick = onEdit, enabled = !isMutating) {
                            Icon(
                                imageVector = AppIcons.Edit,
                                contentDescription = "Edit booking",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = { showDeleteModal = true }, enabled = !isMutating) {
                            Icon(
                                imageVector = AppIcons.Delete,
                                contentDescription = "Delete booking",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (event == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "This event booking is no longer available.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalStatusColors.current.mutedText
                )
            }
            return@Scaffold
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Card
                SaaSCard {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        EventCategoryBadge(category = event.category)
                        EventStatusBadge(status = event.status)
                        PaymentStatusBadge(paymentStatus = event.paymentStatus)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = event.venueName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = LocalStatusColors.current.mutedText
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = LocalStatusColors.current.cardBorder)
                    Spacer(modifier = Modifier.height(14.dp))

                    DetailRow(
                        label = "Schedule",
                        value = Formatters.formatEventDateAndTime(event.startTime, event.endTime)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    DetailRow(
                        label = "Organizer / Client",
                        value = event.organizer
                    )
                    if (event.contactInfo.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        DetailRow(
                            label = "Contact Info",
                            value = event.contactInfo
                        )
                    }
                    if (event.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        DetailRow(
                            label = "Notes",
                            value = event.notes
                        )
                    }
                }

                // Payment Ledger Card
                SaaSCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Payment Tracking",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        PaymentStatusBadge(paymentStatus = event.paymentStatus)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Amount Due",
                                style = MaterialTheme.typography.labelSmall,
                                color = LocalStatusColors.current.mutedText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = Formatters.formatPesoDetailed(event.amountDue),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Amount Paid",
                                style = MaterialTheme.typography.labelSmall,
                                color = LocalStatusColors.current.mutedText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = Formatters.formatPesoDetailed(event.amountPaid),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = LocalStatusColors.current.paid.content
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = LocalStatusColors.current.cardBorder)
                    Spacer(modifier = Modifier.height(12.dp))

                    DetailRow(
                        label = "Remaining Balance",
                        value = Formatters.formatPesoDetailed(event.balanceDue)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    DetailRow(
                        label = "Official Receipt #",
                        value = event.orNumber?.takeIf { it.isNotBlank() } ?: "Not recorded"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    DetailRow(
                        label = "Payment Date",
                        value = event.paymentDate?.let { Formatters.formatTimestampDate(it) } ?: "—"
                    )

                    if (canManage) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { showPaymentModal = true },
                            enabled = !isMutating,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = AppIcons.Payments,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Record / Update Payment")
                        }
                    }
                }

                // Manager Quick Status Actions
                if (canManage) {
                    SaaSCard {
                        Text(
                            text = "Booking Status Actions",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (event.status != EventStatus.CONFIRMED) {
                                Button(
                                    onClick = { onUpdateStatus(event, EventStatus.CONFIRMED) },
                                    enabled = !isMutating,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Confirm Booking")
                                }
                            }
                            if (event.status != EventStatus.TENTATIVE) {
                                OutlinedButton(
                                    onClick = { onUpdateStatus(event, EventStatus.TENTATIVE) },
                                    enabled = !isMutating,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Mark Tentative")
                                }
                            }
                            if (event.status != EventStatus.CANCELLED) {
                                OutlinedButton(
                                    onClick = { showCancelModal = true },
                                    enabled = !isMutating,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "Cancel Event",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showPaymentModal && event != null) {
        RecordPaymentDialog(
            event = event,
            isSaving = isMutating,
            onSave = { due, paid, status, orNo, date ->
                onRecordPayment(event, due, paid, status, orNo, date) {
                    showPaymentModal = false
                }
            },
            onDismiss = { showPaymentModal = false }
        )
    }

    if (showCancelModal && event != null) {
        ConfirmModalDialog(
            title = "Cancel Event Booking?",
            message = "Mark \"${event.title}\" as Cancelled? The date slot will be freed for other bookings.",
            confirmLabel = "Cancel Event",
            isDestructive = true,
            onConfirm = {
                showCancelModal = false
                onUpdateStatus(event, EventStatus.CANCELLED)
            },
            onDismiss = { showCancelModal = false }
        )
    }

    if (showDeleteModal && event != null) {
        ConfirmModalDialog(
            title = "Delete Booking Permanently?",
            message = "Remove \"${event.title}\" from Balay Cadiznon's records? This action cannot be undone.",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                showDeleteModal = false
                onDelete(event.id)
            },
            onDismiss = { showDeleteModal = false }
        )
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = LocalStatusColors.current.mutedText
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
