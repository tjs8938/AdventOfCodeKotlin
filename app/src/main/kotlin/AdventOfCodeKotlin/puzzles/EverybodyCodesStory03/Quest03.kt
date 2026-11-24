package AdventOfCodeKotlin.puzzles.EverybodyCodesStory03

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle
import AdventOfCodeKotlin.framework.getAsString

class Quest03 : EverybodyCodesPuzzle(3, 3) {

    init {
        funcPart1 = ::part1
        funcPart2 = ::part2
        funcPart3 = ::part3
    }

    class Node(
        val id: Int,
        val plug: String,
        val data: String
    ) {
        val branches = mutableMapOf<String, Node>()
        val sockets = mutableMapOf<String, Socket>()

        var leftSocket: Socket
            get() = sockets["left"]!!
            set(value) {
                sockets["left"] = value
            }

        var rightSocket: Socket
            get() = sockets["right"]!!
            set(value) {
                sockets["right"] = value
            }

        override fun toString(): String {
            return "Node(id=$id)"
        }


    }

    class Socket(val type: String, val side: String, val parent: Node) {
        lateinit var prev: Socket
        lateinit var next: Socket

        var plugged: Node? = null
            set(value) {
                field = value
                parent.branches[side] = value!!
            }

        fun formsStrongBond(n: Node): Boolean {
            return type == n.plug
        }

        fun formsWeakBond(n: Node): Boolean {
            val aSplit = type.split(" ")
            val bSplit = n.plug.split(" ")

            return type != n.plug && (aSplit[0] == bSplit[0] || aSplit[1] == bSplit[1])
        }

        fun formsBond(n: Node): Boolean {
            return formsStrongBond(n) || formsWeakBond(n)
        }

        fun hasStrongBond(): Boolean {
            return plugged != null && formsStrongBond(plugged!!)
        }

        fun hasWeakBond(): Boolean {
            return plugged != null && !formsStrongBond(plugged!!) && formsWeakBond(plugged!!)
        }

        fun plugIn(n: Node): Socket {
            val oldPlugged = this.plugged
            plugged = n


            val socketAfterInsertedNode = if (oldPlugged != null) {
                var farthestRight = oldPlugged.rightSocket
                while (farthestRight.plugged != null) {
                    farthestRight = farthestRight.plugged!!.rightSocket
                }
                farthestRight.next
            } else {
                next
            }

            var rightmostOfPluggedInNode = n.rightSocket
            while (rightmostOfPluggedInNode.plugged != null) {
                rightmostOfPluggedInNode = rightmostOfPluggedInNode.plugged!!.rightSocket
            }

            next = n.leftSocket
            n.leftSocket.prev = this

            rightmostOfPluggedInNode.next = socketAfterInsertedNode
            socketAfterInsertedNode.prev = rightmostOfPluggedInNode

            return socketAfterInsertedNode
        }
    }

    class InOrderIterator(val start: Node) {
        var index = 0

        fun <T> mapIndexed(mapper: (Int, Node) -> T): List<T> {
            val result = mutableListOf<T>()
            recurse(mapper, start, result)
            return result
        }

        fun <T> recurse(mapper: (Int, Node) -> T, current: Node, l: MutableList<T>) {
            current.branches["left"]?.let { recurse(mapper, it, l) }
            l.add(mapper(index, current))
            index++
            current.branches["right"]?.let { recurse(mapper, it, l) }
        }
    }

    fun part1(input: String): String {
        return getChecksum(input) { a, b -> a == b }
    }

    fun part2(input: String): String {
        return getChecksum(input) { a, b ->
            val aSplit = a.split(" ")
            val bSplit = b.split(" ")

            aSplit[0] == bSplit[0] || aSplit[1] == bSplit[1]
        }
    }

    fun getChecksum(input: String, pred: (String, String) -> Boolean): String {

        val nodes = parseInputs(input)

        val rootNode = nodes[0]
        var firstSocket = nodes[0].sockets["left"]!!

        nodes.drop(1).forEach { node ->
            var currentSocket: Socket? = firstSocket
            while (currentSocket != null) {
                if (pred(currentSocket.type, node.plug)) {
                    currentSocket.plugged = node

                    if (currentSocket == firstSocket) {
                        firstSocket = node.leftSocket
                    }

                    currentSocket.prev.next = node.leftSocket
                    node.leftSocket.prev = currentSocket.prev

                    currentSocket.next.prev = node.rightSocket
                    node.rightSocket.next = currentSocket.next
                    break
                }
                currentSocket = currentSocket.next
            }
        }

        return InOrderIterator(rootNode).mapIndexed { i, node -> (i + 1) * node.id }.sum().toString()
    }

