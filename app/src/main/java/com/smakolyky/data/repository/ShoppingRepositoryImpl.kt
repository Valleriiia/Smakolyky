package com.smakolyky.data.repository

import com.smakolyky.data.local.dao.ShoppingDao
import com.smakolyky.data.local.entity.ShoppingItemEntity
import com.smakolyky.data.mapper.toEntity
import com.smakolyky.data.mapper.toInputDto
import com.smakolyky.data.remote.backend.BackendApi
import com.smakolyky.data.remote.backend.dto.ReplaceShoppingRequestDto
import com.smakolyky.data.session.SessionStorage
import com.smakolyky.data.sync.bestEffort
import com.smakolyky.domain.model.Recipe
import com.smakolyky.domain.repository.ShoppingItem
import com.smakolyky.domain.repository.ShoppingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShoppingRepositoryImpl
    @Inject
    constructor(
        private val shoppingDao: ShoppingDao,
        private val api: BackendApi,
        private val sessionStorage: SessionStorage,
    ) : ShoppingRepository {
        override fun observeItems(): Flow<List<ShoppingItem>> =
            shoppingDao.observeAll().map { list ->
                list.map {
                    ShoppingItem(
                        id = it.id,
                        ingredientName = it.ingredientName,
                        measure = it.measure,
                        recipeTitle = it.recipeTitle,
                        isChecked = it.isChecked,
                    )
                }
            }

        override suspend fun addFromRecipe(recipe: Recipe) {
            val now = System.currentTimeMillis()
            shoppingDao.insertAll(
                recipe.ingredients.map { ingredient ->
                    ShoppingItemEntity(
                        ingredientName = ingredient.name,
                        measure = ingredient.measure,
                        recipeId = recipe.id,
                        recipeTitle = recipe.title,
                        addedAt = now,
                    )
                },
            )
            pushToServer()
        }

        override suspend fun toggleChecked(item: ShoppingItem) {
            shoppingDao.setChecked(item.id, !item.isChecked)
            pushToServer()
        }

        override suspend fun clearChecked() {
            shoppingDao.deleteChecked()
            pushToServer()
        }

        // Список покупок на сервері замінюється цілком — простіше, ніж відстежувати правки окремих позицій
        private suspend fun pushToServer() =
            sessionStorage.bestEffort {
                api.replaceShopping(ReplaceShoppingRequestDto(shoppingDao.observeAll().first().map { it.toInputDto() }))
            }

        // Позиції, яких немає локально, додаються з сервера, після чого повний список відправляється назад
        override suspend fun sync() {
            val remote = api.getShopping()
            val local = shoppingDao.observeAll().first()
            val localKeys = local.map { Triple(it.ingredientName, it.measure, it.recipeId) }.toSet()
            val missing = remote.filter { Triple(it.ingredientName, it.measure.orEmpty(), it.recipeExternalId) !in localKeys }
            if (missing.isNotEmpty()) shoppingDao.insertAll(missing.map { it.toEntity() })

            val merged = shoppingDao.observeAll().first()
            api.replaceShopping(ReplaceShoppingRequestDto(merged.map { it.toInputDto() }))
        }
    }
