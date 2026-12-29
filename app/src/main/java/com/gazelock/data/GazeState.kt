package com.gazelock.data

import androidx.annotation.FloatRange

/**
 * Represents the raw, calculated gaze state from the FaceLandmarker.
 * All coordinates are normalized (0.0 to 1.0).
 */
data class GazeState(
    /** Overall visibility confidence (0.0 to 1.0). */
    val centerVisible: Float,

    /** Visibility and confidence when looking left (0.0 to 1.0). */
    val leftVisible: Float,

    /** Visibility and confidence when looking right (0.0 to 1.0). */
    val rightVisible: Float,

    /** Visibility and confidence when looking up (0.0 to 1.0). */
    val upVisible: Float,

    /** Visibility and confidence when looking down (0.0 to 1.0). */
    val downVisible: Float,

    /** The normalized X coordinate of the detected center point. */
    val x: Float,

    /** The normalized Y coordinate of the detected center point. */
    val y: Float
) {
    companion object {
        /** Provides a default state for initialization. */
        fun empty(): GazeState {
            return GazeState(0f, 0f, 0f, 0f, 0f, 0f, 0f)
        }
    }
}
