import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    jvmToolchain(25)

    android {
        namespace = "${project.group}.ui"
        compileSdk {
            version = release(37) {
                minorApiLevel = 1
            }
        }
        minSdk = 28
        androidResources.enable=true
    }

    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_25)
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.compose.runtime)
            api(libs.compose.foundation)
            api(libs.compose.material3)
            api(libs.compose.resources)
            api(project(":core"))
        }
        jvmTest.dependencies {
            implementation(kotlin("test-junit5"))
            implementation(libs.ui.test)
            implementation(libs.navigationevent.compose)
            runtimeOnly(libs.junit.platform.launcher)
        }
    }
}

tasks.withType<Test>().configureEach {
    systemProperty("rwx.ui.windowTests", providers.systemProperty("rwx.ui.windowTests").getOrElse("false"))
}
