---
name: governance-verification
description: >-
  Use this skill when verifying architecture boundaries, KMP tests, policy/quality gates,
  formatting, or change-impact test selection across the repository.
---

# Governance Verification Runbook

1. **Change Impact Analysis**:
   - Run `make impact` (executes `ci/scripts/change-impact.sh`) to determine which Gradle test tasks are affected by current changes.
2. **KMP & Governance Tests**:
   - Run `make test-kmp` for `:platform-foundation`, `:platform-core:*`, and `:infrastructure:core`.
   - Run `make test-governance` for `:dev-tools:policy-engine` and `:dev-tools:quality-gates`.
3. **Architecture & Lint**:
   - Run `make verify-architecture` to execute `ArchitectureBoundaryTest`.
   - Run `make lint` (`ktlintCheck detekt`) or `make format` (`ktlintFormat`).
4. **Full Verification**:
   - Run `make verify-all` before final PR/merge readiness.
