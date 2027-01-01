# Build Engineering Standards

1. **Centralized Build Configuration**: All SDK versions (`COMPILE_SDK`, `MIN_SDK`, `TARGET_SDK`), `APPLICATION_ID`, `VERSION_CODE`, `VERSION_NAME`, and `JVM_TARGET_STR` are governed in `build-logic/src/main/kotlin/config/PlatformBuildConfig.kt` and `gradle/libs.versions.toml`.
2. **Convention Plugins**: Modules apply `zenos.kmp.library`, `zenos.android.application`, or `zenos.jvm.library`—never duplicating SDK or compiler settings.
3. **Build-Time vs. Runtime Compatibility**: `MIN_SDK` / `TARGET_SDK` govern packaging; runtime capability checks handle OS/hardware availability.
4. **Build Optimization**: `gradle.properties` enables Gradle build cache, configuration cache, and parallel execution.
