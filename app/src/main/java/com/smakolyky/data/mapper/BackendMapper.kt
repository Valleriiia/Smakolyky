package com.smakolyky.data.mapper

import com.smakolyky.data.local.entity.RecipeEntity
import com.smakolyky.data.local.entity.ShoppingItemEntity
import com.smakolyky.data.remote.backend.dto.RecipeSnapshotDto
import com.smakolyky.data.remote.backend.dto.ShoppingItemDto
import com.smakolyky.data.remote.backend.dto.ShoppingItemInputDto
import com.smakolyky.domain.model.Recipe
import java.time.Instant

fun Recipe.toSnapshotDto() = RecipeSnapshotDto(id, title, imageUrl, videoUrl, sourceUrl)

fun RecipeEntity.toSnapshotDto() = RecipeSnapshotDto(id, title, imageUrl, videoUrl, sourceUrl)

// Сервер зберігає лише знімок рецепта, тож у кеші це «легкий» запис без інструкції та інгредієнтів;
// повні дані довантажаться через lookup.php, коли користувач відкриє рецепт
fun RecipeSnapshotDto.toEntity() =
    RecipeEntity(
        id = externalId,
        title = title,
        category = null,
        area = null,
        imageUrl = imageUrl,
        videoUrl = videoUrl,
        sourceUrl = sourceUrl,
        tags = emptyList(),
        instructions = "",
        ingredients = emptyList(),
        steps = emptyList(),
        cookTimeMin = null,
        servings = null,
        isCustom = false,
        cachedAt = System.currentTimeMillis(),
    )

fun ShoppingItemEntity.toInputDto() =
    ShoppingItemInputDto(
        ingredientName = ingredientName,
        measure = measure.ifEmpty { null },
        recipe = if (recipeId != null && recipeTitle != null) RecipeSnapshotDto(recipeId, recipeTitle) else null,
        isChecked = isChecked,
    )

fun ShoppingItemDto.toEntity() =
    ShoppingItemEntity(
        ingredientName = ingredientName,
        measure = measure.orEmpty(),
        recipeId = recipeExternalId,
        recipeTitle = recipeTitle,
        isChecked = isChecked,
        addedAt = Instant.parse(addedAt).toEpochMilli(),
    )
