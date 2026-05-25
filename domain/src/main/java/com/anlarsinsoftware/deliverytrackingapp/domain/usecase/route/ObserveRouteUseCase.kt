package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.route

import com.anlarsinsoftware.deliverytrackingapp.domain.repository.RouteRepository
import javax.inject.Inject

class ObserveRouteUseCase @Inject constructor(
    private val routeRepository: RouteRepository
) {
    operator fun invoke(routeId: String) = routeRepository.observeRoute(routeId)
}
