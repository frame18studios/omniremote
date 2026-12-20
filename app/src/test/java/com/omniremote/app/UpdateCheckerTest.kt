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
}
