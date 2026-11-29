package `in`.aksharanvay.tictactoe.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class DeviceIdStoreTest {

    @Test
    fun createsAReusableUuid() {
        val store = InMemoryStore()
        val deviceIds = DeviceIdStore(store)

        val first = deviceIds.getOrCreate()
        val second = deviceIds.getOrCreate()

        assertEquals(first, second)
        UUID.fromString(first)
    }

    @Test
    fun preservesAnExistingId() {
        val existing = "550e8400-e29b-41d4-a716-446655440000"
        val store = InMemoryStore(strings = mutableMapOf("device_id" to existing))
        assertEquals(existing, DeviceIdStore(store).getOrCreate())
    }

    @Test
    fun clearingGeneratesANewId() {
        val store = InMemoryStore()
        val deviceIds = DeviceIdStore(store)
        val first = deviceIds.getOrCreate()

        deviceIds.clear()
        val second = deviceIds.getOrCreate()

        assertNotEquals(first, second)
        assertTrue(second.isNotBlank())
    }
}
