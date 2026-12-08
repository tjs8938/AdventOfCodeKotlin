package AdventOfCodeKotlin.puzzles.AoC2026

import AdventOfCodeKotlin.framework.adventofcode.AoCPuzzle

class Day02 : AoCPuzzle(2026, 2) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
    }

    fun part1(input: String): String {
        return travel(input)
    }

    private fun travel(input: String): String {
        val indexes = "roygbv".toList()
        val program = input.toList()
        var distance = 0
        var prev = 0
        program.forEach { c ->
            val index = indexes.indexOf(c)
            val step = if (index == prev) {
                6
            } else {
                (index - prev).mod(6)
            }
            distance += step
            prev = index
        }
        return distance.toString()
    }

    fun part2(input: String): String {
        val order = "oygbvr".toList()
        val program = input.toList().sortedByDescending { order.indexOf(it) }
        return travel(program.joinToString(""))
    }
}

fun main() {
    val puzzle = Day02()
    puzzle.execute()
}
