package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.route

import com.anlarsinsoftware.deliverytrackingapp.domain.model.DailyRoute
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.RouteRepository
import javax.inject.Inject

class DownloadOfflineRegionUseCase @Inject constructor(
    private val routeRepository: RouteRepository
) {
    suspend operator fun invoke(route: DailyRoute) = routeRepository.downloadOfflineRegion(route)
}
