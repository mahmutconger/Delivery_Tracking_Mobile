package com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.location

import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverLocationSample

interface LocationRemoteDataSource {
    suspend fun updateDriverLocation(driverId: String, sample: DriverLocationSample)
}
