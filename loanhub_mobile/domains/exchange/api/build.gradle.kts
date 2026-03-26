plugins {
    alias(libs.plugins.loanhub.android.library)
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:domain"))
}