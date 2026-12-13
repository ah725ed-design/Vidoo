package com.vidoo.tv.data.repository

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppSettings(
    val resumePlayback: Boolean = true,
    val defaultPlaybackSpeed: Float = 1.0f,
    val autoLock: Boolean = false,
    val autoLockTimeoutSec: Int = 30, // 15, 30, 60, 120
    val hideShortVideos: Boolean = false,
    val shortVideoThresholdSec: Int = 30 // 30, 60, 120
)

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("vidoo_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun loadSettings(): AppSettings {
        return AppSettings(
            resumePlayback = prefs.getBoolean("resume_playback", true),
            defaultPlaybackSpeed = prefs.getFloat("default_playback_speed", 1.0f),
            autoLock = prefs.getBoolean("auto_lock", false),
            autoLockTimeoutSec = prefs.getInt("auto_lock_timeout_sec", 30),
            hideShortVideos = prefs.getBoolean("hide_short_videos", false),
            shortVideoThresholdSec = prefs.getInt("short_video_threshold_sec", 30)
        )
    }

    fun setResumePlayback(enabled: Boolean) {
        prefs.edit().putBoolean("resume_playback", enabled).apply()
        _settings.value = _settings.value.copy(resumePlayback = enabled)
    }

    fun setDefaultPlaybackSpeed(speed: Float) {
        prefs.edit().putFloat("default_playback_speed", speed).apply()
        _settings.value = _settings.value.copy(defaultPlaybackSpeed = speed)
    }

    fun setAutoLock(enabled: Boolean) {
        prefs.edit().putBoolean("auto_lock", enabled).apply()
        _settings.value = _settings.value.copy(autoLock = enabled)
    }

    fun setAutoLockTimeoutSec(seconds: Int) {
        prefs.edit().putInt("auto_lock_timeout_sec", seconds).apply()
        _settings.value = _settings.value.copy(autoLockTimeoutSec = seconds)
    }

    fun setHideShortVideos(enabled: Boolean) {
        prefs.edit().putBoolean("hide_short_videos", enabled).apply()
        _settings.value = _settings.value.copy(hideShortVideos = enabled)
    }

    fun setShortVideoThresholdSec(seconds: Int) {
        prefs.edit().putInt("short_video_threshold_sec", seconds).apply()
        _settings.value = _settings.value.copy(shortVideoThresholdSec = seconds)
    }
}
