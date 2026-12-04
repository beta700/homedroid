package dev.homedroid

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AdGuardClientsCoreTest {
    @Test fun mapsTailnetIpv4ToLoopback() {
        assertEquals("127.78.145.66", AdGuardClientsCore.synthetic("100.78.145.66"))
        assertEquals("127.72.53.126", AdGuardClientsCore.synthetic("100.72.53.126"))
    }

    @Test fun trimsWhitespace() {
        assertEquals("127.1.2.3", AdGuardClientsCore.synthetic(" 100.1.2.3 "))
    }

    @Test fun rejectsNonIpv4() {
        assertNull(AdGuardClientsCore.synthetic("fd7a:115c:a1e0::1"))
        assertNull(AdGuardClientsCore.synthetic("100.64.0"))
        assertNull(AdGuardClientsCore.synthetic("100.64.0.999"))
        assertNull(AdGuardClientsCore.synthetic("not-an-ip"))
        assertNull(AdGuardClientsCore.synthetic(""))
    }
}
