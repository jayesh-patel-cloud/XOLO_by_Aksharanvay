package `in`.aksharanvay.tictactoe.push

import android.content.Context
import com.google.android.gms.tasks.Tasks
import com.google.firebase.messaging.FirebaseMessaging
import java.util.concurrent.TimeUnit

/** Thin wrapper around FirebaseMessaging; keeps Firebase calls off the UI thread. */
object FirebasePush {

    fun ensureReady(context: Context) = NotificationChannels.ensure(context)

    /** Blocking; only call from a background dispatcher. */
    fun currentTokenBlocking(timeoutSeconds: Long = 10): String? = try {
        Tasks.await(FirebaseMessaging.getInstance().token, timeoutSeconds, TimeUnit.SECONDS)
    } catch (error: Throwable) {
        null
    }

    /** Refreshes the persisted token on a callback thread; does not re-register. */
    fun refreshTokenAsync(store: PushTokenStore, context: Context) {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                task.result?.let(store::saveToken)
            }
            val status = PushPermission.status(context, store)
            store.savePermissionStatus(status)
        }
    }

    fun snapshot(context: Context, store: PushTokenStore): PushSnapshot {
        val status = PushPermission.status(context, store)
        store.savePermissionStatus(status)
        val token = store.token()
        return PushSnapshot(token, if (token != null) PushTokenStore.TOKEN_TYPE else null, status)
    }

    /** Blocking; only call from a background dispatcher. */
    fun snapshotBlocking(context: Context, store: PushTokenStore): PushSnapshot {
        currentTokenBlocking()?.let(store::saveToken)
        return snapshot(context, store)
    }

    /** Clears local notification registration. Safe offline; failure is ignored. */
    fun deleteToken() {
        runCatching { FirebaseMessaging.getInstance().deleteToken() }
    }
}
