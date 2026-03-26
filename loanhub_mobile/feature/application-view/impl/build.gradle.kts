plugins {
    alias(libs.plugins.loanhub.android.feature)
    alias(libs.plugins.dadadadev.koin)
}

dependencies {
    implementation(project(":feature:application-view:api"))

    implementation(project(":domains:applications:api"))
    implementation(project(":domains:exchange:api"))

    implementation(project(":core:domain"))
}