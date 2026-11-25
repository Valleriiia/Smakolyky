package com.smakolyky.server.config

import io.ktor.server.config.ApplicationConfig

data class DatabaseConfig(
    val url: String,
    val driver: String,
    val user: String,
    val password: String,
    val poolSize: Int,
)

fun ApplicationConfig.databaseConfig(): DatabaseConfig {
    val url = property("database.url").getString()
    return DatabaseConfig(
        url = url,
        driver =
            propertyOrNull("database.driver")?.getString()
                ?: if (url.startsWith("jdbc:h2")) "org.h2.Driver" else "org.postgresql.Driver",
        user = property("database.user").getString(),
        password = property("database.password").getString(),
        poolSize = propertyOrNull("database.poolSize")?.getString()?.toIntOrNull() ?: 5,
    )
}