    fun part3(input: String): String {

        val nodes = parseInputs(input)

        val rootNode = nodes[0]

        nodes.drop(1).forEach { node ->
            var currentSocket: Socket = rootNode.leftSocket
            var currentNode: Node? = node
            while (currentNode != null) {

                if (currentSocket.plugged == null && currentSocket.formsBond(currentNode)) {
                    // plug in the current node
                    currentSocket.plugIn(currentNode)

                    // no previous bond, so we're done
                    break
                } else if (currentSocket.plugged != null && currentSocket.hasWeakBond() && currentSocket.formsStrongBond(currentNode)) {
                    // save off currently plugged-in node
                    val oldPluggedIn = currentSocket.plugged

                    // plug in the current node
                    currentSocket = currentSocket.plugIn(currentNode)

                    // replacing a node, so keep going with the node that was just unplugged
                    currentNode = oldPluggedIn
                } else {
                    currentSocket = currentSocket.next
                }
            }
        }

        return InOrderIterator(rootNode).mapIndexed { i, node -> (i + 1) * node.id }.sum().toString()
    }


    private fun parseInputs(
        input: String
    ): List<Node> = input.getAsString().map { line ->
        val regex = Regex("id=([0-9]*), plug=([^,]*), leftSocket=([^,]*), rightSocket=([^,]*), data=(.*)")


        regex.matchEntire(line)!!
            .destructured
            .let { (id, plug, leftSocket, rightSocket, data) ->
                val n = Node(id.toInt(), plug, data)

                val lSocket = Socket(leftSocket, "left", n)
                val rSocket = Socket(rightSocket, "right", n)
                lSocket.prev = rSocket
                lSocket.next = rSocket
                rSocket.prev = lSocket
                rSocket.next = lSocket

                n.leftSocket = lSocket
                n.rightSocket = rSocket

                n
            }
    }
}

fun main() {
    val quest03 = Quest03()
    quest03.addExample(
        1, Example(
            "43",
            """
            id=1, plug=BLUE HEXAGON, leftSocket=GREEN CIRCLE, rightSocket=BLUE PENTAGON, data=?
            id=2, plug=GREEN CIRCLE, leftSocket=BLUE HEXAGON, rightSocket=BLUE CIRCLE, data=?
            id=3, plug=BLUE PENTAGON, leftSocket=BLUE CIRCLE, rightSocket=BLUE CIRCLE, data=?
            id=4, plug=BLUE CIRCLE, leftSocket=RED HEXAGON, rightSocket=BLUE HEXAGON, data=?
            id=5, plug=RED HEXAGON, leftSocket=GREEN CIRCLE, rightSocket=RED HEXAGON, data=?
        """.trimIndent()
        )
    )

    quest03.addExample(3, Example(
        "38",
        """
            id=1, plug=RED TRIANGLE, leftSocket=RED TRIANGLE, rightSocket=RED TRIANGLE, data=?
            id=2, plug=GREEN TRIANGLE, leftSocket=BLUE CIRCLE, rightSocket=GREEN CIRCLE, data=?
            id=3, plug=BLUE PENTAGON, leftSocket=BLUE CIRCLE, rightSocket=GREEN CIRCLE, data=?
            id=4, plug=RED TRIANGLE, leftSocket=BLUE PENTAGON, rightSocket=GREEN PENTAGON, data=?
            id=5, plug=RED PENTAGON, leftSocket=GREEN CIRCLE, rightSocket=GREEN CIRCLE, data=?
        """.trimIndent()
    ))

    quest03.addExample(
        3, Example(
            "60",
            """
        id=1, plug=RED TRIANGLE, leftSocket=BLUE TRIANGLE, rightSocket=GREEN TRIANGLE, data=?
        id=2, plug=GREEN TRIANGLE, leftSocket=BLUE CIRCLE, rightSocket=GREEN CIRCLE, data=?
        id=3, plug=BLUE PENTAGON, leftSocket=BLUE CIRCLE, rightSocket=GREEN CIRCLE, data=?
        id=4, plug=RED TRIANGLE, leftSocket=BLUE PENTAGON, rightSocket=GREEN PENTAGON, data=?
        id=5, plug=BLUE TRIANGLE, leftSocket=GREEN CIRCLE, rightSocket=RED CIRCLE, data=?
        id=6, plug=BLUE TRIANGLE, leftSocket=GREEN CIRCLE, rightSocket=RED CIRCLE, data=?
    """.trimIndent()
        )
    )
    quest03.execute()
}