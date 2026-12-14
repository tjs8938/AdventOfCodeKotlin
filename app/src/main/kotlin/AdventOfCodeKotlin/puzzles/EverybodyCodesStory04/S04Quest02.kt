package AdventOfCodeKotlin.puzzles.EverybodyCodes2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle
import AdventOfCodeKotlin.framework.getAsString
import AdventOfCodeKotlin.util.deprecated.OldDirection

private class S04Quest02 : EverybodyCodesPuzzle(4, 2) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
        funcPart3 = ::part3
    }

    private fun getSparkballLights(input: String): MutableSet<Pair<Int, Int>> {
        val triple = parseInputs(input)
        val inputs = triple.first
        var current = triple.second
        val beacons = triple.third
        val moves = inputs[4].split("=")[1].toList()
        val visited = mutableSetOf(current)
        moves.forEach { move ->
            val beacon = beacons[move]!!
            val next = (current.first + beacon.first) / 2 to (current.second + beacon.second) / 2
            visited.add(next)
            current = next
        }
        return visited
    }

    private fun parseInputs(input: String): Triple<List<String>, Pair<Int, Int>, Map<Char, Pair<Int, Int>>> {
        val inputs = input.getAsString()
        var current = extractCoordinates(inputs[0])
        val beacons = mapOf(
            'A' to extractCoordinates(inputs[1]), 'B' to extractCoordinates(inputs[2]), 'C' to extractCoordinates(
                inputs[3]
            )
        )
        return Triple(inputs, current, beacons)
    }

    private fun getSparkballLights3(input: String): MutableSet<Pair<Int, Int>> {
        val triple = parseInputs(input)
        var current = triple.second
        val beacons = triple.third
        val visited = mutableSetOf<Pair<Int, Int>>()
        var next = setOf(current)
        while (next.minus(visited).isNotEmpty()) {
            visited.addAll(next)
            next = next.flatMap { sparkball ->
                beacons.values.map { beacon -> (sparkball.first + beacon.first) / 2 to (sparkball.second + beacon.second) / 2 }
            }
                .filter { it !in visited }
                .toSet()
        }
        return visited
    }

    private fun extractCoordinates(
        str: String
    ): Pair<Int, Int> {
        return str.split("=")[1].drop(1).dropLast(1).split(",").let { it[0].toInt() to it[1].toInt() }
    }

    fun part1(input: String): String {
        val visited = getSparkballLights(input)
        return visited.size.toString()
    }

    fun part2(input: String): String {
        val sparkballs = getSparkballLights(input)
        val fireflies = sparkballs
            .flatMap { sparkball -> OldDirection.entries.map { it + sparkball}}
            .filterNot { it in sparkballs }
            .toSet()

        return fireflies.size.toString()
    }

    fun part3(input: String): String {
        val sparkballs = getSparkballLights3(input)
        val fireflies = sparkballs
            .flatMap { sparkball -> OldDirection.entries.map { it + sparkball}}
            .filterNot { it in sparkballs }
            .toSet()

        return fireflies.size.toString()
    }
}

fun main() {
    val puzzle = S04Quest02()
    puzzle.addExample(
        2, Example(
            "46",
            """
                START=[5,0]
                A=[0,0]
                B=[10,0]
                C=[5,10]
                MOVES=BABCAABBCABCCCBBABCCCAAACABABCBCBBCAABBABBCACCBAABCBCBBBCBBBBBCCCAACAACB
            """.trimIndent()
        )
    )


    puzzle.execute()
}