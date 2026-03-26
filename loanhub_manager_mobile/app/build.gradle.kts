plugins {
    alias(libs.plugins.loanhub.manager.android.application)
    alias(libs.plugins.loanhub.manager.android.compose)
    alias(libs.plugins.loanhub.manager.koin)
    alias(libs.plugins.loanhub.manager.ktor)
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    implementation(libs.orbit.core)
    implementation(libs.orbit.viewmodel)
    implementation(libs.orbit.compose)
    implementation(libs.androidx.security.crypto)
}
android {
    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}
