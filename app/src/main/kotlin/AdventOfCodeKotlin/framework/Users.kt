package AdventOfCodeKotlin.framework

abstract class User : HashMap<String, String>() {

    abstract fun getUserId(): String

    companion object {
        fun allUsers(): List<User> {
            return listOf(
                AoCUser(
                    "tjs8938@gmail.com",
                    "53616c7465645f5f24aa7ecd55ba8a603fb6f3bdf900b6b6d10352e535e6f18c104d8b74387d8306e047f9bfb9b821931f88ec5b2b276818e511357c348f9df9"
                ),
                AoCUser(
                    "sheppard.thomas.j@gmail.com",
                    "53616c7465645f5f373cf529f593f485a7fcd798860f3574cebe405decf9ac9af6363501f06ff91150b041d4d32fdd63a4748986e508d830bf95848932c7b8dd"
                ),
                AoCAIUser(
                    "tsheppard@solutechnology.com",
                    "53616c7465645f5f2442b3ab5fd1ac53458c249f9254a0583cece11e91a5ffc439bbd09e35dce56b61acc31f7ff620ce386e2f14a2eeca0d4b4e7ad35a8e96f6"
                ),
                EverybodyCodesUser("tjs8938@gmail.com", "32", "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpZCI6MjAxMSwic2VlZCI6MzIsImJhZGdlcyI6IixudWxsLCIsInR5cGUiOiIwIiwiaWF0IjoxNzk1ODc2MzQ3LCJleHAiOjE3OTkzMzIzNDd9.FeLmx2DW38-ystOm3NkqFcvuwMQjEBYhLrHae283cxo"),
                EverybodyCodesUser("sheppard.thomas,j", "24", "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpZCI6OTEzNiwic2VlZCI6MjQsImJhZGdlcyI6IixudWxsLCIsInR5cGUiOiIwIiwiaWF0IjoxNzk1ODc2NDkzLCJleHAiOjE3OTkzMzI0OTN9.a8pDDIaP-0aCbPIqpCYgrZsVZnvPBPa-Rofb0o6CDd0")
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