package com.laylawinxp.tabs.presentation.vievmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CameraViewModel() : ViewModel() {
    private val _capturedImageUri = MutableStateFlow<Uri?>(null)
    val capturedImageUri: StateFlow<Uri?> = _capturedImageUri.asStateFlow()

    fun setImageUri(uri: Uri?) {
        _capturedImageUri.value = uri
    }

    fun clearImage() {
        _capturedImageUri.value = null
    }
}