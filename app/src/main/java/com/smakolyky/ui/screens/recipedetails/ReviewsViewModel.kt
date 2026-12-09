package com.smakolyky.ui.screens.recipedetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smakolyky.domain.model.RatingsSummary
import com.smakolyky.domain.model.Recipe
import com.smakolyky.domain.repository.AuthRepository
import com.smakolyky.domain.repository.RatingRepository
import com.smakolyky.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReviewsState(
    val summary: RatingsSummary? = null,
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val isLoggedIn: Boolean = false,
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
    // Одноразовий сигнал для екрана: відгук надіслано, форму можна очистити
    val submitted: Boolean = false,
)

@HiltViewModel
class ReviewsViewModel
    @Inject
    constructor(
        private val ratings: RatingRepository,
        auth: AuthRepository,
        savedStateHandle: SavedStateHandle,
    ) : ViewModel() {
        private val recipeId: String = checkNotNull(savedStateHandle[Screen.RecipeDetails.ARG_RECIPE_ID])

        private val _state = MutableStateFlow(ReviewsState())

        // Стан входу береться зі сховища сесії, тому після входу в профіль форма з'являється сама
        val state: StateFlow<ReviewsState> =
            combine(_state, auth.session.map { it != null }) { state, loggedIn -> state.copy(isLoggedIn = loggedIn) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReviewsState())

        init {
            load()
        }

        fun load() {
            viewModelScope.launch {
                _state.update { it.copy(isLoading = true, loadError = null) }
                ratings
                    .getRatings(recipeId)
                    .onSuccess { summary -> _state.update { it.copy(summary = summary, isLoading = false) } }
                    .onFailure { e -> _state.update { it.copy(isLoading = false, loadError = e.message) } }
            }
        }

        fun submit(
            recipe: Recipe,
            score: Int,
            comment: String,
        ) {
            if (_state.value.isSubmitting || score !in 1..5) return
            viewModelScope.launch {
                _state.update { it.copy(isSubmitting = true, submitError = null) }
                ratings
                    .rate(recipe, score, comment.trim().ifEmpty { null })
                    .onSuccess { summary ->
                        _state.update { it.copy(summary = summary, isSubmitting = false, submitted = true) }
                    }.onFailure { e -> _state.update { it.copy(isSubmitting = false, submitError = e.message) } }
            }
        }

        fun onSubmittedHandled() {
            _state.update { it.copy(submitted = false) }
        }
    }
