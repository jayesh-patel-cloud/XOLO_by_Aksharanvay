package `in`.aksharanvay.tictactoe.net

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class RequestSignerTest {

    @Test
    fun matchesKnownHmacVector() {
        assertEquals(
            "ad9d6413441c6e6d3e93f3797e2921f5666221e7244a5692c1f2a4d20d1dd1b5",
            RequestSigner.signature("secret", 1_700_000_000L, "/api/v1/token")
        )
    }

    @Test
    fun headerCombinesTimestampAndHash() {
        assertEquals(
            "1700000000:ad9d6413441c6e6d3e93f3797e2921f5666221e7244a5692c1f2a4d20d1dd1b5",
            RequestSigner.header("secret", 1_700_000_000L, "/api/v1/token")
        )
    }

    @Test
    fun signatureChangesWithPathAndTimestamp() {
        val base = RequestSigner.signature("secret", 1_700_000_000L, "/api/v1/token")
        assertNotEquals(
            base,
            RequestSigner.signature("secret", 1_700_000_001L, "/api/v1/token")
        )
        assertNotEquals(
            base,
            RequestSigner.signature("secret", 1_700_000_000L, "/api/v1/contact-us")
        )
    }
}
