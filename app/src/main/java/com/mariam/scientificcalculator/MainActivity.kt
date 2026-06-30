package com.mariam.scientificcalculator

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.mariam.scientificcalculator.databinding.ActivityMainBinding
import kotlin.math.*

/**
 * MainActivity
 * -------------------------------------------------------------------------
 * A scientific calculator demonstrating:
 *   1. Basic arithmetic: + − × ÷
 *   2. Scientific / mathematical bonus operations:
 *        - Trigonometric functions: sin, cos, tan (+ inverse: asin, acos, atan)
 *        - Hyperbolic trigonometric functions: sinh, cosh, tanh (+ inverse)
 *        - Power (x^y), square root, log10, ln, percentage, sign change
 *   3. Android Activity lifecycle methods (onCreate, onStart, onResume,
 *      onPause, onStop, onDestroy, onSaveInstanceState/onRestoreInstanceState)
 *      each logged with Log.d so behaviour can be observed in Logcat.
 * -------------------------------------------------------------------------
 */
class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "CalculatorLifecycle"
        private const val KEY_RESULT = "key_result"
        private const val KEY_EXPRESSION = "key_expression"
        private const val KEY_IS_DEGREES = "key_is_degrees"
        private const val KEY_IS_SECOND = "key_is_second"
    }

    private lateinit var binding: ActivityMainBinding

    // ---- Calculator state -------------------------------------------------
    private var currentInput: String = "0"
    private var expression: String = ""
    private var pendingOperator: Char? = null
    private var operand1: Double? = null
    private var isDegreeMode: Boolean = true
    private var isSecondFunction: Boolean = false
    private var isScientificVisible: Boolean = false
    private var justEvaluated: Boolean = false

    // =========================================================================================
    // LIFECYCLE METHODS
    // =========================================================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate() called")

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        savedInstanceState?.let {
            currentInput = it.getString(KEY_RESULT, "0")
            expression = it.getString(KEY_EXPRESSION, "")
            isDegreeMode = it.getBoolean(KEY_IS_DEGREES, true)
            isSecondFunction = it.getBoolean(KEY_IS_SECOND, false)
            Log.d(TAG, "State restored from savedInstanceState in onCreate()")
        }

        setupClickListeners()
        refreshDisplay()
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart() called")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume() called")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause() called — current display: $currentInput")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop() called")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy() called")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_RESULT, currentInput)
        outState.putString(KEY_EXPRESSION, expression)
        outState.putBoolean(KEY_IS_DEGREES, isDegreeMode)
        outState.putBoolean(KEY_IS_SECOND, isSecondFunction)
        Log.d(TAG, "onSaveInstanceState() called — state saved")
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        Log.d(TAG, "onRestoreInstanceState() called")
    }

    // =========================================================================================
    // UI WIRING
    // =========================================================================================

    private fun setupClickListeners() {
        val digitButtons = mapOf(
            binding.btn0 to "0", binding.btn1 to "1", binding.btn2 to "2",
            binding.btn3 to "3", binding.btn4 to "4", binding.btn5 to "5",
            binding.btn6 to "6", binding.btn7 to "7", binding.btn8 to "8",
            binding.btn9 to "9"
        )
        digitButtons.forEach { (button, digit) ->
            button.setOnClickListener { onDigit(digit) }
        }

        binding.btnDecimal.setOnClickListener { onDecimalPoint() }

        binding.btnAdd.setOnClickListener { onOperator('+') }
        binding.btnSubtract.setOnClickListener { onOperator('-') }
        binding.btnMultiply.setOnClickListener { onOperator('×') }
        binding.btnDivide.setOnClickListener { onOperator('÷') }
        binding.btnEquals.setOnClickListener { onEquals() }

        binding.btnClear.setOnClickListener { onClear() }
        binding.btnPlusMinus.setOnClickListener { onToggleSign() }
        binding.btnPercent.setOnClickListener { onPercent() }

        binding.btnToggleScientific.setOnClickListener { onToggleScientificPanel() }
        binding.btnDegRad.setOnClickListener { onToggleDegRad() }
        binding.btnSecondFunc.setOnClickListener { onToggleSecondFunction() }
        binding.btnToggleScientific.setOnClickListener { onToggleScientificPanel() }
        binding.btnDegRad.setOnClickListener { onToggleDegRad() }
        binding.btnSecondFunc.setOnClickListener { onToggleSecondFunction() }
        binding.btnOpenMatrix.setOnClickListener { openMatrixScreen() }
        binding.btnOpenCombinatorics.setOnClickListener { openCombinatoricsScreen() }
        binding.btnOpenStatistics.setOnClickListener { openStatisticsScreen() }

        binding.btnSin.setOnClickListener { onTrigFunction(TrigFamily.SIN) }
        binding.btnCos.setOnClickListener { onTrigFunction(TrigFamily.COS) }
        binding.btnTan.setOnClickListener { onTrigFunction(TrigFamily.TAN) }
        binding.btnSinh.setOnClickListener { onHyperbolicFunction(TrigFamily.SIN) }
        binding.btnCosh.setOnClickListener { onHyperbolicFunction(TrigFamily.COS) }
        binding.btnTanh.setOnClickListener { onHyperbolicFunction(TrigFamily.TAN) }
        binding.btnLog.setOnClickListener { onUnaryMath { log10(it) } }
        binding.btnLn.setOnClickListener { onUnaryMath { ln(it) } }
        binding.btnSqrt.setOnClickListener { onUnaryMath { sqrt(it) } }
        binding.btnPow.setOnClickListener { onOperator('^') }
    }

    private enum class TrigFamily { SIN, COS, TAN }

    // =========================================================================================
    // CALCULATOR LOGIC
    // =========================================================================================

    private fun onDigit(digit: String) {
        if (justEvaluated) {
            currentInput = digit
            expression = ""
            justEvaluated = false
        } else {
            currentInput = if (currentInput == "0") digit else currentInput + digit
        }
        refreshDisplay()
    }

    private fun onDecimalPoint() {
        if (justEvaluated) {
            currentInput = "0."
            expression = ""
            justEvaluated = false
        } else if (!currentInput.contains(".")) {
            currentInput += "."
        }
        refreshDisplay()
    }

    private fun onOperator(op: Char) {
        if (pendingOperator != null && operand1 != null) {
            val result = applyOperator(operand1!!, currentInput.toDoubleOrNull() ?: 0.0, pendingOperator!!)
            currentInput = formatNumber(result)
        }
        operand1 = currentInput.toDoubleOrNull() ?: 0.0
        pendingOperator = op
        expression = "${formatNumber(operand1!!)} $op"
        justEvaluated = false
        currentInput = "0"
        refreshDisplay()
    }

    private fun onEquals() {
        val op = pendingOperator
        val a = operand1
        if (op != null && a != null) {
            val b = currentInput.toDoubleOrNull() ?: 0.0
            val result = applyOperator(a, b, op)
            expression = "${formatNumber(a)} $op ${formatNumber(b)} ="
            currentInput = formatNumber(result)
        }
        pendingOperator = null
        operand1 = null
        justEvaluated = true
        refreshDisplay()
    }

    private fun applyOperator(a: Double, b: Double, op: Char): Double {
        return when (op) {
            '+' -> a + b
            '-' -> a - b
            '×' -> a * b
            '÷' -> if (b != 0.0) a / b else Double.NaN
            '^' -> a.pow(b)
            else -> b
        }
    }

    private fun onClear() {
        currentInput = "0"
        expression = ""
        pendingOperator = null
        operand1 = null
        justEvaluated = false
        refreshDisplay()
    }

    private fun onToggleSign() {
        val value = currentInput.toDoubleOrNull() ?: 0.0
        currentInput = formatNumber(-value)
        refreshDisplay()
    }

    private fun onPercent() {
        val value = currentInput.toDoubleOrNull() ?: 0.0
        currentInput = formatNumber(value / 100.0)
        refreshDisplay()
    }

    private fun onToggleScientificPanel() {
        isScientificVisible = !isScientificVisible
        binding.gridScientific.visibility = if (isScientificVisible) android.view.View.VISIBLE else android.view.View.GONE
        binding.btnToggleScientific.text = if (isScientificVisible) "Scientific ▴" else "Scientific ▾"
    }

    private fun onToggleDegRad() {
        isDegreeMode = !isDegreeMode
        binding.btnDegRad.text = if (isDegreeMode) "DEG" else "RAD"
        binding.tvMode.text = if (isDegreeMode) "DEG" else "RAD"
    }

    private fun onToggleSecondFunction() {
        isSecondFunction = !isSecondFunction
        binding.btnSecondFunc.text = if (isSecondFunction) "2nd ✓" else "2nd (hyp/inv)"
        binding.btnSin.text = if (isSecondFunction) "sin⁻¹" else "sin"
        binding.btnCos.text = if (isSecondFunction) "cos⁻¹" else "cos"
        binding.btnTan.text = if (isSecondFunction) "tan⁻¹" else "tan"
        binding.btnSinh.text = if (isSecondFunction) "sinh⁻¹" else "sinh"
        binding.btnCosh.text = if (isSecondFunction) "cosh⁻¹" else "cosh"
        binding.btnTanh.text = if (isSecondFunction) "tanh⁻¹" else "tanh"
    }

    private fun onTrigFunction(family: TrigFamily) {
        val value = currentInput.toDoubleOrNull() ?: 0.0
        val result: Double = if (!isSecondFunction) {
            val radians = if (isDegreeMode) Math.toRadians(value) else value
            when (family) {
                TrigFamily.SIN -> sin(radians)
                TrigFamily.COS -> cos(radians)
                TrigFamily.TAN -> tan(radians)
            }
        } else {
            val raw = when (family) {
                TrigFamily.SIN -> asin(value)
                TrigFamily.COS -> acos(value)
                TrigFamily.TAN -> atan(value)
            }
            if (isDegreeMode) Math.toDegrees(raw) else raw
        }
        expression = "${trigLabel(family, hyperbolic = false)}(${formatNumber(value)})"
        currentInput = formatNumber(result)
        justEvaluated = true
        refreshDisplay()
    }

    private fun onHyperbolicFunction(family: TrigFamily) {
        val value = currentInput.toDoubleOrNull() ?: 0.0
        val result: Double = if (!isSecondFunction) {
            when (family) {
                TrigFamily.SIN -> sinh(value)
                TrigFamily.COS -> cosh(value)
                TrigFamily.TAN -> tanh(value)
            }
        } else {
            when (family) {
                TrigFamily.SIN -> asinh(value)
                TrigFamily.COS -> acosh(value)
                TrigFamily.TAN -> atanh(value)
            }
        }
        expression = "${trigLabel(family, hyperbolic = true)}(${formatNumber(value)})"
        currentInput = formatNumber(result)
        justEvaluated = true
        refreshDisplay()
    }

    private fun trigLabel(family: TrigFamily, hyperbolic: Boolean): String {
        val base = when (family) {
            TrigFamily.SIN -> "sin"
            TrigFamily.COS -> "cos"
            TrigFamily.TAN -> "tan"
        }
        val suffix = if (hyperbolic) "h" else ""
        val prefix = if (isSecondFunction) "a" else ""
        return "$prefix$base$suffix"
    }

    private fun onUnaryMath(transform: (Double) -> Double) {
        val value = currentInput.toDoubleOrNull() ?: 0.0
        val result = transform(value)
        currentInput = formatNumber(result)
        justEvaluated = true
        refreshDisplay()
    }
    /**
     * Opens MatrixActivity using an Intent — the standard way to navigate
     * from one screen (Activity) to another in Android.
     */
    private fun openMatrixScreen() {
        val intent = android.content.Intent(this, MatrixActivity::class.java)
        startActivity(intent)
    }
    private fun openCombinatoricsScreen() {
        val intent = android.content.Intent(this, CombinatoricsActivity::class.java)
        startActivity(intent)
    }
    private fun openStatisticsScreen() {
        val intent = android.content.Intent(this, StatisticsActivity::class.java)
        startActivity(intent)
    }
    private fun refreshDisplay() {
        binding.tvExpression.text = expression
        binding.tvResult.text = currentInput
    }

    private fun formatNumber(value: Double): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return if (value > 0) "∞" else "-∞"
        return if (value == value.toLong().toDouble() && abs(value) < 1e15) {
            value.toLong().toString()
        } else {
            "%.10f".format(value).trimEnd('0').trimEnd('.')
        }
    }
}