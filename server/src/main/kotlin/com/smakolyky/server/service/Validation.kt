package com.smakolyky.server.service

import com.smakolyky.server.dto.RecipeSnapshot
import com.smakolyky.server.error.badRequest

fun RecipeSnapshot.validated(): RecipeSnapshot {
    val id = externalId.trim()
    val name = title.trim()
    if (id.isEmpty() || id.length > 50) throw badRequest("Некоректний ідентифікатор рецепта")
    if (name.isEmpty() || name.length > 255) throw badRequest("Некоректна назва рецепта")
    return RecipeSnapshot(id, name, cleanUrl(imageUrl), cleanUrl(videoUrl), cleanUrl(sourceUrl))
}

private fun cleanUrl(value: String?): String? {
    val url = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (url.length > 500) throw badRequest("Посилання не може бути довшим за 500 символів")
    return url
}
