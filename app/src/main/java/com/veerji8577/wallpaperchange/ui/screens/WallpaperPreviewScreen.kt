// Presents a selected image or video edge-to-edge before the user applies or shares it.
// Image destination controls and the video audio toggle are explicit, with apply errors reported by the caller.
package com.veerji8577.wallpaperchange.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Switch
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.veerji8577.wallpaperchange.core.model.MediaKind
import com.veerji8577.wallpaperchange.core.model.WallpaperMedia
import com.veerji8577.wallpaperchange.features.preview.VideoPreview
import com.veerji8577.wallpaperchange.features.wallpaper.WallpaperDestination
import com.veerji8577.wallpaperchange.ui.components.pressScale
import com.veerji8577.wallpaperchange.ui.theme.WallpaperColors
import com.veerji8577.wallpaperchange.ui.theme.WallpaperShapes

@Composable
fun WallpaperPreviewScreen(
    media: WallpaperMedia,
    destination: WallpaperDestination,
    audioEnabled: Boolean,
    applying: Boolean,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onDestinationChanged: (WallpaperDestination) -> Unit,
    onAudioChanged: (Boolean) -> Unit,
    onApply: () -> Unit
) {
    Box(Modifier.fillMaxSize().background(WallpaperColors.Black)) {
        AnimatedVisibility(visible = true, enter = scaleIn() + fadeIn()) {
            if (media.kind == MediaKind.IMAGE) {
                AsyncImage(
                    model = media.uri,
                    contentDescription = media.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                VideoPreview(media = media, audioEnabled = audioEnabled, modifier = Modifier.fillMaxSize())
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            PreviewIconButton(Icons.Rounded.ArrowBack, "Back", onBack)
            PreviewIconButton(Icons.Rounded.Share, "Share wallpaper", onShare)
        }
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            color = WallpaperColors.White.copy(alpha = 0.97f),
            shape = RoundedCornerShape(
                topStart = WallpaperShapes.PreviewSheetRadius.dp,
                topEnd = WallpaperShapes.PreviewSheetRadius.dp
            ),
            elevation = WallpaperShapes.PreviewSheetElevation.dp
        ) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                Text(
                    media.name,
                    maxLines = 1,
                    style = MaterialTheme.typography.subtitle1,
                    fontWeight = FontWeight.Bold
                )
                if (media.kind == MediaKind.IMAGE) {
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WallpaperDestination.values().forEach { option ->
                            val selected = option == destination
                            Surface(
                                modifier = Modifier.clickable { onDestinationChanged(option) },
                                color = if (selected) WallpaperColors.SkyBlue else WallpaperColors.SoftBlueGrey,
                                shape = CircleShape
                            ) {
                                Text(
                                    option.label,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                    color = if (selected) WallpaperColors.White else WallpaperColors.Ink,
                                    style = MaterialTheme.typography.caption,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Video sound", fontWeight = FontWeight.Bold)
                            Text(
                                "Muted by default; live video wallpaper uses Android system setup.",
                                color = WallpaperColors.Muted,
                                style = MaterialTheme.typography.caption
                            )
                        }
                        Switch(checked = audioEnabled, onCheckedChange = onAudioChanged)
                    }
                    Text(
                        "Video lock-screen support depends on your phone manufacturer.",
                        color = WallpaperColors.Muted,
                        style = MaterialTheme.typography.overline
                    )
                }
                Spacer(Modifier.height(14.dp))
                BlueActionButton(
                    label = if (applying) "Applying…" else "Set wallpaper",
                    onClick = onApply,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun PreviewIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        modifier = Modifier
            .size(44.dp)
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        shape = CircleShape,
        color = WallpaperColors.White.copy(alpha = 0.82f),
        elevation = WallpaperShapes.IconButtonElevation.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = WallpaperColors.Ink)
        }
    }
}
