package com.korchagin.data.utils

import com.korchagin.data.models.EventEntry
import com.korchagin.module_common.Gender
import com.korchagin.module_common.NominationType
import dev.gitlive.firebase.storage.Data
import kotlinx.datetime.LocalDate

expect fun ByteArray.toFirebaseData(): Data

fun String.toLocalDateOrNull(): LocalDate? {
    return try {
        val parts = this.split(".")
        if (parts.size != 3) return null
        val day = parts[0].toInt()
        val month = parts[1].toInt()
        val year = parts[2].toInt()
        LocalDate(year, month, day)
    } catch (e: Exception) {
        null
    }
}

private val russianMonths = mapOf(
    "января" to 1,
    "февраля" to 2,
    "марта" to 3,
    "апреля" to 4,
    "мая" to 5,
    "июня" to 6,
    "июля" to 7,
    "августа" to 8,
    "сентября" to 9,
    "октября" to 10,
    "ноября" to 11,
    "декабря" to 12
)

private fun String.toBirthYearOrNull(): Int? {
    val parts = trim().lowercase().split(Regex("\\s+"))

    if (parts.size != 3) return null

    val day = parts[0].toIntOrNull() ?: return null
    val month = russianMonths[parts[1]] ?: return null
    val year = parts[2].toIntOrNull() ?: return null

    if (year <= 0) return null

    val daysInMonth = when (month) {
        2 -> if (
            year % 400 == 0 ||
            (year % 4 == 0 && year % 100 != 0)
        ) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }

    if (day !in 1..daysInMonth) return null

    return year
}

fun findNominationId(
    born: String,
    gender: Gender,
    eventDate: String,
    nominationConfig: Map<String, EventEntry.NominationConfigEntry>
): String {
    val birthYear = born.toBirthYearOrNull() ?: return ""
    val eventLocalDate = eventDate.toLocalDateOrNull() ?: return ""

    val age = eventLocalDate.year - birthYear

    val matching = nominationConfig.filter { (_, config) ->
        config.type == NominationType.INDIVIDUAL &&
                age in config.minAge..config.maxAge &&
                (config.gender == null || config.gender == gender)
    }

    val specific = matching.filter { (_, config) ->
        config.gender != null
    }

    val candidates = if (specific.isNotEmpty()) specific else matching

    return candidates.keys.singleOrNull() ?: ""
}