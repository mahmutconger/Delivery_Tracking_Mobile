package com.anlarsinsoftware.deliverytrackingapp.domain.model

data class DriverLocationSample(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float?,
    val speedMetersPerSecond: Float?,
    val recordedAtMillis: Long
)
