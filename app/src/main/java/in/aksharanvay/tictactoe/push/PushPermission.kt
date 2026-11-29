package `in`.aksharanvay.tictactoe.push

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** Android notification permission state, mapped to `push_permission_status`. */
object PushPermission {

    const val GRANTED = "granted"
    const val DENIED = "denied"
    const val UNKNOWN = "unknown"

    const val POST_NOTIFICATIONS = Manifest.permission.POST_NOTIFICATIONS

    fun isGranted(context: Context): Boolean {
        val notificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permitted = ContextCompat.checkSelfPermission(context, POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            return permitted && notificationsEnabled
        }
        return notificationsEnabled
    }

    fun status(context: Context, store: PushTokenStore? = null): String = when {
        isGranted(context) -> GRANTED
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && store?.hasAsked() == false -> UNKNOWN
        else -> DENIED
    }

    fun needsRequest(context: Context, store: PushTokenStore): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !isGranted(context) &&
            !store.hasAsked()
}
