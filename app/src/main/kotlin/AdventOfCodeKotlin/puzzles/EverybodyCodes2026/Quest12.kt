package AdventOfCodeKotlin.puzzles.EverybodyCodes2026

import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle
import AdventOfCodeKotlin.framework.getAsGrid
import AdventOfCodeKotlin.util.Adjacent
import AdventOfCodeKotlin.util.CardinalDirection
import AdventOfCodeKotlin.util.Graph
import AdventOfCodeKotlin.util.Node
import AdventOfCodeKotlin.util.Point2d
import kotlin.math.min

private class Quest12 : EverybodyCodesPuzzle(2026, 12) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
//        funcPart3 = ::part3
    }

    fun part1(input: String): String {
        val grid = Graph.buildGraph(input.getAsGrid(), ::Node, { c -> c == '#' })
        val corners = grid.keys.filter { loc ->
            (loc + CardinalDirection.NORTH) !in grid && (loc + CardinalDirection.WEST) !in grid
        }
        return corners.sumOf {
            var smallerSideLength = 1L

            while ((it + CardinalDirection.EAST * smallerSideLength) in grid &&
                (it + CardinalDirection.SOUTH * smallerSideLength) in grid) {
                smallerSideLength++
            }

            smallerSideLength
        }.toString()
    }
    fun part2(input: String): String {
        val grid = Graph.buildGraph(input.getAsGrid(), ::Node, { c -> c == '#' })
        val routeTable = Adjacent.buildRouteTable(grid.values.toList())

        val stacks = mutableListOf<List<Node<Char>>>()
        val searched = mutableSetOf<Node<Char>>()
        routeTable.keys.forEach {
            if (it !in searched) {
                stacks.add(routeTable[it]!!.keys.toList())
                searched.addAll(routeTable[it]!!.keys)
            }
        }

        return stacks.sumOf { stack ->
            val minX = stack.minOf { it.loc.x }
            val maxX = stack.maxOf { it.loc.x }
            val minY = stack.minOf { it.loc.y }
            val maxY = stack.maxOf { it.loc.y }

            val corners = listOf(
                Point2d(minX, minY),
                Point2d(maxX, minY),
                Point2d(minX, maxY),
                Point2d(maxX, maxY)
            )

            val missingCorner = corners.firstOrNull { it !in stack.map { it.loc } }
            var l_spell = Long.MAX_VALUE
            if (missingCorner != null) {
                l_spell = stack.count { it.loc.x == missingCorner.x || it.loc.y == missingCorner.y }.toLong()
            }

            minOf((maxX - minX + 1), (maxY - minY + 1), l_spell)
        }.toString()
    }
    fun part3(input: String): String {
        val grid = Graph.buildGraph(input.getAsGrid(), ::Node, { c -> c == '#' })
        val routeTable = Adjacent.buildRouteTable(grid.values.toList())

        val stacks = mutableListOf<List<Node<Char>>>()
        val searched = mutableSetOf<Node<Char>>()
        routeTable.keys.forEach {
            if (it !in searched) {
                stacks.add(routeTable[it]!!.keys.toList())
                searched.addAll(routeTable[it]!!.keys)
            }
        }

        return stacks.sumOf { stack ->
            val minX = stack.minOf { it.loc.x }
            val maxX = stack.maxOf { it.loc.x }
            val minY = stack.minOf { it.loc.y }
            val maxY = stack.maxOf { it.loc.y }

            val corners = listOf(
                Point2d(minX, minY),
                Point2d(maxX, minY),
                Point2d(minX, maxY),
                Point2d(maxX, maxY)
            )

            val missingCorner = corners.firstOrNull { it !in stack.map { it.loc } }
            val options = mutableListOf<Int>()

            if (missingCorner != null) {
                options.add(stack.count { it.loc.x == missingCorner.x || it.loc.y == missingCorner.y })
                options.add((maxX - minX + 1).toInt())
                options.add((maxY - minY + 1).toInt())
            } else if (stacks.size == ((maxY - minY + 1) * (maxX - minX + 1)).toInt()) {
                options.add((maxX - minX + 1).toInt())
                options.add((maxY - minY + 1).toInt())
            } else {
                
            }

            options.min()
        }.toString()
    }
}

fun main() {
    val puzzle = Quest12()
    puzzle.execute()
}
