package com.smakolyky.data.repository

import com.smakolyky.data.local.dao.FavoriteDao
import com.smakolyky.data.local.dao.ShoppingDao
import com.smakolyky.data.remote.backend.BackendApi
import com.smakolyky.data.remote.backend.dto.AuthResponseDto
import com.smakolyky.data.remote.backend.dto.ErrorDto
import com.smakolyky.data.remote.backend.dto.LoginRequestDto
import com.smakolyky.data.remote.backend.dto.RegisterRequestDto
import com.smakolyky.data.session.SessionStorage
import com.smakolyky.domain.model.Session
import com.smakolyky.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class AuthRepositoryImpl
    @Inject
    constructor(
        private val api: BackendApi,
        private val storage: SessionStorage,
        private val json: Json,
        private val favoriteDao: FavoriteDao,
        private val shoppingDao: ShoppingDao,
    ) : AuthRepository {
        override val session: Flow<Session?> = storage.session

        override suspend fun login(
            email: String,
            password: String,
        ): Result<Unit> = authenticate { api.login(LoginRequestDto(email, password)) }

        override suspend fun register(
            email: String,
            password: String,
            displayName: String?,
        ): Result<Unit> = authenticate { api.register(RegisterRequestDto(email, password, displayName)) }

        // Улюблені й список покупок належать акаунту, тому після виходу локальні копії очищаються:
        // інакше наступний користувач цього пристрою отримав би чужі дані у своєму акаунті
        override suspend fun logout() {
            storage.clear()
            favoriteDao.deleteAll()
            shoppingDao.deleteAll()
        }

        // Помилки перетворюються на зрозумілі користувачу повідомлення, а не на аварійне завершення
        private suspend fun authenticate(request: suspend () -> AuthResponseDto): Result<Unit> =
            try {
                val response = request()
                storage.save(Session(response.token, response.user.email, response.user.displayName))
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                Result.failure(IllegalStateException(e.serverMessage()))
            } catch (e: IOException) {
                Result.failure(IllegalStateException("Немає зв'язку із сервером"))
            }

        private fun HttpException.serverMessage(): String {
            val body = response()?.errorBody()?.string()
            val parsed = body?.let { runCatching { json.decodeFromString(ErrorDto.serializer(), it).error }.getOrNull() }
            return parsed ?: "Помилка сервера (${code()})"
        }
    }
