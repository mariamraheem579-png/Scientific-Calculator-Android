package com.mariam.scientificcalculator

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.mariam.scientificcalculator.databinding.ActivityCombinatoricsBinding

class CombinatoricsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCombinatoricsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCombinatoricsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnFactorial.setOnClickListener {
            try {
                val n = binding.etCombN.text.toString().toIntOrNull()
                    ?: throw Combinatorics.CombinatoricsException("Enter a value for n")
                val result = Combinatorics.factorial(n)
                binding.tvCombResult.text = "$n! = ${formatResult(result)}"
            } catch (e: Combinatorics.CombinatoricsException) {
                binding.tvCombResult.text = "Error: ${e.message}"
            }
        }

        binding.btnPermutation.setOnClickListener {
            try {
                val n = binding.etCombN.text.toString().toIntOrNull()
                    ?: throw Combinatorics.CombinatoricsException("Enter a value for n")
                val r = binding.etCombR.text.toString().toIntOrNull()
                    ?: throw Combinatorics.CombinatoricsException("Enter a value for r")
                val result = Combinatorics.permutation(n, r)
                binding.tvCombResult.text = "P($n,$r) = ${formatResult(result)}"
            } catch (e: Combinatorics.CombinatoricsException) {
                binding.tvCombResult.text = "Error: ${e.message}"
            }
        }

        binding.btnCombination.setOnClickListener {
            try {
                val n = binding.etCombN.text.toString().toIntOrNull()
                    ?: throw Combinatorics.CombinatoricsException("Enter a value for n")
                val r = binding.etCombR.text.toString().toIntOrNull()
                    ?: throw Combinatorics.CombinatoricsException("Enter a value for r")
                val result = Combinatorics.combination(n, r)
                binding.tvCombResult.text = "C($n,$r) = ${formatResult(result)}"
            } catch (e: Combinatorics.CombinatoricsException) {
                binding.tvCombResult.text = "Error: ${e.message}"
            }
        }
    }

    private fun formatResult(value: Double): String {
        return if (value == value.toLong().toDouble()) {
            value.toLong().toString()
        } else {
            "%.4f".format(value)
        }
    }
}