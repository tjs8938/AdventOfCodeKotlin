package AdventOfCodeKotlin.puzzles.EverybodyCodes2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle

private class Quest10 : EverybodyCodesPuzzle(2026, 10) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
        funcPart3 = ::part3
    }

    fun part1(input: String): String = TODO("Implement part 1")
    fun part2(input: String): String = TODO("Implement part 2")
    fun part3(input: String): String = TODO("Implement part 3")
}

fun main() {
    val puzzle = Quest10()


    puzzle.addExample(1, Example("29",
        """
            ###########
            #####.#####
            ###.....###
            ##.......##
            ##.>>.<<.##
            #v...>...v#
            ##...v...##
            ##.......##
            ###.....###
            #####.#####
            ###########
        """.trimIndent()))
    puzzle.execute()
}
