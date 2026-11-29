package `in`.aksharanvay.tictactoe.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalDataPolicyTest {

    @Test
    fun `clears progress settings and credentials`() {
        assertTrue(LocalDataPolicy.clearedPreferences.contains(Storage.SETTINGS))
        assertTrue(LocalDataPolicy.clearedPreferences.contains(Storage.SCORES))
        assertTrue(LocalDataPolicy.clearedPreferences.contains(Storage.AUTH))
    }

    @Test
    fun `preserves device id and fcm registration`() {
        assertTrue(LocalDataPolicy.isPreserved(Storage.IDENTITY))
        assertTrue(LocalDataPolicy.isPreserved(Storage.PUSH))
    }

    @Test
    fun `never clears a preserved store`() {
        LocalDataPolicy.preservedPreferences.forEach { name ->
            assertFalse(
                "Preserved store $name must not be cleared",
                LocalDataPolicy.clearedPreferences.contains(name)
            )
        }
    }

    @Test
    fun `every app store has an explicit decision`() {
        val all = listOf(Storage.SETTINGS, Storage.SCORES, Storage.IDENTITY, Storage.AUTH, Storage.PUSH)
        assertEquals(
            all.toSet(),
            (LocalDataPolicy.clearedPreferences + LocalDataPolicy.preservedPreferences).toSet()
        )
    }
}
