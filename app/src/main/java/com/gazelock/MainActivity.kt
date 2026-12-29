package com.gazelock

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.Bundle
import android.os.SystemClock
import android.view.HapticFeedbackConstants
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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

    private var screen by mutableStateOf("Home")
    private var selected by mutableStateOf(0)
    private var haptics by mutableStateOf(true)
    private var sensitivity by mutableStateOf(1)
    private val levels = listOf("Low" to 0.55f, "Medium" to 0.4f, "High" to 0.28f)
    private val prefs by lazy { getSharedPreferences("settings", MODE_PRIVATE) }

    // Gesture state (main thread only)
    private var held = ""
    private var heldSince = 0L
    private var fired = false

    private fun items() = when (screen) {
        "Home" -> listOf("Settings", "About")
        "Settings" -> listOf(
            "Sensitivity: ${levels[sensitivity].first}",
            "Haptics: ${if (haptics) "On" else "Off"}",
            "Back"
        )
        else -> listOf("Back")
    }

    private fun activate(index: Int) {
        selected = index
        val item = items()[index]
        when {
            item.startsWith("Sensitivity") -> sensitivity = (sensitivity + 1) % levels.size
            item.startsWith("Haptics") -> haptics = !haptics
            else -> {
                screen = if (item == "Back") "Home" else item
                selected = 0
            }
        }
        prefs.edit().putInt("sensitivity", sensitivity).putBoolean("haptics", haptics).apply()
    }

    private fun buzz() {
        if (haptics) window.decorView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }

    private fun onGaze(gaze: String) {
        status = gaze
        val now = SystemClock.uptimeMillis()
        if (gaze != held) {
            held = gaze
            heldSince = now
            fired = false
        }
        if (fired) return
        val time = now - heldSince
        val step = when (gaze) {
            "Looking Left" -> -1
            "Looking Right" -> 1
            else -> 0
        }
        if (step != 0 && time > 250) {
            fired = true
            selected = (selected + step).mod(items().size)
            buzz()
        } else if (gaze == "Eyes closed" && time > 700) {
            fired = true
            activate(selected)
            buzz()
        }
    }

    @Composable
    private fun App() {
        BackHandler(screen != "Home") { screen = "Home"; selected = 0 }
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("GazeLock · $screen", style = MaterialTheme.typography.headlineMedium)
            Text(status, style = MaterialTheme.typography.titleLarge)
            if (screen == "About") Text("Open-source gaze control. Camera frames are processed on this device.")
            items().forEachIndexed { i, label ->
                val modifier = Modifier.fillMaxWidth().height(72.dp)
                if (i == selected) Button({ activate(i) }, modifier) { Text(label) }
                else OutlinedButton({ activate(i) }, modifier) { Text(label) }
            }
            Text("Look left or right to move. Close your eyes for about a second to select.")
        }
    }

    private val askCamera =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) startCamera() else status = "Camera permission denied"
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sensitivity = prefs.getInt("sensitivity", 1)
        haptics = prefs.getBoolean("haptics", true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            MaterialTheme(if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                Surface(Modifier.fillMaxSize()) { App() }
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
                best.value > levels[sensitivity].second -> "Looking ${best.key}"
                else -> "Looking at center"
            }
        }
        runOnUiThread { onGaze(text) }
    }

    override fun onDestroy() {
        executor.execute { landmarker?.close() }
        executor.shutdown()
        super.onDestroy()
    }
}
