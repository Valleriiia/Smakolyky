package com.smakolyky.util

// Категорії й кухні TheMealDB — закритий і стабільний перелік, тому надійніше перекласти його вручну,
// ніж віддавати машинному перекладу. Невідома назва показується як є
private val CATEGORIES =
    mapOf(
        "Beef" to "Яловичина",
        "Breakfast" to "Сніданок",
        "Chicken" to "Курка",
        "Dessert" to "Десерт",
        "Goat" to "Козине м'ясо",
        "Lamb" to "Баранина",
        "Miscellaneous" to "Різне",
        "Pasta" to "Паста",
        "Pork" to "Свинина",
        "Seafood" to "Морепродукти",
        "Side" to "Гарнір",
        "Starter" to "Закуска",
        "Vegan" to "Веганське",
        "Vegetarian" to "Вегетаріанське",
    )

private val AREAS =
    mapOf(
        "American" to "Американська",
        "British" to "Британська",
        "Canadian" to "Канадська",
        "Chinese" to "Китайська",
        "Croatian" to "Хорватська",
        "Dutch" to "Нідерландська",
        "Egyptian" to "Єгипетська",
        "Filipino" to "Філіппінська",
        "French" to "Французька",
        "Greek" to "Грецька",
        "Indian" to "Індійська",
        "Irish" to "Ірландська",
        "Italian" to "Італійська",
        "Jamaican" to "Ямайська",
        "Japanese" to "Японська",
        "Kenyan" to "Кенійська",
        "Malaysian" to "Малайзійська",
        "Mexican" to "Мексиканська",
        "Moroccan" to "Марокканська",
        "Polish" to "Польська",
        "Portuguese" to "Португальська",
        "Spanish" to "Іспанська",
        "Thai" to "Тайська",
        "Tunisian" to "Туніська",
        "Turkish" to "Турецька",
        "Ukrainian" to "Українська",
        "Uruguayan" to "Уругвайська",
        "Vietnamese" to "В'єтнамська",
        "Unknown" to "Невідома",
    )

fun categoryNameUk(name: String): String = CATEGORIES[name.trim()] ?: name

fun areaNameUk(name: String): String = AREAS[name.trim()] ?: name
