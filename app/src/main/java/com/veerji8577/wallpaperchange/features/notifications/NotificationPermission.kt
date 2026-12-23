// Collects the runtime notification permission required by Android 13 and newer.
// Older Android releases can post the scheduled reminder without this permission prompt.
package com.veerji8577.wallpaperchange.features.notifications

import android.Manifest
import android.os.Build

fun notificationPermission(): String? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.POST_NOTIFICATIONS
    } else {
        null
    }
