package com.smakolyky.server.repository

import com.smakolyky.server.models.Users
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import java.time.Instant

data class UserRecord(
    val id: Long,
    val email: String,
    val passwordHash: String,
    val displayName: String?,
)

// Усі методи репозиторіїв викликаються всередині транзакції, яку відкриває сервіс (Database.dbQuery)
class UserRepository {
    fun findByEmail(mail: String): UserRecord? =
        Users
            .selectAll()
            .where { Users.email eq mail }
            .map { it.toUser() }
            .singleOrNull()

    fun findById(userId: Long): UserRecord? =
        Users
            .selectAll()
            .where { Users.id eq userId }
            .map { it.toUser() }
            .singleOrNull()

    fun create(
        mail: String,
        hash: String,
        name: String?,
    ): UserRecord {
        val newId =
            Users.insert {
                it[Users.email] = mail
                it[Users.passwordHash] = hash
                it[Users.displayName] = name
                it[Users.createdAt] = Instant.now()
            }[Users.id]
        return UserRecord(newId, mail, hash, name)
    }

    private fun ResultRow.toUser() =
        UserRecord(
            id = this[Users.id],
            email = this[Users.email],
            passwordHash = this[Users.passwordHash],
            displayName = this[Users.displayName],
        )
}
