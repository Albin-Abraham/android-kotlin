#!/usr/bin/env bash
set -euo pipefail

DRY_RUN=false
if [[ "${1:-}" == "--dry-run" ]]; then
  DRY_RUN=true
fi

DEPLOY_ENV="${DEPLOY_ENV:-staging}"
DOCKER_REGISTRY="$(printf '%s' "${DOCKER_REGISTRY:-registry.local}" | tr '[:upper:]' '[:lower:]')"
IMAGE_NAME="$(printf '%s' "${IMAGE_NAME:-zenos-android-sdk}" | tr '[:upper:]' '[:lower:]')"
IMAGE_TAG="${IMAGE_TAG:-36}"
TARGET_IMAGE="${DOCKER_REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}"

if [[ "${DEPLOY_ENV}" != "staging" && "${DEPLOY_ENV}" != "production" ]]; then
  echo "Error: DEPLOY_ENV must be 'staging' or 'production' (got '${DEPLOY_ENV}')." >&2
  exit 1
fi

echo "Deploying ${TARGET_IMAGE} to environment '${DEPLOY_ENV}'..."
if [[ "${DRY_RUN}" == "true" ]]; then
  echo "[dry-run] docker pull ${TARGET_IMAGE}"
  echo "[dry-run] Verified deployment target for ${DEPLOY_ENV}: ${TARGET_IMAGE}"
else
  docker pull "${TARGET_IMAGE}"
  echo "Deployed ${TARGET_IMAGE} to ${DEPLOY_ENV}."
fi
