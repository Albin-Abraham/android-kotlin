---
name: kmp-engine-authoring
description: >-
  Use this skill when creating a new Platform Core engine, KMP capability,
  Plugin, or EngineExtension in platform-foundation, platform-core, or infrastructure.
---

# KMP Engine Authoring Runbook

Follow these steps when adding or extending a KMP engine or capability:

1. **Check Contracts**: Review [PlatformContracts.kt](../../../platform-foundation/src/commonMain/kotlin/com/example/myapp/platform/foundation/contracts/PlatformContracts.kt) and [PlatformLifecycle.kt](../../../platform-foundation/src/commonMain/kotlin/com/example/myapp/platform/foundation/lifecycle/PlatformLifecycle.kt).
2. **Module Setup**:
   - Apply `alias(libs.plugins.zenos.kmp.library)` in `build.gradle.kts` (zero hardcoded SDK values).
   - Depend on `api(project(":platform-foundation"))` and `libs.kotlinx.coroutines.core` in `commonMain`.
3. **Implement Engine**:
   - Place capability IDs and defaults in a `*Constants` object.
   - Implement `PlatformCapability` (and extend `BasePlatformLifecycle` if stateful).
   - Use `Mutex` + Kotlin collections (`linkedMapOf`, `mutableMapOf`) instead of `java.util.concurrent.*`.
4. **Wire & Test**:
   - Register the engine/capability in [PlatformContainer.kt](../../../app/src/main/java/com/example/myapp/di/PlatformContainer.kt).
   - Add `commonTest` tests and verify `ArchitectureBoundaryTest` still passes (`make verify-architecture` and `make test-kmp`).
