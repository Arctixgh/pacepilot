package com.example.util

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File

data class UpdateInfo(
    val hasUpdate: Boolean,
    val latestVersion: String,
    val releaseNotes: String,
    val downloadUrl: String
)

class InAppUpdateManager(private val context: Context) {
    private val client = OkHttpClient()

    suspend fun checkForUpdates(): UpdateInfo = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("https://api.github.com/repos/pacepilot/pacepilot/releases/latest")
                .header("Accept", "application/vnd.github.v3+json")
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val body = response.body?.string() ?: return@withContext UpdateInfo(false, BuildConfig.VERSION_NAME, "", "")
                val json = JSONObject(body)
                val tagName = json.optString("tag_name", "v1.2.1").removePrefix("v")
                val notes = json.optString("body", "Performance improvements and bug fixes.")
                
                val assets = json.optJSONArray("assets")
                var apkUrl = ""
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.getJSONObject(i)
                        val name = asset.optString("name", "")
                        if (name.endsWith(".apk")) {
                            apkUrl = asset.optString("browser_download_url", "")
                            break
                        }
                    }
                }

                val hasNewer = isVersionNewer(BuildConfig.VERSION_NAME, tagName)
                return@withContext UpdateInfo(hasNewer, tagName, notes, apkUrl)
            }
        } catch (e: Exception) {
            // Fallback / offline check
        }
        return@withContext UpdateInfo(false, BuildConfig.VERSION_NAME, "You are running the latest version of PacePilot.", "")
    }

    private fun isVersionNewer(current: String, latest: String): Boolean {
        try {
            val currParts = current.split(".").map { it.toIntOrNull() ?: 0 }
            val latestParts = latest.split(".").map { it.toIntOrNull() ?: 0 }
            for (i in 0 until maxOf(currParts.size, latestParts.size)) {
                val c = currParts.getOrNull(i) ?: 0
                val l = latestParts.getOrNull(i) ?: 0
                if (l > c) return true
                if (l < c) return false
            }
        } catch (e: Exception) {
            return false
        }
        return false
    }

    fun downloadAndInstall(apkUrl: String, onStatus: (String) -> Unit) {
        try {
            val request = DownloadManager.Request(Uri.parse(apkUrl))
                .setTitle("PacePilot Update")
                .setDescription("Downloading latest version...")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, "pacepilot-update.apk")
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            downloadManager.enqueue(request)
            onStatus("Downloading update in background...")
        } catch (e: Exception) {
            onStatus("Download failed: ${e.localizedMessage}")
        }
    }
}
