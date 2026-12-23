// Shows the app's small set of user-facing preferences without introducing a dark theme.
// Video audio is muted by default and the gallery permission can be requested again from here.
package com.veerji8577.wallpaperchange.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Surface
import androidx.compose.material.Switch
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.veerji8577.wallpaperchange.ui.theme.WallpaperColors
import com.veerji8577.wallpaperchange.ui.theme.WallpaperShapes

@Composable
fun SettingsScreen(
    audioEnabled: Boolean,
    onAudioChanged: (Boolean) -> Unit,
    imagePermission: Boolean,
    videoPermission: Boolean,
    onRequestGalleryPermission: () -> Unit,
    onTabSelected: (MainTab) -> Unit
) {
    Scaffold(
        backgroundColor = WallpaperColors.White,
        contentWindowInsets = WindowInsets.systemBars,
        bottomBar = { FloatingTabBar(MainTab.SETTINGS, onTabSelected) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(WallpaperColors.Mist, WallpaperColors.White)))
                .padding(padding)
                .padding(22.dp)
        ) {
            Spacer(Modifier.height(24.dp))
            Text("Settings", style = MaterialTheme.typography.h5, fontWeight = FontWeight.Bold)
            Text("Apne wallpaper experience ko manage karein.", color = WallpaperColors.Muted)
            Spacer(Modifier.height(24.dp))
            Surface(
                shape = RoundedCornerShape(WallpaperShapes.CardRadius.dp),
                elevation = WallpaperShapes.CardElevation.dp,
                color = WallpaperColors.White
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Video wallpaper sound", fontWeight = FontWeight.Bold)
                        Text(
                            if (audioEnabled) "Audio on" else "Muted by default",
                            style = MaterialTheme.typography.caption,
                            color = WallpaperColors.Muted
                        )
                    }
                    Switch(checked = audioEnabled, onCheckedChange = onAudioChanged)
                }
            }
            Spacer(Modifier.height(14.dp))
            Surface(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onRequestGalleryPermission),
                shape = RoundedCornerShape(WallpaperShapes.CardRadius.dp),
                elevation = WallpaperShapes.CardElevation.dp,
                color = WallpaperColors.White
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("Gallery access", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (imagePermission && videoPermission) "Photos and videos are available."
                        else "Tap to allow access to gallery media.",
                        style = MaterialTheme.typography.caption,
                        color = WallpaperColors.Muted
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("Daily reminder", fontWeight = FontWeight.Bold)
            Text(
                "“Aaj ka wallpaper set karo” roz ek baar aayega. Android par notification permission aur system settings se notifications allow honi chahiye.",
                color = WallpaperColors.Muted,
                style = MaterialTheme.typography.body2
            )
        }
    }
}
