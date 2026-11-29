package `in`.aksharanvay.tictactoe.ui.screen

import android.content.Context
import android.widget.ImageButton
import android.widget.TextView
import `in`.aksharanvay.tictactoe.AppConfig
import `in`.aksharanvay.tictactoe.BuildConfig
import `in`.aksharanvay.tictactoe.R
import `in`.aksharanvay.tictactoe.XoloViewModel
import `in`.aksharanvay.tictactoe.data.ThemeMode
import `in`.aksharanvay.tictactoe.game.Difficulty
import `in`.aksharanvay.tictactoe.ui.XoloNavigator
import `in`.aksharanvay.tictactoe.ui.state.XoloUiState
import `in`.aksharanvay.tictactoe.ui.view.AmbientPlaygroundView
import `in`.aksharanvay.tictactoe.ui.view.SegmentedControl
import `in`.aksharanvay.tictactoe.ui.view.TactileButton
import `in`.aksharanvay.tictactoe.ui.view.ToggleRowView
import `in`.aksharanvay.tictactoe.ui.view.XoloDialog
import `in`.aksharanvay.tictactoe.ui.view.XoloPalette

class SettingsScreen(
    context: Context,
    private val viewModel: XoloViewModel,
    private val navigator: XoloNavigator
) : XoloScreen(context, R.layout.screen_settings) {

    private val palette = XoloPalette.from(context)
    private val ambient = findViewById<AmbientPlaygroundView>(R.id.settings_ambient)
    private val sound = findViewById<ToggleRowView>(R.id.settings_sound)
    private val vibration = findViewById<ToggleRowView>(R.id.settings_vibration)
    private val theme = findViewById<SegmentedControl>(R.id.settings_theme)
    private val difficulty = findViewById<SegmentedControl>(R.id.settings_difficulty)
    private val rate = findViewById<TactileButton>(R.id.settings_rate)
    private val share = findViewById<TactileButton>(R.id.settings_share)
    private val contact = findViewById<TactileButton>(R.id.settings_contact)
    private val notifications = findViewById<TactileButton>(R.id.settings_notifications)
    private val privacy = findViewById<TactileButton>(R.id.settings_privacy)
    private val terms = findViewById<TactileButton>(R.id.settings_terms)
    private val delete = findViewById<TactileButton>(R.id.settings_delete)
    private val version = findViewById<TextView>(R.id.settings_version)

    init {
        ambient.setIntensity(0.38f)
        findViewById<ImageButton>(R.id.settings_back).setOnClickListener {
            navigator.tapFeedback()
            navigator.goHome()
        }
        theme.setAccent(palette.lilac)
        difficulty.setAccent(palette.mint)
        rate.setAction(context.getString(R.string.rate_us), palette.butter, R.drawable.ic_star)
        share.setAction(context.getString(R.string.share_app), palette.mint, R.drawable.ic_share)
        contact.setAction(context.getString(R.string.contact_us), palette.lilac, R.drawable.ic_mail)
        notifications.setAction(context.getString(R.string.notifications), palette.mint, R.drawable.ic_notification)
        privacy.setAction(context.getString(R.string.privacy_policy), palette.mint, R.drawable.ic_shield)
        terms.setAction(context.getString(R.string.terms), palette.butter, R.drawable.ic_document)
        delete.setAction(context.getString(R.string.delete_all_data), palette.solar, R.drawable.ic_delete)
        version.text = context.getString(
            R.string.version_build_format,
            BuildConfig.VERSION_NAME,
            BuildConfig.VERSION_CODE
        )

        rate.setOnClickListener {
            navigator.tapFeedback()
            navigator.rateApp()
        }
        share.setOnClickListener {
            navigator.tapFeedback()
            navigator.shareApp()
        }
        contact.setOnClickListener {
            navigator.tapFeedback()
            navigator.goContact()
        }
        notifications.setOnClickListener {
            navigator.tapFeedback()
            navigator.manageNotifications()
        }
        privacy.setOnClickListener {
            navigator.tapFeedback()
            navigator.openUrl(AppConfig.PRIVACY_POLICY_URL)
        }
        terms.setOnClickListener {
            navigator.tapFeedback()
            navigator.openUrl(AppConfig.TERMS_URL)
        }
        delete.setOnClickListener {
            navigator.tapFeedback()
            XoloDialog(context).show(
                title = context.getString(R.string.delete_all_data_dialog_title),
                message = context.getString(R.string.delete_all_data_dialog_body),
                confirmLabel = context.getString(R.string.delete_data),
                cancelLabel = context.getString(R.string.cancel_plain)
            ) {
                navigator.deleteLocalData()
            }
        }
    }

    override fun render(state: XoloUiState) {
        sound.bind(
            context.getString(R.string.sound_title),
            context.getString(R.string.sound_sub),
            state.settings.soundEnabled
        ) { enabled ->
            viewModel.setSoundEnabled(enabled)
            navigator.tapFeedback()
        }

        vibration.bind(
            context.getString(R.string.vibration_title),
            context.getString(R.string.vibration_sub),
            state.settings.vibrationEnabled
        ) { enabled ->
            viewModel.setVibrationEnabled(enabled)
            navigator.tapFeedback()
        }

        theme.setOptions(
            listOf(
                context.getString(R.string.theme_system),
                context.getString(R.string.theme_light),
                context.getString(R.string.theme_dark)
            ),
            state.settings.theme.ordinal
        )
        theme.onSelected = { index ->
            viewModel.setTheme(ThemeMode.values()[index])
            navigator.applyTheme()
        }

        difficulty.setOptions(
            listOf(
                context.getString(R.string.difficulty_easy),
                context.getString(R.string.difficulty_medium),
                context.getString(R.string.difficulty_hard)
            ),
            state.settings.difficulty.ordinal
        )
        difficulty.onSelected = { index ->
            viewModel.setDifficulty(Difficulty.values()[index])
            navigator.tapFeedback()
        }
    }

    override fun onBackPressed(): Boolean {
        navigator.goHome()
        return true
    }
}
