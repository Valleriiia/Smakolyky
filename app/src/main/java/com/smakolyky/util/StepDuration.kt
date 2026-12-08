package com.smakolyky.util

// Негативний lookbehind відсікає дроби й десяткові числа («1/2 hour», «0.5 hour»): їх не вдасться
// перетворити правильно, тому краще не пропонувати таймер зовсім, ніж запропонувати хибний
private val DURATION_REGEX =
    Regex("""(?<![\d/.])(\d+)(?:\s*(?:-|–|—|to)\s*(\d+))?\s*(hours?|hrs?|minutes?|mins?)\b""", RegexOption.IGNORE_CASE)

private const val MAX_SECONDS = 12 * 3600
private val JOINERS = setOf("", "and", ",", "&")

/**
 * Шукає в тексті кроку тривалість («simmer for 10 minutes», «bake 20-25 min») і повертає її в секундах.
 * Для діапазону береться верхня межа. «1 hour 30 minutes» складається в одну тривалість.
 * Повертає null, якщо часу в тексті немає.
 */
fun parseStepDurationSeconds(text: String): Int? {
    val matches = DURATION_REGEX.findAll(text).toList()
    if (matches.isEmpty()) return null

    var total = matches[0].toSeconds()
    var prevIsHours = matches[0].isHours()
    for (i in 1 until matches.size) {
        val gap = text.substring(matches[i - 1].range.last + 1, matches[i].range.first).trim().lowercase()
        val isHours = matches[i].isHours()
        if (gap in JOINERS && prevIsHours != isHours) {
            total += matches[i].toSeconds()
            prevIsHours = isHours
        } else {
            break
        }
    }
    return total.takeIf { it in 1..MAX_SECONDS }
}

private fun MatchResult.isHours(): Boolean = groupValues[3].lowercase().startsWith("h")

private fun MatchResult.toSeconds(): Int {
    val amount = groupValues[2].ifEmpty { groupValues[1] }.toIntOrNull() ?: return 0
    return if (isHours()) amount * 3600 else amount * 60
}
