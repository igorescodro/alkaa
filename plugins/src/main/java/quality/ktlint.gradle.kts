package quality

import extension.ktlint

val ktlint: Configuration by configurations.creating
private val _libs: VersionCatalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    ktlint(_libs.ktlint)
}

tasks {
    register<JavaExec>("ktlint") {
        description = "Check Kotlin code style."
        classpath = ktlint
        mainClass.set("com.pinterest.ktlint.Main")
        val outputFile = layout.buildDirectory.file("reports/ktlint.xml")
        inputs.files(layout.projectDirectory.dir("src").asFileTree.matching { include("**/*.kt") })
            .withPropertyName("sourceFiles")
            .withPathSensitivity(PathSensitivity.RELATIVE)
            .ignoreEmptyDirectories()
        inputs.file(rootProject.layout.projectDirectory.file(".editorconfig"))
            .withPropertyName("editorconfig")
            .withPathSensitivity(PathSensitivity.NONE)
            .optional()
        outputs.file(outputFile)
            .withPropertyName("outputFile")
        outputs.cacheIf { true }
        args(
            "src/**/*.kt",
            "--reporter=plain",
            "--reporter=checkstyle," +
                    "output=${outputFile.get().asFile.path}",
        )
    }

    register<JavaExec>("ktlintFormat") {
        description = "Fix Kotlin code style deviations."
        classpath = ktlint
        mainClass.set("com.pinterest.ktlint.Main")
        args("-F", "src/**/*.kt")
    }
}
