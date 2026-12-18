package com.cgso.balaycadiznoneventsscheduler.ui.schedule

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.cgso.balaycadiznoneventsscheduler.data.model.EventBooking
import com.cgso.balaycadiznoneventsscheduler.data.model.EventCategory
import com.cgso.balaycadiznoneventsscheduler.data.model.EventStatus
import com.cgso.balaycadiznoneventsscheduler.data.model.PaymentStatus
import com.cgso.balaycadiznoneventsscheduler.data.model.Venue
import com.cgso.balaycadiznoneventsscheduler.ui.components.AppIcons
import com.cgso.balaycadiznoneventsscheduler.ui.components.ConfirmModalDialog
import com.cgso.balaycadiznoneventsscheduler.ui.components.DatePickerModal
import com.cgso.balaycadiznoneventsscheduler.ui.components.SaaSCard
import com.cgso.balaycadiznoneventsscheduler.ui.components.TimePickerModal
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalStatusColors
import com.cgso.balaycadiznoneventsscheduler.util.Formatters
import com.google.firebase.Timestamp
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EventFormScreen(
    existingEvent: EventBooking?,
    venue: Venue,
    initialDate: LocalDate?,
    isSaving: Boolean,
    findConflicts: (venueId: String, start: Timestamp, end: Timestamp, excludeId: String?) -> List<EventBooking>,
    onSave: (EventBooking) -> Unit,
    onBack: () -> Unit
) {
    val isEditing = existingEvent != null
    val defaultDate = existingEvent?.startLocalDate() ?: initialDate ?: LocalDate.now()
    val defaultEndDate = existingEvent?.endLocalDateTime()?.toLocalDate() ?: defaultDate
    val defaultStartTime = existingEvent?.startLocalDateTime()?.toLocalTime() ?: LocalTime.of(8, 0)
    val defaultEndTime = existingEvent?.endLocalDateTime()?.toLocalTime() ?: LocalTime.of(17, 0)

    var title by remember(existingEvent?.id) { mutableStateOf(existingEvent?.title.orEmpty()) }
    var organizer by remember(existingEvent?.id) { mutableStateOf(existingEvent?.organizer.orEmpty()) }
    var contactInfo by remember(existingEvent?.id) { mutableStateOf(existingEvent?.contactInfo.orEmpty()) }
    var category by remember(existingEvent?.id) { mutableStateOf(existingEvent?.category ?: EventCategory.GOVERNMENT) }
    var status by remember(existingEvent?.id) { mutableStateOf(existingEvent?.status ?: EventStatus.CONFIRMED) }
    var paymentStatus by remember(existingEvent?.id) {
        mutableStateOf(existingEvent?.paymentStatus ?: PaymentStatus.EXEMPT)
    }
    var amountDueText by remember(existingEvent?.id) {
        mutableStateOf(
            existingEvent?.amountDue?.takeIf { it > 0 }?.toBigDecimal()?.stripTrailingZeros()?.toPlainString() ?: "0"
        )
    }
    var amountPaidText by remember(existingEvent?.id) {
        mutableStateOf(
            existingEvent?.amountPaid?.takeIf { it > 0 }?.toBigDecimal()?.stripTrailingZeros()?.toPlainString() ?: "0"
        )
    }
    var orNumber by remember(existingEvent?.id) { mutableStateOf(existingEvent?.orNumber.orEmpty()) }
    var notes by remember(existingEvent?.id) { mutableStateOf(existingEvent?.notes.orEmpty()) }

    var startDate by remember(existingEvent?.id) { mutableStateOf(defaultDate) }
    var startTime by remember(existingEvent?.id) { mutableStateOf(defaultStartTime) }
    var endDate by remember(existingEvent?.id) { mutableStateOf(defaultEndDate) }
    var endTime by remember(existingEvent?.id) { mutableStateOf(defaultEndTime) }

    var activePicker by remember { mutableStateOf<String?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var pendingSaveWithConflict by remember { mutableStateOf<EventBooking?>(null) }

    val startTs = remember(startDate, startTime) {
        Formatters.localDateTimeToTimestamp(startDate, startTime)
    }
    val endTs = remember(endDate, endTime) {
        Formatters.localDateTimeToTimestamp(endDate, endTime)
    }
    val conflicts = remember(venue.id, startTs, endTs, existingEvent?.id) {
        if (endTs.seconds > startTs.seconds) {
            findConflicts(venue.id, startTs, endTs, existingEvent?.id)
        } else {
            emptyList()
        }
    }

    fun buildBookingOrError(): EventBooking? {
        if (title.trim().isEmpty()) {
            validationError = "Please enter an event title."
            return null
        }
        if (organizer.trim().isEmpty()) {
            validationError = "Please enter the organizer, office, or client name."
            return null
        }
        if (endTs.seconds <= startTs.seconds) {
            validationError = "End date & time must be after the start date & time."
            return null
        }
        val due = amountDueText.toDoubleOrNull() ?: 0.0
        val paid = amountPaidText.toDoubleOrNull() ?: 0.0
        if (due < 0 || paid < 0) {
            validationError = "Payment amounts cannot be negative."
            return null
        }
        val paymentDateTs = when {
            paid > 0.0 && existingEvent?.paymentDate != null -> existingEvent.paymentDate
            paid > 0.0 -> Timestamp.now()
            else -> null
        }
        validationError = null
        return EventBooking(
            id = existingEvent?.id.orEmpty(),
            venueId = existingEvent?.venueId?.ifBlank { venue.id } ?: venue.id,
            venueName = existingEvent?.venueName?.ifBlank { venue.name } ?: venue.name,
            title = title.trim(),
            organizer = organizer.trim(),
            contactInfo = contactInfo.trim(),
            category = category,
            status = status,
            paymentStatus = paymentStatus,
            amountDue = due,
            amountPaid = paid,
            orNumber = orNumber.trim().takeIf { it.isNotEmpty() },
            paymentDate = paymentDateTs,
            startTime = startTs,
            endTime = endTs,
            notes = notes.trim(),
            createdBy = existingEvent?.createdBy.orEmpty(),
            createdAt = existingEvent?.createdAt ?: Timestamp.now(),
            updatedAt = Timestamp.now()
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !isSaving) {
                        Icon(
                            imageVector = AppIcons.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                title = {
                    Text(
                        text = if (isEditing) "Edit Event" else "Schedule Event",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .imePadding(),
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
                // Basic Event Info
                SaaSCard {
                    Text(
                        text = "Event Information",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; validationError = null },
                        label = { Text("Event Title *") },
                        placeholder = { Text("e.g. City Budget Hearing / Wedding Reception") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = organizer,
                        onValueChange = { organizer = it; validationError = null },
                        label = { Text("Organizer / Office / Client *") },
                        placeholder = { Text("e.g. City Mayor's Office or Dela Cruz Family") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = contactInfo,
                        onValueChange = { contactInfo = it },
                        label = { Text("Contact Info (Phone / Email)") },
                        placeholder = { Text("e.g. 0917-123-4567") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Event Category",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EventCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = {
                                    category = cat
                                    if (cat == EventCategory.GOVERNMENT) {
                                        paymentStatus = PaymentStatus.EXEMPT
                                        amountDueText = "0"
                                        amountPaidText = "0"
                                    } else if (cat == EventCategory.PRIVATE) {
                                        if ((amountDueText.toDoubleOrNull() ?: 0.0) <= 0.0 && venue.defaultRate > 0.0) {
                                            amountDueText = venue.defaultRate.toBigDecimal().stripTrailingZeros().toPlainString()
                                        }
                                        if (paymentStatus == PaymentStatus.EXEMPT) {
                                            paymentStatus = PaymentStatus.UNPAID
                                        }
                                    }
                                },
                                label = { Text(cat.label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Booking Status",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EventStatus.entries.forEach { st ->
                            FilterChip(
                                selected = status == st,
                                onClick = { status = st },
                                label = { Text(st.label) }
                            )
                        }
                    }
                }

                // Date & Time Card
                SaaSCard {
                    Text(
                        text = "Schedule (${venue.name})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Start",
                        style = MaterialTheme.typography.labelMedium,
                        color = LocalStatusColors.current.mutedText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { activePicker = "startDate" },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1.2f)
                        ) {
                            Text(Formatters.formatDate(startDate))
                        }
                        OutlinedButton(
                            onClick = { activePicker = "startTime" },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(Formatters.formatTime(startTime))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "End",
                        style = MaterialTheme.typography.labelMedium,
                        color = LocalStatusColors.current.mutedText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { activePicker = "endDate" },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1.2f)
                        ) {
                            Text(Formatters.formatDate(endDate))
                        }
                        OutlinedButton(
                            onClick = { activePicker = "endTime" },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(Formatters.formatTime(endTime))
                        }
                    }

                    if (conflicts.isNotEmpty() && status != EventStatus.CANCELLED) {
                        Spacer(modifier = Modifier.height(12.dp))
                        val warnStyle = LocalStatusColors.current.tentative
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = warnStyle.container,
                            border = BorderStroke(1.dp, warnStyle.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = AppIcons.Warning,
                                    contentDescription = null,
                                    tint = warnStyle.content,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Schedule Conflict Detected (${conflicts.size})",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = warnStyle.content
                                    )
                                    conflicts.take(2).forEach { conflict ->
                                        Text(
                                            text = "• ${conflict.title} (${Formatters.formatEventTimeRange(conflict.startTime, conflict.endTime)})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = warnStyle.content
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Payment Details Card
                SaaSCard {
                    Text(
                        text = "Payment Details",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (category == EventCategory.GOVERNMENT) {
                            "Official government events are exempt by default."
                        } else {
                            "Default Balay Cadiznon rate: ${Formatters.formatPeso(venue.defaultRate)}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalStatusColors.current.mutedText
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PaymentStatus.entries.forEach { pStatus ->
                            FilterChip(
                                selected = paymentStatus == pStatus,
                                onClick = {
                                    paymentStatus = pStatus
                                    val due = amountDueText.toDoubleOrNull() ?: 0.0
                                    when (pStatus) {
                                        PaymentStatus.EXEMPT, PaymentStatus.WAIVED -> {
                                            amountDueText = "0"
                                            amountPaidText = "0"
                                        }
                                        PaymentStatus.PAID -> {
                                            if (due > 0.0) {
                                                amountPaidText = due.toBigDecimal().stripTrailingZeros().toPlainString()
                                            }
                                        }
                                        PaymentStatus.UNPAID -> {
                                            amountPaidText = "0"
                                        }
                                        PaymentStatus.PARTIAL -> Unit
                                    }
                                },
                                label = { Text(pStatus.label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = amountDueText,
                            onValueChange = { input ->
                                if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                    amountDueText = input
                                }
                            },
                            label = { Text("Amount Due (₱)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = amountPaidText,
                            onValueChange = { input ->
                                if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                    amountPaidText = input
                                    val due = amountDueText.toDoubleOrNull() ?: 0.0
                                    val paid = input.toDoubleOrNull() ?: 0.0
                                    if (paid > 0.0) {
                                        paymentStatus = if (due > 0.0 && paid >= due) {
                                            PaymentStatus.PAID
                                        } else {
                                            PaymentStatus.PARTIAL
                                        }
                                    }
                                }
                            },
                            label = { Text("Amount Paid (₱)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = orNumber,
                        onValueChange = { orNumber = it },
                        label = { Text("Official Receipt # (Optional)") },
                        placeholder = { Text("e.g. OR-2026-0412") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Notes
                SaaSCard {
                    Text(
                        text = "Additional Notes",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = { Text("Sound system, chairs/tables setup, remarks…") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (!validationError.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = validationError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        val booking = buildBookingOrError() ?: return@Button
                        if (conflicts.isNotEmpty() && booking.status != EventStatus.CANCELLED) {
                            pendingSaveWithConflict = booking
                        } else {
                            onSave(booking)
                        }
                    },
                    enabled = !isSaving,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(
                            text = if (isEditing) "Save Changes" else "Save Event Booking",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    when (activePicker) {
        "startDate" -> DatePickerModal(
            initialDate = startDate,
            onDateSelected = { picked ->
                startDate = picked
                if (endDate.isBefore(picked)) {
                    endDate = picked
                }
                activePicker = null
            },
            onDismiss = { activePicker = null }
        )
        "endDate" -> DatePickerModal(
            initialDate = endDate,
            onDateSelected = { picked ->
                endDate = picked
                activePicker = null
            },
            onDismiss = { activePicker = null }
        )
        "startTime" -> TimePickerModal(
            title = "Start Time",
            initialTime = startTime,
            onTimeSelected = { picked ->
                startTime = picked
                if (startDate == endDate && !endTime.isAfter(picked)) {
                    endTime = picked.plusHours(2).let { if (it.isBefore(picked)) LocalTime.of(23, 30) else it }
                }
                activePicker = null
            },
            onDismiss = { activePicker = null }
        )
        "endTime" -> TimePickerModal(
            title = "End Time",
            initialTime = endTime,
            onTimeSelected = { picked ->
                endTime = picked
                activePicker = null
            },
            onDismiss = { activePicker = null }
        )
    }

    pendingSaveWithConflict?.let { booking ->
        val conflictTitles = conflicts.joinToString("\n") { "• ${it.title}" }
        ConfirmModalDialog(
            title = "Overlap With Existing Booking",
            message = "This schedule overlaps with:\n$conflictTitles\n\nSave this booking anyway?",
            confirmLabel = "Save Anyway",
            onConfirm = {
                pendingSaveWithConflict = null
                onSave(booking)
            },
            onDismiss = { pendingSaveWithConflict = null }
        )
    }
}
