package com.anlarsinsoftware.deliverytrackingapp.domain.optimizer

enum class SequenceStrategy {
    /** Held-Karp dinamik programlama: sonuç kanıtlanabilir şekilde en iyi sıradır. */
    EXACT,

    /** En yakın komşu + 2-opt: durak sayısı çok olduğunda kullanılır. */
    HEURISTIC
}

data class StopSequence(
    val order: List<Int>,
    val totalDurationSeconds: Double,
    val strategy: SequenceStrategy
)

/**
 * Dijkstra iki nokta arası en ucuz yolu verir, ancak "hangi durağa hangi sırayla
 * gidilecek" ayrı bir problemdir (açık uçlu gezgin satıcı). Bu çözücü,
 * Dijkstra'nın ürettiği maliyet matrisi üzerinde ziyaret sırasını belirler.
 *
 * Matris indeksi 0 başlangıç noktasıdır; 1..n duraklardır.
 */
object StopSequenceSolver {

    /** Bu sayıya kadar kesin çözüm üretilir (2^12 * 12 * 12 ≈ 600k adım). */
    const val EXACT_SOLVER_LIMIT = 12

    private const val MAX_TWO_OPT_PASSES = 40
    private const val IMPROVEMENT_EPSILON = 1e-6

    fun solve(costMatrix: Array<DoubleArray>): StopSequence {
        val targetCount = costMatrix.size - 1
        return when {
            targetCount <= 0 -> StopSequence(emptyList(), 0.0, SequenceStrategy.EXACT)
            targetCount == 1 -> StopSequence(listOf(1), costMatrix[0][1], SequenceStrategy.EXACT)
            targetCount <= EXACT_SOLVER_LIMIT -> solveExact(costMatrix, targetCount)
            else -> solveHeuristic(costMatrix, targetCount)
        }
    }

    private fun solveExact(costMatrix: Array<DoubleArray>, targetCount: Int): StopSequence {
        val fullMask = (1 shl targetCount) - 1
        val dp = Array(fullMask + 1) { DoubleArray(targetCount) { Double.POSITIVE_INFINITY } }
        val parent = Array(fullMask + 1) { IntArray(targetCount) { -1 } }

        for (target in 0 until targetCount) {
            dp[1 shl target][target] = costMatrix[0][target + 1]
        }

        for (mask in 1..fullMask) {
            for (last in 0 until targetCount) {
                if (mask and (1 shl last) == 0) continue
                val currentCost = dp[mask][last]
                if (currentCost == Double.POSITIVE_INFINITY) continue
                for (next in 0 until targetCount) {
                    if (mask and (1 shl next) != 0) continue
                    val nextMask = mask or (1 shl next)
                    val candidate = currentCost + costMatrix[last + 1][next + 1]
                    if (candidate < dp[nextMask][next]) {
                        dp[nextMask][next] = candidate
                        parent[nextMask][next] = last
                    }
                }
            }
        }

        var bestLast = 0
        var bestCost = Double.POSITIVE_INFINITY
        for (last in 0 until targetCount) {
            if (dp[fullMask][last] < bestCost) {
                bestCost = dp[fullMask][last]
                bestLast = last
            }
        }

        val order = ArrayDeque<Int>()
        var mask = fullMask
        var cursor = bestLast
        while (cursor != -1) {
            order.addFirst(cursor + 1)
            val previous = parent[mask][cursor]
            mask = mask xor (1 shl cursor)
            cursor = previous
        }

        return StopSequence(order.toList(), bestCost, SequenceStrategy.EXACT)
    }

    private fun solveHeuristic(costMatrix: Array<DoubleArray>, targetCount: Int): StopSequence {
        val remaining = (1..targetCount).toMutableList()
        val order = mutableListOf<Int>()
        var current = 0
        while (remaining.isNotEmpty()) {
            val nearest = remaining.minBy { costMatrix[current][it] }
            remaining.remove(nearest)
            order.add(nearest)
            current = nearest
        }

        val improved = twoOpt(order, costMatrix)
        return StopSequence(improved, pathCost(improved, costMatrix), SequenceStrategy.HEURISTIC)
    }

    /** Kesişen bacakları ters çevirerek en yakın komşu turunu iyileştirir. */
    private fun twoOpt(order: List<Int>, costMatrix: Array<DoubleArray>): List<Int> {
        val best = order.toMutableList()
        var bestCost = pathCost(best, costMatrix)
        var pass = 0

        while (pass < MAX_TWO_OPT_PASSES) {
            pass++
            var improvedInPass = false
            for (first in 0 until best.size - 1) {
                for (second in first + 1 until best.size) {
                    val candidate = best.toMutableList()
                    candidate.subList(first, second + 1).reverse()
                    val candidateCost = pathCost(candidate, costMatrix)
                    if (candidateCost + IMPROVEMENT_EPSILON < bestCost) {
                        best.clear()
                        best.addAll(candidate)
                        bestCost = candidateCost
                        improvedInPass = true
                    }
                }
            }
            if (!improvedInPass) break
        }

        return best
    }

    fun pathCost(order: List<Int>, costMatrix: Array<DoubleArray>): Double {
        if (order.isEmpty()) return 0.0
        var total = costMatrix[0][order.first()]
        for (index in 0 until order.size - 1) {
            total += costMatrix[order[index]][order[index + 1]]
        }
        return total
    }
}
