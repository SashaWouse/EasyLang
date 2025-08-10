package com.alexaded.easylang.ui.scan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Size
import android.view.ViewGroup
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import android.graphics.ImageFormat
import com.alexaded.easylang.ui.components.ResultCard
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors

@Composable
fun ScanScreen(
    viewModel: ScanViewModel,
    targetLang: String = "fr",               // TODO: read from UserPrefs
    onSaved: () -> Unit = {}
) {
    val state by viewModel.state
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    val executor = remember { Executors.newSingleThreadExecutor() }

    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    Box(Modifier.fillMaxSize()) {
        // Camera Preview
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()

                    val preview = Preview.Builder()
                        .build()
                        .also { it.setSurfaceProvider(previewView.surfaceProvider) }

                    val capture = ImageCapture.Builder()
                        .setTargetResolution(Size(1080, 1080))
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()

                    imageCapture = capture

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycle,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            capture
                        )
                    } catch (_: Exception) { }
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            }
        )

        // Scan button
        FloatingActionButton(
            onClick = {
                val cap = imageCapture ?: return@FloatingActionButton
                cap.takePicture(
                    executor,
                    object : ImageCapture.OnImageCapturedCallback() {
                        override fun onCaptureSuccess(image: ImageProxy) {
                            val bytes = imageProxyToJpeg(image)
                            image.close()
                            viewModel.analyze(bytes, targetLang)
                        }
                        override fun onError(exception: ImageCaptureException) {
                            // you could show a snackbar
                        }
                    }
                )
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(24.dp)
        ) { Text("Scan") }

        if (state.loading) {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        }

        state.result?.let { r ->
            ResultCard(
                result = r,
                onSave = {
                    // TODO: call SaveVocabUseCase here after you wire repository
                    onSaved()
                    viewModel.clearResult()
                },
                onDismiss = { viewModel.clearResult() }
            )
        }
    }
}

/** Convert ImageProxy -> JPEG ByteArray (works well with your GeminiService) */
private fun imageProxyToJpeg(image: ImageProxy): ByteArray {
    val buffer = image.planes.first().buffer
    val bytes = ByteArray(buffer.remaining()).also { buffer.get(it) }
    // Some devices produce YUV; a safe path is to render to Bitmap via YuvToRgb
    return if (image.format == ImageFormat.JPEG) {
        bytes
    } else {
        // Fallback: use ImageCapture with OUTPUT_FILE_OPTIONS to ensure JPEG, or convert YUV→Bitmap
        // Here we do a quick Bitmap decode-encode in case it's already JPEG-like
        val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.JPEG, 90, out)
        out.toByteArray()
    }
}
