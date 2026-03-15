package tn.studio.kspdemoapp.domain

import tn.studio.kspdemoapp.domain.User

sealed class AuthResult {
    data class Success(val user: User) : AuthResult()
    data class Error(val message: String) : AuthResult()
}