package com.example.myapp.platform.core.navigation

import com.example.myapp.platform.core.runtime.PlatformCoreConstants
import com.example.myapp.platform.foundation.api.PlatformVersion
import com.example.myapp.platform.foundation.contracts.EngineeringDomain
import com.example.myapp.platform.foundation.contracts.PlatformCapability
import com.example.myapp.platform.foundation.lifecycle.BasePlatformLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class NavigationEntry(
    val routePattern: String,
    val arguments: Map<String, String> = emptyMap()
)

data class NavigationState(
    val backStack: List<NavigationEntry> = emptyList()
) {
    val current: NavigationEntry? get() = backStack.lastOrNull()
    val canGoBack: Boolean get() = backStack.size > 1
}

sealed interface NavigationCommand {
    data class Push(val entry: NavigationEntry) : NavigationCommand
    data class Replace(val entry: NavigationEntry) : NavigationCommand
    data class Reset(val entry: NavigationEntry) : NavigationCommand
    data object Pop : NavigationCommand
}

/**
 * Pure-Kotlin Navigation Core engine managing stack state and back navigation.
 */
class NavigationController(
    initialEntry: NavigationEntry? = null
) : BasePlatformLifecycle(), PlatformCapability {
    override val capabilityId: String = PlatformCoreConstants.CAPABILITY_NAVIGATION
    override val version: PlatformVersion = PlatformVersion.CURRENT
    override val ownerDomain: EngineeringDomain = EngineeringDomain.PLATFORM_CORE

    private val mutex = Mutex()
    private val _state = MutableStateFlow(
        NavigationState(backStack = listOfNotNull(initialEntry))
    )
    val state: StateFlow<NavigationState> = _state.asStateFlow()

    suspend fun dispatch(command: NavigationCommand) = mutex.withLock {
        val currentStack = _state.value.backStack
        val nextStack = when (command) {
            is NavigationCommand.Push -> currentStack + command.entry
            is NavigationCommand.Replace -> currentStack.dropLast(1) + command.entry
            is NavigationCommand.Reset -> listOf(command.entry)
            is NavigationCommand.Pop -> if (currentStack.size > 1) currentStack.dropLast(1) else currentStack
        }
        _state.value = NavigationState(backStack = nextStack)
    }
}
