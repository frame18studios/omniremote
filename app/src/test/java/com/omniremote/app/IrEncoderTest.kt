package com.omniremote.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import com.omniremote.app.ir.IrEncoder
import com.omniremote.app.ir.IrProtocol

class IrEncoderTest {

    @Test
    fun necFrameHasExpectedShape() {
        val s = IrEncoder.encode(IrProtocol.NEC, 0x01, 0x40)
        assertEquals(38000, s.frequencyHz)
        // 2 header + 32 * (mark + space) + 1 trailing mark
        assertEquals(67, s.pattern.size)
        assertEquals(9000, s.pattern[0])
        assertEquals(4500, s.pattern[1])
        assertEquals(562, s.pattern.last())
    }

    @Test
    fun necExtEncodes16BitAddress() {
        val s = IrEncoder.encode(IrProtocol.NECEXT, 0x0119, 0x01)
        assertEquals(38000, s.frequencyHz)
        assertEquals(67, s.pattern.size)
        assertEquals(9000, s.pattern[0])
        assertEquals(4500, s.pattern[1])
    }

    @Test
    fun konkaHasHeaderAnd16Bits() {
        val s = IrEncoder.encode(IrProtocol.KONKA, 0x19, 0x04)
        assertEquals(38000, s.frequencyHz)
        assertEquals(2998, s.pattern[0])
        assertEquals(2998, s.pattern[1])
        // 2 header + 16 * (mark + space) + 1 stop
        assertEquals(35, s.pattern.size)
    }

    @Test
    fun rc5StartsWithCarrierOn() {
        val s = IrEncoder.encode(IrProtocol.RC5, 0x18, 0x0C)
        assertEquals(36000, s.frequencyHz)
        assertTrue(s.pattern.isNotEmpty())
        assertTrue("first entry must be a mark duration", s.pattern[0] > 0)
        // every entry must be positive
        assertTrue(s.pattern.all { it > 0 })
    }

    @Test
    fun rawRoundTrips() {
        val data = listOf(9000, 4500, 562, 1687, 562)
        val s = IrEncoder.encode(IrProtocol.RAW, 0, 0, rawFrequency = 38000, rawPattern = data)
        assertEquals(38000, s.frequencyHz)
        assertEquals(data, s.pattern.toList())
    }

    /** Reads NEC-style LSB-first bits (mark 562, long space = 1) from a pattern after the header. */
    private fun decodeLsb(pattern: IntArray, bits: Int): Long {
        var value = 0L
        for (i in 0 until bits) {
            val space = pattern[2 + i * 2 + 1]
            if (space > 1000) value = value or (1L shl i)
        }
        return value
    }

    @Test
    fun nec42LayoutMatchesFlipper() {
        val addr = 0x1234 and 0x1FFF
        val cmd = 0x5A
        val s = IrEncoder.encode(IrProtocol.NEC42, 0x1234, cmd)
        assertEquals(38000, s.frequencyHz)
        assertEquals(2 + 42 * 2 + 1, s.pattern.size)
        assertEquals(562, s.pattern.last())
        val expected = (addr.toLong() and 0x1FFF) or
            (((addr.inv() and 0x1FFF).toLong()) shl 13) or
            (cmd.toLong() shl 26) or
            (((cmd.inv() and 0xFF).toLong()) shl 34)
        assertEquals(expected, decodeLsb(s.pattern, 42))
    }

    @Test
    fun nec42extCarries26BitAddressAnd16BitCommand() {
        val addr = 0x2ABCDEF and 0x3FFFFFF
        val cmd = 0xBEEF
        val s = IrEncoder.encode(IrProtocol.NEC42EXT, 0x2ABCDEF, cmd)
        assertEquals(2 + 42 * 2 + 1, s.pattern.size)
        val expected = addr.toLong() or (cmd.toLong() shl 26)
        assertEquals(expected, decodeLsb(s.pattern, 42))
    }

