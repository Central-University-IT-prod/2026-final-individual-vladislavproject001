plugins {
    alias(libs.plugins.loanhub.android.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.dadadadev.koin)
    alias(libs.plugins.dadadadev.ktor)
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:domain"))
    implementation(project(":core:network"))
    implementation(project(":domains:partners:api"))
    implementation(project(":domains:auth:api"))

    testImplementation(libs.junit)
    testImplementation(libs.ktor.client.mock)
}
