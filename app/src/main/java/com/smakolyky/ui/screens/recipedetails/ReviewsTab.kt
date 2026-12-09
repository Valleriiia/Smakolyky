package com.smakolyky.ui.screens.recipedetails

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smakolyky.domain.model.RatingsSummary
import com.smakolyky.domain.model.Review

private const val MAX_SCORE = 5

fun LazyListScope.reviewsTabItems(
    state: ReviewsState,
    score: Int,
    comment: String,
    onScoreChange: (Int) -> Unit,
    onCommentChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onRetry: () -> Unit,
    onLoginRequested: () -> Unit,
) {
    item {
        Box(modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp)) {
            when {
                state.isLoading -> Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                state.loadError != null -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(state.loadError, color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = onRetry) { Text("Спробувати знову") }
                }

                else -> state.summary?.let { SummaryHeader(it) }
            }
        }
    }

    item {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
            if (!state.isLoggedIn) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Щоб залишити відгук, увійдіть у профіль")
                    OutlinedButton(onClick = onLoginRequested) { Text("Увійти") }
                }
            } else {
                ReviewForm(
                    score = score,
                    comment = comment,
                    isSubmitting = state.isSubmitting,
                    error = state.submitError,
                    onScoreChange = onScoreChange,
                    onCommentChange = onCommentChange,
                    onSubmit = onSubmit,
                )
            }
        }
    }

    items(state.summary?.reviews.orEmpty()) { review ->
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
            ReviewItem(review)
        }
    }
}

@Composable
private fun SummaryHeader(summary: RatingsSummary) {
    if (summary.count == 0) {
        Text("Відгуків ще немає. Будьте першими!")
    } else {
        Text(
            text = "★ ${"%.1f".format(summary.average)} · ${summary.count} ${reviewsWord(summary.count)}",
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun ReviewForm(
    score: Int,
    comment: String,
    isSubmitting: Boolean,
    error: String?,
    onScoreChange: (Int) -> Unit,
    onCommentChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Ваша оцінка", style = MaterialTheme.typography.titleSmall)
        Row {
            for (value in 1..MAX_SCORE) {
                IconButton(onClick = { onScoreChange(value) }) {
                    Icon(
                        imageVector = if (value <= score) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Оцінка $value",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
        OutlinedTextField(
            value = comment,
            onValueChange = onCommentChange,
            label = { Text("Коментар (необов'язково)") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = onSubmit, enabled = score > 0 && !isSubmitting, modifier = Modifier.fillMaxWidth()) {
            Text("Надіслати відгук")
        }
        Text(
            "Повторна оцінка замінює вашу попередню",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun ReviewItem(review: Review) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(review.userName, fontWeight = FontWeight.Bold)
            Text("★".repeat(review.score) + "☆".repeat(MAX_SCORE - review.score))
        }
        review.comment?.let { Text(it) }
        // createdAt приходить у форматі ISO-8601, для списку досить дати
        Text(review.createdAt.take(DATE_LENGTH), style = MaterialTheme.typography.bodySmall)
    }
}

private const val DATE_LENGTH = 10

// Правила української множини: 1 відгук, 2–4 відгуки, 5+ та 11–14 відгуків
private fun reviewsWord(count: Int): String {
    val lastTwo = count % 100
    val last = count % 10
    return when {
        lastTwo in 11..14 -> "відгуків"
        last == 1 -> "відгук"
        last in 2..4 -> "відгуки"
        else -> "відгуків"
    }
}
