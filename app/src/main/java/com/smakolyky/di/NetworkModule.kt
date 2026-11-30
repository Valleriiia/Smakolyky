package com.smakolyky.di

import com.smakolyky.data.remote.MealDbApi
import com.smakolyky.data.remote.backend.AuthInterceptor
import com.smakolyky.data.remote.backend.BackendApi
import com.smakolyky.data.session.SessionStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

private const val MEAL_DB_BASE_URL = "https://www.themealdb.com/api/json/v1/1/"

// 10.0.2.2 — комп'ютер, на якому запущено сервер, з точки зору Android-емулятора.
// Для реального телефона замін на IP комп'ютера в Wi-Fi мережі (і додай його в network_security_config.xml)
private const val BACKEND_BASE_URL = "http://10.0.2.2:8080/"

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideJson(): Json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
        }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging =
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
        return OkHttpClient
            .Builder()
            .addInterceptor(logging)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    // TheMealDB — публічний API, токен до нього не додаємо. Клієнт для власного сервера відрізняється лише цим
    @Provides
    @Singleton
    @Named("backend")
    fun provideBackendOkHttpClient(
        base: OkHttpClient,
        sessionStorage: SessionStorage,
    ): OkHttpClient = base.newBuilder().addInterceptor(AuthInterceptor(sessionStorage)).build()

    @Provides
    @Singleton
    @Named("mealDb")
    fun provideMealDbRetrofit(
        okHttpClient: OkHttpClient,
        json: Json,
    ): Retrofit = buildRetrofit(MEAL_DB_BASE_URL, okHttpClient, json)

    @Provides
    @Singleton
    @Named("backend")
    fun provideBackendRetrofit(
        @Named("backend") okHttpClient: OkHttpClient,
        json: Json,
    ): Retrofit = buildRetrofit(BACKEND_BASE_URL, okHttpClient, json)

    @Provides
    @Singleton
    fun provideMealDbApi(
        @Named("mealDb") retrofit: Retrofit,
    ): MealDbApi = retrofit.create(MealDbApi::class.java)

    @Provides
    @Singleton
    fun provideBackendApi(
        @Named("backend") retrofit: Retrofit,
    ): BackendApi = retrofit.create(BackendApi::class.java)

    private fun buildRetrofit(
        baseUrl: String,
        client: OkHttpClient,
        json: Json,
    ): Retrofit =
        Retrofit
            .Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
}
