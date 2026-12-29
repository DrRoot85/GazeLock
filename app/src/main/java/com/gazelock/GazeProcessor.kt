package com.gazelock

import android.content.Context
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarkerOptions
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.function.Consumer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Manages the camera lifecycle, running the MediaPipe FaceLandmarker analysis in the background.
 * This separates the complex camera and ML logic from the Activity/ViewModel.
 *
 * @param context The application context.
 * @param landmarkerModelPath The asset path for the face landmarker model.
 * @param onGazeStateUpdate Callback to deliver the calculated GazeState.
 */
class GazeProcessor(
    private val context: Context,
    private val landmarkerModelPath: String,
    private val onGazeStateUpdate: (GazeState) -> Unit
) {
    private var landmarker: FaceLandmarker? = null
    private var cameraExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private var cameraProvider: ProcessCameraProvider? = null
    private val isInitialized = AtomicBoolean(false)

    /**
     * Initializes the landmarker and starts the camera analysis pipeline.
     * Requires camera permissions to be granted before calling.
     */
    fun initializeAndStart(callback: (Boolean) -> Unit) {
        if (isInitialized.get()) return

        try {
            val options = FaceLandmarkerOptions.builder()
                .setBaseOptions(BaseOptions.builder().setModelAssetPath(landmarkerModelPath).build())
                .setRunningMode(RunningMode.VIDEO)
                .setOutputFaceBlendshapes(true)
                .build()
            landmarker = FaceLandmarker.createFromOptions(context, options)

            val future = ProcessCameraProvider.getInstance(context)
            future.addListener({
                val analysis = ImageAnalysis.Builder()
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                analysis.setAnalyzer(cameraExecutor, ::analyze)

                cameraProvider = future.get()
                cameraProvider?.unbindAll()
                cameraProvider?.bindToLifecycle(
                    context as androidx.lifecycle.LifecycleOwner,
                    androidx.camera.core.CameraSelector.DEFAULT_FRONT_CAMERA,
                    analysis
                )
                Log.d("GazeProcessor", "Camera pipeline successfully bound.")
                callback(true)
            }, ContextCompat.getMainExecutor(context))

            isInitialized.set(true)
        } catch (e: Exception) {
            Log.e("GazeProcessor", "Error initializing camera or landmarker: ${e.message}", e)
            callback(false)
        }
    }

    /**
     * Processes the incoming ImageProxy frame from the camera.
     * Must be called by the ImageAnalysis analyzer thread.
     */
    private fun analyze(proxy: ImageProxy) {
        val rotation = Matrix().apply { postRotate(proxy.imageInfo.rotationDegrees.toFloat()) }
        val raw = proxy.toBitmap()
        proxy.close() // Critical: Release the ImageProxy

        // Rotate the bitmap to upright orientation
        val upright = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, rotation, true)

        val result = landmarker?.detectForVideo(
            BitmapImageBuilder(upright).build(), SystemClock.uptimeMillis()
        ) ?: return

        // Calculate and report gaze state
        val shapes = result.faceBlendshapes().orElse(null)?.firstOrNull()
        val state = if (shapes == null) GazeState(0f, 0f, 0f, 0f, 0f) else {
            val leftVis = avg("eyeLookOutLeft", "eyeLookInLeft")
            val rightVis = avg("eyeLookOutRight", "eyeLookInRight")
            val upVis = avg("eyeLookUpLeft", "eyeLookUpRight")
            val downVis = avg("eyeLookDownLeft", "eyeLookDownRight")
            val centerVis = avg("eyeLookOutLeft", "eyeLookOutRight")
            GazeState(leftVis, rightVis, upVis, downVis, centerVis)
        }

        // Update the UI state on the main thread
        context.mainExecutor.execute {
            onGazeStateUpdate(state)
        }
    }

    /**
     * Cleans up all resources: unbinds the camera, closes the landmarker, and shuts down the executor.
     */
    fun close() {
        if (!isInitialized.getAndSet(false)) return
        cameraProvider?.unbindAll()
        cameraExecutor.shutdown()
        landmarker?.close()
        Log.d("GazeProcessor", "Resources successfully cleaned up.")
    }
}
