package com.laylawinxp.tabs.presentation.vievmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class EmailData(
    val email: String = "",
    val subject: String = "",
    val message: String = ""
)

class EmailViewModel : ViewModel() {
    private val _email = MutableStateFlow("")
    private val _subject = MutableStateFlow("")
    private val _message = MutableStateFlow("")

    val email: StateFlow<String> = _email.asStateFlow()
    val subject: StateFlow<String> = _subject.asStateFlow()
    val message: StateFlow<String> = _message.asStateFlow()

    val emailData: StateFlow<EmailData> =
        combine(_email, _subject, _message) { email, subject, message ->
            EmailData(email, subject, message)
        }.stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(5000), EmailData())

    fun setEmail(email: String) {
        _email.value = email
    }

    fun setSubject(subject: String) {
        _subject.value = subject
    }

    fun setMessage(message: String) {
        _message.value = message
    }

    fun setData(email: String, subject: String, message: String) {
        _email.value = email
        _subject.value = subject
        _message.value = message
    }

    fun clear() {
        _email.value = ""
        _subject.value = ""
        _message.value = ""
    }

    fun setDefaultValues() {
        _email.value = "example@gmail.com"
        _subject.value = "Привет из TabsApp!"
        _message.value = "Это тестовое письмо, отправленное из моего Android приложения."
    }

    val isValid: StateFlow<Boolean> =
        combine(_email, _subject, _message) { email, subject, message ->
            email.isNotBlank() && subject.isNotBlank() && message.isNotBlank()
        }.stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(5000), false)
}