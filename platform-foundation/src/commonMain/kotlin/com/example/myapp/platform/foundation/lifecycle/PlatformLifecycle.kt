package com.example.myapp.platform.foundation.lifecycle

import com.example.myapp.platform.foundation.api.PlatformError
import com.example.myapp.platform.foundation.api.PlatformResult
import com.example.myapp.platform.foundation.api.PlatformVersion
import com.example.myapp.platform.foundation.contracts.PlatformCapability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class LifecycleState {
    UNINITIALIZED,
    INITIALIZED,
    ACTIVE,
    DISPOSED
}

/**
 * Deterministic lifecycle contract for all Platform Core engines and plugins.
 */
interface PlatformLifecycle {
    val lifecycleState: StateFlow<LifecycleState>
    suspend fun initialize(): PlatformResult<Unit>
    suspend fun activate(): PlatformResult<Unit>
    suspend fun dispose(): PlatformResult<Unit>
}

/**
 * Base lifecycle state machine helper to avoid duplicating transition guards across engines.
 */
abstract class BasePlatformLifecycle : PlatformLifecycle {
    private val mutex = Mutex()
    private val _lifecycleState = MutableStateFlow(LifecycleState.UNINITIALIZED)
    override val lifecycleState: StateFlow<LifecycleState> = _lifecycleState.asStateFlow()

    protected open suspend fun onInitialize() {}
    protected open suspend fun onActivate() {}
    protected open suspend fun onDispose() {}

    override suspend fun initialize(): PlatformResult<Unit> = mutex.withLock {
        if (_lifecycleState.value != LifecycleState.UNINITIALIZED) {
            return PlatformResult.Failure(
                PlatformError.LifecycleError(
                    code = "LIFECYCLE_INVALID_INIT",
                    message = "Cannot initialize from state ${_lifecycleState.value}"
                )
            )
        }
        onInitialize()
        _lifecycleState.value = LifecycleState.INITIALIZED
        PlatformResult.Success(Unit)
    }

    override suspend fun activate(): PlatformResult<Unit> = mutex.withLock {
        if (_lifecycleState.value != LifecycleState.INITIALIZED) {
            return PlatformResult.Failure(
                PlatformError.LifecycleError(
                    code = "LIFECYCLE_INVALID_ACTIVATE",
                    message = "Cannot activate from state ${_lifecycleState.value}"
                )
            )
        }
        onActivate()
        _lifecycleState.value = LifecycleState.ACTIVE
        PlatformResult.Success(Unit)
    }

    override suspend fun dispose(): PlatformResult<Unit> = mutex.withLock {
        if (_lifecycleState.value == LifecycleState.DISPOSED) {
            return PlatformResult.Success(Unit)
        }
        onDispose()
        _lifecycleState.value = LifecycleState.DISPOSED
        PlatformResult.Success(Unit)
    }
}

/**
 * Thread-safe Extension Registry, Compatibility Validator, and Capability Discovery service.
 */
class ExtensionRegistry(
    private val hostPlatformVersion: PlatformVersion = PlatformVersion.CURRENT
) {
    private val mutex = Mutex()
    private val capabilities = linkedMapOf<String, PlatformCapability>()

    suspend fun register(capability: PlatformCapability): PlatformResult<Unit> = mutex.withLock {
        if (!hostPlatformVersion.isCompatibleWith(capability.minimumPlatformVersion)) {
            return PlatformResult.Failure(
                PlatformError.CompatibilityError(
                    code = "INCOMPATIBLE_PLATFORM_VERSION",
                    message = "${capability.capabilityId} requires ${capability.minimumPlatformVersion}, host is $hostPlatformVersion",
                    requiredVersion = capability.minimumPlatformVersion
                )
            )
        }

        if (capabilities.containsKey(capability.capabilityId)) {
            return PlatformResult.Failure(
                PlatformError.LifecycleError(
                    code = "DUPLICATE_CAPABILITY",
                    message = "Capability '${capability.capabilityId}' is already registered"
                )
            )
        }

        val missingDeps = capability.dependsOnCapabilities.filterNot { capabilities.containsKey(it) }
        if (missingDeps.isNotEmpty()) {
            return PlatformResult.Failure(
                PlatformError.LifecycleError(
                    code = "MISSING_CAPABILITY_DEPENDENCIES",
                    message = "${capability.capabilityId} missing dependencies: ${missingDeps.joinToString(", ")}"
                )
            )
        }

        capabilities[capability.capabilityId] = capability
        PlatformResult.Success(Unit)
    }

    suspend fun <T : PlatformCapability> discover(capabilityId: String): T? = mutex.withLock {
        @Suppress("UNCHECKED_CAST")
        capabilities[capabilityId] as? T
    }

    suspend fun listCapabilities(): List<PlatformCapability> = mutex.withLock {
        capabilities.values.toList()
    }

    suspend fun clear() = mutex.withLock {
        capabilities.clear()
    }
}
