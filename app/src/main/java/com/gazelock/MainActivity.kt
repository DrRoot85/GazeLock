package com.gazelock

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {
    private var status by mutableStateOf("Starting…")
    private val executor = Executors.newSingleThreadExecutor()
    private var landmarker: FaceLandmarker? = null

    private val askCamera =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) startCamera() else status = "Camera permission denied"
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(status, style = MaterialTheme.typography.headlineLarge)
                    }
                }
            }
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        ) startCamera() else askCamera.launch(Manifest.permission.CAMERA)
    }

    private fun startCamera() {
        val options = FaceLandmarker.FaceLandmarkerOptions.builder()
            .setBaseOptions(BaseOptions.builder().setModelAssetPath("face_landmarker.task").build())
            .setRunningMode(RunningMode.VIDEO)
            .setOutputFaceBlendshapes(true)
            .build()
        landmarker = FaceLandmarker.createFromOptions(this, options)

        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            val analysis = ImageAnalysis.Builder()
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
            analysis.setAnalyzer(executor, ::analyze)
            val provider = future.get()
            provider.unbindAll()
            provider.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, analysis)
        }, ContextCompat.getMainExecutor(this))
    }

    private fun analyze(proxy: ImageProxy) {
        val rotation = Matrix().apply { postRotate(proxy.imageInfo.rotationDegrees.toFloat()) }
        val raw = proxy.toBitmap()
        proxy.close()
        val upright = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, rotation, true)
        val result = landmarker?.detectForVideo(
            BitmapImageBuilder(upright).build(), SystemClock.uptimeMillis()
        ) ?: return

        val shapes = result.faceBlendshapes().orElse(null)?.firstOrNull()
        val text = if (shapes == null) "No face" else {
            val s = shapes.associate { it.categoryName() to it.score() }
            fun avg(a: String, b: String) = ((s[a] ?: 0f) + (s[b] ?: 0f)) / 2
            val directions = mapOf(
                "Left" to avg("eyeLookOutLeft", "eyeLookInRight"),
                "Right" to avg("eyeLookInLeft", "eyeLookOutRight"),
                "Up" to avg("eyeLookUpLeft", "eyeLookUpRight"),
                "Down" to avg("eyeLookDownLeft", "eyeLookDownRight"),
            )
            val best = directions.maxByOrNull { it.value }!!
            when {
                avg("eyeBlinkLeft", "eyeBlinkRight") > 0.5f -> "Eyes closed"
                best.value > 0.4f -> "Looking ${best.key}"
                else -> "Looking at center"
            }
        }
        runOnUiThread { status = text }
    }

    override fun onDestroy() {
        executor.execute { landmarker?.close() }
        executor.shutdown()
        super.onDestroy()
    }
}
