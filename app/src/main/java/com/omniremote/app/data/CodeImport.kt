package com.omniremote.app.data

import com.omniremote.app.ir.FlipperIrParser
import com.omniremote.app.ir.IrEncoder
import com.omniremote.app.ir.IrProtocol
import com.omniremote.app.model.IrKey
import kotlin.math.roundToInt

/**
 * Paste-and-go code importer/exporter.
 *
 * Accepts Flipper `.ir` text, Pronto Hex (learned `0000 …` form), LIRC `raw_codes` and plain
 * lists of raw microsecond durations. Exports Flipper `.ir` text for sharing.
 */
object CodeImport {

    fun parseAuto(text: String): List<IrKey> {
        val t = text.trim()
        if (t.isEmpty()) return emptyList()

        if (t.contains("type:") || t.contains("Filetype:")) {
            return FlipperIrParser.parse(t)
        }
        if (t.contains("begin remote") || t.contains("begin raw_codes")) {
            return parseLirc(t)
        }
        parsePronto(t)?.let { return listOf(it) }

        val nums = t.split(Regex("[\\s,]+")).mapNotNull { it.toIntOrNull() }
        if (nums.size >= 2 && nums.all { it > 0 }) {
            return listOf(
                IrKey(
                    label = "Pasted code",
                    protocol = IrProtocol.RAW,
                    rawFrequency = 38000,
                    rawPattern = nums,
                ),
            )
        }
        return emptyList()
    }

    /** Parses the learned (raw) Pronto Hex format: `0000 <freq word> <count1> <count2> <bursts…>`. */
    fun parsePronto(text: String): IrKey? {
        val tokens = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (tokens.size < 6) return null
        val words = ArrayList<Int>(tokens.size)
        for (tok in tokens) {
            val v = tok.removePrefix("0x").removePrefix("0X").toIntOrNull(16) ?: return null
            if (v !in 0..0xFFFF) return null
            words.add(v)
        }
        if (words[0] != 0x0000) return null
        val freqDiv = words[1]
        if (freqDiv <= 0) return null
        val freq = (1_000_000.0 / (freqDiv * 0.241246)).roundToInt().coerceIn(15000, 60000)
        val pairs = words[2] + words[3]
        if (pairs <= 0 || words.size < 4 + pairs * 2) return null

        val periodUs = 1_000_000.0 / freq
        val pattern = (0 until pairs * 2).map { i ->
            (words[4 + i] * periodUs).roundToInt().coerceAtLeast(1)
        }
        if (pattern.size < 2) return null
        return IrKey(
            label = "Pronto code",
            protocol = IrProtocol.RAW,
            rawFrequency = freq,
            rawPattern = pattern,
        )
    }

    /** Parses LIRC `raw_codes` blocks (`name …` followed by `data …` numbers). */
    fun parseLirc(text: String): List<IrKey> {
        val out = ArrayList<IrKey>()
        var freq = 38000
        var inRaw = false
        var name: String? = null
        val data = ArrayList<Int>()

        fun flush() {
            val n = name
            val clean = data.filter { it > 0 }
            if (n != null && clean.size >= 2) {
                out.add(
                    IrKey(
                        label = n,
                        protocol = IrProtocol.RAW,
                        rawFrequency = freq,
                        rawPattern = clean,
                    ),
                )
            }
            name = null
            data.clear()
        }

        for (rawLine in text.lineSequence()) {
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#")) continue
            val lower = line.lowercase()
            when {
                lower.startsWith("frequency") -> {
                    line.substringAfter("frequency").trim().toIntOrNull()?.let {
                        if (it in 15000..60000) freq = it
                    }
                }
                lower.startsWith("begin raw_codes") -> {
                    inRaw = true
                    flush()
                }
                lower.startsWith("end raw_codes") -> {
                    flush()
                    inRaw = false
                }
                inRaw && lower.startsWith("name") -> {
                    flush()
                    name = line.substringAfter("name").trim()
                }
                inRaw && name != null -> {
                    val body = if (lower.startsWith("data")) line.substringAfter("data") else line
                    val nums = body.split(Regex("[\\s,]+")).mapNotNull { it.toIntOrNull() }
                    if (nums.isNotEmpty()) data.addAll(nums)
                }
            }
        }
        flush()
        return out
    }

    /** Serialises keys to a Flipper `.ir` file, encoding as raw when no parsed form exists. */
    fun toFlipper(keys: List<IrKey>): String {
        val sb = StringBuilder()
        sb.append("Filetype: IR signals file\nVersion: 1\n#\n")
        for (k in keys) {
            sb.append("name: ").append(k.label.replace('\n', ' ')).append('\n')
            val proto = flipperProtocol(k.protocol)
            if (proto != null && k.protocol != IrProtocol.RAW) {
                sb.append("type: parsed\n")
                sb.append("protocol: ").append(proto).append('\n')
                sb.append("address: ").append(littleEndianHex(k.address)).append('\n')
                sb.append("command: ").append(littleEndianHex(k.command)).append('\n')
                if (k.protocol == IrProtocol.PANASONIC) {
                    sb.append("subdevice: ").append(littleEndianHex(k.subdevice)).append('\n')
                }
            } else {
                val signal = if (k.protocol == IrProtocol.RAW) {
                    k.rawPattern to k.rawFrequency
                } else {
                    val s = IrEncoder.encode(k.protocol, k.address, k.command, k.subdevice, k.rawFrequency, k.rawPattern)
                    s.pattern.toList() to s.frequencyHz
                }
                sb.append("type: raw\n")
                sb.append("frequency: ").append(signal.second).append('\n')
                sb.append("data: ").append(signal.first.joinToString(" ")).append('\n')
            }
            sb.append("#\n")
        }
        return sb.toString()
    }

    private fun flipperProtocol(p: IrProtocol): String? = when (p) {
        IrProtocol.NEC -> "NEC"
        IrProtocol.NECEXT -> "NECext"
        IrProtocol.NEC42 -> "NEC42"
        IrProtocol.NEC42EXT -> "NEC42ext"
        IrProtocol.SAMSUNG32 -> "Samsung32"
        IrProtocol.SAMSUNG36 -> "Samsung36"
        IrProtocol.SONY12 -> "Sony12"
        IrProtocol.SONY15 -> "Sony15"
        IrProtocol.SONY20 -> "Sony20"
        IrProtocol.RC5 -> "RC5"
        IrProtocol.RC5X -> "RC5X"
        IrProtocol.RC6 -> "RC6"
        IrProtocol.RC6A -> "RC6A"
        IrProtocol.KONKA -> "Konka"
        IrProtocol.PANASONIC -> "Panasonic"
        IrProtocol.JVC -> "JVC"
        IrProtocol.THOMSON -> "Thomson"
        IrProtocol.SHARP -> "Sharp"
        IrProtocol.PIONEER -> "Pioneer"
        IrProtocol.DENON -> "Denon"
        IrProtocol.SANYO -> "Sanyo"
        IrProtocol.MITSUBISHI -> "Mitsubishi"
        IrProtocol.RCA -> "RCA"
        IrProtocol.RCMM -> "RCMM"
        else -> null
    }

    private fun littleEndianHex(value: Int): String =
        (0..3).joinToString(" ") { i -> "%02X".format((value shr (8 * i)) and 0xFF) }
}
