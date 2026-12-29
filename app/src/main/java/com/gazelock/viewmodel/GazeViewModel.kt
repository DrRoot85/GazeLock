package com.gazelock.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gazelock.data.GazeState
import com.gazelock.data.GazeSecret
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarkerOptions
import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import kotlin.math.max

class GazeViewModel(private val context: Context) : ViewModel() {

    // --- State Management ---
    private val _screen = MutableStateFlow("Home")
    val screen: StateFlow<String> = _screen.asStateFlow()

    private val _selected = MutableStateFlow(0)
    val selected: StateFlow<Int> = _selected.asStateFlow()

    private val _status = MutableStateFlow("Starting…")
    val status: StateFlow<String> = _status.asStateFlow()

    private val _moves = MutableStateFlow<List<String>>(emptyList())
    val moves: StateFlow<List<String>> = _moves.asStateFlow()

    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message.asStateFlow()

    private val _locked = MutableStateFlow(false)
    val locked: StateFlow<Boolean> = _locked.asStateFlow()

    private val _haptics = MutableStateFlow(true)
    val haptics: StateFlow<Boolean> = _haptics.asStateFlow()

    private val _sensitivity = MutableStateFlow(1)
    val sensitivity: StateFlow<Int> = _sensitivity.asStateFlow()

    // --- Dependencies ---
    private val secret = GazeSecret(context)

    // Use a scheduled executor service for timed/periodic actions like last move time tracking
    private val executor: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor()
    private var landmarker: FaceLandmarker? = null

    // State tracking for gesture detection
    private var lastMoveTime = 0L
    private var isSequenceInProgress = false
    private var lastGazeDirection: String? = null

    // Constants for logic
    companion object {
        const val MIN_LEFT_VISIBILITY = 0.4f
        const val MIN_RIGHT_VISIBILITY = 0.4f
        const val MIN_UP_VISIBILITY = 0.4f
        const val MIN_DOWN_VISIBILITY = 0.4f
        const val MIN_CENTER_VISIBILITY = 0.6f
        const val MOVE_THRESHOLD = 0.3f
        const val DURATION_THRESHOLD_MS = 250L
        const val BLINK_THRESHOLD_MS = 700L
    }

    init {
        _locked.value = secret.isSet
    }

    /**
     * Initializes the MediaPipe FaceLandmarker.
     * Must be called when the camera is available.
     */
    fun setupLandmarker() {
        try {
            val options = FaceLandmarkerOptions.builder()
                .setBaseOptions(BaseOptions.builder().setModelAssetPath("face_landmarker.task").build())
                .setRunningMode(RunningMode.VIDEO)
                .setOutputFaceBlendshapes(true)
                .build()
            landmarker = FaceLandmarker.createFromOptions(context, options)
            Log.d("GazeViewModel", "FaceLandmarker initialized successfully.")
        } catch (e: Exception) {
            Log.e("GazeViewModel", "Failed to initialize FaceLandmarker", e)
        }
    }

    /**
     * Main entry point for processing gaze data from the camera analyzer.
     * This function should be called every time a new frame is analyzed.
     *
     * @param gaze The current gaze state.
     * @param timestamp The current system uptime time.
     */
    fun processGazeFrame(gaze: GazeState, timestamp: Long) {
        // 1. Update Status Display
        _status.value = calculateStatus(gaze)

        if (gaze.centerVisible < 0.1f) {
            // Face not detected, reset sequence state
            resetSequenceState()
            return
        }

        val timeSinceLastMove = timestamp - getLastMoveTime()

        if (_locked.value || _screen.value == "Setup") {
            enter(gaze, timestamp - getLastMoveTime())
            return
        }

        // Placeholder for gesture detection logic
        if (isFired()) return

        // 2. Handle Mouse Mode
        if (isMouseModeActive()) {
            handleMouseMove(gaze, timeSinceLastMove)
            return
        }

        // 3. Handle Gesture Mode
        val gazeDirection = calculateGazeDirection(gaze)
        val step = determineStep(gazeDirection, timeSinceLastMove)

        if (step != 0 && timeSinceLastMove > DURATION_THRESHOLD_MS) {
            setFired(true)
            val newSelected = (_selected.value + step).mod(_getMenuItems().size)
            _selected.value = newSelected
            buzz()
        } else if (gazeDirection == "Eyes closed" && timeSinceLastMove > BLINK_THRESHOLD_MS) {
            setFired(true)
            activate(_selected.value)
            buzz()
        }

        // Update last known gaze direction for sequence tracking
        lastGazeDirection = gazeDirection
    }

    // --- Public Action Methods (Called from UI/Activity) ---

    fun setGazeLock(isLocked: Boolean) {
        _locked.value = isLocked
        if (isLocked) {
            _message.value = "GazeLock is active."
        } else {
            _message.value = ""
        }
    }

    fun toggleHaptics(enabled: Boolean) {
        _haptics.value = enabled
        // TODO: Update preferences
    }

    fun setSensitivityLevel(levelIndex: Int) {
        val newLevel = (levelIndex + 1) % _getSensitivityLevels().size
        _sensitivity.value = newLevel
        // TODO: Update preferences
    }

    fun cancelGazeLock() {
        secret.clear()
        _locked.value = false
        _message.value = ""
    }

    fun handleMenuSelection(index: Int) {
        val item = _getMenuItems()[index]

        when {
            item == "Set gaze lock" -> {
                _moves.value = emptyList() // Clear previous moves
                _first.value = null
                _message.value = "Make 3 moves"
                _screen.value = "Setup"
            }

            item == "Remove gaze lock" -> {
                cancelGazeLock()
            }

            item.startsWith("Sensitivity") -> setSensitivityLevel(index)
            item.startsWith("Haptics") -> toggleHaptics(true) // Simplified: actual toggle logic needed
            else -> {
                _screen.value = if (item == "Back") "Home" else item
                _selected.value = 0
            }
        }
    }

