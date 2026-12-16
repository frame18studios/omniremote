package com.omniremote.app.data

import android.content.Context
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** One remote in the online Flipper-IRDB index. */
data class IrdbEntry(
    val category: String,
    val brand: String,
    val model: String,
    val path: String,
) {
    /** Stable file name for the downloaded pack. */
    val id: String get() = path.replace('/', '_')

    val title: String
        get() = listOf(brand, model.replace('_', ' '))
            .filter { it.isNotBlank() }
            .joinToString(" ")
}

/**
 * Searchable index of TV and set-top-box remotes from Flipper-IRDB, bundled as
 * `assets/irdb_index.json`. The actual `.ir` files are downloaded on demand from
 * the upstream repository and then cached by [Library].
 */
class Irdb(private val context: Context) {

    private val entries: List<IrdbEntry> by lazy { loadIndex() }

    fun search(query: String, category: String? = null, limit: Int = 100): List<IrdbEntry> {
        val q = query.trim().lowercase()
        return entries.asSequence()
            .filter { category == null || it.category == category }
            .filter { q.isEmpty() || it.title.lowercase().contains(q) }
            .take(limit)
            .toList()
    }

    fun categories(): List<String> = entries.map { it.category }.distinct().sorted()

    /** Downloads the `.ir` text for an entry, or null when the network fails. */
    fun fetch(entry: IrdbEntry): String? = runCatching {
        val encoded = entry.path.split("/").joinToString("/") {
            URLEncoder.encode(it, "UTF-8").replace("+", "%20")
        }
        val conn = URL("https://raw.githubusercontent.com/Lucaslhm/Flipper-IRDB/main/$encoded")
            .openConnection() as HttpURLConnection
        conn.connectTimeout = 15000
        conn.readTimeout = 20000
        conn.setRequestProperty("User-Agent", "OmniRemote")
        try {
            if (conn.responseCode !in 200..299) return null
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private fun loadIndex(): List<IrdbEntry> = runCatching {
        val text = context.assets.open("irdb_index.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(text)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            IrdbEntry(
                category = o.getString("c"),
                brand = o.optString("b"),
                model = o.optString("m"),
                path = o.getString("p"),
            )
        }
    }.getOrDefault(emptyList())
}
