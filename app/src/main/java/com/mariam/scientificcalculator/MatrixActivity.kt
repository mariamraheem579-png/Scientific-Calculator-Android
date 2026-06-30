package com.mariam.scientificcalculator

import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.EditText
import android.widget.GridLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.mariam.scientificcalculator.databinding.ActivityMatrixBinding

/**
 * MatrixActivity
 * -------------------------------------------------------------------------
 * Lets the user pick a matrix size (2x2, 3x3, or 4x4), enter values into
 * Matrix A and Matrix B, and compute add/subtract/multiply/transpose/
 * determinant/inverse. The input grids are built dynamically at runtime
 * (not hardcoded in XML) so the same code handles every supported size.
 * -------------------------------------------------------------------------
 */
class MatrixActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMatrixBinding

    private var matrixSize: Int = 2
    private val matrixAInputs = mutableListOf<MutableList<EditText>>()
    private val matrixBInputs = mutableListOf<MutableList<EditText>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMatrixBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSize2.setOnClickListener { matrixSize = 2; rebuildMatrixGrids() }
        binding.btnSize3.setOnClickListener { matrixSize = 3; rebuildMatrixGrids() }
        binding.btnSize4.setOnClickListener { matrixSize = 4; rebuildMatrixGrids() }

        binding.btnMatAdd.setOnClickListener { computeBinary { a, b -> MatrixOps.add(a, b) } }
        binding.btnMatSub.setOnClickListener { computeBinary { a, b -> MatrixOps.subtract(a, b) } }
        binding.btnMatMul.setOnClickListener { computeBinary { a, b -> MatrixOps.multiply(a, b) } }
        binding.btnMatTranspose.setOnClickListener { computeUnary { a -> MatrixOps.transpose(a) } }
        binding.btnMatDet.setOnClickListener { computeDeterminant() }
        binding.btnMatInverse.setOnClickListener { computeUnary { a -> MatrixOps.inverse(a) } }

        rebuildMatrixGrids()
    }

    /** Rebuilds both input grids to match the currently selected matrixSize. */
    private fun rebuildMatrixGrids() {
        matrixAInputs.clear()
        matrixBInputs.clear()
        populateGrid(binding.gridMatrixA, matrixSize, matrixAInputs)
        populateGrid(binding.gridMatrixB, matrixSize, matrixBInputs)
    }

    private fun populateGrid(grid: GridLayout, size: Int, storage: MutableList<MutableList<EditText>>) {
        grid.removeAllViews()
        grid.columnCount = size
        grid.rowCount = size

        for (row in 0 until size) {
            val rowList = mutableListOf<EditText>()
            for (col in 0 until size) {
                val editText = EditText(this).apply {
                    val params = GridLayout.LayoutParams(
                        GridLayout.spec(row, 1f),
                        GridLayout.spec(col, 1f)
                    )
                    val marginPx = (4 * resources.displayMetrics.density).toInt()
                    params.setMargins(marginPx, marginPx, marginPx, marginPx)
                    params.width = 0
                    params.height = GridLayout.LayoutParams.WRAP_CONTENT
                    layoutParams = params
                    setBackgroundColor(ContextCompat.getColor(this@MatrixActivity, R.color.display_bg))
                    setTextColor(ContextCompat.getColor(this@MatrixActivity, R.color.text_primary))
                    inputType = InputType.TYPE_CLASS_NUMBER or
                            InputType.TYPE_NUMBER_FLAG_DECIMAL or
                            InputType.TYPE_NUMBER_FLAG_SIGNED
                    setText("0")
                    gravity = Gravity.CENTER
                    textSize = 16f
                }
                grid.addView(editText)
                rowList.add(editText)
            }
            storage.add(rowList)
        }
    }

    /** Reads the current values out of a matrix's EditText grid into a Double array. */
    private fun readMatrix(inputs: List<List<EditText>>): Array<DoubleArray> {
        val size = inputs.size
        return Array(size) { i ->
            DoubleArray(size) { j ->
                inputs[i][j].text.toString().toDoubleOrNull() ?: 0.0
            }
        }
    }

    private fun computeBinary(operation: (Array<DoubleArray>, Array<DoubleArray>) -> Array<DoubleArray>) {
        try {
            val a = readMatrix(matrixAInputs)
            val b = readMatrix(matrixBInputs)
            val result = operation(a, b)
            binding.tvMatrixResult.text = MatrixOps.format(result)
        } catch (e: MatrixOps.MatrixException) {
            binding.tvMatrixResult.text = "Error: ${e.message}"
        }
    }

    private fun computeUnary(operation: (Array<DoubleArray>) -> Array<DoubleArray>) {
        try {
            val a = readMatrix(matrixAInputs)
            val result = operation(a)
            binding.tvMatrixResult.text = MatrixOps.format(result)
        } catch (e: MatrixOps.MatrixException) {
            binding.tvMatrixResult.text = "Error: ${e.message}"
        }
    }

    private fun computeDeterminant() {
        try {
            val a = readMatrix(matrixAInputs)
            val det = MatrixOps.determinant(a)
            binding.tvMatrixResult.text = "det(A) = ${MatrixOps.format(arrayOf(doubleArrayOf(det)))}"
        } catch (e: MatrixOps.MatrixException) {
            binding.tvMatrixResult.text = "Error: ${e.message}"
        }
    }
}