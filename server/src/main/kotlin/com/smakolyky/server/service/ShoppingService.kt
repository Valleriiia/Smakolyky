package com.smakolyky.server.service

import com.smakolyky.server.dto.ReplaceShoppingRequest
import com.smakolyky.server.dto.ShoppingItemInput
import com.smakolyky.server.dto.ShoppingItemResponse
import com.smakolyky.server.error.badRequest
import com.smakolyky.server.plugins.dbQuery
import com.smakolyky.server.repository.RecipeRepository
import com.smakolyky.server.repository.ShoppingRepository
import org.jetbrains.exposed.sql.Database

class ShoppingService(
    private val db: Database,
    private val recipes: RecipeRepository,
    private val shopping: ShoppingRepository,
) {
    suspend fun list(userId: Long): List<ShoppingItemResponse> = db.dbQuery { shopping.list(userId) }

    // Клієнт тримає повний список локально, тому синхронізація — це заміна всього списку, а не окремі правки
    suspend fun replace(
        userId: Long,
        request: ReplaceShoppingRequest,
    ): List<ShoppingItemResponse> {
        if (request.items.size > MAX_ITEMS) throw badRequest("Список не може містити більше $MAX_ITEMS позицій")
        val items = request.items.map { it.cleaned() }

        return db.dbQuery {
            shopping.deleteAll(userId)
            val recipeIds = HashMap<String, Long>()
            items.forEach { item ->
                val recipeId = item.recipe?.let { r -> recipeIds.getOrPut(r.externalId) { recipes.findOrCreate(r) } }
                shopping.insert(userId, recipeId, item)
            }
            shopping.list(userId)
        }
    }

    // Довгі значення обрізаємо, а не відхиляємо: через одну дивну позицію не має ламатися вся синхронізація
    private fun ShoppingItemInput.cleaned(): ShoppingItemInput {
        val name = ingredientName.trim().take(255)
        if (name.isEmpty()) throw badRequest("Назва інгредієнта не може бути порожньою")
        return ShoppingItemInput(
            ingredientName = name,
            measure = measure?.trim()?.take(100)?.takeIf { it.isNotEmpty() },
            recipe = recipe?.validated(),
            isChecked = isChecked,
        )
    }

    private companion object {
        const val MAX_ITEMS = 500
    }
}
