package tn.studio.kspdemoapp.presentation

data class LoginState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isLoggedIn: Boolean = false
) {
    companion object {
        val Initial = LoginState()
    }

    val isLoginEnabled: Boolean
        get() = email.isNotBlank() && password.isNotBlank() && !isLoading

    val emailError: String?
        get() = when {
            email.isNotBlank() && !email.contains("@") -> "Invalid email address"
            else -> null
        }

    val passwordError: String?
        get() = when {
            password.isNotBlank() && password.length < 6 -> "At least 6 characters"
            else -> null
        }

    fun toLoading() = copy(isLoading = true, error = null)
    fun toError(message: String) = copy(isLoading = false, error = message)
    fun toSuccess() = copy(isLoading = false, error = null, isLoggedIn = true)
}