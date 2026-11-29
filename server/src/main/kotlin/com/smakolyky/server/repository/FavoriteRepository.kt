package com.smakolyky.server.repository

import com.smakolyky.server.dto.FavoriteResponse
import com.smakolyky.server.dto.RecipeSnapshot
import com.smakolyky.server.models.Favorites
import com.smakolyky.server.models.Recipes
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import java.time.Instant

class FavoriteRepository {
    /** true, якщо рецепт додано вперше; false, якщо він уже був в улюблених. */
    fun add(
        uid: Long,
        rid: Long,
    ): Boolean {
        val exists =
            Favorites
                .selectAll()
                .where { (Favorites.userId eq uid) and (Favorites.recipeId eq rid) }
                .any()
        if (exists) return false
        Favorites.insert {
            it[Favorites.userId] = uid
            it[Favorites.recipeId] = rid
            it[Favorites.addedAt] = Instant.now()
        }
        return true
    }

    fun remove(
        uid: Long,
        rid: Long,
    ): Boolean = Favorites.deleteWhere { (Favorites.userId eq uid) and (Favorites.recipeId eq rid) } > 0

    fun find(
        uid: Long,
        rid: Long,
    ): FavoriteResponse? =
        (Favorites innerJoin Recipes)
            .selectAll()
            .where { (Favorites.userId eq uid) and (Favorites.recipeId eq rid) }
            .map { it.toResponse() }
            .singleOrNull()

    fun list(uid: Long): List<FavoriteResponse> =
        (Favorites innerJoin Recipes)
            .selectAll()
            .where { Favorites.userId eq uid }
            .orderBy(Favorites.addedAt, SortOrder.DESC)
            .map { it.toResponse() }

    private fun ResultRow.toResponse() =
        FavoriteResponse(
            recipe =
                RecipeSnapshot(
                    externalId = this[Recipes.externalId] ?: this[Recipes.id].toString(),
                    title = this[Recipes.title],
                    imageUrl = this[Recipes.imageUrl],
                    videoUrl = this[Recipes.videoUrl],
                    sourceUrl = this[Recipes.sourceUrl],
                ),
            addedAt = this[Favorites.addedAt].toString(),
        )
}
