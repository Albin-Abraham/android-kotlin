# CI/CD, Release & DevOps Governance Standards

1. **Automated PR Validation**: `.github/workflows/pr-validation.yml` runs KMP `jvmTest`, `dev-tools` policy/gate tests, `testDebugUnitTest`, and `assembleDebug`.
2. **Governance Maturity Levels**: `L1_DOCUMENTED` → `L2_AUTOMATED` → `L3_MANDATORY_GATES` → `L4_CONTINUOUS_COMPLIANCE` via `dev-tools/policy-engine`.
3. **Device Compatibility Matrix**: PR runs emulator UI smoke checks; nightly/release validates min-SDK, intermediate-SDK, latest-SDK, ARM64 physical device, and iOS simulator.
4. **Artifact & Release Traceability**: Production releases record app version, git commit SHA, build number, dependency lock/SBOM, quality gate results, and signing metadata.
