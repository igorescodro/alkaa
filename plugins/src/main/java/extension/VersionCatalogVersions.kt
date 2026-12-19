package extension

import org.gradle.api.artifacts.VersionCatalog

val VersionCatalog.sdkCompile: String
    get() = findVersion("android.sdk.compile").get().requiredVersion

val VersionCatalog.sdkMin: String
    get() = findVersion("android.sdk.min").get().requiredVersion

val VersionCatalog.kotlinxSerialization: String
    get() = findVersion("kotlinx.serialization").get().requiredVersion

val VersionCatalog.lifecycleViewModel: String
    get() = findVersion("lifecycle.viewmodel").get().requiredVersion

val VersionCatalog.lifecycleRuntime: String
    get() = findVersion("lifecycle.runtime").get().requiredVersion
