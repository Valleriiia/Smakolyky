package com.smakolyky.server.repository

import com.smakolyky.server.dto.RecipeSnapshot
import com.smakolyky.server.models.Recipes
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update
import java.time.Instant

class RecipeRepository {
    fun findIdByExternalId(extId: String): Long? =
        Recipes
            .selectAll()
            .where { Recipes.externalId eq extId }
            .map { it[Recipes.id] }
            .singleOrNull()

    // Рецепт ідентифікується за externalId. Якщо він уже є, нові дані лише доповнюють порожні поля:
    // той самий рецепт може прийти спершу зі списку покупок (без фото), а потім з улюблених (з фото)
    fun findOrCreate(snapshot: RecipeSnapshot): Long {
        val existing = Recipes.selectAll().where { Recipes.externalId eq snapshot.externalId }.singleOrNull()
        if (existing != null) {
            fillMissingFields(existing, snapshot)
            return existing[Recipes.id]
        }
        val now = Instant.now()
        return Recipes.insert {
            it[Recipes.externalId] = snapshot.externalId
            it[Recipes.title] = snapshot.title
            it[Recipes.imageUrl] = snapshot.imageUrl
            it[Recipes.videoUrl] = snapshot.videoUrl
            it[Recipes.sourceUrl] = snapshot.sourceUrl
            it[Recipes.createdAt] = now
            it[Recipes.updatedAt] = now
        }[Recipes.id]
    }

    private fun fillMissingFields(
        row: ResultRow,
        snapshot: RecipeSnapshot,
    ) {
        val image = row[Recipes.imageUrl] ?: snapshot.imageUrl
        val video = row[Recipes.videoUrl] ?: snapshot.videoUrl
        val source = row[Recipes.sourceUrl] ?: snapshot.sourceUrl
        if (image == row[Recipes.imageUrl] && video == row[Recipes.videoUrl] && source == row[Recipes.sourceUrl]) return

        val recipeId = row[Recipes.id]
        Recipes.update({ Recipes.id eq recipeId }) {
            it[Recipes.imageUrl] = image
            it[Recipes.videoUrl] = video
            it[Recipes.sourceUrl] = source
            it[Recipes.updatedAt] = Instant.now()
        }
    }
}
