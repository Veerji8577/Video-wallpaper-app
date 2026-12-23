// Shares the selected gallery item with other apps using Android's secure content URI flow.
// The receiving app gets temporary read access; original gallery media is never copied.
package com.veerji8577.wallpaperchange.features.share

import android.app.Activity
import android.content.Intent
import android.net.Uri

fun shareWallpaper(activity: Activity, uri: Uri, mimeType: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = android.content.ClipData.newUri(activity.contentResolver, "Wallpaper", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    activity.startActivity(Intent.createChooser(sendIntent, "Share wallpaper"))
}
