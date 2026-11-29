package com.smakolyky.server.plugins

import com.smakolyky.server.routes.authRoutes
import com.smakolyky.server.routes.favoritesRoutes
import com.smakolyky.server.routes.ratingsRoutes
import com.smakolyky.server.routes.shoppingRoutes
import com.smakolyky.server.service.Services
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing

fun Application.configureRouting(services: Services) {
    routing {
        get("/health") { call.respondText("OK", status = HttpStatusCode.OK) }

        authRoutes(services.auth)
        favoritesRoutes(services.favorites)
        ratingsRoutes(services.ratings)
        shoppingRoutes(services.shopping)
    }
}
