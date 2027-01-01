plugins {
    id("zenos.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":platform-foundation"))
            api(project(":platform-core:runtime"))
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
