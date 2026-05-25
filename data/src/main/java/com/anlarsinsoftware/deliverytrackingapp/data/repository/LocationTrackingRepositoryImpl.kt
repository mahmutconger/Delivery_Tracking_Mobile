package com.anlarsinsoftware.deliverytrackingapp.data.repository

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.location.LocationRemoteDataSource
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverLocationSample
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.LocationTrackingRepository
import javax.inject.Inject

class LocationTrackingRepositoryImpl @Inject constructor(
    private val locationRemoteDataSource: LocationRemoteDataSource
) : LocationTrackingRepository {

    override suspend fun updateDriverLocation(
        driverId: String,
        sample: DriverLocationSample
    ): AppResult<Unit> {
        return try {
            locationRemoteDataSource.updateDriverLocation(driverId = driverId, sample = sample)
            AppResult.Success(Unit)
        } catch (throwable: Throwable) {
            AppResult.Error(
                message = "Sürücü konumu güncellenemedi.",
                throwable = throwable
            )
        }
    }
}
