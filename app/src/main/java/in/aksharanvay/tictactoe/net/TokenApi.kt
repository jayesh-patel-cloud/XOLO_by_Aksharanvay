package `in`.aksharanvay.tictactoe.net

import `in`.aksharanvay.tictactoe.AppConfig
import java.io.IOException

class ApiException(val statusCode: Int) : Exception("HTTP $statusCode")

/**
 * Registers this install with `POST /api/v1/token`. Retries are bounded and only
 * apply to transient failures; 4xx responses fail immediately.
 */
class TokenApi(
    private val baseUrl: String = AppConfig.API_BASE_URL,
    private val secret: String = AppConfig.API_SIGNING_SECRET,
    private val apiKey: String = AppConfig.API_KEY,
    private val transport: HttpTransport = UrlConnectionTransport(),
    private val maxAttempts: Int = 3,
    private val retryDelayMs: Long = 1_200L,
    private val nowSeconds: () -> Long = { System.currentTimeMillis() / 1_000L }
) {

    fun register(payload: TokenPayload): Result<TokenRegistration> {
        if (baseUrl.isBlank() || secret.isBlank()) {
            return Result.failure(IllegalStateException("Token API is not configured"))
        }

        val url = baseUrl + AppConfig.TOKEN_PATH
        val body = payload.toJson()
        var lastError: Exception? = null

        repeat(maxAttempts) { attempt ->
            val timestamp = nowSeconds()
            val headers = buildMap {
                put("Accept", "application/json")
                put("Content-Type", "application/json")
                if (apiKey.isNotBlank()) put("X-Api-Key", apiKey)
                put("X-Signature", RequestSigner.header(secret, timestamp, AppConfig.TOKEN_PATH))
            }

            try {
                val response = transport.post(url, headers, body)
                if (response.code in 200..299) {
                    return Result.success(TokenResponseParser.parse(response.body))
                }

                val retryable = response.code == 408 || response.code == 429 ||
                    response.code in 500..599
                lastError = ApiException(response.code)
                if (!retryable || attempt == maxAttempts - 1) {
                    return Result.failure(ApiException(response.code))
                }
            } catch (error: IOException) {
                lastError = error
                if (attempt == maxAttempts - 1) return Result.failure(error)
            }

            if (retryDelayMs > 0) {
                runCatching { Thread.sleep(retryDelayMs) }
            }
        }

        return Result.failure(lastError ?: IllegalStateException("Token API failed"))
    }
}
