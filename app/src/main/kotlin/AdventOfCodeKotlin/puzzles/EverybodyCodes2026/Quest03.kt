package AdventOfCodeKotlin.puzzles.EverybodyCodes2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle
import AdventOfCodeKotlin.framework.getAsString
import java.lang.Math.pow
import kotlin.math.pow

private class Quest03 : EverybodyCodesPuzzle(2026, 3) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
        funcPart3 = ::part3
    }

    fun part1(input: String): String {

        return input.getAsString()
            .sumOf { line ->
                """ISO-(\d+) (\d+)""".toRegex()
                    .matchEntire(line)!!
                    .destructured
                    .let { (bases, score) ->
                        bases.toList().zip(score.toList()).reversed()
                            .mapIndexed { i, b ->
                                val (base, points) = b
                                (points.code - 48) * (base.code.toDouble() - 48).pow(i.toDouble())
                            }
                            .sum()
                    }
            }.toInt().toString()
    }

    fun part2(input: String): String {
        return input.getAsString()
            .sumOf { line ->
                """ISO-(\d+) (\d+)""".toRegex()
                    .matchEntire(line)!!
                    .destructured
                    .let { (bases, score) ->
                        convertToDecimal(score, bases)
                    }
            }.toString()
    }

    fun part3(input: String): String {
        return input.getAsString()
            .sumOf { line ->
                """ISO2-(\d+) (\d+)""".toRegex()
                    .matchEntire(line)!!
                    .destructured
                    .let { (bases, score) ->
                        val target = convertToDecimal(score, bases)
//                        score.indices
//                            .map { "9".repeat(it) }
//                            .forEach {
//                                if (convertToDecimal(it, bases) >= target) {
//                                    return@let 0
//                                }
//                            }

                        var total = 0
                        while (total < score.toInt()) {
                            if (convertToDecimal(total.toString(), bases) == target) {
                                return@let 0
                            }
                            total ++
                        }

                        target
                    }
            }.toString()
    }

    private fun convertToDecimal(score: String, bases: String): Long = score.toList().map { it.code - 48 }
        .mapIndexed { i, points ->
            val b = bases.toList()[(i - score.length).mod(bases.length)].code.toDouble() - 48
            val exp = (score.length - i - 1).toDouble()
            points * b.pow(exp)
        }
        .sum().toLong()
}

fun main() {
    val puzzle = Quest03()
    puzzle.addExample(
        1, Example(
            "1478",
            """
                ISO-3210 7654
                ISO-8742 2468
                ISO-1111 1111
            """.trimIndent()
        )
    )

    puzzle.addExample(
        2, Example(
            "1161463",
            """
                ISO-3210 7654
                ISO-8742 2468
                ISO-1 1111
                ISO-13 777
                ISO-34 140856
                ISO-789 2465112
                ISO-2341 945
            """.trimIndent()
        )
    )

//    puzzle.addExample(
//        3, Example(
//            "0",
//            """
//                ISO2-3 23
//                ISO2-61 149
//            """.trimIndent()
//        )
//    )
//    puzzle.addExample(
//        3, Example(
//            "50987",
//            """
//                ISO2-3 23
//                ISO2-61 149
//                ISO2-978 99
//                ISO2-5887 5923
//                ISO2-76988 123749
//                ISO2-435657 929977
//                ISO2-3949 870737
//            """.trimIndent()
//        )
//    )


    puzzle.execute()
}