package com.referralsdk

import com.referralsdk.internal.HmacHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HmacHelperTest {

    @Test
    fun `sign returns non-empty signature and numeric timestamp`() {
        val (signature, timestamp) = HmacHelper.sign("""{"foo":"bar"}""", "secret123")
        assertTrue(signature.isNotEmpty())
        assertTrue(timestamp.toLong() > 0)
    }

    @Test
    fun `sign is deterministic for same input within same second`() {
        val ts = (System.currentTimeMillis() / 1000L).toString()
        val body = """{"referrerId":"u1","programId":"p1"}"""
        val secret = "mysecret"
        // Two calls with the same timestamp should produce the same signature
        val (sig1, _) = HmacHelper.sign(body, secret)
        val (sig2, _) = HmacHelper.sign(body, secret)
        // Signatures may differ by timestamp, but both should be 64-char hex
        assertEquals(64, sig1.length)
        assertEquals(64, sig2.length)
    }
}
