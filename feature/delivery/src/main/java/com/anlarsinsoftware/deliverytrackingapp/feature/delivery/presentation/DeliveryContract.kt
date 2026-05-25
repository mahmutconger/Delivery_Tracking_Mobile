package com.anlarsinsoftware.deliverytrackingapp.feature.delivery.presentation

import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEffect
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEvent
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiState

data class DeliveryUiState(
    val isSubmitting: Boolean = false,
    val selectedProofUri: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val showCamera: Boolean = false
) : UiState

sealed interface DeliveryUiEvent : UiEvent {
    data class ProofSelected(val uri: String) : DeliveryUiEvent
    data object ToggleCamera : DeliveryUiEvent
    data object RemoveProof : DeliveryUiEvent
    data object Submit : DeliveryUiEvent
}

sealed interface DeliveryUiEffect : UiEffect {
    data class ScheduleUpload(val uploadId: String) : DeliveryUiEffect
    data object NavigateBack : DeliveryUiEffect
}
