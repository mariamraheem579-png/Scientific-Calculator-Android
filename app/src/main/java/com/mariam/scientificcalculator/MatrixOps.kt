package com.mariam.scientificcalculator

/**
 * MatrixOps
 * -------------------------------------------------------------------------
 * Pure-logic helper for square matrix operations (2x2 up to 4x4).
 * Kept free of any Android UI code so the math itself is easy to read
 * and reason about independently of buttons and screens.
 * -------------------------------------------------------------------------
 */
object MatrixOps {

    /** Thrown when an operation cannot be performed (e.g. non-invertible matrix). */
    class MatrixException(message: String) : Exception(message)

    fun add(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray> {
        val n = a.size
        val result = Array(n) { DoubleArray(n) }
        for (i in 0 until n) for (j in 0 until n) result[i][j] = a[i][j] + b[i][j]
        return result
    }

    fun subtract(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray> {
        val n = a.size
        val result = Array(n) { DoubleArray(n) }
        for (i in 0 until n) for (j in 0 until n) result[i][j] = a[i][j] - b[i][j]
        return result
    }

    fun multiply(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray> {
        val n = a.size
        val result = Array(n) { DoubleArray(n) }
        for (i in 0 until n) {
            for (j in 0 until n) {
                var sum = 0.0
                for (k in 0 until n) sum += a[i][k] * b[k][j]
                result[i][j] = sum
            }
        }
        return result
    }

    fun transpose(a: Array<DoubleArray>): Array<DoubleArray> {
        val n = a.size
        val result = Array(n) { DoubleArray(n) }
        for (i in 0 until n) for (j in 0 until n) result[j][i] = a[i][j]
        return result
    }

    /** Determinant via cofactor expansion (recursive). Fine for sizes 2x2 to 4x4. */
    fun determinant(a: Array<DoubleArray>): Double {
        val n = a.size
        if (n == 1) return a[0][0]
        if (n == 2) return a[0][0] * a[1][1] - a[0][1] * a[1][0]

        var det = 0.0
        for (col in 0 until n) {
            val minor = minorMatrix(a, 0, col)
            val sign = if (col % 2 == 0) 1.0 else -1.0
            det += sign * a[0][col] * determinant(minor)
        }
        return det
    }

    /** Inverse via the adjugate (cofactor) method: A⁻¹ = adj(A) / det(A). */
    fun inverse(a: Array<DoubleArray>): Array<DoubleArray> {
        val n = a.size
        val det = determinant(a)
        if (Math.abs(det) < 1e-10) {
            throw MatrixException("Matrix is singular (determinant ≈ 0); inverse does not exist")
        }

        if (n == 1) return arrayOf(doubleArrayOf(1.0 / a[0][0]))

        val cofactors = Array(n) { DoubleArray(n) }
        for (i in 0 until n) {
            for (j in 0 until n) {
                val minor = minorMatrix(a, i, j)
                val sign = if ((i + j) % 2 == 0) 1.0 else -1.0
                cofactors[i][j] = sign * determinant(minor)
            }
        }
        val adjugate = transpose(cofactors)
        val result = Array(n) { DoubleArray(n) }
        for (i in 0 until n) for (j in 0 until n) result[i][j] = adjugate[i][j] / det
        return result
    }

    private fun minorMatrix(a: Array<DoubleArray>, removeRow: Int, removeCol: Int): Array<DoubleArray> {
        val n = a.size
        val minor = Array(n - 1) { DoubleArray(n - 1) }
        var mi = 0
        for (i in 0 until n) {
            if (i == removeRow) continue
            var mj = 0
            for (j in 0 until n) {
                if (j == removeCol) continue
                minor[mi][mj] = a[i][j]
                mj++
            }
            mi++
        }
        return minor
    }

    /** Formats a matrix as an aligned, monospace-friendly multi-line string. */
    fun format(m: Array<DoubleArray>): String {
        return m.joinToString("\n") { row ->
            row.joinToString("  ") { formatCell(it) }
        }
    }

    private fun formatCell(value: Double): String {
        return if (value == value.toLong().toDouble()) {
            value.toLong().toString()
        } else {
            "%.4f".format(value).trimEnd('0').trimEnd('.')
        }.padStart(8)
    }
}