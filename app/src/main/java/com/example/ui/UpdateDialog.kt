package com.example.ui

import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.util.UpdateInfo

@Composable
fun UpdateDialog(
    updateInfo: UpdateInfo,
    statusMessage: String?,
    onDismiss: () -> Unit,
    onUpdate: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (updateInfo.hasUpdate) "Update Available: v${updateInfo.latestVersion}" else "PacePilot is Up to Date") },
        text = {
            Text(
                if (updateInfo.hasUpdate) {
                    "A new version (${updateInfo.latestVersion}) is available.\n\nChanges:\n${updateInfo.releaseNotes}"
                } else {
                    "You are currently running the latest version (v${updateInfo.latestVersion}). No updates at this time.${statusMessage?.let { "\n\n$it" } ?: ""}"
                }
            )
        },
        confirmButton = {
            if (updateInfo.hasUpdate && updateInfo.downloadUrl.isNotBlank()) {
                Button(onClick = onUpdate) {
                    Text("Download & Update")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (updateInfo.hasUpdate) "Later" else "OK")
            }
        }
    )
}
