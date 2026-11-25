package com.smakolyky.server.plugins

import com.smakolyky.server.error.ApiException
import com.smakolyky.server.error.ErrorResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond

fun Application.configureErrorHandling() {
    install(StatusPages) {
        exception<ApiException> { call, cause ->
            call.respond(cause.status, ErrorResponse(cause.message ?: "Помилка запиту"))
        }
        exception<Throwable> { call, cause ->
            // Деталі лишаються в журналі, клієнту внутрішня помилка не розкривається
            call.application.log.error("Необроблений виняток", cause)
            call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Внутрішня помилка сервера"))
        }
    }
}
