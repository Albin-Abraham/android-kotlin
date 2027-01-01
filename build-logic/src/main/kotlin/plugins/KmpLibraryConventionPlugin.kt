package plugins

import com.android.build.gradle.LibraryExtension
import config.PlatformBuildConfig
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Convention plugin for pure-Kotlin Multiplatform platform & business modules.
 * Targets JVM (fast commonTest/jvmTest) and Android Library with centralized SDK config.
 */
class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        pluginManager.apply("com.android.library")

        extensions.configure<KotlinMultiplatformExtension> {
            jvm {
                compilerOptions {
                    jvmTarget.set(JvmTarget.fromTarget(PlatformBuildConfig.JVM_TARGET_STR))
                }
            }
            androidTarget {
                compilerOptions {
                    jvmTarget.set(JvmTarget.fromTarget(PlatformBuildConfig.JVM_TARGET_STR))
                }
            }
        }

        extensions.configure<LibraryExtension> {
            val moduleSuffix = path.removePrefix(":").replace(":", ".").replace("-", "_")
            namespace = "${PlatformBuildConfig.NAMESPACE_PREFIX}.$moduleSuffix"
            compileSdk = PlatformBuildConfig.COMPILE_SDK

            defaultConfig {
                minSdk = PlatformBuildConfig.MIN_SDK
            }

            compileOptions {
                sourceCompatibility = PlatformBuildConfig.JAVA_VERSION
                targetCompatibility = PlatformBuildConfig.JAVA_VERSION
            }
        }
    }
}
