package `in`.aksharanvay.tictactoe.net

import `in`.aksharanvay.tictactoe.data.DeviceIdStore
import `in`.aksharanvay.tictactoe.data.InMemoryStore
import `in`.aksharanvay.tictactoe.push.PushSnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TokenRegistrarTest {

    private class RecordingTransport : HttpTransport {
        val urls = mutableListOf<String>()
        val bodies = mutableListOf<String>()

        override fun post(url: String, headers: Map<String, String>, body: String): HttpResponse {
            urls += url
            bodies += body
            return HttpResponse(200, """{"access_token":"xolo-tok"}""")
        }
    }

    @Before
    fun resetGuard() {
        TokenRegistrar.resetLaunchGuard()
    }

    @Test
    fun coldLaunchFiresOnceAndResumeRespectsCooldown() {
        val transport = RecordingTransport()
        val deviceIdStore = DeviceIdStore(InMemoryStore())
        val api = TokenApi(
            baseUrl = "https://app.aksharanvay.in",
            secret = "secret",
            transport = transport,
            retryDelayMs = 0
        )
        var savedToken: String? = null
        val registrar = TokenRegistrar(
            deviceIdStore = deviceIdStore,
            tokenApi = api,
            deviceInfo = DeviceInfo("14", "IN", "+05:30", "en-IN"),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
            pushSnapshot = { PushSnapshot(token = null, tokenType = null, permissionStatus = "unknown") },
            apiConfiguredProvider = { true },
            onTokenSaved = { savedToken = it }
        )

        val t0 = 100_000L
        registrar.registerOnColdLaunch(nowMs = t0)
        registrar.registerOnColdLaunch(nowMs = t0 + 100)
        assertEquals(1, transport.urls.size)
        assertEquals("xolo-tok", savedToken)
        assertTrue(transport.bodies.single().contains(""""push_token_type":null"""))

        // Background < 30s -> skipped on resume
        registrar.markBackgrounded(nowMs = t0 + 1_000L)
        registrar.registerOnResume(nowMs = t0 + 15_000L)
        assertEquals(1, transport.urls.size)

        // Background >= 30s -> fires again on resume
        registrar.markBackgrounded(nowMs = t0 + 20_000L)
        registrar.registerOnResume(nowMs = t0 + 55_000L)
        assertEquals(2, transport.urls.size)
    }
}
