package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.delivery

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.DeliveryRepository
import javax.inject.Inject

class MarkStopInProgressUseCase @Inject constructor(
    private val deliveryRepository: DeliveryRepository
) {
    suspend operator fun invoke(routeId: String, stopId: String): AppResult<Unit> =
        deliveryRepository.markStopInProgress(routeId = routeId, stopId = stopId)
}
