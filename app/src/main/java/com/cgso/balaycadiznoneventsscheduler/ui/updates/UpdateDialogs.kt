package com.cgso.balaycadiznoneventsscheduler.ui.updates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.cgso.balaycadiznoneventsscheduler.data.model.AppUpdateInfo
import com.cgso.balaycadiznoneventsscheduler.ui.components.StatusBadge
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalStatusColors
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalUiScale
import com.cgso.balaycadiznoneventsscheduler.util.ApkDownloaderInstaller
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToInt

@Composable
fun InAppUpdateDialog(
    updateInfo: AppUpdateInfo,
    installedVersionName: String,
    installedVersionCode: Long,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val statusColors = LocalStatusColors.current
    val uiScale = LocalUiScale.current

    var isDownloading by remember(updateInfo.latestVersionCode, updateInfo.apkUrl) { mutableStateOf(false) }
    var progress by remember(updateInfo.latestVersionCode, updateInfo.apkUrl) { mutableStateOf<Float?>(null) }
    var downloadedApk by remember(updateInfo.latestVersionCode, updateInfo.apkUrl) { mutableStateOf<File?>(null) }
    var needsInstallPermission by remember { mutableStateOf(false) }
    var errorMessage by remember(updateInfo.latestVersionCode, updateInfo.apkUrl) { mutableStateOf<String?>(null) }

    fun triggerInstall(apkFile: File) {
        if (!ApkDownloaderInstaller.canRequestPackageInstalls(context)) {
            needsInstallPermission = true
            return
        }
        needsInstallPermission = false
        ApkDownloaderInstaller.launchApkInstaller(context, apkFile)
            .onFailure { err -> errorMessage = err.message }
    }

    // Automatically resume installation as soon as the user returns from enabling install permission
    DisposableEffect(lifecycleOwner, needsInstallPermission, downloadedApk) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && needsInstallPermission) {
                val apkFile = downloadedApk
                if (apkFile != null && apkFile.exists() && ApkDownloaderInstaller.canRequestPackageInstalls(context)) {
                    triggerInstall(apkFile)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Dialog(
        onDismissRequest = {
            if (!updateInfo.forceUpdate && !isDownloading) {
                onDismiss()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !updateInfo.forceUpdate && !isDownloading,
            dismissOnClickOutside = !updateInfo.forceUpdate && !isDownloading
        )
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .widthIn(max = uiScale.dp(480.dp))
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(uiScale.dp(20.dp))
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (updateInfo.forceUpdate) "Update Required" else "Update Available",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    StatusBadge(
                        text = "v${updateInfo.latestVersionName}",
                        style = if (updateInfo.forceUpdate) statusColors.tentative else statusColors.government
                    )
                }

                Spacer(modifier = Modifier.height(uiScale.dp(6.dp)))

                Text(
                    text = if (updateInfo.forceUpdate) {
                        "A new version of Balay Cadiznon Events Scheduler has been released and is required to continue."
                    } else {
                        "A new version of Balay Cadiznon Events Scheduler has been released."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(uiScale.dp(6.dp)))

                Text(
                    text = "Current: v$installedVersionName  ->  Latest: v${updateInfo.latestVersionName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColors.mutedText
                )

                if (updateInfo.releaseNotes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(uiScale.dp(14.dp)))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(uiScale.dp(12.dp))) {
                            Text(
                                text = "What's new",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(uiScale.dp(4.dp)))
                            Text(
                                text = updateInfo.releaseNotes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (isDownloading) {
                    Spacer(modifier = Modifier.height(uiScale.dp(16.dp)))
                    val pct = progress?.let { (it * 100f).roundToInt() }
                    Text(
                        text = if (pct != null) "Downloading update... $pct%" else "Downloading update...",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(uiScale.dp(6.dp)))
                    if (progress != null) {
                        LinearProgressIndicator(
                            progress = { progress ?: 0f },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }

                if (needsInstallPermission) {
                    Spacer(modifier = Modifier.height(uiScale.dp(14.dp)))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = statusColors.tentative.container,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(uiScale.dp(12.dp))) {
                            Text(
                                text = "One-time permission needed",
                                style = MaterialTheme.typography.labelLarge,
                                color = statusColors.tentative.content
                            )
                            Spacer(modifier = Modifier.height(uiScale.dp(4.dp)))
                            Text(
                                text = "Tap 'Allow Permission' to enable installing updates for Balay Cadiznon, then return here and tap 'Install Update'.",
                                style = MaterialTheme.typography.bodySmall,
                                color = statusColors.tentative.content
                            )
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(uiScale.dp(12.dp)))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(uiScale.dp(12.dp))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(uiScale.dp(18.dp)))

                if (needsInstallPermission) {
                    OutlinedButton(
                        onClick = { ApkDownloaderInstaller.openInstallPermissionSettings(context) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = uiScale.dp(42.dp))
                    ) {
                        Text("Allow Install Permission")
                    }
                    Spacer(modifier = Modifier.height(uiScale.dp(8.dp)))
                }

                if (!errorMessage.isNullOrBlank() && !isDownloading) {
                    OutlinedButton(
                        onClick = {
                            ApkDownloaderInstaller.openDownloadInBrowser(context, updateInfo.apkUrl)
                                .onFailure { err -> errorMessage = err.message }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = uiScale.dp(42.dp))
                    ) {
                        Text("Open Download in Browser")
                    }
                    Spacer(modifier = Modifier.height(uiScale.dp(8.dp)))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (!updateInfo.forceUpdate && !isDownloading) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.heightIn(min = uiScale.dp(42.dp))
                        ) {
                            Text("Later")
                        }
                    }

                    Button(
                        onClick = {
                            errorMessage = null
                            val existingApk = downloadedApk
                            if (existingApk != null && existingApk.exists()) {
                                triggerInstall(existingApk)
                            } else {
                                scope.launch {
                                    isDownloading = true
                                    progress = null
                                    val candidateUrls = updateInfo.candidateUrls()
                                    val primaryUrl = candidateUrls.firstOrNull() ?: updateInfo.apkUrl
                                    val fallbackUrls = candidateUrls.drop(1)
                                    val result = ApkDownloaderInstaller.downloadApk(
                                        context = context,
                                        apkUrl = primaryUrl,
                                        fallbackUrls = fallbackUrls,
                                        versionCode = updateInfo.latestVersionCode,
                                        onProgress = { pct -> progress = pct }
                                    )
                                    isDownloading = false
                                    result.onSuccess { file ->
                                        downloadedApk = file
                                        triggerInstall(file)
                                    }.onFailure { err ->
                                        errorMessage = err.message ?: "Failed to download update."
                                    }
                                }
                            }
                        },
                        enabled = !isDownloading,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = uiScale.dp(42.dp))
                    ) {
                        Text(
                            when {
                                isDownloading -> "Downloading..."
                                downloadedApk != null -> "Install Update"
                                !errorMessage.isNullOrBlank() -> "Retry"
                                else -> "Update Now"
                            }
                        )
                    }
                }
            }
        }
    }
}
