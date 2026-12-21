package com.cgso.balaycadiznoneventsscheduler.ui.schedule

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cgso.balaycadiznoneventsscheduler.data.model.EventBooking
import com.cgso.balaycadiznoneventsscheduler.data.model.EventCategory
import com.cgso.balaycadiznoneventsscheduler.data.model.EventStatus
import com.cgso.balaycadiznoneventsscheduler.data.model.PaymentStatus
import com.cgso.balaycadiznoneventsscheduler.ui.components.AppIcons
import com.cgso.balaycadiznoneventsscheduler.ui.components.ConfirmModalDialog
import com.cgso.balaycadiznoneventsscheduler.ui.components.EventCategoryBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.EventStatusBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.PaymentStatusBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.SaaSCard
import com.cgso.balaycadiznoneventsscheduler.ui.payments.RecordPaymentDialog
import com.cgso.balaycadiznoneventsscheduler.ui.theme.BalayCadiznonEventsSchedulerTheme
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalStatusColors
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalUiScale
import com.cgso.balaycadiznoneventsscheduler.ui.theme.UiScale
import com.cgso.balaycadiznoneventsscheduler.util.Formatters
import com.google.firebase.Timestamp
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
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
    val uiScale = LocalUiScale.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(uiScale.dp(48.dp))
                    ) {
                        Icon(
                            imageVector = AppIcons.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(uiScale.iconDp(22.dp))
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
                        IconButton(
                            onClick = onEdit,
                            enabled = !isMutating,
                            modifier = Modifier.size(uiScale.dp(48.dp))
                        ) {
                            Icon(
                                imageVector = AppIcons.Edit,
                                contentDescription = "Edit booking",
                                modifier = Modifier.size(uiScale.iconDp(20.dp))
                            )
                        }
                        IconButton(
                            onClick = { showDeleteModal = true },
                            enabled = !isMutating,
                            modifier = Modifier.size(uiScale.dp(48.dp))
                        ) {
                            Icon(
                                imageVector = AppIcons.Delete,
                                contentDescription = "Delete booking",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(uiScale.iconDp(20.dp))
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
                    .padding(uiScale.dp(24.dp)),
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

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWide = maxWidth >= if (uiScale == UiScale.LARGE) 920.dp else 840.dp
            val isMedium = maxWidth >= 540.dp
            val useThreeColumnKpi = maxWidth >= if (uiScale == UiScale.LARGE) 480.dp else 420.dp

            if (isWide) {
                Row(
                    modifier = Modifier
                        .widthIn(max = uiScale.dp(1240.dp))
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = uiScale.dp(24.dp), vertical = uiScale.dp(16.dp)),
                    horizontalArrangement = Arrangement.spacedBy(uiScale.dp(20.dp)),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1.15f),
                        verticalArrangement = Arrangement.spacedBy(uiScale.dp(16.dp))
                    ) {
                        EventHeroOverviewCard(
                            event = event,
                            useWideTitle = true,
                            useTwoColumnMeta = true
                        )
                    }

                    Column(
                        modifier = Modifier.weight(0.85f),
                        verticalArrangement = Arrangement.spacedBy(uiScale.dp(16.dp))
                    ) {
                        PaymentTrackingCard(
                            event = event,
                            canManage = canManage,
                            isMutating = isMutating,
                            useThreeColumnKpi = true,
                            onRecordPaymentClick = { showPaymentModal = true }
                        )
                        if (canManage) {
                            BookingStatusActionsCard(
                                event = event,
                                isMutating = isMutating,
                                onUpdateStatus = onUpdateStatus,
                                onCancelClick = { showCancelModal = true }
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .widthIn(max = uiScale.dp(760.dp))
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = uiScale.dp(16.dp), vertical = uiScale.dp(12.dp)),
                    verticalArrangement = Arrangement.spacedBy(uiScale.dp(14.dp))
                ) {
                    EventHeroOverviewCard(
                        event = event,
                        useWideTitle = isMedium,
                        useTwoColumnMeta = isMedium
                    )
                    PaymentTrackingCard(
                        event = event,
                        canManage = canManage,
                        isMutating = isMutating,
                        useThreeColumnKpi = useThreeColumnKpi,
                        onRecordPaymentClick = { showPaymentModal = true }
                    )
                    if (canManage) {
                        BookingStatusActionsCard(
                            event = event,
                            isMutating = isMutating,
                            onUpdateStatus = onUpdateStatus,
                            onCancelClick = { showCancelModal = true }
                        )
                    }
                    Spacer(modifier = Modifier.height(uiScale.dp(16.dp)))
                }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EventHeroOverviewCard(
    event: EventBooking,
    useWideTitle: Boolean,
    useTwoColumnMeta: Boolean
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current
    val durationMinutes = remember(event.startTime, event.endTime) {
        Duration.between(event.startLocalDateTime(), event.endLocalDateTime())
            .toMinutes()
            .coerceAtLeast(0L)
            .toInt()
    }

    SaaSCard(contentPadding = if (useWideTitle) 20 else 16) {
        // Hierarchy 1: Status & Classification Badges
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(8.dp)),
            verticalArrangement = Arrangement.spacedBy(uiScale.dp(6.dp))
        ) {
            EventCategoryBadge(category = event.category)
            EventStatusBadge(status = event.status)
            PaymentStatusBadge(paymentStatus = event.paymentStatus)
        }

        Spacer(modifier = Modifier.height(uiScale.dp(14.dp)))

        // Hierarchy 2: Primary Event Title + Venue
        Text(
            text = event.title,
            style = if (useWideTitle) {
                MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
            } else {
                MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            },
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(uiScale.dp(6.dp)))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(6.dp))
        ) {
            Icon(
                imageVector = AppIcons.Building,
                contentDescription = null,
                tint = statusColors.mutedText,
                modifier = Modifier.size(uiScale.iconDp(16.dp))
            )
            Text(
                text = event.venueName,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = statusColors.mutedText
            )
        }

        Spacer(modifier = Modifier.height(uiScale.dp(16.dp)))

        // Hierarchy 3: Highlighted Schedule Banner
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = uiScale.dp(14.dp), vertical = uiScale.dp(12.dp)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(uiScale.dp(12.dp))
            ) {
                Box(
                    modifier = Modifier
                        .size(uiScale.dp(36.dp))
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AppIcons.Clock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(uiScale.iconDp(18.dp))
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Scheduled Date & Time",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(uiScale.dp(2.dp)))
                    Text(
                        text = Formatters.formatEventDateAndTime(event.startTime, event.endTime),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (durationMinutes > 0) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, statusColors.cardBorder)
                    ) {
                        Text(
                            text = ScheduleProjection.formatDuration(durationMinutes),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(
                                horizontal = uiScale.dp(10.dp),
                                vertical = uiScale.dp(4.dp)
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(uiScale.dp(14.dp)))

        // Hierarchy 4: Organizer & Contact Metadata Tiles
        val contactText = event.contactInfo.takeIf { it.isNotBlank() } ?: "Not provided"
        if (useTwoColumnMeta) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(uiScale.dp(12.dp))
            ) {
                DetailInfoTile(
                    icon = AppIcons.Team,
                    label = "Organizer / Client",
                    value = event.organizer,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                DetailInfoTile(
                    icon = AppIcons.Phone,
                    label = "Contact Info",
                    value = contactText,
                    isMutedValue = event.contactInfo.isBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(uiScale.dp(10.dp))) {
                DetailInfoTile(
                    icon = AppIcons.Team,
                    label = "Organizer / Client",
                    value = event.organizer
                )
                DetailInfoTile(
                    icon = AppIcons.Phone,
                    label = "Contact Info",
                    value = contactText,
                    isMutedValue = event.contactInfo.isBlank()
                )
            }
        }

        // Hierarchy 5: Notes / Remarks
        if (event.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(uiScale.dp(14.dp)))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, statusColors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(uiScale.dp(14.dp))) {
                    Text(
                        text = "Notes & Setup Remarks",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = statusColors.mutedText
                    )
                    Spacer(modifier = Modifier.height(uiScale.dp(4.dp)))
                    Text(
                        text = event.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentTrackingCard(
    event: EventBooking,
    canManage: Boolean,
    isMutating: Boolean,
    useThreeColumnKpi: Boolean,
    onRecordPaymentClick: () -> Unit
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current
    val balanceColor = if (event.balanceDue > 0.0) {
        statusColors.unpaid.content
    } else {
        statusColors.paid.content
    }

    SaaSCard(contentPadding = 18) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Payment Tracking",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            PaymentStatusBadge(paymentStatus = event.paymentStatus)
        }

        Spacer(modifier = Modifier.height(uiScale.dp(14.dp)))

        if (useThreeColumnKpi) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(uiScale.dp(10.dp))
            ) {
                FinancialKpiTile(
                    label = "Amount Due",
                    value = Formatters.formatPesoDetailed(event.amountDue),
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                FinancialKpiTile(
                    label = "Amount Paid",
                    value = Formatters.formatPesoDetailed(event.amountPaid),
                    valueColor = statusColors.paid.content,
                    modifier = Modifier.weight(1f)
                )
                FinancialKpiTile(
                    label = "Balance Due",
                    value = Formatters.formatPesoDetailed(event.balanceDue),
                    valueColor = balanceColor,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(uiScale.dp(8.dp))) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(uiScale.dp(8.dp))
                ) {
                    FinancialKpiTile(
                        label = "Amount Due",
                        value = Formatters.formatPesoDetailed(event.amountDue),
                        valueColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    FinancialKpiTile(
                        label = "Amount Paid",
                        value = Formatters.formatPesoDetailed(event.amountPaid),
                        valueColor = statusColors.paid.content,
                        modifier = Modifier.weight(1f)
                    )
                }
                FinancialKpiTile(
                    label = "Remaining Balance",
                    value = Formatters.formatPesoDetailed(event.balanceDue),
                    valueColor = balanceColor,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (event.amountDue > 0.0 && event.paymentStatus != PaymentStatus.EXEMPT && event.paymentStatus != PaymentStatus.WAIVED) {
            val fraction = (event.amountPaid / event.amountDue).toFloat().coerceIn(0f, 1f)
            val percent = (fraction * 100f).toInt()
            Spacer(modifier = Modifier.height(uiScale.dp(12.dp)))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Collection progress",
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColors.mutedText
                )
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(uiScale.dp(5.dp)))
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(uiScale.dp(6.dp))
                    .clip(RoundedCornerShape(999.dp)),
                color = if (fraction >= 1f) statusColors.paid.content else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(uiScale.dp(12.dp)))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(10.dp))
        ) {
            ReceiptFieldTile(
                label = "Official Receipt #",
                value = event.orNumber?.takeIf { it.isNotBlank() } ?: "Not recorded",
                isMutedValue = event.orNumber.isNullOrBlank(),
                modifier = Modifier.weight(1f)
            )
            ReceiptFieldTile(
                label = "Payment Date",
                value = event.paymentDate?.let { Formatters.formatTimestampDate(it) } ?: "—",
                isMutedValue = event.paymentDate == null,
                modifier = Modifier.weight(1f)
            )
        }

        if (canManage) {
            Spacer(modifier = Modifier.height(uiScale.dp(16.dp)))
            Button(
                onClick = onRecordPaymentClick,
                enabled = !isMutating,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = uiScale.dp(44.dp))
            ) {
                Icon(
                    imageVector = AppIcons.Payments,
                    contentDescription = null,
                    modifier = Modifier.size(uiScale.iconDp(18.dp))
                )
                Spacer(modifier = Modifier.width(uiScale.dp(8.dp)))
                Text("Record / Update Payment")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookingStatusActionsCard(
    event: EventBooking,
    isMutating: Boolean,
    onUpdateStatus: (EventBooking, EventStatus) -> Unit,
    onCancelClick: () -> Unit
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current

    SaaSCard(contentPadding = 18) {
        Text(
            text = "Booking Status Actions",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(uiScale.dp(2.dp)))
        Text(
            text = "Update reservation confirmation or free this time slot.",
            style = MaterialTheme.typography.bodySmall,
            color = statusColors.mutedText
        )
        Spacer(modifier = Modifier.height(uiScale.dp(12.dp)))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(8.dp)),
            verticalArrangement = Arrangement.spacedBy(uiScale.dp(8.dp))
        ) {
            if (event.status != EventStatus.CONFIRMED) {
                Button(
                    onClick = { onUpdateStatus(event, EventStatus.CONFIRMED) },
                    enabled = !isMutating,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = uiScale.dp(42.dp))
                ) {
                    Text("Confirm Booking")
                }
            }
            if (event.status != EventStatus.TENTATIVE) {
                OutlinedButton(
                    onClick = { onUpdateStatus(event, EventStatus.TENTATIVE) },
                    enabled = !isMutating,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = uiScale.dp(42.dp))
                ) {
                    Text("Mark Tentative")
                }
            }
            if (event.status != EventStatus.CANCELLED) {
                OutlinedButton(
                    onClick = onCancelClick,
                    enabled = !isMutating,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.heightIn(min = uiScale.dp(42.dp))
                ) {
                    Text("Cancel Event")
                }
            }
        }
    }
}

