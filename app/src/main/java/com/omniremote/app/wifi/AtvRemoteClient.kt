package com.omniremote.app.wifi

import android.content.Context
import android.os.Build
import java.io.InputStream
import java.io.OutputStream
import javax.net.ssl.SSLSocket
import kotlin.concurrent.thread

/**
 * Live connection to an Android TV on port 6466. After [connect] the client
 * handshakes with the TV, then [sendKey] injects Android key events.
 */
class AtvRemoteClient(private val context: Context, private val host: String) {

    @Volatile
    var ready = false
        private set

    @Volatile
    var lastError: String? = null
        private set

    private var socket: SSLSocket? = null
    private var output: OutputStream? = null
    private var input: InputStream? = null

    fun connect(): Boolean {
        return try {
            val ctx = ClientIdentity.sslContext(context)
            val s = ctx.socketFactory.createSocket(host, API_PORT) as SSLSocket
            if (Build.VERSION.SDK_INT >= 24) {
                s.sslParameters = s.sslParameters.apply { endpointIdentificationAlgorithm = null }
            }
            s.startHandshake()
            socket = s
            input = s.inputStream
            output = s.outputStream
            send(configure())
            thread(name = "atv-reader", isDaemon = true) { readLoop() }
            true
        } catch (e: Exception) {
            lastError = e.message
            close()
            false
        }
    }

    /** Injects a key event. `startLong` presses and holds until [endKey]. */
    fun sendKey(code: Int, startLong: Boolean = false): Boolean {
        if (!ready) return false
        return send(keyMessage(code, if (startLong) DIR_START_LONG else DIR_SHORT))
    }

    fun endKey(code: Int): Boolean = send(keyMessage(code, DIR_END_LONG))

    fun close() {
        ready = false
        runCatching { socket?.close() }
        socket = null
        input = null
        output = null
    }

    private fun readLoop() {
        try {
            while (true) {
                val stream = input ?: break
                val msg = ProtoReader.readFramed(stream) ?: break
                handle(msg)
            }
        } catch (_: Exception) {
            // Connection dropped; ready flips below.
        } finally {
            ready = false
        }
    }

    private fun handle(msg: ByteArray) {
        val r = ProtoReader(msg)
        while (r.hasMore()) {
            val (field, wire) = r.tag()
            when (field) {
                FIELD_CONFIGURE -> {
                    // Tell the TV which features we want to use.
                    send(ProtoWriter().message(FIELD_SET_ACTIVE) { int(1, FEATURES) }.toByteArray())
                    r.skip(wire)
                }
                FIELD_PING_REQUEST -> {
                    val nested = ProtoReader(r.bytes())
                    var value = 0
                    while (nested.hasMore()) {
                        val (f, w) = nested.tag()
                        if (f == 1) value = nested.varint() else nested.skip(w)
                    }
                    send(ProtoWriter().message(FIELD_PING_RESPONSE) { int(1, value) }.toByteArray())
                }
                FIELD_START -> {
                    ready = true
                    r.skip(wire)
                }
                else -> r.skip(wire)
            }
        }
    }

    private fun keyMessage(code: Int, direction: Int): ByteArray =
        ProtoWriter().message(FIELD_KEY_INJECT) {
            int(1, code)
            int(2, direction)
        }.toByteArray()

    private fun configure(): ByteArray = ProtoWriter().message(FIELD_CONFIGURE) {
        int(1, FEATURES)
        message(2) {
            int(3, 1)
            string(4, "1")
            string(5, "omniremote")
            string(6, "1.0.0")
        }
    }.toByteArray()

    private fun send(payload: ByteArray): Boolean = try {
        output?.write(ProtoReader.frame(payload))
        output?.flush()
        true
    } catch (e: Exception) {
        false
    }

    companion object {
        private const val API_PORT = 6466

        // Bit flags the TV understands: ping, key, power, volume, app link.
        private const val FEATURES = 1 or 2 or 32 or 64 or 512

        private const val FIELD_CONFIGURE = 1
        private const val FIELD_SET_ACTIVE = 2
        private const val FIELD_PING_REQUEST = 8
        private const val FIELD_PING_RESPONSE = 9
        private const val FIELD_KEY_INJECT = 10
        private const val FIELD_START = 40

        private const val DIR_START_LONG = 1
        private const val DIR_END_LONG = 2
        private const val DIR_SHORT = 3
    }
}
