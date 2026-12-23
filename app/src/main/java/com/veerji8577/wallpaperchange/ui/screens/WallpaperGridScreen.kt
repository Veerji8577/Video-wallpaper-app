// Composes the gallery home screen from focused header, grid, navigation, and settings components.
// It owns local search state but delegates gallery data and platform actions to the app shell.
package com.veerji8577.wallpaperchange.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.ui.unit.dp
import com.veerji8577.wallpaperchange.core.model.MediaKind
import com.veerji8577.wallpaperchange.core.model.WallpaperMedia
import com.veerji8577.wallpaperchange.ui.theme.WallpaperColors

enum class MainTab { HOME, IMAGES, VIDEOS, SETTINGS }

@Composable
fun WallpaperGridScreen(
    images: List<WallpaperMedia>,
    videos: List<WallpaperMedia>,
    loading: Boolean,
    imagePermission: Boolean,
    videoPermission: Boolean,
    selectedKind: MediaKind?,
    selectedTab: MainTab,
    audioEnabled: Boolean,
    onKindSelected: (MediaKind?) -> Unit,
    onTabSelected: (MainTab) -> Unit,
    onAudioChanged: (Boolean) -> Unit,
    onRequestGalleryPermission: () -> Unit,
    onOpenMedia: (WallpaperMedia) -> Unit
) {
    if (selectedTab == MainTab.SETTINGS) {
        SettingsScreen(
            audioEnabled = audioEnabled,
            onAudioChanged = onAudioChanged,
            imagePermission = imagePermission,
            videoPermission = videoPermission,
            onRequestGalleryPermission = onRequestGalleryPermission,
            onTabSelected = onTabSelected
        )
        return
    }

    var searchQuery by remember { mutableStateOf("") }
    val filteredItems = when (selectedKind) {
        MediaKind.IMAGE -> images
        MediaKind.VIDEO -> videos
        null -> images + videos
    }.filter { it.name.contains(searchQuery, ignoreCase = true) }
    val needsPermission = when (selectedKind) {
        MediaKind.IMAGE -> !imagePermission
        MediaKind.VIDEO -> !videoPermission
        null -> !imagePermission && !videoPermission
    }

    Scaffold(
        backgroundColor = WallpaperColors.White,
        contentWindowInsets = WindowInsets.systemBars,
        bottomBar = { FloatingTabBar(selectedTab = selectedTab, onSelected = onTabSelected) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(WallpaperColors.Mist, WallpaperColors.White)))
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(20.dp))
            Text(
                text = "Apna wallpaper chunein",
                style = MaterialTheme.typography.h5,
                fontWeight = FontWeight.Bold,
                color = WallpaperColors.Ink
            )
            Text(
                text = "Make your screen feel like you",
                style = MaterialTheme.typography.body2,
                color = WallpaperColors.Muted
            )
            Spacer(Modifier.height(16.dp))
            SearchField(query = searchQuery, onQueryChanged = { searchQuery = it })
            Spacer(Modifier.height(16.dp))
            BannerCarousel()
            Spacer(Modifier.height(16.dp))
            CategoryChips(selectedKind = selectedKind, onSelected = onKindSelected)
            Spacer(Modifier.height(12.dp))

            when {
                needsPermission -> PermissionPrompt(
                    onRequestPermission = onRequestGalleryPermission,
                    modifier = Modifier.weight(1f)
                )
                loading -> LoadingGrid(modifier = Modifier.weight(1f))
                filteredItems.isEmpty() -> EmptyGallery(
                    kind = selectedKind,
                    modifier = Modifier.weight(1f)
                )
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    itemsIndexed(filteredItems, key = { _, media -> media.uri.toString() }) { index, media ->
                        AnimatedVisibility(
                            visible = true,
                            enter = slideInVertically(
                                animationSpec = tween(
                                    durationMillis = 420,
                                    delayMillis = (index % 10) * 55,
                                    easing = FastOutSlowInEasing
                                ),
                                initialOffsetY = { it / 3 }
                            ) + fadeIn(tween(durationMillis = 420, delayMillis = (index % 10) * 55))
                        ) {
                            WallpaperCard(media = media, onClick = { onOpenMedia(media) })
                        }
                    }
                }
            }
        }
    }
}
