package com.wdt.hotdogzandroid.viewmodels

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wdt.hotdogzandroid.ml.HotdogModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.DataType
import org.tensorflow.lite.support.common.ops.NormalizeOp
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.ops.ResizeOp
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer


class TFLiteViewModel(application: Application) : AndroidViewModel(application) {

    private var model: HotdogModel? = HotdogModel.newInstance(application)
    var runningInference by mutableStateOf(true)
        private set
    var inferenceResult by mutableStateOf("")
        private set

    fun runInference(bitmap: Bitmap?) {
        if (model == null || bitmap == null) return

        viewModelScope.launch(Dispatchers.Default) {
            try {
                val tensorImage = TensorImage(DataType.FLOAT32)
                tensorImage.load(bitmap)

                // Normalise image
                val imageProcessor = ImageProcessor.Builder()
                    .add(ResizeOp(224, 224, ResizeOp.ResizeMethod.BILINEAR))
                    .add(NormalizeOp(0f, 255f)) // scale to [0,1]
                    .build()
                val processedImage = imageProcessor.process(tensorImage)

                // Convert to tensor buffer
                val inputBuffer = TensorBuffer.createFixedSize(intArrayOf(1, 224, 224, 3), DataType.FLOAT32)
                inputBuffer.loadBuffer(processedImage.buffer)

                val outputs = model!!.process(inputBuffer)
                val probabilities = outputs.outputFeature0AsTensorBuffer.floatArray

                val result = if (probabilities[0] > probabilities[1]) "Hotdog" else "Not Hotdog"

                // Update on main thread
                withContext(Dispatchers.Main) {
                    inferenceResult = result
                }
            } catch (e: Exception) {
                Log.e("TFLiteViewModel", "Error during inference: ${e.message}")
                withContext(Dispatchers.Main) {
                    inferenceResult = "Error processing image"
                }
            } finally {
                withContext(Dispatchers.Main) {
                    runningInference = false
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        model?.close() // Release model
    }
}
