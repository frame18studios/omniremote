package com.omniremote.app.wifi

import android.content.Context
import android.os.Build
import java.io.InputStream
import java.io.OutputStream
import java.math.BigInteger
import java.security.MessageDigest
import java.security.cert.X509Certificate
import java.security.interfaces.RSAPublicKey
import javax.net.ssl.SSLSocket

/**
 * Android TV pairing (protocol v2, TLS on port 6467).
 *
 * [start] runs the handshake up to the point where the TV shows a 6-digit code;
 * [finish] proves we can see that code, which pairs the TV with our client certificate.
 */
class PairingSession(private val context: Context, private val host: String) {

    private var socket: SSLSocket? = null
    private var input: InputStream? = null
    private var output: OutputStream? = null

    fun start(): Boolean {
        return try {
            val ctx = ClientIdentity.sslContext(context)
            val s = ctx.socketFactory.createSocket(host, PAIR_PORT) as SSLSocket
            if (Build.VERSION.SDK_INT >= 24) {
                s.sslParameters = s.sslParameters.apply { endpointIdentificationAlgorithm = null }
            }
            s.startHandshake()
            socket = s
            input = s.inputStream
            output = s.outputStream

            send(
                outer {
                    message(10) {
                        string(1, "atvremote")
                        string(2, "OmniRemote")
                    }
                },
            )
            val ack = read() ?: return false
            if (!hasField(ack, 11)) return false

            send(
                outer {
                    message(20) {
                        message(1) {
                            int(1, ENCODING_HEX)
                            int(2, PIN_LENGTH)
                        }
                        int(3, ROLE_INPUT)
                    }
                },
            )
            val options = read() ?: return false
            if (!hasField(options, 20)) return false

            send(
                outer {
                    message(30) {
                        message(1) {
                            int(1, ENCODING_HEX)
                            int(2, PIN_LENGTH)
                        }
                        int(2, ROLE_INPUT)
                    }
                },
            )
            val configAck = read() ?: return false
            hasField(configAck, 31)
        } catch (e: Exception) {
            close()
            false
        }
    }

    /** Sends the proof for the code shown on the TV. Returns true when the TV accepts it. */
    fun finish(pin: String): Boolean {
        val clean = pin.trim().uppercase()
        if (clean.length != PIN_LENGTH || clean.any { it !in "0123456789ABCDEF" }) return false
        return try {
            val clientKey = ClientIdentity.certificate(context).publicKey as RSAPublicKey
            val serverCert = socket?.session?.peerCertificates?.firstOrNull() as? X509Certificate
                ?: return false
            val serverKey = serverCert.publicKey as RSAPublicKey

            val digest = MessageDigest.getInstance("SHA-256")
            digest.update(clientKey.modulus.unsignedBytes())
            digest.update(clientKey.publicExponent.unsignedBytes())
            digest.update(serverKey.modulus.unsignedBytes())
            digest.update(serverKey.publicExponent.unsignedBytes())
            digest.update(clean.substring(2).chunked(2).map { it.toInt(16).toByte() }.toByteArray())
            val hash = digest.digest()
            if ((hash[0].toInt() and 0xFF) != clean.substring(0, 2).toInt(16)) return false

            send(outer { bytes(40, ProtoWriter().bytes(1, hash).toByteArray()) })
            val ack = read() ?: return false
            val ok = hasField(ack, 41)
            close()
            ok
        } catch (e: Exception) {
            close()
            false
        }
    }

    fun close() {
        runCatching { socket?.close() }
        socket = null
        input = null
        output = null
    }

    private fun outer(block: ProtoWriter.() -> Unit): ByteArray = ProtoWriter().apply {
        int(1, PROTOCOL_VERSION)
        int(2, STATUS_OK)
        block()
    }.toByteArray()

    private fun send(payload: ByteArray) {
        output?.write(ProtoReader.frame(payload))
        output?.flush()
    }

    private fun read(): ByteArray? = input?.let { ProtoReader.readFramed(it) }

    private fun hasField(msg: ByteArray, field: Int): Boolean {
        val r = ProtoReader(msg)
        while (r.hasMore()) {
            val (f, w) = r.tag()
            if (f == field) return true
            r.skip(w)
        }
        return false
    }

    private fun BigInteger.unsignedBytes(): ByteArray {
        val b = toByteArray()
        return if (b.size > 1 && b[0] == 0.toByte()) b.copyOfRange(1, b.size) else b
    }

    companion object {
        const val PAIR_PORT = 6467
        private const val PROTOCOL_VERSION = 2
        private const val STATUS_OK = 200
        private const val ENCODING_HEX = 3
        private const val ROLE_INPUT = 1
        private const val PIN_LENGTH = 6
    }
}
