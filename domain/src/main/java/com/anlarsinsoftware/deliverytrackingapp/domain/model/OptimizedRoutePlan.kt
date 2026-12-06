package com.anlarsinsoftware.deliverytrackingapp.domain.model

/**
 * İki durak arasındaki bacak. [viaNodeIds] Dijkstra'nın seçtiği ara düğümleri,
 * [pathPoints] ise harita üzerinde çizilecek noktaları tutar.
 */
data class RouteLeg(
    val fromNodeId: String,
    val toStopId: String,
    val distanceMeters: Double,
    val durationSeconds: Double,
    val viaNodeIds: List<String>,
    val pathPoints: List<GeoPoint>
)

data class OptimizedRoutePlan(
    val routeId: String,
    val startPoint: GeoPoint,
    val startsFromDriverLocation: Boolean,
    val orderedStops: List<DeliveryStop>,
    val legs: List<RouteLeg>,
    val travelDistanceMeters: Double,
    val travelDurationSeconds: Double,
    val serviceDurationSeconds: Double,
    val baselineDistanceMeters: Double,
    val baselineDurationSeconds: Double,
    val isExactSolution: Boolean
) {
    val totalDurationSeconds: Double
        get() = travelDurationSeconds + serviceDurationSeconds

    val savedDurationSeconds: Double
        get() = (baselineDurationSeconds - travelDurationSeconds).coerceAtLeast(0.0)

    val savedDistanceMeters: Double
        get() = (baselineDistanceMeters - travelDistanceMeters).coerceAtLeast(0.0)

    /** Başlangıç noktasından son durağa kadar kesintisiz çizgi. */
    val routePoints: List<GeoPoint>
        get() = buildList {
            add(startPoint)
            legs.forEach { leg -> addAll(leg.pathPoints.drop(1)) }
        }
}
