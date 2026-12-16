package com.omniremote.app.ir

import android.content.Context
import android.hardware.ConsumerIrManager

/** Thin wrapper around Android's ConsumerIrManager. */
class IrTransmitter(context: Context) {

    private val manager: ConsumerIrManager? =
        context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    /** Toggle bit for RC5/RC6: flips on each new press and stays fixed while repeating a hold. */
    private var rcToggle = false

    val hasEmitter: Boolean
        get() = manager?.hasIrEmitter() == true

    fun transmit(signal: Signal): Boolean {
        val m = manager ?: return false
        if (!m.hasIrEmitter()) return false
        return try {
            m.transmit(signal.frequencyHz, signal.pattern)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun send(
        protocol: IrProtocol,
        address: Int,
        command: Int,
        subdevice: Int = 0,
        rawFrequency: Int = 38000,
        rawPattern: List<Int> = emptyList(),
    ): Boolean {
        if (usesToggle(protocol)) rcToggle = !rcToggle
        val signal = IrEncoder.encode(
            protocol, address, command, subdevice, rawFrequency, rawPattern,
            toggle = rcToggle,
        )
        return transmit(signal)
    }

    /** Sends the protocol's repeat frame (e.g. the short NEC repeat burst). */
    fun sendRepeat(
        protocol: IrProtocol,
        address: Int,
        command: Int,
        subdevice: Int = 0,
        rawFrequency: Int = 38000,
        rawPattern: List<Int> = emptyList(),
    ): Boolean = transmit(
        IrEncoder.encodeRepeat(
            protocol, address, command, subdevice, rawFrequency, rawPattern,
            toggle = rcToggle,
        ),
    )

    /** Sends a train of short pulses, used by the camera-based emitter check. */
    fun sendTestPulse(): Boolean {
        val pattern = IntArray(600) { 500 }
        return transmit(Signal(38000, pattern))
    }

    private fun usesToggle(protocol: IrProtocol): Boolean = when (protocol) {
        IrProtocol.RC5, IrProtocol.RC5X, IrProtocol.RC6, IrProtocol.RC6A -> true
        else -> false
    }
}
