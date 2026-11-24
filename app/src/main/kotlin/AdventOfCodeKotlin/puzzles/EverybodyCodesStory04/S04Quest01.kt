package AdventOfCodeKotlin.puzzles.EverybodyCodes2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle
import AdventOfCodeKotlin.framework.getAsString
import kotlin.math.min

private class S04Quest01 : EverybodyCodesPuzzle(4, 1) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
        funcPart3 = ::part3
    }

    fun part1(input: String): String {
        return input.getAsString()
            .map { it.split(",").map { it.toInt() } }
            .sumOf { seq ->
                val visited = mutableSetOf<Long>()
                visited.add(0)
                var current = 0L
                seq.forEach { jump ->
                    val back = current - jump
                    if (back >= 0 && back !in visited) {
                        current = back
                    } else {
                        current += jump
                    }
                    visited.add(current)
                }
                current
            }.toString()
    }

    fun part2(input: String): String {
        return input.getAsString()
            .map { it.split(",").map { it.toInt() } }
            .sumOf { seq ->
                val visited = mutableSetOf<Long>()
                visited.add(0)
                var current = 0L
                seq.forEach { jump ->
                    val back = current - jump
                    if (back >= 0 && back !in visited) {
                        current = back
                    } else {
                        current += jump
                        while (current in visited) {
                            current++
                        }
                    }
                    visited.add(current)
                }
                current
            }.toString()
    }

    fun part3(input: String): String {
        return input.getAsString()
            .map { it.split(",").map { it.toInt() } }
            .sumOf { seq ->
                val visited = mutableSetOf<Long>()
                val ranges = mapOf(true to mutableListOf(), false to mutableListOf<Pair<Long, Long>>())
                visited.add(0)
                var current = 0L
                var top = false
                seq.forEach { jump ->
                    val bounds = ranges[top]!!.filter { it.first < current && it.second > current }.minByOrNull { it.second - it.first }
                    val prev = current
                    val back = current - jump
                    if (back > (bounds?.first ?: 0) && back !in visited && !crossesAnyLoop(current, back, ranges[top]!!)) {
                        current = back
                    } else {
                        current += jump
                        val max = bounds?.second ?: Long.MAX_VALUE
                        while (current in visited || crossesAnyLoop(prev, current, ranges[top]!!) || current >= max) {
                            if (current >= max) {
                                current = prev
                                return@forEach
                            }
                            current++

                        }
                    }
                    visited.add(current)
                    ranges[top]!!.add(min(prev, current) to maxOf(prev, current))
                    top = !top
                }
                current
            }.toString()
    }

    fun crossesAnyLoop(current: Long, target: Long, ranges: List<Pair<Long, Long>>) : Boolean {
        val inside = ranges.filter { it.first < target && it.second > target }
        return inside.any { it.first > current ||  it.second < current }
    }
}

fun main() {
    val puzzle = S04Quest01()
    puzzle.addExample(
        1, Example(
            "34",
            """
                1,1,1,1,1
                5,1,2,3,4,5,1,2,3,4
                2,1,1,2,1,1,2,1,1,2,1,1
                5,1,2,1,2,7,1,2,1,2,7,1,2,1,2
            """.trimIndent()
        )
    )

    puzzle.addExample(
        3, Example(
            "35",
            """
                5,3,1,1
                5,3,1,1,5,1,1,3,4,8,1,1
                5,3,1,1,5,1,1,3,4,8,2,1
                10,9,9,8,8,7,7,6,6,5,5,4,4,3,3,2,2,1
            """.trimIndent()
        )
    )


    puzzle.execute()
}