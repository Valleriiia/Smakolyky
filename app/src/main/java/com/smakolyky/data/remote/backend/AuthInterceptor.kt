package com.smakolyky.data.remote.backend

import com.smakolyky.data.session.SessionStorage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionStorage: SessionStorage,
) : Interceptor {
    // Interceptor виконується на фоновому потоці OkHttp, тому runBlocking тут не блокує інтерфейс
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { sessionStorage.session.first()?.token }
        val request =
            if (token != null) {
                chain.request().newBuilder().header("Authorization", "Bearer $token").build()
            } else {
                chain.request()
            }
        val response = chain.proceed(request)
        // Сервер відхилив токен (прострочений або недійсний) — вихід із облікового запису, щоб не слати його далі
        if (response.code == 401 && token != null) {
            runBlocking { sessionStorage.clear() }
        }
        return response
    }
}
