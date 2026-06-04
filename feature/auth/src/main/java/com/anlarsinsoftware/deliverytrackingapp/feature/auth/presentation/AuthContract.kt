package com.anlarsinsoftware.deliverytrackingapp.feature.auth.presentation

import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEffect
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEvent
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiState

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val errorMessage: String? = null
) : UiState

sealed interface AuthUiEvent : UiEvent {
    data class EmailChanged(val value: String) : AuthUiEvent
    data class PasswordChanged(val value: String) : AuthUiEvent
    data object Submit : AuthUiEvent
    data object ErrorShown : AuthUiEvent
}

sealed interface AuthUiEffect : UiEffect {
    data object NavigateToHome : AuthUiEffect
}
