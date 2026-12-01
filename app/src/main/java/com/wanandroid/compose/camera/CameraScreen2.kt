package com.wanandroid.compose.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Log
import android.view.Surface
import android.widget.Toast
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Created by wenjie on 2026/01/28.
 */
@Composable
fun CameraScreen2(
    modifier: Modifier = Modifier,
    onTakePhoto: (ByteArray) -> Unit
) {
    val context = LocalContext.current
    // 设置拍照
    val imageCapture = remember {
        ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .setResolutionSelector(
                ResolutionSelector.Builder()
                    .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
                    .build()
            )
            // Set initial target rotation, we will have to call this again if rotation changes
            // during the lifecycle of this use case
            .setTargetRotation(Surface.ROTATION_0).setFlashMode(ImageCapture.FLASH_MODE_OFF).build()
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            CameraPreview2(
                imageCapture = imageCapture,
                modifier = Modifier.fillMaxSize()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(
                    modifier = Modifier
                        .padding(16.dp)
                        .padding(innerPadding),
                    onClick = {

                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Cameraswitch,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        contentDescription = null
                    )
                }
                IconButton(
                    modifier = Modifier
                        .padding(16.dp)
                        .padding(innerPadding),
                    onClick = {
                        imageCapture.takePicture(
                            ContextCompat.getMainExecutor(context.applicationContext),
                            object : ImageCapture.OnImageCapturedCallback() {

                                override fun onCaptureStarted() {
                                    super.onCaptureStarted()
                                    Log.d("CameraScreen", "onCaptureStarted: ")
                                }

                                override fun onCaptureSuccess(image: ImageProxy) {
                                    super.onCaptureSuccess(image)
                                    Log.d("CameraScreen", "onCaptureSuccess: $image")
                                    val rotationDegrees = image.imageInfo.rotationDegrees
                                    val bitmap = image.use { it.toBitmap() }
                                    val rotatedBitmap = rotatedBitmap(bitmap, rotationDegrees)
                                    onTakePhoto(rotatedBitmap.toByteArray())
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    super.onError(exception)
                                    Log.e("CameraScreen", "takePhoto: ", exception)
                                }
                            }
                        )
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        contentDescription = null
                    )
                }
            }
        }
    }

}


@Composable
private fun CameraPreview2(
    imageCapture: ImageCapture,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    AndroidView(
        factory = { context ->
            PreviewView(context).apply {
                post {
                    val displayMetrics = context.resources.displayMetrics
                    val screenHeight = displayMetrics.heightPixels.toFloat()
                    val screenWidth = displayMetrics.widthPixels.toFloat()
                    val screenRatio = screenHeight / screenWidth
                    // 宽高差别不大，近似折叠屏
                    if (screenRatio < 1.3f) {
                        val height = screenHeight.toInt()
                        layoutParams.height = height
                        layoutParams.width = (height * 0.75f).toInt()
                    }
                }
                previewView = this
            }
        },
        modifier = modifier
    )
    LaunchedEffect(previewView, imageCapture, lifecycleOwner) {
        val view = previewView ?: return@LaunchedEffect
        initCamera(view.context, imageCapture, view, lifecycleOwner)
    }
}


private suspend fun initCamera(
    context: Context,
    imageCapture: ImageCapture,
    previewView: PreviewView,
    lifecycleOwner: LifecycleOwner
) {
    val cameraProvider = ProcessCameraProvider.awaitInstance(context.applicationContext)

    val cameraSelector = when {
        cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
        cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
        else -> {
            Toast.makeText(context, "当前设备不支持相机", Toast.LENGTH_SHORT).show()
            return
        }
    }
    bindCameraUseCases(
        previewView,
        cameraSelector,
        cameraProvider,
        imageCapture,
        lifecycleOwner
    )
}


private fun bindCameraUseCases(
    previewView: PreviewView,
    cameraSelector: CameraSelector,
    cameraProvider: ProcessCameraProvider,
    imageCapture: ImageCapture,
    lifecycleOwner: LifecycleOwner
) {

    val rotation = previewView.display?.rotation ?: Surface.ROTATION_0

    // 设置预览
    val preview = Preview.Builder()
        .setResolutionSelector(
            ResolutionSelector.Builder()
                .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
                .build()
        )
        // Set initial target rotation
        .setTargetRotation(rotation).build()

    // ImageAnalysis
    val imageAnalyzer = ImageAnalysis.Builder()
        .setResolutionSelector(
            ResolutionSelector.Builder()
                .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
                .build()
        )
        // Set initial target rotation, we will have to call this again if rotation changes
        // during the lifecycle of this use case
        .setTargetRotation(rotation).build()
    //先解除绑定
    cameraProvider.unbindAll()

//    if (camera != null) {
//        // 不为null说明之前有添加过 本次就先删除
//        camera!!.cameraInfo.cameraState.removeObservers(viewLifecycleOwner)
//    }

    try {
        cameraProvider.bindToLifecycle(
            lifecycleOwner, cameraSelector, preview, imageCapture, imageAnalyzer
        )
        // Attach the viewfinder's surface provider to preview use case
        preview.surfaceProvider = previewView.surfaceProvider
    } catch (_: Exception) {

    }
}

/**
 * 旋转 Bitmap
 * @param bitmap 原始 Bitmap
 * @param rotationDegrees 旋转角度
 * @return 旋转后的 Bitmap
 */
private fun rotatedBitmap(bitmap: Bitmap, rotationDegrees: Int): Bitmap {
    val matrix = Matrix()
    matrix.postRotate(rotationDegrees.toFloat())
    return Bitmap.createBitmap(
        bitmap,
        0,
        0,
        bitmap.width,
        bitmap.height,
        matrix,
        true
    )
}
