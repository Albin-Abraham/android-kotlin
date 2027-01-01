package com.example.myapp.platform.foundation.testing

import com.example.myapp.platform.foundation.api.PlatformResult
import com.example.myapp.platform.foundation.api.PlatformVersion
import com.example.myapp.platform.foundation.contracts.EngineeringDomain
import com.example.myapp.platform.foundation.contracts.PlatformCapability
import com.example.myapp.platform.foundation.lifecycle.BasePlatformLifecycle
import com.example.myapp.platform.foundation.lifecycle.ExtensionRegistry
import com.example.myapp.platform.foundation.lifecycle.LifecycleState
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlatformFoundationTest {

    private class SampleEngine : BasePlatformLifecycle()

    private data class FakeCapability(
        override val capabilityId: String,
        override val version: PlatformVersion = PlatformVersion.CURRENT,
        override val ownerDomain: EngineeringDomain = EngineeringDomain.PLATFORM_CORE,
        override val minimumPlatformVersion: PlatformVersion = PlatformVersion.CURRENT,
        override val dependsOnCapabilities: Set<String> = emptySet()
    ) : PlatformCapability

    @Test
    fun lifecycle_follows_deterministic_state_transitions() = runTest {
        val engine = SampleEngine()
        assertEquals(LifecycleState.UNINITIALIZED, engine.lifecycleState.value)

        assertTrue(engine.initialize() is PlatformResult.Success)
        assertEquals(LifecycleState.INITIALIZED, engine.lifecycleState.value)

        assertTrue(engine.activate() is PlatformResult.Success)
        assertEquals(LifecycleState.ACTIVE, engine.lifecycleState.value)

        assertTrue(engine.dispose() is PlatformResult.Success)
        assertEquals(LifecycleState.DISPOSED, engine.lifecycleState.value)
    }

    @Test
    fun extensionRegistry_validates_compatibility_and_dependencies() = runTest {
        val registry = ExtensionRegistry(hostPlatformVersion = PlatformVersion(1, 0, 0))

        val incompatible = FakeCapability(
            capabilityId = "future.plugin",
            minimumPlatformVersion = PlatformVersion(2, 0, 0)
        )
        assertTrue(registry.register(incompatible) is PlatformResult.Failure)

        val dependent = FakeCapability(
            capabilityId = "ext.analytics",
            dependsOnCapabilities = setOf("core.events")
        )
        assertTrue(registry.register(dependent) is PlatformResult.Failure)

        val base = FakeCapability(capabilityId = "core.events")
        assertTrue(registry.register(base) is PlatformResult.Success)
        assertTrue(registry.register(dependent) is PlatformResult.Success)
    }
}
