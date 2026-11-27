package AdventOfCodeKotlin.util

open class Direction(x: Long, y: Long) : Point2d(x, y) {

    operator fun times(scale: Long) = Direction(x * scale, y * scale)

    open fun entries(): List<Direction> = listOf()

    fun turnLeft(count: Int = 1) : Direction {
        val list = entries()
        val index = list.indexOfFirst { it == this }
        val newIndex = (index - count).mod(list.size)
        return list[newIndex]
    }

    fun turnRight(count: Int = 1) : Direction {
        val list = entries()
        val index = list.indexOfFirst { it == this }
        val newIndex = (index + count).mod(list.size)
        return list[newIndex]
    }

    fun reverse(): Direction {
        return turnLeft(entries().size / 2)
    }
}

class CardinalDirection(x: Long, y: Long) : Direction(x, y) {
    companion object {
        val NORTH = CardinalDirection(0, -1)
        val EAST = CardinalDirection(1, 0)
        val SOUTH = CardinalDirection(0, 1)
        val WEST = CardinalDirection(-1, 0)
    }

    override fun entries(): List<Direction> {
        return listOf(NORTH, EAST, SOUTH, WEST)
    }
}

class CompassDirection(x: Long, y: Long) : Direction(x, y) {
    companion object {
        val NORTH = CompassDirection(0, -1)
        val NORTHEAST = CompassDirection(1, -1)
        val EAST = CompassDirection(1, 0)
        val SOUTHEAST = CompassDirection(1, 1)
        val SOUTH = CompassDirection(0, 1)
        val SOUTHWEST = CompassDirection(-1, 1)
        val WEST = CompassDirection(-1, 0)
        val NORTHWEST = CompassDirection(-1, -1)
    }

    override fun entries(): List<Direction> {
        return listOf(NORTH, NORTHEAST, EAST, SOUTHEAST, SOUTH, SOUTHWEST, WEST, NORTHWEST)
    }
}

class HexDirection(x: Long, y: Long) : Direction(x, y) {
    companion object {
        val NORTHEAST = HexDirection(1, -1)
        val EAST = HexDirection(2, 0)
        val SOUTHEAST = HexDirection(1, 1)
        val SOUTHWEST = HexDirection(-1, 1)
        val WEST = HexDirection(-2, 0)
        val NORTHWEST = HexDirection(-1, -1)
    }

    override fun entries(): List<Direction> {
        return listOf(NORTHEAST, EAST, SOUTHEAST, SOUTHWEST, WEST, NORTHWEST)
    }
}