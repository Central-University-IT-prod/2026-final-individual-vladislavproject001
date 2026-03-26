import extension.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class KtorConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        dependencies {
            "implementation"(platform(libs.ktor.bom))
            "implementation"(libs.ktor.client.core)
            "implementation"(libs.ktor.client.content.negotiation)
            "implementation"(libs.ktor.serialization.kotlinx.json)
            "implementation"(libs.ktor.client.logging)

            "implementation"(libs.ktor.client.okhttp)
        }
    }
}
