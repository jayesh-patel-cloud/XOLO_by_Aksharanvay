package `in`.aksharanvay.tictactoe.net

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ContactValidatorTest {

    private val valid = ContactDraft(
        name = "Example User",
        email = "user@example.com",
        phone = "",
        subject = "Game feedback",
        message = "A suggestion"
    )

    @Test
    fun acceptsACompleteDraft() {
        assertNull(ContactValidator.validate(valid))
    }

    @Test
    fun requiresNameEmailSubjectAndMessage() {
        assertEquals(
            ContactValidationError.MISSING_FIELDS,
            ContactValidator.validate(valid.copy(subject = "  "))
        )
        assertEquals(
            ContactValidationError.MISSING_FIELDS,
            ContactValidator.validate(valid.copy(message = ""))
        )
    }

    @Test
    fun rejectsAnInvalidEmail() {
        assertEquals(
            ContactValidationError.INVALID_EMAIL,
            ContactValidator.validate(valid.copy(email = "not-an-email"))
        )
    }

    @Test
    fun phoneStaysOptional() {
        assertNull(ContactValidator.validate(valid.copy(phone = "")))
    }
}
