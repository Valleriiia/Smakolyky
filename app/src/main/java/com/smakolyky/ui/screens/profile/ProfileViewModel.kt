package com.smakolyky.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smakolyky.domain.model.Session
import com.smakolyky.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// Loading потрібен, щоб на старті не блимала форма входу, поки сесія ще читається з диска
sealed interface SessionState {
    data object Loading : SessionState

    data object LoggedOut : SessionState

    data class LoggedIn(
        val session: Session,
    ) : SessionState
}

data class AuthFormState(
    val email: String = "",
    val password: String = "",
    val displayName: String = "",
    val isRegister: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class ProfileViewModel
    @Inject
    constructor(
        private val auth: AuthRepository,
    ) : ViewModel() {
        val sessionState: StateFlow<SessionState> =
            auth.session
                .map<Session?, SessionState> { if (it == null) SessionState.LoggedOut else SessionState.LoggedIn(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SessionState.Loading)

        private val _form = MutableStateFlow(AuthFormState())
        val form: StateFlow<AuthFormState> = _form.asStateFlow()

        fun onEmailChange(value: String) = _form.update { it.copy(email = value, error = null) }

        fun onPasswordChange(value: String) = _form.update { it.copy(password = value, error = null) }

        fun onNameChange(value: String) = _form.update { it.copy(displayName = value, error = null) }

        fun toggleMode() = _form.update { it.copy(isRegister = !it.isRegister, error = null) }

        fun submit() {
            val current = _form.value
            if (current.isLoading) return
            if (current.email.isBlank() || current.password.isBlank()) {
                _form.update { it.copy(error = "Введіть пошту та пароль") }
                return
            }
            viewModelScope.launch {
                _form.update { it.copy(isLoading = true, error = null) }
                val email = current.email.trim()
                val result =
                    if (current.isRegister) {
                        auth.register(email, current.password, current.displayName.trim().ifEmpty { null })
                    } else {
                        auth.login(email, current.password)
                    }
                result.fold(
                    onSuccess = { _form.value = AuthFormState() },
                    onFailure = { e -> _form.update { it.copy(isLoading = false, error = e.message) } },
                )
            }
        }

        fun logout() {
            viewModelScope.launch { auth.logout() }
        }
    }
