package com.smakolyky.data.remote.backend.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequestDto(
    val email: String,
    val password: String,
    val displayName: String? = null,
)

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
data class UserDto(
    val id: Long,
    val email: String,
    val displayName: String? = null,
)

@Serializable
data class AuthResponseDto(
    val token: String,
    val user: UserDto,
)

@Serializable
data class ErrorDto(
    val error: String,
)

@Serializable
data class RecipeSnapshotDto(
    val externalId: String,
    val title: String,
    val imageUrl: String? = null,
    val videoUrl: String? = null,
    val sourceUrl: String? = null,
)

@Serializable
data class FavoriteRequestDto(
    val recipe: RecipeSnapshotDto,
)

@Serializable
data class FavoriteDto(
    val recipe: RecipeSnapshotDto,
    val addedAt: String,
)

@Serializable
data class ShoppingItemInputDto(
    val ingredientName: String,
    val measure: String? = null,
    val recipe: RecipeSnapshotDto? = null,
    val isChecked: Boolean = false,
)

@Serializable
data class ReplaceShoppingRequestDto(
    val items: List<ShoppingItemInputDto>,
)

@Serializable
data class ShoppingItemDto(
    val id: Long,
    val ingredientName: String,
    val measure: String? = null,
    val recipeExternalId: String? = null,
    val recipeTitle: String? = null,
    val isChecked: Boolean = false,
    val addedAt: String,
)

@Serializable
data class RatingRequestDto(
    val recipe: RecipeSnapshotDto,
    val score: Int,
    val comment: String? = null,
)

@Serializable
data class RatingDto(
    val userName: String,
    val score: Int,
    val comment: String? = null,
    val createdAt: String,
)

@Serializable
data class RatingsSummaryDto(
    val recipeExternalId: String,
    val average: Double,
    val count: Int,
    val ratings: List<RatingDto>,
)