    // --- Private Logic ---

    /**
     * Helper to calculate the display status message based on gaze visibility.
     */
    private fun calculateStatus(gaze: GazeState): String {
        return when {
            gaze.centerVisible >= MIN_CENTER_VISIBILITY -> "Looking at center"
            gaze.leftVisible >= MIN_LEFT_VISIBILITY -> "Looking Left"
            gaze.rightVisible >= MIN_RIGHT_VISIBILITY -> "Looking Right"
            gaze.upVisible >= MIN_UP_VISIBILITY -> "Looking Up"
            gaze.downVisible >= MIN_DOWN_VISIBILITY -> "Looking Down"
            else -> if (gaze.centerVisible > 0.1f) "Detecting face" else "No face"
        }
    }

    /**
     * Determines the directional step for menu navigation.
     */
    private fun determineStep(gazeDirection: String, time: Long): Int {
        return when {
            gazeDirection.contains("Left") && time > DURATION_THRESHOLD_MS -> -1
            gazeDirection.contains("Right") && time > DURATION_THRESHOLD_MS -> 1
            else -> 0
        }
    }

    /**
     * Updates the sequence detection logic upon a valid directional movement.
     */
    private fun enter(gaze: GazeState, time: Long) {
        val currentMove = calculateGazeDirection(gaze)

        if (currentMove == "Eyes closed" && time > BLINK_THRESHOLD_MS) {
            // Blink is handled separately in processGazeFrame
            return
        }

        val currentMoves = _moves.value

        if (currentMoves.isEmpty()) {
            // First move
            _first.value = currentMove
            _message.value = "Repeat it to confirm"
        } else if (currentMoves.last() == currentMove) {
            // Second move matches first
            // Logic to check for sequence completion (e.g., 3 moves) would go here.
        } else {
            // Mismatch or first move wasn't detected
            restart("Didn't match. Start again")
            return
        }

        // Simplified sequence update: just add the move if it's a directional gaze
        if (currentMove.startsWith("Looking ")) {
            val moveToAdd = currentMove.removePrefix("Looking ")
            val newMoves = currentMoves.toMutableList()
            newMoves.add(moveToAdd)
            _moves.value = newMoves
        }

        // Validation check (e.g., if newMoves.size >= 3)
    }

    /**
     * Resets the internal state for gaze sequence detection.
     */
    private fun resetSequenceState() {
        _first.value = null
        _moves.value = emptyList()
        isSequenceInProgress = false
    }

    /**
     * Mocks the physical action of blinking/gesture recognition.
     */
    private fun activate(index: Int) {
        handleMenuSelection(index)
    }

    /**
     * Resets the message and internal sequence state.
     */
    private fun restart(text: String) {
        _moves.value = emptyList()
        _first.value = null
        _message.value = text
        isSequenceInProgress = false
    }

    /**
     * Handles the logic for simulated mouse movement.
     */
    private fun handleMouseMove(gaze: GazeState, time: Long) {
        // In a real implementation, this would translate gaze coordinates
        // (normalized screen coordinates) into movement delta for the AccessibilityService.
        val x = gaze.centerVisible * 100 // Simplified scaling
        val y = (1.0f - gaze.centerVisible) * 100
        Log.d("GazeViewModel", "Mouse Movement Simulation: ($x, $y)")
    }

    // --- Helper Methods ---

    private fun calculateGazeDirection(gaze: GazeState): String {
        return when {
            gaze.centerVisible >= MIN_CENTER_VISIBILITY -> "Looking at center"
            gaze.leftVisible >= MIN_LEFT_VISIBILITY -> "Looking Left"
            gaze.rightVisible >= MIN_RIGHT_VISIBILITY -> "Looking Right"
            gaze.upVisible >= MIN_UP_VISIBILITY -> "Looking Up"
            gaze.downVisible >= MIN_DOWN_VISIBILITY -> "Looking Down"
            else -> "No face"
        }
    }

    private fun isFired(): Boolean = false // Placeholder: Check for 'gaze flick' detection

    private fun setFired(value: Boolean) {
        // Placeholder: Update state when a gesture is completed
    }

    private fun buzz() {
        // Placeholder: Trigger haptic feedback
    }

    private fun isMouseModeActive(): Boolean = false // Placeholder

    private fun getLastMoveTime(): Long = 0L // Placeholder: Should track time of last significant gaze change

    /**
     * Returns the list of menu items based on the current screen state.
     */
    private fun _getMenuItems(): List<String> = when (_screen.value) {
        "Home" -> listOf("Settings", "About")
        "Settings" -> listOf(
            "Sensitivity: ${getSensitivityLevelDisplay()}",
            "Haptics: ${_getHapticsStatus()}",
            if (secret.isSet) "Remove gaze lock" else "Set gaze lock",
            "Back"
        )

        else -> listOf("Back")
    }

    private fun getSensitivityLevelDisplay(): String = "Low" // Simplified
    private fun _getHapticsStatus(): String = if (_haptics.value) "On" else "Off" // Simplified
    private fun _getSensitivityLevels(): List<Pair<String, Float>> =
        listOf("Low" to 0.55f, "Medium" to 0.4f, "High" to 0.28f)

    // Cleanup job
    override fun onCleared() {
        super.onCleared()
        // Ensure resources are cleaned up
        landmarker?.close()
        executor.shutdownNow()
    }
}
