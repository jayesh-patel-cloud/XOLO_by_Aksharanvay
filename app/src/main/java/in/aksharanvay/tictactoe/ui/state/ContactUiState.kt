package `in`.aksharanvay.tictactoe.ui.state

import `in`.aksharanvay.tictactoe.net.ContactValidationError

enum class ContactStatus {
    IDLE,
    SUBMITTING,
    SUCCESS,
    ERROR
}

data class ContactUiState(
    val status: ContactStatus = ContactStatus.IDLE,
    val validationError: ContactValidationError? = null
)
