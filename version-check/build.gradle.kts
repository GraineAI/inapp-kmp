/*
 * AN APP ON OTHER VERSIONS (run.sh).
 *
 * The app chooses the versions of Kotlin, kotlinx-datetime, kotlinx-coroutines
 * and Compose it shares with this library, so the library has to run on more
 * than the ones it was built with. This is a small app on whichever versions
 * run.sh names: src/app is written as an app writes it, and src/check runs it
 * on the JVM and on the iPhone simulator.
 *
 * The library: the files of a build (-Pgraine.built=<the kmp folder>), or a
 * published version (-Pgraine.version=<version>).
 */
plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

fun version(of: String) = providers.gradleProperty(of).get()
val built = providers.gradleProperty("graine.built").orNull?.let { file(it) }
val published = providers.gradleProperty("graine.version").orNull
check((built == null) != (published == null)) { "Name the library: -Pgraine.built=<folder> or -Pgraine.version=<version>" }

fun androidSdk(folder: File) = folder.resolve("gradle.properties").readLines().first { it.startsWith("GRAINE_ANDROID_VERSION=") }.substringAfter('=')

kotlin {
    compilerOptions { optIn.add("kotlin.time.ExperimentalTime") }
    androidTarget { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
    iosSimulatorArm64 {
        binaries.all {
            // A function the library calls and this app's versions do not have stops the build, not the app.
            freeCompilerArgs += listOf("-Xpartial-linkage-loglevel=ERROR")
            providers.gradleProperty("graine.iosTestLinkerOpts").orNull?.let { opts -> linkerOpts(opts.split(' ').filter { it.isNotBlank() }) }
        }
    }
    sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.kotlinx:kotlinx-datetime:${version("datetime")}")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:${version("coroutines")}")
            implementation("org.jetbrains.compose.runtime:runtime:${version("compose")}")
            implementation("org.jetbrains.compose.foundation:foundation:${version("compose")}")
            implementation("org.jetbrains.compose.ui:ui:${version("compose")}")
        }
        commonTest.dependencies { implementation(kotlin("test")) }
        // The same sources on both sides: a build's files have no common half.
        for ((side, tests) in listOf("androidMain" to "androidUnitTest", "iosSimulatorArm64Main" to "iosSimulatorArm64Test")) {
            getByName(side).kotlin.srcDir("src/app/kotlin")
            // kotlinx-datetime 0.6 has a time type of its own, and so has a "compat" release of a newer one.
            getByName(side).kotlin.srcDir(if (version("datetime").let { it.startsWith("0.6.") || "compat" in it }) "src/on06/kotlin" else "src/on07/kotlin")
            getByName(tests).kotlin.srcDir("src/check/kotlin")
        }
        androidMain.dependencies {
            if (built != null) {
                // run.sh lays them out. A checkout without the Android SDK beside it takes the published one.
                implementation(fileTree(layout.buildDirectory.dir("library")) { include("*.jar") })
                if (!built.resolve("../android/graine-inapp").isDirectory) implementation("ai.graine:inapp-android:${androidSdk(built)}")
            } else {
                implementation("ai.graine:inapp-kmp-compose:$published")
            }
        }
        getByName("iosSimulatorArm64Main").dependencies {
            if (built != null) {
                implementation(files(
                    built.resolve("inapp-kmp/build/classes/kotlin/iosSimulatorArm64/main/klib/inapp-kmp"),
                    built.resolve("inapp-kmp/build/classes/kotlin/iosSimulatorArm64/main/cinterop/inapp-kmp-cinterop-GraineObjC"),
                    built.resolve("inapp-kmp-compose/build/classes/kotlin/iosSimulatorArm64/main/klib/inapp-kmp-compose"),
                ))
            } else {
                implementation("ai.graine:inapp-kmp-compose:$published")
            }
        }
        getByName("androidUnitTest").dependencies { implementation("junit:junit:4.13.2") }
    }
}

android {
    namespace = "shop"
    compileSdk = 36
    defaultConfig { minSdk = 24 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions { unitTests.isReturnDefaultValues = true }
}

// What the app ran with, for links.mjs: every library, and which of them are this one.
tasks.withType<Test>().configureEach {
    val list = layout.buildDirectory.file("classpath.txt").get().asFile
    doFirst {
        val jars = classpath.files.filter { it.isFile }.map { it.path }
        list.writeText(jars.joinToString("\n"))
        File("$list.library").writeText(jars.filter { "/version-check/build/library/" in it || Regex("/inapp-(kmp|android)[^/]*/").containsMatchIn(it) }.joinToString("\n"))
    }
}

providers.gradleProperty("graine.simulator").orNull?.let { device ->
    tasks.withType<org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeSimulatorTest>().configureEach { this.device.set(device) }
}
