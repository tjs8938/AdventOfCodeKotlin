package AdventOfCodeKotlin.puzzles.EverybodyCodes2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle
import AdventOfCodeKotlin.framework.getAsString
import AdventOfCodeKotlin.util.Adjacent
import kotlin.math.pow

private class Quest11 : EverybodyCodesPuzzle(2026, 11) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
//        funcPart3 = ::part3
    }

    class Portal(val id: Int) : Adjacent<Portal>() {
        override fun toString(): String {
            return "Portal($id)"
        }
    }

    fun parseInput(input: String, nearest: Int): Map<Int, Portal> {
        val lines = input.getAsString()
        val portalCount = lines.first().substringAfter("portals:").trim().toInt()
        val connections  =lines.drop(2).map { line ->
            val (a, b) = line.split(" ").map { it.trim().toInt() }
            a to b
        }
        val portals = (1..portalCount).associateWith { Portal(it) }
        portals.forEach { (k, v) ->
            (1 .. nearest).forEach {
                val neighborId = (k + it - 1) % portalCount + 1
                if (neighborId != k) {
                    v.addNeighbor(portals[neighborId]!!)
                }
            }
        }
        connections.forEach { connection ->
            val (a, b) = connection
            portals[a]!!.addNeighbor(portals[b]!!)
        }
        return portals
    }

    fun portalStrainBefore(size: Int, neighborConnections: Int) : Int {
        val m = (size - 1) / (2 * neighborConnections)
        val n = size

        var strain = m * (m + 1) * neighborConnections
        strain += (((n - 1) % (neighborConnections * 2)) * (m + 1))
        strain *= n
        return strain
    }

    fun part1(input: String): String {

        val portals = parseInput(input, 1)
        val routeTable = Adjacent.buildRouteTable(portals.values.toList())

        val n = portals.size

        val portalStrainBefore = portalStrainBefore(n, 1)
        val portalStrainAfter = routeTable.values.sumOf { it.values.sum() }

        return (portalStrainBefore - portalStrainAfter).toString()
    }
    fun part2(input: String): String {
        val portals = parseInput(input, 3)
        val routeTable = Adjacent.buildRouteTable(portals.values.toList())

        val portalStrainBefore = portalStrainBefore(portals.size, 3)

        val portalStrainAfter = (4 .. portals.size - 3).minOf { dist ->
            portals.entries.minOf { (k, v) ->
                val nextIndex = (k + dist - 1) % portals.size + 1
                v.addNeighbor(portals[nextIndex]!!)
                val routeTable = Adjacent.buildRouteTable(portals.values.toList())
                val p = routeTable.values.sumOf { it.values.sum() }
                v.removeNeighbor(portals[nextIndex]!!)
                p
            }
        }
        return (portalStrainBefore - portalStrainAfter).toString()
    }
    fun part3(input: String): String = TODO("Implement part 3")
}

fun main() {
    val puzzle = Quest11()

    puzzle.addExample(1, Example("60",
        """
            portals: 10

            5 10
            2 7
        """.trimIndent()))

    puzzle.addExample(2, Example("6",
        """
            portals: 10

            5 10
            2 7
        """.trimIndent()))

    puzzle.execute()
}
