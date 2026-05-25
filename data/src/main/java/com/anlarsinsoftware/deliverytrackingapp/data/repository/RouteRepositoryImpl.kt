package com.anlarsinsoftware.deliverytrackingapp.data.repository

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.route.MapboxOfflineRegionDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.route.RouteRemoteDataSource
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DailyRoute
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.RouteRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class RouteRepositoryImpl @Inject constructor(
    private val routeRemoteDataSource: RouteRemoteDataSource,
    private val mapboxOfflineRegionDataSource: MapboxOfflineRegionDataSource
) : RouteRepository {

    override fun observeDailyRoutes(
        driverId: String,
        routeDate: String
    ): Flow<AppResult<List<DailyRoute>>> {
        return routeRemoteDataSource.observeDailyRoutes(driverId = driverId, routeDate = routeDate)
    }

    override fun observeRoute(routeId: String): Flow<AppResult<DailyRoute>> {
        return routeRemoteDataSource.observeRoute(routeId)
    }

    override suspend fun downloadOfflineRegion(route: DailyRoute): AppResult<Unit> {
        return try {
            mapboxOfflineRegionDataSource.downloadRouteRegion(route)
            AppResult.Success(Unit)
        } catch (throwable: Throwable) {
            AppResult.Error(
                message = "Offline harita bölgesi hazırlanırken hata oluştu.",
                throwable = throwable
            )
        }
    }
}
