package com.omniremote.app

import com.omniremote.app.data.CodeImport
import com.omniremote.app.ir.FlipperIrParser
import com.omniremote.app.ir.IrEncoder
import com.omniremote.app.ir.IrProtocol
import com.omniremote.app.model.IrKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.roundToInt

class CodeImportTest {

    @Test
    fun necextCarriesFull16BitCommand() {
        val address = 0x0119
        val command = 0x1234
        val s = IrEncoder.encode(IrProtocol.NECEXT, address, command)
        assertEquals(38000, s.frequencyHz)
        assertEquals(67, s.pattern.size)
        val frame = (address.toLong() and 0xFFFF) or ((command.toLong() and 0xFFFF) shl 16)
        var decoded = 0L
        for (i in 0 until 32) {
            val space = s.pattern[2 + i * 2 + 1]
            if (space > 1000) decoded = decoded or (1L shl i)
        }
        assertEquals(frame, decoded)
    }

    @Test
    fun necRepeatIsShortBurst() {
        val repeat = IrEncoder.encodeRepeat(IrProtocol.NECEXT, 0x0119, 0x01)
        assertEquals(38000, repeat.frequencyHz)
        assertEquals(listOf(9000, 2250, 563), repeat.pattern.toList())
    }

    @Test
    fun parsesFlipperText() {
        val text = """
            Filetype: IR signals file
            Version: 1
            #
            name: POWER
            type: parsed
            protocol: NECext
            address: 19 01 00 00
            command: 04 00 00 00
            #
            name: VOL+
            type: raw
            frequency: 38000
            data: 9000 4500 560 560 560 1690
            #
        """.trimIndent()
        val keys = CodeImport.parseAuto(text)
        assertEquals(2, keys.size)
        assertEquals(IrProtocol.NECEXT, keys[0].protocol)
        assertEquals(0x0119, keys[0].address)
        assertEquals(0x04, keys[0].command)
        assertEquals(IrProtocol.RAW, keys[1].protocol)
        assertEquals(listOf(9000, 4500, 560, 560, 560, 1690), keys[1].rawPattern)
    }

    @Test
    fun parsesProntoHex() {
        val period = 1_000_000.0 / 38000.0
        fun units(us: Int) = (us / period).roundToInt().toString(16).uppercase().padStart(4, '0')
        val pronto = listOf("0000", "006D", "0002", "0000", units(9000), units(4500), units(562), units(1687)).joinToString(" ")
        val key = CodeImport.parseAuto(pronto)
        assertEquals(1, key.size)
        val k = key[0]
        assertEquals(IrProtocol.RAW, k.protocol)
        assertTrue(abs(k.rawFrequency - 38000) <= 100)
        assertEquals(4, k.rawPattern.size)
        assertTrue(abs(k.rawPattern[0] - 9000) <= 30)
        assertTrue(abs(k.rawPattern[1] - 4500) <= 30)
        assertTrue(abs(k.rawPattern[2] - 562) <= 30)
        assertTrue(abs(k.rawPattern[3] - 1687) <= 30)
    }

    @Test
    fun parsesLircRawCodes() {
        val lirc = """
            begin remote
              name test
              frequency 38000
              begin raw_codes
                name POWER
                data 9000 4500 560 1690 560 560
                name MUTE
                data 9000 4500 560 560 560 1690 560
              end raw_codes
            end remote
        """.trimIndent()
        val keys = CodeImport.parseLirc(lirc)
        assertEquals(2, keys.size)
        assertEquals("POWER", keys[0].label)
        assertEquals(listOf(9000, 4500, 560, 1690, 560, 560), keys[0].rawPattern)
        assertEquals("MUTE", keys[1].label)
        assertEquals(38000, keys[1].rawFrequency)
    }

    @Test
    fun flipperExportRoundTrips() {
        val original = listOf(
            IrKey("POWER", IrProtocol.NECEXT, 0x0119, 0x04),
            IrKey("VOL+", IrProtocol.NECEXT, 0x0119, 0x1F),
            IrKey("Custom raw", IrProtocol.RAW, rawFrequency = 36000, rawPattern = listOf(9000, 4500, 560, 1690, 560)),
        )
        val text = CodeImport.toFlipper(original)
        val reparsed = FlipperIrParser.parse(text)
        assertEquals(3, reparsed.size)
        assertEquals("POWER", reparsed[0].label)
        assertEquals(IrProtocol.NECEXT, reparsed[0].protocol)
        assertEquals(0x0119, reparsed[0].address)
        assertEquals(0x04, reparsed[0].command)
        assertEquals("VOL+", reparsed[1].label)
        assertEquals(0x1F, reparsed[1].command)
        assertEquals(IrProtocol.RAW, reparsed[2].protocol)
        assertEquals(36000, reparsed[2].rawFrequency)
        assertEquals(original[2].rawPattern, reparsed[2].rawPattern)
    }

    @Test
    fun rejectsUnrecognisedText() {
        assertTrue(CodeImport.parseAuto("hello world, not a remote code").isEmpty())
        assertNull(CodeImport.parsePronto("0000"))
    }
}
