import extension.KotlinNativeLinkService
import extension.applySdkVersion
import extension.kotlinxSerialization
import extension.lifecycleRuntime
import extension.lifecycleViewModel
import extension.sdkCompile
import extension.sdkMin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinNativeLink

plugins {
    kotlin("multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("com.escodro.kotlin-quality")
}

private val _libs: VersionCatalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

@OptIn(org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi::class)
kotlin {
    applyDefaultHierarchyTemplate()

    androidLibrary {
        compileSdk {
            applySdkVersion(_libs.sdkCompile)
        }
        minSdk = Integer.parseInt(_libs.sdkMin)

        androidResources {
            enable = true
        }

        withHostTest {
            isIncludeAndroidResources = true
        }

        withDeviceTest {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            execution = "ANDROIDX_TEST_ORCHESTRATOR"
        }

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
}

tasks.withType<Test> {
    // Prevent the task from failing when no tests are found for Android targets
    failOnNoDiscoveredTests = false
}

val kotlinNativeLinkService = gradle.sharedServices.registerIfAbsent(
    "kotlinNativeLink",
    KotlinNativeLinkService::class.java,
) {
    maxParallelUsages.set(1)
}

tasks.withType<KotlinNativeLink>().configureEach {
    usesService(kotlinNativeLinkService)
}

// Align transitive dependency versions across KMP modules so Kotlin/Native reuses a single
// klib static cache instead of rebuilding heavy Compose libraries per module.
val alignedLifecycleRuntimeVersion = _libs.lifecycleRuntime
val alignedLifecycleViewModelVersion = _libs.lifecycleViewModel
val alignedKotlinxSerializationVersion = _libs.kotlinxSerialization

configurations.configureEach {
    resolutionStrategy.eachDependency {
        when (requested.group) {
            "androidx.lifecycle" -> useVersion(alignedLifecycleRuntimeVersion)
            "org.jetbrains.androidx.lifecycle" -> useVersion(alignedLifecycleViewModelVersion)
            "org.jetbrains.kotlinx" -> {
                if (requested.name == "kotlinx-serialization-core") {
                    useVersion(alignedKotlinxSerializationVersion)
                }
            }
        }
    }
}
