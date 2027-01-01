package com.example.myapp.platform.core.viewport

import com.example.myapp.platform.core.runtime.PlatformCoreConstants
import com.example.myapp.platform.foundation.api.PlatformVersion
import com.example.myapp.platform.foundation.contracts.EngineeringDomain
import com.example.myapp.platform.foundation.contracts.PlatformCapability
import com.example.myapp.platform.foundation.lifecycle.BasePlatformLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ViewportState(
    val isDrawerOpen: Boolean = false,
    val activeModalId: String? = null,
    val activeOverlayId: String? = null
)

/**
 * Pure-Kotlin Viewport Core controller for coordinating drawers, modals, and overlays
 * without coupling to specific screen UI implementations.
 */
class ViewportController : BasePlatformLifecycle(), PlatformCapability {
    override val capabilityId: String = PlatformCoreConstants.CAPABILITY_VIEWPORT
    override val version: PlatformVersion = PlatformVersion.CURRENT
    override val ownerDomain: EngineeringDomain = EngineeringDomain.PLATFORM_CORE

    private val _state = MutableStateFlow(ViewportState())
    val state: StateFlow<ViewportState> = _state.asStateFlow()

    fun setDrawerOpen(open: Boolean) {
        _state.value = _state.value.copy(isDrawerOpen = open)
    }

    fun showModal(modalId: String) {
        _state.value = _state.value.copy(activeModalId = modalId)
    }

    fun dismissModal() {
        _state.value = _state.value.copy(activeModalId = null)
    }

    fun showOverlay(overlayId: String) {
        _state.value = _state.value.copy(activeOverlayId = overlayId)
    }

    fun dismissOverlay() {
        _state.value = _state.value.copy(activeOverlayId = null)
    }
}
