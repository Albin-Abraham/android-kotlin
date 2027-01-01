package com.example.myapp.infrastructure.sync

import com.example.myapp.platform.foundation.api.PlatformVersion
import com.example.myapp.platform.foundation.contracts.EngineeringDomain
import com.example.myapp.platform.foundation.contracts.PlatformCapability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

object SyncConstants {
    const val CAPABILITY_SYNC_COORDINATOR = "infrastructure.sync.coordinator"
    const val DEFAULT_MAX_RETRIES = 3
    const val STRICT_MAX_RETRIES = 5

    const val OP_USER_PREFERENCE_UPDATE = "user.preference.update"
    const val OP_ATTENDANCE_CAPTURE = "hrmis.attendance.capture"
    const val OP_LEAVE_DRAFT_SAVE = "hrmis.leave.draft.save"
    const val OP_AUDIT_LOG_EVENT = "audit.log.event"
}

enum class SyncOperationState {
    PENDING,
    PROCESSING,
    SYNCED,
    RETRY_PENDING,
    CONFLICT,
    FAILED,
    CANCELLED
}

data class PendingOperation(
    val operationId: String,
    val operationType: String,
    val tenantId: String,
    val idempotencyKey: String,
    val payloadJson: String,
    val createdAtEpochMillis: Long,
    val state: SyncOperationState = SyncOperationState.PENDING,
    val retryCount: Int = 0,
    val lastError: String? = null
)

interface OperationEligibilityPolicy {
    fun isEligibleForOfflineQueue(operationType: String): Boolean
    fun requiresStrictOrdering(operationType: String): Boolean
    fun maxRetries(operationType: String): Int
}

object DefaultOperationEligibilityPolicy : OperationEligibilityPolicy {
    private val queueableOperations = setOf(
        SyncConstants.OP_USER_PREFERENCE_UPDATE,
        SyncConstants.OP_ATTENDANCE_CAPTURE,
        SyncConstants.OP_LEAVE_DRAFT_SAVE,
        SyncConstants.OP_AUDIT_LOG_EVENT
    )

    private val strictlyOrderedOperations = setOf(
        SyncConstants.OP_ATTENDANCE_CAPTURE
    )

    override fun isEligibleForOfflineQueue(operationType: String): Boolean =
        operationType in queueableOperations

    override fun requiresStrictOrdering(operationType: String): Boolean =
        operationType in strictlyOrderedOperations

    override fun maxRetries(operationType: String): Int = when (operationType) {
        SyncConstants.OP_ATTENDANCE_CAPTURE -> SyncConstants.STRICT_MAX_RETRIES
        else -> SyncConstants.DEFAULT_MAX_RETRIES
    }
}

sealed interface EnqueueResult {
    data class Enqueued(val operation: PendingOperation) : EnqueueResult
    data class Rejected(val reason: String) : EnqueueResult
    data class DuplicateIgnored(val existingOperationId: String) : EnqueueResult
}

/**
 * Pure-Kotlin KMP Offline Synchronization Coordinator.
 * Uses coroutine Mutex + standard MutableMap for thread-safe multiplatform execution.
 */
class SyncCoordinator(
    private val policy: OperationEligibilityPolicy = DefaultOperationEligibilityPolicy
) : PlatformCapability {
    override val capabilityId: String = SyncConstants.CAPABILITY_SYNC_COORDINATOR
    override val version: PlatformVersion = PlatformVersion.CURRENT
    override val ownerDomain: EngineeringDomain = EngineeringDomain.INFRASTRUCTURE

    private val mutex = Mutex()
    private val queue = linkedMapOf<String, PendingOperation>()
    private val idempotencyIndex = mutableMapOf<String, String>()

    private val _pendingCount = MutableStateFlow(0)
    val pendingCount: StateFlow<Int> = _pendingCount.asStateFlow()

    suspend fun enqueue(operation: PendingOperation): EnqueueResult = mutex.withLock {
        if (!policy.isEligibleForOfflineQueue(operation.operationType)) {
            return EnqueueResult.Rejected(
                "Operation type '${operation.operationType}' requires immediate server confirmation."
            )
        }
        val existingOpId = idempotencyIndex[operation.idempotencyKey]
        if (existingOpId != null) {
            return EnqueueResult.DuplicateIgnored(existingOpId)
        }
        queue[operation.operationId] = operation
        idempotencyIndex[operation.idempotencyKey] = operation.operationId
        updatePendingCount()
        EnqueueResult.Enqueued(operation)
    }

    suspend fun processNextBatch(
        executeRemote: suspend (PendingOperation) -> Result<Unit>
    ): Int = mutex.withLock {
        var processedCount = 0
        val pendingOps = queue.values.filter {
            it.state == SyncOperationState.PENDING || it.state == SyncOperationState.RETRY_PENDING
        }

        for (op in pendingOps) {
            queue[op.operationId] = op.copy(state = SyncOperationState.PROCESSING)
            val result = executeRemote(op)
            if (result.isSuccess) {
                queue[op.operationId] = op.copy(state = SyncOperationState.SYNCED)
                processedCount++
            } else {
                val newRetryCount = op.retryCount + 1
                val maxAllowed = policy.maxRetries(op.operationType)
                val nextState = if (newRetryCount >= maxAllowed) {
                    SyncOperationState.FAILED
                } else {
                    SyncOperationState.RETRY_PENDING
                }
                queue[op.operationId] = op.copy(
                    state = nextState,
                    retryCount = newRetryCount,
                    lastError = result.exceptionOrNull()?.message
                )
            }
        }

        updatePendingCount()
        processedCount
    }

    suspend fun getOperation(operationId: String): PendingOperation? = mutex.withLock {
        queue[operationId]
    }

    suspend fun clear() = mutex.withLock {
        queue.clear()
        idempotencyIndex.clear()
        _pendingCount.value = 0
    }

    private fun updatePendingCount() {
        _pendingCount.value = queue.values.count {
            it.state == SyncOperationState.PENDING || it.state == SyncOperationState.RETRY_PENDING
        }
    }
}
