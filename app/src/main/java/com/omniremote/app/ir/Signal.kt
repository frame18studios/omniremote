package com.omniremote.app.ir

/** A ready-to-transmit IR signal: carrier frequency (Hz) + alternating on/off microsecond pattern. */
data class Signal(
    val frequencyHz: Int,
    val pattern: IntArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Signal) return false
        return frequencyHz == other.frequencyHz && pattern.contentEquals(other.pattern)
    }

    override fun hashCode(): Int = 31 * frequencyHz + pattern.contentHashCode()
}
