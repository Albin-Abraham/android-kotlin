package plugins

import com.android.build.api.dsl.ApplicationExtension
import config.PlatformBuildConfig
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

/**
 * Convention plugin for the Android Application shell.
 * Enforces centralized SDK, Java, and Kotlin compiler settings from [PlatformBuildConfig].
 */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")
        pluginManager.apply("org.jetbrains.kotlin.android")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

        extensions.configure<ApplicationExtension> {
            namespace = PlatformBuildConfig.NAMESPACE_PREFIX
            compileSdk = PlatformBuildConfig.COMPILE_SDK

            defaultConfig {
                applicationId = PlatformBuildConfig.APPLICATION_ID
                minSdk = PlatformBuildConfig.MIN_SDK
                targetSdk = PlatformBuildConfig.TARGET_SDK
                versionCode = PlatformBuildConfig.VERSION_CODE
                versionName = PlatformBuildConfig.VERSION_NAME
                testInstrumentationRunner = PlatformBuildConfig.TEST_INSTRUMENTATION_RUNNER
            }

            compileOptions {
                sourceCompatibility = PlatformBuildConfig.JAVA_VERSION
                targetCompatibility = PlatformBuildConfig.JAVA_VERSION
            }

            buildFeatures {
                compose = true
            }
        }

        extensions.configure<KotlinAndroidProjectExtension> {
            compilerOptions {
                jvmTarget.set(JvmTarget.fromTarget(PlatformBuildConfig.JVM_TARGET_STR))
            }
        }
    }
}
