package AdventOfCodeKotlin.puzzles.EverybodyCodes2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle
import AdventOfCodeKotlin.framework.getAsGrid
import AdventOfCodeKotlin.util.CardinalDirection
import AdventOfCodeKotlin.util.Direction
import AdventOfCodeKotlin.util.Graph.Companion.buildGraph
import AdventOfCodeKotlin.util.Mover
import AdventOfCodeKotlin.util.Node
import AdventOfCodeKotlin.util.Point2d
import kotlin.collections.component1
import kotlin.collections.component2

private class Quest10 : EverybodyCodesPuzzle(2026, 10) {
    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
//        funcPart3 = ::part3

        additionalData["collisionLimit"] = 10000
    }

    val collisionLimit: Int
        get() = additionalData["collisionLimit"] as Int

    class Ghost(loc: Point2d, dir: Direction) : Mover<Char, Node<Char>>(loc, dir) {
        var collisions = 0
    }

    fun part1(input: String): String {

        val ghosts = parseInput(input)

        var collisions = 0
        repeat(10) {
            ghosts.forEach { ghost ->
                if (ghost.canMoveForward()) {
                    ghost.moveForward()
                } else {
                    ghost.turnRight()
                    collisions++
                }
            }

            ghosts.groupBy { it.loc }.forEach { (_, ghostsAtLoc) ->
                if (ghostsAtLoc.size > 1) {
                    collisions += ghostsAtLoc.size
                    ghostsAtLoc.forEach { g ->
                        g.turnAround()
                    }
                }
            }
        }

        return collisions.toString()
    }

    private fun parseInput(input: String): MutableList<Ghost> {
        val ghosts = mutableListOf<Ghost>()
        val graph = buildGraph(
            input.getAsGrid(), ::Node,
            { c -> c != '#' },
            callbacks = mapOf(
                '^' to { c, node -> ghosts.add(Ghost(Point2d(node.x, node.y), CardinalDirection.NORTH)) },
                '>' to { c, node -> ghosts.add(Ghost(Point2d(node.x, node.y), CardinalDirection.EAST)) },
                'v' to { c, node -> ghosts.add(Ghost(Point2d(node.x, node.y), CardinalDirection.SOUTH)) },
                '<' to { c, node -> ghosts.add(Ghost(Point2d(node.x, node.y), CardinalDirection.WEST)) }
            ))

        ghosts.forEach { ghost ->
            ghost.graph = graph
        }
        return ghosts
    }

    fun part2(input: String): String {
        val ghosts = parseInput(input)

        var rounds = 0
        while (ghosts.isNotEmpty()) {
            ghosts.forEach { ghost ->
                if (ghost.canMoveForward()) {
                    ghost.moveForward()
                } else {
                    ghost.turnRight()
                    ghost.collisions++
                }
            }

            ghosts
                .filter { it.collisions < collisionLimit }
                .groupBy { it.loc }.forEach { (_, ghostsAtLoc) ->
                if (ghostsAtLoc.size > 1) {
                    ghostsAtLoc.forEach { g ->
                        g.turnAround()
                        g.collisions++
                    }
                }
            }

            ghosts.removeIf { it.collisions >= collisionLimit }
            rounds++
        }

        return rounds.toString()
    }
    fun part3(input: String): String = TODO("Implement part 3")
}

fun main() {
    val puzzle = Quest10()


    puzzle.addExample(
        1, Example(
            "29",
            """
            ###########
            #####.#####
            ###.....###
            ##.......##
            ##.>>.<<.##
            #v...>...v#
            ##...v...##
            ##.......##
            ###.....###
            #####.#####
            ###########
        """.trimIndent()
        )
    )
    puzzle.execute()
}
