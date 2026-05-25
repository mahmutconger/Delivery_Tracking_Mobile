package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.delivery

import com.anlarsinsoftware.deliverytrackingapp.domain.repository.MediaRepository
import javax.inject.Inject

class GetPendingUploadUseCase @Inject constructor(
    private val mediaRepository: MediaRepository
) {
    suspend operator fun invoke(uploadId: String) = mediaRepository.getPendingUpload(uploadId)
}
