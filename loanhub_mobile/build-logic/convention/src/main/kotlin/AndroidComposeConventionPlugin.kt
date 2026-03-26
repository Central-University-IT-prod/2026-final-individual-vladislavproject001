import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import extension.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.plugins.kotlin.compose.get().pluginId)

        pluginManager.withPlugin("com.android.application") {
            extensions.configure<ApplicationExtension> {
                buildFeatures { compose = true }
            }
        }
        pluginManager.withPlugin("com.android.library") {
            extensions.configure<LibraryExtension> {
                buildFeatures { compose = true }
            }
        }

        dependencies {
            "implementation"(platform(libs.androidx.compose.bom))
            "androidTestImplementation"(platform(libs.androidx.compose.bom))

            "implementation"(libs.androidx.compose.ui)
            "implementation"(libs.androidx.activity.compose)
            "implementation"(libs.androidx.compose.ui.graphics)
            "implementation"(libs.androidx.compose.ui.tooling.preview)
            "implementation"(libs.androidx.compose.material3)
            "implementation"(libs.androidx.material3.icons.extended)

            "debugImplementation"(libs.androidx.compose.ui.tooling)
            "debugImplementation"(libs.androidx.compose.ui.test.manifest)

            // Testing
            "testImplementation"(libs.junit)
            "androidTestImplementation"(libs.androidx.junit)
            "androidTestImplementation"(libs.androidx.espresso.core)
            "androidTestImplementation"(libs.androidx.compose.ui.test.junit4)
        }
    }
}
