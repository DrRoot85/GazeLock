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
import android.os.Build
import androidx.biometric.BiometricManager.Authenticators
import androidx.biometric.BiometricPrompt
import androidx.fragment.app.FragmentActivity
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

class MainActivity : FragmentActivity() {
    private val secret by lazy { GazeSecret(this) }
    private var locked by mutableStateOf(false)
    private var moves by mutableStateOf(listOf<String>())
    private var first: List<String>? = null
    private var message by mutableStateOf("")
    private var armed = false
    private val length = 6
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
            if (secret.isSet) "Remove gaze lock" else "Set gaze lock",
            "Back"
        )
        else -> listOf("Back")
    }

    private fun activate(index: Int) {
        selected = index
        val item = items()[index]
        when {
            item == "Set gaze lock" -> {
                restart("Make $length moves")
                screen = "Setup"
            }
            item == "Remove gaze lock" -> secret.clear()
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
        if (locked || screen == "Setup") {
            enter(gaze, now - heldSince)
            return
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

    private fun restart(text: String) {
        moves = emptyList()
        first = null
        message = text
        armed = false
    }

    // Each move must start from the center, so one glance counts once.
    private fun enter(gaze: String, time: Long) {
        if (gaze == "Looking at center") armed = true
        val move = when {
            gaze == "Eyes closed" && time > 700 -> "Blink"
            gaze.startsWith("Looking ") && gaze != "Looking at center" && time > 250 ->
                gaze.removePrefix("Looking ")
            else -> return
        }
        if (!armed || (locked && secret.waitSeconds > 0)) return
        armed = false
        buzz()
        moves = moves + move
        if (moves.size < length) return

        val entered = moves
        moves = emptyList()
        val previous = first
        when {
            locked -> { if (secret.verify(entered)) unlock() else { message = "Wrong sequence" } }
            previous == null -> {
                first = entered
                message = "Repeat it to confirm"
            }
            previous == entered -> {
                secret.save(entered)
                screen = "Settings"
                selected = 0
            }
            else -> restart("Didn't match. Start again")
        }
    }

    private fun unlock() {
        locked = false
        message = ""
    }

    private fun usePhoneLock() {
        val strength = if (Build.VERSION.SDK_INT >= 30) Authenticators.BIOMETRIC_STRONG
        else Authenticators.BIOMETRIC_WEAK
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                secret.reset()
                unlock()
            }
            override fun onAuthenticationError(code: Int, text: CharSequence) {
                message = text.toString()
            }
        }
        BiometricPrompt(this, ContextCompat.getMainExecutor(this), callback).authenticate(
            BiometricPrompt.PromptInfo.Builder()
                .setTitle("Unlock GazeLock")
                .setAllowedAuthenticators(strength or Authenticators.DEVICE_CREDENTIAL)
                .build()
        )
    }

    @Composable
    private fun Entry() {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(if (locked) "GazeLock is locked" else "Set gaze lock",
                style = MaterialTheme.typography.headlineMedium)
            Text(message)
            // Never show the direction here: it would give the sequence away.
            Text(if (status == "No face") "No face" else "●".repeat(moves.size) + "○".repeat(length - moves.size),
                style = MaterialTheme.typography.displaySmall)
            if (locked && secret.waitSeconds > 0) Text("Too many tries. Wait ${secret.waitSeconds} s")
            Text("Look left, right, up or down, or hold a blink. Return to center between moves.")
            if (locked) Button({ usePhoneLock() }, Modifier.fillMaxWidth()) { Text("Use phone lock") }
            else OutlinedButton({ screen = "Settings"; selected = 0 }, Modifier.fillMaxWidth()) { Text("Cancel") }
        }
    }

    override fun onStop() {
        super.onStop()
        if (secret.isSet) {
            restart("")
            locked = true
        }
    }

    @Composable
    private fun App() {
        if (locked || screen == "Setup") {
            Entry()
            return
        }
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
        locked = secret.isSet
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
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
