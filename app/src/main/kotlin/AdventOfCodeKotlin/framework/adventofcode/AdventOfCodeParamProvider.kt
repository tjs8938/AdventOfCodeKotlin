package AdventOfCodeKotlin.framework.adventofcode

import AdventOfCodeKotlin.framework.ParamProvider

class AdventOfCodeParamProvider(year: Int, day: Int) : ParamProvider() {
    override fun getFilePath(): String {
        return "aoc\\${get("year")}\\Day${get("day")}"
    }

    init {
        this["year"] = year.toString()
        this["day"] = day.toString()
    }
}