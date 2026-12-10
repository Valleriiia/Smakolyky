package com.smakolyky.ui.screens.recipedetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smakolyky.common.UiState
import com.smakolyky.domain.model.Recipe
import com.smakolyky.domain.repository.FavoritesRepository
import com.smakolyky.domain.repository.RecipeRepository
import com.smakolyky.domain.repository.ShoppingRepository
import com.smakolyky.domain.repository.TranslationRepository
import com.smakolyky.navigation.Screen
import com.smakolyky.util.DEFAULT_SERVINGS
import com.smakolyky.util.scaleMeasure
import com.smakolyky.util.translateMeasureUnits
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface TranslationStatus {
    data object Idle : TranslationStatus

    data object Working : TranslationStatus

    data class Failed(
        val message: String,
    ) : TranslationStatus
}

@HiltViewModel
class RecipeDetailsViewModel
    @Inject
    constructor(
        private val recipeRepository: RecipeRepository,
        private val favoritesRepository: FavoritesRepository,
        private val shoppingRepository: ShoppingRepository,
        private val translation: TranslationRepository,
        savedStateHandle: SavedStateHandle,
    ) : ViewModel() {
        private val recipeId: String = checkNotNull(savedStateHandle[Screen.RecipeDetails.ARG_RECIPE_ID])

        private val _uiState = MutableStateFlow<UiState<Recipe>>(UiState.Loading)
        val uiState: StateFlow<UiState<Recipe>> = _uiState.asStateFlow()

        val isFavorite: StateFlow<Boolean> =
            favoritesRepository
                .isFavorite(recipeId)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

        val useUkrainian: StateFlow<Boolean> =
            translation.isUkrainian.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

        // Показується завжди displayedRecipe: це оригінал або його переклад. Улюблене, відгуки й сервер працюють з оригіналом
        private val _displayed = MutableStateFlow<Recipe?>(null)
        val displayedRecipe: StateFlow<Recipe?> = _displayed.asStateFlow()

        private val _translationStatus = MutableStateFlow<TranslationStatus>(TranslationStatus.Idle)
        val translationStatus: StateFlow<TranslationStatus> = _translationStatus.asStateFlow()

        init {
            viewModelScope.launch {
                recipeRepository
                    .getRecipe(recipeId)
                    .catch { e -> _uiState.value = UiState.Error(e.message ?: "Не вдалося завантажити рецепт") }
                    .collect { recipe ->
                        _uiState.value = if (recipe != null) UiState.Success(recipe) else UiState.Error("Рецепт не знайдено")
                    }
            }
            viewModelScope.launch {
                // collectLatest: швидке перемикання мови скасовує переклад, що ще виконується
                combine(_uiState, translation.isUkrainian) { state, ukrainian ->
                    (state as? UiState.Success)?.data to ukrainian
                }.collectLatest { (recipe, ukrainian) -> applyLanguage(recipe, ukrainian) }
            }
        }

        fun setUkrainian(enabled: Boolean) {
            if (enabled) _translationStatus.value = TranslationStatus.Idle
            viewModelScope.launch { translation.setUkrainian(enabled) }
        }

        private suspend fun applyLanguage(
            recipe: Recipe?,
            ukrainian: Boolean,
        ) {
            when {
                recipe == null -> _displayed.value = null

                !ukrainian -> {
                    _displayed.value = recipe
                    // Повідомлення про помилку лишається, поки користувач знову не ввімкне переклад
                    if (_translationStatus.value == TranslationStatus.Working) _translationStatus.value = TranslationStatus.Idle
                }

                else -> {
                    _translationStatus.value = TranslationStatus.Working
                    translation
                        .translate(recipe)
                        .onSuccess {
                            _displayed.value = it
                            _translationStatus.value = TranslationStatus.Idle
                        }.onFailure { e ->
                            _displayed.value = recipe
                            _translationStatus.value = TranslationStatus.Failed(e.message ?: "Не вдалося перекласти")
                            translation.setUkrainian(false)
                        }
                }
            }
        }

        fun onFavoriteClick() {
            val recipe = (_uiState.value as? UiState.Success)?.data ?: return
            viewModelScope.launch { favoritesRepository.toggleFavorite(recipe) }
        }

        // У список покупок потрапляє те, що бачить користувач: перераховані на порції кількості,
        // а за ввімкненого перекладу ще й українські назви та одиниці
        fun addToShoppingList(servings: Int) {
            val original = (_uiState.value as? UiState.Success)?.data ?: return
            val shown = _displayed.value ?: original
            val isTranslated = shown !== original
            val factor = servings / (shown.servings ?: DEFAULT_SERVINGS).toDouble()
            val prepared =
                shown.copy(
                    ingredients =
                        shown.ingredients.map {
                            val measure = scaleMeasure(it.measure, factor)
                            it.copy(measure = if (isTranslated) translateMeasureUnits(measure) else measure)
                        },
                )
            viewModelScope.launch { shoppingRepository.addFromRecipe(prepared) }
        }
    }
