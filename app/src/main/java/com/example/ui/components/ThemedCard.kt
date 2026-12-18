package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.preferences.CardFrameStyle
import com.example.data.preferences.ThemeConfig
import com.example.ui.theme.LocalThemeConfig

@Composable
fun ThemedCard(
    modifier: Modifier = Modifier,
    overrideConfig: ThemeConfig? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    cornerRadius: Dp = 20.dp,
    highlightBorder: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val config = overrideConfig ?: LocalThemeConfig.current
    val baseCardColor = Color(config.cardColorArgb)
    val accent = Color(config.accentColorArgb)
    val opacity = config.cardOpacity.coerceIn(0.25f, 1.0f)

    val border: BorderStroke? = when (config.cardFrameStyle) {
        CardFrameStyle.GLASS_ROUNDED -> BorderStroke(
            width = if (highlightBorder) 1.5.dp else 0.8.dp,
            color = if (highlightBorder) accent.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.20f)
        )
        CardFrameStyle.SOFT_OUTLINED -> BorderStroke(
            width = if (highlightBorder) 1.8.dp else 1.dp,
            color = accent.copy(alpha = if (highlightBorder) 0.75f else 0.34f)
        )
        CardFrameStyle.ELEVATED_SOLID -> if (highlightBorder) {
            BorderStroke(1.5.dp, accent.copy(alpha = 0.7f))
        } else {
            BorderStroke(0.5.dp, Color(config.textColorArgb).copy(alpha = 0.12f))
        }
        CardFrameStyle.MINIMAL_BORDERLESS -> if (highlightBorder) {
            BorderStroke(1.2.dp, accent.copy(alpha = 0.55f))
        } else {
            null
        }
    }

    val shadowElevation = when (config.cardFrameStyle) {
        CardFrameStyle.ELEVATED_SOLID -> 8.dp
        CardFrameStyle.GLASS_ROUNDED -> 2.dp
        CardFrameStyle.SOFT_OUTLINED -> 1.dp
        CardFrameStyle.MINIMAL_BORDERLESS -> 0.dp
    }

    val effectiveAlpha = when (config.cardFrameStyle) {
        CardFrameStyle.ELEVATED_SOLID -> opacity.coerceAtLeast(0.88f)
        else -> opacity
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = baseCardColor.copy(alpha = effectiveAlpha),
        contentColor = Color(config.textColorArgb),
        border = border,
        shadowElevation = shadowElevation
    ) {
        Column(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}
