package com.anlarsinsoftware.deliverytrackingapp.feature.delivery.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.BaseViewModel
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryProof
import com.anlarsinsoftware.deliverytrackingapp.domain.model.ProofUploadState
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.delivery.CompleteDeliveryUseCase
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.delivery.CreateCompressedProofUseCase
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.delivery.EnqueuePendingUploadUseCase
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.delivery.MarkStopInProgressUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class DeliveryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val createCompressedProofUseCase: CreateCompressedProofUseCase,
    private val enqueuePendingUploadUseCase: EnqueuePendingUploadUseCase,
    private val completeDeliveryUseCase: CompleteDeliveryUseCase,
    private val markStopInProgressUseCase: MarkStopInProgressUseCase
) : BaseViewModel<DeliveryUiState, DeliveryUiEvent, DeliveryUiEffect>(
    initialState = DeliveryUiState()
) {

    private val routeId: String = checkNotNull(savedStateHandle["routeId"])
    private val stopId: String = checkNotNull(savedStateHandle["stopId"])

    init {
        viewModelScope.launch {
            markStopInProgressUseCase(routeId = routeId, stopId = stopId)
        }
    }

    override fun onEvent(event: DeliveryUiEvent) {
        when (event) {
            is DeliveryUiEvent.ProofSelected -> updateState {
                copy(selectedProofUri = event.uri, showCamera = false, errorMessage = null)
            }

            DeliveryUiEvent.Submit -> submit()
            DeliveryUiEvent.ToggleCamera -> updateState { copy(showCamera = !showCamera) }
            DeliveryUiEvent.RemoveProof -> updateState { copy(selectedProofUri = null, showCamera = false) }
        }
    }

    private fun submit() {
        viewModelScope.launch {
            updateState { copy(isSubmitting = true, errorMessage = null) }
            val proofUri = uiState.value.selectedProofUri
            if (proofUri.isNullOrBlank()) {
                completeWithoutProof()
            } else {
                completeWithProof(proofUri)
            }
        }
    }

    private suspend fun completeWithoutProof() {
        when (
            completeDeliveryUseCase(
                routeId = routeId,
                stopId = stopId,
                completedAtMillis = System.currentTimeMillis(),
                proof = null
            )
        ) {
            is AppResult.Success -> {
                updateState { copy(isSubmitting = false, successMessage = "Teslimat tamamlandı.") }
                emitEffect(DeliveryUiEffect.NavigateBack)
            }

            is AppResult.Error -> updateState {
                copy(isSubmitting = false, errorMessage = "Teslimat tamamlanamadı.")
            }

            AppResult.Loading -> Unit
        }
    }

    private suspend fun completeWithProof(proofUri: String) {
        when (val proofResult = createCompressedProofUseCase(proofUri, routeId, stopId)) {
            is AppResult.Success -> {
                val upload = proofResult.data
                enqueuePendingUploadUseCase(upload)
                when (
                    completeDeliveryUseCase(
                        routeId = routeId,
                        stopId = stopId,
                        completedAtMillis = System.currentTimeMillis(),
                        proof = DeliveryProof(
                            localFilePath = upload.localFilePath,
                            remoteStoragePath = upload.storagePath,
                            uploadState = ProofUploadState.PENDING
                        )
                    )
                ) {
                    is AppResult.Success -> {
                        updateState {
                            copy(
                                isSubmitting = false,
                                successMessage = "Teslimat kaydedildi. Fotoğraf bağlantı gelince yüklenecek."
                            )
                        }
                        emitEffect(DeliveryUiEffect.ScheduleUpload(upload.uploadId))
                        emitEffect(DeliveryUiEffect.NavigateBack)
                    }

                    is AppResult.Error -> updateState {
                        copy(isSubmitting = false, errorMessage = "Teslimat durumu kaydedilemedi.")
                    }

                    AppResult.Loading -> Unit
                }
            }

            is AppResult.Error -> updateState {
                copy(isSubmitting = false, errorMessage = proofResult.message)
            }

            AppResult.Loading -> Unit
        }
    }
}
