package extension

import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters

/**
 * Gradle build service used to serialize Kotlin/Native link tasks so concurrent LLVM linkers do
 * not contend for memory on CI runners.
 */
abstract class KotlinNativeLinkService : BuildService<BuildServiceParameters.None>
