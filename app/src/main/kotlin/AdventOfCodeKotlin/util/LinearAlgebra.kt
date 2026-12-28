package AdventOfCodeKotlin.util

class LinearAlgebra {
    val functions = mutableListOf<LinearFunction>()
    val referenceFunctions = mutableMapOf<String, LinearFunction>()

    private operator fun MutableList<LinearFunction>.get(variable: String): List<LinearFunction> {
        return this.filter { it.coefficients.containsKey(variable) && it.coefficients[variable] != 0.0 }
    }

    fun solveFor(variable: String): LinearFunction {
        val solvingFunction = functions[variable].firstOrNull() ?: error("No function found for variable $variable")
        reduceAndEliminateVariable(variable, solvingFunction)

        while (solvingFunction.getKeys().size > 1) {
            val nextVariable = solvingFunction.getKeys().first { it != variable }
            val nextFunction = functions[nextVariable].firstOrNull { it != solvingFunction && it !in referenceFunctions.values } ?: error("No function found for variable $nextVariable")
            reduceAndEliminateVariable(nextVariable, nextFunction)
        }

        return solvingFunction
    }

    private fun reduceAndEliminateVariable(variable: String, solvingFunction: LinearFunction) {
        referenceFunctions[variable] = solvingFunction
        solvingFunction /= solvingFunction.coefficients[variable] ?: error("Coefficient for variable $variable not found")
        val functionsToUpdate = functions[variable].filter { it != solvingFunction }
        for (function in functionsToUpdate) {
            val scale = function.coefficients[variable] ?: error("Coefficient for variable $variable not found")
            function -= solvingFunction * scale
        }
    }
}

class LinearFunction() {
    val coefficients = mutableMapOf<String, Double>()
    val constants = mutableMapOf<String, Double>()

    constructor(other: LinearFunction) : this() {
        coefficients.putAll(other.coefficients)
        constants.putAll(other.constants)
    }

    fun getKeys(): Set<String> {
        return coefficients.filter { it.value != 0.0 }.keys
    }

    operator fun minus (other: LinearFunction): LinearFunction {
        val result = LinearFunction(this)
        result -= other
        return result
    }

    operator fun minusAssign(other: LinearFunction) {
        val coefficientKeys = coefficients.keys.union(other.coefficients.keys)
        for (key in coefficientKeys) {
            coefficients[key] = (coefficients[key] ?: 0.0) - (other.coefficients[key] ?: 0.0)
        }
        for ((key, value) in other.constants) {
            constants[key] = (constants[key] ?: 0.0) - value
        }
    }

    operator fun divAssign(scale: Double) {
        for ((key, value) in coefficients) {
            coefficients[key] = value / scale
        }
        for ((key, value) in constants) {
            constants[key] = value / scale
        }
    }

    operator fun div(scale: Double): LinearFunction {
        val result = LinearFunction(this)
        result /= scale
        return result
    }

    operator fun timesAssign(scale: Double) {
        for ((key, value) in coefficients) {
            coefficients[key] = value * scale
        }
        for ((key, value) in constants) {
            constants[key] = value * scale
        }
    }

    operator fun times(scale: Double): LinearFunction {
        val result = LinearFunction(this)
        result *= scale
        return result
    }
}