package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.delivery

import com.anlarsinsoftware.deliverytrackingapp.domain.repository.MediaRepository
import javax.inject.Inject

class CreateCompressedProofUseCase @Inject constructor(
    private val mediaRepository: MediaRepository
) {
    suspend operator fun invoke(sourceUri: String, routeId: String, stopId: String) =
        mediaRepository.createCompressedProof(
            sourceUri = sourceUri,
            routeId = routeId,
            stopId = stopId
        )
}
