package com.gazelock.data

import android.content.Context

/**
 * Manages the secret state of the gaze control, such as whether the gaze lock
 * has been enabled and potentially storing a required credential.
 * This class acts as a singleton manager for persistent state.
 */
class GazeSecret(private val context: Context) {

    companion object {
        private const val PREFS_NAME = "GazeControlPrefs"
        private const val KEY_GAZE_LOCK_ACTIVE = "is_gaze_lock_active"
        private const val DEFAULT_GAZE_LOCK_ACTIVE = false
    }

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Checks if the gaze lock is currently active based on stored preferences.
     * @return True if the lock is active, false otherwise.
     */
    val isSet: Boolean
        get() = prefs.getBoolean(KEY_GAZE_LOCK_ACTIVE, DEFAULT_GAZE_LOCK_ACTIVE)

    /**
     * Sets or updates the gaze lock status and persists it.
     * @param active The desired lock status.
     */
    fun setLockStatus(active: Boolean) {
        prefs.edit().putBoolean(KEY_GAZE_LOCK_ACTIVE, active).apply()
    }

    /**
     * Clears the gaze lock status and associated secrets.
     */
    fun clear() {
        setLockStatus(false)
    }
}
