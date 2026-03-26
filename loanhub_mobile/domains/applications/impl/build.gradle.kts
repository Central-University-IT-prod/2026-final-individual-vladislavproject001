plugins {
    alias(libs.plugins.loanhub.android.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.dadadadev.koin)
    alias(libs.plugins.dadadadev.ktor)
    alias(libs.plugins.dadadadev.room)
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:domain"))
    implementation(project(":core:network"))
    implementation(project(":domains:applications:api"))
    implementation(project(":domains:auth:api"))

    testImplementation(libs.junit)
    testImplementation(libs.koin.test)
    testImplementation(libs.koin.test.junit4)
}
