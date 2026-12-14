package AdventOfCodeKotlin.util.deprecated

import AdventOfCodeKotlin.puzzles.AoC2022.plus
import AdventOfCodeKotlin.util.OldGraph
import AdventOfCodeKotlin.util.OldNode

open class OldMover<V, T: OldNode<V>>(var loc: Pair<Int, Int>, var dir: OldDirection, val graph: OldGraph<V, T>? = null) {
    fun move(dir: OldDirection, count: Int = 1) {
        loc + (dir * count)
    }

    fun moveForward(count: Int = 1) {
        move(dir, count)
    }

    fun canMove(dir: OldDirection): Boolean {
        return graph?.containsKey((dir + loc)) ?: true
    }

    fun canMoveForward(): Boolean {
        return canMove(dir)
    }

    fun turnRight() {
        dir = dir.turnRight()
    }

    fun turnLeft() {
        dir = dir.turnLeft()
    }

    fun isAtEdge(): Boolean {
        if (graph == null) return false
        return when(dir) {
            OldDirection.NORTH -> loc.first == 0
            OldDirection.EAST -> loc.second == graph.width - 1
            OldDirection.SOUTH -> loc.first == graph.height - 1
            OldDirection.WEST -> loc.second == 0
        }
    }

    override fun toString(): String {
        return "Mover(loc=$loc, dir=$dir)"
    }
}