@Composable
private fun DetailInfoTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    isMutedValue: Boolean = false
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, statusColors.cardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(uiScale.dp(12.dp)),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(10.dp))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = statusColors.mutedText,
                modifier = Modifier
                    .padding(top = uiScale.dp(2.dp))
                    .size(uiScale.iconDp(16.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColors.mutedText
                )
                Spacer(modifier = Modifier.height(uiScale.dp(2.dp)))
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isMutedValue) FontWeight.Normal else FontWeight.Medium
                    ),
                    color = if (isMutedValue) statusColors.mutedText else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun FinancialKpiTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
        border = BorderStroke(1.dp, statusColors.cardBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = uiScale.dp(10.dp), vertical = uiScale.dp(10.dp))) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = statusColors.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(uiScale.dp(3.dp)))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ReceiptFieldTile(
    label: String,
    value: String,
    isMutedValue: Boolean,
    modifier: Modifier = Modifier
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, statusColors.cardBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = uiScale.dp(10.dp), vertical = uiScale.dp(8.dp))) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = statusColors.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(uiScale.dp(2.dp)))
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = if (isMutedValue) statusColors.mutedText else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun previewDetailEvent(): EventBooking {
    val date = LocalDate.of(2026, 12, 21)
    return EventBooking(
        id = "evt-1",
        title = "Dela Cruz – Santos Wedding Reception",
        organizer = "Atty. Marco Dela Cruz & Family",
        contactInfo = "0917 555 0198 / marco.delacruz@email.com",
        category = EventCategory.PRIVATE,
        status = EventStatus.TENTATIVE,
        paymentStatus = PaymentStatus.PARTIAL,
        amountDue = 15000.0,
        amountPaid = 5000.0,
        orNumber = "CGSO-2026-0412",
        notes = "Requesting access at 12:30 PM for stage floral setup, 180 banquet chairs, and sound system test.",
        startTime = Formatters.localDateTimeToTimestamp(date, LocalTime.of(14, 0)),
        endTime = Formatters.localDateTimeToTimestamp(date, LocalTime.of(21, 0))
    )
}

