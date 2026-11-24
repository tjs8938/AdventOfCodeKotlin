package AdventOfCodeKotlin.puzzles.EverybodyCodes2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle
import AdventOfCodeKotlin.framework.getAsString

private class Quest02 : EverybodyCodesPuzzle(2026, 2) {
    init {
        funcPart1 = ::part3
        funcPart2 = ::part3
        funcPart3 = ::part3
    }

    fun part1(input: String): String {

        return input.getAsString()
            .sumOf { line ->
                val alloys = mutableSetOf<String>()
                val mappings =
                    line.split(" ")
                        .asSequence()
                        .map {
                            """(\d+)([<>])(\d+)""".toRegex()
                                .matchEntire(it)!!.destructured
                                .let { (a, op, b) ->
                                    alloys.add(a)
                                    alloys.add(b)
                                    if (op == ">") {
                                        a to b
                                    } else {
                                        b to a
                                    }
                                }
                        }
                        .groupingBy { it.first }.eachCount()

                alloys.toList()
                    .sortedByDescending { mappings.getOrDefault(it, 0) }
                    .joinToString("")
                    .toLong()
            }.toString()
    }

    fun part2(input: String): String {
        return input.getAsString()
            .sumOf { line ->
                val alloys = mutableSetOf<String>()
                val mappings =
                    line.split(" ")
                        .asSequence()
                        .map {
                            """(\d+)([<>])(\d+)""".toRegex()
                                .matchEntire(it)!!.destructured
                                .let { (a, op, b) ->
                                    alloys.add(a)
                                    alloys.add(b)
                                    if (op == ">") {
                                        a to b
                                    } else {
                                        b to a
                                    }
                                }
                        }
                        .groupBy { it.first }
                        .mapValues { values -> values.value.map { it.second }.toMutableList() }

                mappings.entries.sortedBy { it.value.size }.zipWithNext()
                    .first { it.first.value.size == it.second.value.size }
                    .let { (a, b) ->
                        if (mappings[a.key]!!.contains(b.key)) {
                            mappings[a.key]!!.addAll(b.value)
                        } else {
                            mappings[b.key]!!.addAll(a.value)
                        }
                    }

                alloys.toList()
                    .sortedByDescending { mappings.getOrDefault(it, emptyList()).size }
                    .joinToString("")
                    .toLong()
            }.toString()
    }

    fun part3(input: String): String {
        return input.getAsString()
            .sumOf { line ->
                val mappings =
                    line.split(" ")
                        .asSequence()
                        .map {
                            """(\d+)([<>])(\d+)""".toRegex()
                                .matchEntire(it)!!.destructured
                                .let { (a, op, b) ->
                                    if (op == ">") {
                                        a to b
                                    } else {
                                        b to a
                                    }
                                }
                        }
                        .groupBy { it.first }
                        .mapValues { values -> values.value.map { it.second }.toMutableList() }

                val order = mutableListOf<String>()
                findPath(order, mappings.keys, mappings)

                order.joinToString("")
                    .toLong()
            }.toString()
    }

    private fun findPath(
        order: MutableList<String>,
        keys: Collection<String>,
        mappings: Map<String, MutableList<String>>
    ) : Boolean {
        if (order.size == mappings.size + 1) {
            return true
        }

        if (keys.isEmpty()) {
            return false
        }

        keys.forEach { key ->
            order.add(key)
            val result = findPath(order, mappings.getOrDefault(key, emptyList()), mappings)
            if (result) {
                return true
            } else {
                order.remove(key)
            }
        }

        return false
    }
}

fun main() {
    val puzzle = Quest02()
    puzzle.addExample(
        1, Example(
            "122157",
            """
                4<3 2<5 3>1 1>2 1<5 4<1 3>2 4<2 3>5 4<5
                4>1 2>1 3>2 1<5 4>5 2<5 3>1 4>3 2<4 5<3
                5>1 5>2 4>1 2<4 3>2 3<4 1>2 3>5 1<3 4>5
            """.trimIndent()
        )
    )
    puzzle.addExample(
        2, Example(
            "122157",
            """
                2<5 3>1 1>2 1<5 4<1 3>2 4<2 3>5 4<5
                2>1 3>2 1<5 4>5 2<5 3>1 4>3 2<4 5<3
                5>1 5>2 4>1 3>2 3<4 1>2 3>5 1<3 4>5
            """.trimIndent()
        )
    )

    puzzle.addExample(
        3, Example(
            "122157",
            """
                3>1 1>2 1<5 4<2 3>5
                2>1 2<5 3>1 4>3 2<4 5<3
                5>1 3<4 1>2 3>5
            """.trimIndent()
        )
    )
//
//    puzzle.addExample(
//        3, Example(
//            "61",
//            """
//                3,11,12,16,24,25
//            """.trimIndent()
//        )
//    )


    puzzle.execute()
}