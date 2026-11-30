package com.smakolyky.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(viewModel: ProfileViewModel = hiltViewModel()) {
    val sessionState by viewModel.sessionState.collectAsState()
    val form by viewModel.form.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Профіль") }) }) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (val state = sessionState) {
                SessionState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

                SessionState.LoggedOut ->
                    AuthForm(
                        form = form,
                        onEmailChange = viewModel::onEmailChange,
                        onPasswordChange = viewModel::onPasswordChange,
                        onNameChange = viewModel::onNameChange,
                        onToggleMode = viewModel::toggleMode,
                        onSubmit = viewModel::submit,
                    )

                is SessionState.LoggedIn ->
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = state.session.displayName ?: "Користувач",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(text = state.session.email)
                        Text(
                            text = "Улюблені рецепти та список покупок синхронізуються з сервером",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        OutlinedButton(onClick = viewModel::logout, modifier = Modifier.fillMaxWidth()) {
                            Text("Вийти")
                        }
                    }
            }
        }
    }
}

@Composable
private fun AuthForm(
    form: AuthFormState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onToggleMode: () -> Unit,
    onSubmit: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = if (form.isRegister) "Реєстрація" else "Вхід",
            style = MaterialTheme.typography.titleLarge,
        )
        OutlinedTextField(
            value = form.email,
            onValueChange = onEmailChange,
            label = { Text("Електронна пошта") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
        )
        if (form.isRegister) {
            OutlinedTextField(
                value = form.displayName,
                onValueChange = onNameChange,
                label = { Text("Ім'я (необов'язково)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        OutlinedTextField(
            value = form.password,
            onValueChange = onPasswordChange,
            label = { Text("Пароль") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
        )
        form.error?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = onSubmit, enabled = !form.isLoading, modifier = Modifier.fillMaxWidth()) {
            Text(if (form.isRegister) "Зареєструватися" else "Увійти")
        }
        TextButton(onClick = onToggleMode, modifier = Modifier.fillMaxWidth()) {
            Text(if (form.isRegister) "Вже є акаунт? Увійти" else "Немає акаунта? Зареєструватися")
        }
    }
}
