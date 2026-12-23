package com.example.ui.components

import java.util.Calendar

/** Returns true when a plain-text DOB (e.g. DD/MM/YYYY or DD-MM-YYYY) matches today's day and month. */
fun isBirthdayToday(dob: String): Boolean {
    val clean = dob.trim()
    if (clean.isEmpty()) return false
    val parts = clean.split('/', '-', '.', ' ').filter { it.isNotBlank() }
    val day: Int
    val month: Int
    if (parts.size >= 2) {
        day = parts[0].toIntOrNull() ?: return false
        month = parts[1].toIntOrNull() ?: parseShortMonth(parts[1]) ?: return false
    } else {
        val digits = clean.filter { it.isDigit() }
        if (digits.length < 4) return false
        day = digits.substring(0, 2).toIntOrNull() ?: return false
        month = digits.substring(2, 4).toIntOrNull() ?: return false
    }
    val cal = Calendar.getInstance()
    return day == cal.get(Calendar.DAY_OF_MONTH) && month == (cal.get(Calendar.MONTH) + 1)
}

private fun parseShortMonth(token: String): Int? = when (token.lowercase().take(3)) {
    "jan" -> 1
    "feb" -> 2
    "mar" -> 3
    "apr" -> 4
    "may" -> 5
    "jun" -> 6
    "jul" -> 7
    "aug" -> 8
    "sep" -> 9
    "oct" -> 10
    "nov" -> 11
    "dec" -> 12
    else -> null
}
