package com.anlarsinsoftware.deliverytrackingapp.feature.auth.presentation

import androidx.lifecycle.viewModelScope
import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.BaseViewModel
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth.SignInUseCase
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth.ValidateCredentialsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
    private val validateCredentialsUseCase: ValidateCredentialsUseCase
) : BaseViewModel<AuthUiState, AuthUiEvent, AuthUiEffect>(
    initialState = AuthUiState()
) {

    override fun onEvent(event: AuthUiEvent) {
        when (event) {
            is AuthUiEvent.EmailChanged -> updateState {
                copy(email = event.value, emailError = null, errorMessage = null)
            }

            is AuthUiEvent.PasswordChanged -> updateState {
                copy(password = event.value, passwordError = null, errorMessage = null)
            }

            AuthUiEvent.Submit -> signIn()
            AuthUiEvent.ErrorShown -> updateState {
                copy(errorMessage = null)
            }
        }
    }

    private fun signIn() {
        val currentState = uiState.value
        val validation = validateCredentialsUseCase(
            email = currentState.email,
            password = currentState.password
        )
        if (!validation.isSuccess) {
            updateState {
                copy(
                    emailError = validation.emailError,
                    passwordError = validation.passwordError
                )
            }
            return
        }

        viewModelScope.launch {
            updateState {
                copy(
                    isLoading = true,
                    emailError = null,
                    passwordError = null,
                    errorMessage = null
                )
            }

            when (val result = signInUseCase(currentState.email.trim(), currentState.password)) {
                is AppResult.Error -> {
                    updateState {
                        copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }

                AppResult.Loading -> {
                    updateState {
                        copy(isLoading = true)
                    }
                }

                is AppResult.Success -> {
                    updateState {
                        copy(
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                    emitEffect(AuthUiEffect.NavigateToHome)
                }
            }
        }
    }
}
