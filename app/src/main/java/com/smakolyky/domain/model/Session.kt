package com.smakolyky.domain.model

data class Session(
    val token: String,
    val email: String,
    val displayName: String?,
)
