package com.omniremote.app.data

import android.content.Context
import com.omniremote.app.ir.FlipperIrParser
import com.omniremote.app.model.IrDevice
import com.omniremote.app.model.IrKey
import java.io.File

/**
 * Loads every `.ir` pack: the ones bundled under `assets/packs/` plus packs
 * downloaded from the online IR database into `filesDir/packs/`.
 */
object Library {

    private const val PACKS_DIR = "packs"

    fun load(context: Context): List<IrDevice> {
        val devices = ArrayList<IrDevice>()

        val assets = context.assets
        val names = assets.list(PACKS_DIR)?.toList().orEmpty()
        for (file in names.filter { it.endsWith(".ir") }.sorted()) {
            val text = runCatching {
                assets.open("$PACKS_DIR/$file").bufferedReader().use { it.readText() }
            }.getOrNull() ?: continue
            toDevice(file, text, categoryFor(file, bundled = true))?.let { devices.add(it) }
        }

        val downloaded = File(context.filesDir, PACKS_DIR)
        downloaded.listFiles()?.filter { it.name.endsWith(".ir") }?.forEach { file ->
            val text = runCatching { file.readText() }.getOrNull() ?: return@forEach
            toDevice(file.name, text, categoryFor(file.name, bundled = false))?.let { devices.add(it) }
        }

        return devices.sortedBy { it.name.lowercase() }
    }

    /** Writes a downloaded pack so it survives restarts. */
    fun saveDownloaded(context: Context, id: String, text: String): Boolean {
        val dir = File(context.filesDir, PACKS_DIR).apply { mkdirs() }
        return runCatching { File(dir, id).writeText(text) }.isSuccess
    }

    fun discoveredDevice(keys: List<IrKey>): IrDevice = IrDevice(
        id = "discovered",
        name = "My Discovered Buttons",
        category = "Custom",
        keys = keys,
    )

    private fun toDevice(file: String, text: String, category: String): IrDevice? {
        val keys = FlipperIrParser.parse(text)
        if (keys.isEmpty()) return null
        return IrDevice(id = file, name = displayName(file), category = category, keys = keys)
    }

    private fun displayName(file: String): String {
        var n = file.removeSuffix(".ir")
        for (prefix in listOf("TVs_", "Cable_Boxes_", "DVB-T_", "TV_Tuner_", "Universal_TV_Remotes_")) {
            if (n.startsWith(prefix)) {
                n = n.removePrefix(prefix)
                break
            }
        }
        return n.replace('_', ' ')
    }

    private fun categoryFor(file: String, bundled: Boolean): String {
        val upper = file.uppercase()
        return when {
            upper.startsWith("CABLE_BOXES_") || upper.startsWith("DVB-T_") -> "Set-top box"
            upper.startsWith("TVS_") || upper.startsWith("TV_TUNER_") ||
                upper.startsWith("UNIVERSAL_TV_REMOTES_") -> "TV"
            !bundled -> "TV"
            upper.contains("SAT") -> "Set-top box"
            else -> "TV"
        }
    }
}
