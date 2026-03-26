plugins {
    alias(libs.plugins.loanhub.android.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.dadadadev.koin)
    alias(libs.plugins.dadadadev.ktor)
}

dependencies {
    implementation(project(":domains:exchange:api"))

    implementation(project(":core:common"))
    implementation(project(":core:domain"))
    implementation(project(":core:network"))

    testImplementation(libs.junit)
    testImplementation(libs.koin.test)
    testImplementation(libs.koin.test.junit4)
    testImplementation(libs.ktor.client.mock)
}
