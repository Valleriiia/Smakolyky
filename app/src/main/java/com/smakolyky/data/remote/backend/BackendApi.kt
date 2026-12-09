package com.smakolyky.data.remote.backend

import com.smakolyky.data.remote.backend.dto.AuthResponseDto
import com.smakolyky.data.remote.backend.dto.FavoriteDto
import com.smakolyky.data.remote.backend.dto.FavoriteRequestDto
import com.smakolyky.data.remote.backend.dto.LoginRequestDto
import com.smakolyky.data.remote.backend.dto.RegisterRequestDto
import com.smakolyky.data.remote.backend.dto.RatingRequestDto
import com.smakolyky.data.remote.backend.dto.RatingsSummaryDto
import com.smakolyky.data.remote.backend.dto.ReplaceShoppingRequestDto
import com.smakolyky.data.remote.backend.dto.ShoppingItemDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface BackendApi {
    @POST("auth/register")
    suspend fun register(
        @Body body: RegisterRequestDto,
    ): AuthResponseDto

    @POST("auth/login")
    suspend fun login(
        @Body body: LoginRequestDto,
    ): AuthResponseDto

    @GET("favorites")
    suspend fun getFavorites(): List<FavoriteDto>

    @POST("favorites")
    suspend fun addFavorite(
        @Body body: FavoriteRequestDto,
    ): FavoriteDto

    // 204 без тіла; Response<Unit>, щоб 404 «немає в улюблених» не перетворювався на виняток
    @DELETE("favorites/{recipeId}")
    suspend fun removeFavorite(
        @Path("recipeId") recipeId: String,
    ): Response<Unit>

    @GET("shopping")
    suspend fun getShopping(): List<ShoppingItemDto>

    @PUT("shopping")
    suspend fun replaceShopping(
        @Body body: ReplaceShoppingRequestDto,
    ): List<ShoppingItemDto>

    @GET("ratings/{recipeId}")
    suspend fun getRatings(
        @Path("recipeId") recipeId: String,
    ): RatingsSummaryDto

    @POST("ratings")
    suspend fun postRating(
        @Body body: RatingRequestDto,
    ): RatingsSummaryDto
}
