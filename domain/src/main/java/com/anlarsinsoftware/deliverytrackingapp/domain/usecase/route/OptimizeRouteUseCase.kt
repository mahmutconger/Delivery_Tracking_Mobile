package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.route

import com.anlarsinsoftware.deliverytrackingapp.domain.model.DailyRoute
import com.anlarsinsoftware.deliverytrackingapp.domain.model.GeoPoint
import com.anlarsinsoftware.deliverytrackingapp.domain.model.OptimizedRoutePlan
import com.anlarsinsoftware.deliverytrackingapp.domain.optimizer.RouteOptimizer
import javax.inject.Inject

class OptimizeRouteUseCase @Inject constructor(
    private val routeOptimizer: RouteOptimizer
) {
    operator fun invoke(route: DailyRoute, startPoint: GeoPoint?): OptimizedRoutePlan? =
        routeOptimizer.optimize(route, startPoint)
}
