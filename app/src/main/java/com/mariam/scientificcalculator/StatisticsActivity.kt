package com.mariam.scientificcalculator

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.mariam.scientificcalculator.databinding.ActivityStatisticsBinding

class StatisticsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStatisticsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStatisticsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnComputeStats.setOnClickListener {
            try {
                val data = Statistics.parseDataset(binding.etStatsData.text.toString())
                val summary = Statistics.compute(data)
                binding.tvStatsResult.text = formatSummary(summary)
            } catch (e: Statistics.StatisticsException) {
                binding.tvStatsResult.text = "Error: ${e.message}"
            }
        }
    }

    private fun formatSummary(s: Statistics.Summary): String {
        val sb = StringBuilder()
        sb.append("Count:    ${s.count}\n")
        sb.append("Sum:      ${format(s.sum)}\n")
        sb.append("Mean:     ${format(s.mean)}\n")
        sb.append("Median:   ${format(s.median)}\n")
        sb.append("Mode:     ${if (s.mode.isEmpty()) "none" else s.mode.joinToString(", ") { format(it) }}\n")
        sb.append("Min:      ${format(s.min)}\n")
        sb.append("Max:      ${format(s.max)}\n")
        sb.append("Range:    ${format(s.range)}\n")
        sb.append("Variance: ${if (s.variance != null) format(s.variance) else "n/a (need ≥2 values)"}\n")
        sb.append("Std Dev:  ${if (s.stdDev != null) format(s.stdDev) else "n/a (need ≥2 values)"}")
        return sb.toString()
    }

    private fun format(value: Double): String {
        return if (value == value.toLong().toDouble()) {
            value.toLong().toString()
        } else {
            "%.4f".format(value)
        }
    }
}