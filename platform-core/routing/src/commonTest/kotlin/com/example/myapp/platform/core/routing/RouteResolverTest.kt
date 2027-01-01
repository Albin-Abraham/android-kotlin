package com.example.myapp.platform.core.routing

import com.example.myapp.platform.core.runtime.SubjectAuthState
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RouteResolverTest {

    private object HomeRoute : RouteDefinition {
        override val routePattern: String = "home"
        override val requiresAuthentication: Boolean = true
        override val requiredPermissions: Set<String> = setOf("dashboard.view")
    }

    @Test
    fun unauthenticated_request_redirects_to_login() = runTest {
        val resolver = RouteResolver(
            guards = listOf(
                AuthenticationRouteGuard(loginRoutePattern = "login"),
                PermissionRouteGuard()
            )
        )
        val decision = resolver.resolve(HomeRoute, SubjectAuthState.Unauthenticated)
        assertEquals(RouteDecision.Redirect("login"), decision)
    }

    @Test
    fun authenticated_user_with_permission_is_allowed() = runTest {
        val resolver = RouteResolver(
            guards = listOf(
                AuthenticationRouteGuard(loginRoutePattern = "login"),
                PermissionRouteGuard()
            )
        )
        val auth = SubjectAuthState.Authenticated(
            userId = "u1",
            globalPermissions = setOf("dashboard.view")
        )
        val decision = resolver.resolve(HomeRoute, auth)
        assertTrue(decision is RouteDecision.Allow)
    }
}
