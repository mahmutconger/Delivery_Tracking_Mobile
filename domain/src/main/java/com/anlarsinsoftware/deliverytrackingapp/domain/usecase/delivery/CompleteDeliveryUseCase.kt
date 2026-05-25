package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.delivery

import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryProof
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.DeliveryRepository
import javax.inject.Inject

class CompleteDeliveryUseCase @Inject constructor(
    private val deliveryRepository: DeliveryRepository
) {
    suspend operator fun invoke(
        routeId: String,
        stopId: String,
        completedAtMillis: Long,
        proof: DeliveryProof?
    ) = deliveryRepository.completeDelivery(
        routeId = routeId,
        stopId = stopId,
        completedAtMillis = completedAtMillis,
        proof = proof
    )
}
