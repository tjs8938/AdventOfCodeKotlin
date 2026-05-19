package AdventOfCodeKotlin.puzzles.EverybodyCodesStory03

import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle
import AdventOfCodeKotlin.puzzles.EverybodyCodesStory03.Quest01.Companion.part1
import AdventOfCodeKotlin.puzzles.EverybodyCodesStory03.Quest01.Companion.part2
import AdventOfCodeKotlin.puzzles.EverybodyCodesStory03.Quest01.Companion.part3

fun main() {
    val puzzle = Quest01NF()
    puzzle.execute()
}

class Quest01NF : EverybodyCodesPuzzle(3, 1) {

    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
        funcPart3 = ::part3
    }

    fun part1(input: String): String? {

        val scales = input.lines().map { Scale.fromInput(it) }

        val result = scales.filter { scale ->
            scale.red() < scale.green() && scale.blue() < scale.green()
        }.sumOf { it.id }
        return result.toString()
    }

    fun part2(input: String): String? {

        val scales = input.lines().map { Scale.fromInput(it) }
        val maxShine = scales.maxOf { it.shine() }
        val result = scales.filter { it.shine() == maxShine }
            .minBy { it.red() + it.green() + it.blue() }.id
        return result.toString()
    }

    fun part3(input: String): String? {

        val scales = input.lines().map { Scale.fromInput(it) }
        val groups = scales.groupBy { scale ->
            val color: String? = if (scale.red() > scale.green() && scale.red() > scale.blue()) {
                "red"
            } else if (scale.green() > scale.red() && scale.green() > scale.blue()) {
                "green"
            } else if (scale.blue() > scale.green() && scale.blue() > scale.red()) {
                "blue"
            } else {
                null
            }
            val shine: String? = if (scale.shine() >= 33) {
                "shiny"
            } else if (scale.shine() <= 30) {
                "matte"
            } else {
                null
            }

            if (color == null || shine == null) {
                null
            } else {
                "$color-$shine"
            }
        }
        val biggestGroup = groups.filter { it.key != null }.maxBy { it.value.size }
        val result = biggestGroup.value.sumOf { it.id }

        return result.toString()
    }

    companion object {


        class Scale(val id: Int, val colors: List<Int>) {

            companion object {

                fun fromInput(input: String): Scale {
                    val (id, colorStrings) = input.split(":")
                    return Scale(id.toInt(), colorStrings.split(" ").map { cStr ->
                        var color = 0
                        cStr.forEach { c ->
                            color *= 2
                            if (c.isUpperCase()) {
                                color += 1
                            }
                        }
                        color
                    })
                }
            }

            fun red(): Int = colors[0]
            fun green(): Int = colors[1]
            fun blue(): Int = colors[2]
            fun shine(): Int = colors[3]
        }
    }
}