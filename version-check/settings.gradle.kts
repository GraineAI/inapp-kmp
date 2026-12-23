pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    plugins {
        id("org.jetbrains.kotlin.multiplatform") version providers.gradleProperty("kotlin").get()
        id("org.jetbrains.kotlin.plugin.compose") version providers.gradleProperty("kotlin").get()
        id("org.jetbrains.compose") version providers.gradleProperty("compose").get()
        id("com.android.library") version providers.gradleProperty("agp").get()
    }
}
dependencyResolutionManagement {
    repositories {
        maven("https://maven.graine.ai") {
            content {
                includeGroup("ai.graine")
                includeGroup("io.github.webrtc-sdk")
            }
        }
        google()
        mavenCentral()
    }
}
rootProject.name = "version-check"
