package AdventOfCodeKotlin.puzzles.AoC2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.adventofcode.AoCPuzzle
import AdventOfCodeKotlin.framework.getAsString
import kotlin.math.ceil
import kotlin.math.sqrt

class Day08 : AoCPuzzle(2026, 8) {
    init {
        funcPart1 = ::part1b
        funcPart2 = ::part2
    }

    fun part1(input: String): String {
        val inputs = input.getAsString().map { it.substringAfter(": ").trim() }
        val seed = inputs[0]
        val passwordStart = inputs[1].toInt()
        val passwordLength = inputs[2].toInt()
        val password = StringBuilder(seed)
        var n = 1
        while (password.length < passwordStart + passwordLength) {
            password.append(password.substring(n - 1, 2 * n - 1).reversed())
            n++
        }
        return password.substring(passwordStart - 1, passwordStart + passwordLength - 1)
    }

    fun stepsToLength(seed: String, length: Long): Pair<Long, Long> {
        val steps = ceil(-.5 + sqrt(.25 + 2 * (length - seed.length))).toLong()
        return Pair(steps, seed.length + steps * (steps + 1) / 2)
    }

    fun previousIndex(length: Long, index: Long, step: Long): Long {
        val distFromEnd = length - index
        return step + distFromEnd
    }

    class Seed(val seed: String) {
        fun previousIndex(index: Long) : Long {
            val steps = ceil(-.5 + sqrt(.25 + 2 * (index - seed.length))).toLong()
            val newLength = seed.length + steps * (steps + 1) / 2
            return steps + newLength - index
        }
    }

    fun part1b(input: String): String {
        return findPassword(input, 0L)
    }

    fun part2(input: String): String {
        return findPassword(input, 100000000000000L)
    }

    private fun findPassword(input: String, offset: Long): String {
        val inputs = input.getAsString().map { it.substringAfter(": ").trim() }
        val seed = inputs[0]
        val passwordStart = inputs[1].toInt()
        val passwordLength = inputs[2].toInt()
        val seedObj = Seed(seed)
        return (0  until passwordLength).map { i ->
            var index = i + passwordStart + offset
            while (index > seed.length) {
                index = seedObj.previousIndex(index)
            }
            seed[index.toInt() - 1]
        }.joinToString("")
    }
}

fun main() {
    val puzzle = Day08()

    puzzle.addExample(1, Example("dceacbed", """
        Seed: abcde
        Password start: 60
        Password length: 8
    """.trimIndent()))

    puzzle.addExample(2, Example("edebcaac", """
        Seed: abcde
        Password start: 60
        Password length: 8
    """.trimIndent()))

    puzzle.execute()
}
