#!/usr/bin/env bash
set -euo pipefail

DRY_RUN=false
if [[ "${1:-}" == "--dry-run" ]]; then
  DRY_RUN=true
fi

DOCKER_REGISTRY="$(printf '%s' "${DOCKER_REGISTRY:-registry.local}" | tr '[:upper:]' '[:lower:]')"
IMAGE_NAME="$(printf '%s' "${IMAGE_NAME:-zenos-android-sdk}" | tr '[:upper:]' '[:lower:]')"
IMAGE_TAG="${IMAGE_TAG:-36}"
SOURCE_IMAGE="${IMAGE_NAME}:${IMAGE_TAG}"
TARGET_IMAGE="${DOCKER_REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}"

if ! docker image inspect "${SOURCE_IMAGE}" >/dev/null 2>&1; then
  echo "Error: Local image '${SOURCE_IMAGE}' not found. Run 'make docker-build-sdk' first." >&2
  exit 1
fi

echo "Tagging ${SOURCE_IMAGE} -> ${TARGET_IMAGE}"
if [[ "${DRY_RUN}" == "true" ]]; then
  echo "[dry-run] docker tag ${SOURCE_IMAGE} ${TARGET_IMAGE}"
  echo "[dry-run] docker push ${TARGET_IMAGE}"
else
  docker tag "${SOURCE_IMAGE}" "${TARGET_IMAGE}"
  docker push "${TARGET_IMAGE}"
fi
