package com.smakolyky.server.routes

import com.smakolyky.server.error.badRequest
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import kotlin.coroutines.cancellation.CancellationException

// Порожнє тіло, не JSON або відсутнє обов'язкове поле дають однакову відповідь 400
suspend inline fun <reified T : Any> ApplicationCall.receiveBody(): T =
    try {
        receive<T>()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        throw badRequest("Некоректне тіло запиту")
    }
