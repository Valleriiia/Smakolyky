package com.smakolyky.data.translate

import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// Переклад виконується на пристрої: ключі не потрібні, а після разового завантаження моделі (≈30 МБ) працює й офлайн
@Singleton
class MlKitTranslator
    @Inject
    constructor() {
        private val translator by lazy {
            Translation.getClient(
                TranslatorOptions
                    .Builder()
                    .setSourceLanguage(TranslateLanguage.ENGLISH)
                    .setTargetLanguage(TranslateLanguage.UKRAINIAN)
                    .build(),
            )
        }

        suspend fun prepare() {
            translator.downloadModelIfNeeded(DownloadConditions.Builder().build()).await()
        }

        suspend fun translate(text: String): String = if (text.isBlank()) text else translator.translate(text).await()
    }

// Власний await замість бібліотеки kotlinx-coroutines-play-services: потрібен лише в цьому файлі
private suspend fun <T> Task<T>.await(): T =
    suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { continuation.resume(it) }
        addOnFailureListener { continuation.resumeWithException(it) }
        addOnCanceledListener { continuation.cancel() }
    }
