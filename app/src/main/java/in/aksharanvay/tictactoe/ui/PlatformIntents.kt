package `in`.aksharanvay.tictactoe.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import `in`.aksharanvay.tictactoe.AppConfig
import `in`.aksharanvay.tictactoe.R

/** Small wrappers around platform intents used by the Settings screen. */
object PlatformIntents {

    fun rateApp(context: Context) {
        val market = Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.PLAY_STORE_MARKET_URL))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(market)
        } catch (error: ActivityNotFoundException) {
            openUrl(context, AppConfig.PLAY_STORE_URL)
        }
    }

    fun shareApp(context: Context) {
        val message = context.getString(
            R.string.share_message,
            AppConfig.APP_NAME,
            AppConfig.PLAY_STORE_URL
        )
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        val chooser = Intent.createChooser(send, context.getString(R.string.share_app))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun openUrl(context: Context, url: String) {
        if (url.isBlank()) return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (error: ActivityNotFoundException) {
            Toast.makeText(context, R.string.no_browser, Toast.LENGTH_SHORT).show()
        }
    }

    /** Opens the system notification settings for this app; respects user choice. */
    fun openNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        } else {
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null)
            )
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (error: ActivityNotFoundException) {
            // No settings screen available; nothing to do.
        }
    }
}
