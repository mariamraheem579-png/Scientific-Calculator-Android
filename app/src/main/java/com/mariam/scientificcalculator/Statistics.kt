package com.mariam.scientificcalculator

import kotlin.math.sqrt

/**
 * Statistics
 * -------------------------------------------------------------------------
 * Pure-logic helper for descriptive statistics on a dataset of Doubles:
 * sum, mean, median, mode, range, variance, and standard deviation.
 *
 * Note: variance/standard deviation here use the *sample* formula
 * (dividing by n−1, Bessel's correction), which is the convention taught
 * in most intro statistics courses and matches most scientific
 * calculators (labeled "Sx" / "σₙ₋₁").
 * -------------------------------------------------------------------------
 */
object Statistics {

    class StatisticsException(message: String) : Exception(message)

    data class Summary(
        val count: Int,
        val sum: Double,
        val mean: Double,
        val median: Double,
        val mode: List<Double>,
        val range: Double,
        val variance: Double?,
        val stdDev: Double?,
        val min: Double,
        val max: Double
    )

    fun compute(data: List<Double>): Summary {
        if (data.isEmpty()) throw StatisticsException("Dataset is empty")

        val sorted = data.sorted()
        val n = data.size
        val sum = data.sum()
        val mean = sum / n

        val median = if (n % 2 == 1) {
            sorted[n / 2]
        } else {
            (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0
        }

        val frequency: Map<Double, Int> = data.groupBy { it }.mapValues { it.value.size }
        val maxFreq = frequency.values.maxOrNull() ?: 0
        val mode = if (maxFreq > 1) {
            frequency.filterValues { it == maxFreq }.keys.sorted()
        } else {
            emptyList()
        }

        val min = sorted.first()
        val max = sorted.last()
        val range = max - min

        var variance: Double? = null
        var stdDev: Double? = null
        if (n > 1) {
            val sumSquaredDiff = data.sumOf { (it - mean) * (it - mean) }
            variance = sumSquaredDiff / (n - 1)
            stdDev = sqrt(variance)
        }

        return Summary(
            count = n, sum = sum, mean = mean, median = median, mode = mode,
            range = range, variance = variance, stdDev = stdDev, min = min, max = max
        )
    }

    /** Parses a comma-separated string of numbers into a Double list, ignoring blank entries. */
    fun parseDataset(input: String): List<Double> {
        return input.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map {
                it.toDoubleOrNull() ?: throw StatisticsException("\"$it\" is not a valid number")
            }
    }
}