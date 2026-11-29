package com.smakolyky.server.routes

import com.smakolyky.server.dto.FavoriteRequest
import com.smakolyky.server.error.badRequest
import com.smakolyky.server.error.notFound
import com.smakolyky.server.plugins.JWT_AUTH
import com.smakolyky.server.security.userId
import com.smakolyky.server.service.FavoriteService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.favoritesRoutes(service: FavoriteService) {
    authenticate(JWT_AUTH) {
        route("/favorites") {
            get {
                call.respond(service.list(call.userId()))
            }
            post {
                val request = call.receiveBody<FavoriteRequest>()
                val result = service.add(call.userId(), request.recipe)
                call.respond(if (result.created) HttpStatusCode.Created else HttpStatusCode.OK, result.favorite)
            }
            // {recipeId} — це externalId рецепта (ідентифікатор у TheMealDB)
            delete("/{recipeId}") {
                val externalId = call.parameters["recipeId"] ?: throw badRequest("Не вказано ідентифікатор рецепта")
                if (service.remove(call.userId(), externalId)) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    throw notFound("Рецепта немає в улюблених")
                }
            }
        }
    }
}
