package com.smakolyky.ui.screens.cooking

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smakolyky.common.UiState
import com.smakolyky.domain.model.RecipeStep
import com.smakolyky.util.AlarmPlayer
import com.smakolyky.util.parseStepDurationSeconds

private val PRESET_SECONDS = listOf(5 * 60, 10 * 60, 15 * 60)
private const val EXTRA_SECONDS = 5 * 60

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CookingScreen(
    onBack: () -> Unit,
    viewModel: CookingViewModel = hiltViewModel(),
) {
    val state by viewModel.data.collectAsState()
    val stepIndex by viewModel.stepIndex.collectAsState()
    val timer by viewModel.timer.collectAsState()
    val view = LocalView.current

    // Під час приготування руки зайняті, тому екран не повинен гаснути
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
    LaunchedEffect(Unit) {
        viewModel.events.collect { AlarmPlayer.beep() }
    }

    val stepsCount = (state as? UiState.Success)?.data?.steps?.size ?: 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (stepsCount > 0) "Крок ${stepIndex + 1} з $stepsCount" else "Приготування") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
            )
        },
    ) { padding ->
        when (val s = state) {
            is UiState.Loading -> {
                Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            is UiState.Error -> {
                Text(s.message, modifier = Modifier.padding(padding).padding(16.dp))
            }

            is UiState.Success -> {
                CookingContent(
                    steps = s.data.steps,
                    stepIndex = stepIndex,
                    timer = timer,
                    onPrevious = viewModel::previousStep,
                    onNext = viewModel::nextStep,
                    onFinish = onBack,
                    onStartTimer = viewModel::startTimer,
                    onPauseTimer = viewModel::pauseTimer,
                    onResumeTimer = viewModel::resumeTimer,
                    onAddExtraTime = { viewModel.addSeconds(EXTRA_SECONDS) },
                    onResetTimer = viewModel::resetTimer,
                    modifier = Modifier.padding(padding),
                )
            }
        }
    }
}

@Composable
private fun CookingContent(
    steps: List<RecipeStep>,
    stepIndex: Int,
    timer: TimerState,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
    onStartTimer: (Int) -> Unit,
    onPauseTimer: () -> Unit,
    onResumeTimer: () -> Unit,
    onAddExtraTime: () -> Unit,
    onResetTimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val step = steps[stepIndex.coerceIn(0, steps.lastIndex)]
    val isLast = stepIndex >= steps.lastIndex
    val suggestedSeconds = remember(step) { parseStepDurationSeconds(step.description) }
    // Новий крок завжди показується з початку, а не з позиції прокрутки попереднього
    val scroll = remember(stepIndex) { ScrollState(0) }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        LinearProgressIndicator(
            progress = { (stepIndex + 1) / steps.size.toFloat() },
            modifier = Modifier.fillMaxWidth(),
        )

        Column(modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll)) {
            Text(
                text = step.description,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }

        TimerSection(
            timer = timer,
            suggestedSeconds = suggestedSeconds,
            onStart = onStartTimer,
            onPause = onPauseTimer,
            onResume = onResumeTimer,
            onAddExtraTime = onAddExtraTime,
            onReset = onResetTimer,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onPrevious, enabled = stepIndex > 0, modifier = Modifier.weight(1f)) {
                Text("Назад")
            }
            Button(onClick = if (isLast) onFinish else onNext, modifier = Modifier.weight(1f)) {
                Text(if (isLast) "Завершити" else "Далі")
            }
        }
    }
}

@Composable
private fun TimerSection(
    timer: TimerState,
    suggestedSeconds: Int?,
    onStart: (Int) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onAddExtraTime: () -> Unit,
    onReset: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (!timer.isActive) {
            Text("Таймер", style = MaterialTheme.typography.titleMedium)
            if (suggestedSeconds != null) {
                Button(onClick = { onStart(suggestedSeconds) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Запустити на ${formatDuration(suggestedSeconds)} (з тексту кроку)")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                PRESET_SECONDS.forEach { seconds ->
                    OutlinedButton(onClick = { onStart(seconds) }, modifier = Modifier.weight(1f)) {
                        Text(formatDuration(seconds))
                    }
                }
            }
        } else {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { timer.progress },
                    modifier = Modifier.size(140.dp),
                    strokeWidth = 8.dp,
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(formatClock(timer.remainingSeconds), style = MaterialTheme.typography.headlineLarge)
                    if (timer.isFinished) {
                        Text("Час вийшов!", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!timer.isFinished) {
                    if (timer.isRunning) {
                        OutlinedButton(onClick = onPause) { Text("Пауза") }
                    } else {
                        Button(onClick = onResume) { Text("Продовжити") }
                    }
                    OutlinedButton(onClick = onAddExtraTime) { Text("+5 хв") }
                }
                OutlinedButton(onClick = onReset) { Text(if (timer.isFinished) "Закрити" else "Скинути") }
            }
        }
    }
}

private fun formatClock(totalSeconds: Int): String {
    val hours = totalSeconds / 3600
    val minutes = totalSeconds % 3600 / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds) else "%02d:%02d".format(minutes, seconds)
}

private fun formatDuration(seconds: Int): String =
    when {
        seconds % 3600 == 0 -> "${seconds / 3600} год"
        seconds % 60 == 0 -> "${seconds / 60} хв"
        else -> formatClock(seconds)
    }
