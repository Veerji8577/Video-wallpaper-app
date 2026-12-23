// Displays a selected video inline in the full-screen wallpaper preview.
// Playback loops and follows the preview's mute toggle, with player resources released on exit.
package com.veerji8577.wallpaperchange.features.preview

import android.widget.VideoView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.veerji8577.wallpaperchange.core.model.WallpaperMedia

@Composable
fun VideoPreview(media: WallpaperMedia, audioEnabled: Boolean, modifier: Modifier = Modifier) {
    androidx.compose.runtime.key(media.uri, audioEnabled) {
        AndroidView(
            modifier = modifier,
            factory = { context ->
                VideoView(context).apply {
                    setVideoURI(media.uri)
                    setOnPreparedListener { player ->
                        player.isLooping = true
                        val volume = if (audioEnabled) 1f else 0f
                        player.setVolume(volume, volume)
                        start()
                    }
                }
            },
            onRelease = { it.stopPlayback() }
        )
    }
}
