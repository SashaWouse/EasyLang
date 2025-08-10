package com.alexaded.easylang.ui.scan

import android.util.Log
import android.view.ViewGroup
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.alexaded.easylang.ui.components.ResultCard
import java.io.File

@Composable
fun ScanScreen(
    viewModel: ScanViewModel,
    targetLang: String = "fr",
    onSaved: () -> Unit = {}
) {
    val ctx = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    val state by viewModel.state

    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    Box(Modifier.fillMaxSize()) {

        // Camera preview + bind
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                val previewView = PreviewView(context).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }

                val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()

                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    val capture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .setJpegQuality(90)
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
                    } catch (e: Exception) {
                        Log.e("ScanScreen", "bindToLifecycle failed", e)
                        Toast.makeText(context, "Camera error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }, ContextCompat.getMainExecutor(context))

                previewView
            }
        )

        // Scan button
        FloatingActionButton(
            onClick = {
                val cap = imageCapture ?: run {
                    Toast.makeText(ctx, "Camera not ready", Toast.LENGTH_SHORT).show()
                    return@FloatingActionButton
                }

                val temp = File.createTempFile("scan_", ".jpg", ctx.cacheDir)
                val out = ImageCapture.OutputFileOptions.Builder(temp).build()

                cap.takePicture(
                    out,
                    ContextCompat.getMainExecutor(ctx),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onError(exc: ImageCaptureException) {
                            Log.e("ScanScreen", "capture error", exc)
                            Toast.makeText(ctx, "Capture failed: ${exc.message}", Toast.LENGTH_SHORT).show()
                            temp.delete()
                        }

                        override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                            try {
                                val size = temp.length()
                                Log.d("ScanScreen", "saved: ${result.savedUri} size=$size")
                                if (size <= 0) {
                                    Toast.makeText(ctx, "Empty capture", Toast.LENGTH_SHORT).show()
                                    return
                                }
                                val bytes = temp.readBytes()
                                Toast.makeText(ctx, "Captured ${bytes.size / 1024} KB", Toast.LENGTH_SHORT).show()
                                viewModel.analyze(bytes, targetLang)
                            } catch (e: Exception) {
                                Log.e("ScanScreen", "read bytes failed", e)
                                Toast.makeText(ctx, "Read failed: ${e.message}", Toast.LENGTH_SHORT).show()
                            } finally {
                                temp.delete()
                            }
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

        state.error?.let { msg ->
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) { Text(msg) }
        }

        state.result?.let { r ->
            ResultCard(
                result = r,
                onSave = {
                    // TODO: Save to DB (use your SaveVocabUseCase)
                    onSaved()
                    viewModel.clearResult()
                },
                onDismiss = { viewModel.clearResult() }
            )
        }
    }
}
