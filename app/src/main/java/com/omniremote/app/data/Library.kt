package com.omniremote.app.data

import android.content.Context
import com.omniremote.app.ir.FlipperIrParser
import com.omniremote.app.model.IrDevice
import com.omniremote.app.model.IrKey

/** Loads every `.ir` pack bundled under `assets/packs/`. */
object Library {

    fun load(context: Context): List<IrDevice> {
        val assets = context.assets
        val names = assets.list("packs")?.toList().orEmpty()
        val devices = ArrayList<IrDevice>()

        for (file in names.filter { it.endsWith(".ir") }.sorted()) {
            val text = runCatching {
                assets.open("packs/$file").bufferedReader().use { it.readText() }
            }.getOrNull() ?: continue

            val keys = FlipperIrParser.parse(text)
            if (keys.isEmpty()) continue

            val label = file.removeSuffix(".ir").replace('_', ' ')
            val upper = label.uppercase()
            val category = when {
                upper.contains("SAT") || upper.contains("VIDEOCON") && upper.contains("SAT") -> "Set-top box"
                upper.contains("VIDEOCON") -> "TV"
                else -> "TV"
            }

            devices.add(
                IrDevice(
                    id = file,
                    name = label,
                    category = category,
                    keys = keys,
                ),
            )
        }
        return devices.sortedBy { it.name.lowercase() }
    }

    fun discoveredDevice(keys: List<IrKey>): IrDevice = IrDevice(
        id = "discovered",
        name = "My Discovered Buttons",
        category = "Custom",
        keys = keys,
    )
}
