import io.github.rwx.build.AppVersionSupport
import io.github.rwx.build.I18nGenerationSupport

plugins {
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.android.kmp.library) apply false
    alias(libs.plugins.compose) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

group = property("group") as String
version = property("version") as String

allprojects {
    group = rootProject.group
    version = rootProject.version

}

val generateI18nSources = I18nGenerationSupport.register(rootProject)
val generateAppVersionSource = AppVersionSupport.register(rootProject)

val bundledMods by configurations.creating {
    isCanBeConsumed = false
    isTransitive = false
}

dependencies {
    bundledMods(project(":builtin-mods:area-control"))
}

val stageBuiltinMods = tasks.register<Copy>("stageBuiltinMods") {
    from(bundledMods)
    into(layout.projectDirectory.dir("assets/builtin_mods"))
}

// generateAssetList 由 android/desktop 子项目通过 AssetListGenerationSupport 注册到根项目
tasks.matching { it.name == "generateAssetList" }.configureEach {
    dependsOn(stageBuiltinMods)
}

project(":core").tasks.matching { it.name.startsWith("compile") }.configureEach {
    dependsOn(generateI18nSources, generateAppVersionSource)
}

subprojects {
    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        if (project.path != ":android") {
            options.release = 25
        }
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        systemProperty("user.language", "en")
        systemProperty("user.country", "US")
    }
}
