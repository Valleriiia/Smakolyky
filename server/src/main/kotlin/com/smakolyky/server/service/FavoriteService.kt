package com.smakolyky.server.service

import com.smakolyky.server.dto.FavoriteResponse
import com.smakolyky.server.dto.RecipeSnapshot
import com.smakolyky.server.plugins.dbQuery
import com.smakolyky.server.repository.FavoriteRepository
import com.smakolyky.server.repository.RecipeRepository
import org.jetbrains.exposed.sql.Database

data class AddFavoriteResult(
    val favorite: FavoriteResponse,
    val created: Boolean,
)

class FavoriteService(
    private val db: Database,
    private val recipes: RecipeRepository,
    private val favorites: FavoriteRepository,
) {
    suspend fun list(userId: Long): List<FavoriteResponse> = db.dbQuery { favorites.list(userId) }

    // Операція ідемпотентна: повторне додавання не створює дубліката, а лише повертає created = false
    suspend fun add(
        userId: Long,
        snapshot: RecipeSnapshot,
    ): AddFavoriteResult {
        val valid = snapshot.validated()
        return db.dbQuery {
            val recipeId = recipes.findOrCreate(valid)
            val created = favorites.add(userId, recipeId)
            AddFavoriteResult(checkNotNull(favorites.find(userId, recipeId)), created)
        }
    }

    suspend fun remove(
        userId: Long,
        externalId: String,
    ): Boolean =
        db.dbQuery {
            val recipeId = recipes.findIdByExternalId(externalId) ?: return@dbQuery false
            favorites.remove(userId, recipeId)
        }
}
