package `in`.aksharanvay.tictactoe.net

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TokenPayloadTest {

    private val deviceInfo = DeviceInfo(
        osVersion = "14",
        region = "IN",
        timezone = "+05:30",
        language = "en-IN"
    )

    @Test
    fun sendsTheRealAppAndDeviceContract() {
        val payload = TokenPayloadFactory.create(
            deviceId = "550e8400-e29b-41d4-a716-446655440000",
            deviceInfo = deviceInfo,
            appSlug = "tic-tac-toe",
            packageName = "in.aksharanvay.tictactoe",
            developerAccount = "AksharAnvay",
            platform = "android",
            appVersion = "1.0.0",
            buildNumber = 1,
            environment = "production"
        )
        val json = JSONObject(payload.toJson())

        assertEquals("tic-tac-toe", json.getString("app_slug"))
        assertEquals(
            "550e8400-e29b-41d4-a716-446655440000",
            json.getString("device_id")
        )
        assertEquals("in.aksharanvay.tictactoe", json.getString("package_name"))
        assertEquals("AksharAnvay", json.getString("developer_account"))
        assertEquals("android", json.getString("platform"))
        assertEquals("1.0.0", json.getString("app_version"))
        assertEquals(1, json.getInt("build_number"))
        assertEquals("production", json.getString("environment"))
        assertEquals("14", json.getString("os_version"))
        assertEquals("IN", json.getString("region"))
        assertEquals("+05:30", json.getString("timezone"))
        assertEquals("en-IN", json.getString("language"))
        assertTrue(json.isNull("push_token"))
        assertTrue(json.isNull("push_token_type"))
        assertEquals("unknown", json.getString("push_permission_status"))
    }

    @Test
    fun omitsUnknownRegionAsNull() {
        val payload = TokenPayloadFactory.create(
            deviceId = "id",
            deviceInfo = deviceInfo.copy(region = null),
            appSlug = "tic-tac-toe",
            packageName = "in.aksharanvay.tictactoe"
        )
        assertTrue(JSONObject(payload.toJson()).isNull("region"))
    }
}
