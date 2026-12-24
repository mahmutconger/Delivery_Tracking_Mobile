package com.anlarsinsoftware.deliverytrackingapp.domain.optimizer

import java.util.PriorityQueue

class ShortestPathTree(
    val sourceIndex: Int,
    private val durations: DoubleArray,
    private val distances: DoubleArray,
    private val previous: IntArray
) {
    fun durationSecondsTo(targetIndex: Int): Double = durations[targetIndex]

    fun distanceMetersTo(targetIndex: Int): Double = distances[targetIndex]

    fun isReachable(targetIndex: Int): Boolean =
        durations[targetIndex] < Double.POSITIVE_INFINITY

    /** Kaynaktan hedefe düğüm indeksleri; kaynak ilk, hedef son elemandır. */
    fun pathTo(targetIndex: Int): List<Int> {
        if (!isReachable(targetIndex)) return emptyList()
        val path = ArrayDeque<Int>()
        var cursor = targetIndex
        while (cursor != -1) {
            path.addFirst(cursor)
            if (cursor == sourceIndex) break
            cursor = previous[cursor]
        }
        return path.toList()
    }
}

/**
 * Öncelik kuyruklu Dijkstra. Kenar ağırlığı metre değil saniyedir; böylece
 * sonuç "en kısa yol" değil sürücünün aradığı "en az zaman kaybı" olur.
 */
class DijkstraShortestPath(private val graph: RouteGraph) {

    fun from(sourceIndex: Int): ShortestPathTree {
        val durations = DoubleArray(graph.size) { Double.POSITIVE_INFINITY }
        val distances = DoubleArray(graph.size) { Double.POSITIVE_INFINITY }
        val previous = IntArray(graph.size) { -1 }
        val settled = BooleanArray(graph.size)

        durations[sourceIndex] = 0.0
        distances[sourceIndex] = 0.0

        val queue = PriorityQueue<QueueEntry>(compareBy { it.durationSeconds })
        queue.add(QueueEntry(sourceIndex, 0.0))

        while (queue.isNotEmpty()) {
            val current = queue.poll() ?: break
            if (settled[current.index]) continue
            settled[current.index] = true

            graph.edgesFrom(current.index).forEach { edge ->
                if (settled[edge.targetIndex]) return@forEach
                val candidateDuration = durations[current.index] + edge.durationSeconds
                if (candidateDuration < durations[edge.targetIndex]) {
                    durations[edge.targetIndex] = candidateDuration
                    distances[edge.targetIndex] = distances[current.index] + edge.distanceMeters
                    previous[edge.targetIndex] = current.index
                    queue.add(QueueEntry(edge.targetIndex, candidateDuration))
                }
            }
        }

        return ShortestPathTree(sourceIndex, durations, distances, previous)
    }

    private data class QueueEntry(
        val index: Int,
        val durationSeconds: Double
    )
}
