package com.anlarsinsoftware.deliverytrackingapp.domain.optimizer

import com.anlarsinsoftware.deliverytrackingapp.domain.model.GeoPoint

/**
 * Kuş uçuşu mesafeyi sürücünün gerçekte kaybedeceği süreye çevirir.
 * Harici bir yönlendirme servisine bağlı olmadığı için offline da çalışır.
 */
data class TravelCostModel(
    val averageSpeedMetersPerSecond: Double = DEFAULT_CITY_SPEED,
    val detourFactor: Double = DEFAULT_DETOUR_FACTOR,
    val serviceSecondsPerStop: Double = DEFAULT_SERVICE_SECONDS
) {
    fun roadDistanceMeters(from: GeoPoint, to: GeoPoint): Double =
        GeoDistance.haversineMeters(from, to) * detourFactor

    fun travelSecondsFor(distanceMeters: Double): Double =
        distanceMeters / averageSpeedMetersPerSecond

    companion object {
        /** ~30 km/sa: şehir içi dağıtım ortalaması. */
        const val DEFAULT_CITY_SPEED = 8.3

        /** Kuş uçuşu mesafeyi sokak ağına yaklaştıran düzeltme katsayısı. */
        const val DEFAULT_DETOUR_FACTOR = 1.3

        /** Durak başına park + teslim süresi. */
        const val DEFAULT_SERVICE_SECONDS = 180.0
    }
}
