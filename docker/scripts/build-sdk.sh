#!/usr/bin/env bash
set -euo pipefail

IMAGE_NAME="${IMAGE_NAME:-zenos-android-sdk}"
COMPILE_SDK="${COMPILE_SDK:-36}"
GIT_SHA="$(git rev-parse --short HEAD 2>/dev/null || echo 'local')"
GRADLE_CACHE_VOL="${GRADLE_CACHE_VOL:-zenos-gradle-cache}"
ARTIFACTS_DIR="${ARTIFACTS_DIR:-artifacts/build-sdk}"

LABEL_ARGS=()
if [[ -n "${GITHUB_REPOSITORY:-}" ]]; then
  LABEL_ARGS+=(--label "org.opencontainers.image.source=${GITHUB_SERVER_URL:-https://github.com}/${GITHUB_REPOSITORY}")
fi

echo "Building ${IMAGE_NAME}:${COMPILE_SDK} (sha=${GIT_SHA})..."
docker build \
  --build-arg "COMPILE_SDK=${COMPILE_SDK}" \
  "${LABEL_ARGS[@]}" \
  -t "${IMAGE_NAME}:${COMPILE_SDK}" \
  -t "${IMAGE_NAME}:${GIT_SHA}" \
  -f docker/build-environments/Dockerfile.android .

echo "Running KMP, governance, unit tests, and assembleDebug inside ${IMAGE_NAME}:${COMPILE_SDK}..."
docker run --rm --network=host \
  -v "$(pwd):/workspace" \
  -v "${GRADLE_CACHE_VOL}:/root/.gradle" \
  -w /workspace \
  "${IMAGE_NAME}:${COMPILE_SDK}" \
  ./gradlew :platform-foundation:jvmTest \
            :platform-core:runtime:jvmTest \
            :platform-core:routing:jvmTest \
            :platform-core:navigation:jvmTest \
            :platform-core:viewport:jvmTest \
            :platform-core:form:jvmTest \
            :infrastructure:core:jvmTest \
            :dev-tools:policy-engine:test \
            :dev-tools:quality-gates:test \
            testDebugUnitTest assembleDebug

mkdir -p "${ARTIFACTS_DIR}/test-reports"
cp -f app/build/outputs/apk/debug/app-debug.apk "${ARTIFACTS_DIR}/app-debug.apk"
cp -rf app/build/reports/tests/testDebugUnitTest "${ARTIFACTS_DIR}/test-reports/" 2>/dev/null || true

cat > "${ARTIFACTS_DIR}/image-manifest.json" <<EOF
{
  "image": "${IMAGE_NAME}:${COMPILE_SDK}",
  "gitSha": "${GIT_SHA}",
  "compileSdk": ${COMPILE_SDK},
  "builtAtUtc": "$(date -u +%Y-%m-%dT%H:%M:%SZ)"
}
EOF

echo "Exported build-sdk artifacts to ${ARTIFACTS_DIR}/"
