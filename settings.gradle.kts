rootProject.name = "kmp-foundation"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    // Convention plugins do projeto (quality gates, targets KMP).
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

// Casca Android: o AGP 9 proíbe um módulo KMP de ser `com.android.application`.
include(":androidApp")
// Agregador: navegação, composition root e o único framework iOS.
include(":shared")

include(":core:common")
include(":core:native-bridge")
include(":core:network")
include(":core:testing")
include(":core:ui:designsystem")

include(":feature:devices")
