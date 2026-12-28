package AdventOfCodeKotlin.puzzles.AoC2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.adventofcode.AoCPuzzle
import AdventOfCodeKotlin.framework.getAsString
import AdventOfCodeKotlin.util.Point2d
import org.jetbrains.kotlinx.multik.api.linalg.solve
import org.jetbrains.kotlinx.multik.api.mk
import org.jetbrains.kotlinx.multik.api.ndarray
import org.jetbrains.kotlinx.multik.ndarray.data.get
import kotlin.collections.mapOf

class Day07 : AoCPuzzle(2026, 7) {
    init {
//        funcPart1 = ::part1
        funcPart2 = ::part2
    }

    abstract class LocationProvider(val id: String) {
        abstract fun getLocationProvider(): Pair<Map<String, Double>, Point2d>
        abstract fun getLocationNames(): List<String>
    }

    class Constant(id: String, str: String) :
        LocationProvider(id) {
        val loc: Point2d

        init {
            val parts = str.substringAfter("is at ")
                .split(",")
            loc = Point2d(parts[0].toInt(), parts[1].toInt())
        }

        override fun getLocationProvider(): Pair<Map<String, Double>, Point2d> {
            return mapOf(id to 1.0) to loc
        }

        override fun getLocationNames(): List<String> {
            return listOf(id)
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

        override fun getLocationProvider(): Pair<Map<String, Double>, Point2d> {
            return mapOf(id to 1.0, referenceId to -1.0) to offset
        }

        override fun getLocationNames(): List<String> {
            return listOf(id, referenceId)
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

        override fun getLocationProvider(): Pair<Map<String, Double>, Point2d> {
            return mapOf(id to 1.0, referenceId1 to -0.5, referenceId2 to -0.5) to Point2d(0, 0)
        }

        override fun getLocationNames(): List<String> {
            return listOf(id, referenceId1, referenceId2)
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
        val locationProviders = parseInput(input).toMutableList()

        var needsEquation = mutableListOf(item)
        val equationProviders = mutableListOf<LocationProvider>()
        val foundEquation = mutableListOf<String>(item)
        while (needsEquation.isNotEmpty()) {
            val nextVariable = needsEquation.removeFirst()

            val nextEquations =
                locationProviders.filter { it.getLocationNames().contains(nextVariable) && it !in equationProviders }

            nextEquations.forEach {
                equationProviders.add(it)
                it.getLocationNames().forEach { name ->
                    if (name !in foundEquation) {
                        if (name !in needsEquation) {
                            needsEquation.add(name)
                            foundEquation.add(name)
                        }
                    }
                }
            }
        }

        val xConstants = mutableListOf<Double>()
        val yConstants = mutableListOf<Double>()

        equationProviders.forEach { locationProvider ->
            val (_, offset) = locationProvider.getLocationProvider()
            xConstants.add(offset.x.toDouble())
            yConstants.add(offset.y.toDouble())
        }

        val coefficients = equationProviders.map { provider ->
            foundEquation.map { name ->
                val (coefficients, _) = provider.getLocationProvider()
                coefficients.getOrDefault(name, 0.0)
            }
        }

        val xEquations = mk.ndarray(coefficients)
        val yEquations = mk.ndarray(coefficients)

        val xAnswers = mk.ndarray(xConstants)
        val yAnswers = mk.ndarray(yConstants)

        val xFinal = mk.linalg.solve(xEquations, xAnswers)
        val yFinal = mk.linalg.solve(yEquations, yAnswers)

        return "${xFinal[0].toLong()},${yFinal[0].toLong()}"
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