    @Test
    fun repeatFrames() {
        assertEquals(listOf(9000, 2250, 563), IrEncoder.encodeRepeat(IrProtocol.NEC, 1, 2).pattern.toList())
        assertEquals(listOf(9000, 2250, 563), IrEncoder.encodeRepeat(IrProtocol.NEC42EXT, 1, 2).pattern.toList())
        assertEquals(
            listOf(4500, 4500, 550, 1650, 550),
            IrEncoder.encodeRepeat(IrProtocol.SAMSUNG32, 0x0707, 2).pattern.toList(),
        )
        // Non-NEC protocols resend their full frame when held.
        assertEquals(
            IrEncoder.encode(IrProtocol.PIONEER, 0x01, 0x02).pattern.toList(),
            IrEncoder.encodeRepeat(IrProtocol.PIONEER, 0x01, 0x02).pattern.toList(),
        )
    }

    @Test
    fun rcaMatchesFlipper() {
        val addr = 0x0A
        val cmd = 0x5C
        val s = IrEncoder.encode(IrProtocol.RCA, addr, cmd)
        assertEquals(38000, s.frequencyHz)
        assertEquals(4000, s.pattern[0])
        assertEquals(4000, s.pattern[1])
        assertEquals(2 + 24 * 2 + 1, s.pattern.size)
        assertEquals(500, s.pattern.last())
        val expected = (addr and 0xF).toLong() or
            ((cmd and 0xFF).toLong() shl 4) or
            (((addr.inv() and 0xF).toLong()) shl 12) or
            (((cmd.inv() and 0xFF).toLong()) shl 16)
        var decoded = 0L
        for (i in 0 until 24) {
            val space = s.pattern[2 + i * 2 + 1]
            assertTrue(space == 1000 || space == 2000)
            if (space == 2000) decoded = decoded or (1L shl i)
        }
        assertEquals(expected, decoded)
    }

    @Test
    fun pioneerHas33BitsAndTrailingZero() {
        val addr = 0xA5
        val cmd = 0x3C
        val s = IrEncoder.encode(IrProtocol.PIONEER, addr, cmd)
        assertEquals(40000, s.frequencyHz)
        assertEquals(8500, s.pattern[0])
        assertEquals(4225, s.pattern[1])
        assertEquals(2 + 33 * 2 + 1, s.pattern.size)
        var decoded = 0L
        for (i in 0 until 33) {
            val space = s.pattern[2 + i * 2 + 1]
            if (space == 1500) decoded = decoded or (1L shl i)
        }
        val expected = (addr and 0xFF).toLong() or
            (((addr.inv() and 0xFF).toLong()) shl 8) or
            ((cmd and 0xFF).toLong() shl 16) or
            (((cmd.inv() and 0xFF).toLong()) shl 24)
        assertEquals(expected, decoded)
        assertEquals(0, ((decoded shr 32) and 1L).toInt())
    }

    private fun decodeMsbFrame(pattern: IntArray, offset: Int, bits: Int, oneSpace: Int, zeroSpace: Int): Int {
        var value = 0
        for (i in 0 until bits) {
            value = value shl 1
            val space = pattern[offset + i * 2 + 1]
            when (space) {
                oneSpace -> value = value or 1
                zeroSpace -> Unit
                else -> throw AssertionError("unexpected space $space")
            }
        }
        return value
    }

    @Test
    fun sharpSendsTwoFramesSecondInverted() {
        val s = IrEncoder.encode(IrProtocol.SHARP, 0x0C, 0x5A)
        assertEquals(38000, s.frequencyHz)
        assertEquals(260, s.pattern[0]) // no header
        assertEquals(2 * (15 * 2 + 1) + 1, s.pattern.size)
        val frame1 = decodeMsbFrame(s.pattern, 0, 15, 1820, 780)
        assertEquals((0x0C shl 10) or (0x5A shl 2) or 0x2, frame1)
        assertEquals(43602, s.pattern[31])
        val frame2 = decodeMsbFrame(s.pattern, 32, 15, 1820, 780)
        assertEquals(frame1 xor 0x3FF, frame2)
        assertEquals(260, s.pattern.last())
    }

