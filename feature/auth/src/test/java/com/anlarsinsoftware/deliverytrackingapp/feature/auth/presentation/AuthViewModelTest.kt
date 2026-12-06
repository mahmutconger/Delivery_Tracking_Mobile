package com.anlarsinsoftware.deliverytrackingapp.feature.auth.presentation

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverSession
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.AuthRepository
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth.SignInUseCase
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth.ValidateCredentialsUseCase
import com.anlarsinsoftware.deliverytrackingapp.feature.auth.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `giris basariliysa hata bosalir ve loading kapanir`() = runTest {
        val viewModel = AuthViewModel(
            signInUseCase = SignInUseCase(
                authRepository = FakeAuthRepository(
                    AppResult.Success(
                        DriverSession(
                            userId = "surucu-42",
                            displayName = "Zeynep Kaya",
                            email = "zeynep@ornek.com"
                        )
                    )
                )
            ),
            validateCredentialsUseCase = ValidateCredentialsUseCase()
        )
        viewModel.onEvent(AuthUiEvent.EmailChanged("zeynep@ornek.com"))
        viewModel.onEvent(AuthUiEvent.PasswordChanged("123456"))
        viewModel.onEvent(AuthUiEvent.Submit)

        advanceUntilIdle()

        val uiState = viewModel.uiState.value
        assertFalse(uiState.isLoading)
        assertEquals(null, uiState.errorMessage)
    }

    private class FakeAuthRepository(
        private val result: AppResult<DriverSession>
    ) : AuthRepository {
        override suspend fun signUp(
            email: String,
            password: String,
            displayName: String
        ): AppResult<DriverSession> = result
        override suspend fun signIn(email: String, password: String): AppResult<DriverSession> = result
        override suspend fun signOut(): AppResult<Unit> = AppResult.Success(Unit)
        override fun observeAuthState() = kotlinx.coroutines.flow.emptyFlow<DriverSession?>()
        override suspend fun getCurrentUserSession(): AppResult<DriverSession?> = AppResult.Success(null)
        override suspend fun updateDisplayName(displayName: String) = AppResult.Success(Unit)
    }
}
