package dev.homedroid

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.util.Base64

class DohCoreTest {
    @Test fun decodesTheGetFormOfAQuery() {
        val query = ByteArray(12) { it.toByte() }
        val encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(query)
        assertArrayEquals(query, DohCore.decodeQuery(encoded))
        assertArrayEquals(query, DohCore.decodeQuery(Base64.getUrlEncoder().encodeToString(query)))
        assertNull(DohCore.decodeQuery(null))
        assertNull(DohCore.decodeQuery(""))
        assertNull(DohCore.decodeQuery("not base64 !!"))
    }

    @Test fun onlyAcceptsPlausibleDnsMessages() {
        assertFalse(DohCore.isQuery(null))
        assertFalse(DohCore.isQuery(ByteArray(11)))
        assertTrue(DohCore.isQuery(ByteArray(12)))
        assertTrue(DohCore.isQuery(ByteArray(512)))
        assertFalse(DohCore.isQuery(ByteArray(4097)))
    }

    @Test fun forwardsAQueryToTheUpstreamAndReturnsTheAnswer() {
        val upstream = DatagramSocket(0, InetAddress.getLoopbackAddress())
        try {
            val answer = byteArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13)
            val echo = Thread {
                val buf = ByteArray(512)
                val request = DatagramPacket(buf, buf.size)
                upstream.receive(request)
                upstream.send(DatagramPacket(answer, answer.size, request.address, request.port))
            }.apply { isDaemon = true; start() }
            val query = ByteArray(12) { 0x7f }
            assertArrayEquals(answer, Doh.forward(query, upstream.localPort))
            echo.join(2000)
        } finally {
            upstream.close()
        }
    }

    @Test fun aDeadUpstreamReturnsNullInsteadOfThrowing() {
        // Nothing listens here; forward must give up quietly.
        assertNull(Doh.forward(ByteArray(12), 1))
    }
}
