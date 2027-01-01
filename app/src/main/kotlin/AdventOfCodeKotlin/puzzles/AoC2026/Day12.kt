package AdventOfCodeKotlin.puzzles.AoC2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.adventofcode.AoCPuzzle
import AdventOfCodeKotlin.util.Adjacent
import AdventOfCodeKotlin.util.Graph
import AdventOfCodeKotlin.util.Node
import AdventOfCodeKotlin.util.Point2d
import kotlin.math.pow

class Day12 : AoCPuzzle(2026, 12) {
    init {
        funcPart1 = ::part1
//        funcPart2 = ::part2
    }

    fun part1(input: String): String {
        val roomInputs = parseInput(input)
        val roomSize = roomInputs.values.first().first.size

        val roomConnections = mutableMapOf<String, MutableList<Map<Pair<Point2d, Point2d>, Long>>>()
        roomInputs.forEach { (key, value) ->
            roomConnections[key] = mutableListOf()
            roomConnections[key]!!.add(routeMundane(value.second))
        }

        repeat(9) { level ->
            val offset = 2 * roomSize.toDouble().pow(level).toLong()
            val side = offset * roomSize

            roomInputs.forEach { (key, value) ->
                val recursiveMap = value.first
                val innerRoutes = mutableMapOf<Pair<Point2d, Point2d>, Long>()
                (0 until roomSize).forEach { row ->
                    (0 until roomSize).forEach { col ->
                        val roomChar = recursiveMap[row][col]
                        val smallerSquare = roomConnections[roomChar.toString()]!![level]
                        smallerSquare.forEach { (pair, dist) ->
                            val newStart = Point2d(pair.first.x + col * offset, pair.first.y + row * offset)
                            val newEnd = Point2d(pair.second.x + col * offset, pair.second.y + row * offset)
                            innerRoutes[newStart to newEnd] = dist
                        }
                    }
                }

                val exteriorPoints = innerRoutes.keys.map { it.first }.toSet().filter { isExteriorPoint(it, side) }
                exteriorPoints.forEach { start ->
                    val queue = mutableListOf<Point2d>()
                    innerRoutes.filter { it.key.first == start }.forEach { (mid, dist) ->
                        queue.add(mid.second)
                    }
                    while (queue.isNotEmpty()) {
                        val mid = queue.removeFirst()
                        innerRoutes.filter { it.key.first == mid }.forEach { (next, dist2) ->
                            val end = next.second
                            if ((innerRoutes[start to end] ?: Long.MAX_VALUE) > innerRoutes[start to mid]!! + dist2 + 1) {
//                                if (start.x <= end.x) {
                                    innerRoutes[start to end] = innerRoutes[start to mid]!! + dist2 + 1
                                    queue.add(end)
//                                }
                            }
                        }
                    }
                }
                val exteriorRoutes = removeInteriorPoints(innerRoutes, side)
                roomConnections[key]!!.add(exteriorRoutes)
                println("Level $level, room $key, exterior routes: ${exteriorRoutes.size}")
            }
        }


        return roomConnections["T"]!!.last().values.first().toString()
    }

    private fun isExteriorPoint(point: Point2d, roomSize: Long): Boolean {
        return point.x == 0L || point.x == roomSize || point.y == 0L || point.y == roomSize
    }

    private fun removeInteriorPoints(
        routes: Map<Pair<Point2d, Point2d>, Long>,
        roomSize: Long
    ): Map<Pair<Point2d, Point2d>, Long> {
        return routes.filter { (pair, _) ->
            val start = pair.first
            val end = pair.second

            isExteriorPoint(start, roomSize) && isExteriorPoint(end, roomSize) && start != end
        }
    }


    private fun routeMundane(gridMap: List<String>): Map<Pair<Point2d, Point2d>, Long> {
        val graph = Graph.buildGraph(
            gridMap.map { it.toList() }, ::Node,
            { c -> c != '#' }
        )

        fun normalizePoint(point: Point2d): Point2d {
            val x = when (point.x) {
                0L -> 0L
                graph.width - 1L -> 2L
                else -> 1L
            }
            val y = when (point.y) {
                0L -> 0L
                graph.height - 1L -> 2L
                else -> 1L
            }
            return Point2d(x, y)
        }

        val routes = Adjacent.buildRouteTable(graph.values.toList())
        val normalizedRoutes = mutableMapOf<Pair<Point2d, Point2d>, Long>()
        routes.forEach { (start, endMap) ->
            endMap.forEach { (end, distance) ->
                if (distance > 0 && isExteriorPoint(start.loc, graph.width.toLong() - 1) && isExteriorPoint(end.loc, graph.width.toLong() - 1)) {
//                    if (start.loc.x <= end.loc.x) {
                        normalizedRoutes[normalizePoint(start.loc) to normalizePoint(end.loc)] = distance.toLong()
//                    }
                }
            }
        }
        return normalizedRoutes
    }

    fun part2(input: String): String {
        TODO("Implement Day 12, part 2")
    }

    fun parseInput(input: String): Map<String, Pair<List<String>, List<String>>> {
        val rooms = mutableMapOf<String, Pair<List<String>, List<String>>>()
        val roomSections = input.split("\n\n\n")
        roomSections.forEach { section ->
            val blocks = section.split("\n\n")
            val roomName = blocks[0].substringAfter("Room \"").substringBefore("\":")
            val recursiveMode = blocks[1].lines()
            val mundaneMode = blocks[2].lines()
            rooms[roomName] = Pair(recursiveMode, mundaneMode)

        }
        return rooms
    }
}

fun main() {
    val puzzle = Day12()

    val example = Example(
        input = """
            Room "T":

            92tt9
            2929t
            TTt2T
            ttt29
            99t9t

            ##.##
            ##..#
            ..#..
            #...#
            ##.##


            Room "t":

            t9tt9
            9t2tt
            t9t9t
            tt22t
            9tt29

            ##.##
            ##..#
            ..#..
            #..##
            ##.##


            Room "9":

            92229
            ttt9t
            t2ttt
            t9t29
            9tt9t

            ##.##
            ###.#
            ..#..
            #.###
            ##.##


            Room "2":

            92299
            222t2
            222t2
            9t222
            29229

            ##.##
            #..##
            ..#..
            ##..#
            ##.##
        """.trimIndent(),
        expected = "19472200"
    )

//    puzzle.addExample(1, example)
    puzzle.execute()
}
