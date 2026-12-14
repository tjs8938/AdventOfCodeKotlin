package AdventOfCodeKotlin.util.deprecated

abstract class OldAdjacent {

    val neighbors: MutableList<OldAdjacent> = mutableListOf()

    fun addNeighbor(n: OldAdjacent) {
        neighbors.add(n)
        n.neighbors.add(this)
    }

    companion object {
        fun buildRouteTable(nodes: List<OldAdjacent>, condition: (OldAdjacent, OldAdjacent)-> Boolean = { _, _ -> true}):
                Map<OldAdjacent, Map<OldAdjacent, Int>> {
            val routeTable = mutableMapOf<OldAdjacent, MutableMap<OldAdjacent, Int>>()
            nodes.forEach { node ->
                routeTable[node] = mutableMapOf()
                routeTable[node]!![node] = 0
                val processed = mutableSetOf(node)
                var toProcess = node.neighbors.filter { n -> condition(node, n) }.toSet()
                var distance = 0
                while (toProcess.isNotEmpty()) {
                    distance++

                    routeTable[node]!!.putAll(toProcess.map { it to distance })
                    processed.addAll(toProcess)
                    toProcess = toProcess.flatMap { start ->
                        start.neighbors.filter { n -> n !in processed && condition(start, n) }
                    }.toSet()
                }
            }
            return routeTable
        }
    }
}