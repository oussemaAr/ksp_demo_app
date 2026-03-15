package tn.studio.kspdemoapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tn.studio.kspdemoapp.domain.AuthRepository
import tn.studio.kspdemoapp.domain.AuthResult


class LoginViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState.Initial)
    val state: StateFlow<LoginState> = _state.asStateFlow()

    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.EmailChanged ->
                _state.update { it.copy(email = event.email) }

            is LoginEvent.PasswordChanged ->
                _state.update { it.copy(password = event.password) }

            is LoginEvent.LoginClicked ->
                login()

            is LoginEvent.ForgotPasswordClicked ->
                handleForgotPassword()

            is LoginEvent.DismissError ->
                _state.update { it.copy(error = null) }

            is LoginEvent.TogglePasswordVisibility ->
                _state.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
        }
    }

    private fun login() {
        val current = _state.value
        if (!current.isLoginEnabled) return

        viewModelScope.launch {
            _state.update { it.toLoading() }

            when (val result = authRepository.login(current.email, current.password)) {
                is AuthResult.Success -> {
                    _state.update { it.toSuccess() }
                }

                is AuthResult.Error -> {
                    _state.update { it.toError(result.message) }
                }
            }
        }
    }

    private fun handleForgotPassword() {
        _state.update { it.copy(error = "Password reset email sent to ${it.email}") }
    }
}