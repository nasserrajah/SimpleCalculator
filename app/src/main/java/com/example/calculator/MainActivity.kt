package com.example.calculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var tvExpression: TextView
    private lateinit var tvDisplay: TextView
    private var currentNumber = ""
    private var firstNumber: Double? = null
    private var currentOperation: String? = null
    private var isNewOperation = true
    private var isResultShown = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvExpression = findViewById(R.id.tvExpression)
        tvDisplay = findViewById(R.id.tvDisplay)

        // بدء الشاشة فارغة
        clearAll()

        // أزرار الأرقام
        val numberButtons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )

        numberButtons.forEach { id ->
            findViewById<Button>(id).setOnClickListener {
                numberClick((it as Button).text.toString())
            }
        }

        // أزرار العمليات
        findViewById<Button>(R.id.btnAdd).setOnClickListener { operatorClick("+") }
        findViewById<Button>(R.id.btnSubtract).setOnClickListener { operatorClick("−") }
        findViewById<Button>(R.id.btnMultiply).setOnClickListener { operatorClick("×") }
        findViewById<Button>(R.id.btnDivide).setOnClickListener { operatorClick("÷") }
        findViewById<Button>(R.id.btnEqual).setOnClickListener { calculateResult() }
        findViewById<Button>(R.id.btnClear).setOnClickListener { clearAll() }
        findViewById<Button>(R.id.btnDot).setOnClickListener { decimalClick() }
        findViewById<Button>(R.id.btnPercent).setOnClickListener { percentClick() }
        findViewById<Button>(R.id.btnPlusMinus).setOnClickListener { toggleSign() }
        findViewById<Button>(R.id.btnParenthesis).setOnClickListener {
            Toast.makeText(this@MainActivity, "هذه الخاصية غير متوفرة", Toast.LENGTH_SHORT).show()
        }
    }

    private fun numberClick(number: String) {
        // إذا كان هناك ناتج معروض، نبدأ من جديد
        if (isResultShown) {
            clearAll()
            isResultShown = false
        }

        if (isNewOperation) {
            currentNumber = number
            isNewOperation = false
        } else {
            currentNumber += number
        }

        tvDisplay.text = currentNumber
        updateExpression()
    }

    private fun decimalClick() {
        if (isResultShown) {
            clearAll()
            isResultShown = false
        }

        if (!currentNumber.contains(".")) {
            if (currentNumber.isEmpty()) {
                currentNumber = "0."
            } else {
                currentNumber += "."
            }
            tvDisplay.text = currentNumber
            updateExpression()
        }
    }

    private fun operatorClick(op: String) {
        if (isResultShown) {
            // إذا كان هناك ناتج معروض، نستخدمه كرقم أول للعملية الجديدة
            firstNumber = tvDisplay.text.toString().replace(",", "").toDouble()
            currentNumber = ""
            isResultShown = false
        } else if (currentNumber.isNotEmpty()) {
            // إذا كان هناك رقم مدخل
            if (firstNumber == null) {
                // هذا أول رقم في العملية
                firstNumber = currentNumber.toDouble()
                currentNumber = ""
            } else {
                // لدينا بالفعل رقم أول وعملية سابقة، نحتاج لحسابها أولاً
                if (currentNumber.isNotEmpty()) {
                    calculateIntermediate()
                }
            }
        } else if (firstNumber == null) {
            // لا يوجد رقم مدخل ولا رقم أول
            Toast.makeText(this@MainActivity, "أدخل رقم أولاً", Toast.LENGTH_SHORT).show()
            return
        }

        currentOperation = op
        updateExpression()
        isNewOperation = true
    }

    private fun calculateIntermediate() {
        if (firstNumber != null && currentNumber.isNotEmpty() && currentOperation != null) {
            val secondNumber = currentNumber.toDouble()
            val result = when (currentOperation) {
                "+" -> firstNumber!! + secondNumber
                "−" -> firstNumber!! - secondNumber
                "×" -> firstNumber!! * secondNumber
                "÷" -> {
                    if (secondNumber != 0.0) {
                        firstNumber!! / secondNumber
                    } else {
                        tvDisplay.text = "خطأ"
                        Toast.makeText(this@MainActivity, "لا يمكن القسمة على صفر", Toast.LENGTH_SHORT).show()
                        return
                    }
                }
                else -> 0.0
            }

            firstNumber = result
            currentNumber = ""
            tvDisplay.text = formatNumber(result)
        }
    }

    private fun calculateResult() {
        if (firstNumber != null && currentNumber.isNotEmpty() && currentOperation != null) {
            val secondNumber = currentNumber.toDouble()
            val result = when (currentOperation) {
                "+" -> firstNumber!! + secondNumber
                "−" -> firstNumber!! - secondNumber
                "×" -> firstNumber!! * secondNumber
                "÷" -> {
                    if (secondNumber != 0.0) {
                        firstNumber!! / secondNumber
                    } else {
                        tvDisplay.text = "خطأ"
                        Toast.makeText(this@MainActivity, "لا يمكن القسمة على صفر", Toast.LENGTH_SHORT).show()
                        return
                    }
                }
                else -> 0.0
            }

            // عرض النتيجة فقط بدون المعادلة
            tvExpression.text = ""  // إخفاء المعادلة
            tvDisplay.text = formatNumber(result)

            // تخزين النتيجة للاستخدام في عمليات لاحقة
            firstNumber = result
            currentNumber = ""
            currentOperation = null
            isNewOperation = true
            isResultShown = true  // علامة أن هناك ناتج معروض
        } else if (firstNumber != null && currentOperation == null) {
            // إذا كان هناك رقم فقط بدون عملية
            tvDisplay.text = formatNumber(firstNumber!!)
            tvExpression.text = ""
            isResultShown = true
        } else {
            Toast.makeText(this@MainActivity, "أكمل العملية الحسابية", Toast.LENGTH_SHORT).show()
        }
    }

    private fun clearAll() {
        currentNumber = ""
        firstNumber = null
        currentOperation = null
        isNewOperation = true
        isResultShown = false
        tvExpression.text = ""  // إخفاء المعادلة
        tvDisplay.text = ""     // إخفاء الرقم
    }

    private fun percentClick() {
        if (currentNumber.isNotEmpty()) {
            val number = currentNumber.toDouble() / 100
            currentNumber = number.toString()
            tvDisplay.text = formatNumber(number)
            updateExpression()
        } else if (firstNumber != null) {
            val number = firstNumber!! / 100
            currentNumber = number.toString()
            tvDisplay.text = formatNumber(number)
            updateExpression()
        } else {
            Toast.makeText(this@MainActivity, "أدخل رقم أولاً", Toast.LENGTH_SHORT).show()
        }
    }

    private fun toggleSign() {
        if (currentNumber.isNotEmpty()) {
            val number = currentNumber.toDouble() * -1
            currentNumber = number.toString()
            tvDisplay.text = formatNumber(number)
            updateExpression()
        } else if (firstNumber != null) {
            firstNumber = firstNumber!! * -1
            tvDisplay.text = formatNumber(firstNumber!!)
            updateExpression()
        } else {
            Toast.makeText(this@MainActivity, "أدخل رقم أولاً", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateExpression() {
        // عرض المعادلة أثناء الكتابة
        when {
            firstNumber != null && currentOperation != null && currentNumber.isNotEmpty() -> {
                tvExpression.text = "${formatNumber(firstNumber!!)} $currentOperation $currentNumber"
            }
            firstNumber != null && currentOperation != null -> {
                tvExpression.text = "${formatNumber(firstNumber!!)} $currentOperation"
            }
            firstNumber != null -> {
                tvExpression.text = formatNumber(firstNumber!!)
            }
            currentNumber.isNotEmpty() -> {
                tvExpression.text = currentNumber
            }
            else -> {
                tvExpression.text = ""
            }
        }
    }

    private fun formatNumber(number: Double): String {
        return if (number == number.toLong().toDouble()) {
            // إذا كان الرقم صحيحاً، نعرضه بدون كسور
            DecimalFormat("#,###").format(number.toLong())
        } else {
            // إذا كان هناك كسور، نعرضها
            val df = DecimalFormat("#,###.##")
            df.format(number)
        }
    }
}