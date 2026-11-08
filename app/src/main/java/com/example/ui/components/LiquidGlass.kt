package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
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
                // Top-right subtle liquid crimson pool
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x2E991B1B), // Soft deep red
                            Color(0x15DC2626),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.95f, size.height * 0.08f),
                        radius = size.width * 0.85f
                    )
                )

                // Mid-left subtle fluid violet-ruby refraction
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x224C0519),
                            Color(0x10EF4444),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.05f, size.height * 0.45f),
                        radius = size.width * 0.75f
                    )
                )

                // Bottom-center subtle liquid amber-red swell
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x247F1D1D),
                            Color(0x0CEF4444),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.92f),
                        radius = size.width * 0.9f
                    )
                )
            },
        content = content
    )
}

/**
 * Liquid Glass Container:
 * Translucent frosted glass panel with specular highlight rim, refractive gradient fill,
 * and top-edge specular gleam.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    tintColor: Color = Color(0x20151522),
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
                Color(0x70FFFFFF),
                borderColor,
                Color(0x30FFFFFF)
            )
        )
    } else if (accentBorder) {
        Brush.linearGradient(
            listOf(
                Color(0x80EF4444),
                Color(0x40FFFFFF),
                Color(0x35EF4444),
                Color(0x20FFFFFF)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(0x55FFFFFF),
                Color(0x18FFFFFF),
                Color(0x25EF4444),
                Color(0x12FFFFFF)
            )
        )
    }

    val glassBackground = Brush.verticalGradient(
        listOf(
            Color(0x30FFFFFF),
            effectiveTint,
            effectiveTint.copy(alpha = effectiveTint.alpha * 1.2f)
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(glassBackground)
            .border(1.dp, borderBrush, shape)
            .drawBehind {
                // Subtle top specular edge gleam (liquid reflection)
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color(0x70FFFFFF),
                            Color(0x30EF4444),
                            Color.Transparent
                        )
                    ),
                    start = Offset(size.width * 0.15f, 1f),
                    end = Offset(size.width * 0.85f, 1f),
                    strokeWidth = 1.5f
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
 * Molded glass pill badge with glossy refraction, ideal for tiers, tabs, and filters.
 */
@Composable
fun LiquidGlassPill(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = RacingRed
) {
    val backgroundBrush = if (isSelected) {
        Brush.verticalGradient(
            listOf(
                activeColor.copy(alpha = 0.95f),
                Color(0xFF991B1B)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0x26FFFFFF),
                Color(0x1F12121A)
            )
        )
    }

    val borderBrush = if (isSelected) {
        Brush.linearGradient(
            listOf(
                Color(0xCCFFFFFF),
                activeColor,
                Color(0x88FFFFFF)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(0x45FFFFFF),
                Color(0x15FFFFFF),
                Color(0x20EF4444)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundBrush)
            .border(1.dp, borderBrush, RoundedCornerShape(50))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        // Top specular gleam
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawBehind {
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                if (isSelected) Color(0x90FFFFFF) else Color(0x50FFFFFF),
                                Color.Transparent
                            )
                        ),
                        start = Offset(size.width * 0.2f, 1f),
                        end = Offset(size.width * 0.8f, 1f),
                        strokeWidth = 1.2f
                    )
                }
        )
    }
}
