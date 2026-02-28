package com.example.calculator

class Calculator {


    fun add(a: Double, b: Double): Double {
        return a + b
    }

    fun subtract(a: Double, b: Double): Double {
        return a - b
    }

    fun multiply(a: Double, b: Double): Double {
        return a * b
    }

    fun divide(a: Double, b: Double): Result<Double> {
        return if (b == 0.0) {
            Result.failure(Exception("Cannot divide by zero"))
        } else {
            Result.success(a / b)
        }
    }
}