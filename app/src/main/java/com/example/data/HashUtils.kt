package com.example.data

import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object HashUtils {
    private val BLOCKED_HASHTAGS = setOf("spam", "hate", "bully", "abuse", "idiot", "stupid")
    private val HASHTAG_REGEX = Regex("#([A-Za-z0-9_]{2,32})")
    private val MENTION_REGEX = Regex("@([A-Za-z0-9_ ]{2,40})")

    fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(input.trim().toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun extractHashtags(text: String): List<String> {
        return HASHTAG_REGEX.findAll(text)
            .map { it.groupValues[1].lowercase(Locale.ROOT) }
            .filter { it !in BLOCKED_HASHTAGS }
            .distinct()
            .take(15)
            .toList()
    }

    fun sanitizeHashtag(raw: String): String? {
        val cleaned = raw.trim().removePrefix("#").replace(Regex("[^A-Za-z0-9_]"), "")
            .lowercase(Locale.ROOT)
        if (cleaned.length < 2 || cleaned.length > 32 || cleaned in BLOCKED_HASHTAGS) return null
        return cleaned
    }

    fun extractMatchedMentionUids(text: String, roster: List<ClassRosterEntry>): Pair<List<String>, List<String>> {
        val lower = text.lowercase(Locale.ROOT)
        val matched = roster.filter { member ->
            val first = member.displayName.substringBefore(" ").lowercase(Locale.ROOT)
            val full = member.displayName.lowercase(Locale.ROOT)
            lower.contains("@$full") || (first.length >= 2 && lower.contains("@$first"))
        }.distinctBy { it.userId }.take(20)
        return matched.map { it.userId } to matched.map { it.displayName }
    }

    fun currentWeekLabel(): String {
        val cal = Calendar.getInstance()
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        val monthYear = SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(Date())
        return "Week $week • $monthYear"
    }

    fun currentMonthLabel(): String {
        return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())
    }

    fun formatDate(date: Date?): String {
        if (date == null) return "Just now"
        return SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(date)
    }

    fun formatDateTime(date: Date?): String {
        if (date == null) return "Just now"
        return SimpleDateFormat("d MMM, h:mm a", Locale.getDefault()).format(date)
    }
}
