package `in`.aksharanvay.tictactoe.net

import java.util.Locale
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Postman-compatible request signature:
 * `{timestamp}:{lowercase hex HMAC-SHA256(secret, timestamp + ":" + path)}`.
 * The timestamp is in seconds and a fresh signature is produced per request.
 */
object RequestSigner {

    fun signature(secret: String, timestampSeconds: Long, path: String): String =
        hmacSha256Hex(secret, "$timestampSeconds:$path")

    fun header(secret: String, timestampSeconds: Long, path: String): String =
        "$timestampSeconds:${signature(secret, timestampSeconds, path)}"

    private fun hmacSha256Hex(secret: String, message: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(secret.toByteArray(Charsets.UTF_8), "HmacSHA256"))
        val digest = mac.doFinal(message.toByteArray(Charsets.UTF_8))
        val builder = StringBuilder(digest.size * 2)
        for (byte in digest) {
            builder.append(String.format(Locale.US, "%02x", byte.toInt() and 0xFF))
        }
        return builder.toString()
    }
}
