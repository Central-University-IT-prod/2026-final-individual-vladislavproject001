plugins {
    alias(libs.plugins.loanhub.android.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.dadadadev.koin)
    alias(libs.plugins.dadadadev.room)
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:domain"))
    implementation(project(":domains:identity:api"))

    testImplementation(libs.junit)
}
