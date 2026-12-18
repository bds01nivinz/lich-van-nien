package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.data.preferences.BackgroundSource
import com.example.data.preferences.ThemeConfig
import com.example.ui.theme.LocalThemeConfig
import com.example.ui.theme.ThemePresets
import java.io.File

@Composable
fun ThemedBackdrop(
    modifier: Modifier = Modifier,
    overrideConfig: ThemeConfig? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val config = overrideConfig ?: LocalThemeConfig.current
    val baseBg = Color(config.surfaceBackgroundArgb)
    val accent = Color(config.accentColorArgb)

    val drawableRes = when (config.backgroundSource) {
        BackgroundSource.THEME_DEFAULT -> ThemePresets.drawableForWallpaperId(config.builtinWallpaperId)
        BackgroundSource.BUILTIN_WALLPAPER -> ThemePresets.drawableForWallpaperId(config.builtinWallpaperId)
        BackgroundSource.CUSTOM_GALLERY -> null
    }

    val customFile = if (
        config.backgroundSource == BackgroundSource.CUSTOM_GALLERY &&
        !config.customImagePath.isNullOrBlank()
    ) {
        File(config.customImagePath).takeIf { it.exists() }
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        baseBg,
                        baseBg.copy(alpha = 0.94f),
                        accent.copy(alpha = 0.14f)
                    )
                )
            )
    ) {
        if (customFile != null) {
            AsyncImage(
                model = customFile,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else if (drawableRes != null) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            // Subtle Vietnamese geometric paper-craft rings for solid/minimal theme
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerTop = Offset(size.width * 0.85f, size.height * 0.14f)
                val centerBottom = Offset(size.width * 0.12f, size.height * 0.82f)
                drawCircle(
                    color = accent.copy(alpha = 0.08f),
                    radius = size.minDimension * 0.42f,
                    center = centerTop,
                    style = Stroke(width = 3f)
                )
                drawCircle(
                    color = accent.copy(alpha = 0.05f),
                    radius = size.minDimension * 0.56f,
                    center = centerTop,
                    style = Stroke(width = 2f)
                )
                drawCircle(
                    color = accent.copy(alpha = 0.06f),
                    radius = size.minDimension * 0.35f,
                    center = centerBottom,
                    style = Stroke(width = 2.5f)
                )
            }
        }

        val dimColor = if (config.isDarkPalette) Color.Black else Color.White
        if (config.backgroundDimAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(dimColor.copy(alpha = config.backgroundDimAlpha.coerceIn(0f, 0.85f)))
            )
        }

        content()
    }
}
