// Reads image and video entries from Android MediaStore using granted gallery permissions.
// Results are returned newest-first and contain content URIs for previews and sharing.
package com.veerji8577.wallpaperchange.features.gallery

import android.content.ContentResolver
import android.provider.MediaStore
import com.veerji8577.wallpaperchange.core.model.MediaKind
import com.veerji8577.wallpaperchange.core.model.WallpaperMedia
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GalleryRepository(private val resolver: ContentResolver) {
    suspend fun loadMedia(kind: MediaKind): List<WallpaperMedia> = withContext(Dispatchers.IO) {
        val collection = when (kind) {
            MediaKind.IMAGE -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            MediaKind.VIDEO -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.MIME_TYPE,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_ADDED
        )
        val items = mutableListOf<WallpaperMedia>()
        resolver.query(
            collection,
            projection,
            null,
            null,
            "${MediaStore.MediaColumns.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
            val mimeColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.MIME_TYPE)
            val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
            val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                items += WallpaperMedia(
                    id = id,
                    uri = android.content.ContentUris.withAppendedId(collection, id),
                    name = cursor.getString(nameColumn) ?: "Untitled",
                    mimeType = cursor.getString(mimeColumn)
                        ?: if (kind == MediaKind.IMAGE) "image/*" else "video/*",
                    sizeBytes = cursor.getLong(sizeColumn),
                    dateAddedSeconds = cursor.getLong(dateColumn),
                    kind = kind
                )
            }
        }
        items
    }
}
