package com.omniremote.app.ir

import android.content.Context
import android.hardware.ConsumerIrManager

/** Thin wrapper around Android's ConsumerIrManager. */
class IrTransmitter(context: Context) {

    private val manager: ConsumerIrManager? =
        context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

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
    ): Boolean = transmit(
        IrEncoder.encode(protocol, address, command, subdevice, rawFrequency, rawPattern),
    )
}
