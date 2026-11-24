package AdventOfCodeKotlin.framework

import java.time.Instant

abstract class Puzzle(val api: PuzzleAPI) {

    var funcPart1: ((String) -> String)? = null
    var funcPart2: ((String) -> String)? = null
    var funcPart3: ((String) -> String)? = null

    var additionalData = mutableMapOf<String, Any>()

    val examples = mutableMapOf<Int, MutableList<Example>>()

    fun addExample(part: Int, example: Example) {
        examples.getOrPut(part, ::mutableListOf).add(example)
    }

    fun get(user: User, part: Int): String {
        return api.get(user, part)
    }

    fun post(answer: String, part: Int, user: User) {
        api.post(answer, part, user)
    }

    fun execute() {
        println(api.params)
        funcPart1?.let { executePart(1, it) }
        funcPart2?.let { executePart(2, it) }
        funcPart3?.let { executePart(3, it) }
    }

    fun executePart(part: Int, solver: (String) -> String?) {
        println("Solving Part $part")
        examples[part]?.forEachIndexed { index, example ->
            val puzzleData = this.additionalData
            example.additionalData?.let { this.additionalData = it }
            val answer = solver.invoke(example.input)
            println("Example $index is $answer")
            if (answer != example.expected) {
                error("Example $index failed: expected '${example.expected}' but got '$answer'")
            }
            this.additionalData = puzzleData
        }
        User.users(userType()).forEach { user ->
            println("User ${user.getUserId()}")
            solver.let {
                val startTime = Instant.now()
                val answer = it.invoke(get(user, part))
                if (answer?.isEmpty() ?: true) {
                    return@let
                }
                println(
                    "Answer $answer - calculated in ${
                        Instant.now().toEpochMilli() - startTime.toEpochMilli()
                    } ms"
                )
                post(answer!!, part, user)
            }
        }

    }

    abstract fun userType() : Class<out User>

    fun isDebugEnabled(): Boolean {
        return additionalData["debug"] as? Boolean ?: false
    }

    fun debug(output: Any) {
        if (isDebugEnabled()) {
            print(output)
        }
    }

    fun debugln(output: Any = "") {
        if (isDebugEnabled()) {
            println(output)
        }
    }
}


fun String.getAsString(): List<String> {
    return split("\r\n", "\n")
}

fun String.getAsGrid(): List<List<Char>> {
    return getAsString().map { it.toList() }
}

fun String.getAsInt(): List<Int> {
    return getAsString().map { it.toInt() }
}