---
description: Root governance constitution for the ZenOS Contract-Driven KMP Enterprise Platform.
---

# ZenOS KMP Enterprise Platform — Agent Rules

This repository is a **Contract-Driven KMP Enterprise Platform** organized into three governance domains:

1. **Platform Core Engineering** (`platform-foundation/`, `platform-core/*`): Pure-Kotlin `commonMain` runtime engines and contracts. **Zero** `android.*`, `androidx.*`, `org.jetbrains.compose.*`, `ui-platform`, or `features.*` imports.
2. **Business Core & Infrastructure** (`infrastructure/core/`, `features/*/domain`, `features/*/data`): Pure-Kotlin domain models, use cases, repository contracts, and KMP-safe sync/tenant/network contracts. `presentation/` must **never** import `.data.` implementations directly.
3. **UI Engineering** (`app/.../core/ui/`, `features/*/presentation`): Jetpack Compose UI, 14 design tokens, and presenters (`PlatformFormPresenter`) consuming Platform Core contracts.

## Mandatory Non-Negotiables

- **Zero Hardcoding / Magic Values**:
  - Build/SDK values (`COMPILE_SDK`, `MIN_SDK`, `TARGET_SDK`, `APPLICATION_ID`, `JVM_TARGET_STR`) live exclusively in `build-logic/src/main/kotlin/config/PlatformBuildConfig.kt` and `gradle/libs.versions.toml`.
  - Feature keys, route patterns, tab IDs, and capability IDs live in `*Constants` / `*Keys` / `*Routes` objects (e.g., `PlatformCoreConstants`, `AuthFieldKeys`, `AuthRoutes`, `HomeTabs`).
- **Import Hygiene**:
  - Use `AppIcons.*` (`core/ui/theme/AppIcons.kt`) instead of importing individual Material Icons in screens.
  - Use `com.example.myapp.platform.foundation.*` (`PlatformFoundationApi.kt`) for foundation contracts.
- **Tooling Separation**:
  - `build-logic/` and `dev-tools/` (`policy-engine`, `quality-gates`) are build/CI tools only and must never be added as app runtime dependencies.
- **Verification**:
  - Reference `docs/governance/` and run `make verify-all` (or `make impact` for targeted tests) when making changes.
