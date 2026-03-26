plugins {
    alias(libs.plugins.loanhub.android.library)
    alias(libs.plugins.dadadadev.ktor)
}

dependencies {
    implementation(project(":core:common"))
}