package tn.studio.kspdemoapp.presentation

sealed class LoginEvent {
    data class EmailChanged(val email: String) : LoginEvent()
    data class PasswordChanged(val password: String) : LoginEvent()
    data object LoginClicked : LoginEvent()
    data object ForgotPasswordClicked : LoginEvent()
    data object DismissError : LoginEvent()
    data object TogglePasswordVisibility : LoginEvent()
}

