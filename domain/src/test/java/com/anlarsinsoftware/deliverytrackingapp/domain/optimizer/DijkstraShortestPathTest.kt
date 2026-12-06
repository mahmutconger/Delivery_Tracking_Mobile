package com.anlarsinsoftware.deliverytrackingapp.domain.optimizer

import com.anlarsinsoftware.deliverytrackingapp.domain.model.GeoPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DijkstraShortestPathTest {

    @Test
    fun `dogrusal koridorda uzak dugume ara duraklardan gecerek ulasir`() {
        // Batıdan doğuya sıralı beş nokta; komşu sayısı 1 olduğu için
        // uçtan uca gitmek ancak aradakilerden geçerek mümkün.
        val nodes = (0..4).map { step ->
            GraphNode("node-$step", GeoPoint(41.0, 29.0 + step * 0.01))
        }
        val graph = RouteGraphBuilder.build(nodes, neighborCount = 1)

        val tree = DijkstraShortestPath(graph).from(0)

        assertTrue(tree.isReachable(4))
        assertEquals(listOf(0, 1, 2, 3, 4), tree.pathTo(4))
    }

    @Test
    fun `maliyet mesafeyle birlikte artar`() {
        val nodes = (0..3).map { step ->
            GraphNode("node-$step", GeoPoint(41.0, 29.0 + step * 0.01))
        }
        val graph = RouteGraphBuilder.build(nodes, neighborCount = 1)

        val tree = DijkstraShortestPath(graph).from(0)

        assertEquals(0.0, tree.durationSecondsTo(0), 0.001)
        assertTrue(tree.durationSecondsTo(1) < tree.durationSecondsTo(2))
        assertTrue(tree.durationSecondsTo(2) < tree.durationSecondsTo(3))
    }

    @Test
    fun `kopuk kumeler birlestirilir ve tum dugumler erisilebilir olur`() {
        // İstanbul ve Ankara civarında iki ayrı küme.
        val nodes = listOf(
            GraphNode("ist-1", GeoPoint(41.010, 28.980)),
            GraphNode("ist-2", GeoPoint(41.015, 28.985)),
            GraphNode("ist-3", GeoPoint(41.020, 28.990)),
            GraphNode("ank-1", GeoPoint(39.920, 32.850)),
            GraphNode("ank-2", GeoPoint(39.925, 32.855)),
            GraphNode("ank-3", GeoPoint(39.930, 32.860))
        )
        val graph = RouteGraphBuilder.build(nodes, neighborCount = 2)

        val tree = DijkstraShortestPath(graph).from(0)

        nodes.indices.forEach { index ->
            assertTrue("$index erişilemez kaldı", tree.isReachable(index))
        }
    }
}
