package tn.studio.kspdemoapp.presentation

import tn.studio.annotations.ComposeActions

@ComposeActions
interface LoginActions {
    fun onEmailChanged(email: String)
    fun onPasswordChanged(password: String)
    fun onLoginClicked()
    fun onForgotPasswordClicked()
    fun onDismissError()
    fun onTogglePasswordVisibility()
}