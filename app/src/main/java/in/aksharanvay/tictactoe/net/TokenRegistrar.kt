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
 * Registers the install once per cold launch. The call is fire-and-forget so
 * offline gameplay is never blocked by the backend.
 */
class TokenRegistrar(
    private val deviceIdStore: DeviceIdStore,
    private val tokenApi: TokenApi,
    private val tokenStore: SecureTokenStore,
    private val deviceInfo: DeviceInfo = DeviceInfo.fromAndroid(),
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    private val pushSnapshot: (() -> PushSnapshot?)? = null
) {

    fun registerOnColdLaunch() {
        if (!AppConfig.isApiConfigured) return
        if (!launchGuard.compareAndSet(false, true)) return
        val startGeneration = generation

        scope.launch {
            val deviceId = runCatching { deviceIdStore.getOrCreate() }.getOrNull() ?: return@launch
            if (generation != startGeneration) return@launch

            val push = runCatching { pushSnapshot?.invoke() }.getOrNull()
            val payload = TokenPayloadFactory.create(
                deviceId = deviceId,
                deviceInfo = deviceInfo,
                pushToken = push?.token,
                pushTokenType = push?.tokenType,
                pushPermissionStatus = push?.permissionStatus ?: "unknown"
            )
            runCatching { tokenApi.register(payload) }
                .getOrNull()
                ?.onSuccess { registration ->
                    // Delete All Data may finish while this call is in flight;
                    // never restore credentials after a wipe.
                    if (generation != startGeneration) return@onSuccess
                    registration.accessToken?.let { token ->
                        runCatching { tokenStore.save(token) }
                    }
                }
        }
    }

    companion object {
        private val launchGuard = AtomicBoolean(false)

        @Volatile
        private var generation = 0

        /** Called after Delete All Data so the next launch re-registers. */
        fun resetLaunchGuard() {
            generation += 1
            launchGuard.set(false)
        }
    }
}
