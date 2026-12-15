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
        abstract fun apply(value: Pair<Long, Long>): Pair<Long, Long>
        abstract fun reverse(value: Long): Long
        abstract fun reverse(value: Pair<Long, Long>): Pair<Long, Long>
    }

    class AddOperation(val amount: Long) : Operation() {
        override fun apply(value: Long): Long {
            return value + amount
        }

        override fun reverse(value: Long): Long {
            return value - amount
        }

        override fun apply(value: Pair<Long, Long>): Pair<Long, Long> {
            return Pair(value.first + amount, value.second + amount)
        }

        override fun reverse(value: Pair<Long, Long>): Pair<Long, Long> {
            return Pair(value.first - amount, value.second - amount)
        }
    }

    class SubtractOperation(val amount: Long) : Operation() {
        override fun apply(value: Long): Long {
            return amount - value
        }

        override fun reverse(value: Long): Long {
            return amount - value
        }

        override fun apply(value: Pair<Long, Long>): Pair<Long, Long> {
            return Pair(amount - value.second + 1, amount - value.first + 1)
        }

        override fun reverse(value: Pair<Long, Long>): Pair<Long, Long> {
            return Pair(amount - value.second + 1, amount - value.first + 1)
        }
    }

    abstract class AccCondition {
        abstract fun test(value: Long): Boolean
        abstract fun filterAppliesToRange(value: Pair<Long, Long>): Pair<Long, Long>?
        abstract fun filterNotAppliesToRange(value: Pair<Long, Long>): Pair<Long, Long>?
    }

    class GreaterThanCondition(val threshold: Long) : AccCondition() {
        override fun test(value: Long): Boolean {
            return value > threshold
        }

        override fun filterAppliesToRange(value: Pair<Long, Long>): Pair<Long, Long>? {
            return if (value.second - 1 > threshold) {
                Pair(maxOf(value.first, threshold + 1), value.second)
            } else {
                null
            }
        }

        override fun filterNotAppliesToRange(value: Pair<Long, Long>): Pair<Long, Long>? {
            return if (value.first <= threshold) {
                Pair(value.first, minOf(value.second, threshold + 1))
            } else {
                null
            }
        }
    }

    class LessThanCondition(val threshold: Long) : AccCondition() {
        override fun test(value: Long): Boolean {
            return value < threshold
        }

        override fun filterAppliesToRange(value: Pair<Long, Long>): Pair<Long, Long>? {
            return if (value.first < threshold) {
                Pair(value.first, minOf(value.second, threshold))
            } else {
                null
            }
        }

        override fun filterNotAppliesToRange(value: Pair<Long, Long>): Pair<Long, Long>? {
            return if (value.second > threshold) {
                Pair(maxOf(value.first, threshold), value.second)
            } else {
                null
            }
        }
    }

    class AlwaysTrueCondition() : AccCondition() {
        override fun test(value: Long): Boolean {
            return true
        }

        override fun filterAppliesToRange(value: Pair<Long, Long>): Pair<Long, Long> {
            return value
        }

        override fun filterNotAppliesToRange(value: Pair<Long, Long>): Pair<Long, Long>? {
            return null
        }
    }

    fun parseInput(input: String): List<Pair<Operation, AccCondition>> {
        return input.getAsString().map { line ->
            val parts = line.split(" if ")
            val operation = parts[0].split(" ")
            val condition = if (parts.size > 1) parts[1].split(" ") else listOf("", "", "")

            val opFunc: Operation = when (operation[3]) {
                "+" -> AddOperation(operation[4].toLong())
                "-" -> SubtractOperation(operation[2].toLong())
                else -> throw IllegalArgumentException("Unknown operation: ${operation[3]}")
            }

            val condFunc: AccCondition = when (condition[1]) {
                ">" -> GreaterThanCondition(condition[2].toLong())
                "<" -> LessThanCondition(condition[2].toLong())
                else -> AlwaysTrueCondition()
            }

            Pair(opFunc, condFunc)
        }
    }

    fun part1(input: String): String {
        val funcs = parseInput(input)
        return calc(2026L, funcs).toString()
    }

    fun calc(acc: Long, funcs: List<Pair<Operation, AccCondition>>, startIndex: Int = 0): Long {
        var result = acc
        for (i in startIndex until funcs.size) {
            val (opFunc, condFunc) = funcs[i]
            if (condFunc.test(result)) {
                result = opFunc.apply(result)
            }
        }
        return result
    }

    fun part2(input: String): String {
        val funcs = parseInput(input)
        var options = listOf(2026L to 2027L)
        for (i in funcs.indices.reversed()) {
            val (opFunc, condFunc) = funcs[i]
            val optionsList = mutableListOf<Pair<Long, Long>>()
            options.flatMap { option ->
                val newOptions = mutableListOf<Pair<Long, Long>>()
                condFunc.filterNotAppliesToRange(option)?.let { newOptions.add(it) }
                val reversed = opFunc.reverse(option)
                condFunc.filterAppliesToRange(reversed)?.let { newOptions.add(it) }
                newOptions
            }
                .sortedBy { it.first }
                .forEach { newOption ->

                if (optionsList.isNotEmpty() && newOption.first <= optionsList.last().second) {
                    val oldLast = optionsList.removeLast()
                    optionsList.add(oldLast.first to maxOf(oldLast.second, newOption.second))
                } else {
                    optionsList.add(newOption)
                }
            }
            options = optionsList
        }

        return options
            .sumOf { it.second - it.first }
            .toString()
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
