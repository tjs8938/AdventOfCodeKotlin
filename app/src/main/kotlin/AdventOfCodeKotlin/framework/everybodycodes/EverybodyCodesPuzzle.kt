package AdventOfCodeKotlin.framework.everybodycodes

import AdventOfCodeKotlin.framework.EverybodyCodesUser
import AdventOfCodeKotlin.framework.Puzzle

open class EverybodyCodesPuzzle(event: Int, quest: Int) : Puzzle(EverybodyCodesAPI(EverybodyCodesParamProvider(event, quest))) {
    override fun userType(): Class<EverybodyCodesUser> = EverybodyCodesUser::class.java
}