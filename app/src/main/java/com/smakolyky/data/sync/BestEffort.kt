package com.smakolyky.data.sync

import com.smakolyky.data.session.SessionStorage
import kotlinx.coroutines.flow.first
import kotlin.coroutines.cancellation.CancellationException

// Зміна спершу записується локально, а на сервер іде «за можливості»: без входу або без мережі
// вона просто лишається на пристрої, а повна синхронізація (SyncManager) доганяє її при наступному запуску
suspend fun SessionStorage.bestEffort(block: suspend () -> Unit) {
    if (session.first() == null) return
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        // навмисно ігноруємо: див. коментар вище
    }
}
