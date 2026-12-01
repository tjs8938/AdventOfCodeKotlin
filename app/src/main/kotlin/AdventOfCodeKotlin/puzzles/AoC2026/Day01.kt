package AdventOfCodeKotlin.puzzles.AoC2026

import AdventOfCodeKotlin.framework.adventofcode.AoCPuzzle
import AdventOfCodeKotlin.framework.getAsInt

class Day01 : AoCPuzzle(2026, 1) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
    }

    fun part1(input: String) : String {
        return input.getAsInt()
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key }
            .reduce { acc, entry -> acc * entry }
            .toString()
    }

    fun part2(input: String) : String {
        return input.getAsInt()
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedBy { it.value }
            .take(3)
            .map { it.key }
            .reduce { acc, entry -> acc * entry }
            .toString()
    }

}

fun main() {
    val puzzle = Day01()
    puzzle.execute()
}
