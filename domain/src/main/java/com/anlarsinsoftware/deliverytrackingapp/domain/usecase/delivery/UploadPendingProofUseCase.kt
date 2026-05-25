package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.delivery

import com.anlarsinsoftware.deliverytrackingapp.domain.model.ProofUploadState
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.DeliveryRepository
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.MediaRepository
import javax.inject.Inject

class UploadPendingProofUseCase @Inject constructor(
    private val mediaRepository: MediaRepository,
    private val deliveryRepository: DeliveryRepository
) {
    suspend operator fun invoke(uploadId: String) {
        val uploadResult = mediaRepository.getPendingUpload(uploadId)
        val upload = when (uploadResult) {
            is com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult.Success ->
                uploadResult.data ?: return
            else -> return
        }

        deliveryRepository.updateProofUploadState(
            routeId = upload.routeId,
            stopId = upload.stopId,
            remoteStoragePath = upload.storagePath,
            uploadState = ProofUploadState.UPLOADING
        )

        when (val result = mediaRepository.uploadProof(upload)) {
            is com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult.Success -> {
                deliveryRepository.updateProofUploadState(
                    routeId = upload.routeId,
                    stopId = upload.stopId,
                    remoteStoragePath = result.data,
                    uploadState = ProofUploadState.UPLOADED
                )
                mediaRepository.markUploadCompleted(upload.uploadId)
            }

            is com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult.Error -> {
                deliveryRepository.updateProofUploadState(
                    routeId = upload.routeId,
                    stopId = upload.stopId,
                    remoteStoragePath = upload.storagePath,
                    uploadState = ProofUploadState.FAILED
                )
            }

            com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult.Loading -> Unit
        }
    }
}
