package AdventOfCodeKotlin.puzzles.AoC2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.adventofcode.AoCPuzzle
import AdventOfCodeKotlin.framework.getAsString
import AdventOfCodeKotlin.util.Adjacent
import AdventOfCodeKotlin.util.Point2d
import kotlin.math.sqrt

class Day06 : AoCPuzzle(2026, 6) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2

        additionalData["1"] = Point2d(47, 30)
        additionalData["2"] = Point2d(29, 59)
        additionalData["3"] = Point2d(56, 35)
        additionalData["target"] = 2026
    }

    class Light(val id: Int) : Adjacent<Light>() {
        var loc: Point2d? = null

        override fun toString(): String {
            return "Light($id)"
        }
    }

    fun part1(input: String): String {
        val (_, lightPositions) = buildLightGrid(input)
        val sideLength = sqrt(lightPositions.keys.size.toDouble()).toInt()
        return lightPositions[Point2d(sideLength / 2, sideLength / 2)]!!.id.toString()
    }

    private fun buildLightGrid(input: String): Pair<MutableMap<Int, Light>, MutableMap<Point2d, Light>> {
        val inputs = input.getAsString()
        val lights = mutableMapOf<Int, Light>()
        inputs.forEach { line ->
            val parts = line.split("-")
            val start = lights.computeIfAbsent(parts[0].toInt(), ::Light)
            parts[1].split(",").map { lights.computeIfAbsent(it.toInt(), ::Light) }.forEach { neighbor ->
                start.addNeighbor(neighbor)
            }
        }

        val sideLength = sqrt(lights.size.toDouble()).toInt()

        val firstCorner = lights.values.first { it.neighbors.size == 2 }
        val lightPositions = mutableMapOf(Point2d(0, 0) to firstCorner)
        lightPositions[Point2d(1, 0)] = firstCorner.neighbors.first()
        (1 until sideLength - 1).forEach { i ->
            val prev = lightPositions[Point2d(i, 0)]!!
            val next = prev.neighbors.filter { it !in lightPositions.values }.minBy { it.neighbors.size }
            lightPositions[Point2d(i + 1, 0)] = next
        }
        (1 until sideLength).forEach { j ->
            (0 until sideLength).forEach { i ->
                val prev = lightPositions[Point2d(i, j - 1)]!!
                val next = prev.neighbors.first { it !in lightPositions.values }
                lightPositions[Point2d(i, j)] = next
            }
        }

        lightPositions.forEach { (point2d, light) -> light.loc = point2d }
        return Pair(lights, lightPositions)
    }

    fun part2(input: String): String {
        val (lights, lightPositions) = buildLightGrid(input)

        var transformations = mutableListOf<(Point2d) -> Point2d>()
        transformations.add { p -> Point2d(p.x, p.y) }
        transformations.add( { p -> Point2d(p.x, -p.y) })
        val rotate90: (Point2d) -> Point2d = { p -> Point2d(p.y, -p.x) }
        repeat(6) {
            transformations.add(transformations[transformations.size - 2].then(rotate90))
        }

        transformations = transformations.map {
            it.then { p ->
                val start = it(lights[1]!!.loc!!)
                val end = additionalData["1"]!! as Point2d
                val delta = end - start
                p + delta
            }
        }.toMutableList()

        transformations.forEach { transformAndPrint(it, lights) }

        val transform = transformations.mapIndexed { index, t ->
            val result = (1 .. 3).all {
                val light = lights[it]!!
                val transformedLoc = t(light.loc!!)
                transformedLoc == additionalData[it.toString()]!! as Point2d
            }
            Triple(t, index, result)
        }.first { it.third }.first

        val transformedTarget = transform(lights[additionalData["target"]!! as Int]!!.loc!!)
        return "${transformedTarget.x},${transformedTarget.y}"
    }

    private fun transformAndPrint(
        t: (Point2d) -> Point2d,
        lights: MutableMap<Int, Light>
    ) {
        if (isDebugEnabled()) {
            val transformedPositions = lights.values.map { t(it.loc!!) }
            val minX = transformedPositions.minOf { it.x }
            val maxX = transformedPositions.maxOf { it.x }
            val minY = transformedPositions.minOf { it.y }
            val maxY = transformedPositions.maxOf { it.y }

            println("Transformed positions:")
            (minY .. maxY).forEach { y ->
                (minX .. maxX).forEach { x ->
                    val point = Point2d(x, y)
                    val light = lights.values.firstOrNull { t(it.loc!!) == point }
                    if (light != null) {
                        print(light.id)
                    } else {
                        print(".")
                    }
                }
                println()
            }
        }
    }

    private fun ((Point2d) -> Point2d).then(other: (Point2d) -> Point2d): (Point2d) -> Point2d {
        return { p -> other(this(p)) }
    }
}

fun main() {
    val puzzle = Day06()

    val example = Example(
        "6",
        """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3
        """.trimIndent()
    )

    val example2 = Example(
        "12,22",
        """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3
        """.trimIndent()
    )

    example2.additionalData = mutableMapOf("1" to Point2d(11, 20), "2" to Point2d(10, 22), "3" to Point2d(12, 20), "target" to 7)
    puzzle.addExample(1, example)
    puzzle.addExample(2, example2)

    puzzle.execute()
}
