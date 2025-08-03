package com.wdt.hotdogzandroid.viewmodels

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class CameraViewModel : ViewModel() {
    private var capturedBitmap by mutableStateOf<Bitmap?>(null)

    fun getBitmap(): Bitmap? {
        return capturedBitmap
    }

    fun setBitmap(bitmap: Bitmap) {
        capturedBitmap = bitmap
    }
}
