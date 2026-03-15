package tn.studio.kspdemoapp.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun LoginRoute(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = remember { LoginViewModel() },
) {
    val state by viewModel.state.collectAsState()

    val actions = rememberLoginActions(
        onEmailChanged = { viewModel.onEvent(LoginEvent.EmailChanged(it)) },
        onPasswordChanged = { viewModel.onEvent(LoginEvent.PasswordChanged(it)) },
        onLoginClicked = { viewModel.onEvent(LoginEvent.LoginClicked) },
        onForgotPasswordClicked = { viewModel.onEvent(LoginEvent.ForgotPasswordClicked) },
        onDismissError = { viewModel.onEvent(LoginEvent.DismissError) },
        onTogglePasswordVisibility = { viewModel.onEvent(LoginEvent.TogglePasswordVisibility) }
    )

    Box(modifier) {
        LoginScreen(state = state, actions = actions)
    }
}

@Composable
fun LoginScreen(
    state: LoginState,
    actions: LoginActionsDispatcher
) {
    if (state.isLoggedIn) {
        return
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Welcome Back",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Sign in to continue",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = state.email,
                onValueChange = actions.onEmailChanged,
                label = { Text("Email") },
                isError = state.emailError != null,
                supportingText = state.emailError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.password,
                onValueChange = actions.onPasswordChanged,
                label = { Text("Password") },
                isError = state.passwordError != null,
                supportingText = state.passwordError?.let { { Text(it) } },
                visualTransformation = if (state.isPasswordVisible)
                    VisualTransformation.None
                else
                    PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = actions.onTogglePasswordVisibility) {
                        Text(if (state.isPasswordVisible) "Hide" else "Show")
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { actions.onLoginClicked() }
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    onClick = actions.onForgotPasswordClicked,
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Text("Forgot password?")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = actions.onLoginClicked,
                enabled = state.isLoginEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Sign In")
                }
            }

            state.error?.let { errorMessage ->
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = actions.onDismissError) {
                            Text("Dismiss")
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Login — Initial")
@Composable
fun LoginScreenPreview() {
    MaterialTheme {
        LoginScreen(
            state = LoginState.Initial,
            actions = LoginActionsDispatcher.Preview
        )
    }
}

@Preview(showBackground = true, name = "Login — Filled")
@Composable
fun LoginScreenFilledPreview() {
    MaterialTheme {
        LoginScreen(
            state = LoginState(
                email = "john@example.com",
                password = "123456",
                isLoggedIn = true
            ),
            actions = LoginActionsDispatcher.Preview
        )
    }
}

@Preview(showBackground = true, name = "Login — Loading")
@Composable
fun LoginScreenLoadingPreview() {
    MaterialTheme {
        LoginScreen(
            state = LoginState(
                email = "john@example.com",
                password = "123456",
                isLoading = true
            ),
            actions = LoginActionsDispatcher.Preview
        )
    }
}

@Preview(showBackground = true, name = "Login — Error")
@Composable
fun LoginScreenErrorPreview() {
    MaterialTheme {
        LoginScreen(
            state = LoginState(
                email = "john@example.com",
                password = "wrong",
                error = "Invalid credentials. Please try again."
            ),
            actions = LoginActionsDispatcher.Preview
        )
    }
}