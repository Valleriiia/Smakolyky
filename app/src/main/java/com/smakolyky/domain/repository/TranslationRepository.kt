package com.smakolyky.domain.repository

import com.smakolyky.domain.model.Recipe
import kotlinx.coroutines.flow.Flow

interface TranslationRepository {
    val isUkrainian: Flow<Boolean>

    suspend fun setUkrainian(enabled: Boolean)

    /** Перекладає назву, інгредієнти й кроки рецепта. Помилка (немає мережі для моделі, збій) повертається як Result. */
    suspend fun translate(recipe: Recipe): Result<Recipe>
}
