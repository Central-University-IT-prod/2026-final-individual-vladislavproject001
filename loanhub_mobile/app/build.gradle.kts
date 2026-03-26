import extension.libs

plugins {
    alias(libs.plugins.loanhub.android.application)
    alias(libs.plugins.loanhub.android.compose)
    alias(libs.plugins.dadadadev.koin)

    id("com.google.gms.google-services")
    alias(libs.plugins.android.application)
    alias(libs.plugins.baselineprofile)
}

dependencies {
    implementation(project(":core:navigation"))
    implementation(project(":core:designsystem"))

    implementation(project(":domains:applications:impl"))
    implementation(project(":domains:suggestions:impl"))
    implementation(project(":domains:exchange:impl"))
    implementation(project(":domains:identity:impl"))
    implementation(project(":domains:auth:impl"))
    implementation(project(":domains:notifications:impl"))
    implementation(project(":domains:partners:impl"))

    implementation(project(":feature:application-form:api"))
    implementation(project(":feature:application-form:impl"))

    implementation(project(":feature:applications-list:api"))
    implementation(project(":feature:applications-list:impl"))

    implementation(project(":feature:application-view:api"))
    implementation(project(":feature:application-view:impl"))

    implementation(project(":feature:home:my-applications:api"))
    implementation(project(":feature:home:my-applications:impl"))
    implementation(project(":feature:home:offers-list:api"))
    implementation(project(":feature:home:offers-list:impl"))
    implementation(project(":feature:home:navigation:api"))
    implementation(project(":feature:home:navigation:impl"))

    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.profileinstaller)
    "baselineProfile"(project(":baselineprofile"))

}
