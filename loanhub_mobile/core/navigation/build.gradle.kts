plugins {
    alias(libs.plugins.loanhub.android.library)
    alias(libs.plugins.loanhub.android.compose)
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:domain"))

    implementation(libs.androidx.navigation.compose)
}
