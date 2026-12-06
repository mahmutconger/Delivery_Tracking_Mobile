package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.route

import com.anlarsinsoftware.deliverytrackingapp.domain.model.GeoPoint
import com.anlarsinsoftware.deliverytrackingapp.domain.model.NavigationLink
import com.anlarsinsoftware.deliverytrackingapp.domain.model.OptimizedRoutePlan
import java.util.Locale
import javax.inject.Inject

/**
 * Optimize edilmiş sırayı Google Maps "dir" bağlantılarına çevirir.
 * Google Maps URL API'si bağlantı başına en fazla 9 ara durak kabul ettiği için
 * uzun rotalar, uç noktaları paylaşan parçalara bölünür.
 */
class BuildNavigationLinksUseCase @Inject constructor() {

    operator fun invoke(plan: OptimizedRoutePlan): List<NavigationLink> {
        if (plan.orderedStops.isEmpty()) return emptyList()

        val waypoints = buildList {
            add(Waypoint(plan.startPoint, START_LABEL))
            plan.orderedStops.forEach { stop ->
                add(Waypoint(GeoPoint(stop.latitude, stop.longitude), stop.customerName))
            }
        }

        val chunks = mutableListOf<List<Waypoint>>()
        var index = 0
        while (index < waypoints.size - 1) {
            val end = minOf(index + MAX_POINTS_PER_LINK, waypoints.size)
            chunks += waypoints.subList(index, end)
            index = end - 1
        }

        return chunks.mapIndexed { chunkIndex, chunk ->
            NavigationLink(
                url = buildUrl(chunk),
                partIndex = chunkIndex,
                partCount = chunks.size,
                stopLabels = chunk.drop(1).map { it.label }
            )
        }
    }

    private fun buildUrl(chunk: List<Waypoint>): String {
        val origin = chunk.first().point.asParameter()
        val destination = chunk.last().point.asParameter()
        val intermediate = chunk.subList(1, chunk.size - 1)

        return buildString {
            append(BASE_URL)
            append("&origin=").append(origin)
            append("&destination=").append(destination)
            if (intermediate.isNotEmpty()) {
                append("&waypoints=")
                append(intermediate.joinToString(WAYPOINT_SEPARATOR) { it.point.asParameter() })
            }
        }
    }

    private fun GeoPoint.asParameter(): String =
        String.format(Locale.US, "%.6f,%.6f", latitude, longitude)

    private data class Waypoint(
        val point: GeoPoint,
        val label: String
    )

    companion object {
        const val MAX_WAYPOINTS_PER_LINK = 9

        /** Başlangıç + ara duraklar + varış. */
        const val MAX_POINTS_PER_LINK = MAX_WAYPOINTS_PER_LINK + 2

        private const val BASE_URL = "https://www.google.com/maps/dir/?api=1&travelmode=driving"
        private const val WAYPOINT_SEPARATOR = "%7C"
        private const val START_LABEL = "Başlangıç"
    }
}
