plugins {
    alias(libs.plugins.loanhub.android.feature)
    alias(libs.plugins.dadadadev.koin)
}

dependencies {
    implementation(project(":feature:home:my-applications:api"))
    implementation(project(":feature:home:navigation:api"))
    implementation(project(":feature:applications-list:api"))
    implementation(project(":feature:application-view:api"))
    implementation(project(":feature:application-form:api"))

    implementation(project(":domains:suggestions:api"))
    implementation(project(":domains:applications:api"))
    implementation(project(":domains:auth:api"))
    implementation(project(":domains:notifications:api"))

    implementation(project(":core:domain"))
}
