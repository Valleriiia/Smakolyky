package com.smakolyky.server.security

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import com.smakolyky.server.config.JwtConfig
import java.util.Date

class JwtService(
    private val config: JwtConfig,
) {
    private val algorithm = Algorithm.HMAC256(config.secret)

    val realm: String get() = config.realm

    val verifier: JWTVerifier =
        JWT
            .require(algorithm)
            .withIssuer(config.issuer)
            .withAudience(config.audience)
            .build()

    fun createToken(
        userId: Long,
        email: String,
    ): String =
        JWT
            .create()
            .withIssuer(config.issuer)
            .withAudience(config.audience)
            .withClaim(CLAIM_USER_ID, userId)
            .withClaim(CLAIM_EMAIL, email)
            .withExpiresAt(Date(System.currentTimeMillis() + config.expirationMinutes * 60_000))
            .sign(algorithm)

    companion object {
        const val CLAIM_USER_ID = "userId"
        const val CLAIM_EMAIL = "email"
    }
}
