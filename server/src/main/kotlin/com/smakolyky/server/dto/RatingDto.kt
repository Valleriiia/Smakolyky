package com.smakolyky.server.dto

import kotlinx.serialization.Serializable

@Serializable
data class RatingRequest(val recipe: RecipeSnapshot, val score: Int, val comment: String? = null)

@Serializable
data class RatingResponse(val userName: String, val score: Int, val comment: String?, val createdAt: String)

@Serializable
data class RatingsSummary(
    val recipeExternalId: String,
    val average: Double,
    val count: Int,
    val ratings: List<RatingResponse>,
)
