.DEFAULT_GOAL := help

.PHONY: help
help: ## Display all available build and developer automation targets
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*?## "}; {printf "\033[36m%-24s\033[0m %s\n", $$1, $$2}'

.PHONY: check-device
check-device:
	@adb get-state > /dev/null 2>&1 || (echo "\033[33m⚠️  No connected Android device or emulator detected. Connect via USB or start an AVD.\033[0m" && exit 1)

.PHONY: build
build: ## Assemble debug APK
	./gradlew assembleDebug

.PHONY: test
test: ## Run Android debug unit tests suite
	./gradlew testDebugUnitTest

.PHONY: test-kmp
test-kmp: ## Run KMP commonTest/jvmTest suites for Platform Foundation, Platform Core, and Infrastructure
	./gradlew :platform-foundation:jvmTest \
		:platform-core:runtime:jvmTest \
		:platform-core:routing:jvmTest \
		:platform-core:navigation:jvmTest \
		:platform-core:viewport:jvmTest \
		:platform-core:form:jvmTest \
		:infrastructure:core:jvmTest

.PHONY: test-governance
test-governance: ## Run Policy Engine and Quality Gate Engine unit tests
	./gradlew :dev-tools:policy-engine:test :dev-tools:quality-gates:test

.PHONY: lint
lint: ## Run Kotlin static analysis and formatting checks
	./gradlew ktlintCheck detekt

.PHONY: format
format: ## Auto-format Kotlin source files with ktlint
	./gradlew ktlintFormat

.PHONY: impact
impact: ## Run Change Impact Analysis to list Gradle test tasks for current changes
	@bash ci/scripts/change-impact.sh

.PHONY: verify-architecture
verify-architecture: ## Run Clean Architecture and boundary enforcement tests
	./gradlew testDebugUnitTest --tests com.example.myapp.testing.architecture.ArchitectureBoundaryTest

.PHONY: verify-all
verify-all: test-kmp test-governance verify-architecture test build ## Run KMP, governance, architecture, unit test suites, and debug build

.PHONY: test-all
test-all: test ## Run unit tests and static verification checks
	./gradlew check

.PHONY: install
install: check-device build ## Build and install debug APK onto connected device / emulator
	adb install -r app/build/outputs/apk/debug/app-debug.apk

.PHONY: run
run: install ## Install and launch the application on connected device
	adb shell am start -n com.example.myapp/.MainActivity

.PHONY: clean
clean: ## Clean build caches and temporary build artifacts
	./gradlew clean

.PHONY: logs
logs: check-device ## Stream logcat filtered for the ZenOS application
	adb logcat -v time | grep -E "com.example.myapp"

.PHONY: restart
restart: check-device ## Force-stop and restart the application on device
	adb shell am force-stop com.example.myapp
	adb shell am start -n com.example.myapp/.MainActivity

DOCKER_IMAGE := zenos-android-sdk:36
GRADLE_CACHE_VOL := zenos-gradle-cache

.PHONY: docker-image
docker-image: ## Build the Android SDK + JDK 17 Docker image
	docker build -t $(DOCKER_IMAGE) -f docker/build-environments/Dockerfile.android .

.PHONY: docker-build-sdk
docker-build-sdk: ## Build Android SDK image, run verification, and export artifacts/build-sdk/
	@bash docker/scripts/build-sdk.sh

.PHONY: docker-push-image
docker-push-image: ## Tag and push the Android SDK Docker image to DOCKER_REGISTRY
	@bash docker/scripts/push-image.sh

.PHONY: docker-deploy-image
docker-deploy-image: ## Pull and deploy the Android SDK Docker image for DEPLOY_ENV
	@bash docker/scripts/deploy-image.sh

.PHONY: docker-test-up
docker-test-up: ## Start ephemeral Docker Compose integration test services
	docker compose -f docker/compose/integration-test.yml up -d

.PHONY: docker-test-down
docker-test-down: ## Tear down ephemeral Docker Compose integration test services
	docker compose -f docker/compose/integration-test.yml down -v

.PHONY: docker-verify
docker-verify: docker-image ## Run lint and verify-all inside the Android SDK Docker container
	docker run --rm --network=host \
		-v "$(CURDIR):/workspace" \
		-v "$(GRADLE_CACHE_VOL):/root/.gradle" \
		-w /workspace \
		$(DOCKER_IMAGE) \
		bash -c "make lint && make verify-all"

.PHONY: docker-shell
docker-shell: docker-image ## Open an interactive shell inside the Android SDK Docker container
	docker run --rm -it --network=host \
		-v "$(CURDIR):/workspace" \
		-v "$(GRADLE_CACHE_VOL):/root/.gradle" \
		-w /workspace \
		$(DOCKER_IMAGE) bash
