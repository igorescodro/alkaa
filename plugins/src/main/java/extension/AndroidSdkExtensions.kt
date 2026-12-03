package extension

import com.android.build.api.dsl.CompileSdkSpec

/**
 * Represents a parsed Android SDK version with a [major] API level and an optional [minor] level.
 */
data class AndroidSdkVersion(
    val major: Int,
    val minor: Int?,
)

/**
 * Parses an Android SDK version string such as `"37"` or `"37.1"` into an [AndroidSdkVersion].
 */
fun String.toAndroidSdkVersion(): AndroidSdkVersion {
    val parts = split(".")
    require(parts.size in 1..2) {
        "Invalid Android SDK version format: '$this'. Expected '<major>' or '<major>.<minor>'."
    }
    return AndroidSdkVersion(
        major = parts[0].toInt(),
        minor = parts.getOrNull(1)?.toInt(),
    )
}

/**
 * Configures [CompileSdkSpec] from a version string such as `"37"` or `"37.1"`.
 */
fun CompileSdkSpec.applySdkVersion(sdkVersion: String) {
    val parsed = sdkVersion.toAndroidSdkVersion()
    version = release(parsed.major) {
        parsed.minor?.let { minorApiLevel = it }
    }
}
