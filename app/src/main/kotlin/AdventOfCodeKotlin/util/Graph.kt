package AdventOfCodeKotlin.util

import AdventOfCodeKotlin.util.deprecated.OldAdjacent

class OldGraph<V, T : OldNode<V>>(val width: Int, val height: Int) : HashMap<Pair<Int, Int>, T>() {
    companion object {

        fun <V> cardinalNeighbor(a: OldNode<V>, b: OldNode<V>): Boolean {
            return (a.x == b.x || a.y == b.y)
        }

        fun <V, T : OldNode<V>> buildGraph(
            input: List<List<V>>,
            initialize: (Int, Int, V) -> T,
            includePredicate: (V) -> Boolean = { true },
            callbacks: Map<V, (V, T) -> Unit> = mapOf(),
            neighborPredicate: (T, T) -> Boolean = ::cardinalNeighbor
        ): OldGraph<V, T> {
            val allNodes = OldGraph<V, T>(input[0].size, input.size)

            input.forEachIndexed { rowIndex, row ->
                row.forEachIndexed { colIndex, cell ->
                    if (includePredicate(cell)) {
                        val node = initialize(colIndex, rowIndex, cell)
                        allNodes[rowIndex to colIndex] = node
                        allNodes[rowIndex to colIndex - 1]?.let {
                            if (neighborPredicate(node, it)) node.addNeighbor(it)
                        }
                        allNodes[rowIndex - 1 to colIndex]?.let {
                            if (neighborPredicate(node, it)) node.addNeighbor(it)
                        }
                        allNodes[rowIndex - 1 to colIndex - 1]?.let {
                            if (neighborPredicate(node, it)) node.addNeighbor(it)
                        }
                        allNodes[rowIndex - 1 to colIndex + 1]?.let {
                            if (neighborPredicate(node, it)) node.addNeighbor(it)
                        }
                        callbacks[cell]?.let { it(cell, node) }
                    }
                }
            }

            return allNodes
        }
    }

}

class Graph<V, T : Node<V>>(val width: Int, val height: Int) : HashMap<Point2d, T>() {
    companion object {

        fun <V> cardinalNeighbor(a: Node<V>, b: Node<V>): Boolean {
            return (a.loc.x == b.loc.x || a.loc.y == b.loc.y)
        }

        fun <V, T : Node<V>> buildGraph(
            input: List<List<V>>,
            initialize: (Point2d, V) -> T,
            includePredicate: (V) -> Boolean = { true },
            callbacks: Map<V, (V, T) -> Unit> = mapOf(),
            neighborPredicate: (T, T) -> Boolean = ::cardinalNeighbor
        ): Graph<V, T> {
            val allNodes = Graph<V, T>(input[0].size, input.size)

            input.forEachIndexed { rowIndex, row ->
                row.forEachIndexed { colIndex, cell ->
                    if (includePredicate(cell)) {
                        val node = initialize(Point2d(colIndex, rowIndex), cell)
                        allNodes[Point2d(colIndex, rowIndex)] = node
                        allNodes[Point2d(colIndex - 1, rowIndex)]?.let {
                            if (neighborPredicate(node, it)) node.addNeighbor(it)
                        }
                        allNodes[Point2d(colIndex, rowIndex - 1)]?.let {
                            if (neighborPredicate(node, it)) node.addNeighbor(it)
                        }
                        allNodes[Point2d(colIndex - 1, rowIndex - 1)]?.let {
                            if (neighborPredicate(node, it)) node.addNeighbor(it)
                        }
                        allNodes[Point2d(colIndex + 1, rowIndex - 1)]?.let {
                            if (neighborPredicate(node, it)) node.addNeighbor(it)
                        }
                        callbacks[cell]?.let { it(cell, node) }
                    }
                }
            }

            return allNodes
        }
    }

}

open class Node<V>(val loc: Point2d, val value: V) : Adjacent<Node<V>>() {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Node<V>

        if (loc != other.loc) return false

        return true
    }

    override fun hashCode(): Int {
        return loc.hashCode()
    }

    override fun toString(): String {
        return "Node(x=${loc.x}, y=${loc.y}, label=$value)"
    }

    fun getNeighborNodes(): List<Node<V>> {
        return neighbors.map { it }
    }
}

open class OldNode<V>(val x: Int, val y: Int, val value: V) : OldAdjacent() {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as OldNode<V>

        if (x != other.x) return false
        if (y != other.y) return false

        return true
    }

    override fun hashCode(): Int {
        var result = x
        result = 31 * result + y
        return result
    }

    override fun toString(): String {
        return "Node(x=$x, y=$y, label=$value)"
    }

    fun getNeighborNodes(): List<OldNode<V>> {
        return neighbors.map { it as OldNode<V> }
    }
}

open class Node3d(x: Int, y: Int, val z: Int, label: Char) : OldNode<Char>(x, y, label) {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Node3d

        if (x != other.x) return false
        if (y != other.y) return false
        if (z != other.z) return false

        return true
    }

    override fun hashCode(): Int {
        var result = x
        result = 31 * result + y
        result = 31 * result + z
        return result
    }

    override fun toString(): String {
        return "Node3d(x=$x, y=$y, z=$z, label=$value)"
    }
}

class OldIntNode(x: Int, y: Int, c: Char) : OldNode<Char>(x, y, c) {
    val pos: Pair<Int, Int> = y to x
    val intValue: Int = if (c.isDigit()) {
        c.digitToInt()
    } else {
        0
    }
}

class IntNode(loc: Point2d, c: Char) : Node<Char>(loc, c) {
    val intValue: Int = if (c.isDigit()) {
        c.digitToInt()
    } else {
        0
    }
}