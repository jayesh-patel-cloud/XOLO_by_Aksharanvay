package `in`.aksharanvay.tictactoe.net

import org.junit.Assert.assertEquals
import org.junit.Test

class JsonTest {

    @Test
    fun writesPrimitiveFieldsInOrder() {
        val json = Json.objectOf(
            listOf(
                "name" to "XOLO",
                "build" to 1,
                "enabled" to true,
                "missing" to null
            )
        )
        assertEquals("""{"name":"XOLO","build":1,"enabled":true,"missing":null}""", json)
    }

    @Test
    fun escapesQuotesBackslashesAndControlCharacters() {
        val json = Json.objectOf(listOf("text" to "a\"b\\c\nd\te"))
        assertEquals("""{"text":"a\"b\\c\nd\te"}""", json)
    }

    @Test
    fun supportsNestedObjectsAndArrays() {
        val json = Json.objectOf(
            listOf(
                "data" to mapOf("token" to "abc"),
                "list" to listOf(1, "two", null)
            )
        )
        assertEquals("""{"data":{"token":"abc"},"list":[1,"two",null]}""", json)
    }
}
