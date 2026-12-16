package com.omniremote.app.update

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File

/** Downloads a release APK and hands it to the system installer. */
object AppUpdater {

    var pendingDownloadId: Long = -1L
        private set

    private var pendingFile: File? = null

    fun download(context: Context, info: UpdateInfo): Long {
        val fileName = "OmniRemote-${info.version}.apk"
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
        val file = File(dir, fileName)
        runCatching { if (file.exists()) file.delete() }
        pendingFile = file

        val request = DownloadManager.Request(Uri.parse(info.apkUrl))
            .setTitle("OmniRemote ${info.version}")
            .setDescription("Downloading update…")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName)
            .setMimeType("application/vnd.android.package-archive")

        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        pendingDownloadId = dm.enqueue(request)
        return pendingDownloadId
    }

    fun onDownloadComplete(context: Context, id: Long) {
        if (id != pendingDownloadId) return
        pendingFile?.let { install(context, it) }
    }

    private fun install(context: Context, file: File) {
        if (!file.exists()) {
            Toast.makeText(context, "Downloaded file not found", Toast.LENGTH_LONG).show()
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            Toast.makeText(context, "Allow installs for OmniRemote, then try again", Toast.LENGTH_LONG).show()
            val settings = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(settings) }
            return
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
            .onFailure {
                Toast.makeText(context, "Could not open the installer", Toast.LENGTH_LONG).show()
            }
    }
}
