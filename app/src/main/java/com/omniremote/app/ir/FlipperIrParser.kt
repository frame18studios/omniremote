package com.omniremote.app.ir

import com.omniremote.app.model.IrKey

/**
 * Minimal parser for Flipper-IRDB `.ir` files.
 *
 * Supports `type: parsed` (NEC, NECext, NEC42, NEC42ext, Samsung32/36, SIRC/Sony, RC5,
 * RC5X, RC6/RC6A, Kaseikyo/Panasonic, Konka, JVC, Thomson, Sharp, Pioneer, Denon, Sanyo,
 * Mitsubishi, RCA, RCMM) and `type: raw` (frequency + microsecond data).
 */
object FlipperIrParser {

    private const val MAX_RAW_BURSTS = 1024

    fun parse(text: String): List<IrKey> {
        val result = ArrayList<IrKey>()

        var name: String? = null
        var type = "parsed"
        var protocol = ""
        var address = 0
        var command = 0
        var subdevice = 0
        var freq = 38000
        var data: List<Int> = emptyList()

        fun reset() {
            name = null
            type = "parsed"
            protocol = ""
            address = 0
            command = 0
            subdevice = 0
            freq = 38000
            data = emptyList()
        }

        fun flush() {
            val n = name ?: return
            if (type == "raw" && data.isNotEmpty()) {
                // Sanitise raw patterns: positive microsecond entries, capped.
                // An odd length is valid (the last entry is the trailing mark).
                val clean = data.take(MAX_RAW_BURSTS).filter { it > 0 }
                if (clean.size >= 2) {
                    val f = if (freq in 15000..60000) freq else 38000
                    result.add(
                        IrKey(
                            label = n,
                            protocol = IrProtocol.RAW,
                            rawFrequency = f,
                            rawPattern = clean,
                        ),
                    )
                }
            } else if (type == "parsed") {
                val p = when (protocol.lowercase()) {
                    "nec" -> IrProtocol.NEC
                    "necext" -> IrProtocol.NECEXT
                    "nec42" -> IrProtocol.NEC42
                    "nec42ext" -> IrProtocol.NEC42EXT
                    "samsung32" -> IrProtocol.SAMSUNG32
                    "samsung36" -> IrProtocol.SAMSUNG36
                    "sony12", "sirc" -> IrProtocol.SONY12
                    "sony15", "sirc15" -> IrProtocol.SONY15
                    "sony20", "sirc20" -> IrProtocol.SONY20
                    "rc5" -> IrProtocol.RC5
                    "rc5x" -> IrProtocol.RC5X
                    "rc6" -> IrProtocol.RC6
                    "rc6a" -> IrProtocol.RC6A
                    "panasonic", "kaseikyo" -> IrProtocol.PANASONIC
                    "konka" -> IrProtocol.KONKA
                    "jvc" -> IrProtocol.JVC
                    "thomson" -> IrProtocol.THOMSON
                    "sharp" -> IrProtocol.SHARP
                    "pioneer" -> IrProtocol.PIONEER
                    "denon" -> IrProtocol.DENON
                    "sanyo" -> IrProtocol.SANYO
                    "mitsubishi" -> IrProtocol.MITSUBISHI
                    "rca" -> IrProtocol.RCA
                    "rcmm" -> IrProtocol.RCMM
                    else -> null
                }
                if (p != null) {
                    result.add(
                        IrKey(
                            label = n,
                            protocol = p,
                            address = address,
                            command = command,
                            subdevice = subdevice,
                        ),
                    )
                }
            }
            reset()
        }

        for (rawLine in text.lineSequence()) {
            val line = rawLine.trim()
            when {
                line.startsWith("name:") -> {
                    flush()
                    name = line.substringAfter("name:").trim()
                    type = "parsed"
                    protocol = ""
                    address = 0
                    command = 0
                    subdevice = 0
                    freq = 38000
                    data = emptyList()
                }
                line.startsWith("type:") -> type = line.substringAfter("type:").trim()
                line.startsWith("protocol:") -> protocol = line.substringAfter("protocol:").trim()
                line.startsWith("address:") -> address = parseLittleEndianHex(line.substringAfter("address:").trim())
                line.startsWith("command:") -> command = parseLittleEndianHex(line.substringAfter("command:").trim())
                line.startsWith("subdevice:") -> subdevice = parseLittleEndianHex(line.substringAfter("subdevice:").trim())
                line.startsWith("frequency:") -> freq = line.substringAfter("frequency:").trim().toIntOrNull() ?: 38000
                line.startsWith("data:") -> data = line.substringAfter("data:")
                    .trim()
                    .split(Regex("\\s+"))
                    .mapNotNull { it.toIntOrNull() }
            }
        }
        flush()
        return result
    }

    private fun parseLittleEndianHex(s: String): Int {
        val bytes = s.split(Regex("\\s+")).mapNotNull { it.toIntOrNull(16) }
        var v = 0
        for (i in bytes.indices) {
            if (i >= 4) break
            v = v or ((bytes[i] and 0xFF) shl (8 * i))
        }
        return v
    }
}
