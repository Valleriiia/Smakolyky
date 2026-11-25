package com.smakolyky.server

import com.smakolyky.server.config.databaseConfig
import com.smakolyky.server.plugins.configureErrorHandling
import com.smakolyky.server.plugins.configureMonitoring
import com.smakolyky.server.plugins.configureRouting
import com.smakolyky.server.plugins.configureSerialization
import com.smakolyky.server.plugins.connectToDatabase
import com.smakolyky.server.plugins.createSchema
import io.ktor.server.application.Application
import io.ktor.server.netty.EngineMain

// Порт і модулі беруться з application.conf (PORT можна перевизначити змінною середовища)
fun main(args: Array<String>) = EngineMain.main(args)

fun Application.module() {
    val database = connectToDatabase(environment.config.databaseConfig())
    database.createSchema()

    configureSerialization()
    configureMonitoring()
    configureErrorHandling()
    configureRouting()
}
