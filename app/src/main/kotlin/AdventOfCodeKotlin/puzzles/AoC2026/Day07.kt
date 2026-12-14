package AdventOfCodeKotlin.puzzles.AoC2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.adventofcode.AoCPuzzle
import AdventOfCodeKotlin.framework.getAsString
import AdventOfCodeKotlin.util.Point2d
import kotlin.collections.mapOf

class Day07 : AoCPuzzle(2026, 7) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
    }

    abstract class LocationProvider(val id: String) {
        abstract fun getLocation(locationProviders: Map<String, Point2d>): Point2d

        open fun getRequirements() : List<String> {
            return emptyList()
        }

        open fun getAltProviders(): List<LocationProvider> {
            return emptyList()
        }
    }

    class Constant(id: String, str: String) :
        LocationProvider(id) {
        val loc: Point2d

        init {
            val parts = str.substringAfter("is at ")
                .split(",")
            loc = Point2d(parts[0].toInt(), parts[1].toInt())
        }

        override fun getLocation(locationProviders: Map<String, Point2d>): Point2d {
            return loc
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

        constructor(
            id: String,
            referenceId: String,
            offset: Point2d
        ) : super(id) {
            this.referenceId = referenceId
            this.offset = offset
        }

        override fun getLocation(locationProviders: Map<String, Point2d>): Point2d {
            val referenceLoc = locationProviders[referenceId]
            return referenceLoc?.let { it + offset } ?: Point2d(0, 0)
        }

        override fun getAltProviders(): List<LocationProvider> {
            return listOf(Offset(referenceId, id, Point2d(-offset.x, -offset.y)))
        }

        override fun getRequirements(): List<String> {
            return listOf(referenceId)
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

        override fun getLocation(locationProviders: Map<String, Point2d>): Point2d {
            val loc1 = locationProviders[referenceId1]!!
            val loc2 = locationProviders[referenceId2]!!
            return Point2d((loc1.x + loc2.x) / 2, (loc1.y + loc2.y) / 2)
        }

        override fun getAltProviders(): List<LocationProvider> {
            return listOf(
                Unbetween(referenceId2, referenceId1, id),
                Unbetween(referenceId1, referenceId2, id)
            )
        }

        override fun getRequirements(): List<String> {
            return listOf(referenceId1, referenceId2)
        }
    }

    class Unbetween(
        id: String,
        val outside: String,
        val middle: String
    ) : LocationProvider(id) {

        override fun getLocation(locationProviders: Map<String, Point2d>): Point2d {
            val out = locationProviders[outside]!!
            val mid = locationProviders[middle]!!
            return Point2d(2 * mid.x - out.x, 2 * mid.y - out.y)
        }

        override fun getRequirements(): List<String> {
            return listOf(outside, middle)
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
                val op1Value = if (string.contains("is at")) 0 else if (string.contains("is +") || string.contains("is -")) 1 else 2
                val op2Value = if (string1.contains("is at")) 0 else if (string1.contains("is +") || string1.contains("is -")) 1 else 2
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
                locationProvider.getAltProviders().forEach { altProvider ->
                    locationProviders.add(altProvider)
                }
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
        val locationProviders = parseInput(input)
        val locationMap = mutableMapOf<String, Point2d>()
        val grouping = locationProviders.groupBy { it.id }.toMutableMap()

        while (item !in locationMap) {
            val readyProviders = grouping.filter { (_, providers) ->
                providers.any { provider ->
                    provider.getRequirements().all { it in locationMap }
                }
            }

            if (readyProviders.isEmpty()) {
                throw IllegalStateException("No ready providers found, but X is not in locationMap")
            }

            readyProviders.forEach { (id, providers) ->
                val provider = providers.firstOrNull { it.getRequirements().all { it in locationMap } }
                if (provider != null) {
                    val loc = provider.getLocation(locationMap)
                    locationMap[id] = loc
                    grouping.remove(id)
                }
            }
        }

        return locationMap[item]!!.let { "${it.x},${it.y}" }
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
