package com.example.myapp.platform.core.routing

import com.example.myapp.platform.core.runtime.PlatformCoreConstants
import com.example.myapp.platform.core.runtime.PermissionEvaluator
import com.example.myapp.platform.core.runtime.DefaultPermissionEvaluator
import com.example.myapp.platform.core.runtime.SubjectAuthState
import com.example.myapp.platform.foundation.api.PlatformVersion
import com.example.myapp.platform.foundation.contracts.EngineeringDomain
import com.example.myapp.platform.foundation.contracts.PlatformCapability
import com.example.myapp.platform.foundation.lifecycle.BasePlatformLifecycle

enum class RoutePresentationMode {
    STANDARD,
    MODAL_BOTTOM_SHEET,
    FULL_SCREEN_DIALOG,
    SPLIT_PANE_DETAIL
}

/**
 * Pure-Kotlin Routing Core destination metadata contract.
 */
interface RouteDefinition {
    val routePattern: String
    val requiresAuthentication: Boolean get() = true
    val requiredPermissions: Set<String> get() = emptySet()
    val requiredFeatureFlag: String? get() = null
    val presentationMode: RoutePresentationMode get() = RoutePresentationMode.STANDARD
    val deepLinkUriPattern: String? get() = null
}

sealed interface RouteDecision {
    data object Allow : RouteDecision
    data class Redirect(val destinationPattern: String) : RouteDecision
    data class BlockWithAlert(val reason: String) : RouteDecision
}

/**
 * Extension point for route guard policies.
 */
interface RouteGuard {
    val priority: Int get() = 0
    suspend fun evaluate(
        targetRoute: RouteDefinition,
        authState: SubjectAuthState,
        tenantPermissions: Set<String>
    ): RouteDecision
}

class AuthenticationRouteGuard(
    private val loginRoutePattern: String,
    override val priority: Int = 100
) : RouteGuard {
    override suspend fun evaluate(
        targetRoute: RouteDefinition,
        authState: SubjectAuthState,
        tenantPermissions: Set<String>
    ): RouteDecision {
        return if (targetRoute.requiresAuthentication && authState is SubjectAuthState.Unauthenticated) {
            RouteDecision.Redirect(loginRoutePattern)
        } else {
            RouteDecision.Allow
        }
    }
}

class PermissionRouteGuard(
    private val evaluator: PermissionEvaluator = DefaultPermissionEvaluator(),
    override val priority: Int = 50
) : RouteGuard {
    override suspend fun evaluate(
        targetRoute: RouteDefinition,
        authState: SubjectAuthState,
        tenantPermissions: Set<String>
    ): RouteDecision {
        val missing = evaluator.missingPermissions(
            requiredPermissions = targetRoute.requiredPermissions,
            authState = authState,
            tenantPermissions = tenantPermissions
        )
        return if (missing.isNotEmpty()) {
            RouteDecision.BlockWithAlert("Access denied. Missing required permissions: ${missing.joinToString(", ")}")
        } else {
            RouteDecision.Allow
        }
    }
}

/**
 * Routing Core engine coordinating route registration, parameter matching, and guard evaluation.
 */
class RouteResolver(
    private val guards: List<RouteGuard>,
    private val maxRedirectDepth: Int = PlatformCoreConstants.DEFAULT_MAX_REDIRECT_DEPTH
) : BasePlatformLifecycle(), PlatformCapability {
    override val capabilityId: String = PlatformCoreConstants.CAPABILITY_ROUTING
    override val version: PlatformVersion = PlatformVersion.CURRENT
    override val ownerDomain: EngineeringDomain = EngineeringDomain.PLATFORM_CORE

    private val routes = linkedMapOf<String, RouteDefinition>()

    fun registerRoute(route: RouteDefinition) {
        routes[route.routePattern] = route
    }

    fun match(routePattern: String): RouteDefinition? = routes[routePattern]

    suspend fun resolve(
        targetRoute: RouteDefinition,
        authState: SubjectAuthState,
        tenantPermissions: Set<String> = emptySet(),
        redirectDepth: Int = 0
    ): RouteDecision {
        if (redirectDepth >= maxRedirectDepth) {
            return RouteDecision.BlockWithAlert(
                "Exceeded maximum redirect depth ($maxRedirectDepth). Possible navigation loop detected."
            )
        }
        val orderedGuards = guards.sortedByDescending { it.priority }
        for (guard in orderedGuards) {
            when (val decision = guard.evaluate(targetRoute, authState, tenantPermissions)) {
                is RouteDecision.Allow -> continue
                is RouteDecision.Redirect, is RouteDecision.BlockWithAlert -> return decision
            }
        }
        return RouteDecision.Allow
    }
}
