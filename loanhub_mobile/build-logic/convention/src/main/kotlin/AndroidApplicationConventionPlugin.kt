import com.android.build.api.dsl.ApplicationExtension
import config.AndroidConfig
import extension.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.plugins.android.application.get().pluginId)
        pluginManager.apply(libs.plugins.kotlin.android.get().pluginId)
        pluginManager.apply(libs.plugins.kotlin.serialization.get().pluginId)

        extensions.configure<ApplicationExtension> {
            namespace = AndroidConfig.APP_NAMESPACE
            compileSdk = AndroidConfig.COMPILE_SDK

            defaultConfig {
                applicationId = AndroidConfig.APPLICATION_ID
                minSdk = AndroidConfig.MIN_SDK
                targetSdk = AndroidConfig.TARGET_SDK

                versionCode = AndroidConfig.APP_VERSION_CODE
                versionName = AndroidConfig.APP_VERSION_NAME

                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }

            buildTypes {
                release {
                    isMinifyEnabled = true
                    proguardFiles(
                        getDefaultProguardFile("proguard-android-optimize.txt"),
                        "proguard-rules.pro"
                    )
                }
            }

            tasks.withType(KotlinJvmCompile::class.java).configureEach {
                compilerOptions {
                    jvmTarget.set(AndroidConfig.JVM_TARGET)
                }
            }

            extensions.configure<ApplicationExtension> {
                compileOptions {
                    sourceCompatibility = AndroidConfig.JAVA
                    targetCompatibility = AndroidConfig.JAVA
                }
            }
        }
    }
}
