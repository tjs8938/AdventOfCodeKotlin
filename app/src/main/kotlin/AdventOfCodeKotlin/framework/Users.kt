package AdventOfCodeKotlin.framework

abstract class User : HashMap<String, String>() {

    abstract fun getUserId(): String

    companion object {
        fun allUsers(): List<User> {
            return listOf(
                AoCUser(
                    "tjs8938@gmail.com",
                    "53616c7465645f5f56a04de4a2620d3e99c6b3acd58de706559f7a89fcdb5ffd18b91314013af3256cf4c731cb39dff7adaa2c8e48b9caade3f894f0a24f6da0"
                ),
                AoCUser(
                    "sheppard.thomas.j@gmail.com",
                    "53616c7465645f5f8355eaaa973926c5e1a90e4a7efbbafa23819085acf854d389726fc55bb30a49f6a0371586a1110aa7db30e9044b74649bb5732738498d44"
                ),
                AoCAIUser(
                    "tsheppard@solutechnology.com",
                    "53616c7465645f5f88525f19441248d515e897fc9164c444c03d2bf6c2b4217c429ff6a3c8c6d4e71c82e1f7318865c19e9954b5b708e5545e19e5ae3b506d1c"
                ),
                EverybodyCodesUser("tjs8938@gmail.com", "32", "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpZCI6MjAxMSwic2VlZCI6MzIsImJhZGdlcyI6IixudWxsLCIsInR5cGUiOiIwIiwiaWF0IjoxNzc5MTg3MzIzLCJleHAiOjE3Nzk3OTIxMjN9.2BD1TIE5ST6Li5sxB-fNXk2KI9D3bIGDTXWLbzHk1BU"),
                EverybodyCodesUser("sheppard.thomas,j", "24", "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpZCI6OTEzNiwic2VlZCI6MjQsImJhZGdlcyI6IixudWxsLCIsInR5cGUiOiIwIiwiaWF0IjoxNzc5MTE0MzU2LCJleHAiOjE3Nzk3MTkxNTZ9.eGEpchiSVUfDS1JY6zyXCmHKuRARMLa25i1aCu70Eu0")
            )
        }

        fun <T : User> users(type: Class<T>): List<T> {
            return allUsers().filter { type.isInstance(it) }.map { type.cast(it)!! }
        }
    }
}

class AoCUser(email: String, token: String) : User() {
    init {
        this["email"] = email
        this["token"] = token
    }

    val email: String
        get() = this["email"]!!

    override fun getUserId(): String {
        return email.substringBefore('@')
    }
}

class AoCAIUser(email: String, token: String) : User() {
    init {
        this["email"] = email
        this["token"] = token
    }

    val email: String
        get() = this["email"]!!

    override fun getUserId(): String {
        return email.substringBefore('@')
    }
}

class EverybodyCodesUser(email: String, seed: String, token: String) : User() {
    init {
        this["email"] = email
        this["seed"] = seed
        this["token"] = token
    }

    val email: String
        get() = this["email"]!!

    override fun getUserId(): String {
        return email.substringBefore('@')
    }
}