package com.smakolyky.domain.model

data class Review(
    val userName: String,
    val score: Int,
    val comment: String?,
    val createdAt: String,
)

data class RatingsSummary(
    val average: Double,
    val count: Int,
    val reviews: List<Review>,
)
