// Contains the app's four-item floating bottom bar and reusable gradient action button.
// Navigation selection and button presses share the subtle scale and moving-indicator animations.
package com.veerji8577.wallpaperchange.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.veerji8577.wallpaperchange.ui.components.pressScale
import com.veerji8577.wallpaperchange.ui.theme.WallpaperColors
import com.veerji8577.wallpaperchange.ui.theme.WallpaperShapes

@Composable
internal fun FloatingTabBar(selectedTab: MainTab, onSelected: (MainTab) -> Unit) {
    val tabs = listOf(
        MainTab.HOME to Icons.Rounded.Home,
        MainTab.IMAGES to Icons.Rounded.Image,
        MainTab.VIDEOS to Icons.Rounded.Videocam,
        MainTab.SETTINGS to Icons.Rounded.Settings
    )
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 10.dp),
        color = WallpaperColors.White,
        shape = CircleShape,
        elevation = WallpaperShapes.FloatingBarElevation.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { (tab, icon) ->
                val active = tab == selectedTab
                val interaction = remember { MutableInteractionSource() }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .pressScale(interaction)
                        .clickable(interactionSource = interaction, indication = null) { onSelected(tab) }
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Icon(
                        icon,
                        contentDescription = tab.name,
                        tint = if (active) WallpaperColors.DeepBlue else WallpaperColors.Muted,
                        modifier = Modifier.size(23.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    val dotWidth by animateDpAsState(
                        targetValue = if (active) 14.dp else 0.dp,
                        label = "tab indicator"
                    )
                    Box(
                        Modifier.width(dotWidth).height(4.dp).background(WallpaperColors.SkyBlue, CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
internal fun BlueActionButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        shape = RoundedCornerShape(WallpaperShapes.ButtonRadius.dp),
        color = WallpaperColors.DeepBlue,
        elevation = WallpaperShapes.PrimaryButtonElevation.dp
    ) {
        Box(
            Modifier.background(
                Brush.horizontalGradient(listOf(WallpaperColors.SkyBlue, WallpaperColors.DeepBlue))
            ).padding(horizontal = 24.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(label, color = WallpaperColors.White, fontWeight = FontWeight.Bold)
        }
    }
}
