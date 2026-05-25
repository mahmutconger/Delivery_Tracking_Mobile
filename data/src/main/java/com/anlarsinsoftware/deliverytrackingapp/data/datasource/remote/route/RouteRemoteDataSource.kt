package com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.route

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DailyRoute
import kotlinx.coroutines.flow.Flow

interface RouteRemoteDataSource {
    fun observeDailyRoutes(driverId: String, routeDate: String): Flow<AppResult<List<DailyRoute>>>
    fun observeRoute(routeId: String): Flow<AppResult<DailyRoute>>
}
