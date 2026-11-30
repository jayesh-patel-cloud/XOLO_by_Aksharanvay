package `in`.aksharanvay.tictactoe.ui.screen

import android.content.Context
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.TextView
import `in`.aksharanvay.tictactoe.R
import `in`.aksharanvay.tictactoe.ui.XoloNavigator
import `in`.aksharanvay.tictactoe.ui.view.AmbientPlaygroundView
import `in`.aksharanvay.tictactoe.ui.view.XoloPalette
import `in`.aksharanvay.tictactoe.ui.view.dp

class HomeScreen(
    context: Context,
    private val navigator: XoloNavigator
) : XoloScreen(context, R.layout.screen_home) {

    private val palette = XoloPalette.from(context)
    private val ambient = findViewById<AmbientPlaygroundView>(R.id.home_ambient)
    private val settingsCorner = findViewById<ImageButton>(R.id.home_settings_corner)
    private val titleSection = findViewById<View>(R.id.home_title_section)
    private val modesLabel = findViewById<TextView>(R.id.home_modes_label)
    private val friend = findViewById<FrameLayout>(R.id.home_friend)
    private val computer = findViewById<FrameLayout>(R.id.home_computer)

    init {
        ambient.setIntensity(1f)
        ambient.onPlayfulTap = { navigator.tapFeedback() }

        settingsCorner.setOnClickListener {
            navigator.tapFeedback()
            navigator.goSettings()
        }

        bindPressAnimation(friend) {
            navigator.tapFeedback()
            navigator.playFriend()
        }

        bindPressAnimation(computer) {
            navigator.tapFeedback()
            navigator.playComputer()
        }
    }

    private fun bindPressAnimation(view: View, action: () -> Unit) {
        view.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    v.animate()
                        .scaleX(0.95f)
                        .scaleY(0.95f)
                        .translationY(context.dp(2f))
                        .setDuration(90L)
                        .setInterpolator(DecelerateInterpolator())
                        .start()
                }
                MotionEvent.ACTION_UP -> {
                    v.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .translationY(0f)
                        .setDuration(160L)
                        .setInterpolator(DecelerateInterpolator())
                        .start()
                    v.performClick()
                    action()
                }
                MotionEvent.ACTION_CANCEL -> {
                    v.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .translationY(0f)
                        .setDuration(160L)
                        .setInterpolator(DecelerateInterpolator())
                        .start()
                }
            }
            true
        }
    }

    override fun onShown() {
        listOf(settingsCorner, titleSection, modesLabel, friend, computer)
            .forEach { it.animate().cancel() }

        // Top bar elements entrance
        settingsCorner.alpha = 0f
        settingsCorner.translationY = -context.dp(8f)
        settingsCorner.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(350L)
            .start()

        // XOLO title header entrance
        titleSection.alpha = 0f
        titleSection.scaleX = 0.92f
        titleSection.scaleY = 0.92f
        titleSection.translationY = context.dp(14f)
        titleSection.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .translationY(0f)
            .setStartDelay(80L)
            .setDuration(460L)
            .setInterpolator(DecelerateInterpolator())
            .start()

        // Modes header & cards entrance
        modesLabel.alpha = 0f
        modesLabel.translationY = context.dp(10f)
        modesLabel.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(200L)
            .setDuration(400L)
            .start()

        animateCard(friend, 260L)
        animateCard(computer, 340L)
    }

    private fun animateCard(view: View, delay: Long) {
        view.alpha = 0f
        view.translationY = context.dp(22f)
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(delay)
            .setDuration(520L)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }
}
