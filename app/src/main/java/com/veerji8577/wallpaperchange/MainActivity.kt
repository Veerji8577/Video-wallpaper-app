// Coordinates gallery permissions, media loading, preview navigation, sharing, and wallpaper actions.
// Feature implementations live in their own packages so the activity remains a small app-level shell.
package com.veerji8577.wallpaperchange

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.veerji8577.wallpaperchange.core.model.MediaKind
import com.veerji8577.wallpaperchange.core.model.WallpaperMedia
import com.veerji8577.wallpaperchange.features.gallery.GalleryRepository
import com.veerji8577.wallpaperchange.features.notifications.DailyReminderScheduler
import com.veerji8577.wallpaperchange.features.notifications.notificationPermission
import com.veerji8577.wallpaperchange.features.share.shareWallpaper
import com.veerji8577.wallpaperchange.features.wallpaper.WallpaperApplyManager
import com.veerji8577.wallpaperchange.features.wallpaper.WallpaperDestination
import com.veerji8577.wallpaperchange.features.wallpaper.VideoWallpaperService
import com.veerji8577.wallpaperchange.ui.screens.MainTab
import com.veerji8577.wallpaperchange.ui.screens.WallpaperGridScreen
import com.veerji8577.wallpaperchange.ui.screens.WallpaperPreviewScreen
import com.veerji8577.wallpaperchange.ui.theme.WallpaperChangeTheme
import com.veerji8577.wallpaperchange.ui.theme.WallpaperColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WallpaperChangeTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = WallpaperColors.White) {
                    WallpaperChangeApp(activity = this)
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun WallpaperChangeApp(activity: Activity) {
    val context = activity
    val repository = remember { GalleryRepository(context.contentResolver) }
    val applyManager = remember { WallpaperApplyManager(context) }
    val preferences = remember {
        context.getSharedPreferences(VideoWallpaperService.PREFERENCES, Context.MODE_PRIVATE)
    }
    val scope = rememberCoroutineScope()

    var imagePermission by remember { mutableStateOf(hasMediaPermission(context, MediaKind.IMAGE)) }
    var videoPermission by remember { mutableStateOf(hasMediaPermission(context, MediaKind.VIDEO)) }
    var images by remember { mutableStateOf<List<WallpaperMedia>>(emptyList()) }
    var videos by remember { mutableStateOf<List<WallpaperMedia>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var selectedMedia by remember { mutableStateOf<WallpaperMedia?>(null) }
    var selectedKind by remember { mutableStateOf<MediaKind?>(null) }
    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    var destination by remember { mutableStateOf(WallpaperDestination.HOME) }
    var audioEnabled by remember {
        mutableStateOf(preferences.getBoolean(VideoWallpaperService.KEY_AUDIO_ENABLED, false))
    }
    var applying by remember { mutableStateOf(false) }

    BackHandler(enabled = selectedMedia != null) {
        selectedMedia = null
    }

    val galleryPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        imagePermission = hasMediaPermission(context, MediaKind.IMAGE)
        videoPermission = hasMediaPermission(context, MediaKind.VIDEO)
    }
    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    fun requestGalleryPermissions() {
        val permissions = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            )
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO
            )
            else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        galleryPermissionLauncher.launch(permissions)
    }

    LaunchedEffect(Unit) {
        DailyReminderScheduler.schedule(context)
        val permission = notificationPermission()
        if (permission != null &&
            ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED
        ) {
            val permissionPreferences =
                context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
            if (!permissionPreferences.getBoolean("notification_permission_requested", false)) {
                permissionPreferences.edit().putBoolean("notification_permission_requested", true).apply()
                notificationLauncher.launch(permission)
            }
        }
    }

    LaunchedEffect(imagePermission, videoPermission) {
        loading = imagePermission || videoPermission
        try {
            val imageLoad = async {
                if (imagePermission) repository.loadMedia(MediaKind.IMAGE) else emptyList()
            }
            val videoLoad = async {
                if (videoPermission) repository.loadMedia(MediaKind.VIDEO) else emptyList()
            }
            images = imageLoad.await()
            videos = videoLoad.await()
        } catch (error: SecurityException) {
            Toast.makeText(context, "Gallery permission expired. Please allow access again.", Toast.LENGTH_LONG).show()
        } finally {
            loading = false
        }
    }

    AnimatedContent(
        targetState = selectedMedia,
        transitionSpec = { (scaleIn(initialScale = 0.94f) + fadeIn()) togetherWith (scaleOut(targetScale = 1.04f) + fadeOut()) },
        label = "gallery preview transition"
    ) { media ->
        if (media == null) {
            WallpaperGridScreen(
                images = images,
                videos = videos,
                loading = loading,
                imagePermission = imagePermission,
                videoPermission = videoPermission,
                selectedKind = selectedKind,
                selectedTab = selectedTab,
                audioEnabled = audioEnabled,
                onKindSelected = { selectedKind = it },
                onTabSelected = { tab ->
                    selectedTab = tab
                    selectedKind = when (tab) {
                        MainTab.IMAGES -> MediaKind.IMAGE
                        MainTab.VIDEOS -> MediaKind.VIDEO
                        else -> null
                    }
                },
                onAudioChanged = { enabled ->
                    audioEnabled = enabled
                    preferences.edit().putBoolean(VideoWallpaperService.KEY_AUDIO_ENABLED, enabled).apply()
                },
                onRequestGalleryPermission = ::requestGalleryPermissions,
                onOpenMedia = {
                    selectedMedia = it
                    destination = WallpaperDestination.HOME
                }
            )
        } else {
            WallpaperPreviewScreen(
                media = media,
                destination = destination,
                audioEnabled = audioEnabled,
                applying = applying,
                onBack = { selectedMedia = null },
                onShare = { shareWallpaper(context, media.uri, media.mimeType) },
                onDestinationChanged = { destination = it },
                onAudioChanged = { enabled ->
                    audioEnabled = enabled
                    preferences.edit().putBoolean(VideoWallpaperService.KEY_AUDIO_ENABLED, enabled).apply()
                },
                onApply = onApply@{
                    if (applying) return@onApply
                    applying = true
                    scope.launch {
                        try {
                            if (media.kind == MediaKind.IMAGE) {
                                withContext(Dispatchers.IO) {
                                    applyManager.setImageWallpaper(media, destination)
                                }
                                Toast.makeText(context, "Wallpaper set successfully.", Toast.LENGTH_SHORT).show()
                            } else {
                                applyManager.setVideoWallpaper(context, media)
                            }
                        } catch (error: Exception) {
                            Toast.makeText(
                                context,
                                error.message ?: "Could not set this wallpaper.",
                                Toast.LENGTH_LONG
                            ).show()
                        } finally {
                            applying = false
                        }
                    }
                }
            )
        }
    }
}

private fun hasMediaPermission(context: Context, kind: MediaKind): Boolean {
    val permission = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> {
            val mediaPermission = if (kind == MediaKind.IMAGE) {
                Manifest.permission.READ_MEDIA_IMAGES
            } else {
                Manifest.permission.READ_MEDIA_VIDEO
            }
            ContextCompat.checkSelfPermission(context, mediaPermission) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
                ) == PackageManager.PERMISSION_GRANTED
        }
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
            val mediaPermission = if (kind == MediaKind.IMAGE) {
                Manifest.permission.READ_MEDIA_IMAGES
            } else {
                Manifest.permission.READ_MEDIA_VIDEO
            }
            ContextCompat.checkSelfPermission(context, mediaPermission) == PackageManager.PERMISSION_GRANTED
        }
        else -> ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
    }
    return permission
}
