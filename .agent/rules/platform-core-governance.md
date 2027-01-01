---
description: Rules for Platform Foundation contracts and Platform Core KMP engines.
---

# Platform Core & Foundation Governance

1. **Engine Architecture**: Every engine in `platform-core/*` must separate **Public API / Contracts** → **Engine / Runtime** → **Adapters / Integrations** → **Consumers**.
2. **Contract-Driven**: Engines and capabilities must implement `PlatformCapability` (and `BasePlatformLifecycle` where stateful), declare semantic `PlatformVersion`, and register via `ExtensionRegistry` / `PlatformContainer`.
3. **KMP Purity**: All `platform-foundation` and `platform-core/*` `commonMain` code must be 100% pure Kotlin + `kotlinx.coroutines`. Never import `android.*`, `androidx.*`, or `java.util.*` (`ConcurrentHashMap`, `UUID`, `System.currentTimeMillis`).
4. **Tests**: Every engine must ship `commonTest` unit tests covering lifecycle transitions, validation/guard logic, and edge cases.
