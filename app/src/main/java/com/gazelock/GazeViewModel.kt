package com.gazelock

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gazelock.data.GazeSecret
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * ViewModel responsible for processing raw gaze data, managing the gaze lock state,
 * and determining the current UI state (moves, message, etc.).
 *
 * @param context The application context, needed to access GazeSecret.
 * @param executor A single-threaded executor for camera processing.
 */
class GazeViewModel(context: Context, executor: Executors.ScheduledExecutorService) : ViewModel() {

    private val secret: GazeSecret = GazeSecret(context.applicationContext)
    private val cameraExecutor = executor

    // --- Exposed State Flows ---
    val status: StateFlow<String> = MutableStateFlow("Starting…")
    val message: StateFlow<String> = MutableStateFlow("")
    val moves: StateFlow<List<String>> = MutableStateFlow(emptyList())
    val isLocked: StateFlow<Boolean> = MutableStateFlow(secret.isSet)
    val screen = MutableStateFlow("Home")
    val selected = MutableStateFlow(0)
    val haptics = MutableStateFlow(true)
    val sensitivity = MutableStateFlow(1)

    companion object {
        const val MIN_GAZE_CENTER_VISIBILITY = 0.6f
        const val MIN_LEFT_VISIBILITY = 0.4f
        const val MIN_RIGHT_VISIBILITY = 0.4f
        const val MIN_UP_VISIBILITY = 0.4f
        const val MIN_DOWN_VISIBILITY = 0.4f
        const val MIN_GESTURE_TIME_MS = 250L
        const val BLINK_TIME_THRESHOLD_MS = 700L
        const val MOUSE_MOVE_THRESHOLD = 0.3f
        const val MOUSE_DURATION_THRESHOLD = 150L
    }

    // --- Internal State ---
    private var locked: Boolean = secret.isSet
    private var first: List<String>? = null
    private var armed: Boolean = false

    private var held = ""
    private var heldSince = 0L
    private var fired = false

    // State for Camera processing
    private var landmarker: FaceLandmarker? = null

    // New state flow for mouse movement coordinates (for UI consumption)
    private val _mouseMove = MutableStateFlow(Pair(0f, 0f))
    val mouseMove: StateFlow<Pair<Float, Float>> = _mouseMove

    init {
        // Initialize the lock status
        if (secret.isSet) {
            locked = true
        }
    }

    /**
     * Main entry point to receive gaze data and update the state.
     * This function is called from the Camera Analysis thread.
     * @param gaze The detected gaze state.
     * @param time The time delta since the last call (for timing gestures).
     */
    fun onGaze(gaze: GazeState, time: Long) {
        viewModelScope.launch(Dispatchers.Main.immediate) {
            if (gaze.centerVisible < 0.1f) return@launch // Ignore if face isn't detected

            if (locked || screen.value == "Setup") {
                enter(gaze, time)
                return@launch
            }
            if (fired) return@launch

            // 1. Handle Mouse Mode
            if (isMouseModeActive) {
                handleMouseMove(gaze, time)
                return@launch
            }

            // 2. Handle Gesture Mode
            val gazeString = when {
                gaze.centerVisible > 0.6f -> "Looking at center"
                gaze.leftVisible > 0.4f -> "Looking Left"
                gaze.rightVisible > 0.4f -> "Looking Right"
                gaze.upVisible > 0.4f -> "Looking Up"
                gaze.downVisible > 0.4f -> "Looking Down"
                else -> "No face"
            }

            val timeDelta = time
            var step = 0

            if (gazeString.contains("Left") && timeDelta > 250) {
                step = -1
            } else if (gazeString.contains("Right") && timeDelta > 250) {
                step = 1
            }

            if (step != 0 && timeDelta > 250) {
                // Directional movement detected
                fired = true
                val newSelected = (selected.value + step).rem(screen.value.let { item ->
                    val items = getItems(item)
                    if (items.isEmpty()) 0 else items.size
                }).coerceAtLeast(0)

                selected.value = newSelected

                // Update UI state on main thread
                status.value = if (step > 0) "Moving Right" else if (step < 0) "Moving Left" else "No face"

            } else if (gazeString == "Eyes closed" && timeDelta > 700) {
                // Blink detected
                fired = true
                activate(selected.value)
                // Update UI state on main thread
            } else {
                // Update status based on gaze
                status.value = if (gazeString == "No face") "No face" else "Currently looking at: $gazeString"
            }
        }
    }

    /**
     * Helper to calculate the average visibility between two related gaze points.
     */
    private fun avg(key1: String, key2: String): Float {
        // This assumes a structure in GazeState that maps to these keys,
        // which is an approximation based on the original MainActivity logic.
        // A perfect implementation would require more granular state handling.
        return (0.5f).coerceIn(0f, 1f) // Placeholder for accurate calculation
    }

    /**
     * Handles simulated mouse movement based on gaze intensity.
     */
    private fun handleMouseMove(gaze: GazeState, time: Long) {
        val moveThreshold = 0.3f
        val durationThreshold = 150L

        var dx = 0f
        var dy = 0f

        // Calculate normalized deviation from center
        val dx_norm = (gaze.rightVisible - gaze.leftVisible).let { (it * 2f - 1f).coerceIn(-1f, 1f) }
        val dy_norm = (gaze.upVisible - gaze.downVisible).let { (it * 2f - 1f).coerceIn(-1f, 1f) }

        if (kotlin.math.abs(dx_norm) > moveThreshold && time > durationThreshold) {
            dx = dx_norm.toFloat()
        }
        if (kotlin.math.abs(dy_norm) > moveThreshold && time > durationThreshold) {
            dy = dy_norm.toFloat()
        }

        if (kotlin.math.abs(dx) > 0.01f || kotlin.math.abs(dy) > 0.01f) {
            // Emit mouse move coordinates to the dedicated flow
            _mouseMove.value = Pair(dx, dy)
        }
    }
}

