package com.gazelock

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.gazelock.GazeProcessor
import com.gazelock.ui.ui.theme.GazelockTheme
import com.gazelock.viewmodel.GazeViewModel
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private var sensitivity: Int = 1
    private var haptics: Boolean = true
    private lateinit var prefs: SharedPreferencesWrapper
    private lateinit var secret: SecretManager

    // New Gaze Processor dependency
    private var gazeProcessor: GazeProcessor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Initialize settings and state based on preferences
        sensitivity = prefs.getInt("sensitivity", 1)
        haptics = prefs.getBoolean("haptics", true)

        // 2. Initialize and observe ViewModel
        viewModel.init(this, sensitivity, haptics, secret)

        // Set up the LiveData/StateFlow observer for UI updates
        lifecycleScope.launch {
            viewModel.gazeState.collect { state ->
                // Update the local state based on ViewModel's current gaze state
            }
        }

        // 3. Initialize and start the GazeProcessor
        gazeProcessor = GazeProcessor(this, "face_landmarker.task") { state ->
            // Update ViewModel when gaze state changes
            viewModel.updateGazeState(state)
        }
        gazeProcessor?.initializeAndStart { success ->
            if (!success) {
                Toast.makeText(this, "Failed to start GazeProcessor.", Toast.LENGTH_SHORT).show()
            }
        }

        // Legacy setup calls that were needed before refactoring:
        locked = secret.isSet
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            GazelockTheme {
                // Using the project's theme name (assuming GazelockTheme from the package)
                // If the theme name is different, this must be adjusted.
                androidx.compose.material3.Surface(Modifier.fillMaxSize()) { App() }
            }
        }
    }

    @Composable
    private fun Entry() {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                if (locked) "GazeLock is locked" else "Set gaze lock",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(message)
            // Never show the direction here: it would give the sequence away.
            Text(
                if (status == "No face") "No face" else "●".repeat(moves.size) + "○".repeat(length - moves.size),
                style = MaterialTheme.typography.displaySmall
            )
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

    // This is the main lifecycle method, keeping the structure compatible
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sensitivity = prefs.getInt("sensitivity", 1)
        haptics = prefs.getBoolean("haptics", true)
        locked = secret.isSet
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            GazelockTheme {
                androidx.compose.material3.Surface(Modifier.fillMaxSize()) { App() }
            }
        }

        // Initialize the processor only after setting the content
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            askCamera.launch(Manifest.permission.CAMERA)
        }
    }

    // Renamed startCamera to use the GazeProcessor
    private fun startCamera() {
        // Old CameraX/FaceLandmarker setup is entirely replaced by GazeProcessor initialization
        // The old implementation:
        /*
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
        */

        // New logic is already in onCreate, this function is kept for structural compatibility
        // but should ideally be removed/marked obsolete if the new setup is always triggered via onCreate.
    }

    // Removed: private fun analyze(proxy: ImageProxy)
    // The analysis logic is now encapsulated within GazeProcessor and the associated callback.
}
