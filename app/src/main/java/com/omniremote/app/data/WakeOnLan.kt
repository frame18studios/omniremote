package com.omniremote.app.data

import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

/** Sends the standard Wake-on-LAN magic packet so a sleeping TV can be woken over Wi-Fi. */
object WakeOnLan {

    fun send(mac: String): Boolean {
        val clean = mac.replace(Regex("[^0-9A-Fa-f]"), "")
        if (clean.length != 12) return false
        return runCatching {
            val macBytes = ByteArray(6) { i ->
                clean.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
            val packet = ByteArray(6 + 16 * 6)
            for (i in 0 until 6) packet[i] = 0xFF.toByte()
            for (i in 0 until 16) macBytes.copyInto(packet, 6 + i * 6)

            val address = InetAddress.getByName("255.255.255.255")
            DatagramSocket().use { socket ->
                socket.broadcast = true
                socket.send(DatagramPacket(packet, packet.size, address, 9))
            }
            true
        }.getOrDefault(false)
    }
}
