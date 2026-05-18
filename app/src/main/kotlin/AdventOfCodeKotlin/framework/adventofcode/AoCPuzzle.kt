package AdventOfCodeKotlin.framework.adventofcode

import AdventOfCodeKotlin.framework.AoCUser
import AdventOfCodeKotlin.framework.Puzzle

open class AoCPuzzle(year: Int, day: Int) : Puzzle(AdventOfCodeAPI(AdventOfCodeParamProvider(year, day))) {
    override fun userType(): Class<AoCUser> = AoCUser::class.java
}