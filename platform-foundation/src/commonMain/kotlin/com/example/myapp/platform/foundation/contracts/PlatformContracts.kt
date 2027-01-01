package com.example.myapp.platform.foundation.contracts

import com.example.myapp.platform.foundation.api.PlatformVersion

/**
 * Governance domain owning a capability or engine.
 */
enum class EngineeringDomain {
    PLATFORM_CORE,
    BUSINESS_CORE,
    UI_PLATFORM,
    INFRASTRUCTURE,
    EXTENSION
}

/**
 * Base contract for any discoverable platform capability, engine, or provider.
 */
interface PlatformCapability {
    val capabilityId: String
    val version: PlatformVersion
    val ownerDomain: EngineeringDomain
    val minimumPlatformVersion: PlatformVersion get() = PlatformVersion.CURRENT
    val dependsOnCapabilities: Set<String> get() = emptySet()
}

/**
 * Interchangeable provider contract (e.g., NetworkMonitor, AuthTokenStore, FeatureFlagProvider).
 */
interface CapabilityProvider<out T> : PlatformCapability {
    fun provide(): T
}

/**
 * Self-contained optional capability plugin registered at platform bootstrap.
 */
interface Plugin : PlatformCapability {
    suspend fun onRegister() {}
    suspend fun onActivate() {}
    suspend fun onDispose() {}
}

/**
 * Controlled extension hook for augmenting an existing engine's pipeline.
 */
interface EngineExtension<in C> : PlatformCapability {
    val priority: Int get() = 0
    suspend fun apply(context: C)
}
