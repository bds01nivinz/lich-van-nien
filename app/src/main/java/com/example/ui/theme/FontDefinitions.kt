package com.example.ui.theme

import android.graphics.Typeface
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.preferences.AppFontChoice
import com.example.data.preferences.ThemeConfig
import java.io.File

object FontDefinitions {
    val BookerlamFamily = FontFamily(
        Font(R.font.lora, FontWeight.Light),
        Font(R.font.lora, FontWeight.Normal),
        Font(R.font.lora, FontWeight.Medium),
        Font(R.font.lora, FontWeight.SemiBold),
        Font(R.font.lora, FontWeight.Bold)
    )

    val BookerlyFamily = FontFamily(
        Font(R.font.literata, FontWeight.Light),
        Font(R.font.literata, FontWeight.Normal),
        Font(R.font.literata, FontWeight.Medium),
        Font(R.font.literata, FontWeight.SemiBold),
        Font(R.font.literata, FontWeight.Bold)
    )

    val BookerlamSansFamily = FontFamily(
        Font(R.font.be_vietnam_pro, FontWeight.Light),
        Font(R.font.be_vietnam_pro, FontWeight.Normal),
        Font(R.font.be_vietnam_pro, FontWeight.Medium),
        Font(R.font.be_vietnam_pro, FontWeight.SemiBold),
        Font(R.font.be_vietnam_pro, FontWeight.Bold)
    )

    private var cachedCustomPath: String? = null
    private var cachedCustomFamily: FontFamily? = null

    fun customFontFamilyFromPath(path: String?): FontFamily? {
        if (path.isNullOrBlank()) return null
        if (path == cachedCustomPath && cachedCustomFamily != null) {
            return cachedCustomFamily
        }
        val file = File(path)
        if (!file.exists()) return null
        return runCatching {
            val typeface = Typeface.createFromFile(file)
            FontFamily(typeface).also {
                cachedCustomPath = path
                cachedCustomFamily = it
            }
        }.getOrNull()
    }

    fun fontFamilyFor(choice: AppFontChoice, customFontPath: String? = null): FontFamily = when (choice) {
        AppFontChoice.BOOKERLAM -> BookerlamFamily
        AppFontChoice.BOOKERLY -> BookerlyFamily
        AppFontChoice.BOOKERLAM_SANS -> BookerlamSansFamily
        AppFontChoice.SYSTEM_SANS -> FontFamily.SansSerif
        AppFontChoice.SYSTEM_SERIF -> FontFamily.Serif
        AppFontChoice.SYSTEM_MONO -> FontFamily.Monospace
        AppFontChoice.CUSTOM_FILE -> customFontFamilyFromPath(customFontPath) ?: BookerlamSansFamily
    }

    fun bodyWeightFor(level: Int): FontWeight = when (level) {
        0 -> FontWeight.Light
        2 -> FontWeight.SemiBold
        else -> FontWeight.Normal
    }

    fun headingWeightFor(level: Int): FontWeight = when (level) {
        0 -> FontWeight.Normal
        2 -> FontWeight.Bold
        else -> FontWeight.SemiBold
    }

    fun clockWeightFor(level: Int): FontWeight = when (level) {
        0 -> FontWeight.Normal
        2 -> FontWeight.Bold
        else -> FontWeight.SemiBold
    }

