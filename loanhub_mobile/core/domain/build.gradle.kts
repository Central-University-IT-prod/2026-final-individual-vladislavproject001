plugins {
    alias(libs.plugins.loanhub.android.library)
}

dependencies {
    implementation("androidx.annotation:annotation:1.9.1")
    implementation(project(":core:common"))
}
