import com.android.build.gradle.LibraryExtension
import config.AndroidConfig
import extension.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import java.util.Locale

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.plugins.android.library.get().pluginId)
        pluginManager.apply(libs.plugins.kotlin.android.get().pluginId)
        pluginManager.apply(libs.plugins.kotlin.serialization.get().pluginId)

        extensions.configure<LibraryExtension> {
            compileSdk = AndroidConfig.COMPILE_SDK

            namespace = buildString {
                append("com.dadadadev.loanhub.")
                append(path.trim(':').replace(':', '.')
                    .replace('-', '.')
                    .lowercase(Locale.ROOT)
                )
            }

            defaultConfig {
                minSdk = AndroidConfig.MIN_SDK
                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }

            compileOptions {
                sourceCompatibility = AndroidConfig.JAVA
                targetCompatibility = AndroidConfig.JAVA
            }
        }
        
        tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
            compilerOptions {
                jvmTarget.set(AndroidConfig.JVM_TARGET)
            }
        }

        dependencies {
            "implementation"(libs.kotlinx.serialization.json)
            "testImplementation"(libs.junit)
        }
    }
}
