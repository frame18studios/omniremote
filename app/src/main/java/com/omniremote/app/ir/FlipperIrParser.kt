package com.omniremote.app.ir

import com.omniremote.app.model.IrKey

/**
 * Minimal parser for Flipper-IRDB `.ir` files.
 *
 * Supports `type: parsed` (NEC / NECext / Samsung32 / Sony / RC5 / Panasonic / Konka)
 * and `type: raw` (frequency + microsecond data).
 */
object FlipperIrParser {

    fun parse(text: String): List<IrKey> {
        val result = ArrayList<IrKey>()

        var name: String? = null
        var type = "parsed"
        var protocol = ""
        var address = 0
        var command = 0
        var freq = 38000
        var data: List<Int> = emptyList()

        fun reset() {
            name = null
            type = "parsed"
            protocol = ""
            address = 0
            command = 0
            freq = 38000
            data = emptyList()
        }

        fun flush() {
            val n = name ?: return
            if (type == "raw" && data.isNotEmpty()) {
                result.add(
                    IrKey(
                        label = n,
                        protocol = IrProtocol.RAW,
                        rawFrequency = freq,
                        rawPattern = data,
                    ),
                )
            } else if (type == "parsed") {
                val p = when (protocol.lowercase()) {
                    "nec" -> IrProtocol.NEC
                    "necext" -> IrProtocol.NECEXT
                    "samsung32" -> IrProtocol.SAMSUNG32
                    "sony12" -> IrProtocol.SONY12
                    "sony15" -> IrProtocol.SONY15
                    "sony20" -> IrProtocol.SONY20
                    "rc5" -> IrProtocol.RC5
                    "rc6" -> IrProtocol.RC5
                    "panasonic" -> IrProtocol.PANASONIC
                    "konka" -> IrProtocol.KONKA
                    else -> null
                }
                if (p != null) {
                    result.add(IrKey(label = n, protocol = p, address = address, command = command))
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
                    freq = 38000
                    data = emptyList()
                }
                line.startsWith("type:") -> type = line.substringAfter("type:").trim()
                line.startsWith("protocol:") -> protocol = line.substringAfter("protocol:").trim()
                line.startsWith("address:") -> address = parseLittleEndianHex(line.substringAfter("address:").trim())
                line.startsWith("command:") -> command = parseLittleEndianHex(line.substringAfter("command:").trim())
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
