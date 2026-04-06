// utils/CurrencyUtils.kt
// Helper functions for formatting money values
// Keeps currency formatting consistent across all screens

package com.example.finmate.utils

import java.text.NumberFormat
import java.util.*

object CurrencyUtils {

    // Default to Indian Rupee format
    private val inrFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    // Format a number as ₹1,234.56
    fun format(amount: Double): String {
        return inrFormat.format(amount)
    }

    // Format with a sign: +₹500 or -₹200
    fun formatWithSign(amount: Double, isExpense: Boolean): String {
        return "${if (isExpense) "-" else "+"} ${format(amount)}"
    }

    // Format large numbers in short form: ₹1.2L, ₹45K
    fun formatShort(amount: Double): String {
        return when {
            amount >= 100_000 -> "₹${"%.1f".format(amount / 100_000)}L"
            amount >= 1_000   -> "₹${"%.1f".format(amount / 1_000)}K"
            else              -> format(amount)
        }
    }
}