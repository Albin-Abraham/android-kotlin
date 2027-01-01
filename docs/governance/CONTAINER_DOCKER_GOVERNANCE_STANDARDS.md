# Container & Docker Governance Standards

Docker is part of **Build & DevOps Infrastructure** (`docker/`), strictly separate from `platform-core` and KMP application runtime. Android APKs/AABs are produced by Gradle; iOS builds remain on macOS/Xcode runners.

1. **Dockerfile Standards**: Pin base images (`eclipse-temurin:17-jdk-jammy`), minimize layers, and clean package caches.
2. **Base Image Management**: Approved base images only; review SDK/JDK updates alongside `PlatformBuildConfig`.
3. **Container Versioning**: Tag images with both SDK version (`36`) and immutable Git short SHA (`<sha>`).
4. **Build Reproducibility**: Use `docker/build-environments/Dockerfile.android` for both local and CI Android/KMP builds.
5. **Docker Compose Standards**: Separate `docker/compose/development.yml` from ephemeral `docker/compose/integration-test.yml` with healthchecks.
6. **Development Environment Management**: Keep local `.env` / `local.properties` untracked via `.gitignore`.
7. **Integration Testing Environments**: Run supporting services (`postgres:16-alpine`, `redis:7`) ephemerally with non-production credentials.
8. **Container Security Scanning**: Scan images and filesystems with Trivy; block secrets with Gitleaks.
9. **Secrets & Configuration Management**: Never bake credentials into Dockerfiles or commit `.env` files.
10. **Container Registry Management**: Push/pull only via `docker/scripts/push-image.sh` and `docker/scripts/deploy-image.sh`.
11. **Image Signing & Provenance**: Record image tag, Git SHA, `COMPILE_SDK`, and timestamp in `artifacts/build-sdk/image-manifest.json`.
12. **Container Deployment Policies**: Guard `DEPLOY_ENV` (`staging` / `production`) and require passing quality gates before promotion.
13. **Image Lifecycle & Vulnerability Management**: Prune stale images and rebuild on base-image security advisories.
