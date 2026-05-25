package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.delivery

import com.anlarsinsoftware.deliverytrackingapp.domain.model.PendingMediaUpload
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.MediaRepository
import javax.inject.Inject

class EnqueuePendingUploadUseCase @Inject constructor(
    private val mediaRepository: MediaRepository
) {
    suspend operator fun invoke(upload: PendingMediaUpload) =
        mediaRepository.enqueuePendingUpload(upload)
}
