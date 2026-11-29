package com.smakolyky.server.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    val displayName: String? = null,
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
)

@Serializable
data class UserResponse(
    val id: Long,
    val email: String,
    val displayName: String?,
)

@Serializable
data class AuthResponse(
    val token: String,
    val user: UserResponse,
)
