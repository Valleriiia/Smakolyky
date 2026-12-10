package com.smakolyky.util

// Для слів, що в українській змінюються за числом («3 скибочки», «5 зубчиків»), беремо скорочення:
// воно однакове для будь-якої кількості, тож не потрібно правильно відмінювати
private val UNIT_RULES: List<Pair<String, String>> =
    listOf(
        "tablespoons?|tbsps?|tbs|tblsp" to "ст. л.",
        "teaspoons?|tsps?" to "ч. л.",
        "cups?" to "скл.",
        "pinch(?:es)?" to "щіпка",
        "dash(?:es)?" to "дрібка",
        "handfuls?" to "жменя",
        "bunch(?:es)?" to "пуч.",
        "sprigs?" to "гіл.",
        "cloves?" to "зубч.",
        "slices?" to "скиб.",
        "sticks?" to "пал.",
        "cans?|tins?" to "бан.",
        "kilograms?|kgs?" to "кг",
        "grams?|gs?" to "г",
        "millilit(?:re|er)s?|mls?" to "мл",
        "lit(?:re|er)s?|l" to "л",
        "ounces?|oz" to "унц.",
        "pounds?|lbs?" to "фунт",
        "large" to "вел.",
        "medium" to "серед.",
        "small" to "мал.",
        "to taste" to "за смаком",
    )

// Межі слова враховують лише літери, а не цифри: інакше «200g» не розпізналося б, бо між «0» і «g» немає межі слова
private val COMPILED_RULES: List<Pair<Regex, String>> =
    UNIT_RULES.map { (pattern, ukrainian) ->
        Regex("(?<![A-Za-z])(?:$pattern)(?![A-Za-z])", RegexOption.IGNORE_CASE) to ukrainian
    }

/**
 * Замінює англійські одиниці виміру в рядку міри українськими скороченнями: «1 1/2 cups» → «1 1/2 скл.».
 * Решта слів (наприклад, «finely chopped») лишається без змін: словник навмисно охоплює лише одиниці.
 */
fun translateMeasureUnits(measure: String): String =
    COMPILED_RULES.fold(measure) { text, (regex, ukrainian) -> regex.replace(text, ukrainian) }
