plugins {
    `kotlin-dsl`
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    implementation(libs.detekt.gradlePlugin)
    implementation(libs.ktlint.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("kmpLibrary") {
            id = "zenos.kmp.library"
            implementationClass = "plugins.KmpLibraryConventionPlugin"
        }
        register("androidApplication") {
            id = "zenos.android.application"
            implementationClass = "plugins.AndroidApplicationConventionPlugin"
        }
        register("jvmLibrary") {
            id = "zenos.jvm.library"
            implementationClass = "plugins.JvmLibraryConventionPlugin"
        }
        register("quality") {
            id = "zenos.quality"
            implementationClass = "plugins.QualityConventionPlugin"
        }
    }
}
