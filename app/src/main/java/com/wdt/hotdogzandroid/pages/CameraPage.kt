package com.wdt.hotdogzandroid.pages

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCapture.OnImageCapturedCallback
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

import com.wdt.hotdogzandroid.components.CameraButton
import com.wdt.hotdogzandroid.components.CameraPreview
import com.wdt.hotdogzandroid.ui.blueColor
import com.wdt.hotdogzandroid.ui.noteworthyFont

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraPage(onImageCaptured: (Bitmap) -> Unit) {
    val context = LocalContext.current
    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    Scaffold (
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = blueColor
                ),
                title = {
                    Text(text ="HotDogz",
                        color = Color.White,
                        fontFamily = noteworthyFont,
                        fontSize = 36.sp)
                }
            )
        },

        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(color = Color.Black)
                        .fillMaxWidth()
                ){
                    CameraPreview(
                        onImageCaptureReady = { capture ->
                            imageCapture = capture
                        }
                    )
                }
                Box(
                    modifier = Modifier
                        .background(color =  blueColor)
                        .padding(vertical = 16.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CameraButton {
                        onButtonClick(
                            imageCapture,
                            context,
                            onImageCaptured)
                    }
                }
            }
        },
    )
}

fun onButtonClick(imageCapture: ImageCapture?, context: Context, onImageCaptured: (Bitmap) -> Unit) {
    val imageCaptureRef = imageCapture ?: return
    val executor = ContextCompat.getMainExecutor(context)
    imageCaptureRef.takePicture(executor, object : OnImageCapturedCallback() {
        override fun onCaptureSuccess(image: ImageProxy) {
            val bitmap = imageProxyToBitmap(image)
            onImageCaptured(bitmap)
            image.close()
        }

        override fun onError(exception: ImageCaptureException) {
            exception.printStackTrace()
        }
    })
}

fun imageProxyToBitmap(imageProxy: ImageProxy): Bitmap {
    val planeProxy = imageProxy.planes[0]
    val buffer = planeProxy.buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)

    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    val rotationDegrees = imageProxy.imageInfo.rotationDegrees

    // Handle rotation
    if (rotationDegrees == 0) return bitmap

    val matrix = Matrix()
    matrix.postRotate(rotationDegrees.toFloat())
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)

}