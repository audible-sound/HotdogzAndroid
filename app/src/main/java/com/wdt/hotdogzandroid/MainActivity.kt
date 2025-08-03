package com.wdt.hotdogzandroid

import android.Manifest
import android.app.Activity
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.wdt.hotdogzandroid.pages.CameraPage
import com.wdt.hotdogzandroid.pages.ResultsPage
import com.wdt.hotdogzandroid.viewmodels.CameraViewModel
import com.wdt.hotdogzandroid.viewmodels.TFLiteViewModel

class MainActivity: ComponentActivity() {
    private val cameraViewModel = CameraViewModel()
    private val tfLiteViewModel: TFLiteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!checkPermissions()) {
            ActivityCompat.requestPermissions(this, PERMISSIONS, 0)
        }
        setContent {
            Surface {
                LockPortrait()
                AppNavigation()
            }
        }
    }

    @Composable
    private fun AppNavigation() {
        val navController = rememberNavController()
        NavHost(
            navController = navController,
            startDestination = "camera"
        ) {
            composable("camera") {
                CameraPage(onImageCaptured = { bitmap: Bitmap ->
                    cameraViewModel.setBitmap(bitmap)
                    navController.navigate("results")
                })
            }
            composable("results") {
                ResultsPage(navController, cameraViewModel, tfLiteViewModel)
            }
        }
    }

    @Composable
    private fun LockPortrait() {
        val context = LocalContext.current
        val config = LocalConfiguration.current

        val isTabletOrDesktop = config.smallestScreenWidthDp >= 600

        // Lock portrait if width is less than 600dp
        SideEffect {
            val activity = context as? Activity
            activity?.requestedOrientation = if (!isTabletOrDesktop) {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            } else {
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    private fun checkPermissions() : Boolean {
        return PERMISSIONS.all {
            ContextCompat.checkSelfPermission(
                applicationContext,
                it
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    companion object {
        private val PERMISSIONS = arrayOf(
            Manifest.permission.CAMERA
        )
    }
}