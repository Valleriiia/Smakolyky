package com.smakolyky.data.sync

import com.smakolyky.domain.repository.AuthRepository
import com.smakolyky.domain.repository.FavoritesRepository
import com.smakolyky.domain.repository.ShoppingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

// Повна синхронізація запускається щоразу, коли з'являється нова сесія: після входу чи реєстрації
// і при запуску застосунку, якщо користувач уже ввійшов раніше
@Singleton
class SyncManager
    @Inject
    constructor(
        private val auth: AuthRepository,
        private val favorites: FavoritesRepository,
        private val shopping: ShoppingRepository,
    ) {
        fun start(scope: CoroutineScope) {
            scope.launch {
                auth.session
                    .map { it?.token }
                    .distinctUntilChanged()
                    .collect { token ->
                        if (token != null) syncAll()
                    }
            }
        }

        // Збій однієї синхронізації не повинен ламати іншу, тому кожна захищена окремо
        private suspend fun syncAll() {
            attempt { favorites.sync() }
            attempt { shopping.sync() }
        }

        private suspend fun attempt(block: suspend () -> Unit) {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // сервер недоступний — повторимо при наступному запуску
            }
        }
    }
