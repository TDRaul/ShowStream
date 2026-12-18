package com.raul.showstream

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raul.showstream.presentation.RegisterViewModel

@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    registerViewModel: RegisterViewModel = viewModel()
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var repeatedPassword by rememberSaveable { mutableStateOf("") }

    var emailError by rememberSaveable { mutableStateOf("") }
    var passwordError by rememberSaveable { mutableStateOf("") }
    var repeatedPasswordError by rememberSaveable { mutableStateOf("") }

    val uiState by registerViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.registered) {
        if (uiState.registered) {
            onRegistered()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        val message = uiState.errorMessage

        if (message != null) {
            snackbarHostState.showSnackbar(message)
            registerViewModel.clearError()
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TextButton(onClick = onBack) {
                Text("Volver al login")
            }

            Text(
                text = "Crear cuenta",
                style = MaterialTheme.typography.headlineLarge
            )

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    emailError = ""
                },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading && !uiState.registered,
                singleLine = true,
                isError = emailError.isNotEmpty(),
                supportingText = {
                    if (emailError.isNotEmpty()) {
                        Text(emailError)
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                )
            )

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    passwordError = ""
                    repeatedPasswordError = ""
                },
                label = { Text("Contraseña") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading && !uiState.registered,
                singleLine = true,
                isError = passwordError.isNotEmpty(),
                supportingText = {
                    if (passwordError.isNotEmpty()) {
                        Text(passwordError)
                    } else {
                        Text("Mínimo 8 caracteres")
                    }
                },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                )
            )

            OutlinedTextField(
                value = repeatedPassword,
                onValueChange = {
                    repeatedPassword = it
                    repeatedPasswordError = ""
                },
                label = { Text("Repetir contraseña") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading && !uiState.registered,
                singleLine = true,
                isError = repeatedPasswordError.isNotEmpty(),
                supportingText = {
                    if (repeatedPasswordError.isNotEmpty()) {
                        Text(repeatedPasswordError)
                    }
                },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                )
            )

            Button(
                onClick = {
                    email = email.trim()

                    // Compruebo los campos antes de enviar el registro.
                    emailError = when {
                        email.isBlank() -> "Introduce tu email."
                        !Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                            "Introduce un email válido."
                        else -> ""
                    }

                    passwordError = when {
                        password.isBlank() -> "Introduce una contraseña."
                        password.length < 8 -> "Utiliza al menos 8 caracteres."
                        else -> ""
                    }

                    repeatedPasswordError = when {
                        repeatedPassword.isBlank() -> "Repite la contraseña."
                        repeatedPassword != password ->
                            "Las contraseñas no coinciden."
                        else -> ""
                    }

                    if (
                        emailError.isEmpty() &&
                        passwordError.isEmpty() &&
                        repeatedPasswordError.isEmpty()
                    ) {
                        registerViewModel.register(email, password)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading && !uiState.registered
            ) {
                Text(
                    if (uiState.isLoading) "Registrando..."
                    else "Registrarse"
                )
            }

            if (uiState.isLoading) {
                CircularProgressIndicator()
            }
        }
    }
}