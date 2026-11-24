package AdventOfCodeKotlin.puzzles.EverybodyCodes2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle
import AdventOfCodeKotlin.framework.getAsString
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sqrt

private class Quest01 : EverybodyCodesPuzzle(2026, 1) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
        funcPart3 = ::part3
    }

    fun part1(input: String): String {
        return input.split(",").map { it.toInt() }
            .map { n -> ceil(sqrt(n.toDouble())).pow(2.0).toInt() - n }
            .sum().toString()
    }

    fun part2(input: String): String {
        return input.split(",").map { it.toInt() }
            .map { n -> max(8, (ceil(n.toDouble() / 4) * 4).toInt()) - n }
            .sum().toString()
    }

    fun part3(input: String): String {
        return input.split(",").map { it.toInt() }
            .sumOf { n -> max(8, ceil(sqrt(n.toDouble() + 1)).let { it + (it + 1) % 2 }.pow(2.0).toInt() - 1) - n }.toString()
    }
}

fun main() {
    val puzzle = Quest01()
    puzzle.addExample(
        1, Example(
            "11",
            """
                3,11,12,16,24,25
            """.trimIndent()
        )
    )
    puzzle.addExample(
        2, Example(
            "9",
            """
                3,11,12,16,24,25
            """.trimIndent()
        )
    )

    puzzle.addExample(
        3, Example(
            "61",
            """
                3,11,12,16,24,25
            """.trimIndent()
        )
    )


    puzzle.execute()
}