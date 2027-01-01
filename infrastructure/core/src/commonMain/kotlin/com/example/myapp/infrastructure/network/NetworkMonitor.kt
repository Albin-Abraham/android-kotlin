package com.example.myapp.infrastructure.network

import com.example.myapp.platform.foundation.api.PlatformVersion
import com.example.myapp.platform.foundation.contracts.EngineeringDomain
import com.example.myapp.platform.foundation.contracts.PlatformCapability
import kotlinx.coroutines.flow.Flow

enum class ConnectivityState {
    OFFLINE,
    LOCAL_NETWORK,
    INTERNET_AVAILABLE
}

enum class BackendHealth {
    UNKNOWN,
    AVAILABLE,
    UNAVAILABLE
}

object NetworkConstants {
    const val CAPABILITY_NETWORK_MONITOR = "infrastructure.network.monitor"
}

/**
 * Pure-Kotlin Network & Backend Health Monitor Contract.
 */
interface NetworkMonitor : PlatformCapability {
    override val capabilityId: String get() = NetworkConstants.CAPABILITY_NETWORK_MONITOR
    override val version: PlatformVersion get() = PlatformVersion.CURRENT
    override val ownerDomain: EngineeringDomain get() = EngineeringDomain.INFRASTRUCTURE

    val connectivityState: Flow<ConnectivityState>
    val backendHealth: Flow<BackendHealth>
    val isOnline: Flow<Boolean>
}
