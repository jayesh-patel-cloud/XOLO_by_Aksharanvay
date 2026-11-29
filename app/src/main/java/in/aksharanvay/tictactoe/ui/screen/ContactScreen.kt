package `in`.aksharanvay.tictactoe.ui.screen

import android.content.Context
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import `in`.aksharanvay.tictactoe.AppConfig
import `in`.aksharanvay.tictactoe.R
import `in`.aksharanvay.tictactoe.XoloViewModel
import `in`.aksharanvay.tictactoe.net.ContactDraft
import `in`.aksharanvay.tictactoe.net.ContactValidationError
import `in`.aksharanvay.tictactoe.ui.XoloNavigator
import `in`.aksharanvay.tictactoe.ui.state.ContactStatus
import `in`.aksharanvay.tictactoe.ui.state.XoloUiState
import `in`.aksharanvay.tictactoe.ui.view.AmbientPlaygroundView
import `in`.aksharanvay.tictactoe.ui.view.SuccessCheckView
import `in`.aksharanvay.tictactoe.ui.view.TactileButton
import `in`.aksharanvay.tictactoe.ui.view.XoloPalette
import `in`.aksharanvay.tictactoe.ui.view.dp

class ContactScreen(
    context: Context,
    private val viewModel: XoloViewModel,
    private val navigator: XoloNavigator
) : XoloScreen(context, R.layout.screen_contact) {

    private val palette = XoloPalette.from(context)
    private val ambient = findViewById<AmbientPlaygroundView>(R.id.contact_ambient)
    private val name = findViewById<EditText>(R.id.contact_name)
    private val email = findViewById<EditText>(R.id.contact_email)
    private val phone = findViewById<EditText>(R.id.contact_phone)
    private val subject = findViewById<EditText>(R.id.contact_subject)
    private val message = findViewById<EditText>(R.id.contact_message)
    private val status = findViewById<TextView>(R.id.contact_status)
    private val successCard = findViewById<View>(R.id.contact_success_card)
    private val successCheck = findViewById<SuccessCheckView>(R.id.contact_success_check)
    private val submit = findViewById<TactileButton>(R.id.contact_submit)

    private val inputs = listOf(name, email, phone, subject, message)
    private var lastStatus: ContactStatus? = null
    private var submitEnableRunnable: Runnable? = null

    init {
        ambient.setIntensity(0.35f)
        submit.setAction(context.getString(R.string.contact_send), palette.solar, R.drawable.ic_mail)

        findViewById<ImageButton>(R.id.contact_back).setOnClickListener {
            navigator.tapFeedback()
            navigator.goSettings()
        }

        submit.setOnClickListener {
            // Ignore taps while a request is processing so the form cannot be
            // submitted twice; the ViewModel also guards against re-entry.
            if (viewModel.uiState.value.contact.status == ContactStatus.SUBMITTING) return@setOnClickListener
            navigator.tapFeedback()
            hideKeyboard()
            hideSuccessCard()
            viewModel.submitContact(
                ContactDraft(
                    name = name.text.toString(),
                    email = email.text.toString(),
                    phone = phone.text.toString(),
                    subject = subject.text.toString(),
                    message = message.text.toString()
                )
            )
        }
    }

    override fun render(state: XoloUiState) {
        val contact = state.contact
        val entered = contact.status != lastStatus
        lastStatus = contact.status

        when (contact.status) {
            ContactStatus.SUBMITTING -> {
                hideSuccessCard()
                status.visibility = GONE
                submit.setAction(context.getString(R.string.contact_sending), palette.lilac, R.drawable.ic_mail)
                submit.isEnabled = false
                setInputsEnabled(false)
            }

            ContactStatus.SUCCESS -> {
                status.visibility = GONE
                setInputsEnabled(true)
                if (entered) {
                    submit.setAction(
                        context.getString(R.string.contact_sent),
                        palette.mint,
                        R.drawable.ic_mail
                    )
                    submit.isEnabled = false
                    clearInputs()
                    showSuccess()
                    scheduleSubmitReenable()
                }
            }

            ContactStatus.ERROR -> {
                hideSuccessCard()
                status.text = messageFor(contact.validationError)
                status.setTextColor(palette.solar)
                status.visibility = VISIBLE
                submit.setAction(context.getString(R.string.contact_send), palette.solar, R.drawable.ic_mail)
                submit.isEnabled = AppConfig.isApiConfigured
                setInputsEnabled(true)
            }

            ContactStatus.IDLE -> {
                hideSuccessCard()
                submit.setAction(context.getString(R.string.contact_send), palette.solar, R.drawable.ic_mail)
                submit.isEnabled = AppConfig.isApiConfigured
                setInputsEnabled(true)
                if (AppConfig.isApiConfigured) {
                    status.visibility = GONE
                } else {
                    status.text = context.getString(R.string.contact_unavailable)
                    status.setTextColor(palette.textSecondary)
                    status.visibility = VISIBLE
                }
            }
        }
    }

    private fun messageFor(error: ContactValidationError?): String = when (error) {
        ContactValidationError.NOT_CONFIGURED -> context.getString(R.string.contact_unavailable)
        ContactValidationError.MISSING_FIELDS -> context.getString(R.string.contact_missing_fields)
        ContactValidationError.INVALID_EMAIL -> context.getString(R.string.contact_invalid_email)
        null -> context.getString(R.string.contact_error)
    }

    private fun clearInputs() {
        inputs.forEach {
            it.setText("")
            it.clearFocus()
        }
    }

    private fun showSuccess() {
        successCard.visibility = View.VISIBLE
        successCard.alpha = 0f
        successCard.translationY = dp(10f)
        successCard.scaleX = 0.97f
        successCard.scaleY = 0.97f
        successCard.animate()
            .alpha(1f)
            .translationY(0f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(320L)
            .setInterpolator(DecelerateInterpolator())
            .start()
        successCheck.play()
        successCard.post {
            successCard.announceForAccessibility(
                context.getString(R.string.contact_success_announce)
            )
        }
    }

    private fun hideSuccessCard() {
        submitEnableRunnable?.let { removeCallbacks(it) }
        submitEnableRunnable = null
        successCard.animate().cancel()
        successCard.visibility = View.GONE
    }

    private fun scheduleSubmitReenable() {
        submitEnableRunnable?.let { removeCallbacks(it) }
        val runnable = Runnable {
            if (lastStatus == ContactStatus.SUCCESS) {
                submit.setAction(
                    context.getString(R.string.contact_send),
                    palette.solar,
                    R.drawable.ic_mail
                )
                submit.isEnabled = AppConfig.isApiConfigured
            }
        }
        submitEnableRunnable = runnable
        postDelayed(runnable, 1100L)
    }

    private fun setInputsEnabled(enabled: Boolean) {
        inputs.forEach { it.isEnabled = enabled }
    }

    private fun hideKeyboard() {
        val manager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        manager.hideSoftInputFromWindow(windowToken, 0)
    }

    override fun onBackPressed(): Boolean {
        navigator.goSettings()
        return true
    }

    override fun onDetachedFromWindow() {
        submitEnableRunnable?.let { removeCallbacks(it) }
        submitEnableRunnable = null
        successCard.animate().cancel()
        super.onDetachedFromWindow()
    }
}
