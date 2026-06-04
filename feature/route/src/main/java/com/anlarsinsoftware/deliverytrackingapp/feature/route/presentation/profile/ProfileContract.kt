package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.profile

import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEffect
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEvent
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiState

data class ProfileUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val displayName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
) : UiState

sealed interface ProfileUiEvent : UiEvent {
    data class DisplayNameChanged(val value: String) : ProfileUiEvent
    data object Save : ProfileUiEvent
    data object SignOut : ProfileUiEvent
}

sealed interface ProfileUiEffect : UiEffect {
    data object NavigateToLogin : ProfileUiEffect
}
