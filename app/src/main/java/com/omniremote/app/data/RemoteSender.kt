package com.omniremote.app.data

import android.content.Context
import com.omniremote.app.ir.IrTransmitter

/** Sends a single key without any UI, for the home-screen widget and the Quick Settings tile. */
object RemoteSender {

    /** Sends the Power key of the pack locked for [target], if one is locked. */
    fun sendPower(context: Context, target: Target): Boolean {
        val store = RemoteStore(context)
        val packId = store.loadActivePack(target.key) ?: return false
        val device = Library.load(context).firstOrNull { it.id == packId } ?: return false
        val key = device.keys.firstOrNull { k ->
            val u = k.label.uppercase()
            u.contains("POWER") || u.contains("PWR") || u.contains("ON/OFF") || u.contains("STANDBY")
        } ?: return false
        return IrTransmitter(context).send(
            key.protocol, key.address, key.command, key.subdevice,
            key.rawFrequency, key.rawPattern,
        )
    }
}
