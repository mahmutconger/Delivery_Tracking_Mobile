package com.anlarsinsoftware.deliverytrackingapp.domain.optimizer

import com.anlarsinsoftware.deliverytrackingapp.domain.model.GeoPoint

data class GraphNode(
    val id: String,
    val point: GeoPoint
)

data class GraphEdge(
    val targetIndex: Int,
    val distanceMeters: Double,
    val durationSeconds: Double
)

class RouteGraph(
    val nodes: List<GraphNode>,
    private val adjacency: List<List<GraphEdge>>
) {
    val size: Int get() = nodes.size

    fun edgesFrom(nodeIndex: Int): List<GraphEdge> = adjacency[nodeIndex]
}

/**
 * Her düğümü yalnızca en yakın komşularına bağlayan seyrek bir graf kurar.
 * Uzak iki durak arasında doğrudan kenar bulunmaz; oraya ancak aradaki
 * duraklardan geçilerek varılır. Dijkstra'nın anlamlı çalıştığı yapı budur:
 * tam bağlı grafta her ikili zaten düz çizgi olurdu.
 */
object RouteGraphBuilder {

    const val DEFAULT_NEIGHBOR_COUNT = 5

    fun build(
        nodes: List<GraphNode>,
        costModel: TravelCostModel = TravelCostModel(),
        neighborCount: Int = DEFAULT_NEIGHBOR_COUNT
    ): RouteGraph {
        val adjacency = List(nodes.size) { linkedMapOf<Int, GraphEdge>() }

        fun connect(first: Int, second: Int) {
            if (first == second) return
            val distance = costModel.roadDistanceMeters(nodes[first].point, nodes[second].point)
            val duration = costModel.travelSecondsFor(distance)
            adjacency[first][second] = GraphEdge(second, distance, duration)
            adjacency[second][first] = GraphEdge(first, distance, duration)
        }

        nodes.indices.forEach { index ->
            nodes.indices
                .filter { it != index }
                .sortedBy { GeoDistance.haversineMeters(nodes[index].point, nodes[it].point) }
                .take(neighborCount)
                .forEach { neighbor -> connect(index, neighbor) }
        }

        // k-en-yakın-komşu grafı kopuk kalabilir; Dijkstra'nın sonsuz maliyet
        // döndürmemesi için ayrık bileşenleri en ucuz kenarla birleştiriyoruz.
        var components = componentsOf(nodes.size, adjacency)
        while (components.size > 1) {
            val head = components.first()
            val rest = components.drop(1).flatten()
            var bestPair: Pair<Int, Int>? = null
            var bestDistance = Double.MAX_VALUE
            head.forEach { fromIndex ->
                rest.forEach { toIndex ->
                    val distance = GeoDistance.haversineMeters(
                        nodes[fromIndex].point,
                        nodes[toIndex].point
                    )
                    if (distance < bestDistance) {
                        bestDistance = distance
                        bestPair = fromIndex to toIndex
                    }
                }
            }
            val pair = bestPair ?: break
            connect(pair.first, pair.second)
            components = componentsOf(nodes.size, adjacency)
        }

        return RouteGraph(nodes, adjacency.map { it.values.toList() })
    }

    private fun componentsOf(
        nodeCount: Int,
        adjacency: List<Map<Int, GraphEdge>>
    ): List<List<Int>> {
        val visited = BooleanArray(nodeCount)
        val components = mutableListOf<List<Int>>()

        for (start in 0 until nodeCount) {
            if (visited[start]) continue
            val component = mutableListOf<Int>()
            val queue = ArrayDeque<Int>()
            queue.addLast(start)
            visited[start] = true
            while (queue.isNotEmpty()) {
                val current = queue.removeFirst()
                component.add(current)
                adjacency[current].keys.forEach { neighbor ->
                    if (!visited[neighbor]) {
                        visited[neighbor] = true
                        queue.addLast(neighbor)
                    }
                }
            }
            components.add(component)
        }

        return components
    }
}
