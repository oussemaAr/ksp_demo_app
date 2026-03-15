package tn.studio.kspdemoapp.domain

import kotlinx.coroutines.delay

class AuthRepository {
    suspend fun login(email: String, password: String): AuthResult {
        delay(1500)

        return when {
            email.isBlank() || password.isBlank() ->
                AuthResult.Error("Email and password are required")

            !email.contains("@") ->
                AuthResult.Error("Invalid email address")

            password.length < 6 ->
                AuthResult.Error("Password must be at least 6 characters")

            email == "test@example.com" && password == "123456" ->
                AuthResult.Success(
                    User(
                        id = "usr_001",
                        name = "John Doe",
                        email = email,
                        avatarUrl = null
                    )
                )

            else -> AuthResult.Error("Invalid credentials")
        }
    }
}