package `in`.aksharanvay.tictactoe.ui.screen

import android.content.Context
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
import `in`.aksharanvay.tictactoe.ui.view.TactileButton
import `in`.aksharanvay.tictactoe.ui.view.XoloPalette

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
    private val submit = findViewById<TactileButton>(R.id.contact_submit)

    private val inputs = listOf(name, email, phone, subject, message)

    init {
        ambient.setIntensity(0.35f)
        submit.setAction(context.getString(R.string.contact_send), palette.solar, R.drawable.ic_mail)

        findViewById<ImageButton>(R.id.contact_back).setOnClickListener {
            navigator.tapFeedback()
            navigator.goSettings()
        }

        submit.setOnClickListener {
            navigator.tapFeedback()
            hideKeyboard()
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
        when (contact.status) {
            ContactStatus.SUBMITTING -> {
                status.visibility = GONE
                submit.setAction(context.getString(R.string.contact_sending), palette.lilac, R.drawable.ic_mail)
                submit.isEnabled = false
                setInputsEnabled(false)
            }

            ContactStatus.SUCCESS -> {
                status.text = context.getString(R.string.contact_success)
                status.setTextColor(palette.mint)
                status.visibility = VISIBLE
                submit.setAction(context.getString(R.string.contact_sent), palette.mint, R.drawable.ic_mail)
                submit.isEnabled = false
                setInputsEnabled(false)
            }

            ContactStatus.ERROR -> {
                status.text = messageFor(contact.validationError)
                status.setTextColor(palette.solar)
                status.visibility = VISIBLE
                submit.setAction(context.getString(R.string.contact_send), palette.solar, R.drawable.ic_mail)
                submit.isEnabled = AppConfig.isApiConfigured
                setInputsEnabled(true)
            }

            ContactStatus.IDLE -> {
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
}
