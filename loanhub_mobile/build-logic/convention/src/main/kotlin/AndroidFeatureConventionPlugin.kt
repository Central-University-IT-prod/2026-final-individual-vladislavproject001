import extension.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.plugins.loanhub.android.library.get().pluginId)
        pluginManager.apply(libs.plugins.loanhub.android.compose.get().pluginId)

        dependencies {
            "implementation"(project(":core:common"))
            "implementation"(project(":core:domain"))
            "implementation"(project(":core:designsystem"))
            "implementation"(project(":core:navigation"))

            "implementation"(libs.androidx.core.ktx)
            "implementation"(libs.androidx.lifecycle.runtime.ktx)
            "implementation"(libs.androidx.activity.compose)
            "implementation"(libs.androidx.navigation.compose)

            "implementation"(libs.orbit.core)
            "implementation"(libs.orbit.viewmodel)
            "implementation"(libs.orbit.compose)
        }
    }
}
