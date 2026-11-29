package com.smakolyky.server

import com.smakolyky.server.config.databaseConfig
import com.smakolyky.server.config.jwtConfig
import com.smakolyky.server.config.passwordIterations
import com.smakolyky.server.plugins.configureErrorHandling
import com.smakolyky.server.plugins.configureMonitoring
import com.smakolyky.server.plugins.configureRouting
import com.smakolyky.server.plugins.configureSecurity
import com.smakolyky.server.plugins.configureSerialization
import com.smakolyky.server.plugins.connectToDatabase
import com.smakolyky.server.plugins.createSchema
import com.smakolyky.server.service.buildServices
import io.ktor.server.application.Application
import io.ktor.server.netty.EngineMain

// Порт і модулі беруться з application.conf (PORT можна перевизначити змінною середовища)
fun main(args: Array<String>) = EngineMain.main(args)

fun Application.module() {
    val database = connectToDatabase(environment.config.databaseConfig())
    database.createSchema()

    val config = environment.config
    val services = buildServices(database, config.jwtConfig(), config.passwordIterations())

    configureSerialization()
    configureMonitoring()
    configureErrorHandling()
    configureSecurity(services.jwt)
    configureRouting(services)
}
