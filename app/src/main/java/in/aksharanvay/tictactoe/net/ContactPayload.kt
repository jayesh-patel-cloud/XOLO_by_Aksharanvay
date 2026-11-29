package `in`.aksharanvay.tictactoe.net

import `in`.aksharanvay.tictactoe.AppConfig

data class ContactDraft(
    val name: String,
    val email: String,
    val phone: String,
    val subject: String,
    val message: String
)

data class ContactPayload(
    val appSlug: String,
    val deviceId: String,
    val source: String,
    val name: String,
    val email: String,
    val phone: String?,
    val subject: String,
    val message: String
) {
    fun toJson(): String = Json.objectOf(
        listOf(
            "app_slug" to appSlug,
            "device_id" to deviceId,
            "source" to source,
            "name" to name,
            "email" to email,
            "phone" to phone,
            "subject" to subject,
            "message" to message
        )
    )
}

object ContactPayloadFactory {

    fun create(
        draft: ContactDraft,
        deviceId: String,
        appSlug: String = AppConfig.APP_SLUG,
        source: String = "mobile"
    ): ContactPayload = ContactPayload(
        appSlug = appSlug,
        deviceId = deviceId,
        source = source,
        name = draft.name.trim(),
        email = draft.email.trim(),
        phone = draft.phone.trim().takeIf { it.isNotEmpty() },
        subject = draft.subject.trim(),
        message = draft.message.trim()
    )
}

enum class ContactValidationError {
    MISSING_FIELDS,
    INVALID_EMAIL,
    NOT_CONFIGURED
}

object ContactValidator {

    private val emailPattern = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun validate(draft: ContactDraft): ContactValidationError? {
        if (draft.name.isBlank() || draft.email.isBlank() ||
            draft.subject.isBlank() || draft.message.isBlank()
        ) {
            return ContactValidationError.MISSING_FIELDS
        }
        if (!emailPattern.matches(draft.email.trim())) {
            return ContactValidationError.INVALID_EMAIL
        }
        return null
    }
}
