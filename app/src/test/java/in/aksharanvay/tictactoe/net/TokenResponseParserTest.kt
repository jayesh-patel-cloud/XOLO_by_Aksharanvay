package `in`.aksharanvay.tictactoe.net

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TokenResponseParserTest {

    @Test
    fun readsRootAccessToken() {
        assertEquals("abc", TokenResponseParser.parse("""{"access_token":"abc"}""").accessToken)
    }

    @Test
    fun readsRootToken() {
        assertEquals("abc", TokenResponseParser.parse("""{"token":"abc"}""").accessToken)
    }

    @Test
    fun readsNestedDataToken() {
        assertEquals(
            "abc",
            TokenResponseParser.parse("""{"data":{"access_token":"abc"}}""").accessToken
        )
        assertEquals(
            "abc",
            TokenResponseParser.parse("""{"data":{"token":"abc"}}""").accessToken
        )
    }

    @Test
    fun returnsNullWhenNoTokenIsPresent() {
        assertNull(TokenResponseParser.parse("""{"success":true}""").accessToken)
        assertNull(TokenResponseParser.parse("""{"token":""}""").accessToken)
        assertNull(TokenResponseParser.parse("not json").accessToken)
    }
}
