package com.example.expensetracker.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    fun format(timestamp: Long): String {
        return dateFormat.format(Date(timestamp))
    }
}
