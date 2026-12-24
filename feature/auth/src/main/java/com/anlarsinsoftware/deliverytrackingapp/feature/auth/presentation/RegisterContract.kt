package com.anlarsinsoftware.deliverytrackingapp.feature.auth.presentation

import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEffect
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEvent
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiState

data class RegisterUiState(
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val displayNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val errorMessage: String? = null
) : UiState

sealed interface RegisterUiEvent : UiEvent {
    data class DisplayNameChanged(val value: String) : RegisterUiEvent
    data class EmailChanged(val value: String) : RegisterUiEvent
    data class PasswordChanged(val value: String) : RegisterUiEvent
    data class ConfirmPasswordChanged(val value: String) : RegisterUiEvent
    data object Submit : RegisterUiEvent
}

sealed interface RegisterUiEffect : UiEffect {
    data object NavigateToHome : RegisterUiEffect
}
