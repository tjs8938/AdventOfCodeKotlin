package AdventOfCodeKotlin.puzzles.AoC2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.adventofcode.AoCPuzzle

class Day05 : AoCPuzzle(2026, 5) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
    }

    class Append(val arg: Int) : (Int) -> Int {
        constructor(str: String) : this(str.toInt()) {
        }
        override fun invoke(p1: Int): Int {
            return p1 * 10 + arg
        }
    }

    class Multiply(val arg: Int) : (Int) -> Int {
        constructor(str: String) : this(str.drop(1).toInt()) {
        }
        override fun invoke(p1: Int): Int {
            return p1 * arg
        }
    }

    class Divide(val arg: Int) : (Int) -> Int {
        constructor(str: String) : this(str.drop(1).toInt()) {
        }
        override fun invoke(p1: Int): Int {
            return p1 / arg
        }
    }

    class Replace(val a: Int, val b: Int) : (Int) -> Int {
        constructor(str: String) : this(str[0].toString().toInt(), str[3].toString().toInt()) {
        }
        override fun invoke(p1: Int): Int {
            return p1.toString().replace(a.toString(), b.toString()).toInt()
        }
    }

    class Octal : (Int) -> Int {
        constructor(str: String) {}
        override fun invoke(p1: Int): Int {
            return p1.toString(8).toInt()
        }
    }

    class Backspace : (Int) -> Int {

        constructor(str: String) {}
        override fun invoke(p1: Int): Int {
            return p1.toString().dropLast(1).toIntOrNull() ?: 0
        }
    }

    val operations = listOf<Pair<(String) -> Boolean, (String) -> ((Int) -> Int)>>(
        {str: String -> str == "bksp"} to ::Backspace,
        {str: String -> str == "oct"} to ::Octal,
        {str: String -> str.length == 1} to ::Append,
        {str: String -> str.startsWith("*")} to ::Multiply,
        {str: String -> str.startsWith("/")} to ::Divide,
        {str: String -> str.contains("->")} to ::Replace
    )

    fun part1(input: String): String {
        val allTimes = mutableSetOf(0)
        var stepTimes = setOf(0)
        val operations = input.split(" ")
            .map { it.drop(1).dropLast(1) }
            .map { opStr ->
            val op = operations.first { it.first(opStr) }.second(opStr)
            op
        }
        repeat(3) {
            stepTimes = stepTimes.flatMap { time ->
                operations.map { op -> op(time) }
            }.toSet()
            allTimes.addAll(stepTimes)
        }

        return allTimes.sum().toString()
    }

    fun part2(input: String): String {
        val allTimes = mutableSetOf(0)
        var stepTimes = setOf(0)
        val operations = input.split(" ")
            .map { it.drop(1).dropLast(1) }
            .map { opStr ->
                val op = operations.first { it.first(opStr) }.second(opStr)
                op
            }
        while (stepTimes.isNotEmpty()) {
            stepTimes = allTimes.flatMap { time ->
                operations.map { op -> op(time) }
            }
                .filter { it < 10000 && it !in allTimes }
                .toSet()
            allTimes.addAll(stepTimes)
        }

        return allTimes.sumOf { it.toLong() }.toString()
    }
}

fun main() {
    val puzzle = Day05()

    puzzle.addExample(
        1, Example(
            "4268",
            """
            [9] [*9] [/2] [1->9] [oct] [bksp]
        """.trimIndent()
        )
    )
    puzzle.execute()
}
