plugins {
    alias(libs.plugins.loanhub.android.feature)
    alias(libs.plugins.dadadadev.koin)
}

dependencies {
    implementation(project(":feature:application-form:api"))
    implementation(project(":feature:home:my-applications:api"))
    implementation(project(":domains:applications:api"))
    implementation(project(":domains:identity:api"))
    implementation(project(":domains:suggestions:api"))
    implementation(project(":domains:exchange:api"))
    implementation(project(":core:domain"))
}
