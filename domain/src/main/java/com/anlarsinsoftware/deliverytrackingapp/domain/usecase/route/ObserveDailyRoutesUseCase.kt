package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.route

import com.anlarsinsoftware.deliverytrackingapp.domain.repository.RouteRepository
import javax.inject.Inject

class ObserveDailyRoutesUseCase @Inject constructor(
    private val routeRepository: RouteRepository
) {
    operator fun invoke(driverId: String, routeDate: String) =
        routeRepository.observeDailyRoutes(driverId = driverId, routeDate = routeDate)
}