@Preview(name = "Detail Tablet Landscape Light", widthDp = 1280, heightDp = 800, showBackground = true)
@Preview(name = "Detail Tablet Landscape Dark", widthDp = 1280, heightDp = 800, showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Detail Phone", widthDp = 411, heightDp = 891, showBackground = true)
@Composable
private fun EventDetailScreenPreview() {
    BalayCadiznonEventsSchedulerTheme {
        EventDetailScreen(
            event = previewDetailEvent(),
            canManage = true,
            isMutating = false,
            onBack = {},
            onEdit = {},
            onUpdateStatus = { _, _ -> },
            onRecordPayment = { _, _, _, _, _, _, _ -> },
            onDelete = {}
        )
    }
}

@Preview(name = "Detail Tablet Landscape Large", widthDp = 1280, heightDp = 800, showBackground = true)
@Preview(name = "Detail Phone Large", widthDp = 411, heightDp = 891, showBackground = true)
@Composable
private fun EventDetailScreenLargePreview() {
    BalayCadiznonEventsSchedulerTheme(uiScale = UiScale.LARGE) {
        EventDetailScreen(
            event = previewDetailEvent(),
            canManage = true,
            isMutating = false,
            onBack = {},
            onEdit = {},
            onUpdateStatus = { _, _ -> },
            onRecordPayment = { _, _, _, _, _, _, _ -> },
            onDelete = {}
        )
    }
}
