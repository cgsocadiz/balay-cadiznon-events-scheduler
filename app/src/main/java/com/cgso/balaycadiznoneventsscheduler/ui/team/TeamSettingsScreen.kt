package com.cgso.balaycadiznoneventsscheduler.ui.team

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.cgso.balaycadiznoneventsscheduler.data.model.AppUpdateInfo
import com.cgso.balaycadiznoneventsscheduler.data.model.OfficeMember
import com.cgso.balaycadiznoneventsscheduler.data.model.Venue
import com.cgso.balaycadiznoneventsscheduler.ui.components.AppIcons
import com.cgso.balaycadiznoneventsscheduler.ui.components.CgsoLogoBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.ConfirmModalDialog
import com.cgso.balaycadiznoneventsscheduler.ui.components.MemberRoleBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.SaaSCard
import com.cgso.balaycadiznoneventsscheduler.ui.components.StatusBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.ThemeModeSelector
import com.cgso.balaycadiznoneventsscheduler.ui.components.ThemeToggleButton
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalStatusColors
import com.cgso.balaycadiznoneventsscheduler.ui.updates.PublishUpdateDialog
import com.cgso.balaycadiznoneventsscheduler.util.Formatters

@Composable
fun TeamSettingsScreen(
    currentMember: OfficeMember,
    officeMembers: List<OfficeMember>,
    venue: Venue,
    installedVersionName: String,
    installedVersionCode: Long,
    latestRelease: AppUpdateInfo?,
    isSaving: Boolean,
    onSaveVenue: (Venue, () -> Unit) -> Unit,
    onOpenUpdateDialog: () -> Unit,
    onPublishUpdate: (AppUpdateInfo, () -> Unit) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditVenueDialog by remember { mutableStateOf(false) }
    var showPublishUpdateDialog by remember { mutableStateOf(false) }
    var showSignOutConfirm by remember { mutableStateOf(false) }
    val statusColors = LocalStatusColors.current
    val hasUpdate = latestRelease?.isNewerThan(installedVersionCode) == true

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                            text = "CGSO Office & Venue",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Venue profile, default private rates & authorized staff",
                            style = MaterialTheme.typography.bodySmall,
                            color = statusColors.mutedText
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    ThemeToggleButton(size = 40.dp)
                }
            }

            // Appearance (Light / Dark / System)
            item {
                SaaSCard {
                    Text(
                        text = "Appearance",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Choose Light or Dark, or follow your phone's setting.",
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColors.mutedText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ThemeModeSelector()
                }
            }

            // Current Member Profile
            item {
                SaaSCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentMember.initials,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentMember.fullName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = currentMember.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = statusColors.mutedText
                            )
                        }
                        MemberRoleBadge(role = currentMember.role)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = statusColors.cardBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (currentMember.canManage) {
                            "Permissions: Full access to create/edit schedules, record payments, and update venue settings."
                        } else {
                            "Permissions: View-only access to schedules, booking details, and payment statuses."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColors.mutedText
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedButton(
                        onClick = { showSignOutConfirm = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = AppIcons.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out")
                    }
                }
            }

            // Venue Settings Card
            item {
                SaaSCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Managed Venue",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (currentMember.canManage) {
                            TextButton(onClick = { showEditVenueDialog = true }) {
                                Text("Edit")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = venue.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Capacity",
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColors.mutedText
                            )
                            Text(
                                text = "${venue.capacity} guests",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Default Private Rate",
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColors.mutedText
                            )
                            Text(
                                text = Formatters.formatPeso(venue.defaultRate),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // App Version & In-App Updates Card
            item {
                SaaSCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "App Updates",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Installed: v$installedVersionName (build $installedVersionCode)",
                                style = MaterialTheme.typography.bodySmall,
                                color = statusColors.mutedText
                            )
                        }
                        StatusBadge(
                            text = if (hasUpdate) "v${latestRelease.latestVersionName} Ready" else "Up to date",
                            style = if (hasUpdate) statusColors.tentative else statusColors.confirmed
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (hasUpdate) {
                            Button(
                                onClick = onOpenUpdateDialog,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Update Now")
                            }
                        }
                        if (currentMember.canManage) {
                            OutlinedButton(
                                onClick = { showPublishUpdateDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Publish Update")
                            }
                        }
                    }
                }
            }

            // CGSO Team Directory (Admin-only)
            if (currentMember.isAdmin) {
                item {
                    Text(
                        text = "CGSO Office Team (${officeMembers.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = statusColors.mutedText
                    )
                }

                if (officeMembers.isEmpty()) {
                    item {
                        SaaSCard {
                            Text(
                                text = "Authorized staff accounts are managed in Firebase Console under the office_members collection.",
                                style = MaterialTheme.typography.bodySmall,
                                color = statusColors.mutedText
                            )
                        }
                    }
                } else {
                    items(officeMembers, key = { it.uid }) { member ->
                        SaaSCard(contentPadding = 12) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = member.initials,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = member.fullName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = member.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = statusColors.mutedText
                                    )
                                }
                                MemberRoleBadge(role = member.role)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditVenueDialog) {
        EditVenueDialog(
            venue = venue,
            isSaving = isSaving,
            onSave = { updated ->
                onSaveVenue(updated) { showEditVenueDialog = false }
            },
            onDismiss = { showEditVenueDialog = false }
        )
    }

    if (showPublishUpdateDialog) {
        PublishUpdateDialog(
            currentRelease = latestRelease,
            installedVersionCode = installedVersionCode,
            isSaving = isSaving,
            onPublish = { info ->
                onPublishUpdate(info) { showPublishUpdateDialog = false }
            },
            onDismiss = { showPublishUpdateDialog = false }
        )
    }

    if (showSignOutConfirm) {
        ConfirmModalDialog(
            title = "Sign Out?",
            message = "You will need your CGSO email and password to sign back into Balay Cadiznon Events Scheduler.",
            confirmLabel = "Sign Out",
            onConfirm = {
                showSignOutConfirm = false
                onSignOut()
            },
            onDismiss = { showSignOutConfirm = false }
        )
    }
}

@Composable
private fun EditVenueDialog(
    venue: Venue,
    isSaving: Boolean,
    onSave: (Venue) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(venue.id) { mutableStateOf(venue.name) }
    var capacityText by remember(venue.id) { mutableStateOf(venue.capacity.toString()) }
    var rateText by remember(venue.id) {
        mutableStateOf(venue.defaultRate.toBigDecimal().stripTrailingZeros().toPlainString())
    }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = { if (!isSaving) onDismiss() }) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Edit Venue Settings",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Venue Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = capacityText,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.all { it.isDigit() }) {
                            capacityText = input
                            error = null
                        }
                    },
                    label = { Text("Capacity (Guests)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = rateText,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                            rateText = input
                            error = null
                        }
                    },
                    label = { Text("Default Private Rate (₱)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (!error.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss, enabled = !isSaving) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val cleanName = name.trim()
                            val cap = capacityText.toIntOrNull() ?: 0
                            val rate = rateText.toDoubleOrNull() ?: -1.0
                            if (cleanName.isEmpty()) {
                                error = "Venue name is required."
                                return@Button
                            }
                            if (cap <= 0) {
                                error = "Capacity must be greater than zero."
                                return@Button
                            }
                            if (rate < 0) {
                                error = "Default rate cannot be negative."
                                return@Button
                            }
                            onSave(venue.copy(name = cleanName, capacity = cap, defaultRate = rate))
                        },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (isSaving) "Saving…" else "Save")
                    }
                }
            }
        }
    }
}
