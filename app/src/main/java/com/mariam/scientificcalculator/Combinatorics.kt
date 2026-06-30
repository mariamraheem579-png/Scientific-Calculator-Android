package com.mariam.scientificcalculator

/**
 * Combinatorics
 * -------------------------------------------------------------------------
 * Pure-logic helper for factorial, permutations (nPr), and combinations
 * (nCr). Uses Double internally rather than Long so larger values of n
 * don't overflow — results become approximate at very large n, which
 * matches how real scientific calculators behave too.
 * -------------------------------------------------------------------------
 */
object Combinatorics {

    class CombinatoricsException(message: String) : Exception(message)

    /** n! — iterative to avoid recursion depth issues for larger n. */
    fun factorial(n: Int): Double {
        if (n < 0) throw CombinatoricsException("n must be non-negative")
        var result = 1.0
        for (i in 2..n) result *= i
        return result
    }

    /** nPr = n! / (n−r)! — computed via a running product to avoid huge intermediate factorials. */
    fun permutation(n: Int, r: Int): Double {
        validate(n, r)
        var result = 1.0
        for (i in 0 until r) result *= (n - i)
        return result
    }

    /** nCr = n! / (r! × (n−r)!) — computed via permutation(n, r) / r! to limit overflow. */
    fun combination(n: Int, r: Int): Double {
        validate(n, r)
        return permutation(n, r) / factorial(r)
    }

    private fun validate(n: Int, r: Int) {
        if (n < 0 || r < 0) throw CombinatoricsException("n and r must be non-negative")
        if (r > n) throw CombinatoricsException("r cannot be greater than n")
    }
}

