package com.smakolyky.server.routes

import com.smakolyky.server.dto.LoginRequest
import com.smakolyky.server.dto.RegisterRequest
import com.smakolyky.server.plugins.JWT_AUTH
import com.smakolyky.server.security.userId
import com.smakolyky.server.service.AuthService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlinx.serialization.Serializable

@Serializable
data class NotImplementedResponse(
    val message: String = "Not implemented yet",
)

fun Route.authRoutes(authService: AuthService) {
    route("/auth") {
        post("/register") {
            call.respond(HttpStatusCode.Created, authService.register(call.receiveBody<RegisterRequest>()))
        }
        post("/login") {
            call.respond(authService.login(call.receiveBody<LoginRequest>()))
        }
        authenticate(JWT_AUTH) {
            get("/me") {
                call.respond(authService.me(call.userId()))
            }
        }
    }
}
