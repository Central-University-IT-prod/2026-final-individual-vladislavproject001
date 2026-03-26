plugins {
    alias(libs.plugins.loanhub.android.library)
    alias(libs.plugins.loanhub.android.compose)
    alias(libs.plugins.dadadadev.koin)
}

dependencies {
    implementation(project(":feature:home:navigation:api"))
    implementation(project(":feature:home:my-applications:api"))
    implementation(project(":feature:home:offers-list:api"))
    implementation(project(":feature:applications-list:api"))
    implementation(project(":feature:application-view:api"))
    implementation(project(":feature:application-form:api"))
    implementation(project(":domains:applications:api"))

    implementation(project(":core:common"))
    implementation(project(":core:domain"))
    implementation(project(":core:navigation"))

    implementation(libs.androidx.navigation.compose)
}
