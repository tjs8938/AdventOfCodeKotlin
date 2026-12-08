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
        abstract fun getLocation(): Point2d?
        open fun getAltProviders(): List<LocationProvider> {
            return emptyList()
        }
    }

    class Constant(id: String, str: String, val locationProviders: Map<String, LocationProvider>) :
        LocationProvider(id) {
        val loc: Point2d

        init {
            val parts = str.substringAfter("is at ")
                .split(",")
            loc = Point2d(parts[0].toInt(), parts[1].toInt())
        }

        override fun getLocation(): Point2d? {
            return loc
        }
    }

    class Offset : LocationProvider {
        val offset: Point2d
        val referenceId: String
        val locationProviders: Map<String, LocationProvider>

        constructor(id: String, str: String, locationProviders: Map<String, LocationProvider>) : super(id) {
            val parts = str.substringAfter("is ")
                .split(" from ")
            referenceId = parts[1]
            val offsetParts = parts[0].split(",")
            offset = Point2d(offsetParts[0].toInt(), offsetParts[1].toInt())
            this.locationProviders = locationProviders
        }

        constructor(
            id: String,
            referenceId: String,
            offset: Point2d,
            locationProviders: Map<String, LocationProvider>
        ) : super(id) {
            this.locationProviders = locationProviders
            this.referenceId = referenceId
            this.offset = offset
        }

        override fun getLocation(): Point2d? {
            val referenceLoc = locationProviders[referenceId]?.getLocation()
            return referenceLoc?.let { it + offset }
        }

        override fun getAltProviders(): List<LocationProvider> {
            return listOf(Offset(referenceId, id, Point2d(-offset.x, -offset.y), locationProviders))
        }
    }

    class Between(id: String, str: String, val locationProviders: Map<String, LocationProvider>) :
        LocationProvider(id) {
        val referenceId1: String
        val referenceId2: String

        init {
            val parts = str.substringAfter("is between ")
                .split(" and ")
            referenceId1 = parts[0]
            referenceId2 = parts[1]
        }

        override fun getLocation(): Point2d? {
            val loc1 = locationProviders[referenceId1]?.getLocation()
            val loc2 = locationProviders[referenceId2]?.getLocation()
            return if (loc1 != null && loc2 != null) {
                Point2d((loc1.x + loc2.x) / 2, (loc1.y + loc2.y) / 2)
            } else {
                null
            }
        }

        override fun getAltProviders(): List<LocationProvider> {
            return listOf(
                Unbetween(referenceId2, referenceId1, id, locationProviders),
                Unbetween(referenceId1, referenceId2, id, locationProviders)
            )
        }
    }

    class Unbetween(
        id: String,
        val outside: String,
        val middle: String,
        val locationProviders: Map<String, LocationProvider>
    ) : LocationProvider(id) {

        override fun getLocation(): Point2d? {
            val out = locationProviders[outside]?.getLocation()
            val mid = locationProviders[middle]?.getLocation()
            return if (out != null && mid != null) {
                Point2d(2 * mid.x - out.x, 2 * mid.y - out.y)
            } else {
                null
            }
        }
    }

    private lateinit var locationProviders: MutableMap<String, LocProviderList>
    val traceList = mutableListOf<String>()

    inner class LocProviderList(id: String) : LocationProvider(id) {
        val providers = mutableListOf<LocationProvider>()

        fun addProvider(provider: LocationProvider) {
            providers.add(provider)
        }

        var cache: Point2d? = null
        var recursionLock = false

        override fun getLocation(): Point2d? {
            traceList.add(id)
            if (cache == null) {

                if (recursionLock) {
                    traceList.removeLast()
                    return null
                }
                recursionLock = true
                for (provider in providers) {
                    val loc = provider.getLocation()
                    if (loc != null) {
                        cache = loc
                        break
                    }
                }
                recursionLock = false
            }
            traceList.removeLast()
            return cache
        }
    }

    val builders = mapOf<(String) -> Boolean, (String, String, Map<String, LocationProvider>) -> LocationProvider>(
        { str: String -> str.contains("is at") } to ::Constant,
        { str: String -> str.contains("is +") || str.contains("is -") } to ::Offset,
        { str: String -> str.contains("is between") } to ::Between
    )

    fun part1(input: String): String {
        val locationProviders = parseInput(input)
        return locationProviders["SHOVEL"]?.getLocation()!!.let { "${it.x},${it.y}" }
    }

    private fun parseInput(input: String): MutableMap<String, LocationProvider> {
        val locationProviders = mutableMapOf<String, LocationProvider>()
        input.getAsString().forEach { line ->
            val id = line.substringBefore(" ")
            val builder = builders.entries.firstOrNull { it.key(line) }?.value
                ?: throw IllegalStateException("No builder found for line: $line")
            val locationProvider = builder(id, line, locationProviders)
            locationProviders[id] = locationProvider
        }
        return locationProviders
    }

    private fun parseInput2(input: String): MutableMap<String, LocProviderList> {
        val locationProviders = mutableMapOf<String, LocProviderList>()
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
            val locationProvider = builder(id, line, locationProviders)
            val providerList = locationProviders.computeIfAbsent(id) { LocProviderList(id) }
            providerList.addProvider(locationProvider)
            locationProvider.getAltProviders().forEach { altProvider ->
                val altProviderList =
                    locationProviders.computeIfAbsent(altProvider.id) { LocProviderList(altProvider.id) }
                altProviderList.addProvider(altProvider)
            }
        }
        return locationProviders
    }

    private fun parseInput2b(input: String): List<LocationProvider> {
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
                val locationProvider = builder(id, line, locationProviders)
                locationProviders.add(locationProvider)
                locationProvider.getAltProviders().forEach { altProvider ->
                    locationProviders.add(altProvider)
                }
            }
        return locationProviders
    }

    fun part2(input: String): String {
        locationProviders = parseInput2(input)
        return locationProviders["X"]?.getLocation()!!.let { "${it.x},${it.y}" }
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
