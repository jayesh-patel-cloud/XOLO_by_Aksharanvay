package `in`.aksharanvay.tictactoe.net

import `in`.aksharanvay.tictactoe.AppConfig
import `in`.aksharanvay.tictactoe.BuildConfig

data class TokenPayload(
    val appSlug: String,
    val deviceId: String,
    val packageName: String,
    val developerAccount: String,
    val platform: String,
    val appVersion: String,
    val buildNumber: Int,
    val environment: String,
    val osVersion: String,
    val region: String?,
    val timezone: String,
    val language: String,
    val pushToken: String?,
    val pushTokenType: String?,
    val pushPermissionStatus: String
) {
    fun toJson(): String = Json.objectOf(
        listOf(
            "app_slug" to appSlug,
            "device_id" to deviceId,
            "package_name" to packageName,
            "developer_account" to developerAccount,
            "platform" to platform,
            "app_version" to appVersion,
            "build_number" to buildNumber,
            "environment" to environment,
            "os_version" to osVersion,
            "region" to region,
            "timezone" to timezone,
            "language" to language,
            "push_token" to pushToken,
            "push_token_type" to pushTokenType,
            "push_permission_status" to pushPermissionStatus
        )
    )
}

object TokenPayloadFactory {

    fun create(
        deviceId: String,
        deviceInfo: DeviceInfo,
        appSlug: String = AppConfig.APP_SLUG,
        packageName: String = AppConfig.PACKAGE_NAME,
        developerAccount: String = AppConfig.DEVELOPER_ACCOUNT,
        platform: String = AppConfig.PLATFORM,
        appVersion: String = BuildConfig.VERSION_NAME,
        buildNumber: Int = BuildConfig.VERSION_CODE,
        environment: String = AppConfig.ENVIRONMENT,
        pushToken: String? = null,
        pushTokenType: String? = null,
        pushPermissionStatus: String = "unknown"
    ): TokenPayload = TokenPayload(
        appSlug = appSlug,
        deviceId = deviceId,
        packageName = packageName,
        developerAccount = developerAccount,
        platform = platform,
        appVersion = appVersion,
        buildNumber = buildNumber,
        environment = environment,
        osVersion = deviceInfo.osVersion,
        region = deviceInfo.region,
        timezone = deviceInfo.timezone,
        language = deviceInfo.language,
        pushToken = pushToken,
        pushTokenType = pushTokenType,
        pushPermissionStatus = pushPermissionStatus
    )
}
