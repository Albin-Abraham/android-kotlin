# Kotlin & KMP Governance Standards

1. **Pure `commonMain` Platform & Business Core**: `platform-foundation`, `platform-core/*`, `business-core`, and `infrastructure/core` must contain zero `android.*`, `androidx.*`, or Compose imports.
2. **Source-Set Isolation**: Android-specific implementations (`AndroidNetworkMonitor`) belong in `androidMain` or `platform-adapters/android`.
3. **Zero Magic Values**: Constants, keys, routes, and SDK values must be defined in centralized `*Config`, `*Constants`, `*Keys`, or `*Routes` objects—never scattered inline.
4. **Automated Enforcement**: Verified by `ArchitectureBoundaryTest` and `build-logic/quality-rules/detekt.yml`.
