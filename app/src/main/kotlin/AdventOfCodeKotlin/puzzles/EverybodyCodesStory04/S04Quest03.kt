package AdventOfCodeKotlin.puzzles.EverybodyCodes2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle
import AdventOfCodeKotlin.framework.getAsString
import AdventOfCodeKotlin.util.Direction
import kotlin.math.max
import kotlin.math.min
import kotlin.system.exitProcess

private class S04Quest03 : EverybodyCodesPuzzle(4, 3) {
    init {
//        funcPart1 = ::part1
        funcPart2 = ::part3
        funcPart3 = ::part3
    }

    fun part1(input: String): String {
        val inputs = input.getAsString()
        val width = inputs[0].split("=")[1].toInt()
        val height = inputs[1].split("=")[1].toInt()
        val horizontalOffsets = inputs[2].split("=")[1].toList().map { it.code - 48 }
        val verticalOffsets = inputs[3].split("=")[1].toList().map { it.code - 48 }

        var counter = 0

        (0 until width).forEach { x ->
            (0 until height).forEach { y ->
                if (horizontalOffsets[y % horizontalOffsets.size] == horizontalOffsets[(y + 1) % horizontalOffsets.size] &&
                    verticalOffsets[x % verticalOffsets.size] == (y % 2) &&
                    verticalOffsets[x % verticalOffsets.size] == verticalOffsets[(x + 1) % verticalOffsets.size] &&
                    horizontalOffsets[y % horizontalOffsets.size] == (x % 2)) {
                    counter++
                }
            }
        }

        return counter.toString()
    }

    fun part2(input: String): String {
        val inputs = input.getAsString()
        val width = inputs[0].split("=")[1].toInt()
        val height = inputs[1].split("=")[1].toInt()
        val horizontalOffsets = inputs[2].split("=")[1].toList().map { it.code - 48 }
        val verticalOffsets = inputs[3].split("=")[1].toList().map { it.code - 48 }

        val counters = countShadedSquares(width, height, horizontalOffsets, verticalOffsets)

//        colorPattern.forEach { row ->
//            println(row.map { if (it) "1" else "0" }.joinToString(""))
//        }

        return max(counters[false]!!, counters[true]!!).toString()
    }

    private fun countShadedSquares(
        width: Int,
        height: Int,
        horizontalOffsets: List<Int>,
        verticalOffsets: List<Int>
    ): MutableMap<Boolean, Int> {
        val counters = mutableMapOf(false to 0, true to 0)
        val colorPattern = mutableListOf<MutableList<Boolean>>()

        (0 until width).forEach { x ->
            (0 until height).forEach { y ->

                val horizontalLineDrawn = horizontalOffsets[y % horizontalOffsets.size] == (x % 2)
                val verticalLineDrawn = verticalOffsets[x % verticalOffsets.size] == (y % 2)

                if (colorPattern.size <= y) {
                    colorPattern.add(mutableListOf())
                }

                val parity = if (x == 0 && y == 0) {
                    true
                } else if (x == 0) {
                    if (horizontalLineDrawn) {
                        !colorPattern[y - 1][x]
                    } else {
                        colorPattern[y - 1][x]
                    }
                } else {
                    if (verticalLineDrawn) {
                        !colorPattern[y][x - 1]
                    } else {
                        colorPattern[y][x - 1]
                    }
                }
                colorPattern[y].add(parity)

                if (horizontalOffsets[y % horizontalOffsets.size] == horizontalOffsets[(y + 1) % horizontalOffsets.size] &&
                    verticalOffsets[x % verticalOffsets.size] == verticalOffsets[(x + 1) % verticalOffsets.size] &&
                    verticalLineDrawn && horizontalLineDrawn
                ) {

                    counters[parity] = counters[parity]!! + 1
                }
            }
        }
        return counters
    }

    fun part3(input: String): String {
        val inputs = input.getAsString()
        val width = inputs[0].split("=")[1].toInt()
        val height = inputs[1].split("=")[1].toInt()
        val horizontalOffsets = inputs[2].split("=")[1].toList().map { it.code - 48 }
        val verticalOffsets = inputs[3].split("=")[1].toList().map { it.code - 48 }

        val mainBlock = countShadedSquares(min(width, verticalOffsets.size * 2),
            min(height, horizontalOffsets.size * 2),
            horizontalOffsets, verticalOffsets)

        val bottomBlock = countShadedSquares(min(width, verticalOffsets.size * 2),
            height % (horizontalOffsets.size * 2),
            horizontalOffsets, verticalOffsets)

        val sideBlock = countShadedSquares(width % (verticalOffsets.size * 2),
            min(height, horizontalOffsets.size * 2),
            horizontalOffsets, verticalOffsets)

        val lastCorner = countShadedSquares(width % (verticalOffsets.size * 2),
            height % (horizontalOffsets.size * 2),
            horizontalOffsets, verticalOffsets)

        val counters = mutableMapOf(false to 0L, true to 0L)
        addBlock(counters, mainBlock, (height / (horizontalOffsets.size * 2)).toLong() * (width / (verticalOffsets.size * 2)))
        addBlock(counters, bottomBlock, (width / (verticalOffsets.size * 2)).toLong())
        addBlock(counters, sideBlock, (height / (horizontalOffsets.size * 2)).toLong())
        addBlock(counters, lastCorner, 1)

        return max(counters[false]!!, counters[true]!!).toString()
    }

    private fun addBlock(
        counters: MutableMap<Boolean, Long>,
        block: MutableMap<Boolean, Int>,
        numBlocks: Long
    ) {
        counters[false] = counters[false]!! + block[false]!! * numBlocks
        counters[true] = counters[true]!! + block[true]!! * numBlocks
    }
}

fun main() {
    val puzzle = S04Quest03()
    puzzle.addExample(1, Example(
        "8",
        """
            width=8
            height=4
            horizontal-offsets=00
            vertical-offsets=000
        """.trimIndent()
    ))
    puzzle.addExample(1, Example(
        "6",
        """
            width=7
            height=3
            horizontal-offsets=11
            vertical-offsets=00
        """.trimIndent()
    ))
    puzzle.addExample(1, Example(
        "27",
        """
            width=30
            height=10
            horizontal-offsets=10011
            vertical-offsets=11011
        """.trimIndent()
    ))

    puzzle.addExample(2, Example(
        "4",
        """
            width=3
            height=3
            horizontal-offsets=00
            vertical-offsets=000
        """.trimIndent()
    ))

    puzzle.addExample(2, Example(
        "15",
        """
            width=30
            height=10
            horizontal-offsets=10011
            vertical-offsets=11011
        """.trimIndent()
    ))

    puzzle.execute()
}