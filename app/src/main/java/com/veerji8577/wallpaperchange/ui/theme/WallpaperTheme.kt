// Centralizes the app's light color palette, typography, rounded corners, and shadows.
// Poppins is bundled locally so the interface does not depend on network font loading.
package com.veerji8577.wallpaperchange.ui.theme

import androidx.compose.material.MaterialTheme
import androidx.compose.material.Typography
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.veerji8577.wallpaperchange.R

object WallpaperColors {
    val SkyBlue = Color(0xFF29B6F6)
    val DeepBlue = Color(0xFF0288D1)
    val Ink = Color(0xFF263238)
    val Muted = Color(0xFF78909C)
    val Mist = Color(0xFFE1F5FE)
    val SoftBlueGrey = Color(0xFFEFF5F8)
    val White = Color(0xFFFFFFFF)
    val Black = Color(0xFF000000)
    val Transparent = Color.Transparent
    val Error = Color(0xFFB3261E)
    val ErrorSoft = Color(0xFFFFCDD2)
}

object WallpaperShapes {
    const val CardRadius = 24
    const val ButtonRadius = 24
    const val PreviewSheetRadius = 24
    const val CardElevation = 8
    const val PreviewSheetElevation = 12
    const val FloatingBarElevation = 14
    const val IconButtonElevation = 4
    const val PrimaryButtonElevation = 5
    const val SelectedChipElevation = 2
    const val DefaultChipElevation = 1
}

private val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

private val LightPalette = lightColors(
    primary = WallpaperColors.SkyBlue,
    primaryVariant = WallpaperColors.DeepBlue,
    secondary = WallpaperColors.DeepBlue,
    background = WallpaperColors.White,
    surface = WallpaperColors.White,
    onPrimary = WallpaperColors.White,
    onSecondary = WallpaperColors.White,
    onBackground = WallpaperColors.Ink,
    onSurface = WallpaperColors.Ink,
    error = WallpaperColors.Error
)

@Composable
fun WallpaperChangeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = LightPalette,
        typography = Typography(defaultFontFamily = Poppins),
        content = content
    )
}
