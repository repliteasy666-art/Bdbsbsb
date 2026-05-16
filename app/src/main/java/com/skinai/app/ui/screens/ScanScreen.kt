package com.skinai.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.skinai.app.ai.LightingDetector
import com.skinai.app.ui.components.ScanGuideOverlay
import com.skinai.app.viewmodel.ScanViewModel
import java.util.concurrent.Executors

/**
 * Camera scan screen.
 *
 * Lifecycle:
 *  - Requests CAMERA permission lazily.
 *  - Wires CameraX Preview + ImageAnalysis (running [LightingDetector] each frame).
 *  - On capture, takes a frame, downscales and forwards to [ScanViewModel.analyze].
 */
@Composable
fun ScanScreen(
    vm: ScanViewModel,
    onAnalyzed: (Long) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    val lighting by vm.lighting.collectAsState()
    val state by vm.state.collectAsState()
    val ready = lighting?.quality == LightingDetector.Quality.GOOD

    LaunchedEffect(state) {
        val s = state
        if (s is ScanViewModel.State.Done) {
            onAnalyzed(s.profileId)
            vm.reset()
        }
    }

    Box(Modifier.fillMaxSize()) {
        if (hasPermission) {
            CameraPreview(
                vm = vm,
                onCapture = { bitmap -> vm.analyze(bitmap, null) },
                modifier = Modifier.fillMaxSize()
            )
            ScanGuideOverlay(ready = ready, modifier = Modifier.fillMaxSize())
        } else {
            Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                Text(
                    "Camera permission is required for face scanning.",
                    color = Color.White,
                    modifier = Modifier.padding(24.dp)
                )
            }
        }

        // Lighting + status bar (top)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(12.dp)
        ) {
            Text(
                text = lighting?.message ?: "Initializing camera…",
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Align your face inside the oval, look straight at the camera.",
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodySmall
            )
        }

        // Capture controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            if (state is ScanViewModel.State.Analyzing) {
                Text(
                    "Analyzing skin…",
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                )
            }
            Button(
                onClick = {
                    val bmp = lastFrame
                    vm.analyze(bmp, null)
                },
                enabled = state !is ScanViewModel.State.Analyzing && hasPermission,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Capture & Analyze") }
            Spacer(Modifier.height(8.dp))
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back") }
        }
    }
}

// Last analyzed preview frame, used as the "captured" image when the user taps capture.
// Kept at module scope so the analyzer callback and the button can share it.
@Volatile private var lastFrame: Bitmap? = null

@Composable
private fun CameraPreview(
    vm: ScanViewModel,
    onCapture: (Bitmap?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose { executor.shutdown() }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val view = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(view.surfaceProvider)
                    }
                    val analysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                    analysis.setAnalyzer(executor) { proxy ->
                        val bmp = proxy.toBitmapSafe()
                        if (bmp != null) {
                            lastFrame = bmp
                            vm.onPreviewFrame(bmp)
                        }
                        proxy.close()
                    }
                    val capture = ImageCapture.Builder().build()
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_FRONT_CAMERA,
                        preview, analysis, capture
                    )
                } catch (t: Throwable) {
                    Log.e("ScanScreen", "Camera bind failed", t)
                }
            }, ContextCompat.getMainExecutor(ctx))
            view
        }
    )
}

/**
 * Convert an [ImageProxy] to an ARGB [Bitmap] safely. Returns null on unsupported
 * formats. Uses CameraX's built-in YUV→Bitmap conversion when available.
 */
private fun ImageProxy.toBitmapSafe(): Bitmap? = try {
    val bmp = this.toBitmap()
    // Downscale to keep analysis fast and memory-safe.
    val target = 240
    val scale = target.toFloat() / maxOf(bmp.width, bmp.height).toFloat()
    if (scale < 1f) Bitmap.createScaledBitmap(
        bmp,
        (bmp.width * scale).toInt().coerceAtLeast(1),
        (bmp.height * scale).toInt().coerceAtLeast(1),
        true
    ) else bmp
} catch (t: Throwable) {
    null
}
