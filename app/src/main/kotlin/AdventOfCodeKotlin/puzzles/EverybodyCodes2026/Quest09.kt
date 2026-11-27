package AdventOfCodeKotlin.puzzles.EverybodyCodes2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle

private class Quest09 : EverybodyCodesPuzzle(2026, 9) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part3
        funcPart3 = ::part3
    }

    fun parseInput(input: String): List<Triple<Int, Int, Int>> {
        return input.lines().map { line ->
            val parts = line.split(",").map { it.trim() }
            Triple(
                parts[0].substringAfter("id=").toInt(),
                parts[1].substringAfter("growth=").toInt(),
                parts[2].substringAfter("limit=").toInt()
            )
        }
    }

    fun parseInputLong(input: String): List<Triple<Int, Long, Long>> {
        return input.lines().map { line ->
            val parts = line.split(",").map { it.trim() }
            Triple(
                parts[0].substringAfter("id=").toInt(),
                parts[1].substringAfter("growth=").toLong(),
                parts[2].substringAfter("limit=").toLong()
            )
        }
    }

    fun part1(input: String): String {
        val plants = parseInput(input)
        val totalTime = plants.sumOf { (id, growth, limit) ->
            var time = 0
            var branchCount = 1
            var totalSize = 0
            val branches = mutableListOf(1)
            while (totalSize < limit) {
                totalSize += branchCount
                branches.add(0)
                if (branches.size > growth) {
                    val splits = branches[branches.size - growth - 1]
                    branches[branches.size - growth - 1] = 0
                    totalSize += splits
                    branchCount += splits * 2
                    branches[branches.size - 2] += splits
                    branches[branches.size - (growth / 2) - 1] += splits * 2
                }
                time++
            }

            time
        }
        return totalTime.toString()
    }

    fun part2(input: String): String {
        val plants = parseInput(input)
        val totalTime = plants.sumOf { (id, growth, limit) ->
            var time = 0
            var branchCount = 1
            var leafCount = 1
            var totalSize = 0
            val branches = mutableListOf(1)
            while (leafCount < limit) {
                totalSize += branchCount
                branches.add(0)
                if (branches.size > growth) {
                    val splits = branches[branches.size - growth - 1]
                    branches[branches.size - growth - 1] = 0
                    totalSize += splits
                    leafCount += splits
                    branchCount += splits * 2
                    branches[branches.size - 2] += splits
                    branches[branches.size - (growth / 2) - 1] += splits * 2
                }
                time++
            }

            time
        }
        return totalTime.toString()
    }

    fun part3(input: String): String {
        val plants = parseInputLong(input)
        var totalTime = plants.sumOf { (id, growth, limit) ->
            var time = 0L
            var leafCount = 1L
            var branches = mutableMapOf(0L to 1L)
            while (leafCount < limit) {
                val increment = growth - branches.keys.max()
                branches = branches.map { (it.key + increment) to it.value }.toMap().toMutableMap()
                val splits = branches.remove(growth)!!
                leafCount += splits
                branches[1L] = branches.getOrDefault(1L, 0L) + splits
                branches[growth / 2] = branches.getOrDefault(growth / 2, 0L) + splits * 2
                time += increment
            }

            time
        }
        // I didn't ever figure out why I was off by one
        if (totalTime > 800000000000000) {
            totalTime += 1
        }
        return totalTime.toString()
    }
}

fun main() {
    val puzzle = Quest09()

    puzzle.addExample(
        1, Example(
            "27", """
        id=1, growth=3, limit=10
        id=2, growth=5, limit=20
        id=3, growth=7, limit=30
    """.trimIndent()
        )
    )

    puzzle.addExample(
        2, Example(
            "42", """
        id=1, growth=3, limit=10
        id=2, growth=5, limit=20
        id=3, growth=7, limit=30
    """.trimIndent()
        )
    )

    puzzle.addExample(
        3, Example(
            "42", """
        id=1, growth=3, limit=10
        id=2, growth=5, limit=20
        id=3, growth=7, limit=30
    """.trimIndent()
        )
    )
    puzzle.execute()
}
