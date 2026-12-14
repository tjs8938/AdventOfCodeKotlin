package AdventOfCodeKotlin.puzzles.AoC2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.adventofcode.AoCPuzzle
import AdventOfCodeKotlin.framework.getAsGrid
import AdventOfCodeKotlin.util.CardinalDirection
import AdventOfCodeKotlin.util.Combinatorics
import AdventOfCodeKotlin.util.Point2d

class Day09 : AoCPuzzle(2026, 9) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
    }

    val traceCosts = mapOf(
        'F' to 5,
        '7' to 7,
        'J' to 13,
        'L' to 11,
        '-' to 3,
        '|' to 2,
        '.' to 0
    )

    val connectionOptions = mapOf(
        CardinalDirection.NORTH to listOf('.', 'F', '7', '|'),
        CardinalDirection.SOUTH to listOf('.', 'J', 'L', '|'),
        CardinalDirection.EAST to listOf('.', '7', 'J', '-'),
        CardinalDirection.WEST to listOf('.', 'F', 'L', '-')
    )

    val connectionPairs = mapOf(
        setOf(CardinalDirection.NORTH, CardinalDirection.EAST) to 'L',
        setOf(CardinalDirection.NORTH, CardinalDirection.WEST) to 'J',
        setOf(CardinalDirection.NORTH, CardinalDirection.SOUTH) to '|',
        setOf(CardinalDirection.SOUTH, CardinalDirection.EAST) to 'F',
        setOf(CardinalDirection.SOUTH, CardinalDirection.WEST) to '7',
        setOf(CardinalDirection.EAST, CardinalDirection.WEST) to '-'
    )

    fun part1(input: String): String {
        val traces = parseInput(input)

        var damaged = traces.filter { (_, c) -> c == '.' }.keys.toMutableSet()
        var progress = true
        while (damaged.isNotEmpty() && progress) {
            progress = false
            damaged.forEach { loc ->
                var connections = Combinatorics.combinations(CardinalDirection.NORTH.entries(), 2)
                    .mapNotNull { (dir1, dir2) ->
                        val c1 = traces[loc + dir1]
                        val c2 = traces[loc + dir2]

                        if (c1 != null && c2 != null &&
                            connectionOptions[dir1]!!.contains(c1) &&
                            connectionOptions[dir2]!!.contains(c2)) {

                            connectionPairs[setOf(dir1, dir2)]!! to (c1 != '.' && c2 != '.')
                        } else {
                            null
                        }
                    }

                if (connections.size == 1) {
                    traces[loc] = connections.first().first
                    progress = true
                }
                connections = connections.filter { it.second }
                if (connections.size == 1) {
                    traces[loc] = connections.first().first
                    progress = true
                }
            }

            damaged = traces.filter { (_, c) -> c == '.' }.keys.toMutableSet()
        }

        return traces.map { (loc, c) -> traceCosts[c]!! * (1 + loc.y + (loc.x * 1000)) }.sum().toString()
    }

    private fun parseInput(input: String): MutableMap<Point2d, Char> {
        val traces = mutableMapOf<Point2d, Char>()
        input.getAsGrid().forEachIndexed { y, row ->
            row.forEachIndexed { x, c ->
                if (c != '#') {
                    traces[Point2d(x, y)] = c
                }
            }
        }
        return traces
    }

    class TraceMover(val traces: Map<Point2d, Char>) {

        fun findDamagedTrace(start: Point2d, dir: CardinalDirection) : Point2d {
            // Based on the current direction and the type of pipe I'm currently "on", which direction should I go next
            val turns = mapOf(
                CardinalDirection.SOUTH to mapOf('|' to CardinalDirection.SOUTH, 'J' to CardinalDirection.WEST, 'L' to CardinalDirection.EAST),
                CardinalDirection.NORTH to mapOf('|' to CardinalDirection.NORTH, '7' to CardinalDirection.WEST, 'F' to CardinalDirection.EAST),
                CardinalDirection.EAST to mapOf('-' to CardinalDirection.EAST, 'J' to CardinalDirection.NORTH, '7' to CardinalDirection.SOUTH),
                CardinalDirection.WEST to mapOf('-' to CardinalDirection.WEST, 'L' to CardinalDirection.NORTH, 'F' to CardinalDirection.SOUTH)
            )
            var loc = start
            var d = dir
            while (loc in traces.keys && traces[loc] != '.') {
                val c = traces[loc]!!
                d = turns[d]?.get(c) ?: throw IllegalStateException("No turn for $d on $c at $loc")
                loc += d
            }
            return loc
        }
    }

    fun part2(input: String): String {
        val traces = parseInput(input)

        var damaged = traces.filter { (_, c) -> c == '.' }.keys.toMutableSet()
        var progress = true
        while (damaged.isNotEmpty() && progress) {
            progress = false
            damaged.forEach { loc ->
                var connections = Combinatorics.combinations(CardinalDirection.NORTH.entries(), 2)
                    .mapNotNull { (dir1, dir2) ->
                        val c1 = traces[loc + dir1]
                        val c2 = traces[loc + dir2]

                        if (c1 != null && c2 != null &&
                            connectionOptions[dir1]!!.contains(c1) &&
                            connectionOptions[dir2]!!.contains(c2)) {

                            connectionPairs[setOf(dir1, dir2)]!! to (c1 != '.' && c2 != '.')
                        } else {
                            null
                        }
                    }

                if (connections.size == 1) {
                    traces[loc] = connections.first().first
                    progress = true
                }
                connections = connections.filter { it.second }
                if (connections.size == 1) {
                    traces[loc] = connections.first().first
                    progress = true
                }
            }

            damaged = traces.filter { (_, c) -> c == '.' }.keys.toMutableSet()
        }

        return traces.map { (loc, c) -> traceCosts[c]!! * (1 + loc.y + (loc.x * 1000)) }.sum().toString()
    }
}

fun main() {
    val puzzle = Day09()

    puzzle.addExample(
        1, Example(
            "50104",
            """
                F-7
                |#|
                L-J
            """.trimIndent()
        )
    )

    puzzle.addExample(
        1, Example(
            "1853455",
            """
                ..........
                .|.F..|...
                ..|....-..
                ...L.F-..J
                L...#...-.
                .....-...|
                ..7#L..|..
                |.........
                ..||..-.-.
                ..........
            """.trimIndent()
        )
    )

    puzzle.execute()
}
