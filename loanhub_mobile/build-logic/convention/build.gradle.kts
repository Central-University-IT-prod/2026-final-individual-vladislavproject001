import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

group = "com.dadadadev.loanhub.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_21
    }
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.compiler.gradlePlugin)
    compileOnly(libs.android.tools.common)

    // Workaround for version catalog working inside precompiled scripts
    // Issue - https://github.com/gradle/gradle/issues/15383
    implementation(files(libs.javaClass.superclass.protectionDomain.codeSource.location))
}

tasks {
    validatePlugins {
        enableStricterValidation = true
        failOnWarning = true
    }
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = libs.plugins.loanhub.android.application.get().pluginId
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = libs.plugins.loanhub.android.library.get().pluginId
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidFeature") {
            id = libs.plugins.loanhub.android.feature.get().pluginId
            implementationClass = "AndroidFeatureConventionPlugin"
        }
        register("androidCompose") {
            id = libs.plugins.loanhub.android.compose.get().pluginId
            implementationClass = "AndroidComposeConventionPlugin"
        }
        register("ktor") {
            id = libs.plugins.dadadadev.ktor.get().pluginId
            implementationClass = "KtorConventionPlugin"
        }
        register("koin") {
            id = libs.plugins.dadadadev.koin.get().pluginId
            implementationClass = "KoinConventionPlugin"
        }
        register("room") {
            id = libs.plugins.dadadadev.room.get().pluginId
            implementationClass = "RoomConventionPlugin"
        }
    }
}