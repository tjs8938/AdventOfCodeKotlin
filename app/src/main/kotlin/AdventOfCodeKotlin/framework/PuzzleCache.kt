package AdventOfCodeKotlin.framework

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import java.io.File

class PuzzleCache(val params: ParamProvider) {

    companion object {
        private const val RESOURCE_PATH = "C:\\personal\\AdventOfCodeKotlin\\app\\src\\main\\resources"
    }

    val mapper = jacksonObjectMapper()


    fun getInput(user: User, part: Int): String? {
        return getInputMap(user)[part]
    }

    fun setInput(input: String, part: Int, user: User) {
        val inputMap = getInputMap(user)
        inputMap[part] = input.trim()
        mapper.writeValue(inputFile(user), inputMap)
    }

    fun getResponse(
        answer: String,
        part: Int,
        user: User
    ): String? {
        return getResponseMap(user)[part]?.get(answer)
    }

    fun setResponse(answer: String, part: Int, response: String, user: User) {
        if (response.contains("You gave an answer too recently")) {
            return
        }

        val answerMap = getResponseMap(user)
        val partAnswers = answerMap.getOrPut(part) { mutableMapOf() }
        partAnswers[answer] = response
        mapper.writeValue(submissionFile(user), answerMap)
    }

    private fun getInputMap(user: User): MutableMap<Int, String> {
        val inputFile = inputFile(user)
        val inputs: MutableMap<Int, String> = if (inputFile.exists()) {
            mapper.readValue(inputFile.readText())
        } else {
            mutableMapOf()
        }
        return inputs
    }

    private fun getResponseMap(user: User): MutableMap<Int, MutableMap<String, String>> {
        val submissionFile = submissionFile(user)
        val submissions: MutableMap<Int, MutableMap<String, String>> = if (submissionFile.exists()) {
            mapper.readValue(submissionFile.readText())
        } else {
            mutableMapOf()
        }
        return submissions
    }

    private fun inputFile(user: User): File {
        val inputFilename = "${RESOURCE_PATH}\\${params.getFilePath()}\\${user.getUserId()}\\input.json"

        val inputFile = File(inputFilename)
        if (!inputFile.exists()) {
            File("${RESOURCE_PATH}\\${params.getFilePath()}\\${user.getUserId()}").mkdirs()
        }
        return inputFile
    }

    private fun submissionFile(user: User): File {
        val submissionFilename = "${RESOURCE_PATH}\\${params.getFilePath()}\\${user.getUserId()}\\submissions.json"

        val submissionFile = File(submissionFilename)
        return submissionFile
    }
}