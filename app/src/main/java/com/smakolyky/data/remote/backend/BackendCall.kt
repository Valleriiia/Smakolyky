package com.smakolyky.data.remote.backend

import com.smakolyky.data.remote.backend.dto.ErrorDto
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

// Запит до сервера, у якому помилки мережі й відповіді сервера стають зрозумілим повідомленням, а не аварією
suspend fun <T> backendCall(
    json: Json,
    block: suspend () -> T,
): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Result.failure(IllegalStateException(e.serverMessage(json)))
    } catch (e: IOException) {
        Result.failure(IllegalStateException("Немає зв'язку із сервером"))
    }

private fun HttpException.serverMessage(json: Json): String {
    val body = response()?.errorBody()?.string()
    val parsed = body?.let { runCatching { json.decodeFromString(ErrorDto.serializer(), it).error }.getOrNull() }
    return parsed ?: "Помилка сервера (${code()})"
}
