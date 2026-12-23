// Verifies the inclusive 200 MiB limit that protects video wallpaper application.
// These JVM tests cover the exact boundary without requiring an Android device.
package com.veerji8577.wallpaperchange.core.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WallpaperMediaTest {
    @Test
    fun videoAt200MiBIsAllowed() {
        assertTrue(checkFileSizeLimit(MediaKind.VIDEO, MAX_WALLPAPER_BYTES))
    }

    @Test
    fun videoAbove200MiBIsRejected() {
        assertFalse(checkFileSizeLimit(MediaKind.VIDEO, MAX_WALLPAPER_BYTES + 1))
    }

    @Test
    fun imagesAreNotSubjectToVideoLimit() {
        assertTrue(checkFileSizeLimit(MediaKind.IMAGE, MAX_WALLPAPER_BYTES + 1))
    }
}
