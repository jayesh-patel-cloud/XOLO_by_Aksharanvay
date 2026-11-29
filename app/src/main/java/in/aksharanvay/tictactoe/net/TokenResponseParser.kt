package `in`.aksharanvay.tictactoe.net

import org.json.JSONObject

data class TokenRegistration(val accessToken: String?)

/**
 * The backend response contract has not been supplied yet. This parser accepts
 * the common `access_token`/`token` keys at the root or under `data`, and
 * otherwise simply records that registration succeeded. Replace this once the
 * real contract is confirmed.
 */
object TokenResponseParser {

    fun parse(body: String): TokenRegistration {
        val root = runCatching { JSONObject(body) }.getOrNull()
            ?: return TokenRegistration(null)

        root.optStringOrNull("access_token")?.let { return TokenRegistration(it) }
        root.optStringOrNull("token")?.let { return TokenRegistration(it) }

        val data = root.optJSONObject("data")
        data?.optStringOrNull("access_token")?.let { return TokenRegistration(it) }
        data?.optStringOrNull("token")?.let { return TokenRegistration(it) }

        return TokenRegistration(null)
    }

    private fun JSONObject.optStringOrNull(key: String): String? =
        optString(key).takeIf { it.isNotBlank() && it != "null" }
}
