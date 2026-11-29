package com.smakolyky.server.service

import com.smakolyky.server.dto.RatingRequest
import com.smakolyky.server.dto.RatingResponse
import com.smakolyky.server.dto.RatingsSummary
import com.smakolyky.server.error.badRequest
import com.smakolyky.server.plugins.dbQuery
import com.smakolyky.server.repository.RatingRepository
import com.smakolyky.server.repository.RatingRow
import com.smakolyky.server.repository.RecipeRepository
import org.jetbrains.exposed.sql.Database
import kotlin.math.roundToInt

class RatingService(
    private val db: Database,
    private val recipes: RecipeRepository,
    private val ratings: RatingRepository,
) {
    suspend fun summary(externalId: String): RatingsSummary =
        db.dbQuery {
            val recipeId = recipes.findIdByExternalId(externalId)
            val rows = if (recipeId == null) emptyList() else ratings.listFor(recipeId)
            buildSummary(externalId, rows)
        }

    suspend fun rate(
        userId: Long,
        request: RatingRequest,
    ): RatingsSummary {
        if (request.score !in 1..5) throw badRequest("Оцінка має бути від 1 до 5")
        val comment = request.comment?.trim()?.takeIf { it.isNotEmpty() }
        if (comment != null && comment.length > 1000) throw badRequest("Коментар не може бути довшим за 1000 символів")
        val snapshot = request.recipe.validated()

        return db.dbQuery {
            val recipeId = recipes.findOrCreate(snapshot)
            ratings.upsert(userId, recipeId, request.score, comment)
            buildSummary(snapshot.externalId, ratings.listFor(recipeId))
        }
    }

    private fun buildSummary(
        externalId: String,
        rows: List<RatingRow>,
    ): RatingsSummary {
        val average = if (rows.isEmpty()) 0.0 else (rows.sumOf { it.score }.toDouble() / rows.size)
        return RatingsSummary(
            recipeExternalId = externalId,
            average = (average * 10).roundToInt() / 10.0,
            count = rows.size,
            ratings = rows.map { RatingResponse(it.userName, it.score, it.comment, it.createdAt.toString()) },
        )
    }
}
