// Defines the gallery media item and its supported image/video categories.
// Shared by gallery loading, previews, sharing, and wallpaper application.
package com.veerji8577.wallpaperchange.core.model

import android.net.Uri

enum class MediaKind { IMAGE, VIDEO }

data class WallpaperMedia(
    val id: Long,
    val uri: Uri,
    val name: String,
    val mimeType: String,
    val sizeBytes: Long,
    val dateAddedSeconds: Long,
    val kind: MediaKind
)

const val MAX_WALLPAPER_BYTES = 200L * 1024L * 1024L

fun checkFileSizeLimit(kind: MediaKind, sizeBytes: Long): Boolean =
    kind == MediaKind.IMAGE || sizeBytes in 0..MAX_WALLPAPER_BYTES

fun WallpaperMedia.isWithinWallpaperLimit(): Boolean =
    checkFileSizeLimit(kind, sizeBytes)
