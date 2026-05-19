package AdventOfCodeKotlin.framework.everybodycodes

import AdventOfCodeKotlin.framework.ParamProvider

class EverybodyCodesParamProvider(event: Int, quest: Int) : ParamProvider() {
    override fun getFilePath(): String {
        return "ec\\${get("event")}\\Day${get("quest")}"
    }

    init {
        this["event"] = event.toString()
        this["quest"] = quest.toString()
    }
}