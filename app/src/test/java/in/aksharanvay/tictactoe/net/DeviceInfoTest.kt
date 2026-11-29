package `in`.aksharanvay.tictactoe.net

import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceInfoTest {

    @Test
    fun formatsPositiveOffsets() {
        assertEquals("+05:30", DeviceInfo.formatUtcOffset(19_800_000))
        assertEquals("+05:45", DeviceInfo.formatUtcOffset(20_700_000))
    }

    @Test
    fun formatsNegativeOffsets() {
        assertEquals("-04:00", DeviceInfo.formatUtcOffset(-14_400_000))
        assertEquals("-05:30", DeviceInfo.formatUtcOffset(-19_800_000))
    }

    @Test
    fun formatsUtc() {
        assertEquals("+00:00", DeviceInfo.formatUtcOffset(0))
    }
}
