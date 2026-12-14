package AdventOfCodeKotlin.puzzles.AoC2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.adventofcode.AoCPuzzle
import AdventOfCodeKotlin.framework.getAsString

class Day11 : AoCPuzzle(2026, 11) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
    }

    abstract class Operation {
        abstract fun apply(value: Long): Long
        abstract fun reverse(value: Long): Long
    }

    class AddOperation(val amount: Long) : Operation() {
        override fun apply(value: Long): Long {
            return value + amount
        }

        override fun reverse(value: Long): Long {
            return value - amount
        }
    }

    class SubtractOperation(val amount: Long) : Operation() {
        override fun apply(value: Long): Long {
            return amount - value
        }

        override fun reverse(value: Long): Long {
            return amount - value
        }
    }

    fun parseInput(input: String): List<Pair<Operation, (Long) -> Boolean>> {
        return input.getAsString().map { line ->
            val parts = line.split(" if ")
            val operation = parts[0].split(" ")
            val condition = if (parts.size > 1) parts[1].split(" ") else listOf("", "", "")

            val opFunc: Operation = when (operation[3]) {
                "+" -> AddOperation(operation[4].toLong())
                "-" -> SubtractOperation(operation[2].toLong())
                else -> throw IllegalArgumentException("Unknown operation: ${operation[3]}")
            }

            val condFunc: (Long) -> Boolean = when (condition[1]) {
                ">" -> { a -> a > condition[2].toLong() }
                "<" -> { a -> a < condition[2].toLong() }
                else -> { _ -> true }
            }

            Pair(opFunc, condFunc)
        }
    }

    fun part1(input: String): String {
        val funcs = parseInput(input)
        return calc(2026L, funcs).toString()
    }

    fun calc(acc: Long, funcs: List<Pair<Operation, (Long) -> Boolean>>, startIndex: Int = 0): Long {
        var result = acc
        for (i in startIndex until funcs.size) {
            val (opFunc, condFunc) = funcs[i]
            if (condFunc(result)) {
                result = opFunc.apply(result)
            }
        }
        return result
    }

    fun part2(input: String): String {
        val funcs = parseInput(input)
        var options = setOf(2026L)
        for (i in funcs.indices.reversed()) {
            val (opFunc, condFunc) = funcs[i]
            options = options.flatMap { option ->
                val rev = opFunc.reverse(option)
                val result = listOf(option, rev)
                result.filter {
                    !condFunc(it) || opFunc.apply(it) == option
                }
            }.toSet()
            println("After processing function $i, options: ${options.sorted()}")
        }

        return options
            .filter { calc(it, funcs) == 2026L }
            .size.toString()
    }
}

fun main() {
    val puzzle = Day11()

    puzzle.addExample(
        1, Example(
            "3545",
            """
            acc = acc + 48 if acc < 460
            acc = 1538 - acc
            acc = 2109 - acc if acc > 1055
            acc = acc + 513
            acc = acc + -8 if acc > 1554
            acc = 3937 - acc
            acc = 4773 - acc if acc > 2385
            acc = acc + 1 if acc > 2380
            acc = 4765 - acc if acc < 2382
            acc = acc + -1 if acc < 2384
            acc = 4769 - acc if acc < 2385
            acc = acc + -359
        """.trimIndent()
        )
    )

    puzzle.addExample(
        2, Example(
            "40",
            """
            acc = acc + 48 if acc < 460
            acc = 1538 - acc
            acc = 2109 - acc if acc > 1055
            acc = acc + 513
            acc = acc + -8 if acc > 1554
            acc = 3937 - acc
            acc = 4773 - acc if acc > 2385
            acc = acc + 1 if acc > 2380
            acc = 4765 - acc if acc < 2382
            acc = acc + -1 if acc < 2384
            acc = 4769 - acc if acc < 2385
            acc = acc + -359
        """.trimIndent()
        )
    )


    puzzle.execute()
}
