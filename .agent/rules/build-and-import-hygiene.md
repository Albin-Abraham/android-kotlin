---
description: Rules for Gradle convention plugins, centralized constants, and Kotlin import hygiene.
---

# Build Engineering & Import Hygiene Rules

1. **Convention Plugins**:
   - New KMP library modules must apply `alias(libs.plugins.zenos.kmp.library)`.
   - Standalone JVM dev-tools must apply `alias(libs.plugins.zenos.jvm.library)`.
   - Never duplicate `compileSdk`, `minSdk`, `targetSdk`, or `jvmTarget` in module `build.gradle.kts` files.
2. **Import Hygiene**:
   - Follow `.editorconfig` and `build-logic/quality-rules/detekt.yml` (`UnusedImports` and controlled `WildcardImport` allowlist).
   - Use `AppIcons` for Material icons and `PlatformFoundationApi` (`com.example.myapp.platform.foundation.*`) for foundation types.
3. **Centralized Constants**:
   - Avoid inline string/numeric literals in business logic, routes, or form schemas; place them in dedicated `*Constants` / `*Keys` / `*Routes` objects.
