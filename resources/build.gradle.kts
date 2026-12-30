import extension.configureTargets

plugins {
    alias(libs.plugins.escodro.multiplatform)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
}

@OptIn(org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi::class)
kotlin {
    configureTargets("resources")

    sourceSets {
        commonMain.dependencies {
            api(libs.compose.components.resources)
            api(libs.kotlinx.collections.immutable)

            implementation(libs.compose.runtime)
            implementation(libs.koin.core)
        }
    }

    androidLibrary {
        namespace = "com.escodro.resources"
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.escodro.resources"
    generateResClass = always
}
