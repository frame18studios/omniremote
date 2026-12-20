package com.omniremote.app

import com.omniremote.app.update.UpdateChecker
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {

    @Test
    fun newerVersionsAreDetected() {
        assertTrue(UpdateChecker.isNewer("1.5.0", "1.4.0"))
        assertTrue(UpdateChecker.isNewer("1.4.1", "1.4.0"))
        assertTrue(UpdateChecker.isNewer("1.4.0", "1.3.3"))
        assertTrue(UpdateChecker.isNewer("1.10.0", "1.9.9"))
        assertTrue(UpdateChecker.isNewer("2.0", "1.99.99"))
        assertTrue(UpdateChecker.isNewer("v1.5.0", "1.4.0"))
    }

    @Test
    fun sameOrOlderVersionsAreNotNewer() {
        assertFalse(UpdateChecker.isNewer("1.4.0", "1.4.0"))
        assertFalse(UpdateChecker.isNewer("1.3.3", "1.4.0"))
        assertFalse(UpdateChecker.isNewer("v1.4", "1.4.0"))
        assertFalse(UpdateChecker.isNewer("1.4.0.0", "1.4"))
    }

    @Test
    fun releaseNotesAreShownAsPlainText() {
        val notes = UpdateChecker.plainNotes(
            """
            ## What's Changed
            * Fix the updater by @frame18 in #12

            **Full Changelog**: https://github.com/frame18studios/omniremote/compare/v1.5.0...v1.5.1
            """.trimIndent(),
        )
        assertFalse(notes.contains("**"))
        assertFalse(notes.contains("##"))
        assertTrue(notes.contains("What's Changed"))
        assertTrue(notes.contains("Full Changelog: https://github.com"))
    }
}
