package AdventOfCodeKotlin.puzzles.AoC2026

import AdventOfCodeKotlin.framework.adventofcode.AoCPuzzle
import AdventOfCodeKotlin.framework.getAsGrid
import AdventOfCodeKotlin.util.CardinalDirection
import AdventOfCodeKotlin.util.Graph
import AdventOfCodeKotlin.util.Node
import AdventOfCodeKotlin.util.Point2d
import kotlin.math.min

class Day03 : AoCPuzzle(2026, 3) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
    }

    fun part1(input: String): String {
        val inputGrid = input.getAsGrid()
        val width = inputGrid[0].size
        val height = inputGrid.size
        val forest = Graph.buildGraph(inputGrid, ::Node, { c ->  c == '#' })
        return forest.keys.sumOf { loc ->
            val dist = min(height - loc.y - 1, width - loc.x - 1)
            (1 .. dist).count { step ->
                val right = CardinalDirection.EAST * step
                val down = CardinalDirection.SOUTH * step
                (loc + right) in forest &&
                        (loc + down) in forest &&
                        (loc + right + down) in forest
            }
        }.toString()
    }

    fun part2(input: String): String {
        val inputGrid = input.getAsGrid()
        val forest = Graph.buildGraph(inputGrid, ::Node, { c ->  c == '#' })
        return forest.keys.sumOf { loc ->
            forest.keys.filter { nextCorner ->
                nextCorner.x > loc.x && nextCorner.y >= loc.y
            }.count { nextCorner ->
                val diff = nextCorner - loc
                val cw90 = Point2d(-diff.y, diff.x)

                (loc + cw90) in forest && (nextCorner + cw90) in forest
            }
        }.toString()
    }
}

fun main() {
    val puzzle = Day03()
    puzzle.execute()
}