    fun buildTypography(config: ThemeConfig): Typography {
        val clockFamily = fontFamilyFor(config.clockFont, config.customFontPath)
        val headingFamily = fontFamilyFor(config.headingFont, config.customFontPath)
        val bodyFamily = fontFamilyFor(config.bodyFont, config.customFontPath)
        val scale = config.fontSizeScale.coerceIn(0.85f, 1.30f)
        val ls = config.letterSpacingSp.coerceIn(-0.5f, 2.0f)
        val bodyWeight = bodyWeightFor(config.fontWeightLevel)
        val headingWeight = headingWeightFor(config.fontWeightLevel)
        val clockWeight = clockWeightFor(config.fontWeightLevel)

        return Typography(
            displayLarge = TextStyle(
                fontFamily = clockFamily,
                fontWeight = clockWeight,
                fontSize = (46f * scale).sp,
                lineHeight = (52f * scale).sp,
                letterSpacing = (ls - 0.5f).sp
            ),
            displayMedium = TextStyle(
                fontFamily = clockFamily,
                fontWeight = clockWeight,
                fontSize = (36f * scale).sp,
                lineHeight = (42f * scale).sp,
                letterSpacing = ls.sp
            ),
            headlineLarge = TextStyle(
                fontFamily = headingFamily,
                fontWeight = headingWeight,
                fontSize = (28f * scale).sp,
                lineHeight = (34f * scale).sp,
                letterSpacing = ls.sp
            ),
            headlineMedium = TextStyle(
                fontFamily = headingFamily,
                fontWeight = headingWeight,
                fontSize = (22f * scale).sp,
                lineHeight = (28f * scale).sp,
                letterSpacing = ls.sp
            ),
            titleLarge = TextStyle(
                fontFamily = headingFamily,
                fontWeight = headingWeight,
                fontSize = (18f * scale).sp,
                lineHeight = (24f * scale).sp,
                letterSpacing = ls.sp
            ),
            titleMedium = TextStyle(
                fontFamily = headingFamily,
                fontWeight = headingWeight,
                fontSize = (16f * scale).sp,
                lineHeight = (22f * scale).sp,
                letterSpacing = (ls + 0.1f).sp
            ),
            bodyLarge = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = bodyWeight,
                fontSize = (15f * scale).sp,
                lineHeight = (22f * scale).sp,
                letterSpacing = (ls + 0.15f).sp
            ),
            bodyMedium = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = bodyWeight,
                fontSize = (13.5f * scale).sp,
                lineHeight = (19f * scale).sp,
                letterSpacing = (ls + 0.15f).sp
            ),
            labelLarge = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = headingWeight,
                fontSize = (13f * scale).sp,
                lineHeight = (18f * scale).sp,
                letterSpacing = (ls + 0.2f).sp
            ),
            labelMedium = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = bodyWeight,
                fontSize = (11.5f * scale).sp,
                lineHeight = (16f * scale).sp,
                letterSpacing = (ls + 0.25f).sp
            ),
            labelSmall = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = bodyWeight,
                fontSize = (10.5f * scale).sp,
                lineHeight = (14f * scale).sp,
                letterSpacing = (ls + 0.3f).sp
            )
        )
    }

    fun weightForElementLevel(level: Int?): FontWeight? = when (level) {
        0 -> FontWeight.Light
        1 -> FontWeight.Normal
        2 -> FontWeight.Medium
        3 -> FontWeight.Bold
        4 -> FontWeight.ExtraBold
        else -> null
    }

    fun resolveTextStyle(
        baseStyle: TextStyle,
        elementStyle: com.example.data.preferences.ElementTextStyle,
        customFontPath: String? = null,
        maxScale: Float = 1.65f
    ): TextStyle {
        val resolvedFont = elementStyle.fontChoice?.let {
            fontFamilyFor(it, customFontPath)
        } ?: baseStyle.fontFamily
        val resolvedWeight = weightForElementLevel(elementStyle.weightLevel) ?: baseStyle.fontWeight
        val scale = elementStyle.sizeScale.coerceIn(0.70f, maxScale)
        val resolvedFontSize = if (baseStyle.fontSize.isSp) {
            (baseStyle.fontSize.value * scale).sp
        } else {
            baseStyle.fontSize
        }
        val resolvedLineHeight = if (baseStyle.lineHeight.isSp) {
            (baseStyle.lineHeight.value * scale).sp
        } else {
            baseStyle.lineHeight
        }
        val resolvedFontStyle = if (elementStyle.isItalic) {
            androidx.compose.ui.text.font.FontStyle.Italic
        } else {
            androidx.compose.ui.text.font.FontStyle.Normal
        }
        return baseStyle.copy(
            fontFamily = resolvedFont,
            fontWeight = resolvedWeight,
            fontSize = resolvedFontSize,
            lineHeight = resolvedLineHeight,
            fontStyle = resolvedFontStyle
        )
    }

    fun resolveColor(
        elementStyle: com.example.data.preferences.ElementTextStyle,
        defaultColor: androidx.compose.ui.graphics.Color
    ): androidx.compose.ui.graphics.Color =
        elementStyle.colorArgb?.let { androidx.compose.ui.graphics.Color(it) } ?: defaultColor
}
