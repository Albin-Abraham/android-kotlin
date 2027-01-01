package com.example.myapp.infrastructure.security

import com.example.myapp.platform.foundation.api.PlatformVersion
import com.example.myapp.platform.foundation.contracts.EngineeringDomain
import com.example.myapp.platform.foundation.contracts.PlatformCapability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

object SecurityConstants {
    const val CAPABILITY_TENANT_MANAGER = "infrastructure.security.tenant_manager"
    private const val TOKEN_HEX_LENGTH = 16
}

data class TenantContext(
    val tenantId: String,
    val organizationName: String,
    val activeBranchId: String? = null,
    val permissions: Set<String> = emptySet(),
    val generationToken: String
)

sealed interface TenantSwitchResult {
    data class Success(val newContext: TenantContext) : TenantSwitchResult
    data class AccessDenied(val reason: String) : TenantSwitchResult
    data class TransitionError(val throwable: Throwable) : TenantSwitchResult
}

interface TenantContextManager : PlatformCapability {
    override val capabilityId: String get() = SecurityConstants.CAPABILITY_TENANT_MANAGER
    override val version: PlatformVersion get() = PlatformVersion.CURRENT
    override val ownerDomain: EngineeringDomain get() = EngineeringDomain.INFRASTRUCTURE

    val activeTenant: StateFlow<TenantContext?>
    suspend fun switchTenant(
        targetTenantId: String,
        targetOrganizationName: String,
        targetBranchId: String? = null,
        targetPermissions: Set<String> = emptySet()
    ): TenantSwitchResult

    fun isGenerationValid(generationToken: String): Boolean
}

class DefaultTenantContextManager(
    private val onCachePurgeRequested: () -> Unit = {},
    private val tokenGenerator: () -> String = {
        buildString {
            repeat(16) { append(Random.nextInt(16).toString(16)) }
        }
    }
) : TenantContextManager {
    private val mutex = Mutex()
    private val _activeTenant = MutableStateFlow<TenantContext?>(null)
    override val activeTenant: StateFlow<TenantContext?> = _activeTenant.asStateFlow()

    override suspend fun switchTenant(
        targetTenantId: String,
        targetOrganizationName: String,
        targetBranchId: String?,
        targetPermissions: Set<String>
    ): TenantSwitchResult = mutex.withLock {
        try {
            if (targetTenantId.isBlank()) {
                return TenantSwitchResult.AccessDenied("Invalid tenant identifier")
            }
            val newGenerationToken = tokenGenerator()
            onCachePurgeRequested()
            val newContext = TenantContext(
                tenantId = targetTenantId,
                organizationName = targetOrganizationName,
                activeBranchId = targetBranchId,
                permissions = targetPermissions,
                generationToken = newGenerationToken
            )
            _activeTenant.value = newContext
            TenantSwitchResult.Success(newContext)
        } catch (e: Exception) {
            TenantSwitchResult.TransitionError(e)
        }
    }

    override fun isGenerationValid(generationToken: String): Boolean =
        _activeTenant.value?.generationToken == generationToken
}
