package com.smakolyky.server.routes

import com.smakolyky.server.dto.ReplaceShoppingRequest
import com.smakolyky.server.plugins.JWT_AUTH
import com.smakolyky.server.security.userId
import com.smakolyky.server.service.ShoppingService
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.shoppingRoutes(service: ShoppingService) {
    authenticate(JWT_AUTH) {
        route("/shopping") {
            get {
                call.respond(service.list(call.userId()))
            }
            put {
                call.respond(service.replace(call.userId(), call.receiveBody<ReplaceShoppingRequest>()))
            }
        }
    }
}
