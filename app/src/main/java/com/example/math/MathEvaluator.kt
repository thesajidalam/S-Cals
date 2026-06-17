package com.example.math

import kotlin.math.*

object MathEvaluator {

    fun evaluate(expr: String): String {
        return try {
            // Clean up visual math entities
            val cleanedExpr = expr
                .replace("×", "*")
                .replace("÷", "/")
                .replace("π", Math.PI.toString())
                .replace("e", Math.E.toString())

            val result = parse(cleanedExpr)
            if (result.isNaN()) {
                "Error"
            } else if (result.isInfinite()) {
                "Undefined"
            } else {
                // If it's a whole number, format without decimal places
                val longVal = result.toLong()
                if (result == longVal.toDouble()) {
                    longVal.toString()
                } else {
                    // Limit digits to ensure screen does not clip
                    val formatted = String.format("%.8f", result).trimEnd('0')
                    if (formatted.endsWith(".")) {
                        formatted.substring(0, formatted.length - 1)
                    } else {
                        formatted
                    }
                }
            }
        } catch (e: Exception) {
            "Error"
        }
    }

    private fun parse(str: String): Double {
        return object : Any() {
            var pos = -1
            var ch = 0

            fun nextChar() {
                ch = if (++pos < str.length) str[pos].code else -1
            }

            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.code) nextChar()
                if (ch == charToEat) {
                    nextChar()
                    return true
                }
                return false
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < str.length) throw RuntimeException("Unexpected: " + ch.toChar())
                return x
            }

            // expression = term | expression `+` term | expression `-` term
            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    if (eat('+'.code)) x += parseTerm() // addition
                    else if (eat('-'.code)) x -= parseTerm() // subtraction
                    else break
                }
                return x
            }

            // term = factor | term `*` factor | term `/` factor | term `%` factor
            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    if (eat('*'.code)) x *= parseFactor() // multiplication
                    else if (eat('/'.code)) {
                        val divisor = parseFactor()
                        if (divisor == 0.0) throw ArithmeticException("Divide by zero")
                        x /= divisor // division
                    } else if (eat('%'.code)) {
                        x %= parseFactor() // mod
                    } else break
                }
                return x
            }

            // factor = `+` factor | `-` factor | `(` expression `)` | number | functionName factor | factor `^` factor
            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor() // unary plus
                if (eat('-'.code)) return -parseFactor() // unary minus

                var x: Double
                val startPos = this.pos
                if (eat('('.code)) { // parentheses
                    x = parseExpression()
                    eat(')'.code)
                } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) { // numbers
                    while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
                    x = str.substring(startPos, this.pos).toDouble()
                } else if (ch >= 'a'.code && ch <= 'z'.code) { // functions & constants
                    while (ch >= 'a'.code && ch <= 'z'.code) nextChar()
                    val func = str.substring(startPos, this.pos)
                    x = parseFactor()
                    x = when (func) {
                        "sin" -> sin(Math.toRadians(x))
                        "cos" -> cos(Math.toRadians(x))
                        "tan" -> tan(Math.toRadians(x))
                        "ln" -> ln(x)
                        "log" -> log10(x)
                        "sqrt" -> sqrt(x)
                        else -> throw RuntimeException("Unknown function: $func")
                    }
                } else {
                    throw RuntimeException("Unexpected: " + ch.toChar())
                }

                if (eat('^'.code)) x = x.pow(parseFactor()) // exponentiation

                return x
            }
        }.parse()
    }
}
