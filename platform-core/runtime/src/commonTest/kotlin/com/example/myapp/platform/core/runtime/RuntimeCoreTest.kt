package com.example.myapp.platform.core.runtime

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RuntimeCoreTest {

    private data class TestEvent(override val eventType: String) : PlatformEvent

    @Test
    fun permissionEvaluator_checks_global_and_tenant_permissions() {
        val evaluator = DefaultPermissionEvaluator()
        val auth = SubjectAuthState.Authenticated(
            userId = "u1",
            globalPermissions = setOf("profile.read")
        )

        assertTrue(
            evaluator.hasPermissions(
                requiredPermissions = setOf("profile.read", "billing.write"),
                authState = auth,
                tenantPermissions = setOf("billing.write")
            )
        )
        assertFalse(
            evaluator.hasPermissions(
                requiredPermissions = setOf("admin.delete"),
                authState = auth
            )
        )
    }

    @Test
    fun eventBus_dispatches_typed_events() = runTest {
        val bus = PlatformEventBus()
        var received: PlatformEvent? = null
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            received = bus.events.first()
        }
        bus.publish(TestEvent("auth.login.succeeded"))
        job.join()
        assertEquals("auth.login.succeeded", received?.eventType)
    }
}
