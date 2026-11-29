package `in`.aksharanvay.tictactoe.net

import `in`.aksharanvay.tictactoe.AppConfig
import java.io.IOException

/**
 * Submits the native Contact Us form. Deliberately single-attempt so a retry can
 * never create a duplicate message.
 */
class ContactApi(
    private val baseUrl: String = AppConfig.API_BASE_URL,
    private val secret: String = AppConfig.API_SIGNING_SECRET,
    private val transport: HttpTransport = UrlConnectionTransport(),
    private val nowSeconds: () -> Long = { System.currentTimeMillis() / 1_000L }
) {

    fun submit(payload: ContactPayload): Result<Unit> {
        if (baseUrl.isBlank() || secret.isBlank()) {
            return Result.failure(IllegalStateException("Contact API is not configured"))
        }

        val timestamp = nowSeconds()
        val headers = mapOf(
            "Accept" to "application/json",
            "Content-Type" to "application/json",
            "X-Signature" to RequestSigner.header(secret, timestamp, AppConfig.CONTACT_PATH)
        )

        return try {
            val response = transport.post(
                baseUrl + AppConfig.CONTACT_PATH,
                headers,
                payload.toJson()
            )
            if (response.code in 200..299) {
                Result.success(Unit)
            } else {
                Result.failure(ApiException(response.code))
            }
        } catch (error: IOException) {
            Result.failure(error)
        }
    }
}
