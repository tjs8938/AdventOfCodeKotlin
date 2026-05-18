package AdventOfCodeKotlin.puzzles.AoC2025

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.adventofcode.AoCPuzzle
import AdventOfCodeKotlin.util.Point2d

class Day12NewFramework : AoCPuzzle(2025, 12) {

    companion object {

        class Region(val width: Int, val height: Int, val presentCounts: List<Int>) {}

        class Present(val id: Int, val shape: Set<Point2d>) {

            val width: Long
                get() = shape.maxOf { it.x } + 1
            val height: Long
                get() = shape.maxOf { it.y } + 1

            fun rotate(): Present {
                val newShape = shape.map { Point2d(-it.y + height - 1, it.x) }.toSet()
                return Present(id, newShape)
            }

            fun flip(): Present {
                val newShape = shape.map { Point2d(it.x, -it.y + height - 1) }.toSet()
                return Present(id, newShape)
            }

            fun translate(offset: Point2d): Present {
                val newShape = shape.map { it + offset }.toSet()
                return Present(id, newShape)
            }

            fun allOrientations(): Set<Present> {
                val orientations = mutableSetOf<Present>()
                var current = this
                repeat(4) {
                    orientations.add(current)
                    orientations.add(current.flip())
                    current = current.rotate()
                }
                return orientations
            }

            override fun toString(): String {
                val strBuilder = StringBuilder("")
                (0 until height).forEach { y ->
                    (0 until width).forEach { x ->
                        if (Point2d(x, y) in shape) {
                            strBuilder.append("#")
                        } else {
                            strBuilder.append(".")
                        }
                    }
                    strBuilder.append("\n")
                }
                return strBuilder.toString()
            }

            override fun equals(other: Any?): Boolean {
                if (this === other) return true
                if (javaClass != other?.javaClass) return false

                other as Present

                if (id != other.id) return false
                if (shape != other.shape) return false

                return true
            }

            override fun hashCode(): Int {
                var result = id
                result = 31 * result + shape.hashCode()
                return result
            }


        }
    }

    init {
        funcPart1 = ::part1
    }

    fun part1(input: String): String? {
        // Alternative implementation for part 1 if needed
        val inputBlocks = input.split("\n\n")
        val regionStrings = inputBlocks.last().lines()
        val regions = regionStrings.map {
            val parts = it.split(": ")
            val dims = parts[0].split("x").map { it.toInt() }
            val counts = parts[1].split(" ").map { it.toInt() }
            Region(dims[0], dims[1], counts)
        }

        val presents = inputBlocks.dropLast(1).map { block ->
            val lines = block.lines()
            val id = lines[0].dropLast(1).toInt()
            val shape = mutableSetOf<Point2d>()
            lines.drop(1).forEachIndexed { y, line ->
                line.forEachIndexed { x, c ->
                    if (c == '#') {
                        shape.add(Point2d(x.toLong(), y.toLong()))
                    }
                }
            }
            Present(id, shape)
        }

        return regions.count { region ->
            val area = region.height * region.width
            val presentArea = region.presentCounts.mapIndexed { index, count ->
                count * presents[index].shape.size
            }.sum()
            area >= presentArea
        }.toString()

    }
}

fun main() {
    val puzzle = Day12NewFramework()

//    puzzle.addExample(1, Example("2",
//        """
//        0:
//        ###
//        ##.
//        ##.
//
//        1:
//        ###
//        ##.
//        .##
//
//        2:
//        .##
//        ###
//        ##.
//
//        3:
//        ##.
//        ###
//        ##.
//
//        4:
//        ###
//        #..
//        ###
//
//        5:
//        ###
//        .#.
//        ###
//
//        4x4: 0 0 0 0 2 0
//        12x5: 1 0 1 0 2 2
//        12x5: 1 0 1 0 3 2
//    """.trimIndent()))
    puzzle.execute()
}

