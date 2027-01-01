package com.example.myapp.platform.core.runtime

import com.example.myapp.platform.foundation.api.PlatformVersion
import com.example.myapp.platform.foundation.contracts.EngineeringDomain
import com.example.myapp.platform.foundation.contracts.PlatformCapability
import com.example.myapp.platform.foundation.lifecycle.BasePlatformLifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Marker interface for typed platform events dispatched across engines and extensions.
 */
interface PlatformEvent {
    val eventType: String
}

/**
 * Pure-Kotlin Event Core engine for decoupled pub/sub communication.
 */
class PlatformEventBus : BasePlatformLifecycle(), PlatformCapability {
    override val capabilityId: String = PlatformCoreConstants.CAPABILITY_EVENT_BUS
    override val version: PlatformVersion = PlatformVersion.CURRENT
    override val ownerDomain: EngineeringDomain = EngineeringDomain.PLATFORM_CORE

    private val _events = MutableSharedFlow<PlatformEvent>(extraBufferCapacity = 64)
    val events: Flow<PlatformEvent> = _events.asSharedFlow()

    suspend fun publish(event: PlatformEvent) {
        _events.emit(event)
    }
}
