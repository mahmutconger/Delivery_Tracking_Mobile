package com.anlarsinsoftware.deliverytrackingapp.domain.repository

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DailyRoute
import kotlinx.coroutines.flow.Flow

interface RouteRepository {
    fun observeDailyRoutes(driverId: String, routeDate: String): Flow<AppResult<List<DailyRoute>>>
    fun observeRoute(routeId: String): Flow<AppResult<DailyRoute>>
    suspend fun downloadOfflineRegion(route: DailyRoute): AppResult<Unit>
}
