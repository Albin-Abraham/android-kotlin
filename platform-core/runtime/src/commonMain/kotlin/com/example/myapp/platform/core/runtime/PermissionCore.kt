package com.example.myapp.platform.core.runtime

import com.example.myapp.platform.foundation.api.PlatformVersion
import com.example.myapp.platform.foundation.contracts.EngineeringDomain
import com.example.myapp.platform.foundation.contracts.PlatformCapability

sealed interface SubjectAuthState {
    data object Unauthenticated : SubjectAuthState
    data class Authenticated(
        val userId: String,
        val roles: Set<String> = emptySet(),
        val globalPermissions: Set<String> = emptySet()
    ) : SubjectAuthState
}

/**
 * Pure-Kotlin Permission Core contract for evaluating access control across routing and features.
 */
interface PermissionEvaluator : PlatformCapability {
    fun hasPermissions(
        requiredPermissions: Set<String>,
        authState: SubjectAuthState,
        tenantPermissions: Set<String> = emptySet()
    ): Boolean

    fun missingPermissions(
        requiredPermissions: Set<String>,
        authState: SubjectAuthState,
        tenantPermissions: Set<String> = emptySet()
    ): Set<String>
}

class DefaultPermissionEvaluator : PermissionEvaluator {
    override val capabilityId: String = PlatformCoreConstants.CAPABILITY_PERMISSION
    override val version: PlatformVersion = PlatformVersion.CURRENT
    override val ownerDomain: EngineeringDomain = EngineeringDomain.PLATFORM_CORE

    override fun hasPermissions(
        requiredPermissions: Set<String>,
        authState: SubjectAuthState,
        tenantPermissions: Set<String>
    ): Boolean = missingPermissions(requiredPermissions, authState, tenantPermissions).isEmpty()

    override fun missingPermissions(
        requiredPermissions: Set<String>,
        authState: SubjectAuthState,
        tenantPermissions: Set<String>
    ): Set<String> {
        if (requiredPermissions.isEmpty()) return emptySet()
        val available = when (authState) {
            is SubjectAuthState.Authenticated -> authState.globalPermissions + tenantPermissions
            is SubjectAuthState.Unauthenticated -> emptySet()
        }
        return requiredPermissions - available
    }
}
