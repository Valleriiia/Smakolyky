package com.smakolyky.domain.repository

import com.smakolyky.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val session: Flow<Session?>

    suspend fun login(
        email: String,
        password: String,
    ): Result<Unit>

    suspend fun register(
        email: String,
        password: String,
        displayName: String?,
    ): Result<Unit>

    suspend fun logout()
}
