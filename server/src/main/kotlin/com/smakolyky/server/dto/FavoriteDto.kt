package com.smakolyky.server.dto

import kotlinx.serialization.Serializable

@Serializable
data class FavoriteRequest(
    val recipe: RecipeSnapshot,
)

@Serializable
data class FavoriteResponse(
    val recipe: RecipeSnapshot,
    val addedAt: String,
)
