package com.omniremote.app

import com.omniremote.app.ir.FlipperIrParser
import com.omniremote.app.ir.IrProtocol
import com.omniremote.app.model.IrKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Parses every bundled pack so a broken or mis-named pack fails the build instead of the
 * remote. Runs from the app module directory, where Gradle starts unit tests.
 */
class PackIntegrityTest {

    private val packsDir: File = listOf(File("src/main/assets/packs"), File("app/src/main/assets/packs"))
        .firstOrNull { it.isDirectory }
        ?: error("Bundled packs directory not found")

    private fun pack(name: String): List<IrKey> {
        val file = File(packsDir, name)
        assertTrue("Missing pack $name", file.isFile)
        return FlipperIrParser.parse(file.readText())
    }

    private fun labels(keys: List<IrKey>) = keys.map { it.label }

    @Test
    fun everyBundledPackParses() {
        val files = packsDir.listFiles { f -> f.extension == "ir" }.orEmpty()
        assertTrue("No packs found in $packsDir", files.isNotEmpty())
        for (file in files) {
            val keys = FlipperIrParser.parse(file.readText())
            assertTrue("${file.name} parsed to no keys", keys.isNotEmpty())
            for (key in keys) {
                assertTrue("${file.name} has a blank key label", key.label.isNotBlank())
                if (key.protocol == IrProtocol.RAW) {
                    assertTrue("${file.name}/${key.label} is raw without a pattern", key.rawPattern.size >= 2)
                    assertTrue("${file.name}/${key.label} has a bad frequency", key.rawFrequency in 15000..60000)
                }
            }
        }
    }

    @Test
    fun bplTvHasNamedKeysOnly() {
        val labels = labels(pack("BPL_TV-Code1.ir"))
        assertTrue("MUTE" in labels)
        assertTrue("UP" in labels)
        assertTrue("DOWN" in labels)
        assertFalse("BPL pack still has an unnamed key", "Unknown" in labels)
    }

    @Test
    fun videoconSatHasFullDpad() {
        val keys = pack("VIDEOCON_SAT.ir")
        val labels = labels(keys)
        for (name in listOf("UP", "DOWN", "LEFT", "RIGHT", "OK")) {
            assertTrue("d2h pack is missing $name", name in labels)
        }
        assertEquals("Only the one unidentifiable key should stay unnamed", 1, labels.count { it == "Unknown" })
    }

    @Test
    fun videoconTvHasFullDpad() {
        val labels = labels(pack("VIDEOCON_TV.ir"))
        for (name in listOf("UP", "DOWN", "LEFT", "RIGHT", "OK", "BACK")) {
            assertTrue("Videocon TV pack is missing $name", name in labels)
        }
    }
}
