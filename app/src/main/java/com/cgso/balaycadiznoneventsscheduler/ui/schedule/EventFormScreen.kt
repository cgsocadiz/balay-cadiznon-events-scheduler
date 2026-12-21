package com.cgso.balaycadiznoneventsscheduler.ui.schedule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cgso.balaycadiznoneventsscheduler.data.model.EventBooking
import com.cgso.balaycadiznoneventsscheduler.data.model.EventCategory
import com.cgso.balaycadiznoneventsscheduler.data.model.EventStatus
import com.cgso.balaycadiznoneventsscheduler.data.model.PaymentStatus
import com.cgso.balaycadiznoneventsscheduler.data.model.Venue
import com.cgso.balaycadiznoneventsscheduler.ui.components.AppIcons
import com.cgso.balaycadiznoneventsscheduler.ui.components.ConfirmModalDialog
import com.cgso.balaycadiznoneventsscheduler.ui.components.DatePickerModal
import com.cgso.balaycadiznoneventsscheduler.ui.components.EventCategoryBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.PaymentStatusBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.SaaSCard
import com.cgso.balaycadiznoneventsscheduler.ui.components.StatusBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.TimePickerModal
import com.cgso.balaycadiznoneventsscheduler.ui.theme.BalayCadiznonEventsSchedulerTheme
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalStatusColors
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalUiScale
import com.cgso.balaycadiznoneventsscheduler.ui.theme.UiScale
import com.cgso.balaycadiznoneventsscheduler.util.Formatters
import com.google.firebase.Timestamp
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

private val LocalDateSaver = Saver<LocalDate, Long>(
    save = { it.toEpochDay() },
    restore = { LocalDate.ofEpochDay(it) }
)

private val LocalTimeSaver = Saver<LocalTime, Long>(
    save = { it.toSecondOfDay().toLong() },
    restore = { LocalTime.ofSecondOfDay(it) }
)

