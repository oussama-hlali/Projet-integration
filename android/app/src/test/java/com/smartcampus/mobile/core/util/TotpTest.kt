package com.smartcampus.mobile.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests JVM sans Android : le helper ne dépend que de java.security et kotlin. */
class TotpTest {

    @Test
    fun rfc6238VectorMatchesBackend() {
        // RFC 6238 : secret Base32 de "12345678901234567890", T = 59 s => pas 1.
        val secret = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ"
        assertEquals("287082", Totp.code(secret, 1))
    }

    @Test
    fun secretIsCaseAndSpaceInsensitive() {
        val secret = "gezd gnbv gy3t qojq gezd gnbv gy3t qojq"
        assertEquals("287082", Totp.code(secret, 1))
    }

    @Test
    fun blankSecretHasNoCode() {
        assertEquals("", Totp.currentCode(""))
    }

    @Test
    fun currentCodeHasSixDigits() {
        val code = Totp.currentCode("JBSWY3DPEHPK3PXP")
        assertEquals(6, code.length)
        assertTrue(code.all { it in '0'..'9' })
    }
}
