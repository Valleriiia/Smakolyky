package com.smakolyky.server.plugins

import com.smakolyky.server.config.DatabaseConfig
import com.smakolyky.server.models.Favorites
import com.smakolyky.server.models.Ratings
import com.smakolyky.server.models.Recipes
import com.smakolyky.server.models.ShoppingItems
import com.smakolyky.server.models.Users
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.Transaction
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.transactions.transaction

fun Application.connectToDatabase(config: DatabaseConfig): Database {
    val dataSource =
        HikariDataSource(
            HikariConfig().apply {
                jdbcUrl = config.url
                driverClassName = config.driver
                username = config.user
                password = config.password
                maximumPoolSize = config.poolSize
                isAutoCommit = false
                validate()
            },
        )
    // Без цього пул з'єднань лишається відкритим після зупинки сервера (і між тестами)
    environment.monitor.subscribe(ApplicationStopped) { dataSource.close() }
    return Database.connect(dataSource)
}

fun Database.createSchema() {
    transaction(this) {
        SchemaUtils.create(Users, Recipes, Favorites, Ratings, ShoppingItems)
    }
}

// JDBC блокуючий, тому транзакції виконуються на Dispatchers.IO, а не на потоках Ktor
suspend fun <T> Database.dbQuery(block: Transaction.() -> T): T = newSuspendedTransaction(Dispatchers.IO, this) { block() }
