package com.anlarsinsoftware.deliverytrackingapp.domain.optimizer

import com.anlarsinsoftware.deliverytrackingapp.domain.model.DailyRoute
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryStatus
import com.anlarsinsoftware.deliverytrackingapp.domain.model.GeoPoint
import com.anlarsinsoftware.deliverytrackingapp.domain.model.OptimizedRoutePlan
import com.anlarsinsoftware.deliverytrackingapp.domain.model.RouteLeg
import javax.inject.Inject

/**
 * Teslim edilmemiş durakları en az zaman kaybı verecek sıraya dizer.
 *
 * Akış:
 *  1. Sürücü konumu + duraklardan seyrek bir yol grafı kurulur.
 *  2. Her düğümden Dijkstra koşturularak "saniye" cinsinden maliyet matrisi çıkarılır.
 *  3. Matris üzerinde ziyaret sırası çözülür (kesin ya da sezgisel).
 *  4. Seçilen sıra, Dijkstra'nın ara düğümleriyle birlikte bacaklara dönüştürülür.
 */
class RouteOptimizer @Inject constructor() {

    fun optimize(
        route: DailyRoute,
        startPoint: GeoPoint?,
        costModel: TravelCostModel = TravelCostModel()
    ): OptimizedRoutePlan? {
        val pendingStops = route.stops
            .filter { it.status != DeliveryStatus.DELIVERED }
            .sortedBy { it.sequence }
        if (pendingStops.isEmpty()) return null

        val origin = startPoint ?: GeoPoint(
            latitude = pendingStops.first().latitude,
            longitude = pendingStops.first().longitude
        )

        val nodes = buildList {
            add(GraphNode(START_NODE_ID, origin))
            pendingStops.forEach { stop ->
                add(GraphNode(stop.stopId, GeoPoint(stop.latitude, stop.longitude)))
            }
        }

        val graph = RouteGraphBuilder.build(nodes, costModel)
        val dijkstra = DijkstraShortestPath(graph)
        val trees = nodes.indices.map { dijkstra.from(it) }

        val costMatrix = Array(nodes.size) { from ->
            DoubleArray(nodes.size) { to -> trees[from].durationSecondsTo(to) }
        }

        val sequence = StopSequenceSolver.solve(costMatrix)
        if (sequence.order.isEmpty()) return null

        val legs = mutableListOf<RouteLeg>()
        var cursor = 0
        var travelDistance = 0.0
        var travelDuration = 0.0

        sequence.order.forEach { targetIndex ->
            val tree = trees[cursor]
            val pathIndices = tree.pathTo(targetIndex)
            travelDistance += tree.distanceMetersTo(targetIndex)
            travelDuration += tree.durationSecondsTo(targetIndex)
            legs += RouteLeg(
                fromNodeId = nodes[cursor].id,
                toStopId = nodes[targetIndex].id,
                distanceMeters = tree.distanceMetersTo(targetIndex),
                durationSeconds = tree.durationSecondsTo(targetIndex),
                viaNodeIds = pathIndices.drop(1).dropLast(1).map { nodes[it].id },
                pathPoints = pathIndices.map { nodes[it].point }
            )
            cursor = targetIndex
        }

        // Karşılaştırma tabanı: duraklar mevcut sequence alanına göre gezilseydi.
        val baselineOrder = pendingStops.indices.map { it + 1 }
        val baselineDuration = StopSequenceSolver.pathCost(baselineOrder, costMatrix)
        val baselineDistance = distanceOf(baselineOrder, trees)

        val stopsById = pendingStops.associateBy { it.stopId }

        return OptimizedRoutePlan(
            routeId = route.routeId,
            startPoint = origin,
            startsFromDriverLocation = startPoint != null,
            orderedStops = sequence.order.mapNotNull { stopsById[nodes[it].id] },
            legs = legs,
            travelDistanceMeters = travelDistance,
            travelDurationSeconds = travelDuration,
            serviceDurationSeconds = pendingStops.size * costModel.serviceSecondsPerStop,
            baselineDistanceMeters = baselineDistance,
            baselineDurationSeconds = baselineDuration,
            isExactSolution = sequence.strategy == SequenceStrategy.EXACT
        )
    }

    private fun distanceOf(order: List<Int>, trees: List<ShortestPathTree>): Double {
        if (order.isEmpty()) return 0.0
        var total = trees[0].distanceMetersTo(order.first())
        for (index in 0 until order.size - 1) {
            total += trees[order[index]].distanceMetersTo(order[index + 1])
        }
        return total
    }

    companion object {
        const val START_NODE_ID = "__start__"
    }
}
