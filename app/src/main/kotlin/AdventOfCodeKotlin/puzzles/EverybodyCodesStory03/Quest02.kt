package AdventOfCodeKotlin.puzzles.EverybodyCodesStory03

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle
import AdventOfCodeKotlin.util.deprecated.OldDirection
import AdventOfCodeKotlin.util.Point2d

class Quest02 : EverybodyCodesPuzzle(3, 2) {
    init {
//        funcPart1 = ::part1
//        funcPart2 = ::part2
        funcPart3 = ::part3
    }

    fun part1(input: String): String {
        val (start, end) = parseInput(input)
        val visited = mutableSetOf(start)

        var currentPoint = start
        var currentDir = OldDirection.NORTH
        var stepCount = 0

        while (currentPoint !in end) {
            var nextPoint = currentPoint
            while (nextPoint in visited) {
                nextPoint = currentPoint + currentDir
                currentDir = currentDir.turnRight()
            }

            currentPoint = nextPoint
            visited.add(currentPoint)
            stepCount++
        }

        return stepCount.toString()
    }

    abstract class NextStep(start: Point2d, val directionList: List<OldDirection>) {

        var currentPoint = start
        var directionCounter = 0

        fun getNextStep(visited: Set<Point2d>): Point2d {
            var nextPoint = currentPoint
            while (nextPoint in visited) {
                nextPoint = currentPoint + directionList[directionCounter]
                directionCounter = (directionCounter + 1) % directionList.size
            }

            currentPoint = nextPoint
            return currentPoint
        }
    }

    class Part2NextStep(start: Point2d) :
        NextStep(start, listOf(OldDirection.NORTH, OldDirection.EAST, OldDirection.SOUTH, OldDirection.WEST))

    class Part3NextStep(start: Point2d) : NextStep(
        start, listOf(
            OldDirection.NORTH, OldDirection.NORTH, OldDirection.NORTH,
            OldDirection.EAST, OldDirection.EAST, OldDirection.EAST,
            OldDirection.SOUTH, OldDirection.SOUTH, OldDirection.SOUTH,
            OldDirection.WEST, OldDirection.WEST, OldDirection.WEST
        )
    )

    fun part2(input: String): String {
        return common(input, ::Part2NextStep)
    }

    fun part3(input: String): String {
        return common(input, ::Part3NextStep)
    }


    fun common(input: String, stepperFactory: (Point2d) -> NextStep): String {
        val (start, vocalBones) = parseInput(input)
        val visited = mutableSetOf(start)
        visited.addAll(vocalBones)

        val surroundingVocalBones = vocalBones.flatMap { OldDirection.entries.map { dir -> it + dir } }.toMutableSet()
        surroundingVocalBones.remove(start)
        surroundingVocalBones.removeAll(vocalBones)
        testForEnclosure(visited, start, surroundingVocalBones.toMutableList(), surroundingVocalBones)

        var currentPoint = start
        val stepper = stepperFactory(start)
        var stepCount = 0

        while (surroundingVocalBones.isNotEmpty()) {
            // Find the next point to move to

            currentPoint = stepper.getNextStep(visited)
            visited.add(currentPoint)
            surroundingVocalBones.remove(currentPoint)
            stepCount++

            // Build a list of the surrounding points of the next point, based on occupancy
            val surroundingPointOccupation = mutableListOf<Boolean>()
            val emptyAdjacentPoints = mutableListOf<Point2d>()
            var circlingPoint = currentPoint
            circlingPoint += OldDirection.SOUTH
            circlingPoint += OldDirection.WEST
            OldDirection.entries.forEach { dir ->
                repeat(2) {
                    circlingPoint += dir
                    surroundingPointOccupation.add(circlingPoint in visited)
                    if (circlingPoint !in visited) {
                        emptyAdjacentPoints.add(circlingPoint)
                    }
                }
            }

            // Lazy hack since I want to treat the list as circular and check pairs of adjacent points, but I don't want to do mod math
            surroundingPointOccupation.add(surroundingPointOccupation.first())

            // Fill in corners, if both adjacent centers are filled
            (0..3).forEach { i ->
                if (surroundingPointOccupation[2 * i] && surroundingPointOccupation[2 * i + 2]) {
                    surroundingPointOccupation[2 * i + 1] = true
                }
            }

            // Determine if this next point could have blocked off a group of other points
            val countAdjacentBlocks = surroundingPointOccupation.zipWithNext().count {
                !it.first && it.second
            }

            // More than one block means that the new point could be joining 2 walls, and potentially blocking off a group of points in the middle
            if (countAdjacentBlocks > 1) {
                // Find a point that is definitely outside any gaps in the shape
                testForEnclosure(visited, currentPoint, emptyAdjacentPoints, surroundingVocalBones)
            }


//            println("Steps: $stepCount -----------------------------------------------------------------")
//            val printSet = mutableSetOf(currentPoint)
//            printSet.addAll(visited)
//            printSet.addAll(vocalBones)
//            printSetPoints(printSet, {
//                when (it) {
//                    currentPoint -> '@'
//                    in vocalBones -> '#'
//                    in visited -> '+'
//                    else -> '.'
//                }
//            })

        }

        return stepCount.toString()
    }

