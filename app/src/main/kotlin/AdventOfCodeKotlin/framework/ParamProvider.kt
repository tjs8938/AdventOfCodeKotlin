package AdventOfCodeKotlin.framework

abstract class ParamProvider : HashMap<String, String>() {
    abstract fun getFilePath(): String
}