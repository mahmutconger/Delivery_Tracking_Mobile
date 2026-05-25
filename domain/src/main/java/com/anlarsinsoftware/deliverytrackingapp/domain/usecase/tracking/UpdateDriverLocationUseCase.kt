package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.tracking

import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverLocationSample
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.LocationTrackingRepository
import javax.inject.Inject

class UpdateDriverLocationUseCase @Inject constructor(
    private val locationTrackingRepository: LocationTrackingRepository
) {
    suspend operator fun invoke(driverId: String, sample: DriverLocationSample) {
        locationTrackingRepository.updateDriverLocation(driverId = driverId, sample = sample)
    }
}
