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
import com.alexaded.easylang.core.util.GeminiRateLimiter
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

    // --- rate-limit dialog state ---
    var showLimit by remember { mutableStateOf(false) }
    LaunchedEffect(state.error) {
        showLimit = state.error?.contains("Request limit reached", ignoreCase = true) == true
    }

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

        // --- rate-limit dialog (instead of Snackbar) ---
        if (showLimit) {
            val (minCount, minResetIn) = remember { GeminiRateLimiter.minuteUsage(ctx) }
            val (monCount, monResetIn) = remember { GeminiRateLimiter.monthUsage(ctx) }
            val minRemaining = remember { GeminiRateLimiter.minuteRemaining(ctx) }
            val monRemaining = remember { GeminiRateLimiter.monthRemaining(ctx) }

            AlertDialog(
                onDismissRequest = { showLimit = false; viewModel.clearResult() },
                title = { Text("You’ve hit the limit") },
                text = {
                    Column {
                        Text("Please wait a bit before scanning again.")
                        Spacer(Modifier.height(12.dp))
                        Text("Per-minute: $minCount used, $minRemaining left.")
                        Text("Resets in: ${formatDuration(minResetIn)}")
                        Spacer(Modifier.height(8.dp))
                        Text("Per-month: $monCount used, $monRemaining left.")
                        if (monResetIn > 0) Text("Monthly resets in: ${formatDuration(monResetIn)}")
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showLimit = false; viewModel.clearResult() }) {
                        Text("OK")
                    }
                }
            )
        } else {
            // Generic error Snackbar for non-rate-limit errors
            state.error?.let { msg ->
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                ) { Text(msg) }
            }
        }

        state.result?.let { r ->
            ResultCard(
                result = r,
                onSave = {
                    onSaved()
                    viewModel.clearResult()
                },
                onDismiss = { viewModel.clearResult() }
            )
        }
    }
}

@Composable
private fun formatDuration(ms: Long): String {
    if (ms <= 0) return "now"
    val sec = (ms / 1000) % 60
    val min = (ms / (60 * 1000)) % 60
    val hr = (ms / (60 * 60 * 1000)) % 24
    val day = (ms / (24 * 60 * 60 * 1000))
    return buildString {
        if (day > 0) append("${day}d ")
        if (hr > 0) append("${hr}h ")
        if (min > 0) append("${min}m ")
        if (sec > 0 && day == 0L) append("${sec}s")
    }.trim().ifEmpty { "soon" }
}
