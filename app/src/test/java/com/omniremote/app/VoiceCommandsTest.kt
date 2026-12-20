package com.omniremote.app

import com.omniremote.app.data.parseVoiceCommand
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceCommandsTest {

    @Test
    fun mapsCommonCommands() {
        assertEquals(listOf("VOL+"), parseVoiceCommand("volume up")?.keys)
        assertEquals(listOf("VOL-"), parseVoiceCommand("turn the volume down")?.keys)
        assertEquals(listOf("MUTE"), parseVoiceCommand("mute")?.keys)
        assertEquals(listOf("CH+"), parseVoiceCommand("next channel")?.keys)
        assertEquals(listOf("CH-"), parseVoiceCommand("channel down")?.keys)
        assertEquals(listOf("POWER"), parseVoiceCommand("turn off")?.keys)
        assertEquals(listOf("BACK"), parseVoiceCommand("go back")?.keys)
        assertEquals(listOf("OK"), parseVoiceCommand("okay")?.keys)
        assertEquals(listOf("HOME"), parseVoiceCommand("go home")?.keys)
    }

    @Test
    fun mapsChannelNumbers() {
        assertEquals(listOf("5"), parseVoiceCommand("channel five")?.keys)
        assertEquals(listOf("1", "2", "3"), parseVoiceCommand("channel one two three")?.keys)
        assertEquals(listOf("2", "3"), parseVoiceCommand("channel twenty three")?.keys)
        assertEquals(listOf("4"), parseVoiceCommand("4")?.keys)
        assertEquals("Channel 23", parseVoiceCommand("go to channel 23")?.label)
    }

    @Test
    fun ignoresUnknownPhrases() {
        assertNull(parseVoiceCommand(""))
        assertNull(parseVoiceCommand("blah blah"))
    }
}
