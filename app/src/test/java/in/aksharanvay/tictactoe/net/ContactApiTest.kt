package `in`.aksharanvay.tictactoe.net

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactApiTest {

    private class FakeTransport(
        private val response: HttpResponse
    ) : HttpTransport {
        var call: Triple<String, Map<String, String>, String>? = null

        override fun post(url: String, headers: Map<String, String>, body: String): HttpResponse {
            call = Triple(url, headers, body)
            return response
        }
    }

    private val payload = ContactPayloadFactory.create(
        draft = ContactDraft(
            name = "Example User",
            email = "user@example.com",
            phone = "",
            subject = "Game feedback",
            message = "A suggestion"
        ),
        deviceId = "device-1",
        appSlug = "tic-tac-toe"
    )

    @Test
    fun postsSignedMobilePayloadToContactPath() {
        val transport = FakeTransport(HttpResponse(200, "{}"))
        val api = ContactApi(
            baseUrl = "https://api.example.test",
            secret = "secret",
            transport = transport,
            nowSeconds = { 1_700_000_000L }
        )

        val result = api.submit(payload)

        assertTrue(result.isSuccess)
        val call = transport.call!!
        assertEquals("https://api.example.test/api/v1/contact-us", call.first)
        assertEquals(
            RequestSigner.header("secret", 1_700_000_000L, "/api/v1/contact-us"),
            call.second["X-Signature"]
        )
        assertTrue(call.third.contains(""""source":"mobile""""))
        assertTrue(call.third.contains(""""app_slug":"tic-tac-toe""""))
    }

    @Test
    fun reportsValidationErrorsFromTheBackend() {
        val transport = FakeTransport(HttpResponse(422, "invalid"))
        val result = ContactApi(
            baseUrl = "https://api.example.test",
            secret = "secret",
            transport = transport
        ).submit(payload)

        assertTrue(result.isFailure)
        assertEquals(422, (result.exceptionOrNull() as ApiException).statusCode)
    }

    @Test
    fun refusesToCallAnUnconfiguredBackend() {
        val transport = FakeTransport(HttpResponse(200, "{}"))
        val result = ContactApi(
            baseUrl = "",
            secret = "",
            transport = transport
        ).submit(payload)

        assertTrue(result.isFailure)
        assertEquals(null, transport.call)
    }
}
