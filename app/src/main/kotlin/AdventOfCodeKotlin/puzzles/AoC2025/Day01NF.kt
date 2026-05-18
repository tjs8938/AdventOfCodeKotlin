package AdventOfCodeKotlin.puzzles.AoC2025

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.adventofcode.AoCPuzzle
import AdventOfCodeKotlin.framework.getAsString
import AdventOfCodeKotlin.oldframework.ExamplePuzzle
import AdventOfCodeKotlin.oldframework.PuzzleInputProvider
import AdventOfCodeKotlin.oldframework.Runner
import kotlin.math.abs


class Day01NF : AoCPuzzle(2025, 1) {

    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
    }

        fun part1(input: String): String? {
            var position = 50
            var zeroCount = 0
            input.getAsString().forEach {
                val direction = it[0]
                val distance = it.substring(1).toInt()
                position += if (direction == 'L') {
                    -distance
                } else {
                    distance
                }
                position = position.mod(100)
                if (position == 0) {
                    zeroCount++
                }
            }
            return zeroCount.toString()
        }

        fun part2(input: String): String? {
            var position = 50
            var zeroCount = 0
            input.getAsString().forEach {
                val direction = it[0]
                val distance = it.substring(1).toInt()
                val lastPosition = position
                position += if (direction == 'L') {
                    -distance
                } else {
                    distance
                }
                if ((lastPosition > 0 && position < 0) || (lastPosition < 0 && position > 0) || (position == 0)) {
                    zeroCount++
                }
                zeroCount += abs(position / 100)
                position = position.mod(100)

            }
            return zeroCount.toString()
        }
}


fun main() {
    val puzzle = Day01NF()

    puzzle.addExample(1, Example("3",
        """
            L68
            L30
            R48
            L5
            R60
            L55
            L1
            L99
            R14
            L82
        """.trimIndent()))

    puzzle.addExample(2, Example("6",
        """
            L68
            L30
            R48
            L5
            R60
            L55
            L1
            L99
            R14
            L82
        """.trimIndent()))
    Day01NF().execute()
}