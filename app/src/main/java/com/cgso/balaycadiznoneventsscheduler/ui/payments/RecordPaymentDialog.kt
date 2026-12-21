package com.cgso.balaycadiznoneventsscheduler.ui.payments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.cgso.balaycadiznoneventsscheduler.data.model.EventBooking
import com.cgso.balaycadiznoneventsscheduler.data.model.PaymentStatus
import com.cgso.balaycadiznoneventsscheduler.ui.components.DatePickerModal
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalStatusColors
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalUiScale
import com.cgso.balaycadiznoneventsscheduler.util.Formatters
import com.google.firebase.Timestamp
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecordPaymentDialog(
    event: EventBooking,
    isSaving: Boolean,
    onSave: (
        amountDue: Double,
        amountPaid: Double,
        paymentStatus: PaymentStatus,
        orNumber: String?,
        paymentDate: Timestamp?
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var amountDueText by remember(event.id) {
        mutableStateOf(if (event.amountDue > 0) event.amountDue.toBigDecimal().stripTrailingZeros().toPlainString() else "0")
    }
    var amountPaidText by remember(event.id) {
        mutableStateOf(if (event.amountPaid > 0) event.amountPaid.toBigDecimal().stripTrailingZeros().toPlainString() else "0")
    }
    var selectedStatus by remember(event.id) { mutableStateOf(event.paymentStatus) }
    var orNumber by remember(event.id) { mutableStateOf(event.orNumber.orEmpty()) }
    var paymentDate by remember(event.id) {
        mutableStateOf(
            event.paymentDate?.let { Formatters.timestampToLocalDateTime(it).toLocalDate() }
                ?: LocalDate.now()
        )
    }
    var includePaymentDate by remember(event.id) {
        mutableStateOf(event.paymentDate != null || event.paymentStatus == PaymentStatus.PAID || event.paymentStatus == PaymentStatus.PARTIAL)
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val uiScale = LocalUiScale.current

    Dialog(onDismissRequest = { if (!isSaving) onDismiss() }) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .widthIn(max = uiScale.dp(500.dp))
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(uiScale.dp(20.dp))
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Record Payment",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(uiScale.dp(2.dp)))
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalStatusColors.current.mutedText
                )

                Spacer(modifier = Modifier.height(uiScale.dp(16.dp)))

                Text(
                    text = "Payment Status",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(uiScale.dp(8.dp)))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(uiScale.dp(8.dp)),
                    verticalArrangement = Arrangement.spacedBy(uiScale.dp(4.dp))
                ) {
                    PaymentStatus.entries.forEach { status ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = {
                                selectedStatus = status
                                val due = amountDueText.toDoubleOrNull() ?: 0.0
                                when (status) {
                                    PaymentStatus.PAID -> {
                                        if (due > 0) amountPaidText = due.toBigDecimal().stripTrailingZeros().toPlainString()
                                        includePaymentDate = true
                                    }
                                    PaymentStatus.PARTIAL -> {
                                        includePaymentDate = true
                                    }
                                    PaymentStatus.UNPAID -> {
                                        amountPaidText = "0"
                                        includePaymentDate = false
                                    }
                                    PaymentStatus.EXEMPT, PaymentStatus.WAIVED -> {
                                        amountPaidText = "0"
                                        includePaymentDate = false
                                    }
                                }
                                validationError = null
                            },
                            label = { Text(status.label) },
                            modifier = Modifier.heightIn(min = uiScale.dp(34.dp))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(uiScale.dp(12.dp)))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(uiScale.dp(10.dp))
                ) {
                    OutlinedTextField(
                        value = amountDueText,
                        onValueChange = { input ->
                            if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                amountDueText = input
                                validationError = null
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
                                    includePaymentDate = true
                                    selectedStatus = if (due > 0.0 && paid >= due) {
                                        PaymentStatus.PAID
                                    } else {
                                        PaymentStatus.PARTIAL
                                    }
                                }
                                validationError = null
                            }
                        },
                        label = { Text("Amount Paid (₱)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(uiScale.dp(12.dp)))

                OutlinedTextField(
                    value = orNumber,
                    onValueChange = { orNumber = it; validationError = null },
                    label = { Text("Official Receipt # (Optional)") },
                    placeholder = { Text("e.g. OR-2026-0412") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(uiScale.dp(12.dp)))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = uiScale.dp(44.dp))
                    ) {
                        Text(
                            text = if (includePaymentDate) {
                                "Payment Date: ${Formatters.formatDate(paymentDate)}"
                            } else {
                                "Set Payment Date (Optional)"
                            }
                        )
                    }
                }

                if (!validationError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(uiScale.dp(10.dp)))
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(uiScale.dp(18.dp)))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        enabled = !isSaving,
                        modifier = Modifier.heightIn(min = uiScale.dp(42.dp))
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val due = amountDueText.toDoubleOrNull() ?: 0.0
                            val paid = amountPaidText.toDoubleOrNull() ?: 0.0
                            if (due < 0 || paid < 0) {
                                validationError = "Amounts cannot be negative."
                                return@Button
                            }
                            val ts = if (includePaymentDate || paid > 0.0) {
                                Formatters.localDateTimeToTimestamp(paymentDate, LocalTime.NOON)
                            } else {
                                null
                            }
                            onSave(
                                due,
                                paid,
                                selectedStatus,
                                orNumber.trim().takeIf { it.isNotEmpty() },
                                ts
                            )
                        },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = uiScale.dp(42.dp))
                    ) {
                        Text(if (isSaving) "Saving…" else "Save Payment")
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        DatePickerModal(
            initialDate = paymentDate,
            onDateSelected = { picked ->
                paymentDate = picked
                includePaymentDate = true
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}
