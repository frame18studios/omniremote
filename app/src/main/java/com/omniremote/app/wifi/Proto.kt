package com.omniremote.app.wifi

import java.io.ByteArrayOutputStream

/** Minimal protobuf writer: varints and length-delimited fields are all the TV protocol needs. */
class ProtoWriter {

    private val out = ByteArrayOutputStream()

    fun varint(value: Int): ProtoWriter = varint(value.toLong() and 0xFFFFFFFFL)

    fun varint(value: Long): ProtoWriter {
        var v = value
        while (v and 0x7FL.inv() != 0L) {
            out.write(((v and 0x7F) or 0x80).toInt())
            v = v ushr 7
        }
        out.write(v.toInt())
        return this
    }

    fun tag(field: Int, wire: Int): ProtoWriter = varint((field shl 3) or wire)

    fun int(field: Int, value: Int): ProtoWriter = tag(field, 0).varint(value)

    fun bytes(field: Int, value: ByteArray): ProtoWriter {
        tag(field, 2).varint(value.size)
        out.write(value)
        return this
    }

    fun string(field: Int, value: String): ProtoWriter = bytes(field, value.toByteArray())

    fun message(field: Int, block: ProtoWriter.() -> Unit): ProtoWriter {
        val nested = ProtoWriter()
        nested.block()
        return bytes(field, nested.toByteArray())
    }

    fun raw(value: ByteArray): ProtoWriter {
        out.write(value)
        return this
    }

    fun toByteArray(): ByteArray = out.toByteArray()
}

/** Minimal protobuf reader walking one message's fields. */
class ProtoReader(private val data: ByteArray) {

    private var pos = 0

    fun hasMore(): Boolean = pos < data.size

    fun varint(): Int {
        var result = 0
        var shift = 0
        while (true) {
            val b = data[pos++].toInt() and 0xFF
            result = result or ((b and 0x7F) shl shift)
            if (b and 0x80 == 0) return result
            shift += 7
        }
    }

    fun tag(): Pair<Int, Int> {
        val t = varint()
        return (t ushr 3) to (t and 7)
    }

    fun bytes(): ByteArray {
        val len = varint()
        val b = data.copyOfRange(pos, pos + len)
        pos += len
        return b
    }

    fun string(): String = String(bytes())

    fun skip(wire: Int) {
        when (wire) {
            0 -> varint()
            2 -> pos += varint()
            1 -> pos += 8
            5 -> pos += 4
            else -> throw IllegalStateException("Unsupported wire type $wire")
        }
    }

    companion object {
        /** Reads one varint-length-prefixed protobuf message from a stream. */
        fun readFramed(input: java.io.InputStream): ByteArray? {
            val length = readVarint(input) ?: return null
            if (length <= 0 || length > 1_000_000) return null
            val buf = ByteArray(length)
            var read = 0
            while (read < length) {
                val n = input.read(buf, read, length - read)
                if (n < 0) return null
                read += n
            }
            return buf
        }

        private fun readVarint(input: java.io.InputStream): Int? {
            var result = 0
            var shift = 0
            while (shift < 35) {
                val b = input.read()
                if (b < 0) return null
                result = result or ((b and 0x7F) shl shift)
                if (b and 0x80 == 0) return result
                shift += 7
            }
            return null
        }

        fun frame(payload: ByteArray): ByteArray {
            val w = ProtoWriter().varint(payload.size)
            return w.toByteArray() + payload
        }
    }
}
