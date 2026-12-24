package com.anlarsinsoftware.deliverytrackingapp.feature.auth.presentation

import androidx.lifecycle.viewModelScope
import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.BaseViewModel
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth.SignUpUseCase
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth.ValidateCredentialsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val signUpUseCase: SignUpUseCase,
    private val validateCredentialsUseCase: ValidateCredentialsUseCase
) : BaseViewModel<RegisterUiState, RegisterUiEvent, RegisterUiEffect>(
    initialState = RegisterUiState()
) {

    override fun onEvent(event: RegisterUiEvent) {
        when (event) {
            is RegisterUiEvent.DisplayNameChanged -> updateState {
                copy(displayName = event.value, displayNameError = null, errorMessage = null)
            }

            is RegisterUiEvent.EmailChanged -> updateState {
                copy(email = event.value, emailError = null, errorMessage = null)
            }

            is RegisterUiEvent.PasswordChanged -> updateState {
                copy(password = event.value, passwordError = null, errorMessage = null)
            }

            is RegisterUiEvent.ConfirmPasswordChanged -> updateState {
                copy(confirmPassword = event.value, confirmPasswordError = null, errorMessage = null)
            }

            RegisterUiEvent.Submit -> signUp()
        }
    }

    private fun signUp() {
        val currentState = uiState.value
        val validation = validateCredentialsUseCase(
            email = currentState.email,
            password = currentState.password
        )
        val confirmPasswordError = when {
            currentState.confirmPassword.isBlank() -> "Şifre tekrarı boş bırakılamaz."
            currentState.confirmPassword != currentState.password -> "Şifreler birbiriyle eşleşmiyor."
            else -> null
        }
        val trimmedDisplayName = currentState.displayName.trim()
        val displayNameError = when {
            trimmedDisplayName.isBlank() -> "Ad soyad alanı boş bırakılamaz."
            trimmedDisplayName.length < MINIMUM_DISPLAY_NAME_LENGTH ->
                "Ad soyad en az $MINIMUM_DISPLAY_NAME_LENGTH karakter olmalıdır."
            else -> null
        }

        if (!validation.isSuccess || confirmPasswordError != null || displayNameError != null) {
            updateState {
                copy(
                    displayNameError = displayNameError,
                    emailError = validation.emailError,
                    passwordError = validation.passwordError,
                    confirmPasswordError = confirmPasswordError
                )
            }
            return
        }

        viewModelScope.launch {
            updateState {
                copy(
                    isLoading = true,
                    displayNameError = null,
                    emailError = null,
                    passwordError = null,
                    confirmPasswordError = null,
                    errorMessage = null
                )
            }

            val result = signUpUseCase(
                email = currentState.email.trim(),
                password = currentState.password,
                displayName = trimmedDisplayName
            )
            when (result) {
                is AppResult.Error -> updateState {
                    copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }

                AppResult.Loading -> Unit

                is AppResult.Success -> {
                    updateState {
                        copy(
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                    emitEffect(RegisterUiEffect.NavigateToHome)
                }
            }
        }
    }

    private companion object {
        const val MINIMUM_DISPLAY_NAME_LENGTH = 3
    }
}
