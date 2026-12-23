// Configures Coil's shared image loader with a decoder for video-frame thumbnails.
// The gallery grid can therefore render both still images and video previews from MediaStore URIs.
package com.veerji8577.wallpaperchange

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.VideoFrameDecoder

class WallpaperChangeApplication : Application(), ImageLoaderFactory {
    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .components { add(VideoFrameDecoder.Factory()) }
            .build()
}
