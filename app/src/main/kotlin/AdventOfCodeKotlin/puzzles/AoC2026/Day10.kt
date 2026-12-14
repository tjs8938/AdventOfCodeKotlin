package AdventOfCodeKotlin.puzzles.AoC2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.adventofcode.AoCPuzzle
import AdventOfCodeKotlin.framework.getAsGrid
import AdventOfCodeKotlin.util.Adjacent
import AdventOfCodeKotlin.util.CardinalDirection
import AdventOfCodeKotlin.util.Graph
import AdventOfCodeKotlin.util.Node
import AdventOfCodeKotlin.util.Point2d
import java.time.Instant

class Day10 : AoCPuzzle(2026, 10) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
    }

    fun calcRobotInstructions(input: String): Long {
        val robots = mutableListOf<Node<Char>>()
        val shelters = mutableListOf<Node<Char>>()
        val graph = Graph.buildGraph(
            input.getAsGrid(), ::Node,
            { c -> c != '#' },
            mapOf(
                '@' to { _, node -> robots.add(node) },
                'S' to { _, node -> shelters.add(node) })
        )

        val routeTable = Adjacent.buildRouteTable(robots)
        return robots.sumOf { robot ->
            shelters.firstNotNullOf { shelter ->
                routeTable[robot]?.get(shelter)?.toLong()
            }
        }
    }

    fun calcRobotInstructionsBroadcast(input: String): Long {
        val robots = mutableListOf<Point2d>()
        val shelters = mutableListOf<Point2d>()
        val graph = Graph.buildGraph(
            input.getAsGrid(), ::Node,
            { c -> c != '#' },
            mapOf(
                '@' to { _, node -> robots.add(node.loc) },
                'S' to { _, node -> shelters.add(node.loc) })
        )

        val previous = mutableSetOf(robots.joinToString { it.toString() })
        var queue = listOf(robots.toList())
        var distance = 0L

        var startTime = Instant.now()
        while (queue.isNotEmpty()) {
            queue = queue.flatMap { robotLocations ->
                CardinalDirection.NORTH.entries().map { dir ->
                    robotLocations.map {
                        if (it + dir in graph.keys) it + dir else it
                    }
                }
            }.filter { it.joinToString { it.toString() } !in previous }
            previous.addAll(queue.map { it.joinToString { it.toString() } })
            distance++

            println("Distance: $distance, queue size: ${queue.size}, previous size: ${previous.size}, elapsed time: ${Instant.now().epochSecond - startTime.epochSecond} seconds")
            startTime = Instant.now()
            if (queue.any { it == shelters }) {
                break
            }
        }

        println("Complete\n")

        return distance
    }

    fun part1(input: String): String {
        val maps = input.split("\n\n")
        return maps.map { calcRobotInstructions(it) }
            .reduce { acc, lng -> acc * lng }
            .toString()
    }

    fun part2(input: String): String {
        val maps = input.split("\n\n")
        return maps.map { calcRobotInstructionsBroadcast(it) }
            .reduce { acc, lng -> acc * lng }
            .toString()
    }
}

fun main() {
    val puzzle = Day10()

    puzzle.addExample(
        2, Example(
            "11424",
            """
            ###################
            #@#...#@....#@....#
            #.#.#.#.###.#.#####
            #...#.#.#.#.#.#...#
            #.#####.#.#.#.#.#.#
            #....S#...#S#...#S#
            ###################

            #########################
            #@..#.#@....#@..#.#@....#
            #.###.#.#####.#.#.#####.#
            #.....#.#...#.#.#.#.#...#
            #####.#.#.###.###.#.#.###
            #....S#....S#....S#....S#
            #########################

            #########################
            #@..#...#@....#.#@......#
            #.#.#.#.#.#####.#.#.#####
            #.#...#.#.#.....#.#.....#
            #.#######.#.###.#.#####.#
            #...#...#.#...#.#.#...#.#
            #.#.#.###.###.#.#.###.#.#
            #.#....S#.....#S#...#..S#
            #########################
            """.trimIndent()
        )
    )

    puzzle.execute()
}
