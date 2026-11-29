package com.smakolyky.server.repository

import com.smakolyky.server.models.Ratings
import com.smakolyky.server.models.Users
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update
import java.time.Instant

data class RatingRow(
    val userName: String,
    val score: Int,
    val comment: String?,
    val createdAt: Instant,
)

class RatingRepository {
    // Один користувач має одну оцінку на рецепт: повторна оцінка оновлює попередню
    fun upsert(
        uid: Long,
        rid: Long,
        scoreValue: Int,
        commentValue: String?,
    ) {
        val updated =
            Ratings.update({ (Ratings.userId eq uid) and (Ratings.recipeId eq rid) }) {
                it[Ratings.score] = scoreValue
                it[Ratings.comment] = commentValue
                it[Ratings.createdAt] = Instant.now()
            }
        if (updated == 0) {
            Ratings.insert {
                it[Ratings.userId] = uid
                it[Ratings.recipeId] = rid
                it[Ratings.score] = scoreValue
                it[Ratings.comment] = commentValue
                it[Ratings.createdAt] = Instant.now()
            }
        }
    }

    fun listFor(rid: Long): List<RatingRow> =
        (Ratings innerJoin Users)
            .selectAll()
            .where { Ratings.recipeId eq rid }
            .orderBy(Ratings.createdAt, SortOrder.DESC)
            .map {
                RatingRow(
                    // Пошту інших користувачів не розкриваємо: якщо імені немає, показуємо лише її початок
                    userName = it[Users.displayName] ?: it[Users.email].substringBefore("@"),
                    score = it[Ratings.score],
                    comment = it[Ratings.comment],
                    createdAt = it[Ratings.createdAt],
                )
            }
}
