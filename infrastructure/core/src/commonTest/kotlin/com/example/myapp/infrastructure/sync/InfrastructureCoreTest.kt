package com.example.myapp.infrastructure.sync

import com.example.myapp.infrastructure.security.DefaultTenantContextManager
import com.example.myapp.infrastructure.security.TenantSwitchResult
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class InfrastructureCoreTest {

    @Test
    fun syncCoordinator_enforces_eligibility_and_idempotency() = runTest {
        val coordinator = SyncCoordinator()

        val rejected = coordinator.enqueue(
            PendingOperation(
                operationId = "op_1",
                operationType = "payroll.finalize",
                tenantId = "t1",
                idempotencyKey = "idem_1",
                payloadJson = "{}",
                createdAtEpochMillis = 1000L
            )
        )
        assertTrue(rejected is EnqueueResult.Rejected)

        val op = PendingOperation(
            operationId = "op_2",
            operationType = SyncConstants.OP_AUDIT_LOG_EVENT,
            tenantId = "t1",
            idempotencyKey = "idem_2",
            payloadJson = "{}",
            createdAtEpochMillis = 1000L
        )
        assertTrue(coordinator.enqueue(op) is EnqueueResult.Enqueued)
        assertTrue(coordinator.enqueue(op.copy(operationId = "op_3")) is EnqueueResult.DuplicateIgnored)
        assertEquals(1, coordinator.pendingCount.value)

        val processed = coordinator.processNextBatch { Result.success(Unit) }
        assertEquals(1, processed)
        assertEquals(0, coordinator.pendingCount.value)
    }

    @Test
    fun tenantContextManager_invalidates_previous_generation_token() = runTest {
        var purged = false
        val manager = DefaultTenantContextManager(onCachePurgeRequested = { purged = true })

        val resA = manager.switchTenant("tenant_a", "Alpha") as TenantSwitchResult.Success
        assertTrue(manager.isGenerationValid(resA.newContext.generationToken))

        val resB = manager.switchTenant("tenant_b", "Beta") as TenantSwitchResult.Success
        assertTrue(purged)
        assertFalse(manager.isGenerationValid(resA.newContext.generationToken))
        assertTrue(manager.isGenerationValid(resB.newContext.generationToken))
    }
}
