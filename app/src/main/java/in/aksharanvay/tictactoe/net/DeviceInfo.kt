package `in`.aksharanvay.tictactoe.net

import android.os.Build
import java.util.Locale
import java.util.TimeZone

/**
 * Real device values for the Token API. Formatting is kept pure so it can be
 * verified on the JVM.
 */
data class DeviceInfo(
    val osVersion: String,
    val region: String?,
    val timezone: String,
    val language: String
) {
    companion object {
        fun fromAndroid(): DeviceInfo {
            val locale = Locale.getDefault()
            val region = locale.country.takeIf { it.isNotBlank() }
            val language = locale.toLanguageTag().takeIf { it.isNotBlank() && it != "und" }
                ?: "en"
            return DeviceInfo(
                osVersion = Build.VERSION.RELEASE.orEmpty(),
                region = region,
                timezone = formatUtcOffset(TimeZone.getDefault().getOffset(System.currentTimeMillis())),
                language = language
            )
        }

        /** `+05:30`, `-04:00`, `+00:00`. */
        fun formatUtcOffset(offsetMillis: Int): String {
            val totalMinutes = offsetMillis / 60_000
            val sign = if (totalMinutes < 0) "-" else "+"
            val absolute = kotlin.math.abs(totalMinutes)
            return String.format(
                Locale.US,
                "%s%02d:%02d",
                sign,
                absolute / 60,
                absolute % 60
            )
        }
    }
}
