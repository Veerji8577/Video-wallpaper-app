// Plays the selected video as an Android live wallpaper, looping silently by default.
// The audio preference is observed while the wallpaper runs so the user can enable or mute sound.
package com.veerji8577.wallpaperchange.features.wallpaper

import android.service.wallpaper.WallpaperService
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import android.view.SurfaceHolder

class VideoWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = VideoEngine()

    private inner class VideoEngine : Engine(),
        android.content.SharedPreferences.OnSharedPreferenceChangeListener {
        private val preferences = getSharedPreferences(PREFERENCES, MODE_PRIVATE)
        private var player: MediaPlayer? = null
        private var visible = false
        private var prepared = false

        init {
            preferences.registerOnSharedPreferenceChangeListener(this)
            setTouchEventsEnabled(false)
        }

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            createPlayer(holder)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            releasePlayer()
            super.onSurfaceDestroyed(holder)
        }

        override fun onVisibilityChanged(isVisible: Boolean) {
            visible = isVisible
            val current = player
            if (isVisible && prepared && current?.isPlaying == false) current.start()
            if (!isVisible && current?.isPlaying == true) current.pause()
        }

        override fun onSharedPreferenceChanged(
            sharedPreferences: android.content.SharedPreferences?,
            key: String?
        ) {
            if (key == KEY_AUDIO_ENABLED) updateVolume()
        }

        override fun onDestroy() {
            preferences.unregisterOnSharedPreferenceChangeListener(this)
            releasePlayer()
            super.onDestroy()
        }

        private fun createPlayer(holder: SurfaceHolder) {
            val videoUri = preferences.getString(KEY_VIDEO_URI, null)?.let(Uri::parse) ?: return
            releasePlayer()
            val newPlayer = MediaPlayer()
            player = newPlayer
            try {
                newPlayer.apply {
                setSurface(holder.surface)
                isLooping = true
                setVolume(if (isAudioEnabled()) 1f else 0f, if (isAudioEnabled()) 1f else 0f)
                setOnPreparedListener { mediaPlayer ->
                    prepared = true
                    if (visible) mediaPlayer.start()
                }
                setOnErrorListener { _, _, _ ->
                    Log.e(TAG, "Video wallpaper playback failed")
                    releasePlayer()
                    true
                }
                }
                newPlayer.setDataSource(this@VideoWallpaperService, videoUri)
                newPlayer.prepareAsync()
            } catch (error: Exception) {
                Log.e(TAG, "Could not load the selected video wallpaper", error)
                releasePlayer()
            }
        }

        private fun updateVolume() {
            val volume = if (isAudioEnabled()) 1f else 0f
            player?.setVolume(volume, volume)
        }

        private fun isAudioEnabled(): Boolean =
            preferences.getBoolean(KEY_AUDIO_ENABLED, false)

        private fun releasePlayer() {
            prepared = false
            player?.run {
                setOnPreparedListener(null)
                setOnErrorListener(null)
                release()
            }
            player = null
        }
    }

    companion object {
        private const val TAG = "VideoWallpaperService"
        const val PREFERENCES = "wallpaper_preferences"
        const val KEY_VIDEO_URI = "selected_video_uri"
        const val KEY_AUDIO_ENABLED = "video_audio_enabled"
    }
}
