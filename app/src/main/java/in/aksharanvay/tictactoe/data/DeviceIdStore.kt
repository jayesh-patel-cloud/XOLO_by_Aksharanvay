package `in`.aksharanvay.tictactoe.data

import java.util.UUID

/**
 * A private, app-specific identifier. It is generated once, reused across
 * launches/updates, and only replaced after local data is deleted or the app is
 * reinstalled.
 */
class DeviceIdStore(private val store: KeyValueStore) {

    fun getOrCreate(): String {
        val existing = store.getString(KEY_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val generated = UUID.randomUUID().toString()
        store.putString(KEY_DEVICE_ID, generated)
        return generated
    }

    fun clear() {
        store.remove(KEY_DEVICE_ID)
    }

    private companion object {
        const val KEY_DEVICE_ID = "device_id"
    }
}
