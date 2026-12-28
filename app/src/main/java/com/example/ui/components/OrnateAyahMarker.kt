package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.QuranCatalog
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary

/**
 * Symmetric vector-drawn classic Mushaf ayah marker: ﴿١﴾.
 * Draws both ornate opening (right) and closing (left) parentheses with Canvas so they are
 * guaranteed symmetric, crisp, and never clipped by font metrics or BiDi reordering.
 */
fun buildAyahMarkerInlineContent(
    ayahNumber: Int,
    arabicFontSizeSp: Int,
    isBookmarked: Boolean,
    isPassed: Boolean
): InlineTextContent {
    val digits = QuranCatalog.toArabicIndic(ayahNumber)
    val digitCount = digits.length
    val widthFactor = when {
        digitCount >= 3 -> 2.02f
        digitCount == 2 -> 1.62f
        else -> 1.24f
    }
    val markerFontSize = (arabicFontSizeSp * 0.66f).sp

    return InlineTextContent(
        placeholder = Placeholder(
            width = (arabicFontSizeSp * widthFactor).sp,
            height = (arabicFontSizeSp * 1.18f).sp,
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
        )
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (isBookmarked) {
                            Modifier
                                .clip(RoundedCornerShape(50))
                                .background(EmeraldContainer)
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                OrnateParenthesesCanvas(
                    color = EmeraldPrimary,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = digits,
                    fontFamily = AmiriArabic,
                    fontSize = markerFontSize,
                    fontWeight = if (isBookmarked || isPassed) FontWeight.Bold else FontWeight.Normal,
                    color = EmeraldPrimary,
                    maxLines = 1,
                    softWrap = false,
                    style = TextStyle(
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun OrnateParenthesesCanvas(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val padX = w * 0.05f
        val topY = h * 0.14f
        val botY = h * 0.86f
        val span = botY - topY
        val cy = h * 0.5f
        val bw = (h * 0.25f).coerceAtMost(w * 0.24f)
        val thickness = bw * 0.42f

        // Left ornate closing parenthesis: (
        val leftPath = Path().apply {
            val tipX = padX + bw
            moveTo(tipX, topY)
            cubicTo(
                padX + bw * 0.46f, topY + span * 0.10f,
                padX, cy - span * 0.26f,
                padX, cy
            )
            cubicTo(
                padX, cy + span * 0.26f,
                padX + bw * 0.46f, botY - span * 0.10f,
                tipX, botY
            )
            cubicTo(
                padX + bw * 0.66f, botY - span * 0.14f,
                padX + thickness, cy + span * 0.23f,
                padX + thickness, cy
            )
            cubicTo(
                padX + thickness, cy - span * 0.23f,
                padX + bw * 0.66f, topY + span * 0.14f,
                tipX, topY
            )
            close()
        }

        // Right ornate opening parenthesis: ) — exact horizontal mirror
        val rightPath = Path().apply {
            val outerX = w - padX
            val tipX = w - (padX + bw)
            val innerMidX = w - (padX + thickness)
            moveTo(tipX, topY)
            cubicTo(
                w - (padX + bw * 0.46f), topY + span * 0.10f,
                outerX, cy - span * 0.26f,
                outerX, cy
            )
            cubicTo(
                outerX, cy + span * 0.26f,
                w - (padX + bw * 0.46f), botY - span * 0.10f,
                tipX, botY
            )
            cubicTo(
                w - (padX + bw * 0.66f), botY - span * 0.14f,
                innerMidX, cy + span * 0.23f,
                innerMidX, cy
            )
            cubicTo(
                innerMidX, cy - span * 0.23f,
                w - (padX + bw * 0.66f), topY + span * 0.14f,
                tipX, topY
            )
            close()
        }

        drawPath(path = leftPath, color = color)
        drawPath(path = rightPath, color = color)
    }
}
