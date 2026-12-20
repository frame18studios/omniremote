package com.omniremote.app.update

import android.app.DownloadManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import java.io.File
import java.security.MessageDigest

/**
 * Downloads a release APK and installs it through a PackageInstaller session, so the
 * system copies the file itself (no FileProvider URI for the installer to choke on) and
 * we get a real result back instead of a bare "App not installed".
 *
 * The pending download is persisted: the download finishes even if the app is killed,
 * and the install is resumed on the next launch.
 */
object AppUpdater {

    private const val PREFS = "omniremote_update"
    private const val KEY_DOWNLOAD_ID = "pending_download_id"
    private const val KEY_FILE = "pending_apk_path"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun clear(context: Context) {
        prefs(context).edit().remove(KEY_DOWNLOAD_ID).remove(KEY_FILE).apply()
    }

    fun download(context: Context, info: UpdateInfo): Long {
        val fileName = "OmniRemote-${info.version}.apk"
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
        val file = File(dir, fileName)
        runCatching { if (file.exists()) file.delete() }

        val request = DownloadManager.Request(Uri.parse(info.apkUrl))
            .setTitle("OmniRemote ${info.version}")
            .setDescription("Downloading update…")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName)
            .setMimeType("application/vnd.android.package-archive")

        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val id = dm.enqueue(request)
        prefs(context).edit()
            .putLong(KEY_DOWNLOAD_ID, id)
            .putString(KEY_FILE, file.absolutePath)
            .apply()
        return id
    }

    /** A DownloadManager broadcast arrived. */
    fun onDownloadComplete(context: Context, id: Long) {
        if (id != prefs(context).getLong(KEY_DOWNLOAD_ID, -1L)) return
        checkAndInstall(context)
    }

    /** Called at startup: installs a download that finished while the app was closed. */
    fun resumePending(context: Context) {
        if (prefs(context).getLong(KEY_DOWNLOAD_ID, -1L) < 0) return
        when (val status = downloadStatus(context)) {
            DownloadManager.STATUS_SUCCESSFUL -> checkAndInstall(context)
            DownloadManager.STATUS_RUNNING, DownloadManager.STATUS_PENDING -> Unit
            else -> {
                if (status != -1) {
                    Toast.makeText(context, "Update download failed", Toast.LENGTH_LONG).show()
                }
                clear(context)
            }
        }
    }

    /** True while the pending update download is still running. */
    fun downloadInProgress(context: Context): Boolean {
        if (prefs(context).getLong(KEY_DOWNLOAD_ID, -1L) < 0) return false
        return downloadStatus(context) in setOf(DownloadManager.STATUS_RUNNING, DownloadManager.STATUS_PENDING)
    }

    private fun downloadStatus(context: Context): Int {
        val id = prefs(context).getLong(KEY_DOWNLOAD_ID, -1L)
        if (id < 0) return -1
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        return runCatching {
            dm.query(DownloadManager.Query().setFilterById(id)).use { c ->
                if (c != null && c.moveToFirst()) {
                    c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                } else {
                    -1
                }
            }
        }.getOrDefault(-1)
    }

    private fun checkAndInstall(context: Context) {
        val path = prefs(context).getString(KEY_FILE, null)
        val file = path?.let { File(it) }
        if (file == null || !file.isFile || file.length() == 0L) {
            Toast.makeText(context, "Update file is missing - download it again", Toast.LENGTH_LONG).show()
            clear(context)
            return
        }

        val pm = context.packageManager
        val sigFlag = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES
        else @Suppress("DEPRECATION") PackageManager.GET_SIGNATURES
        val archive = pm.getPackageArchiveInfo(file.absolutePath, sigFlag)
        if (archive == null || archive.packageName != context.packageName) {
            Toast.makeText(context, "Downloaded file is not a valid OmniRemote update", Toast.LENGTH_LONG).show()
            clear(context)
            return
        }

        val installed = runCatching { pm.getPackageInfo(context.packageName, sigFlag) }.getOrNull()
        if (installed == null || !sameSigner(installed, archive)) {
            Toast.makeText(
                context,
                "The installed OmniRemote is signed with a different key. Uninstall it once, then install this update.",
                Toast.LENGTH_LONG,
            ).show()
            clear(context)
            return
        }
        val archiveCode = if (Build.VERSION.SDK_INT >= 28) archive.longVersionCode else archive.versionCode.toLong()
        val installedCode = if (Build.VERSION.SDK_INT >= 28) installed.longVersionCode else installed.versionCode.toLong()
        if (archiveCode <= installedCode) {
            Toast.makeText(context, "OmniRemote is already up to date", Toast.LENGTH_SHORT).show()
            clear(context)
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !pm.canRequestPackageInstalls()) {
            Toast.makeText(context, "Allow installs for OmniRemote, then open the app again", Toast.LENGTH_LONG).show()
            val settings = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(settings) }
            return
        }

        install(context, file)
    }

    private fun sameSigner(installed: android.content.pm.PackageInfo, archive: android.content.pm.PackageInfo): Boolean {
        val a = signerDigests(installed).firstOrNull() ?: return false
        val b = signerDigests(archive).firstOrNull() ?: return false
        return a == b
    }

    private fun signerDigests(info: android.content.pm.PackageInfo): List<String> {
        val certs: Array<android.content.pm.Signature>? = if (Build.VERSION.SDK_INT >= 28) {
            info.signingInfo?.apkContentsSigners
        } else {
            @Suppress("DEPRECATION")
            info.signatures
        }
        return certs.orEmpty().map { sig ->
            MessageDigest.getInstance("SHA-256").digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
        }
    }

    private fun install(context: Context, file: File) {
        val installer = context.packageManager.packageInstaller
        runCatching {
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
            val sessionId = installer.createSession(params)
            installer.openSession(sessionId).use { session ->
                file.inputStream().use { input ->
                    session.openWrite("OmniRemote.apk", 0, file.length()).use { out ->
                        input.copyTo(out)
                        session.fsync(out)
                    }
                }
                val resultIntent = Intent(context, InstallResultReceiver::class.java)
                val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                    (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0)
                val pending = PendingIntent.getBroadcast(context, sessionId, resultIntent, flags)
                session.commit(pending.intentSender)
            }
            clear(context)
        }.onFailure {
            Toast.makeText(context, "Could not start the install: ${it.message}", Toast.LENGTH_LONG).show()
        }
    }
}
