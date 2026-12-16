package com.omniremote.app.data

import com.omniremote.app.model.IrDevice

/** The two physical remotes this app is built around. */
enum class Target(
    val key: String,
    val title: String,
    val model: String,
    val category: String,
    val candidateNames: List<String>,
) {
    TV(
        key = "tv",
        title = "Android TV",
        model = "BPL 55U-A4310",
        category = "TV",
        candidateNames = listOf(
            "Konka KK-Y199",
            "Konka KK-Y250A",
            "SOYO TV Konka2",
            "Android TV MXQ",
            "BPL TV-Code1",
            "VIDEOCON TV",
        ),
    ),
    STB(
        key = "stb",
        title = "Cable TV",
        model = "Videocon d2h",
        category = "Set-top box",
        candidateNames = listOf("VIDEOCON SAT", "VIDEOCON TV"),
    );

    companion object {
        fun fromKey(key: String?): Target? = values().firstOrNull { it.key == key }

        fun forDevice(device: IrDevice): Target =
            if (device.category.startsWith("Set-top", ignoreCase = true)) {
                STB
            } else {
                values().firstOrNull { t ->
                    t.candidateNames.any { it.equals(device.name, ignoreCase = true) }
                } ?: TV
            }
    }
}

/** Candidate packs for a target, most likely first, followed by any other matching packs. */
fun candidatesFor(devices: List<IrDevice>, target: Target): List<IrDevice> {
    val packs = devices.filter { it.id != "discovered" }
    val ordered = target.candidateNames.mapNotNull { name ->
        packs.firstOrNull { it.name.equals(name, ignoreCase = true) }
    }
    val extra = packs.filter { p ->
        ordered.none { it.id == p.id } && p.category.equals(target.category, ignoreCase = true)
    }
    return (ordered + extra).distinctBy { it.id }
}
