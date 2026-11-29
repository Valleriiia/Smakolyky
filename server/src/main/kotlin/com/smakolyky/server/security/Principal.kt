package com.smakolyky.server.security

import com.smakolyky.server.error.unauthorized
import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal

fun ApplicationCall.userId(): Long =
    principal<JWTPrincipal>()?.payload?.getClaim(JwtService.CLAIM_USER_ID)?.asLong()
        ?: throw unauthorized("Потрібна авторизація")
