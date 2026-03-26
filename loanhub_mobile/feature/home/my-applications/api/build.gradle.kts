plugins {
    alias(libs.plugins.loanhub.android.feature)
}

dependencies {
    implementation(project(":feature:home:navigation:api"))
    implementation(project(":domains:applications:api"))
    implementation(project(":core:domain"))
}
