package com.smakolyky.data.repository

import com.smakolyky.data.local.dao.FavoriteDao
import com.smakolyky.data.local.dao.RecipeDao
import com.smakolyky.data.local.entity.FavoriteEntity
import com.smakolyky.data.local.entity.toDomain
import com.smakolyky.data.local.entity.toEntity
import com.smakolyky.data.mapper.toEntity
import com.smakolyky.data.mapper.toSnapshotDto
import com.smakolyky.data.remote.backend.BackendApi
import com.smakolyky.data.remote.backend.dto.FavoriteRequestDto
import com.smakolyky.data.session.SessionStorage
import com.smakolyky.data.sync.bestEffort
import com.smakolyky.domain.model.Recipe
import com.smakolyky.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoritesRepositoryImpl
    @Inject
    constructor(
        private val favoriteDao: FavoriteDao,
        private val recipeDao: RecipeDao,
        private val api: BackendApi,
        private val sessionStorage: SessionStorage,
    ) : FavoritesRepository {
        override fun observeFavorites(): Flow<List<Recipe>> =
            favoriteDao.observeFavoriteRecipes().map { list ->
                list.map { it.toDomain() }
            }

        override fun isFavorite(recipeId: String): Flow<Boolean> = favoriteDao.isFavorite(recipeId)

        override suspend fun toggleFavorite(recipe: Recipe) {
            val alreadyFavorite = favoriteDao.isFavorite(recipe.id).first()
            if (alreadyFavorite) {
                favoriteDao.delete(recipe.id)
                sessionStorage.bestEffort { api.removeFavorite(recipe.id) }
            } else {
                recipeDao.upsert(recipe.toEntity())
                favoriteDao.insert(FavoriteEntity(recipeId = recipe.id, addedAt = System.currentTimeMillis()))
                sessionStorage.bestEffort { api.addFavorite(FavoriteRequestDto(recipe.toSnapshotDto())) }
            }
        }

        // Об'єднання двох списків: чого немає на сервері — відправляємо, чого немає локально — забираємо.
        // Видалення, зроблені на іншому пристрої, таким способом не переносяться (це свідоме спрощення)
        override suspend fun sync() {
            val remote = api.getFavorites()
            val local = favoriteDao.observeFavoriteRecipes().first()
            val localIds = local.map { it.id }.toSet()
            val remoteIds = remote.map { it.recipe.externalId }.toSet()

            remote.filter { it.recipe.externalId !in localIds }.forEach { item ->
                // Не перезаписуємо повний рецепт із кешу «легким» знімком
                if (recipeDao.getById(item.recipe.externalId) == null) recipeDao.upsert(item.recipe.toEntity())
                favoriteDao.insert(
                    FavoriteEntity(
                        recipeId = item.recipe.externalId,
                        addedAt = Instant.parse(item.addedAt).toEpochMilli(),
                    ),
                )
            }
            local.filter { it.id !in remoteIds }.forEach { api.addFavorite(FavoriteRequestDto(it.toSnapshotDto())) }
        }
    }
