package `in`.aksharanvay.tictactoe.net

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TokenApiTest {

    private class FakeTransport(
        private val responses: MutableList<HttpResponse>
    ) : HttpTransport {
        data class Call(val url: String, val headers: Map<String, String>, val body: String)

        val calls = mutableListOf<Call>()

        override fun post(url: String, headers: Map<String, String>, body: String): HttpResponse {
            calls += Call(url, headers, body)
            check(responses.isNotEmpty()) { "No queued response" }
            return responses.removeAt(0)
        }
    }

    private fun payload() = TokenPayloadFactory.create(
        deviceId = "device-1",
        deviceInfo = DeviceInfo("14", "IN", "+05:30", "en-IN"),
        appSlug = "tic-tac-toe",
        packageName = "in.aksharanvay.tictactoe",
        developerAccount = "AksharAnvay",
        platform = "android",
        appVersion = "1.0.0",
        buildNumber = 1,
        environment = "production"
    )

    private fun api(transport: HttpTransport, secret: String = "secret") = TokenApi(
        baseUrl = "http://127.0.0.1:8000",
        secret = secret,
        transport = transport,
        retryDelayMs = 0,
        nowSeconds = { 1_700_000_000L }
    )

    @Test
    fun postsSignedJsonToTheTokenPath() {
        val transport = FakeTransport(mutableListOf(HttpResponse(200, """{"access_token":"abc"}""")))

        val result = api(transport).register(payload())

        assertTrue(result.isSuccess)
        assertEquals("abc", result.getOrNull()?.accessToken)
        val call = transport.calls.single()
        assertEquals("http://127.0.0.1:8000/api/v1/token", call.url)
        assertEquals("application/json", call.headers["Accept"])
        assertEquals("application/json", call.headers["Content-Type"])
        assertEquals(
            RequestSigner.header("secret", 1_700_000_000L, "/api/v1/token"),
            call.headers["X-Signature"]
        )
        assertTrue(call.body.contains(""""app_slug":"tic-tac-toe""""))
        assertTrue(call.body.contains(""""package_name":"in.aksharanvay.tictactoe""""))
    }

    @Test
    fun retriesTransientServerErrors() {
        val transport = FakeTransport(
            mutableListOf(
                HttpResponse(500, "boom"),
                HttpResponse(200, """{"token":"abc"}""")
            )
        )

        val result = api(transport).register(payload())

        assertTrue(result.isSuccess)
        assertEquals(2, transport.calls.size)
    }

    @Test
    fun doesNotRetryClientErrors() {
        val transport = FakeTransport(
            mutableListOf(
                HttpResponse(401, "unauthorized"),
                HttpResponse(200, "{}")
            )
        )

        val result = api(transport).register(payload())

        assertTrue(result.isFailure)
        assertEquals(401, (result.exceptionOrNull() as ApiException).statusCode)
        assertEquals(1, transport.calls.size)
    }

    @Test
    fun stopsAfterBoundedRetries() {
        val transport = FakeTransport(
            mutableListOf(
                HttpResponse(500, "one"),
                HttpResponse(500, "two"),
                HttpResponse(500, "three")
            )
        )

        val result = api(transport).register(payload())

        assertTrue(result.isFailure)
        assertEquals(500, (result.exceptionOrNull() as ApiException).statusCode)
        assertEquals(3, transport.calls.size)
    }

    @Test
    fun refusesToCallAnUnconfiguredBackend() {
        val transport = FakeTransport(mutableListOf(HttpResponse(200, "{}")))
        val result = TokenApi(
            baseUrl = "",
            secret = "",
            transport = transport
        ).register(payload())

        assertTrue(result.isFailure)
        assertTrue(transport.calls.isEmpty())
    }
}