    private fun testForEnclosure(
        visited: MutableSet<Point2d>,
        currentPoint: Point2d,
        emptyAdjacentPoints: MutableList<Point2d>,
        surroundingVocalBones: MutableSet<Point2d>
    ) {
        val outsidePoint = visited.filter { it.x == currentPoint.x }.maxBy { it.y } + OldDirection.SOUTH

        // Search the potentially-blocked points to see if they're truly blocked
        while (emptyAdjacentPoints.isNotEmpty()) {
            val testPoint = emptyAdjacentPoints.removeAt(0)
            val reachablePoints = mutableSetOf(testPoint)
            while (outsidePoint !in reachablePoints) {
                val nextSteps = reachablePoints.flatMap { OldDirection.entries.map { dir -> it + dir } }
                    .filter { it !in visited && it !in reachablePoints }
                if (nextSteps.isEmpty()) {
                    // Couldn't reach the outside, this group must be blocked off
                    // Add a group of blocked points to the "visited" set, they've all been hit with the sound at once
                    visited.addAll(reachablePoints)
                    surroundingVocalBones.removeAll(reachablePoints)
                    break
                }
                reachablePoints.addAll(nextSteps)
            }
            emptyAdjacentPoints.removeAll(reachablePoints)
        }
    }

    private fun printSetPoints(points: Set<Point2d>, charMapper: (Point2d) -> Char) {
        val minX = points.minBy { it.x }.x
        val maxX = points.maxBy { it.x }.x
        val minY = points.minBy { it.y }.y
        val maxY = points.maxBy { it.y }.y
        (minY..maxY).forEach { y ->
            (minX..maxX).forEach { x ->
                print(charMapper(Point2d(x, y)))
            }
            println()
        }
    }

    private fun parseInput(input: String): Pair<Point2d, Set<Point2d>> {
        var start: Point2d? = null
        val vocalBones = mutableSetOf<Point2d>()

        input.lines().forEachIndexed { index, line ->
            line.forEachIndexed { charIndex, c ->
                when (c) {
                    '@' -> start = Point2d(charIndex.toLong(), index.toLong())
                    '#' -> vocalBones.add(Point2d(charIndex.toLong(), index.toLong()))
                }
            }
        }
        return start!! to vocalBones
    }
}

fun main() {
    val puzzle = Quest02()
    puzzle.addExample(
        1, Example(
            "12",
            """
                .......
                .......
                .......
                .#.@...
                .......
                .......
                .......
            """.trimIndent()
        )
    )

    puzzle.addExample(
        2, Example(
            "47",
            """
            .......
            .......
            .......
            .#.@...
            .......
            .......
            .......
        """.trimIndent()
        )
    )

    puzzle.addExample(
        3, Example(
            "87",
            """
            .......
            .......
            .......
            .#.@...
            .......
            .......
            .......
        """.trimIndent()
        )
    )

    puzzle.addExample(
        3, Example(
            "239", """
        #..#.......#...
        ...#...........
        ...#...........
        #######........
        ...#....#######
        ...#...@...#...
        ...#.......#...
        ...........#...
        ...........#...
        #..........#...
        ##......#######
    """.trimIndent()
        )
    )

    puzzle.addExample(
        3, Example(
            "1539",
            """
            ................................................................
            .........................###.........###........................
            ....................##...###########.#####......#.......###.....
            .........##.............############....####.............##.....
            .......######..............#############.###....................
            .........##................#############.###.......##...........
            ...............##...........########....####....................
            ...............................####.#######...........##........
            ........................##################...........####.......
            ....#.........#########################.....##......######......
            ..............#.##......##....##..##.##...............##........
            ..............................##....##..........##..............
            ........####....#################..######...................##..
            ........###.....###...####..###..##...##.########...............
            .................####....###..##.##.##..###....##.....##........
            ....##...........#######.....##..##..##......#####..........#...
            ...........##......#########......#....##.######..........#####.
            ...........##........###########################....#.......#...
            .........######............##################.......#...........
            ...........##.............#########.............................
            ............#.........#############....................#........
            .....#...........##..####......###......##........#.............
            .............##................###..........#.....#.............
            ..................##...........##...................##..........
            ..........................###.####.####.........................
            ................#.###########..###.############.#...............
            .....#####....###...............................###.............
            .....#####...#############......@......#############............
            .....#########.###################################.#............
            ...###########..##.....###################.....##..##...........
            ...######...#######.##...###.........##...##...###.##...........
            .....##.########........#####..###..####.......#.########.......
            ............#########################################...........
            ..............#####################################.............
            ...............................###..............................
            ................................................................
            
        """.trimIndent()
        )
    )

    puzzle.execute()
}