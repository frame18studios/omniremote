package com.omniremote.app.ir

/**
 * Converts compact protocol definitions (address + command bytes) into raw microsecond
 * on/off patterns that Android's ConsumerIrManager can transmit.
 *
 * All patterns start with a mark (carrier ON), which is what `transmit()` expects.
 */
object IrEncoder {

    fun encode(
        protocol: IrProtocol,
        address: Int,
        command: Int,
        subdevice: Int = 0,
        rawFrequency: Int = 38000,
        rawPattern: List<Int> = emptyList(),
    ): Signal = when (protocol) {
        IrProtocol.NEC -> nec(address, command, extended = false)
        IrProtocol.NECEXT -> nec(address, command, extended = true)
        IrProtocol.SAMSUNG32 -> samsung(address, command)
        IrProtocol.SONY12 -> sony(address, command, bits = 12)
        IrProtocol.SONY15 -> sony(address, command, bits = 15)
        IrProtocol.SONY20 -> sony(address, command, bits = 20)
        IrProtocol.RC5 -> rc5(address, command)
        IrProtocol.KONKA -> konka(address, command)
        IrProtocol.PANASONIC -> panasonic(address, command, subdevice)
        IrProtocol.RAW -> Signal(rawFrequency, rawPattern.toIntArray())
    }

    /** Standard 38 kHz NEC. `extended = false` -> 8-bit address; true -> 16-bit address. */
    fun nec(address: Int, command: Int, extended: Boolean = false): Signal {
        val p = ArrayList<Int>(70)
        p.add(9000)
        p.add(4500)

        fun bit(b: Int) {
            p.add(562)
            p.add(if (b == 1) 1687 else 562)
        }

        val cmd = command and 0xFF
        val frame: Long = if (!extended) {
            val addr = address and 0xFF
            (addr.toLong()) or
                ((addr.inv() and 0xFF).toLong() shl 8) or
                (cmd.toLong() shl 16) or
                (((cmd.inv() and 0xFF).toLong()) shl 24)
        } else {
            (address.toLong() and 0xFFFF) or
                (cmd.toLong() shl 16) or
                (((cmd.inv() and 0xFF).toLong()) shl 24)
        }

        for (i in 0 until 32) bit(((frame shr i) and 1L).toInt())
        p.add(562)
        return Signal(38000, p.toIntArray())
    }

    /** Samsung 32-bit: 16-bit address + 8-bit command + 8-bit inverted command. */
    fun samsung(address: Int, command: Int): Signal {
        val p = ArrayList<Int>(70)
        p.add(4500)
        p.add(4500)

        fun bit(b: Int) {
            p.add(560)
            p.add(if (b == 1) 1690 else 560)
        }

        val cmd = command and 0xFF
        val frame = (address.toLong() and 0xFFFF) or
            (cmd.toLong() shl 16) or
            (((cmd.inv() and 0xFF).toLong()) shl 24)

        for (i in 0 until 32) bit(((frame shr i) and 1L).toInt())
        p.add(560)
        return Signal(38000, p.toIntArray())
    }

    /** Sony SIRC, 40 kHz, 12/15/20 bits. */
    fun sony(address: Int, command: Int, bits: Int = 12): Signal {
        val p = ArrayList<Int>(60)
        p.add(2400)
        p.add(600)

        fun bit(b: Int) {
            p.add(600)
            p.add(if (b == 1) 1200 else 600)
        }

        val cmd = command and 0x7F
        val frame: Long = when {
            bits <= 12 -> cmd.toLong() or ((address.toLong() and 0x1F) shl 7)
            bits == 15 -> cmd.toLong() or ((address.toLong() and 0xFF) shl 7)
            else -> cmd.toLong() or ((address.toLong() and 0xFF) shl 7) or
                ((command.toLong() and 0x7F) shl 15)
        }
        for (i in 0 until bits) bit(((frame shr i) and 1L).toInt())
        return Signal(40000, p.toIntArray())
    }

    /** Philips RC5, 36 kHz bi-phase, 14 bits (2 start + toggle + 5 address + 6 command). */
    fun rc5(address: Int, command: Int, toggle: Boolean = false): Signal {
        val bits = ArrayList<Boolean>(14)
        bits.add(true)
        bits.add(true)
        bits.add(toggle)
        for (i in 4 downTo 0) bits.add(((address shr i) and 1) == 1)
        for (i in 5 downTo 0) bits.add(((command shr i) and 1) == 1)

        // Expand each bit into two half-bit levels. true = carrier ON, false = OFF.
        val levels = ArrayList<Boolean>(28)
        for (b in bits) {
            if (b) {
                levels.add(false)
                levels.add(true)
            } else {
                levels.add(true)
                levels.add(false)
            }
        }

        // Run-length encode into alternating durations.
        val runs = ArrayList<Int>()
        var i = 0
        while (i < levels.size) {
            val lv = levels[i]
            var j = i
            while (j < levels.size && levels[j] == lv) j++
            runs.add((j - i) * 889)
            i = j
        }
        val pattern = if (levels.isNotEmpty() && !levels[0]) {
            val q = ArrayList<Int>(runs.size + 1)
            q.add(889)
            q.addAll(runs)
            q.toIntArray()
        } else {
            runs.toIntArray()
        }
        return Signal(36000, pattern)
    }

    /**
     * Konka protocol (as used by many BPL/Konka Android TVs): 3 ms/3 ms header,
     * 16 data bits, 0.5 ms mark, 1.5 ms (0) / 2.4 ms (1) space, stop mark.
     * Frame = (address << 8) | command, transmitted LSB first.
     */
    fun konka(address: Int, command: Int): Signal {
        val p = ArrayList<Int>(40)
        p.add(2998)
        p.add(2998)
        val frame = ((address and 0xFF) shl 8) or (command and 0xFF)
        for (i in 0 until 16) {
            p.add(500)
            p.add(if (((frame shr i) and 1) == 1) 2446 else 1499)
        }
        p.add(500)
        return Signal(38000, p.toIntArray())
    }

    /** Panasonic / Kaseikyo, 37 kHz, 48 bits (0x2002 vendor + address + subdevice + command + inverse). */
    fun panasonic(address: Int, command: Int, subdevice: Int = 0): Signal {
        val p = ArrayList<Int>(100)
        p.add(3456)
        p.add(1728)

        fun bit(b: Int) {
            p.add(432)
            p.add(if (b == 1) 1296 else 432)
        }

        val cmd = command and 0xFF
        val frame = 0x2002L or
            ((address.toLong() and 0xFF) shl 16) or
            ((subdevice.toLong() and 0xFF) shl 24) or
            (cmd.toLong() shl 32) or
            (((cmd.inv() and 0xFF).toLong()) shl 40)

        for (i in 0 until 48) bit(((frame shr i) and 1L).toInt())
        p.add(432)
        return Signal(37000, p.toIntArray())
    }
}
