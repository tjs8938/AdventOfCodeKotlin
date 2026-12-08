package AdventOfCodeKotlin.puzzles.EverybodyCodes2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle
import AdventOfCodeKotlin.framework.getAsGrid
import AdventOfCodeKotlin.util.Direction
import AdventOfCodeKotlin.util.Graph
import AdventOfCodeKotlin.util.HexDirection
import AdventOfCodeKotlin.util.IntNode
import AdventOfCodeKotlin.util.OldIntNode
import AdventOfCodeKotlin.util.Point2d

private class Quest08 : EverybodyCodesPuzzle(2026, 8) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
        funcPart3 = ::part3
    }

    fun part1(input: String): String {
        val graph = Graph.buildGraph(input.getAsGrid(), ::IntNode, { c -> c != '.' })

        return countEnergyForDirection(graph, HexDirection.SOUTHEAST).toString()
    }

    private fun countEnergyForDirection(
        graph: Graph<Char, IntNode>,
        dir: Direction
    ): Int {
        val reverse = dir.reverse()
        return graph.keys.filter { (it + reverse) !in graph.keys }
            .sumOf { startingPoint ->
                countEnergyForLine(graph, startingPoint, dir)
            }
    }

    private fun countEnergyForLine(
        graph: Graph<Char, IntNode>,
        startingPoint: Point2d,
        dir: Direction
    ): Int {
        var currentPoint = startingPoint
        var shadowHeight = 0
        var energy = 0
        while (currentPoint in graph.keys) {
            shadowHeight--
            val currentEnt = graph[currentPoint]!!.intValue
            if (currentEnt > shadowHeight) {
                energy++
                shadowHeight = currentEnt
            }
            currentPoint += dir
        }
        return energy
    }

    private fun countEnergyForDirectionv2(
        graph: MutableMap<Point2d, Int>,
        dir: Direction
    ): Pair<Int, Int> {
        val reverse = dir.reverse()
        return graph.keys.filter { (it + reverse) !in graph.keys }
            .map { startingPoint ->
                countEnergyForLinev2(graph, startingPoint, dir)
            }
            .reduce { acc, pair -> (acc.first + pair.first) to (acc.second + pair.second) }
    }

    private fun countEnergyForLinev2(
        graph: MutableMap<Point2d, Int>,
        startingPoint: Point2d,
        dir: Direction
    ): Pair<Int, Int> {
        var currentPoint = startingPoint
        var shadowHeight = 0
        var energy = 0
        var warriors = 0
        while (currentPoint in graph.keys) {
            shadowHeight--
            val currentEnt = graph[currentPoint]!!
            if (currentEnt > shadowHeight && currentEnt > 0) {
                energy++
                shadowHeight = currentEnt
                graph[currentPoint] = if (currentEnt == 9) {
                    warriors++
                    -2
                } else {
                    currentEnt + 1
                }
            } else if (currentEnt < 1) {
                graph[currentPoint] = currentEnt + 1
            }
            currentPoint += dir
        }
        return energy to warriors
    }

    fun part2(input: String): String {
        val graph = Graph.buildGraph(input.getAsGrid(), ::IntNode, { c -> c != '.' })

        return HexDirection.EAST.entries().sumOf { countEnergyForDirection(graph, it) }.toString()
    }

    fun part3(input: String): String {
        val graph = Graph.buildGraph(input.getAsGrid(), ::IntNode, { c -> c != '.' }).map { it.key to it.value.intValue }.toMap().toMutableMap()

        var energy = 0L
        var warriors = 0
        var dir: Direction = HexDirection.SOUTHEAST
        while (warriors < 100000) {
            countEnergyForDirectionv2(graph, dir).let { (e, w) ->
                energy += e
                warriors += w
            }
            dir = dir.turnRight()
        }
        return energy.toString()
    }
}

fun main() {
    val puzzle = Quest08()

    puzzle.addExample(
        1, Example(
            "32",
            """
                ....1.9.6.1.7....
                ...9.2.3.3.8.1...
                ..7.8.3.5.1.4.3..
                .4.6.7.4.1.1.8.9.
                4.5.3.6.5.8.9.4.9
                .9.5.1.5.6.2.8.9.
                ..7.7.6.4.6.2.4..
                ...9.3.8.3.8.4...
                ....1.6.6.2.8....
            """.trimIndent()
        )
    )

    puzzle.addExample(3,
        Example(
            "899889",
            """
                ....1.9.6.1.7....
                ...9.2.3.3.8.1...
                ..7.8.3.5.1.4.3..
                .4.6.7.4.1.1.8.9.
                4.5.3.6.5.8.9.4.9
                .9.5.1.5.6.2.8.9.
                ..7.7.6.4.6.2.4..
                ...9.3.8.3.8.4...
                ....1.6.6.2.8....
            """.trimIndent()
        ))

    puzzle.execute()
}
