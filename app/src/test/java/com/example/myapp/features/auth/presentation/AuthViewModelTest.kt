package com.example.myapp.features.auth.presentation

import com.example.myapp.features.auth.domain.model.AuthCredentials
import com.example.myapp.features.auth.domain.model.User
import com.example.myapp.features.auth.domain.repository.AuthRepository
import com.example.myapp.features.auth.domain.usecase.BiometricLoginUseCase
import com.example.myapp.features.auth.domain.usecase.LoginUseCase
import com.example.myapp.features.auth.domain.usecase.RegisterUseCase
import com.example.myapp.features.auth.domain.usecase.RequestPasswordResetUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeAuthRepository(private val shouldSucceed: Boolean = true) : AuthRepository {
        private val sampleUser = User("u1", "alice", "alice@example.com", "token")

        override suspend fun login(credentials: AuthCredentials): Result<User> =
            if (shouldSucceed) Result.success(sampleUser) else Result.failure(Exception("Invalid credentials"))

        override suspend fun register(username: String, email: String, password: String): Result<User> =
            if (shouldSucceed) Result.success(sampleUser) else Result.failure(Exception("Registration failed"))

        override suspend fun requestPasswordReset(email: String): Result<Unit> =
            if (shouldSucceed) Result.success(Unit) else Result.failure(Exception("Reset failed"))

        override suspend fun authenticateWithBiometrics(): Result<User> =
            if (shouldSucceed) Result.success(sampleUser) else Result.failure(Exception("Biometric failed"))
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(shouldSucceed: Boolean = true): AuthViewModel {
        val repo = FakeAuthRepository(shouldSucceed)
        return AuthViewModel(
            loginUseCase = LoginUseCase(repo),
            registerUseCase = RegisterUseCase(repo),
            requestPasswordResetUseCase = RequestPasswordResetUseCase(repo),
            biometricLoginUseCase = BiometricLoginUseCase(repo)
        )
    }

    @Test
    fun submitLogin_withEmptyFields_populatesFieldErrors() = runTest {
        val vm = createViewModel()
        vm.onIntent(AuthIntent.SubmitLogin)

        assertNotNull(vm.uiState.value.fieldErrors[AuthFieldKeys.USERNAME])
        assertNotNull(vm.uiState.value.fieldErrors[AuthFieldKeys.PASSWORD])
        assertNull(vm.uiState.value.authenticatedUser)
    }

    @Test
    fun submitLogin_withValidCredentials_updatesStateAndEmitsNavigateEffect() = runTest {
        val vm = createViewModel(shouldSucceed = true)
        vm.onIntent(AuthIntent.UpdateField(AuthFieldKeys.USERNAME, "alice"))
        vm.onIntent(AuthIntent.UpdateField(AuthFieldKeys.PASSWORD, "password123"))
        vm.onIntent(AuthIntent.SubmitLogin)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.isActionSuccess)
        assertEquals("alice", vm.uiState.value.authenticatedUser?.username)
        assertTrue(vm.effects.first() is AuthEffect.NavigateToHome)
    }

    @Test
    fun submitLogin_whenRepositoryFails_setsErrorMessage() = runTest {
        val vm = createViewModel(shouldSucceed = false)
        vm.onIntent(AuthIntent.UpdateField(AuthFieldKeys.USERNAME, "alice"))
        vm.onIntent(AuthIntent.UpdateField(AuthFieldKeys.PASSWORD, "password123"))
        vm.onIntent(AuthIntent.SubmitLogin)
        advanceUntilIdle()

        assertEquals("Invalid credentials", vm.uiState.value.errorMessage)
    }
}
