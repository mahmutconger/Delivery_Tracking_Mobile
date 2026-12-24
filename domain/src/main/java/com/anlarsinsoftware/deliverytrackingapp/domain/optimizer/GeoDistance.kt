package com.anlarsinsoftware.deliverytrackingapp.domain.optimizer

import com.anlarsinsoftware.deliverytrackingapp.domain.model.GeoPoint
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object GeoDistance {

    private const val EARTH_RADIUS_METERS = 6_371_008.8

    fun haversineMeters(from: GeoPoint, to: GeoPoint): Double {
        val fromLatitudeRad = Math.toRadians(from.latitude)
        val toLatitudeRad = Math.toRadians(to.latitude)
        val deltaLatitudeRad = Math.toRadians(to.latitude - from.latitude)
        val deltaLongitudeRad = Math.toRadians(to.longitude - from.longitude)

        val a = sin(deltaLatitudeRad / 2) * sin(deltaLatitudeRad / 2) +
            cos(fromLatitudeRad) * cos(toLatitudeRad) *
            sin(deltaLongitudeRad / 2) * sin(deltaLongitudeRad / 2)

        return 2 * EARTH_RADIUS_METERS * asin(sqrt(a).coerceAtMost(1.0))
    }
}
