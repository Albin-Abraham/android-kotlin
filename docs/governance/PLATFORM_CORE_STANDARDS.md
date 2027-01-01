# Platform Core Engineering Standards

## 1. Engineering Governance Domains
- **Platform Core Engineering**: Foundational application engines (`runtime`, `navigation`, `routing`, `viewport`, `form`, `permission`, `state`, `event`).
- **Business Core Engineering**: Pure-Kotlin domain models, business rules, use cases, repository contracts.
- **UI Engineering**: 14-pillar design system, primitives, components, and presenters consuming Platform Core contracts.

## 2. Four Mandatory Governance Standards
1. **Contract-Driven Architecture**: Every engine exposes stable contracts in `platform-foundation` (`PlatformCapability`, `CapabilityProvider`, `Plugin`, `EngineExtension`).
2. **Extension Lifecycle Management**: Deterministic lifecycle (`UNINITIALIZED -> INITIALIZED -> ACTIVE -> DISPOSED`) coordinated by `ExtensionRegistry`.
3. **Integration Governance**: External SDKs and platform OS APIs live in `platform-integrations` / `platform-adapters` and never leak into `platform-core` or `business-core`.
4. **API Compatibility Management**: Semantic versioning (`PlatformVersion`) validated by `ExtensionRegistry` before capability activation.

## 3. Engine Maturity Levels
- **L1 (Experimental)**: Internal API, experimentation, architectural validation.
- **L2 (Stable)**: Documented contracts, automated `commonTest` conformance suites.
- **L3 (Production)**: Compatibility policy, observability, performance guarantees.
- **L4 (Platform Standard)**: Cross-module reuse, documented extension points, governance ownership.
