package `in`.aksharanvay.tictactoe

/**
 * Single source of truth for app identity, environment and backend endpoints.
 * Values that differ per environment or must stay private are injected by
 * Gradle from `local.properties` (see `app/build.gradle.kts`).
 */
object AppConfig {

    const val APP_NAME = "XOLO"
    const val APP_SLUG = BuildConfig.APP_SLUG
    const val DEVELOPER_ACCOUNT = BuildConfig.DEVELOPER_ACCOUNT
    const val PLATFORM = BuildConfig.PLATFORM
    const val STORE_PACKAGE_NAME = BuildConfig.STORE_PACKAGE_NAME

    /** Canonical package name, even when a debug suffix is installed. */
    val PACKAGE_NAME: String = BuildConfig.APPLICATION_ID.removeSuffix(".debug")

    const val TOKEN_PATH = "/api/v1/token"
    const val CONTACT_PATH = "/api/v1/contact-us"

    val ENVIRONMENT: String = if (BuildConfig.DEBUG) "development" else "production"

    /** Empty when the owner has not supplied a backend for this build type. */
    val API_BASE_URL: String = BuildConfig.API_BASE_URL.trim().trimEnd('/')

    /**
     * Development-only signature secret. Release builds always receive an empty
     * value because AGENTS.md forbids embedding a production shared secret.
     */
    val API_SIGNING_SECRET: String = BuildConfig.API_SIGNING_SECRET
    val API_KEY: String = BuildConfig.API_KEY

    val PRIVACY_POLICY_URL: String = BuildConfig.PRIVACY_POLICY_URL
    val TERMS_URL: String = BuildConfig.TERMS_URL

    val PLAY_STORE_URL: String =
        "https://play.google.com/store/apps/details?id=$STORE_PACKAGE_NAME"
    val PLAY_STORE_MARKET_URL: String = "market://details?id=$STORE_PACKAGE_NAME"

    /** Token and contact calls are only attempted when fully configured. */
    val isApiConfigured: Boolean
        get() = API_BASE_URL.isNotBlank() && API_SIGNING_SECRET.isNotBlank()
}
