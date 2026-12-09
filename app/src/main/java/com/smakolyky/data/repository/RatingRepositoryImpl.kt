package com.smakolyky.data.repository

import com.smakolyky.data.mapper.toSnapshotDto
import com.smakolyky.data.remote.backend.BackendApi
import com.smakolyky.data.remote.backend.backendCall
import com.smakolyky.data.remote.backend.dto.RatingRequestDto
import com.smakolyky.data.remote.backend.dto.RatingsSummaryDto
import com.smakolyky.domain.model.RatingsSummary
import com.smakolyky.domain.model.Recipe
import com.smakolyky.domain.model.Review
import com.smakolyky.domain.repository.RatingRepository
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

// Відгуки належать усім користувачам, тому живуть лише на сервері й не кешуються локально
@Singleton
class RatingRepositoryImpl
    @Inject
    constructor(
        private val api: BackendApi,
        private val json: Json,
    ) : RatingRepository {
        override suspend fun getRatings(recipeId: String): Result<RatingsSummary> =
            backendCall(json) { api.getRatings(recipeId).toDomain() }

        override suspend fun rate(
            recipe: Recipe,
            score: Int,
            comment: String?,
        ): Result<RatingsSummary> =
            backendCall(json) {
                api.postRating(RatingRequestDto(recipe.toSnapshotDto(), score, comment)).toDomain()
            }

        private fun RatingsSummaryDto.toDomain() =
            RatingsSummary(
                average = average,
                count = count,
                reviews = ratings.map { Review(it.userName, it.score, it.comment, it.createdAt) },
            )
    }
