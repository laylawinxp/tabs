package com.laylawinxp.tabs.presentation.vievmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class EmailState(
    val email: String = "",
    val subject: String = "",
    val message: String = "",
    val isValid: Boolean = false
)

class EmailViewModel : ViewModel() {
    private val _state = MutableStateFlow(EmailState())
    val state: StateFlow<EmailState> = _state.asStateFlow()

    init {
        updateValidity()
    }

    fun setEmail(email: String) {
        _state.value = _state.value.copy(email = email)
        updateValidity()
    }

    fun setSubject(subject: String) {
        _state.value = _state.value.copy(subject = subject)
        updateValidity()
    }

    fun setMessage(message: String) {
        _state.value = _state.value.copy(message = message)
        updateValidity()
    }

    fun setData(email: String, subject: String, message: String) {
        _state.value = EmailState(
            email = email,
            subject = subject,
            message = message
        )
        updateValidity()
    }

    fun clear() {
        _state.value = EmailState()
    }

    fun setDefaultValues() {
        _state.value = EmailState(
            email = "test@test.com",
            subject = "Приветствую из приложения Tabs!",
            message = "Это тестовое письмо, отправленное из моего приложения."
        )
        updateValidity()
    }

    private fun updateValidity() {
        val current = _state.value
        _state.value = current.copy(
            isValid = current.email.isNotBlank() &&
                    current.subject.isNotBlank() &&
                    current.message.isNotBlank()
        )
    }
}