package `in`.aksharanvay.tictactoe.net

import `in`.aksharanvay.tictactoe.AppConfig
import `in`.aksharanvay.tictactoe.data.DeviceIdStore
import `in`.aksharanvay.tictactoe.push.PushSnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Registers the install once per cold launch and refreshes on resume after
 * returning from background (>= 30s cooldown), with a single-flight lock so
 * concurrent triggers or theme recreation never send duplicate requests.
 */
class TokenRegistrar(
    private val deviceIdStore: DeviceIdStore,
    private val tokenApi: TokenApi,
    private val tokenStore: SecureTokenStore? = null,
    private val deviceInfo: DeviceInfo = DeviceInfo.fromAndroid(),
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    private val pushSnapshot: (() -> PushSnapshot?)? = null,
    private val apiConfiguredProvider: () -> Boolean = { AppConfig.isApiConfigured },
    private val onTokenSaved: (String) -> Unit = { token -> tokenStore?.save(token) }
) {

    fun registerOnColdLaunch(nowMs: Long = System.currentTimeMillis()) {
        if (!apiConfiguredProvider()) return
        if (!launchGuard.compareAndSet(false, true)) return
        triggerSync(nowMs)
    }

    fun markBackgrounded(nowMs: Long = System.currentTimeMillis()) {
        if (lastBackgroundedAtMs == null) {
            lastBackgroundedAtMs = nowMs
        }
    }

    fun registerOnResume(nowMs: Long = System.currentTimeMillis()) {
        if (!apiConfiguredProvider()) return
        val bgAt = lastBackgroundedAtMs
        lastBackgroundedAtMs = null
        if (bgAt == null || (nowMs - bgAt) < RESUME_COOLDOWN_MS) return
        if (lastSyncAttemptAtMs != 0L && (nowMs - lastSyncAttemptAtMs) < RESUME_COOLDOWN_MS) return
        triggerSync(nowMs)
    }

    private fun triggerSync(nowMs: Long) {
        if (!inFlight.compareAndSet(false, true)) return
        lastSyncAttemptAtMs = nowMs
        val startGeneration = generation

        scope.launch {
            try {
                val deviceId = runCatching { deviceIdStore.getOrCreate() }.getOrNull() ?: return@launch
                if (generation != startGeneration) return@launch

                val push = runCatching { pushSnapshot?.invoke() }.getOrNull()
                val pushToken = push?.token?.takeIf { it.isNotBlank() }
                val payload = TokenPayloadFactory.create(
                    deviceId = deviceId,
                    deviceInfo = deviceInfo,
                    pushToken = pushToken,
                    pushTokenType = if (pushToken != null) push?.tokenType else null,
                    pushPermissionStatus = push?.permissionStatus ?: "unknown"
                )
                runCatching { tokenApi.register(payload) }
                    .getOrNull()
                    ?.onSuccess { registration ->
                        // Delete All Data may finish while this call is in flight;
                        // never restore credentials after a wipe.
                        if (generation != startGeneration) return@onSuccess
                        registration.accessToken?.let { token ->
                            runCatching { onTokenSaved(token) }
                        }
                    }
            } finally {
                inFlight.set(false)
            }
        }
    }

    companion object {
        const val RESUME_COOLDOWN_MS = 30_000L

        private val launchGuard = AtomicBoolean(false)
        private val inFlight = AtomicBoolean(false)

        @Volatile
        private var generation = 0

        @Volatile
        private var lastBackgroundedAtMs: Long? = null

        @Volatile
        private var lastSyncAttemptAtMs: Long = 0L

        /** Called after Delete All Data or in tests so the next launch re-registers. */
        fun resetLaunchGuard() {
            generation += 1
            launchGuard.set(false)
            inFlight.set(false)
            lastBackgroundedAtMs = null
            lastSyncAttemptAtMs = 0L
        }
    }
}
