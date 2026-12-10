package com.smakolyky.ui.screens.cooking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smakolyky.common.UiState
import com.smakolyky.domain.model.RecipeStep
import com.smakolyky.domain.repository.RecipeRepository
import com.smakolyky.domain.repository.TranslationRepository
import com.smakolyky.navigation.Screen
import com.smakolyky.util.parseStepDurationSeconds
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// durations[i] — тривалість i-го кроку в секундах, знайдена в англійському тексті (або null)
data class CookingData(
    val title: String,
    val steps: List<RecipeStep>,
    val durations: List<Int?>,
)

data class TimerState(
    val totalSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val isRunning: Boolean = false,
) {
    val isActive: Boolean get() = totalSeconds > 0
    val isFinished: Boolean get() = isActive && remainingSeconds == 0
    val progress: Float get() = if (totalSeconds == 0) 0f else remainingSeconds / totalSeconds.toFloat()
}

sealed interface CookingEvent {
    data object TimerFinished : CookingEvent
}

@HiltViewModel
class CookingViewModel
    @Inject
    constructor(
        private val repository: RecipeRepository,
        private val translation: TranslationRepository,
        savedStateHandle: SavedStateHandle,
    ) : ViewModel() {
        private val recipeId: String = checkNotNull(savedStateHandle[Screen.Cooking.ARG_RECIPE_ID])

        private val _data = MutableStateFlow<UiState<CookingData>>(UiState.Loading)
        val data: StateFlow<UiState<CookingData>> = _data.asStateFlow()

        private val _stepIndex = MutableStateFlow(0)
        val stepIndex: StateFlow<Int> = _stepIndex.asStateFlow()

        private val _timer = MutableStateFlow(TimerState())
        val timer: StateFlow<TimerState> = _timer.asStateFlow()

        // Сигнал про завершення таймера: одноразова подія, а не стан, щоб він не повторювався після повороту екрана
        private val _events = Channel<CookingEvent>(Channel.BUFFERED)
        val events: Flow<CookingEvent> = _events.receiveAsFlow()

        private var tickerJob: Job? = null

        init {
            viewModelScope.launch {
                repository
                    .getRecipe(recipeId)
                    .catch { e -> _data.value = UiState.Error(e.message ?: "Не вдалося завантажити рецепт") }
                    .collect { recipe ->
                        _data.value =
                            when {
                                recipe == null -> UiState.Error("Рецепт не знайдено")
                                recipe.steps.isEmpty() -> UiState.Error("У цього рецепта немає кроків приготування")
                                else -> {
                                    // Час шукається в англійському оригіналі: у перекладеному тексті шаблони вже не спрацюють
                                    val durations = recipe.steps.map { parseStepDurationSeconds(it.description) }
                                    val shown =
                                        if (translation.isUkrainian.first()) {
                                            translation.translate(recipe).getOrNull() ?: recipe
                                        } else {
                                            recipe
                                        }
                                    UiState.Success(CookingData(shown.title, shown.steps, durations))
                                }
                            }
                    }
            }
        }

        fun nextStep() {
            val count = (_data.value as? UiState.Success)?.data?.steps?.size ?: return
            _stepIndex.update { (it + 1).coerceAtMost(count - 1) }
        }

        fun previousStep() {
            _stepIndex.update { (it - 1).coerceAtLeast(0) }
        }

        // Таймер не залежить від кроку: його можна лишити працювати й переходити до наступних дій
        fun startTimer(seconds: Int) {
            if (seconds <= 0) return
            _timer.value = TimerState(totalSeconds = seconds, remainingSeconds = seconds, isRunning = true)
            runTicker()
        }

        fun pauseTimer() {
            tickerJob?.cancel()
            _timer.update { it.copy(isRunning = false) }
        }

        fun resumeTimer() {
            if (_timer.value.remainingSeconds <= 0) return
            _timer.update { it.copy(isRunning = true) }
            runTicker()
        }

        fun addSeconds(seconds: Int) {
            val current = _timer.value
            if (!current.isActive || current.isFinished || seconds <= 0) return
            _timer.update {
                it.copy(
                    totalSeconds = it.totalSeconds + seconds,
                    remainingSeconds = it.remainingSeconds + seconds,
                )
            }
            if (current.isRunning) runTicker()
        }

        fun resetTimer() {
            tickerJob?.cancel()
            _timer.value = TimerState()
        }

        // Залишок рахується від моменту завершення, а не відніманням секунди за кожну затримку:
        // так таймер не відстає, навіть якщо корутина затрималась
        private fun runTicker() {
            tickerJob?.cancel()
            tickerJob =
                viewModelScope.launch {
                    val endAt = System.nanoTime() + _timer.value.remainingSeconds * NANOS_IN_SECOND
                    while (true) {
                        delay(TICK_MILLIS)
                        val left = ((endAt - System.nanoTime() + NANOS_IN_SECOND - 1) / NANOS_IN_SECOND).toInt().coerceAtLeast(0)
                        _timer.update { it.copy(remainingSeconds = left) }
                        if (left == 0) break
                    }
                    _timer.update { it.copy(isRunning = false) }
                    _events.trySend(CookingEvent.TimerFinished)
                }
        }

        private companion object {
            const val TICK_MILLIS = 250L
            const val NANOS_IN_SECOND = 1_000_000_000L
        }
    }
