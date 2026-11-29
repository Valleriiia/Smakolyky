package com.smakolyky.server.plugins

import com.smakolyky.server.error.ErrorResponse
import com.smakolyky.server.security.JwtService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.response.respond

const val JWT_AUTH = "auth-jwt"

fun Application.configureSecurity(jwtService: JwtService) {
    install(Authentication) {
        jwt(JWT_AUTH) {
            realm = jwtService.realm
            verifier(jwtService.verifier)
            validate { credential ->
                // Токен без userId (наприклад, підписаний чужою системою тим самим ключем) не приймаємо
                if (credential.payload.getClaim(JwtService.CLAIM_USER_ID).asLong() != null) {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
            challenge { _, _ ->
                call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Потрібна авторизація"))
            }
        }
    }
}
