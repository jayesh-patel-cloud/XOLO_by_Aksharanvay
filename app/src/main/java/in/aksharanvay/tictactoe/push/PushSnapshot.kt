package `in`.aksharanvay.tictactoe.push

/**
 * Snapshot of push state sent through `POST /api/v1/token`.
 * `push_token_type` is `fcm_token` when a token is present.
 */
data class PushSnapshot(
    val token: String?,
    val tokenType: String?,
    val permissionStatus: String
)
