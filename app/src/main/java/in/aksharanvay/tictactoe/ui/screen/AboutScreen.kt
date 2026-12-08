package `in`.aksharanvay.tictactoe.ui.screen

import android.content.Context
import android.graphics.Paint
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import `in`.aksharanvay.tictactoe.BuildConfig
import `in`.aksharanvay.tictactoe.R
import `in`.aksharanvay.tictactoe.ui.XoloNavigator
import `in`.aksharanvay.tictactoe.ui.view.AmbientPlaygroundView

class AboutScreen(
    context: Context,
    private val navigator: XoloNavigator
) : XoloScreen(context, R.layout.screen_about) {

    private val ambient = findViewById<AmbientPlaygroundView>(R.id.about_ambient)
    private val logo = findViewById<ImageView>(R.id.about_logo)
    private val website = findViewById<TextView>(R.id.about_website)
    private val version = findViewById<TextView>(R.id.about_version)

    init {
        ambient.setIntensity(0.5f)
        version.text = context.getString(R.string.version_format, BuildConfig.VERSION_NAME)
        website.paintFlags = website.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        website.setOnClickListener {
            navigator.tapFeedback()
            navigator.openUrl(context.getString(R.string.about_website_url))
        }
        findViewById<ImageButton>(R.id.about_back).setOnClickListener {
            navigator.tapFeedback()
            navigator.goHome()
        }
    }

    override fun onShown() {
        logo.alpha = 0f
        logo.scaleX = 0.7f
        logo.scaleY = 0.7f
        logo.rotation = -12f
        logo.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .rotation(0f)
            .setDuration(680L)
            .setInterpolator(OvershootInterpolator(1.4f))
            .start()
    }

    override fun onBackPressed(): Boolean {
        navigator.goHome()
        return true
    }
}
