package com.smakolyky.util

import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

// TheMealDB не повідомляє, на скільки порцій розрахований рецепт, тому за основу беремо типові 4
const val DEFAULT_SERVINGS = 4

private const val NUMBER = "\\d+\\s+\\d+/\\d+|\\d+/\\d+|\\d+(?:[.,]\\d+)?|[½¼¾⅓⅔⅛]"

// Кількість на початку рядка (можливо, діапазон: «2-3», «10 to 12»), далі решта: одиниця виміру й опис
private val LEADING = Regex("^(\\s*)($NUMBER)(?:(\\s*(?:-|–|to)\\s*)($NUMBER))?(.*)$")

// Друге значення в записі «400g/14oz» теж треба масштабувати, інакше одиниці розійдуться
private val ALTERNATIVE_UNIT = Regex("(?<=/)(\\d+(?:[.,]\\d+)?)(?=\\s*[A-Za-z])")

// Для грамів і мілілітрів доречніші десяткові значення («2.5g»), а не дроби
private val METRIC = Regex("^\\s*(?:mg|kg|cl|ml|g|l)\\b", RegexOption.IGNORE_CASE)

private val UNICODE_FRACTIONS = mapOf('½' to 0.5, '¼' to 0.25, '¾' to 0.75, '⅓' to 1.0 / 3, '⅔' to 2.0 / 3, '⅛' to 0.125)

// «Зручні» дроби: 0.67 краще показати як 2/3, а не 5/8
private val NICE_FRACTIONS =
    listOf(
        0.0 to "",
        0.125 to "1/8",
        0.25 to "1/4",
        1.0 / 3 to "1/3",
        0.375 to "3/8",
        0.5 to "1/2",
        0.625 to "5/8",
        2.0 / 3 to "2/3",
        0.75 to "3/4",
        0.875 to "7/8",
        1.0 to "",
    )

/**
 * Множить кількість на початку рядка міри («1 1/2 cups», «200g», «2-3 cloves») на factor.
 * Міри без числа («Pinch», «To taste») і рядки нерозпізнаного формату повертаються без змін.
 * Змінюється лише початкова кількість (і друге значення в «400g/14oz»): «1 x 400g tin» дає «2 x 400g tin».
 */
fun scaleMeasure(
    measure: String,
    factor: Double,
): String {
    if (factor == 1.0 || factor <= 0.0) return measure
    val match = LEADING.matchEntire(measure) ?: return measure
    val (leading, first, separator, second, rest) = match.destructured

    val metric = METRIC.containsMatchIn(rest)
    val firstValue = parseNumber(first) * factor
    if (firstValue.isNaN()) return measure
    val secondValue =
        if (second.isEmpty()) {
            null
        } else {
            (parseNumber(second) * factor).also { if (it.isNaN()) return measure }
        }

    val scaledRest =
        ALTERNATIVE_UNIT.replace(rest) {
            val scaled = parseNumber(it.value) * factor
            if (scaled.isNaN()) it.value else formatNumber(scaled, metric = true)
        }
    val secondText = if (secondValue == null) "" else formatNumber(secondValue, metric)
    return leading + formatNumber(firstValue, metric) + separator + secondText + scaledRest
}

private fun parseNumber(token: String): Double {
    val text = token.trim()
    UNICODE_FRACTIONS[text.singleOrNull()]?.let { return it }
    val parts = text.split(Regex("\\s+"))
    return when {
        parts.size == 2 -> parts[0].toInt() + fraction(parts[1])
        "/" in text -> fraction(text)
        else -> text.replace(',', '.').toDouble()
    }
}

private fun fraction(text: String): Double {
    val (numerator, denominator) = text.split("/").map { it.toInt() }
    return if (denominator == 0) Double.NaN else numerator.toDouble() / denominator
}

private fun formatNumber(
    value: Double,
    metric: Boolean,
): String {
    if (value >= 10) return value.roundToInt().toString()
    if (metric) {
        if (value < 0.1) return "0.1"
        return String.format(Locale.US, "%.1f", value).removeSuffix(".0")
    }

    var whole = floor(value).toInt()
    val nearest = NICE_FRACTIONS.minBy { abs(it.first - (value - whole)) }
    if (nearest.first == 1.0) whole += 1
    return when {
        whole == 0 && nearest.second.isEmpty() -> "1/8"
        whole == 0 -> nearest.second
        nearest.second.isEmpty() -> whole.toString()
        else -> "$whole ${nearest.second}"
    }
}
