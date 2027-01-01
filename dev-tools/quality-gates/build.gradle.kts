plugins {
    id("zenos.jvm.library")
}

dependencies {
    implementation(project(":dev-tools:policy-engine"))
    testImplementation(libs.junit)
}
