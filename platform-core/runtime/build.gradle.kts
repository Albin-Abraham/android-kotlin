plugins {
    id("zenos.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":platform-foundation"))
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
