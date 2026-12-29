package AdventOfCodeKotlin.puzzles.AoC2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.adventofcode.AoCPuzzle
import AdventOfCodeKotlin.framework.getAsGrid
import AdventOfCodeKotlin.util.Adjacent
import AdventOfCodeKotlin.util.CardinalDirection
import AdventOfCodeKotlin.util.Direction
import AdventOfCodeKotlin.util.Graph
import AdventOfCodeKotlin.util.Node
import AdventOfCodeKotlin.util.Point2d
import java.time.Instant
import java.util.PriorityQueue
import kotlin.math.abs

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

    class RobotState(val locs: List<Point2d>, val targets: List<Point2d>) : Comparable<RobotState> {

        var steps = 0
        var previous: RobotState? = null

//        constructor(dir: Direction, previous: RobotState) : this(previous.locs, previous.targets) {
//            this.previous = previous
//            this.steps = previous.steps + 1
//
//            val newLocations = next.locs.map {
//                if (it + dir in graph.keys) it + dir else it
//            }
//        }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is RobotState) return false

            if (locs != other.locs) return false

            return true
        }

        override fun hashCode(): Int {
            return locs.hashCode()
        }

        fun minStepCount(): Long {
            return locs.zip(targets).maxOf { (loc, target) ->
                abs(loc.x - target.x) + abs(loc.y - target.y)
            } + steps
        }

        override fun compareTo(other: RobotState): Int {
            return minStepCount().compareTo(other.minStepCount())
        }

        fun finished(): Boolean {
            return locs == targets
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

        val queue = PriorityQueue<RobotState>()
        val firstRobotState = RobotState(robots, shelters)
        val previous = mutableMapOf(firstRobotState to 0).withDefault { Int.MAX_VALUE }
        queue.add(firstRobotState)

        while (queue.isNotEmpty()) {
            val next = queue.poll()
            CardinalDirection.NORTH.entries().forEach { dir ->
                val newLocations = next.locs.map {
                    if (it + dir in graph.keys) it + dir else it
                }
                val newState = RobotState(newLocations, shelters)

                newState.steps = next.steps + 1
                if (newState.finished()) {
                    previous[newState] = minOf(previous.getValue(newState), newState.steps)
                    queue.removeIf { it.minStepCount() >= newState.minStepCount() }
                }
                if (newState.steps < previous.getValue(newState)) {
                    queue.add(newState)
                    previous[newState] = newState.steps
                }
            }
        }

        val complete = RobotState(shelters, shelters)
        val minSteps = previous.getValue(complete)
        println("Min steps: $minSteps")
        return minSteps.toLong()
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
