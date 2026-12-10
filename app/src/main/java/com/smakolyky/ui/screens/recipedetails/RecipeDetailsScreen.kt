package com.smakolyky.ui.screens.recipedetails

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.smakolyky.common.UiState
import com.smakolyky.util.DEFAULT_SERVINGS
import com.smakolyky.util.YoutubeUtil
import com.smakolyky.util.areaNameUk
import com.smakolyky.util.categoryNameUk
import com.smakolyky.util.scaleMeasure
import com.smakolyky.util.translateMeasureUnits

private val TABS = listOf("Інгредієнти", "Кроки", "Відео", "Відгуки")

private const val MIN_SERVINGS = 1
private const val MAX_SERVINGS = 20

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailsScreen(
    onBack: () -> Unit,
    onStartCooking: (String) -> Unit,
    onLoginRequested: () -> Unit,
    viewModel: RecipeDetailsViewModel = hiltViewModel(),
    reviewsViewModel: ReviewsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()
    val reviewsState by reviewsViewModel.state.collectAsState()
    val displayed by viewModel.displayedRecipe.collectAsState()
    val useUkrainian by viewModel.useUkrainian.collectAsState()
    val translationStatus by viewModel.translationStatus.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(displayed?.title ?: (state as? UiState.Success)?.data?.title ?: "") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::onFavoriteClick) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Улюблене",
                        )
                    }
                },
            )
        },
    ) { padding ->
        when (val s = state) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.padding(padding).fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            is UiState.Error -> {
                Text(s.message, modifier = Modifier.padding(padding).padding(16.dp))
            }

            is UiState.Success -> {
                // recipe — це те, що показується (оригінал або переклад), s.data — завжди оригінал
                val recipe = displayed ?: s.data
                val isTranslated = recipe !== s.data
                val baseServings = recipe.servings ?: DEFAULT_SERVINGS
                var servings by rememberSaveable(recipe.id) { mutableIntStateOf(baseServings) }
                var reviewScore by rememberSaveable(recipe.id) { mutableIntStateOf(0) }
                var reviewComment by rememberSaveable(recipe.id) { mutableStateOf("") }
                val factor = servings / baseServings.toDouble()

                LaunchedEffect(reviewsState.submitted) {
                    if (reviewsState.submitted) {
                        reviewScore = 0
                        reviewComment = ""
                        reviewsViewModel.onSubmittedHandled()
                    }
                }

                LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
                    item {
                        AsyncImage(
                            model = recipe.imageUrl,
                            contentDescription = recipe.title,
                            modifier = Modifier.fillMaxWidth().height(200.dp),
                        )
                        val subtitle =
                            listOfNotNull(recipe.category?.let(::categoryNameUk), recipe.area?.let(::areaNameUk))
                                .joinToString(" · ")
                        if (subtitle.isNotEmpty()) {
                            Text(subtitle, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp))
                        }
                        TranslationBar(enabled = useUkrainian, status = translationStatus, onToggle = viewModel::setUkrainian)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                        ) {
                            Button(
                                onClick = { onStartCooking(recipe.id) },
                                enabled = recipe.steps.isNotEmpty(),
                                modifier = Modifier.weight(1f),
                            ) { Text("Готувати") }
                            OutlinedButton(
                                onClick = { viewModel.addToShoppingList(servings) },
                                modifier = Modifier.weight(1f),
                            ) { Text("У покупки") }
                        }

                        TabRow(selectedTabIndex = selectedTab) {
                            TABS.forEachIndexed { index, title ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    text = { Text(title) },
                                )
                            }
                        }
                    }

                    when (selectedTab) {
                        0 -> {
                            item {
                                ServingsSelector(
                                    servings = servings,
                                    isEstimated = recipe.servings == null,
                                    onChange = { servings = it },
                                )
                            }
                            items(recipe.ingredients) { ingredient ->
                                val measure = scaleMeasure(ingredient.measure, factor)
                                Text(
                                    "• ${ingredient.name} — ${if (isTranslated) translateMeasureUnits(measure) else measure}",
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                )
                            }
                        }

                        1 -> {
                            items(recipe.steps) { step ->
                                Text(
                                    "${step.stepNumber}. ${step.description}",
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }

                        2 -> {
                            item {
                                val videoUrl = recipe.videoUrl
                                if (videoUrl == null) {
                                    Text("Для цього рецепта немає відео", modifier = Modifier.padding(16.dp))
                                } else {
                                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                        AsyncImage(
                                            model = YoutubeUtil.thumbnailUrl(videoUrl),
                                            contentDescription = "Прев'ю відео",
                                            modifier = Modifier.fillMaxWidth().height(200.dp),
                                        )
                                        Button(
                                            onClick = { YoutubeUtil.openVideo(context, videoUrl) },
                                            modifier = Modifier.align(Alignment.Center),
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                                            Text(" Дивитись на YouTube")
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            reviewsTabItems(
                                state = reviewsState,
                                score = reviewScore,
                                comment = reviewComment,
                                onScoreChange = { reviewScore = it },
                                onCommentChange = { reviewComment = it },
                                onSubmit = { reviewsViewModel.submit(s.data, reviewScore, reviewComment) },
                                onRetry = reviewsViewModel::load,
                                onLoginRequested = onLoginRequested,
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ServingsSelector(
    servings: Int,
    isEstimated: Boolean,
    onChange: (Int) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Порцій:", style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = { onChange((servings - 1).coerceAtLeast(MIN_SERVINGS)) }, enabled = servings > MIN_SERVINGS) {
                Icon(Icons.Default.Remove, contentDescription = "Менше порцій")
            }
            Text("$servings", style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = { onChange((servings + 1).coerceAtMost(MAX_SERVINGS)) }, enabled = servings < MAX_SERVINGS) {
                Icon(Icons.Default.Add, contentDescription = "Більше порцій")
            }
        }
        // Джерело не вказує кількість порцій, тож користувач має знати, від чого рахується пропорція
        if (isEstimated) {
            Text(
                "Кількість порцій у рецепті не вказана, за основу взято $DEFAULT_SERVINGS",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun TranslationBar(
    enabled: Boolean,
    status: TranslationStatus,
    onToggle: (Boolean) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Українською", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Switch(checked = enabled, onCheckedChange = onToggle)
        }
        when (status) {
            TranslationStatus.Working -> {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text("Перекладаю… Уперше завантажується мовна модель", style = MaterialTheme.typography.bodySmall)
            }

            is TranslationStatus.Failed -> {
                Text(status.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            TranslationStatus.Idle -> {
                if (enabled) Text("Машинний переклад, можливі неточності", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
