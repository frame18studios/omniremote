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
}
