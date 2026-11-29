package `in`.aksharanvay.tictactoe.net

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactPayloadTest {

    private val draft = ContactDraft(
        name = "  Example User  ",
        email = " user@example.com ",
        phone = "   ",
        subject = " Game feedback ",
        message = " I have a suggestion. "
    )

    @Test
    fun trimsFieldsAndUsesMobileSource() {
        val payload = ContactPayloadFactory.create(
            draft = draft,
            deviceId = "device-1",
            appSlug = "tic-tac-toe"
        )
        val json = JSONObject(payload.toJson())

        assertEquals("tic-tac-toe", json.getString("app_slug"))
        assertEquals("device-1", json.getString("device_id"))
        assertEquals("mobile", json.getString("source"))
        assertEquals("Example User", json.getString("name"))
        assertEquals("user@example.com", json.getString("email"))
        assertEquals("Game feedback", json.getString("subject"))
        assertEquals("I have a suggestion.", json.getString("message"))
        assertTrue(json.isNull("phone"))
    }

    @Test
    fun keepsAProvidedPhone() {
        val payload = ContactPayloadFactory.create(
            draft = draft.copy(phone = " +91 90000 00000 "),
            deviceId = "device-1",
            appSlug = "tic-tac-toe"
        )
        assertEquals("+91 90000 00000", JSONObject(payload.toJson()).getString("phone"))
    }
}
