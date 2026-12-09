package com.smakolyky.domain.repository

import com.smakolyky.domain.model.RatingsSummary
import com.smakolyky.domain.model.Recipe

interface RatingRepository {
    suspend fun getRatings(recipeId: String): Result<RatingsSummary>

    suspend fun rate(
        recipe: Recipe,
        score: Int,
        comment: String?,
    ): Result<RatingsSummary>
}
