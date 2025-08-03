package com.wdt.hotdogzandroid.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.wdt.hotdogzandroid.viewmodels.CameraViewModel
import com.wdt.hotdogzandroid.ui.blueColor
import com.wdt.hotdogzandroid.ui.noteworthyFont
import com.wdt.hotdogzandroid.viewmodels.TFLiteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsPage(navHostController: NavHostController,
                cameraViewModel: CameraViewModel,
                tfLiteViewModel: TFLiteViewModel) {

    val bitmap = cameraViewModel.getBitmap()
    val isLoading = tfLiteViewModel.runningInference
    val imageResult = tfLiteViewModel.inferenceResult

    LaunchedEffect(Unit) {
        tfLiteViewModel.runInference(bitmap)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = blueColor,
                    navigationIconContentColor = Color.White
                ),
                title = {
                    Text(text ="HotDogz",
                        color = Color.White,
                        fontFamily = noteworthyFont,
                        fontSize = 24.sp)
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navHostController.popBackStack() }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        
        content = { paddingValues ->
            Column(
                modifier = Modifier.padding(paddingValues).fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            modifier = Modifier.fillMaxWidth(),
                            contentDescription = "Captured Image",
                            contentScale = ContentScale.FillWidth,
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black)
                                .aspectRatio(4f/3f)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(blueColor)
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White
                        )
                    } else {
                        Text(
                            text = imageResult,
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    )
}