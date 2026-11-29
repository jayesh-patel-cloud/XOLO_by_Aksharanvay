package `in`.aksharanvay.tictactoe.push

import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import `in`.aksharanvay.tictactoe.MainActivity
import `in`.aksharanvay.tictactoe.R
import `in`.aksharanvay.tictactoe.data.SharedPreferencesStore
import `in`.aksharanvay.tictactoe.data.Storage

/**
 * Receives FCM tokens and messages. Token rotation is persisted and synced on
 * the next cold launch through `POST /api/v1/token`; no separate endpoint.
 */
class XoloMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        val preferences = applicationContext.getSharedPreferences(Storage.PUSH, MODE_PRIVATE)
        PushTokenStore(SharedPreferencesStore(preferences)).saveToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        NotificationChannels.ensure(this)
        if (!PushPermission.isGranted(this)) return // respect user choice

        val title = message.notification?.title
            ?: message.data["title"]
            ?: getString(R.string.app_name)
        val body = message.notification?.body
            ?: message.data["body"]
            ?: message.data["message"]
        if (title.isBlank() && body.isNullOrBlank()) return

        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, pendingFlags)

        val notification = NotificationCompat.Builder(this, NotificationChannels.GAME_UPDATES)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        NotificationManagerCompat.from(this)
            .notify(message.messageId?.hashCode() ?: System.currentTimeMillis().toInt(), notification)
    }
}
