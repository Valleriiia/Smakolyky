package com.smakolyky.server.service

import com.smakolyky.server.config.JwtConfig
import com.smakolyky.server.repository.FavoriteRepository
import com.smakolyky.server.repository.RatingRepository
import com.smakolyky.server.repository.RecipeRepository
import com.smakolyky.server.repository.ShoppingRepository
import com.smakolyky.server.repository.UserRepository
import com.smakolyky.server.security.JwtService
import com.smakolyky.server.security.PasswordHasher
import org.jetbrains.exposed.sql.Database

class Services(
    val jwt: JwtService,
    val auth: AuthService,
    val favorites: FavoriteService,
    val ratings: RatingService,
    val shopping: ShoppingService,
)

fun buildServices(
    db: Database,
    jwtConfig: JwtConfig,
    passwordIterations: Int,
): Services {
    val jwt = JwtService(jwtConfig)
    val recipes = RecipeRepository()
    return Services(
        jwt = jwt,
        auth = AuthService(db, UserRepository(), PasswordHasher(passwordIterations), jwt),
        favorites = FavoriteService(db, recipes, FavoriteRepository()),
        ratings = RatingService(db, recipes, RatingRepository()),
        shopping = ShoppingService(db, recipes, ShoppingRepository()),
    )
}
