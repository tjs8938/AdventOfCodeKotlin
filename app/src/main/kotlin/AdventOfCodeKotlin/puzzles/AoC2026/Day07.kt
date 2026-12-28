package AdventOfCodeKotlin.puzzles.AoC2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.adventofcode.AoCPuzzle
import AdventOfCodeKotlin.framework.getAsString
import AdventOfCodeKotlin.util.LinearAlgebra
import AdventOfCodeKotlin.util.LinearFunction
import AdventOfCodeKotlin.util.Point2d
import org.jetbrains.kotlinx.multik.api.linalg.solve
import org.jetbrains.kotlinx.multik.api.mk
import org.jetbrains.kotlinx.multik.api.ndarray
import org.jetbrains.kotlinx.multik.ndarray.data.get
import kotlin.collections.mapOf

class Day07 : AoCPuzzle(2026, 7) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
    }

    abstract class LocationProvider(val id: String) {
        abstract fun createLinearFunction(): LinearFunction
    }

    class Constant(id: String, str: String) :
        LocationProvider(id) {
        val loc: Point2d

        init {
            val parts = str.substringAfter("is at ")
                .split(",")
            loc = Point2d(parts[0].toInt(), parts[1].toInt())
        }

        override fun createLinearFunction(): LinearFunction {
            val function = LinearFunction()
            function.coefficients[id] = 1.0
            function.constants["x"] = loc.x.toDouble()
            function.constants["y"] = loc.y.toDouble()
            return function
        }
    }

    class Offset : LocationProvider {
        val offset: Point2d
        val referenceId: String

        constructor(id: String, str: String) : super(id) {
            val parts = str.substringAfter("is ")
                .split(" from ")
            referenceId = parts[1]
            val offsetParts = parts[0].split(",")
            offset = Point2d(offsetParts[0].toInt(), offsetParts[1].toInt())
        }

        override fun createLinearFunction(): LinearFunction {
            val function = LinearFunction()
            function.coefficients[id] = 1.0
            function.coefficients[referenceId] = -1.0
            function.constants["x"] = offset.x.toDouble()
            function.constants["y"] = offset.y.toDouble()
            return function
        }
    }

    class Between(id: String, str: String) :
        LocationProvider(id) {
        val referenceId1: String
        val referenceId2: String

        init {
            val parts = str.substringAfter("is between ")
                .split(" and ")
            referenceId1 = parts[0]
            referenceId2 = parts[1]
        }

        override fun createLinearFunction(): LinearFunction {
            val function = LinearFunction()
            function.coefficients[id] = 1.0
            function.coefficients[referenceId1] = -0.5
            function.coefficients[referenceId2] = -0.5
            function.constants["x"] = 0.0
            function.constants["y"] = 0.0
            return function
        }
    }

    val builders = mapOf<(String) -> Boolean, (String, String) -> LocationProvider>(
        { str: String -> str.contains("is at") } to ::Constant,
        { str: String -> str.contains("is +") || str.contains("is -") } to ::Offset,
        { str: String -> str.contains("is between") } to ::Between
    )

    private fun parseInput(input: String): List<LocationProvider> {
        val locationProviders = mutableListOf<LocationProvider>()
        input.getAsString()
            .sortedWith { string, string1 ->
                val op1Value =
                    if (string.contains("is at")) 0 else if (string.contains("is +") || string.contains("is -")) 1 else 2
                val op2Value =
                    if (string1.contains("is at")) 0 else if (string1.contains("is +") || string1.contains("is -")) 1 else 2
                if (op1Value == op2Value) {
                    string.compareTo(string1)
                } else {
                    op1Value.compareTo(op2Value)
                }
            }
            .forEach { line ->
                val id = line.substringBefore(" ")
                val builder = builders.entries.firstOrNull { it.key(line) }?.value
                    ?: throw IllegalStateException("No builder found for line: $line")
                val locationProvider = builder(id, line)
                locationProviders.add(locationProvider)
            }
        return locationProviders
    }

    fun part1(input: String): String {
        return findItem("SHOVEL", input)
    }

    fun part2(input: String): String {
        return findItem("X", input)
    }

    fun findItem(item: String, input: String): String {
        val linearFunctions = parseInput(input).toMutableList()
        val matrix = LinearAlgebra()
        matrix.functions.addAll(linearFunctions.map { it.createLinearFunction() })

        val solvingFunction = matrix.solveFor(item)

        return "${solvingFunction.constants["x"]?.toLong()},${solvingFunction.constants["y"]?.toLong()}"
    }
}

fun main() {
    val puzzle = Day07()

    puzzle.addExample(
        1, Example(
            "10185,13797",
            """
                A is at 10606,13707
                B is +17,-161 from A
                C is -91,+60 from D
                E is at 10379,13888
                G is +0,-0 from H
                SHOVEL is between F and C
                F is at 9960,13817
                D is between E and B
        """.trimIndent()
        )
    )

    puzzle.execute()
}
