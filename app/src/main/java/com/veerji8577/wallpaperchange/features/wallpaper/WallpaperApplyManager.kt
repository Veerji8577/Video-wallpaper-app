// Applies still images to the selected Android home/lock destinations and opens live setup for videos.
// Video files over 200 MiB are rejected before being saved or handed to Android's wallpaper picker.
package com.veerji8577.wallpaperchange.features.wallpaper

import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import com.veerji8577.wallpaperchange.core.model.MediaKind
import com.veerji8577.wallpaperchange.core.model.WallpaperMedia
import com.veerji8577.wallpaperchange.core.model.checkFileSizeLimit

enum class WallpaperDestination(val label: String, val flags: Int) {
    HOME("Home", WallpaperManager.FLAG_SYSTEM),
    LOCK("Lock", WallpaperManager.FLAG_LOCK),
    BOTH("Home + Lock", WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK)
}

class WallpaperApplyManager(private val context: Context) {
    fun checkFileSizeLimit(media: WallpaperMedia): Boolean =
        checkFileSizeLimit(media.kind, media.sizeBytes)

    fun setImageWallpaper(media: WallpaperMedia, destination: WallpaperDestination) {
        require(media.kind == MediaKind.IMAGE) { "Select an image to use this option." }
        require(checkFileSizeLimit(media)) { "This video is larger than 200 MB." }
        val manager = WallpaperManager.getInstance(context)
        context.contentResolver.openInputStream(media.uri).use { stream ->
            requireNotNull(stream) { "Could not open the selected image." }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                manager.setStream(stream, null, true, destination.flags)
            } else {
                manager.setStream(stream)
            }
        }
    }

    fun setVideoWallpaper(activity: Activity, media: WallpaperMedia) {
        require(media.kind == MediaKind.VIDEO) { "Select a video to use this option." }
        require(checkFileSizeLimit(media)) { "Videos must be 200 MB or smaller." }
        context.getSharedPreferences(VideoWallpaperService.PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putString(VideoWallpaperService.KEY_VIDEO_URI, media.uri.toString())
            .apply()
        val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(
                WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                ComponentName(context, VideoWallpaperService::class.java)
            )
        }
        activity.startActivity(intent)
    }
}