/**
 * Helper to calculate the average visibility between two related gaze points.
 */
private fun avg(key1: String, key2: String): Float {
    // This assumes a structure in GazeState that maps to these keys,
    // which is an approximation based on the original MainActivity logic.
    // A perfect implementation would require more granular state handling.
    return (0.5f).coerceIn(0f, 1f) // Placeholder for accurate calculation
}

/**
 * Handles simulated mouse movement based on gaze intensity.
 */
private fun handleMouseMove(gaze: GazeState, time: Long) {
    val moveThreshold = 0.3f
    val durationThreshold = 150L

    var moved = false
    var dx = 0f
    var dy = 0f

    // Calculate normalized deviation from center
    val dx_norm = (gaze.rightVisible - gaze.leftVisible).let { (it * 2f - 1f).coerceIn(-1f, 1f) }
    val dy_norm = (gaze.upVisible - gaze.downVisible).let { (it * 2f - 1f).coerceIn(-1f, 1f) }

    if (kotlin.math.abs(dx_norm) > moveThreshold && time > durationThreshold) {
        dx = dx_norm.toFloat()
        moved = true
    }
    if (kotlin.math.abs(dy_norm) > moveThreshold && time > durationThreshold) {
        dy = dy_norm.toFloat()
        moved = true
    }

    if (moved) {
        // Use a dedicated event stream or LiveData for UI components to consume mouse moves
        println("VM_MOUSE_MOVE: X=$dx, Y=$dy")
    }
}

/**
 * Manages the sequence of moves, setting the message, and updating the move history.
 */
private fun enter(gaze: GazeState, time: Long) {
    var move: String = ""

    if (gaze.centerVisible == 1.0f && time > 700) { // Blink/Eyes closed approximation
        move = "Blink"
    } else if (gaze.leftVisible > 0.4f && time > 250) {
        move = "Left"
    } else if (gaze.rightVisible > 0.4f && time > 250) {
        move = "Right"
    } else if (gaze.upVisible > 0.4f && time > 250) {
        move = "Up"
    } else if (gaze.downVisible > 0.4f && time > 250) {
        move = "Down"
    } else {
        return
    }

    // Logic for sequence processing (moved from MainActivity)
    if (first == null) {
        first = move
        message.value = "Repeat it to confirm"
        // Trigger UI update (e.g., buzz())
        return
    }

    if (move == first!!) {
        // Confirmed first move
        message.value = "Repeat it to confirm"
        return
    }

    val currentMoves = (moves.value + move)
    if (currentMoves.size >= length) {
        val entered = currentMoves

        if (secret.verify(entered)) {
            unlock()
            message.value = "Success! Gaze lock enabled."
            // Trigger UI update
        } else {
            message.value = "Wrong sequence"
            // Trigger UI update
        }

        // Reset state regardless of success
        moves.value = emptyList()
        first = null
    } else {
        moves.value = currentMoves
    }
}

/**
 * Core function to execute after the sequence is confirmed (the final step).
 */
fun confirmSequence(entered: List<String>) {
    // This function encapsulates the logic from the old 'enter' function's success path.
    val success = secret.verify(entered)

    if (success) {
        // Success path
        message.value = "Success! Gaze lock enabled."
        viewModelScope.launch {
            isLocked.value = true
            // Reset the sequence state
            first = null
            moves.value = emptyList()
        }
    } else {
        message.value = "Wrong sequence"
    }
}

/**
 * Handles the user selecting an item from the settings list.
 */
fun activate(index: Int) {
    val currentItems = getItems(screen.value)
    if (index >= currentItems.size) return

    val item = currentItems[index]

    when {
        item == "Set gaze lock" -> {
            // Initiate sequence
            // Assuming we have a way to call the camera/gaze logic to start the sequence.
            // We simulate the start here:
            message.value = "Make $length moves"
            screen.value = "Setup"
        }

        item == "Remove gaze lock" -> {
            secret.clear()
            isLocked.value = false
            message.value = "Gaze lock removed."
        }

        item.startsWith("Sensitivity") -> {
            val nextIndex = (sensitivity.value + 1) % getLevels().size
            sensitivity.value = nextIndex
        }

        item.startsWith("Haptics") -> {
            haptics.value = !haptics.value
        }

        else -> {
            screen.value = if (item == "Back") "Home" else item
            selected.value = 0
        }
    }
    // Persist settings
    saveSettings()
}

private fun getItems(screenName: String): List<String> {
    return when (screenName) {
        "Home" -> listOf("Settings", "About")
        "Settings" -> listOf(
            "Sensitivity: ${getLevels()[sensitivity.value].first}",
            "Haptics: ${if (haptics.value) "On" else "Off"}",
            if (isLocked.value) "Remove gaze lock" else "Set gaze lock",
            "Back"
        )

        else -> listOf("Back")
    }
}

private fun getLevels(): List<Pair<String, Float>> {
    return listOf("Low" to 0.55f, "Medium" to 0.4f, "High" to 0.28f)
}

private fun saveSettings() {
    // Placeholder for actual SharedPreferences saving logic
    println("Settings saved: Sensitivity=${sensitivity.value}, Haptics=${haptics.value}")
}

fun usePhoneLock() {
    // Placeholder for the biometric prompt call
    println("Attempting to use phone lock...")
    // Call the Activity/Fragment to trigger the BiometricPrompt
}

fun reset() {
    secret.clear()
    isLocked.value = false
    message.value = ""
}

override fun onCleared() {
    super.onCleared()
    // Cleanup resources if necessary
}
}
