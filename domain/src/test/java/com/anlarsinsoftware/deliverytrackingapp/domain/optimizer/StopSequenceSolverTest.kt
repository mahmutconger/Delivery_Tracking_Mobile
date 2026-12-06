package com.anlarsinsoftware.deliverytrackingapp.domain.optimizer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StopSequenceSolverTest {

    @Test
    fun `kesin cozucu en ucuz sirayi bulur`() {
        // 0 başlangıç. En ucuz sıra 0 -> 2 -> 1 -> 3 (toplam 3.0),
        // sıralı gidiş 0 -> 1 -> 2 -> 3 ise 30.0 tutuyor.
        val costMatrix = arrayOf(
            doubleArrayOf(0.0, 10.0, 1.0, 10.0),
            doubleArrayOf(10.0, 0.0, 1.0, 1.0),
            doubleArrayOf(1.0, 1.0, 0.0, 10.0),
            doubleArrayOf(10.0, 10.0, 10.0, 0.0)
        )

        val sequence = StopSequenceSolver.solve(costMatrix)

        assertEquals(SequenceStrategy.EXACT, sequence.strategy)
        assertEquals(listOf(2, 1, 3), sequence.order)
        assertEquals(3.0, sequence.totalDurationSeconds, 0.001)
    }

    @Test
    fun `her durak tam olarak bir kez ziyaret edilir`() {
        val size = 9
        val costMatrix = Array(size) { from ->
            DoubleArray(size) { to -> if (from == to) 0.0 else kotlin.math.abs(from - to) * 3.0 }
        }

        val sequence = StopSequenceSolver.solve(costMatrix)

        assertEquals((1 until size).toSet(), sequence.order.toSet())
        assertEquals(size - 1, sequence.order.size)
    }

    @Test
    fun `limit asildiginda sezgisel cozucu devreye girer ve baslangic sirasini iyilestirir`() {
        val size = StopSequenceSolver.EXACT_SOLVER_LIMIT + 4
        // Kasıtlı olarak kötü sıralanmış bir daire üzerinde noktalar.
        val angles = (0 until size).map { index -> (index * 7 % size) * 2 * Math.PI / size }
        val points = angles.map { angle -> Math.cos(angle) * 1000 to Math.sin(angle) * 1000 }
        val costMatrix = Array(size) { from ->
            DoubleArray(size) { to ->
                val dx = points[from].first - points[to].first
                val dy = points[from].second - points[to].second
                kotlin.math.sqrt(dx * dx + dy * dy)
            }
        }

        val sequence = StopSequenceSolver.solve(costMatrix)
        val naiveCost = StopSequenceSolver.pathCost((1 until size).toList(), costMatrix)

        assertEquals(SequenceStrategy.HEURISTIC, sequence.strategy)
        assertEquals((1 until size).toSet(), sequence.order.toSet())
        assertTrue(
            "Sezgisel çözüm ham sıradan iyi olmalı: ${sequence.totalDurationSeconds} vs $naiveCost",
            sequence.totalDurationSeconds < naiveCost
        )
    }

    @Test
    fun `tek durak dogrudan dondurulur`() {
        val costMatrix = arrayOf(
            doubleArrayOf(0.0, 42.0),
            doubleArrayOf(42.0, 0.0)
        )

        val sequence = StopSequenceSolver.solve(costMatrix)

        assertEquals(listOf(1), sequence.order)
        assertEquals(42.0, sequence.totalDurationSeconds, 0.001)
    }
}
