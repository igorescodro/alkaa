rootProject.name = "alkaa"

include(":app")
include(":desktop-app")
include(":features:alarm-api")
include(":features:alarm")
include(":features:task")
include(":features:task-api")
include(":features:category-api")
include(":features:category")
include(":features:preference")
include(":features:tracker")
include(":features:search")
include(":features:glance")
include(":features:navigation")
include(":features:navigation-api")
include(":features:overview")
include(":data:repository")
include(":data:local")
include(":data:datastore")
include(":libraries:coroutines")
include(":libraries:test")
include(":libraries:designsystem")
include(":libraries:appstate")
include(":libraries:parcelable")
include(":libraries:permission")

include(":domain")
include(":shared")
include(":resources")

include(":features:home")

pluginManagement {
    includeBuild("plugins")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
