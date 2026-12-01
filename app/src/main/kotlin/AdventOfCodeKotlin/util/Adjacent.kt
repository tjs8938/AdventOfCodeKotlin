package AdventOfCodeKotlin.util

abstract class Adjacent<T : Adjacent<T>> {

    val neighbors: MutableList<T> = mutableListOf()

    fun addNeighbor(n: T) {
        neighbors.add(n)
        n.neighbors.add(this as T)
    }

    fun removeNeighbor(n: T) {
        neighbors.remove(n)
        n.neighbors.remove(this as T)
    }

    companion object {
        fun <T : Adjacent<T>> buildRouteTable(nodes: List<T>, condition: (T, T)-> Boolean = { _, _ -> true}):
                Map<T, Map<T, Int>> {
            val routeTable = mutableMapOf<T, MutableMap<T, Int>>()
            nodes.forEach { node ->
                routeTable[node] = mutableMapOf()
                routeTable[node]!![node] = 0
                val processed = mutableSetOf(node)
                var toProcess = node.neighbors.filter { n: T -> condition(node, n) }.toSet()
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