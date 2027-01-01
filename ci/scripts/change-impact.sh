#!/usr/bin/env bash
set -euo pipefail

# Change Impact Analysis: maps changed repository paths to affected Gradle test tasks.
BASE_REF="${1:-origin/main}"
CHANGED_FILES=$(git diff --name-only "$BASE_REF"...HEAD 2>/dev/null || git diff --name-only HEAD)

if [[ -z "$CHANGED_FILES" ]]; then
  echo "No changed files detected; running baseline tests."
  echo "./gradlew testDebugUnitTest"
  exit 0
fi

TASKS=()

if echo "$CHANGED_FILES" | grep -qE "^(platform-foundation|build-logic|gradle)/"; then
  TASKS+=(
    ":platform-foundation:jvmTest"
    ":platform-core:runtime:jvmTest"
    ":platform-core:routing:jvmTest"
    ":platform-core:navigation:jvmTest"
    ":platform-core:viewport:jvmTest"
    ":platform-core:form:jvmTest"
    ":infrastructure:core:jvmTest"
    "testDebugUnitTest"
  )
else
  echo "$CHANGED_FILES" | grep -q "^platform-core/runtime/" && TASKS+=(":platform-core:runtime:jvmTest" ":platform-core:routing:jvmTest" ":platform-core:navigation:jvmTest" ":platform-core:viewport:jvmTest" ":platform-core:form:jvmTest")
  echo "$CHANGED_FILES" | grep -q "^platform-core/routing/" && TASKS+=(":platform-core:routing:jvmTest")
  echo "$CHANGED_FILES" | grep -q "^platform-core/navigation/" && TASKS+=(":platform-core:navigation:jvmTest")
  echo "$CHANGED_FILES" | grep -q "^platform-core/viewport/" && TASKS+=(":platform-core:viewport:jvmTest")
  echo "$CHANGED_FILES" | grep -q "^platform-core/form/" && TASKS+=(":platform-core:form:jvmTest")
  echo "$CHANGED_FILES" | grep -q "^infrastructure/" && TASKS+=(":infrastructure:core:jvmTest" "testDebugUnitTest")
  echo "$CHANGED_FILES" | grep -q "^dev-tools/" && TASKS+=(":dev-tools:policy-engine:test" ":dev-tools:quality-gates:test")
  echo "$CHANGED_FILES" | grep -q "^app/" && TASKS+=("testDebugUnitTest")
fi

if [[ ${#TASKS[@]} -eq 0 ]]; then
  echo "Docs/CI-only change; no Gradle test tasks required."
  exit 0
fi

UNIQUE_TASKS=$(printf "%s\n" "${TASKS[@]}" | awk '!seen[$0]++' | tr '\n' ' ')
echo "./gradlew $UNIQUE_TASKS"
