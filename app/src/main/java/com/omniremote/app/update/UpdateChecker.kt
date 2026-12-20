package com.omniremote.app.update

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Latest release info pulled from GitHub Releases. */
data class UpdateInfo(
    val version: String,
    val notes: String,
    val apkUrl: String,
    val releaseUrl: String,
)

object UpdateChecker {

    /** True if [remote] is a higher semantic version than [local]. */
    fun isNewer(remote: String, local: String): Boolean {
        val r = parts(remote)
        val l = parts(local)
        val n = maxOf(r.size, l.size)
        for (i in 0 until n) {
            val a = r.getOrElse(i) { 0 }
            val b = l.getOrElse(i) { 0 }
            if (a != b) return a > b
        }
        return false
    }

    private fun parts(v: String): List<Int> =
        v.trim()
            .removePrefix("v")
            .split(Regex("[^0-9]+"))
            .filter { it.isNotBlank() }
            .map { it.toIntOrNull() ?: 0 }

    /** Strips Markdown so release notes read as plain text in the update dialog. */
    fun plainNotes(markdown: String): String =
        markdown.lineSequence()
            .map { line ->
                line
                    .replace(Regex("!?\\[([^\\]]*)\\]\\(([^)]+)\\)"), "$1")
                    .replace(Regex("[*_`#>]+"), "")
                    .trim()
            }
            .joinToString("\n")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()

    /**
     * Returns the latest release if it contains an APK asset, otherwise null.
     * Throws on network/HTTP failure so the UI can show the reason.
     */
    fun fetchLatest(owner: String, repo: String): UpdateInfo? {
        val url = URL("https://api.github.com/repos/$owner/$repo/releases/latest")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 15_000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "OmniRemote-Android")
        }
        try {
            val code = conn.responseCode
            if (code != 200) {
                val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("GitHub API $code ${err.take(160)}")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name", json.optString("name", ""))
            val version = tag.removePrefix("v")
            if (version.isBlank()) return null

            val notes = json.optString("body", "")
            val htmlUrl = json.optString("html_url", "https://github.com/$owner/$repo/releases")

            var apkUrl = ""
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val a = assets.getJSONObject(i)
                    val name = a.optString("name", "")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = a.optString("browser_download_url", "")
                        break
                    }
                }
            }
            if (apkUrl.isBlank()) return null
            return UpdateInfo(version, notes, apkUrl, htmlUrl)
        } finally {
            conn.disconnect()
        }
    }
}
