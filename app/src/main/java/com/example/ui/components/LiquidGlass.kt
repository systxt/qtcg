package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PitchDark
import com.example.ui.theme.RacingRed

/**
 * Ambient Liquid Substrate:
 * Paints a pitch-dark substrate with subtle diffused liquid radial gradients (crimson, deep ruby,
 * and obsidian glass) that allow translucent liquid glass surfaces above to refract and glow subtly.
 */
@Composable
fun LiquidBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PitchDark)
            .drawBehind {
                // Subtle ambient crimson warmth top-right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x14991B1B),
                            Color(0x07DC2626),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.92f, size.height * 0.08f),
                        radius = size.width * 0.85f
                    )
                )

                // Soft slate-ruby depth mid-left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x0E3B0714),
                            Color(0x05EF4444),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.06f, size.height * 0.48f),
                        radius = size.width * 0.75f
                    )
                )

                // Faint bottom ambient glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x107F1D1D),
                            Color(0x04EF4444),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.94f),
                        radius = size.width * 0.9f
                    )
                )
            },
        content = content
    )
}

/**
 * Liquid Glass Container:
 * Restrained translucent frosted glass panel with hairline border and subtle top gleam.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    tintColor: Color = Color(0x1414141E),
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    accentBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val effectiveTint = backgroundColor ?: tintColor
    val borderBrush = if (borderColor != null) {
        Brush.linearGradient(
            listOf(
                Color(0x1CFFFFFF),
                borderColor.copy(alpha = 0.38f),
                Color(0x0AFFFFFF)
            )
        )
    } else if (accentBorder) {
        Brush.linearGradient(
            listOf(
                Color(0x28EF4444),
                Color(0x14FFFFFF),
                Color(0x14EF4444),
                Color(0x08FFFFFF)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(0x18FFFFFF),
                Color(0x0CFFFFFF),
                Color(0x0AFFFFFF)
            )
        )
    }

    val glassBackground = Brush.verticalGradient(
        listOf(
            Color(0x0CFFFFFF),
            effectiveTint,
            effectiveTint
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(glassBackground)
            .border(1.dp, borderBrush, shape)
            .drawBehind {
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color(0x1AFFFFFF),
                            Color.Transparent
                        )
                    ),
                    start = Offset(size.width * 0.18f, 1f),
                    end = Offset(size.width * 0.82f, 1f),
                    strokeWidth = 1.0f
                )
            }
            .then(
                if (onClick != null) Modifier.clickable { onClick() } else Modifier
            ),
        content = content
    )
}

/**
 * Liquid Glass Pill:
 * Subtle translucent pill badge for tiers, tabs, and filters.
 */
@Composable
fun LiquidGlassPill(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = RacingRed,
    enabled: Boolean = true
) {
    val backgroundBrush = if (isSelected) {
        Brush.verticalGradient(
            listOf(
                activeColor.copy(alpha = 0.22f),
                activeColor.copy(alpha = 0.12f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0x0CFFFFFF),
                Color(0x08101018)
            )
        )
    }

    val borderBrush = if (isSelected) {
        Brush.linearGradient(
            listOf(
                Color(0x28FFFFFF),
                activeColor.copy(alpha = 0.55f),
                Color(0x14FFFFFF)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(0x14FFFFFF),
                Color(0x08FFFFFF)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundBrush)
            .border(1.dp, borderBrush, RoundedCornerShape(50))
            .clickable(enabled = enabled) { onClick() }
            .drawBehind {
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            if (isSelected) Color(0x30FFFFFF) else Color(0x14FFFFFF),
                            Color.Transparent
                        )
                    ),
                    start = Offset(size.width * 0.22f, 1f),
                    end = Offset(size.width * 0.78f, 1f),
                    strokeWidth = 1.0f
                )
            }
            .padding(horizontal = 13.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.SemiBold else androidx.compose.ui.text.font.FontWeight.Normal,
            color = when {
                !enabled -> Color(0x55A1A1AA)
                isSelected -> Color.White
                else -> Color(0xFFA1A1AA)
            }
        )
    }
}
