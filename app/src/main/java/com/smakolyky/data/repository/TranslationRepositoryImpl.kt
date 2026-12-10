package com.smakolyky.data.repository

import com.smakolyky.data.settings.LanguageSettings
import com.smakolyky.data.translate.MlKitTranslator
import com.smakolyky.domain.model.Recipe
import com.smakolyky.domain.repository.TranslationRepository
import com.smakolyky.util.ingredientNameUk
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class TranslationRepositoryImpl
    @Inject
    constructor(
        private val translator: MlKitTranslator,
        private val settings: LanguageSettings,
    ) : TranslationRepository {
        // Переклад кроків займає секунди, тому готовий результат тримаємо в пам'яті, поки живе застосунок
        private val cache = ConcurrentHashMap<String, Recipe>()

        override val isUkrainian: Flow<Boolean> = settings.ukrainianEnabled

        override suspend fun setUkrainian(enabled: Boolean) = settings.setUkrainianEnabled(enabled)

        override suspend fun translate(recipe: Recipe): Result<Recipe> {
            cache[recipe.id]?.let { return Result.success(it) }
            return try {
                translator.prepare()
                val translated =
                    recipe.copy(
                        title = translator.translate(recipe.title),
                        // Міри тут не чіпаємо: одиниці замінюються під час показу, вже після перерахунку порцій
                        ingredients =
                            recipe.ingredients.map {
                                it.copy(name = ingredientNameUk(it.name) ?: translateIngredient(it.name))
                            },
                        steps = recipe.steps.map { it.copy(description = translator.translate(it.description)) },
                    )
                cache[recipe.id] = translated
                Result.success(translated)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(
                    IllegalStateException("Не вдалося перекласти. Для першого перекладу потрібен інтернет (завантажується мовна модель)"),
                )
            }
        }

        // Короткий контекст підказує моделі, що це продукт, а не омонім («drumsticks» → гомілки, а не барабани)
        private suspend fun translateIngredient(name: String): String {
            if (name.isBlank()) return name
            val translated = translator.translate("Ingredient: $name")
            val stripped = translated.replaceFirst(INGREDIENT_PREFIX, "").trim()
            return (stripped.ifEmpty { translated }).replaceFirstChar { it.uppercaseChar() }
        }

        private companion object {
            val INGREDIENT_PREFIX = Regex("^інгредієнт\\s*:\\s*", RegexOption.IGNORE_CASE)
        }
    }
