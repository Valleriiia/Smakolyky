package com.smakolyky.server.repository

import com.smakolyky.server.dto.ShoppingItemInput
import com.smakolyky.server.dto.ShoppingItemResponse
import com.smakolyky.server.models.Recipes
import com.smakolyky.server.models.ShoppingItems
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import java.time.Instant

class ShoppingRepository {
    fun deleteAll(uid: Long) {
        ShoppingItems.deleteWhere { ShoppingItems.userId eq uid }
    }

    fun insert(
        uid: Long,
        rid: Long?,
        item: ShoppingItemInput,
    ) {
        ShoppingItems.insert {
            it[ShoppingItems.userId] = uid
            it[ShoppingItems.ingredientName] = item.ingredientName
            it[ShoppingItems.measure] = item.measure
            it[ShoppingItems.recipeId] = rid
            it[ShoppingItems.isChecked] = item.isChecked
            it[ShoppingItems.addedAt] = Instant.now()
        }
    }

    fun list(uid: Long): List<ShoppingItemResponse> =
        (ShoppingItems leftJoin Recipes)
            .selectAll()
            .where { ShoppingItems.userId eq uid }
            .orderBy(ShoppingItems.id, SortOrder.ASC)
            .map {
                ShoppingItemResponse(
                    id = it[ShoppingItems.id],
                    ingredientName = it[ShoppingItems.ingredientName],
                    measure = it[ShoppingItems.measure],
                    // Позиція може бути без рецепта, тоді правий бік leftJoin порожній
                    recipeExternalId = it.getOrNull(Recipes.externalId),
                    recipeTitle = it.getOrNull(Recipes.title),
                    isChecked = it[ShoppingItems.isChecked],
                    addedAt = it[ShoppingItems.addedAt].toString(),
                )
            }
}
