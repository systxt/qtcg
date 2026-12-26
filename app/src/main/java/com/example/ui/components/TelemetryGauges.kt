package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardRarity
import com.example.ui.theme.BrightRed
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.DeepRed
import com.example.ui.theme.RacingRed
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextWhite
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RarityBadge(
    rarity: CardRarity,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(rarity.color.copy(alpha = 0.12f))
            .border(1.dp, rarity.color.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row {
            repeat(rarity.foilStars) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = rarity.color,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
        Text(
            text = rarity.title.uppercase(),
            color = rarity.color,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
fun StatProgressBar(
    label: String,
    value: String,
    progress: Float,
    barColor: Color = RacingRed,
    comparedValue: String? = null,
    delta: Float? = null,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550),
        label = "stat_progress"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextGray,
                fontWeight = FontWeight.Normal
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextWhite,
                    fontFamily = FontFamily.Monospace
                )

                if (comparedValue != null && delta != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "vs $comparedValue",
                        fontSize = 11.sp,
                        color = Color(0xFF71717A)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    val deltaColor = if (delta >= 0) RacingRed else Color(0xFF71717A)
                    val deltaPrefix = if (delta >= 0) "+" else ""
                    Text(
                        text = "($deltaPrefix${"%.1f".format(delta)})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = deltaColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color(0xFF1A1A22))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(DeepRed, barColor)
                        )
                    )
            )
        }
    }
}

@Composable
fun TachometerDial(
    rating: Int,
    maxRating: Int = 999,
    sizeDp: Int = 140,
    accentColor: Color = RacingRed,
    modifier: Modifier = Modifier
) {
    val animatedRating by animateFloatAsState(
        targetValue = rating.toFloat(),
        animationSpec = tween(700),
        label = "rating_anim"
    )

    Box(
        modifier = modifier.size(sizeDp.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size((sizeDp - 8).dp)) {
            val strokeWidth = 10.dp.toPx()
            val arcSize = size.width - strokeWidth
            val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

            // Background arc (135 degrees to 405 degrees -> 270 deg span)
            drawArc(
                color = Color(0xFF1B1B24),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(arcSize, arcSize),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Value arc
            val fraction = (animatedRating / maxRating).coerceIn(0f, 1f)
            val sweep = 270f * fraction

            drawArc(
                brush = Brush.sweepGradient(
                    0.0f to DeepRed,
                    0.5f to CrimsonRed,
                    1.0f to accentColor
                ),
                startAngle = 135f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = Size(arcSize, arcSize),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Subtle redline tick mark
            val redlineAngle = Math.toRadians((135 + 270 * 0.85).toDouble())
            val centerX = size.width / 2
            val centerY = size.height / 2
            val outerRadius = arcSize / 2
            val innerRadius = outerRadius - strokeWidth

            val startX = centerX + (innerRadius * cos(redlineAngle)).toFloat()
            val startY = centerY + (innerRadius * sin(redlineAngle)).toFloat()
            val endX = centerX + (outerRadius * cos(redlineAngle)).toFloat()
            val endY = centerY + (outerRadius * sin(redlineAngle)).toFloat()

            drawLine(
                color = Color(0x99FFFFFF),
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = 2.dp.toPx()
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${animatedRating.toInt()}",
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                color = Color.White
            )
            Text(
                text = "INDEX",
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.2.sp,
                color = TextGray
            )
        }
    }
}
