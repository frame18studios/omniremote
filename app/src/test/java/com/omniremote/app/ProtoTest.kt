package com.omniremote.app

import com.omniremote.app.wifi.ProtoReader
import com.omniremote.app.wifi.ProtoWriter
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayInputStream

class ProtoTest {

    @Test
    fun nestedMessageRoundTrips() {
        val encoded = ProtoWriter().message(10) {
            int(1, 23)
            int(2, 3)
        }.toByteArray()

        val outer = ProtoReader(encoded)
        val (field, wire) = outer.tag()
        assertEquals(10, field)
        assertEquals(2, wire)

        val nested = ProtoReader(outer.bytes())
        val (keyField, _) = nested.tag()
        assertEquals(1, keyField)
        assertEquals(23, nested.varint())
        val (dirField, _) = nested.tag()
        assertEquals(2, dirField)
        assertEquals(3, nested.varint())
    }

    @Test
    fun stringsAndVarintsRoundTrip() {
        val encoded = ProtoWriter()
            .int(1, 611)
            .string(2, "omniremote")
            .toByteArray()

        val r = ProtoReader(encoded)
        val (f1, _) = r.tag()
        assertEquals(1, f1)
        assertEquals(611, r.varint())
        val (f2, _) = r.tag()
        assertEquals(2, f2)
        assertEquals("omniremote", r.string())
    }

    @Test
    fun framedMessageReadsBack() {
        val payload = byteArrayOf(0x08, 0x17, 0x10, 0x03)
        val framed = ProtoReader.frame(payload)
        assertArrayEquals(payload, ProtoReader.readFramed(ByteArrayInputStream(framed)))
    }

    @Test
    fun largeVarintUsesMultipleBytes() {
        val value = 300
        val bytes = ProtoWriter().varint(value).toByteArray()
        assertEquals(2, bytes.size)
        assertEquals(value, ProtoReader(bytes).varint())
    }
}
