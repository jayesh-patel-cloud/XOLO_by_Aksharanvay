package `in`.aksharanvay.tictactoe.data

/**
 * Decides which local stores "Delete All Data" clears.
 *
 * `Storage.IDENTITY` (the private `device_id` UUID) and `Storage.PUSH` (the FCM
 * registration token plus notification preferences) are deliberately preserved
 * so the install keeps its server identity and can continue receiving
 * notifications after a local wipe.
 */
object LocalDataPolicy {

    val clearedPreferences: List<String> = listOf(
        Storage.SETTINGS,
        Storage.SCORES,
        Storage.AUTH
    )

    val preservedPreferences: List<String> = listOf(
        Storage.IDENTITY,
        Storage.PUSH
    )

    fun isPreserved(preferenceName: String): Boolean =
        preferenceName in preservedPreferences
}
