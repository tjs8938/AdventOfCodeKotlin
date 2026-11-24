package AdventOfCodeKotlin.framework.everybodycodes

import AdventOfCodeKotlin.framework.ParamProvider
import AdventOfCodeKotlin.framework.PuzzleAPI
import AdventOfCodeKotlin.framework.User
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import kotlinx.serialization.Serializable
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import java.nio.charset.StandardCharsets
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody


class EverybodyCodesAPI(params: ParamProvider) : PuzzleAPI(params) {

    val client = OkHttpClient()
    val mapper = jacksonObjectMapper()

    companion object {
        private const val INPUT_URL = "https://everybody.codes/assets/%s/%s/input/%s.json"
        private const val KEY_URL = "https://api.everybody.codes/event/%s/quest/%s"
        private const val SUBMIT_URL = "https://api.everybody.codes/event/%s/quest/%s/part/%s/answer"
    }

    override fun getInternal(user: User, part: Int): String {

        val input = getEncryptedInput(user, part)
        val key = getKey(user, part)

        val decrypted = decrypt(key, input)
        return decrypted!!
    }

    private fun getEncryptedInput(user: User, part: Int) : String {
        val inputRequest = Request.Builder()
            .url(String.format(INPUT_URL, params["event"], params["quest"], user["seed"]))
            .header("Cookie", "everybody-codes=${user["token"]}")
            .build()

        return client.newCall(inputRequest).execute().use { response ->
            if (response.isSuccessful) {
                val mapString = response.body!!.string().trim()
                val inputMap: Map<String, String> = mapper.readValue(mapString)
                return inputMap[part.toString()]!!
            } else {
                println("Request failed with status: ${response.code}")
                response.message
            }
        }
    }

    private fun getKey(user: User, part: Int) : String {
        val keyRequest = Request.Builder()
            .url(String.format(KEY_URL, params["event"], params["quest"]))
            .header("Cookie", "everybody-codes=${user["token"]}")
            .build()

        return client.newCall(keyRequest).execute().use { response ->
            if (response.isSuccessful) {
                val mapString = response.body!!.string().trim()
                val keyMap: Map<String, String> = mapper.readValue(mapString)
                return keyMap["key$part"]!!
            } else {
                println("Request failed with status: ${response.code}")
                response.message
            }
        }
    }

    fun decrypt(key: String, encryptedText: String): String? {
        try {
            // Prepare decryption components
            val encryptedBytes: ByteArray = encryptedText.decodeHex()
            val keyBytes: ByteArray = key.byteInputStream(StandardCharsets.UTF_8).readAllBytes()
            val ivBytes: ByteArray = key.substring(0, 16).byteInputStream(StandardCharsets.UTF_8).readAllBytes()

            val secretKeySpec = SecretKeySpec(keyBytes, "AES")
            val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, IvParameterSpec(ivBytes))

            // Perform decryption
            val decryptedBytes = cipher.doFinal(encryptedBytes)
            return String(decryptedBytes!!, StandardCharsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun String.decodeHex(): ByteArray {
        check(length % 2 == 0) { "Must have an even length" }

        return chunked(2)
            .map { it.toInt(16).toByte() }
            .toByteArray()
    }

    override fun postInternal(answer: String, part: Int, user: User): String {

        @Serializable
        data class Answer(val answer: String)
        val reqBody = Answer(answer)
        val bodyString = Json.encodeToString(reqBody)
        val mediaType = "application/json; charset=utf-8".toMediaType()
        val body = bodyString.toRequestBody(mediaType)

        val client = OkHttpClient()

        val request = Request.Builder()
            .url(String.format(SUBMIT_URL, params["event"], params["quest"], part))
            .header("Cookie", "everybody-codes=${user["token"]}")
            .post(body)
            .build()

        return client.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                response.body?.string()!!
            } else {
                println("Request failed with status: ${response.code}")
                if (response.code!! >= 400) {
                    throw Exception(response.message)
                }
                response.message
            }
        }
    }
}