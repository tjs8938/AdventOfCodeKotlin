package AdventOfCodeKotlin.puzzles.AoC2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.adventofcode.AoCPuzzle
import AdventOfCodeKotlin.framework.getAsString

class Day04 : AoCPuzzle(2026, 4) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
    }

    fun instLength(label: String): Int {
        val inst = (1..label.length).first { l ->
            val instruction = label.substring(0, l).toMutableList()
            label.substring(l).forEachIndexed { index, ch ->
                val compare = instruction[index % instruction.size]
                if (ch == '?') {
                    // do nothing
                } else if (compare == '?') {
                    instruction[index % instruction.size] = ch
                } else if (compare != ch) {
                    return@first false
                }
            }
            true
        }
        return inst
    }

    fun part1(input: String): String {
        return input.getAsString().sumOf { instLength(it) }.toString()
    }

    fun part2(input: String): String {
        val singleLine = input.replace("\n", "")
        return instLength(singleLine).toString()
    }
}

fun main() {
    val puzzle = Day04()

    puzzle.addExample(
        1, Example(
            "16",
            """
            rgbrgbrgbr
            ?rv
            o??v???y
            ??bg?v??
            ??b?????
            ???
        """.trimIndent()
        )
    )

    puzzle.execute()
}
