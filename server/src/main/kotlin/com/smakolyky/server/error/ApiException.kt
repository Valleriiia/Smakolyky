package com.smakolyky.server.error

import io.ktor.http.HttpStatusCode
import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponse(
    val error: String,
)

class ApiException(
    val status: HttpStatusCode,
    message: String,
) : RuntimeException(message)

fun badRequest(message: String) = ApiException(HttpStatusCode.BadRequest, message)

fun unauthorized(message: String) = ApiException(HttpStatusCode.Unauthorized, message)

fun notFound(message: String) = ApiException(HttpStatusCode.NotFound, message)

fun conflict(message: String) = ApiException(HttpStatusCode.Conflict, message)
