package com.smakolyky.server.service

import com.smakolyky.server.dto.AuthResponse
import com.smakolyky.server.dto.LoginRequest
import com.smakolyky.server.dto.RegisterRequest
import com.smakolyky.server.dto.UserResponse
import com.smakolyky.server.error.badRequest
import com.smakolyky.server.error.conflict
import com.smakolyky.server.error.unauthorized
import com.smakolyky.server.plugins.dbQuery
import com.smakolyky.server.repository.UserRecord
import com.smakolyky.server.repository.UserRepository
import com.smakolyky.server.security.JwtService
import com.smakolyky.server.security.PasswordHasher
import org.jetbrains.exposed.sql.Database

class AuthService(
    private val db: Database,
    private val users: UserRepository,
    private val hasher: PasswordHasher,
    private val jwt: JwtService,
) {
    suspend fun register(request: RegisterRequest): AuthResponse {
        val mail = request.email.trim().lowercase()
        if (mail.length > 255 || !EMAIL_REGEX.matches(mail)) throw badRequest("Некоректна електронна пошта")
        if (request.password.length !in MIN_PASSWORD..MAX_PASSWORD) {
            throw badRequest("Пароль має містити від $MIN_PASSWORD до $MAX_PASSWORD символів")
        }
        val name = request.displayName?.trim()?.takeIf { it.isNotEmpty() }
        if (name != null && name.length > 100) throw badRequest("Ім'я не може бути довшим за 100 символів")

        // Хешування навмисно повільне, тому робимо його до відкриття транзакції
        val hash = hasher.hash(request.password)
        val user =
            db.dbQuery {
                if (users.findByEmail(mail) != null) throw conflict("Користувач з такою поштою вже існує")
                users.create(mail, hash, name)
            }
        return authResponse(user)
    }

    suspend fun login(request: LoginRequest): AuthResponse {
        val mail = request.email.trim().lowercase()
        val user = db.dbQuery { users.findByEmail(mail) }
        // Однакова відповідь для неіснуючої пошти й хибного пароля, щоб не підказувати, які пошти зареєстровані
        if (user == null || !hasher.verify(request.password, user.passwordHash)) {
            throw unauthorized("Невірна пошта або пароль")
        }
        return authResponse(user)
    }

    suspend fun me(userId: Long): UserResponse {
        val user = db.dbQuery { users.findById(userId) } ?: throw unauthorized("Користувача не знайдено")
        return user.toResponse()
    }

    private fun authResponse(user: UserRecord) = AuthResponse(token = jwt.createToken(user.id, user.email), user = user.toResponse())

    private fun UserRecord.toResponse() = UserResponse(id = id, email = email, displayName = displayName)

    private companion object {
        val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
        const val MIN_PASSWORD = 6
        const val MAX_PASSWORD = 128
    }
}
