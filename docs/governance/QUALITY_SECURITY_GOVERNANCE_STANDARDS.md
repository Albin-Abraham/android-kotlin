# Quality & Security Governance Standards

1. **Static Analysis & Formatting**: Detekt (`build-logic/quality-rules/detekt.yml` with `MagicNumber` enabled) and ktlint.
2. **Architecture Validation**: `ArchitectureBoundaryTest` enforces inward dependencies, zero Android imports in `platform-foundation`/`platform-core`/`domain`, and zero `.data.` imports in `presentation/`.
3. **Testing**: `commonTest`/`jvmTest` for all Platform Core engines, JUnit for Business Core, and Compose UI tests for presentation.
4. **Quality Gate Engine**: `dev-tools/quality-gates` aggregates results (`PASSED`, `FAILED`, `WARNING`, `SKIPPED`) without duplicating scanner logic.
