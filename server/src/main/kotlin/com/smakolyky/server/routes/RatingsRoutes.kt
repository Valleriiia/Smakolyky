package com.smakolyky.server.routes

import com.smakolyky.server.dto.RatingRequest
import com.smakolyky.server.error.badRequest
import com.smakolyky.server.plugins.JWT_AUTH
import com.smakolyky.server.security.userId
import com.smakolyky.server.service.RatingService
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.ratingsRoutes(service: RatingService) {
    route("/ratings") {
        // Читати оцінки може будь-хто, залишати — лише авторизований користувач
        get("/{recipeId}") {
            val externalId = call.parameters["recipeId"] ?: throw badRequest("Не вказано ідентифікатор рецепта")
            call.respond(service.summary(externalId))
        }
        authenticate(JWT_AUTH) {
            post {
                call.respond(service.rate(call.userId(), call.receiveBody<RatingRequest>()))
            }
        }
    }
}
