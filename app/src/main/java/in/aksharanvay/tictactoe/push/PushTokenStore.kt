package `in`.aksharanvay.tictactoe.push

import `in`.aksharanvay.tictactoe.data.KeyValueStore

/**
 * Persists the latest FCM token and the last known notification permission.
 * Rotation is written here and synced on the next cold launch through the
 * existing Token API (AGENTS.md: avoid inflating launch counts).
 */
class PushTokenStore(private val store: KeyValueStore) {

    fun token(): String? = store.getString(KEY_TOKEN, null)?.takeIf { it.isNotBlank() }

    fun permissionStatus(): String =
        store.getString(KEY_PERMISSION, PushPermission.UNKNOWN) ?: PushPermission.UNKNOWN

    fun hasAsked(): Boolean = store.getBoolean(KEY_ASKED, false)

    fun saveToken(token: String) {
        if (token.isNotBlank()) store.putString(KEY_TOKEN, token)
    }

    fun clearToken() = store.remove(KEY_TOKEN)

    fun savePermissionStatus(status: String) = store.putString(KEY_PERMISSION, status)

    fun markAsked() = store.putBoolean(KEY_ASKED, true)

    fun snapshot(permissionStatus: String = permissionStatus()): PushSnapshot {
        val currentToken = token()
        return PushSnapshot(
            currentToken,
            if (currentToken != null) TOKEN_TYPE else null,
            permissionStatus
        )
    }

    fun clear() = store.clear()

    companion object {
        const val TOKEN_TYPE = "fcm_token"

        private const val KEY_TOKEN = "push_token"
        private const val KEY_PERMISSION = "push_permission_status"
        private const val KEY_ASKED = "notification_permission_asked"
    }
}
