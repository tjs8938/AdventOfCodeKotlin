package AdventOfCodeKotlin.puzzles.EverybodyCodesStory03

import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle

class Quest03 : EverybodyCodesPuzzle(3, 3) {

    init {
        funcPart1 = ::part1
    }

    fun part1(input: String) : String? {
        println(input)
        return ""
    }
}

fun main() {
    val quest03 = Quest03()
    quest03.execute()
}