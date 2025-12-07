package com.laylawinxp.tabs.presentation.vievmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CameraViewModel : ViewModel() {
    private val _capturedImage = MutableStateFlow<Bitmap?>(null)
    val capturedImage: StateFlow<Bitmap?> = _capturedImage.asStateFlow()

    fun setImage(bitmap: Bitmap?) {
        _capturedImage.value = bitmap
    }

    fun clearImage() {
        _capturedImage.value = null
    }
}