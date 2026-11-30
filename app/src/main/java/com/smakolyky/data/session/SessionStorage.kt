package com.smakolyky.data.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.smakolyky.domain.model.Session
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

@Singleton
class SessionStorage
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        val session: Flow<Session?> =
            context.sessionDataStore.data.map { prefs ->
                val token = prefs[TOKEN] ?: return@map null
                Session(token = token, email = prefs[EMAIL].orEmpty(), displayName = prefs[NAME])
            }

        suspend fun save(session: Session) {
            context.sessionDataStore.edit { prefs ->
                prefs[TOKEN] = session.token
                prefs[EMAIL] = session.email
                if (session.displayName != null) prefs[NAME] = session.displayName else prefs.remove(NAME)
            }
        }

        suspend fun clear() {
            context.sessionDataStore.edit { it.clear() }
        }

        private companion object {
            val TOKEN = stringPreferencesKey("token")
            val EMAIL = stringPreferencesKey("email")
            val NAME = stringPreferencesKey("display_name")
        }
    }
