package com.example.myapp.navigation

import com.example.myapp.features.auth.presentation.AuthRoutes
import com.example.myapp.platform.core.routing.RouteDefinition

sealed class Screen(
    val route: String,
    override val requiresAuthentication: Boolean = true
) : RouteDefinition {
    override val routePattern: String get() = route

    data object Login : Screen(AuthRoutes.LOGIN, requiresAuthentication = false)
    data object SignUp : Screen(AuthRoutes.SIGN_UP, requiresAuthentication = false)
    data object ForgotPassword : Screen(AuthRoutes.FORGOT_PASSWORD, requiresAuthentication = false)
    data object Home : Screen(AuthRoutes.HOME, requiresAuthentication = true)

    companion object {
        val all: List<Screen> = listOf(Login, SignUp, ForgotPassword, Home)
    }
}
