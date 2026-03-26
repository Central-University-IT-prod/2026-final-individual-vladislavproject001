plugins {
    alias(libs.plugins.loanhub.android.library)
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:domain"))

    implementation(libs.ktor.serialization.kotlinx.json)
}
