package AdventOfCodeKotlin.framework.adventofcode

import AdventOfCodeKotlin.framework.ParamProvider
import AdventOfCodeKotlin.framework.PuzzleAPI
import AdventOfCodeKotlin.framework.User
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup

class AdventOfCodeAPI(params: ParamProvider) : PuzzleAPI(params) {

    companion object {
        private const val URL = "https://adventofcode.com/%s/day/%s"
        private const val INPUT_URL = "${URL}/input"
        private const val SUBMIT_URL = "${URL}/answer"
    }

    override fun getInternal(user: User, part: Int): String {
        val client = OkHttpClient()

        val request = Request.Builder()
            .url(String.format(INPUT_URL, params["year"], params["day"]))
            .header("Cookie", "session=${user["token"]}")
            .build()

        return client.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                response.body!!.string().trim()
            } else {
                println("Request failed with status: ${response.code}")
                response.message
            }
        }
    }

    override fun postInternal(answer: String, part: Int, user: User): String {
        val client = OkHttpClient()

        val formBody = FormBody.Builder()
            .add("level", part.toString())
            .add("answer", answer)
            .build()

        val request = Request.Builder()
            .url(String.format(SUBMIT_URL, params["year"], params["day"]))
            .header("Cookie", "session=${user["token"]}")
            .post(formBody)
            .build()

        return client.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                val parsed = Jsoup.parse(response.body?.string()!!)
                parsed.allElements.find { it.tagName() == "article" }?.text()!!
            } else {
                println("Request failed with status: ${response.code}")
                response.message
            }
        }
    }
}