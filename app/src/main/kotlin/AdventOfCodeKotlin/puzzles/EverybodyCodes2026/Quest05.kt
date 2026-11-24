package AdventOfCodeKotlin.puzzles.EverybodyCodes2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle
import AdventOfCodeKotlin.framework.getAsGrid
import AdventOfCodeKotlin.framework.getAsString
import AdventOfCodeKotlin.util.Direction
import AdventOfCodeKotlin.util.Point2d
import java.lang.Math.pow
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.listOf
import kotlin.math.pow

private class Quest05 : EverybodyCodesPuzzle(2026, 5) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
        funcPart3 = ::part3
    }

    fun part1(input: String): String {

        val grid = findLand(input)

        return grid.values.count { it == '#' }.toString()
    }

    private fun findLand(input: String): MutableMap<Point2d, Char> {
        val grid = mutableMapOf<Point2d, Char>()

        val inputs = input.getAsGrid()
        inputs
            .forEachIndexed { y, row ->
                row.forEachIndexed { x, ch ->
                    grid[Point2d(x.toLong(), y.toLong())] = ch
                }
            }

        val start = Point2d(inputs[0].size.toLong() / 2, inputs.size.toLong() / 2)
        grid[start] = '#'

        val queue = mutableSetOf<Point2d>()
        val surrounding = Direction.entries.flatMap { dir ->
            listOf(
                start + dir,
                start + dir + dir.turnRight()
            )
        }
        queue.addAll(surrounding)
        while (queue.isNotEmpty()) {
            val current = queue.first()
            queue.remove(current)

            val surrounding = Direction.entries.flatMap { dir ->
                listOf(
                    current + dir,
                    current + dir + dir.turnRight()
                )
            }
            if (surrounding.count { grid.getOrDefault(it, '0') in listOf('#', '1') } >= 5) {
                grid[current] = '#'

                // add adjacent points to queue
                surrounding.forEach { next ->
                    if (grid.getOrDefault(next, '#') != '#') {
                        queue.add(next)
                    }
                }
            }
        }
        return grid
    }

    fun part2(input: String): String {
        val grid = findLand(input)

        findSand(grid)

        return grid.values.count { it == '=' }.toString()
    }

    private fun findSand(grid: MutableMap<Point2d, Char>) {
        val water = grid.filter { it.value in listOf('1', '0') }
        val queue = mutableSetOf<Point2d>()
        water.forEach { (point, _) ->
            grid[point] = '.'
        }

//        grid.print()

        val land = grid.filter { it.value == '#' }
        land.forEach { (point, _) ->

            val neighboring = Direction.entries.flatMap { dir ->
                listOf(
                    point + dir,
                    point + dir + dir.turnRight()
                )
            }
            if (neighboring.count { grid.getOrDefault(it, '.') == '.' } >= 1) {
                grid[point] = '='
                queue.addAll(neighboring.filter { grid.getOrDefault(it, '.') == '#' })
            }
        }

        while (queue.isNotEmpty()) {
            val current = queue.first()
            queue.remove(current)

            val surrounding = Direction.entries.flatMap { dir ->
                listOf(
                    current + dir,
                    current + dir + dir.turnRight()
                )
            }

            if (surrounding.count { grid.getOrDefault(it, '0') == '=' } >= 5) {
                grid[current] = '='

                // add adjacent points to queue
                surrounding
                    .filter { grid.getOrDefault(it, '0') == '#' }
                    .forEach { next ->
                        queue.add(next)
                    }
            }
        }
    }

    fun part3(input: String): String {
        val grid = findLand(input)
        grid.print()
        findSand(grid)
        grid.print()

        findTrees(grid)
        grid.print()
        return grid.values.count { it == '@' }.toString()
    }

    private fun findTrees(grid: MutableMap<Point2d, Char>) {
        val treePattern = Direction.entries.flatMap { dir ->
            val right90 = dir.turnRight()
            val right180 = right90.turnRight()
            val moves = listOf(
                dir,
                right90,
                right90,
                right180,
                right180
            )
            var current = Point2d(0, 0)
            val result = mutableListOf<Point2d>()
            moves.forEach { move ->
                current += move
                result.add(current)
            }
            result
        }

        val trees = grid
            .filter { it.value == '#' }
            .filter { land ->
                treePattern.all { offset ->
                    val point = land.key + offset
                    grid.getOrDefault(point, '0') == '#'
                }
            }
        trees.forEach { (point, _) ->
            grid[point] = '@'
        }

        repeat(2) {
            val newTrees = grid
                .filter { it.value == '#' }
                .filter { (point, _) ->
                    val surrounding = Direction.entries.flatMap { dir ->
                        listOf(
                            point + dir,
                            point + dir + dir.turnRight()
                        )
                    }
                    surrounding.count { grid.getOrDefault(it, '0') == '@' } >= 4 &&
                            surrounding.count { grid.getOrDefault(it, '0') == '=' } == 0
                }
            newTrees.forEach { (point, _) ->
                grid[point] = '@'
            }
        }
    }
}

private fun MutableMap<Point2d, Char>.print() {
    val minX = this.keys.minOf { it.x }
    val maxX = this.keys.maxOf { it.x }
    val minY = this.keys.minOf { it.y }
    val maxY = this.keys.maxOf { it.y }

    (minY..maxY).forEach { y ->
        (minX..maxX).forEach { x ->
            print(this.getOrDefault(Point2d(x, y), ' '))
        }
        println()
    }
    println()
}

fun main() {
    val puzzle = Quest05()
    puzzle.addExample(
        1, Example(
            "137",
            """
                010100100100001101000
                111101001000001110000
                101111011000101010011
                001000101010000100000
                000110100110011001100
                000001110111111000000
                101100010101011110000
                001101100000001010011
                001001001111010001001
                100011011110011010101
                001100101110010010000
            """.trimIndent()
        )
    )

    puzzle.addExample(
        2, Example(
            "69",
            """
                010100100100001101000
                111101001000001110000
                101111011000101010011
                001000101010000100000
                000110100110011001100
                000001110111111000000
                101100010101011110000
                001101100000001010011
                001001001111010001001
                100011011110011010101
                001100101110010010000
            """.trimIndent()
        )
    )
    puzzle.addExample(
        3, Example(
            "14",
            """
                010100100100001101000
                111101001000001110000
                101111011000101010011
                001000101010000100000
                000110100110011001100
                000001110111111000000
                101100010101011110000
                001101100000001010011
                001001001111010001001
                100011011110011010101
                001100101110010010000
            """.trimIndent()
        )
    )


    puzzle.execute()
}