package extension

import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Sets the base name for the Objective-C framework.
 *
 * @param name the base name to be set
 */
fun KotlinMultiplatformExtension.configureTargets(name: String) {
    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach {
        it.binaries.framework {
            baseName = name
            isStatic = true
            binaryOption("bundleId", "com.escodro.alkaa.$name")
        }
    }
    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }
}
