package com.omniremote.app.wifi

import android.annotation.SuppressLint
import android.content.Context
import java.io.ByteArrayInputStream
import java.io.File
import java.math.BigInteger
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.Signature
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.security.interfaces.RSAPublicKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * The app's client identity for the Android TV remote protocol: a self-signed RSA
 * certificate kept in a PKCS12 file. The TV remembers it after pairing, so it must
 * stay stable across launches.
 */
object ClientIdentity {

    private const val FILE = "atv_client.p12"
    private const val ALIAS = "atv"

    fun sslContext(context: Context): SSLContext {
        val ks = loadOrCreate(context)
        val kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
        kmf.init(ks, null)
        // The TV presents a self-signed certificate and pairing happens before it can be
        // trusted, so this manager accepts any server certificate on purpose.
        val trustAll = @SuppressLint("CustomX509TrustManager") object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
            override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
            override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
        }
        return SSLContext.getInstance("TLS").apply {
            init(kmf.keyManagers, arrayOf<TrustManager>(trustAll), null)
        }
    }

    fun certificate(context: Context): X509Certificate =
        loadOrCreate(context).getCertificate(ALIAS) as X509Certificate

    private fun loadOrCreate(context: Context): KeyStore {
        val file = File(context.filesDir, FILE)
        val ks = KeyStore.getInstance("PKCS12")
        if (file.exists()) {
            file.inputStream().use { ks.load(it, null) }
            return ks
        }
        ks.load(null, null)
        val generator = KeyPairGenerator.getInstance("RSA")
        generator.initialize(2048)
        val pair = generator.generateKeyPair()
        val cert = SelfSignedCertificate.create(pair, "omniremote")
        ks.setKeyEntry(ALIAS, pair.private, null, arrayOf(cert))
        file.outputStream().use { ks.store(it, null) }
        return ks
    }
}

/** Hand-rolled DER X.509 v1 certificate, since Android has no public cert builder. */
internal object SelfSignedCertificate {

    private val SHA256_RSA = "1.2.840.113549.1.1.11"
    private val RSA = "1.2.840.113549.1.1.1"
    private val CN = "2.5.4.3"

    fun create(pair: KeyPair, commonName: String): X509Certificate {
        val publicKey = pair.public as RSAPublicKey
        val algId = seq(oid(SHA256_RSA), der(0x05, ByteArray(0)))
        val name = seq(der(0x31, seq(oid(CN), utf8(commonName))))

        val now = System.currentTimeMillis()
        val fmt = SimpleDateFormat("yyMMddHHmmss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("GMT")
        }
        val notBefore = fmt.format(Date(now - 24L * 60 * 60 * 1000))
        val notAfter = fmt.format(Date(now + 3650L * 24 * 60 * 60 * 1000))
        val validity = seq(der(0x17, notBefore.toByteArray()), der(0x17, notAfter.toByteArray()))

        val spki = seq(
            seq(oid(RSA), der(0x05, ByteArray(0))),
            der(0x03, byteArrayOf(0) + seq(int(publicKey.modulus), int(publicKey.publicExponent))),
        )

        val tbs = seq(
            int(BigInteger.valueOf(1000)),
            algId,
            name,
            validity,
            name,
            spki,
        )

        val signature = Signature.getInstance("SHA256withRSA").run {
            initSign(pair.private)
            update(tbs)
            sign()
        }
        val cert = seq(tbs, algId, der(0x03, byteArrayOf(0) + signature))
        return CertificateFactory.getInstance("X.509")
            .generateCertificate(ByteArrayInputStream(cert)) as X509Certificate
    }

    private fun der(tag: Int, content: ByteArray): ByteArray = byteArrayOf(tag.toByte()) + length(content.size) + content

    private fun length(len: Int): ByteArray = when {
        len < 0x80 -> byteArrayOf(len.toByte())
        len < 0x100 -> byteArrayOf(0x81.toByte(), len.toByte())
        len < 0x10000 -> byteArrayOf(0x82.toByte(), (len shr 8).toByte(), len.toByte())
        else -> byteArrayOf(0x83.toByte(), (len shr 16).toByte(), (len shr 8).toByte(), len.toByte())
    }

    private fun seq(vararg parts: ByteArray): ByteArray = der(0x30, parts.fold(ByteArray(0)) { a, b -> a + b })

    private fun int(value: BigInteger): ByteArray = der(0x02, value.toByteArray())

    private fun utf8(value: String): ByteArray = der(0x0C, value.toByteArray())

    private fun oid(value: String): ByteArray {
        val arcs = value.split('.').map { it.toLong() }
        val body = java.io.ByteArrayOutputStream()
        fun writeBase128(v: Long) {
            var n = v
            val tmp = ArrayList<Int>()
            do {
                tmp.add((n and 0x7F).toInt())
                n = n shr 7
            } while (n > 0)
            for (i in tmp.indices.reversed()) {
                val b = tmp[i] or if (i > 0) 0x80 else 0
                body.write(b)
            }
        }
        writeBase128(arcs[0] * 40 + arcs[1])
        for (i in 2 until arcs.size) writeBase128(arcs[i])
        return der(0x06, body.toByteArray())
    }
}