    @Test
    fun denonUsesSharpFamilyTimings() {
        val s = IrEncoder.encode(IrProtocol.DENON, 0x04, 0x21)
        assertEquals(38000, s.frequencyHz)
        assertEquals(263, s.pattern[0])
        assertEquals(789, s.pattern[1])
        assertEquals(2 * (2 + 15 * 2 + 1) + 1, s.pattern.size)
        val frame1 = decodeMsbFrame(s.pattern, 2, 15, 1841, 789)
        assertEquals((0x04 shl 10) or (0x21 shl 2), frame1)
        // Second frame starts after the gap and its own 2-entry header.
        val frame2 = decodeMsbFrame(s.pattern, 36, 15, 1841, 789)
        assertEquals(frame1 xor 0x3FF, frame2)
    }

    @Test
    fun mitsubishiIs16BitsMsbFirstAt33k() {
        val s = IrEncoder.encode(IrProtocol.MITSUBISHI, 0x12, 0x34)
        assertEquals(33000, s.frequencyHz)
        assertEquals(300, s.pattern[0]) // no header
        assertEquals(16 * 2 + 1, s.pattern.size)
        assertEquals(0x1234, decodeMsbFrame(s.pattern, 0, 16, 2100, 900))
        assertEquals(300, s.pattern.last())
    }

    @Test
    fun sanyoIs42BitNecVariant() {
        val s = IrEncoder.encode(IrProtocol.SANYO, 0x1234, 0x56)
        val expected = IrEncoder.encode(IrProtocol.NEC42, 0x1234, 0x56)
        assertEquals(38000, s.frequencyHz)
        assertEquals(expected.pattern.toList(), s.pattern.toList())
    }

    @Test
    fun rcmmEmitsTwoBitSymbolsMsbFirst() {
        val addr = 0xABC
        val cmd = 0x321
        val s = IrEncoder.encode(IrProtocol.RCMM, addr, cmd)
        assertEquals(36000, s.frequencyHz)
        assertEquals(416, s.pattern[0])
        assertEquals(277, s.pattern[1])
        assertEquals(2 + 12 * 2 + 1, s.pattern.size)
        assertEquals(166, s.pattern.last())
        val data = (addr shl 12) or cmd
        val spaces = intArrayOf(277, 444, 611, 777)
        for (i in 0 until 12) {
            assertEquals(166, s.pattern[2 + i * 2])
            val sym = (data shr (22 - i * 2)) and 3
            assertEquals(spaces[sym], s.pattern[2 + i * 2 + 1])
        }
    }

    @Test
    fun rc5xPutsSeventhCommandBitInSecondStartBit() {
        val a = IrEncoder.encode(IrProtocol.RC5X, 0x05, 0x45, toggle = false)
        val b = IrEncoder.encode(IrProtocol.RC5X, 0x05, 0x05, toggle = false)
        assertEquals(36000, a.frequencyHz)
        assertTrue(a.pattern.all { it > 0 })
        assertTrue(a.pattern[0] > 0)
        // Same low six command bits, different 7th bit -> the start of the frame differs.
        assertTrue(!a.pattern.contentEquals(b.pattern))
        val plain = IrEncoder.encode(IrProtocol.RC5, 0x05, 0x05, toggle = false)
        assertEquals(plain.pattern.toList(), b.pattern.toList())
    }

    @Test
    fun rc6ToggleBitIsDoubleWidth() {
        val off = IrEncoder.encode(IrProtocol.RC6, 0x10, 0x20, toggle = false)
        val on = IrEncoder.encode(IrProtocol.RC6, 0x10, 0x20, toggle = true)
        assertEquals(36000, off.frequencyHz)
        assertEquals(2666, off.pattern[0])
        assertTrue(!off.pattern.contentEquals(on.pattern))
        // Same total length: the toggle bit only moves the level switch by half a bit.
        assertEquals(off.pattern.sum(), on.pattern.sum())
        // Toggle = 0 leaves a standalone 888 µs space; toggle = 1 merges 888 into a mark.
        assertTrue(off.pattern.toList().contains(888))
        assertTrue(on.pattern.toList().contains(1332))
    }
}
