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
        toggle: Boolean = false,
    ): Signal = when (protocol) {
        IrProtocol.NEC -> nec(address, command, extended = false)
        IrProtocol.NECEXT -> nec(address, command, extended = true)
        IrProtocol.NEC42 -> nec42(address, command)
        IrProtocol.NEC42EXT -> nec42ext(address, command)
        IrProtocol.SAMSUNG32 -> samsung(address, command)
        IrProtocol.SAMSUNG36 -> samsung36(address, command)
        IrProtocol.SONY12 -> sony(address, command, bits = 12)
        IrProtocol.SONY15 -> sony(address, command, bits = 15)
        IrProtocol.SONY20 -> sony(address, command, bits = 20)
        IrProtocol.RC5 -> rc5(address, command, toggle)
        IrProtocol.RC5X -> rc5x(address, command, toggle)
        IrProtocol.RC6, IrProtocol.RC6A -> rc6(address, command, toggle)
        IrProtocol.KONKA -> konka(address, command)
        IrProtocol.PANASONIC -> panasonic(address, command, subdevice)
        IrProtocol.JVC -> jvc(address, command)
        IrProtocol.THOMSON -> thomson(address, command)
        IrProtocol.SHARP -> sharp(address, command, subdevice)
        IrProtocol.PIONEER -> pioneer(address, command)
        IrProtocol.DENON -> denon(address, command)
        IrProtocol.SANYO -> sanyo(address, command)
        IrProtocol.MITSUBISHI -> mitsubishi(address, command)
        IrProtocol.RCA -> rca(address, command)
        IrProtocol.RCMM -> rcmm(address, command)
        IrProtocol.RAW -> Signal(rawFrequency, rawPattern.toIntArray())
    }

    /**
     * The frame to send when a key is held after its first press.
     * NEC-family protocols use a short repeat burst (9 ms mark, 2.25 ms space, 563 µs mark)
     * instead of repeating the full 32-bit frame; everything else resends its frame.
     */
    fun encodeRepeat(
        protocol: IrProtocol,
        address: Int,
        command: Int,
        subdevice: Int = 0,
        rawFrequency: Int = 38000,
        rawPattern: List<Int> = emptyList(),
        toggle: Boolean = false,
    ): Signal = when (protocol) {
        IrProtocol.NEC, IrProtocol.NECEXT, IrProtocol.NEC42, IrProtocol.NEC42EXT, IrProtocol.SANYO ->
            Signal(38000, intArrayOf(9000, 2250, 563))
        IrProtocol.SAMSUNG32 ->
            Signal(38000, intArrayOf(4500, 4500, 550, 1650, 550))
        else -> encode(protocol, address, command, subdevice, rawFrequency, rawPattern, toggle)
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
            // NECext: 16-bit address + 16-bit command, sent LSB first.
            (address.toLong() and 0xFFFF) or
                ((command.toLong() and 0xFFFF) shl 16)
        }

        for (i in 0 until 32) bit(((frame shr i) and 1L).toInt())
        p.add(562)
        return Signal(38000, p.toIntArray())
    }

    /** NEC-like 32-bit frame with configurable carrier, header and bit timings. */
    private fun necLike(
        address: Int,
        command: Int,
        frequency: Int,
        headerMark: Int,
        headerSpace: Int,
        bitMark: Int,
        oneSpace: Int,
    ): Signal {
        val p = ArrayList<Int>(70)
        p.add(headerMark)
        p.add(headerSpace)
        val zeroSpace = bitMark

        fun bit(b: Int) {
            p.add(bitMark)
            p.add(if (b == 1) oneSpace else zeroSpace)
        }

        val cmd = command and 0xFF
        val addr = address and 0xFF
        val frame: Long = addr.toLong() or
            ((addr.inv() and 0xFF).toLong() shl 8) or
            (cmd.toLong() shl 16) or
            (((cmd.inv() and 0xFF).toLong()) shl 24)
        for (i in 0 until 32) bit(((frame shr i) and 1L).toInt())
        p.add(bitMark)
        return Signal(frequency, p.toIntArray())
    }

    /**
     * NEC42: 42 bits, LSB first — 13-bit address, 13-bit inverted address,
     * 8-bit command, 8-bit inverted command (Flipper firmware `ir_nec.c`).
     */
    fun nec42(address: Int, command: Int): Signal {
        val p = ArrayList<Int>(96)
        p.add(9000)
        p.add(4500)

        fun bit(b: Int) {
            p.add(562)
            p.add(if (b == 1) 1687 else 562)
        }

        val addr = address and 0x1FFF
        val cmd = command and 0xFF
        for (i in 0 until 13) bit((addr shr i) and 1)
        for (i in 0 until 13) bit(((addr.inv() shr i) and 1))
        for (i in 0 until 8) bit((cmd shr i) and 1)
        for (i in 0 until 8) bit(((cmd.inv() shr i) and 1))
        p.add(562)
        return Signal(38000, p.toIntArray())
    }

    /** NEC42ext: 42 bits, LSB first — 26-bit address followed by 16-bit command. */
    fun nec42ext(address: Int, command: Int): Signal {
        val p = ArrayList<Int>(96)
        p.add(9000)
        p.add(4500)

        fun bit(b: Int) {
            p.add(562)
            p.add(if (b == 1) 1687 else 562)
        }

        val addr = address and 0x3FFFFFF
        val cmd = command and 0xFFFF
        for (i in 0 until 26) bit((addr shr i) and 1)
        for (i in 0 until 16) bit((cmd shr i) and 1)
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

    /**
     * Samsung 36-bit variant: 8-bit address, inverted address, command, inverted command
     * and a 4-bit trailing checksum nibble (address xor command), same timings as Samsung32.
     */
    fun samsung36(address: Int, command: Int): Signal {
        val p = ArrayList<Int>(80)
        p.add(4500)
        p.add(4500)

        fun bit(b: Int) {
            p.add(560)
            p.add(if (b == 1) 1690 else 560)
        }

        val addr = address and 0xFF
        val cmd = command and 0xFF
        val nibble = (addr xor cmd) and 0x0F
        for (i in 0 until 8) bit((addr shr i) and 1)
        for (i in 0 until 8) bit((addr.inv() shr i) and 1)
        for (i in 0 until 8) bit((cmd shr i) and 1)
        for (i in 0 until 8) bit((cmd.inv() shr i) and 1)
        for (i in 0 until 4) bit((nibble shr i) and 1)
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
    fun rc5(address: Int, command: Int, toggle: Boolean = false): Signal =
        rc5Bits(address, command, toggle, extended = false)

    /** Philips RC5X: the 7th command bit is carried inverted in the second start bit. */
    fun rc5x(address: Int, command: Int, toggle: Boolean = false): Signal =
        rc5Bits(address, command, toggle, extended = true)

    private fun rc5Bits(address: Int, command: Int, toggle: Boolean, extended: Boolean): Signal {
        val bits = ArrayList<Boolean>(14)
        bits.add(true)
        bits.add(if (extended) (((command shr 6) and 1) == 0) else true)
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
     * Philips RC6 mode 0, 36 kHz Manchester.
     * Leader 2666/889, start bit, 3 mode bits (000), double-width trailer/toggle bit,
     * 8-bit address and 8-bit command, all MSB first.
     */
    fun rc6(address: Int, command: Int, toggle: Boolean = false): Signal {
        data class Seg(val us: Int, val mark: Boolean)

        val segs = ArrayList<Seg>(60)
        fun bit(value: Boolean, halfUs: Int = 444) {
            if (value) {
                segs.add(Seg(halfUs, true))
                segs.add(Seg(halfUs, false))
            } else {
                segs.add(Seg(halfUs, false))
                segs.add(Seg(halfUs, true))
            }
        }

        segs.add(Seg(2666, true))
        segs.add(Seg(889, false))
        bit(true)                       // start bit
        bit(false); bit(false); bit(false) // mode 0
        bit(toggle, 888)                // trailer / toggle (double width)
        for (i in 7 downTo 0) bit(((address shr i) and 1) == 1)
        for (i in 7 downTo 0) bit(((command shr i) and 1) == 1)

        // Merge into alternating mark/space runs.
        val runs = ArrayList<Int>()
        var i = 0
        while (i < segs.size) {
            val mark = segs[i].mark
            var total = 0
            var j = i
            while (j < segs.size && segs[j].mark == mark) {
                total += segs[j].us
                j++
            }
            runs.add(total)
            i = j
        }
        // A pattern must start with a mark; if the run list starts with a space, pad it.
        val out = if (!segs[0].mark) {
            intArrayOf(444) + runs.toIntArray()
        } else {
            runs.toIntArray()
        }
        return Signal(36000, out)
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

    /** JVC, 38 kHz: 8400/4200 header, 16 bits (8-bit address then 8-bit command, LSB first). */
    fun jvc(address: Int, command: Int): Signal {
        val p = ArrayList<Int>(40)
        p.add(8400)
        p.add(4200)

        fun bit(b: Int) {
            p.add(526)
            p.add(if (b == 1) 1574 else 526)
        }

        val addr = address and 0xFF
        val cmd = command and 0xFF
        for (i in 0 until 8) bit((addr shr i) and 1)
        for (i in 0 until 8) bit((cmd shr i) and 1)
        p.add(526)
        return Signal(38000, p.toIntArray())
    }

    /** Thomson, 33 kHz: 4000/4000 header, 12 bits (4-bit address then 8-bit command, LSB first). */
    fun thomson(address: Int, command: Int): Signal {
        val p = ArrayList<Int>(32)
        p.add(4000)
        p.add(4000)

        fun bit(b: Int) {
            p.add(500)
            p.add(if (b == 1) 1500 else 500)
        }

        val addr = address and 0x0F
        val cmd = command and 0xFF
        for (i in 0 until 4) bit((addr shr i) and 1)
        for (i in 0 until 8) bit((cmd shr i) and 1)
        p.add(500)
        return Signal(33000, p.toIntArray())
    }

    /**
     * Sharp, 38 kHz, 15 bits sent twice: the first frame carries the 5-bit address,
     * 8-bit command, expansion bit (1) and check bit (0); the second frame repeats the
     * address but inverts the low 10 bits (`ir_Sharp.cpp`). No header; the frame is
     * 260 µs mark, 1820 µs one-space / 780 µs zero-space, followed by a ~43.6 ms gap.
     * `subdevice` overrides expansion (bit 0) and check (bit 1); 0 means the standard 1/0.
     */
    fun sharp(address: Int, command: Int, subdevice: Int = 0): Signal {
        val expansion = if (subdevice == 0) 1 else subdevice and 1
        val check = if (subdevice == 0) 0 else (subdevice shr 1) and 1
        val frame = ((address and 0x1F) shl 10) or
            ((command and 0xFF) shl 2) or
            (expansion shl 1) or check
        val p = ArrayList<Int>(64)
        appendSharpFamily(p, frame, header = false)
        p.add(SHARP_GAP)
        appendSharpFamily(p, frame xor 0x3FF, header = false)
        return Signal(38000, p.toIntArray())
    }

    /**
     * Denon (Sharp-family 15-bit), 38 kHz: header 263/789, bit mark 263,
     * one-space 1841, zero-space 789, sent twice with only the address preserved.
     */
    fun denon(address: Int, command: Int): Signal {
        val frame = ((address and 0x1F) shl 10) or ((command and 0xFF) shl 2)
        val p = ArrayList<Int>(70)
        appendSharpFamily(p, frame, header = true)
        p.add(SHARP_GAP)
        appendSharpFamily(p, frame xor 0x3FF, header = true)
        return Signal(38000, p.toIntArray())
    }

    private fun appendSharpFamily(p: ArrayList<Int>, frame: Int, header: Boolean) {
        val bitMark = if (header) 263 else 260
        val oneSpace = if (header) 1841 else 1820
        val zeroSpace = if (header) 789 else 780
        if (header) {
            p.add(263)
            p.add(789)
        }
        for (i in 14 downTo 0) {
            p.add(bitMark)
            p.add(if (((frame shr i) and 1) == 1) oneSpace else zeroSpace)
        }
        p.add(bitMark)
    }

    private const val SHARP_GAP = 43602

    /**
     * Pioneer, 40 kHz: 8500/4225 header, 33 bits LSB first — address, ~address,
     * command, ~command and a trailing zero bit (`ir_pioneer.c`).
     */
    fun pioneer(address: Int, command: Int): Signal {
        val p = ArrayList<Int>(72)
        p.add(8500)
        p.add(4225)

        fun bit(b: Int) {
            p.add(500)
            p.add(if (b == 1) 1500 else 500)
        }

        val addr = address and 0xFF
        val cmd = command and 0xFF
        for (i in 0 until 8) bit((addr shr i) and 1)
        for (i in 0 until 8) bit(((addr.inv() shr i) and 1))
        for (i in 0 until 8) bit((cmd shr i) and 1)
        for (i in 0 until 8) bit(((cmd.inv() shr i) and 1))
        bit(0)
        p.add(500)
        return Signal(40000, p.toIntArray())
    }

    /**
     * RCA, 38 kHz: 4000/4000 header, 24 bits LSB first — 4-bit address, 8-bit command,
     * 4-bit inverted address, 8-bit inverted command (`ir_rca.c`).
     */
    fun rca(address: Int, command: Int): Signal {
        val p = ArrayList<Int>(56)
        p.add(4000)
        p.add(4000)

        fun bit(b: Int) {
            p.add(500)
            p.add(if (b == 1) 2000 else 1000)
        }

        val addr = address and 0x0F
        val cmd = command and 0xFF
        val frame = addr.toLong() or
            (cmd.toLong() shl 4) or
            ((addr.inv() and 0x0F).toLong() shl 12) or
            ((cmd.inv() and 0xFF).toLong() shl 16)
        for (i in 0 until 24) bit(((frame shr i) and 1L).toInt())
        p.add(500)
        return Signal(38000, p.toIntArray())
    }

    /**
     * Sanyo LC7461: a 42-bit NEC variant at 38 kHz — 13-bit address, inverted address,
     * 8-bit command and inverted command.
     */
    fun sanyo(address: Int, command: Int): Signal = nec42(address, command)

    /**
     * Mitsubishi, 33 kHz, 16 bits MSB first (address byte then command byte), no header:
     * 300 µs mark, 2100 µs one-space, 900 µs zero-space (`ir_Mitsubishi.cpp`).
     */
    fun mitsubishi(address: Int, command: Int): Signal {
        val p = ArrayList<Int>(40)

        fun bit(b: Int) {
            p.add(300)
            p.add(if (b == 1) 2100 else 900)
        }

        val frame = ((address and 0xFF) shl 8) or (command and 0xFF)
        for (i in 15 downTo 0) bit((frame shr i) and 1)
        p.add(300)
        return Signal(33000, p.toIntArray())
    }

    /**
     * Philips RC-MM, 36 kHz: 416/277 header, 166 µs bit marks, two bits per symbol
     * MSB first with spaces 277/444/611/777 µs for 00/01/10/11 (`ir_RCMM.cpp`).
     * Encodes the 24-bit frame `address(12) << 12 | command(12)`.
     */
    fun rcmm(address: Int, command: Int): Signal {
        val p = ArrayList<Int>(40)
        p.add(416)
        p.add(277)
        val data = ((address and 0xFFF) shl 12) or (command and 0xFFF)
        for (shift in 22 downTo 0 step 2) {
            val symbol = (data shr shift) and 0x3
            p.add(166)
            p.add(
                when (symbol) {
                    0 -> 277
                    1 -> 444
                    2 -> 611
                    else -> 777
                },
            )
        }
        p.add(166)
        return Signal(36000, p.toIntArray())
    }
}
