package com.anlarsinsoftware.deliverytrackingapp.domain.repository

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverLocationSample

interface LocationTrackingRepository {
    suspend fun updateDriverLocation(
        driverId: String,
        sample: DriverLocationSample
    ): AppResult<Unit>
}
