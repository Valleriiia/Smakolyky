package com.smakolyky.server.dto

import kotlinx.serialization.Serializable

// Клієнт отримує рецепти з TheMealDB, а не від нашого сервера. Тому разом з будь-якою дією
// (улюблене, оцінка, список покупок) він передає короткий знімок рецепта, який сервер зберігає у recipes
@Serializable
data class RecipeSnapshot(
    val externalId: String,
    val title: String,
    val imageUrl: String? = null,
    val videoUrl: String? = null,
    val sourceUrl: String? = null,
)