@OptIn(ExperimentalMaterial3Api::class)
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
    val formKey = existingEvent?.id ?: "new_event"
    val defaultDate = existingEvent?.startLocalDate() ?: initialDate ?: LocalDate.now()
    val defaultEndDate = existingEvent?.endLocalDateTime()?.toLocalDate() ?: defaultDate
    val defaultStartTime = existingEvent?.startLocalDateTime()?.toLocalTime() ?: LocalTime.of(8, 0)
    val defaultEndTime = existingEvent?.endLocalDateTime()?.toLocalTime() ?: LocalTime.of(17, 0)

    var title by rememberSaveable(formKey) { mutableStateOf(existingEvent?.title.orEmpty()) }
    var organizer by rememberSaveable(formKey) { mutableStateOf(existingEvent?.organizer.orEmpty()) }
    var contactInfo by rememberSaveable(formKey) { mutableStateOf(existingEvent?.contactInfo.orEmpty()) }
    var category by rememberSaveable(formKey) { mutableStateOf(existingEvent?.category ?: EventCategory.GOVERNMENT) }
    var status by rememberSaveable(formKey) { mutableStateOf(existingEvent?.status ?: EventStatus.CONFIRMED) }
    var paymentStatus by rememberSaveable(formKey) {
        mutableStateOf(existingEvent?.paymentStatus ?: PaymentStatus.EXEMPT)
    }
    var amountDueText by rememberSaveable(formKey) {
        mutableStateOf(
            existingEvent?.amountDue?.takeIf { it > 0 }?.toBigDecimal()?.stripTrailingZeros()?.toPlainString() ?: "0"
        )
    }
    var amountPaidText by rememberSaveable(formKey) {
        mutableStateOf(
            existingEvent?.amountPaid?.takeIf { it > 0 }?.toBigDecimal()?.stripTrailingZeros()?.toPlainString() ?: "0"
        )
    }
    var orNumber by rememberSaveable(formKey) { mutableStateOf(existingEvent?.orNumber.orEmpty()) }
    var notes by rememberSaveable(formKey) { mutableStateOf(existingEvent?.notes.orEmpty()) }

    var startDate by rememberSaveable(formKey, stateSaver = LocalDateSaver) { mutableStateOf(defaultDate) }
    var startTime by rememberSaveable(formKey, stateSaver = LocalTimeSaver) { mutableStateOf(defaultStartTime) }
    var endDate by rememberSaveable(formKey, stateSaver = LocalDateSaver) { mutableStateOf(defaultEndDate) }
    var endTime by rememberSaveable(formKey, stateSaver = LocalTimeSaver) { mutableStateOf(defaultEndTime) }

    var activePicker by rememberSaveable { mutableStateOf<String?>(null) }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }
    var showConflictConfirm by rememberSaveable { mutableStateOf(false) }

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

    fun handleSaveClick() {
        val booking = buildBookingOrError() ?: return
        if (conflicts.isNotEmpty() && booking.status != EventStatus.CANCELLED) {
            showConflictConfirm = true
        } else {
            onSave(booking)
        }
    }

    val onCategorySelected: (EventCategory) -> Unit = { cat ->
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
    }

    val onPaymentStatusSelected: (PaymentStatus) -> Unit = { pStatus ->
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
    }

    val uiScale = LocalUiScale.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            enabled = !isSaving,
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
                        Column {
                            Text(
                                text = if (isEditing) "Edit Event" else "Schedule Event",
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${venue.name} • Capacity ${venue.capacity} guests",
                                style = MaterialTheme.typography.bodySmall,
                                color = LocalStatusColors.current.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        EventCategoryBadge(
                            category = category,
                            modifier = Modifier.padding(end = uiScale.dp(16.dp))
                        )
                    }
                )
                HorizontalDivider(color = LocalStatusColors.current.cardBorder)
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWide = maxWidth >= if (uiScale == UiScale.LARGE) 920.dp else 840.dp
            val isMedium = maxWidth >= 600.dp

            if (isWide) {
                // Tablet Landscape / Expanded: balanced two-column layout utilizing side space
                Row(
                    modifier = Modifier
                        .widthIn(max = uiScale.dp(1240.dp))
                        .fillMaxSize()
                        .padding(horizontal = uiScale.dp(24.dp), vertical = uiScale.dp(14.dp)),
                    horizontalArrangement = Arrangement.spacedBy(uiScale.dp(20.dp)),
                    verticalAlignment = Alignment.Top
                ) {
                    // Primary Pane (Left): Event Identity & Setup Notes
                    Column(
                        modifier = Modifier
                            .weight(1.08f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(uiScale.dp(14.dp))
                    ) {
                        EventInformationCard(
                            title = title,
                            organizer = organizer,
                            contactInfo = contactInfo,
                            category = category,
                            status = status,
                            useTwoColumns = true,
                            onTitleChange = { title = it; validationError = null },
                            onOrganizerChange = { organizer = it; validationError = null },
                            onContactInfoChange = { contactInfo = it },
                            onCategorySelected = onCategorySelected,
                            onStatusSelected = { status = it }
                        )

                        AdditionalNotesCard(
                            notes = notes,
                            minLines = 4,
                            maxLines = 6,
                            onNotesChange = { notes = it }
                        )

                        Spacer(modifier = Modifier.height(uiScale.dp(8.dp)))
                    }

                    // Secondary Pane (Right): Schedule, Payment & Primary Action
                    Column(
                        modifier = Modifier
                            .weight(0.92f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(uiScale.dp(14.dp))
                    ) {
                        ScheduleDetailsCard(
                            venueName = venue.name,
                            startDate = startDate,
                            startTime = startTime,
                            endDate = endDate,
                            endTime = endTime,
                            conflicts = conflicts,
                            status = status,
                            sideBySidePickers = false,
                            onOpenPicker = { activePicker = it }
                        )

                        PaymentDetailsCard(
                            category = category,
                            venue = venue,
                            paymentStatus = paymentStatus,
                            amountDueText = amountDueText,
                            amountPaidText = amountPaidText,
                            orNumber = orNumber,
                            onPaymentStatusSelected = onPaymentStatusSelected,
                            onAmountDueChange = { amountDueText = it },
                            onAmountPaidChange = { input ->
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
                            },
                            onOrNumberChange = { orNumber = it }
                        )

                        FormActionsSection(
                            isEditing = isEditing,
                            isSaving = isSaving,
                            validationError = validationError,
                            showSideBySideButtons = true,
                            onCancel = onBack,
                            onSave = ::handleSaveClick
                        )

                        Spacer(modifier = Modifier.height(uiScale.dp(8.dp)))
                    }
                }
            } else {
                // Tablet Portrait (600–839dp) & Phone (<600dp)
                Column(
                    modifier = Modifier
                        .widthIn(max = uiScale.dp(760.dp))
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = uiScale.dp(if (isMedium) 20.dp else 16.dp),
                            vertical = uiScale.dp(12.dp)
                        ),
                    verticalArrangement = Arrangement.spacedBy(uiScale.dp(14.dp))
                ) {
                    EventInformationCard(
                        title = title,
                        organizer = organizer,
                        contactInfo = contactInfo,
                        category = category,
                        status = status,
                        useTwoColumns = isMedium,
                        onTitleChange = { title = it; validationError = null },
                        onOrganizerChange = { organizer = it; validationError = null },
                        onContactInfoChange = { contactInfo = it },
                        onCategorySelected = onCategorySelected,
                        onStatusSelected = { status = it }
                    )

                    ScheduleDetailsCard(
                        venueName = venue.name,
                        startDate = startDate,
                        startTime = startTime,
                        endDate = endDate,
                        endTime = endTime,
                        conflicts = conflicts,
                        status = status,
                        sideBySidePickers = isMedium,
                        onOpenPicker = { activePicker = it }
                    )

                    PaymentDetailsCard(
                        category = category,
                        venue = venue,
                        paymentStatus = paymentStatus,
                        amountDueText = amountDueText,
                        amountPaidText = amountPaidText,
                        orNumber = orNumber,
                        onPaymentStatusSelected = onPaymentStatusSelected,
                        onAmountDueChange = { amountDueText = it },
                        onAmountPaidChange = { input ->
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
                        },
                        onOrNumberChange = { orNumber = it }
                    )

                    AdditionalNotesCard(
                        notes = notes,
                        minLines = 3,
                        maxLines = 5,
                        onNotesChange = { notes = it }
                    )

                    FormActionsSection(
                        isEditing = isEditing,
                        isSaving = isSaving,
                        validationError = validationError,
                        showSideBySideButtons = isMedium,
                        onCancel = onBack,
                        onSave = ::handleSaveClick
                    )

                    Spacer(modifier = Modifier.height(uiScale.dp(20.dp)))
                }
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

    if (showConflictConfirm) {
        val conflictTitles = conflicts.joinToString("\n") { "• ${it.title}" }
        ConfirmModalDialog(
            title = "Overlap With Existing Booking",
            message = "This schedule overlaps with:\n$conflictTitles\n\nSave this booking anyway?",
            confirmLabel = "Save Anyway",
            onConfirm = {
                showConflictConfirm = false
                val booking = buildBookingOrError()
                if (booking != null) {
                    onSave(booking)
                }
            },
            onDismiss = { showConflictConfirm = false }
        )
    }
}

@Composable
private fun FormSectionHeader(
    stepNumber: Int,
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val uiScale = LocalUiScale.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(uiScale.dp(26.dp))
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stepNumber.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(uiScale.dp(10.dp)))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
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
        if (trailing != null) {
            Spacer(modifier = Modifier.width(uiScale.dp(8.dp)))
            trailing()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EventInformationCard(
    title: String,
    organizer: String,
    contactInfo: String,
    category: EventCategory,
    status: EventStatus,
    useTwoColumns: Boolean,
    onTitleChange: (String) -> Unit,
    onOrganizerChange: (String) -> Unit,
    onContactInfoChange: (String) -> Unit,
    onCategorySelected: (EventCategory) -> Unit,
    onStatusSelected: (EventStatus) -> Unit
) {
    val uiScale = LocalUiScale.current
    SaaSCard(contentPadding = 16) {
        FormSectionHeader(
            stepNumber = 1,
            title = "Event Information",
            subtitle = "Required fields marked with *",
            trailing = {
                Text(
                    text = "Primary",
                    style = MaterialTheme.typography.labelSmall,
                    color = LocalStatusColors.current.mutedText
                )
            }
        )
        Spacer(modifier = Modifier.height(uiScale.dp(12.dp)))

        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text("Event Title *") },
            placeholder = { Text("e.g. City Budget Hearing / Wedding Reception") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(uiScale.dp(10.dp)))

        if (useTwoColumns) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(uiScale.dp(12.dp))
            ) {
                OutlinedTextField(
                    value = organizer,
                    onValueChange = onOrganizerChange,
                    label = { Text("Organizer / Office / Client *") },
                    placeholder = { Text("e.g. City Mayor's Office") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1.15f)
                )
                OutlinedTextField(
                    value = contactInfo,
                    onValueChange = onContactInfoChange,
                    label = { Text("Contact Info (Phone / Email)") },
                    placeholder = { Text("e.g. 0917-123-4567") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            OutlinedTextField(
                value = organizer,
                onValueChange = onOrganizerChange,
                label = { Text("Organizer / Office / Client *") },
                placeholder = { Text("e.g. City Mayor's Office or Dela Cruz Family") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(uiScale.dp(10.dp)))
            OutlinedTextField(
                value = contactInfo,
                onValueChange = onContactInfoChange,
                label = { Text("Contact Info (Phone / Email)") },
                placeholder = { Text("e.g. 0917-123-4567") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(uiScale.dp(14.dp)))
        HorizontalDivider(color = LocalStatusColors.current.cardBorder)
        Spacer(modifier = Modifier.height(uiScale.dp(12.dp)))

        if (useTwoColumns) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(uiScale.dp(16.dp)),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(0.95f)) {
                    Text(
                        text = "Event Category",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(uiScale.dp(6.dp)))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(uiScale.dp(8.dp))) {
                        EventCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { onCategorySelected(cat) },
                                label = { Text(cat.label) },
                                modifier = Modifier.heightIn(min = uiScale.dp(34.dp))
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1.35f)) {
                    Text(
                        text = "Booking Status",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(uiScale.dp(6.dp)))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(uiScale.dp(8.dp))) {
                        EventStatus.entries.forEach { st ->
                            FilterChip(
                                selected = status == st,
                                onClick = { onStatusSelected(st) },
                                label = { Text(st.label) },
                                modifier = Modifier.heightIn(min = uiScale.dp(34.dp))
                            )
                        }
                    }
                }
            }
        } else {
            Text(
                text = "Event Category",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(uiScale.dp(6.dp)))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(uiScale.dp(8.dp))) {
                EventCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { onCategorySelected(cat) },
                        label = { Text(cat.label) },
                        modifier = Modifier.heightIn(min = uiScale.dp(34.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(uiScale.dp(10.dp)))
            Text(
                text = "Booking Status",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(uiScale.dp(6.dp)))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(uiScale.dp(8.dp))) {
                EventStatus.entries.forEach { st ->
                    FilterChip(
                        selected = status == st,
                        onClick = { onStatusSelected(st) },
                        label = { Text(st.label) },
                        modifier = Modifier.heightIn(min = uiScale.dp(34.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleDetailsCard(
    venueName: String,
    startDate: LocalDate,
    startTime: LocalTime,
    endDate: LocalDate,
    endTime: LocalTime,
    conflicts: List<EventBooking>,
    status: EventStatus,
    sideBySidePickers: Boolean,
    onOpenPicker: (String) -> Unit
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current
    val durationMinutes = remember(startDate, startTime, endDate, endTime) {
        Duration.between(
            LocalDateTime.of(startDate, startTime),
            LocalDateTime.of(endDate, endTime)
        ).toMinutes()
    }
    val durationLabel = remember(durationMinutes) {
        formatDurationLabel(durationMinutes)
    }

    SaaSCard(contentPadding = 16) {
        FormSectionHeader(
            stepNumber = 2,
            title = "Schedule",
            subtitle = venueName,
            trailing = {
                StatusBadge(
                    text = durationLabel,
                    style = if (durationMinutes > 0) statusColors.government else statusColors.cancelled
                )
            }
        )
        Spacer(modifier = Modifier.height(uiScale.dp(12.dp)))

        if (sideBySidePickers) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(uiScale.dp(14.dp))
            ) {
                ScheduleEndpointGroup(
                    label = "Start",
                    date = startDate,
                    time = startTime,
                    onPickDate = { onOpenPicker("startDate") },
                    onPickTime = { onOpenPicker("startTime") },
                    modifier = Modifier.weight(1f)
                )
                ScheduleEndpointGroup(
                    label = "End",
                    date = endDate,
                    time = endTime,
                    onPickDate = { onOpenPicker("endDate") },
                    onPickTime = { onOpenPicker("endTime") },
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            ScheduleEndpointGroup(
                label = "Start",
                date = startDate,
                time = startTime,
                onPickDate = { onOpenPicker("startDate") },
                onPickTime = { onOpenPicker("startTime") }
            )
            Spacer(modifier = Modifier.height(uiScale.dp(10.dp)))
            ScheduleEndpointGroup(
                label = "End",
                date = endDate,
                time = endTime,
                onPickDate = { onOpenPicker("endDate") },
                onPickTime = { onOpenPicker("endTime") }
            )
        }

        if (conflicts.isNotEmpty() && status != EventStatus.CANCELLED) {
            Spacer(modifier = Modifier.height(uiScale.dp(12.dp)))
            val warnStyle = statusColors.tentative
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = warnStyle.container,
                border = BorderStroke(1.dp, warnStyle.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(uiScale.dp(12.dp)),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = AppIcons.Warning,
                        contentDescription = null,
                        tint = warnStyle.content,
                        modifier = Modifier.size(uiScale.iconDp(18.dp))
                    )
                    Spacer(modifier = Modifier.width(uiScale.dp(8.dp)))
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
}

@Composable
private fun ScheduleEndpointGroup(
    label: String,
    date: LocalDate,
    time: LocalTime,
    onPickDate: () -> Unit,
    onPickTime: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiScale = LocalUiScale.current
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = LocalStatusColors.current.mutedText
        )
        Spacer(modifier = Modifier.height(uiScale.dp(6.dp)))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(8.dp))
        ) {
            PickerButton(
                text = Formatters.formatDate(date),
                icon = AppIcons.Calendar,
                onClick = onPickDate,
                modifier = Modifier.weight(1.25f)
            )
            PickerButton(
                text = Formatters.formatTime(time),
                icon = AppIcons.Clock,
                onClick = onPickTime,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PickerButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiScale = LocalUiScale.current
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = uiScale.dp(10.dp), vertical = uiScale.dp(10.dp)),
        modifier = modifier.heightIn(min = uiScale.dp(46.dp))
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(uiScale.iconDp(16.dp))
        )
        Spacer(modifier = Modifier.width(uiScale.dp(6.dp)))
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PaymentDetailsCard(
    category: EventCategory,
    venue: Venue,
    paymentStatus: PaymentStatus,
    amountDueText: String,
    amountPaidText: String,
    orNumber: String,
    onPaymentStatusSelected: (PaymentStatus) -> Unit,
    onAmountDueChange: (String) -> Unit,
    onAmountPaidChange: (String) -> Unit,
    onOrNumberChange: (String) -> Unit
) {
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current
    val dueValue = amountDueText.toDoubleOrNull() ?: 0.0
    val paidValue = amountPaidText.toDoubleOrNull() ?: 0.0
    val balanceValue = (dueValue - paidValue).coerceAtLeast(0.0)

    SaaSCard(contentPadding = 16) {
        FormSectionHeader(
            stepNumber = 3,
            title = "Payment Details",
            subtitle = if (category == EventCategory.GOVERNMENT) {
                "Government events are exempt by default"
            } else {
                "Default rate: ${Formatters.formatPeso(venue.defaultRate)}"
            },
            trailing = {
                when {
                    paymentStatus == PaymentStatus.EXEMPT || paymentStatus == PaymentStatus.WAIVED -> {
                        PaymentStatusBadge(paymentStatus = paymentStatus)
                    }
                    dueValue > 0.0 && balanceValue == 0.0 -> {
                        StatusBadge(text = "Paid in full", style = statusColors.paid)
                    }
                    balanceValue > 0.0 -> {
                        StatusBadge(
                            text = "Bal: ${Formatters.formatPeso(balanceValue)}",
                            style = if (paidValue > 0.0) statusColors.partial else statusColors.unpaid
                        )
                    }
                    else -> {
                        PaymentStatusBadge(paymentStatus = paymentStatus)
                    }
                }
            }
        )
        Spacer(modifier = Modifier.height(uiScale.dp(10.dp)))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(8.dp)),
            verticalArrangement = Arrangement.spacedBy(uiScale.dp(4.dp))
        ) {
            PaymentStatus.entries.forEach { pStatus ->
                FilterChip(
                    selected = paymentStatus == pStatus,
                    onClick = { onPaymentStatusSelected(pStatus) },
                    label = { Text(pStatus.label) },
                    modifier = Modifier.heightIn(min = uiScale.dp(34.dp))
                )
            }
        }

        Spacer(modifier = Modifier.height(uiScale.dp(10.dp)))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(uiScale.dp(10.dp))
        ) {
            OutlinedTextField(
                value = amountDueText,
                onValueChange = { input ->
                    if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                        onAmountDueChange(input)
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
                        onAmountPaidChange(input)
                    }
                },
                label = { Text("Amount Paid (₱)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(uiScale.dp(10.dp)))

        OutlinedTextField(
            value = orNumber,
            onValueChange = onOrNumberChange,
            label = { Text("Official Receipt # (Optional)") },
            placeholder = { Text("e.g. OR-2026-0412") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AdditionalNotesCard(
    notes: String,
    minLines: Int,
    maxLines: Int,
    onNotesChange: (String) -> Unit
) {
    val uiScale = LocalUiScale.current
    SaaSCard(contentPadding = 16) {
        FormSectionHeader(
            stepNumber = 4,
            title = "Additional Notes",
            subtitle = "Setup instructions, equipment & remarks",
            trailing = {
                Text(
                    text = "Optional",
                    style = MaterialTheme.typography.labelSmall,
                    color = LocalStatusColors.current.mutedText
                )
            }
        )
        Spacer(modifier = Modifier.height(uiScale.dp(10.dp)))
        OutlinedTextField(
            value = notes,
            onValueChange = onNotesChange,
            placeholder = { Text("Sound system, chairs/tables setup, remarks…") },
            minLines = minLines,
            maxLines = maxLines,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun FormActionsSection(
    isEditing: Boolean,
    isSaving: Boolean,
    validationError: String?,
    showSideBySideButtons: Boolean,
    onCancel: () -> Unit,
    onSave: () -> Unit
) {
    val uiScale = LocalUiScale.current
    Column(verticalArrangement = Arrangement.spacedBy(uiScale.dp(10.dp))) {
        if (!validationError.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = validationError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(uiScale.dp(12.dp))
                )
            }
        }

        val saveLabel = if (isEditing) "Save Changes" else "Save Event Booking"

        if (showSideBySideButtons) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(uiScale.dp(12.dp))
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    enabled = !isSaving,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(0.75f)
                        .height(uiScale.dp(50.dp))
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = onSave,
                    enabled = !isSaving,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.45f)
                        .height(uiScale.dp(50.dp))
                ) {
                    SaveButtonContent(isSaving = isSaving, label = saveLabel)
                }
            }
        } else {
            Button(
                onClick = onSave,
                enabled = !isSaving,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(uiScale.dp(50.dp))
            ) {
                SaveButtonContent(isSaving = isSaving, label = saveLabel)
            }
        }
    }
}

@Composable
private fun SaveButtonContent(
    isSaving: Boolean,
    label: String
) {
    val uiScale = LocalUiScale.current
    if (isSaving) {
        CircularProgressIndicator(
            modifier = Modifier.size(uiScale.iconDp(20.dp)),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.onPrimary
        )
    } else {
        Icon(
            imageVector = AppIcons.Check,
            contentDescription = null,
            modifier = Modifier.size(uiScale.iconDp(18.dp))
        )
        Spacer(modifier = Modifier.width(uiScale.dp(8.dp)))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

private fun formatDurationLabel(totalMinutes: Long): String {
    if (totalMinutes <= 0L) return "Invalid range"
    val days = totalMinutes / (24 * 60)
    val hours = (totalMinutes % (24 * 60)) / 60
    val mins = totalMinutes % 60
    return buildList {
        if (days > 0) add(if (days == 1L) "1 day" else "$days days")
        if (hours > 0) add("${hours}h")
        if (mins > 0 && days == 0L) add("${mins}m")
    }.joinToString(" ").ifEmpty { "0m" }
}

@Preview(
    name = "Tablet Landscape",
    widthDp = 1280,
    heightDp = 800,
    showBackground = true
)
@Preview(
    name = "Tablet Portrait",
    widthDp = 800,
    heightDp = 1280,
    showBackground = true
)
@Preview(
    name = "Phone",
    widthDp = 411,
    heightDp = 891,
    showBackground = true
)
@Composable
private fun EventFormScreenPreview() {
    BalayCadiznonEventsSchedulerTheme {
        EventFormScreen(
            existingEvent = null,
            venue = Venue.Default,
            initialDate = LocalDate.of(2026, 12, 21),
            isSaving = false,
            findConflicts = { _, _, _, _ -> emptyList() },
            onSave = {},
            onBack = {}
        )
    }
}
