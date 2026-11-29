package com.smakolyky.server.dto

import kotlinx.serialization.Serializable

@Serializable
data class ShoppingItemInput(
    val ingredientName: String,
    val measure: String? = null,
    val recipe: RecipeSnapshot? = null,
    val isChecked: Boolean = false,
)

@Serializable
data class ReplaceShoppingRequest(
    val items: List<ShoppingItemInput>,
)

@Serializable
data class ShoppingItemResponse(
    val id: Long,
    val ingredientName: String,
    val measure: String?,
    val recipeExternalId: String?,
    val recipeTitle: String?,
    val isChecked: Boolean,
    val addedAt: String,
)
