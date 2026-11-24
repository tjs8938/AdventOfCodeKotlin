package AdventOfCodeKotlin.framework

abstract class PuzzleAPI(val params: ParamProvider) {

    val cache = PuzzleCache(params)

    fun get(user: User, part: Int): String {
        var input = cache.getInput(user, part)
        if (input == null) {
            input = getInternal(user, part)
            cache.setInput(input, part, user)
        }
        return input
    }

    abstract fun getInternal(user: User, part: Int): String

    fun post(answer: String, part: Int, user: User): String {
        var response = cache.getResponse(answer, part, user)
        if (response == null) {
            try {
                response = postInternal(answer, part, user)
                cache.setResponse(answer, part, response, user)
            } catch (e: Exception) {
                println("Error posting answer: ${e.message}")
                throw e
            }
        }
        println(response)
        return response
    }

    abstract fun postInternal(answer: String, part: Int, user: User): String

}