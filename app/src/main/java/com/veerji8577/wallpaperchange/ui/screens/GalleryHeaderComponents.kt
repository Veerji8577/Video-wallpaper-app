// Contains the home screen search field, rotating banner, and gallery category chips.
// Keeping these visual controls separate leaves the gallery screen focused on layout and state.
package com.veerji8577.wallpaperchange.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.veerji8577.wallpaperchange.core.model.MediaKind
import com.veerji8577.wallpaperchange.ui.components.pressScale
import com.veerji8577.wallpaperchange.ui.theme.WallpaperColors
import com.veerji8577.wallpaperchange.ui.theme.WallpaperShapes
import kotlinx.coroutines.delay

@Composable
internal fun SearchField(query: String, onQueryChanged: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(CircleShape)
            .background(WallpaperColors.SoftBlueGrey)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = WallpaperColors.Muted)
        Spacer(Modifier.width(10.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChanged,
            singleLine = true,
            textStyle = MaterialTheme.typography.body2.copy(color = WallpaperColors.Ink),
            decorationBox = { inner ->
                if (query.isEmpty()) {
                    Text(
                        "Search your gallery",
                        color = WallpaperColors.Muted,
                        style = MaterialTheme.typography.body2
                    )
                }
                inner()
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun BannerCarousel() {
    val banners = listOf(
        "Your next screen, your style" to "Choose a photo or bring a video to life",
        "Fresh look, every day" to "Your favorite moments belong on your screen",
        "Simple. Personal. Yours." to "Preview before applying your wallpaper"
    )
    var current by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4_000)
            current = (current + 1) % banners.size
        }
    }
    val interaction = remember { MutableInteractionSource() }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null) {
                current = (current + 1) % banners.size
            },
        shape = RoundedCornerShape(WallpaperShapes.CardRadius.dp),
        elevation = WallpaperShapes.CardElevation.dp,
        backgroundColor = WallpaperColors.SkyBlue
    ) {
        Box(
            Modifier.background(
                Brush.linearGradient(listOf(WallpaperColors.SkyBlue, WallpaperColors.DeepBlue))
            ).padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            AnimatedContent(
                targetState = current,
                transitionSpec = {
                    (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 3 } + fadeOut())
                },
                label = "banner slide"
            ) { index ->
                Column(verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxSize()) {
                    Text(banners[index].first, color = WallpaperColors.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        banners[index].second,
                        color = WallpaperColors.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.caption
                    )
                }
            }
        }
    }
}

@Composable
internal fun CategoryChips(selectedKind: MediaKind?, onSelected: (MediaKind?) -> Unit) {
    val categories = listOf("All" to null, "Images" to MediaKind.IMAGE, "Videos" to MediaKind.VIDEO)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        categories.forEach { (label, kind) ->
            val selected = selectedKind == kind
            val color by animateColorAsState(
                if (selected) WallpaperColors.SkyBlue else WallpaperColors.White,
                label = "category chip"
            )
            val interaction = remember { MutableInteractionSource() }
            Surface(
                color = color,
                shape = CircleShape,
                elevation = if (selected) WallpaperShapes.SelectedChipElevation.dp
                else WallpaperShapes.DefaultChipElevation.dp,
                modifier = Modifier
                    .pressScale(interaction)
                    .clickable(interactionSource = interaction, indication = null) { onSelected(kind) }
            ) {
                Text(
                    label,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                    color = if (selected) WallpaperColors.White else WallpaperColors.Ink,
                    style = MaterialTheme.typography.caption,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}
