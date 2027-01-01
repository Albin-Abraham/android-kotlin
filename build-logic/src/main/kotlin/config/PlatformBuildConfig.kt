package config

import org.gradle.api.JavaVersion

/**
 * Centralized Build & SDK Configuration for the ZenOS KMP Enterprise Platform.
 * Eliminates hardcoded magic numbers and scattered SDK/target values across modules.
 */
object PlatformBuildConfig {
    const val NAMESPACE_PREFIX = "com.example.myapp"
    const val APPLICATION_ID = "com.example.myapp"

    const val COMPILE_SDK = 36
    const val MIN_SDK = 25
    const val TARGET_SDK = 36

    const val VERSION_CODE = 1
    const val VERSION_NAME = "1.0.0"

    const val JVM_TARGET_STR = "11"
    val JAVA_VERSION: JavaVersion = JavaVersion.VERSION_11

    const val IOS_DEPLOYMENT_TARGET = "15.0"
    const val TEST_INSTRUMENTATION_RUNNER = "androidx.test.runner.AndroidJUnitRunner"
}
