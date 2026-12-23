// Provides reusable wallpaper cards, loading shimmer, empty states, and permission prompts.
// These composables render gallery data but do not load media or manage Android permissions.
package com.veerji8577.wallpaperchange.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.veerji8577.wallpaperchange.core.model.MediaKind
import com.veerji8577.wallpaperchange.core.model.WallpaperMedia
import com.veerji8577.wallpaperchange.core.model.isWithinWallpaperLimit
import com.veerji8577.wallpaperchange.ui.components.pressScale
import com.veerji8577.wallpaperchange.ui.theme.WallpaperColors
import com.veerji8577.wallpaperchange.ui.theme.WallpaperShapes
import java.util.Locale

@Composable
internal fun WallpaperCard(media: WallpaperMedia, onClick: () -> Unit) {
    val interaction = androidx.compose.runtime.remember { MutableInteractionSource() }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        shape = RoundedCornerShape(WallpaperShapes.CardRadius.dp),
        elevation = WallpaperShapes.CardElevation.dp
    ) {
        Box(Modifier.fillMaxWidth().height(238.dp)) {
            AsyncImage(
                model = media.uri,
                contentDescription = media.name,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(84.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(WallpaperColors.Transparent, WallpaperColors.Black.copy(alpha = 0.78f))
                        )
                    )
            )
            if (media.kind == MediaKind.VIDEO) {
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
                    color = WallpaperColors.White.copy(alpha = 0.86f),
                    shape = CircleShape
                ) {
                    Icon(
                        Icons.Rounded.Videocam,
                        contentDescription = "Video",
                        tint = WallpaperColors.DeepBlue,
                        modifier = Modifier.padding(7.dp).size(18.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 12.dp, vertical = 11.dp)
            ) {
                Text(
                    media.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = WallpaperColors.White,
                    style = MaterialTheme.typography.caption,
                    fontWeight = FontWeight.Bold
                )
                if (media.kind == MediaKind.VIDEO) {
                    Text(
                        if (media.isWithinWallpaperLimit()) formatSize(media.sizeBytes) else "Over 200 MB",
                        color = if (media.isWithinWallpaperLimit()) WallpaperColors.White.copy(alpha = 0.88f)
                        else WallpaperColors.ErrorSoft,
                        style = MaterialTheme.typography.overline
                    )
                }
            }
        }
    }
}

@Composable
internal fun LoadingGrid(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "gallery shimmer")
    val shimmer by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(tween(850, easing = FastOutSlowInEasing)),
        label = "shimmer alpha"
    )
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(6) {
            Surface(
                modifier = Modifier.fillMaxWidth().height(238.dp),
                shape = RoundedCornerShape(WallpaperShapes.CardRadius.dp),
                color = WallpaperColors.Mist.copy(alpha = shimmer),
                elevation = WallpaperShapes.CardElevation.dp
            ) {}
        }
    }
}

@Composable
internal fun PermissionPrompt(onRequestPermission: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Rounded.Collections,
            contentDescription = null,
            tint = WallpaperColors.SkyBlue,
            modifier = Modifier.size(52.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text("Gallery access chahiye", fontWeight = FontWeight.Bold, color = WallpaperColors.Ink)
        Text(
            "Photos aur videos dikhane ke liye permission dein.",
            color = WallpaperColors.Muted,
            style = MaterialTheme.typography.body2
        )
        Spacer(Modifier.height(14.dp))
        BlueActionButton("Allow gallery access", onRequestPermission)
    }
}

@Composable
internal fun EmptyGallery(kind: MediaKind?, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            when (kind) {
                MediaKind.IMAGE -> "Gallery mein photos nahi mile."
                MediaKind.VIDEO -> "Gallery mein videos nahi mile."
                null -> "Is search ke liye koi wallpaper nahi mila."
            },
            color = WallpaperColors.Muted
        )
    }
}

private fun formatSize(bytes: Long): String =
    String.format(Locale.getDefault(), "%.1f MB", bytes / (1024f * 1024f))
