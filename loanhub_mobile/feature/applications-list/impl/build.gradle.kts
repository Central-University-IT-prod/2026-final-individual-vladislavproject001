plugins {
    alias(libs.plugins.loanhub.android.feature)
    alias(libs.plugins.dadadadev.koin)
}

dependencies {
    implementation(project(":feature:applications-list:api"))
    implementation(project(":feature:application-form:api"))
    implementation(project(":domains:applications:api"))

    implementation(project(":core:domain"))
}
