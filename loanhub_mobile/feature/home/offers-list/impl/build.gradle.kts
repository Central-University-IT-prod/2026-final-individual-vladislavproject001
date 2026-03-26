plugins {
    alias(libs.plugins.loanhub.android.feature)
    alias(libs.plugins.dadadadev.koin)
}

dependencies {
    implementation(project(":feature:home:navigation:api"))
    implementation(project(":feature:home:offers-list:api"))
    implementation(project(":domains:partners:api"))

    implementation(project(":core:domain"))
    implementation(libs.coil.compose)
}
