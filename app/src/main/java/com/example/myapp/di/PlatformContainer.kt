package com.example.myapp.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapp.core.connectivity.android.AndroidNetworkMonitor
import com.example.myapp.features.auth.data.repository.AuthRepositoryImpl
import com.example.myapp.features.auth.domain.repository.AuthRepository
import com.example.myapp.features.auth.domain.usecase.BiometricLoginUseCase
import com.example.myapp.features.auth.domain.usecase.LoginUseCase
import com.example.myapp.features.auth.domain.usecase.RegisterUseCase
import com.example.myapp.features.auth.domain.usecase.RequestPasswordResetUseCase
import com.example.myapp.features.auth.presentation.AuthRoutes
import com.example.myapp.features.auth.presentation.AuthViewModel
import com.example.myapp.infrastructure.network.NetworkMonitor
import com.example.myapp.navigation.Screen
import com.example.myapp.platform.core.navigation.NavigationController
import com.example.myapp.platform.core.navigation.NavigationEntry
import com.example.myapp.platform.core.routing.AuthenticationRouteGuard
import com.example.myapp.platform.core.routing.PermissionRouteGuard
import com.example.myapp.platform.core.routing.RouteResolver
import com.example.myapp.platform.core.runtime.DefaultPermissionEvaluator
import com.example.myapp.platform.core.runtime.PlatformEventBus
import com.example.myapp.platform.core.viewport.ViewportController
import com.example.myapp.platform.foundation.lifecycle.ExtensionRegistry

/**
 * Lightweight KMP-aligned composition root wiring Platform Core engines,
 * Infrastructure providers, and Business Core repositories without coupling UI/ViewModels to data implementations.
 */
class PlatformContainer(context: Context) {
    val extensionRegistry = ExtensionRegistry()
    val eventBus = PlatformEventBus()
    val permissionEvaluator = DefaultPermissionEvaluator()
    val routeResolver = RouteResolver(
        guards = listOf(
            AuthenticationRouteGuard(loginRoutePattern = AuthRoutes.LOGIN),
            PermissionRouteGuard(evaluator = permissionEvaluator)
        )
    ).apply {
        Screen.all.forEach { registerRoute(it) }
    }
    val navigationController = NavigationController(NavigationEntry(AuthRoutes.LOGIN))
    val viewportController = ViewportController()

    val networkMonitor: NetworkMonitor = AndroidNetworkMonitor(context.applicationContext)
    val authRepository: AuthRepository = AuthRepositoryImpl()

    val authViewModelFactory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(
                loginUseCase = LoginUseCase(authRepository),
                registerUseCase = RegisterUseCase(authRepository),
                requestPasswordResetUseCase = RequestPasswordResetUseCase(authRepository),
                biometricLoginUseCase = BiometricLoginUseCase(authRepository)
            ) as T
        }
    }
}
