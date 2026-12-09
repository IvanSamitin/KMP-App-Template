package com.jetbrains.kmpapp.presentation.feature_registration.registration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RegistrationRoot(
    viewModel: RegistrationViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    RegistrationScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    state: RegistrationState,
    onAction: (RegistrationAction) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = {
                Text("Регистрация", style = MaterialTheme.typography.headlineLarge)
            },
            navigationIcon = {
                IconButton(onClick = {
                    onAction(RegistrationAction.NavigateBack)
                }) {
                    Icon(imageVector = Icons.Default.KeyboardArrowLeft, contentDescription = null)
                }
            },
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = "Для регситрации введите логин, email и пароль",
                textAlign = TextAlign.Center,
            )
            OutlinedTextField(
                value = state.login,
                onValueChange = {
                    onAction(RegistrationAction.LoginChanged(it))
                },
                isError = state.loginError != null,
                label = {
                    Text(text = "Логин")
                },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
            )
            if (state.loginError != null) {
                Text(
                    text = state.loginError.asString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.End),
                )
            }

            OutlinedTextField(
                value = state.email,
                onValueChange = {
                    onAction(RegistrationAction.EmailChanged(it))
                },
                label = {
                    Text(text = "Email")
                },
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next,
                ),
                isError = state.emailError != null,
                modifier = Modifier.fillMaxWidth(),
            )
            if (state.emailError != null) {
                Text(
                    text = state.emailError.asString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.End),
                )
            }

            OutlinedTextField(
                value = state.password,
                onValueChange = {
                    onAction(RegistrationAction.PasswordChanged(it))
                },
                label = {
                    Text(text = "Пароль")
                },
                isError = state.passwordError != null,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next,
                ),
                visualTransformation = PasswordVisualTransformation(),
            )
            if (state.passwordError != null) {
                Text(
                    text = state.passwordError.asString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.End),
                )
            }

            OutlinedTextField(
                value = state.repeatedPassword,
                onValueChange = {
                    onAction(RegistrationAction.RepeatedPasswordChanged(it))
                },
                label = {
                    Text(text = "Повторите пароль")
                },
                isError = state.repeatedPasswordError != null,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                visualTransformation = PasswordVisualTransformation(),
            )
            if (state.repeatedPasswordError != null) {
                Text(
                    text = state.repeatedPasswordError.asString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.End),
                )
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    onAction(RegistrationAction.Submit)
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "Зарегистрироваться")
            }

            OutlinedButton(
                onClick = {
                    onAction(RegistrationAction.NavigateBack)
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "Уже зарегистрирован")
            }
        }
    }
}
