package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardInventoryStatus
import com.example.model.UserCard
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.LegendaryGold
import com.example.ui.theme.RacingRed
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun HolographicCardView(
    userCard: UserCard,
    modifier: Modifier = Modifier,
    isInteractive: Boolean = true,
    showFlipHint: Boolean = true
) {
    var isFlipped by remember { mutableStateOf(false) }
    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }

    val animatedRotationY by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "card_flip"
    )

    val animatedTiltX by animateFloatAsState(
        targetValue = tiltX,
        animationSpec = tween(120),
        label = "tilt_x"
    )
    val animatedTiltY by animateFloatAsState(
        targetValue = tiltY,
        animationSpec = tween(120),
        label = "tilt_y"
    )

    val car = userCard.carModel
    val rarityColor = car.rarity.color
    val accentColor = remember(car.accentHex) {
        try {
            Color(android.graphics.Color.parseColor(car.accentHex))
        } catch (_: Exception) {
            RacingRed
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.68f)
            .graphicsLayer {
                rotationY = animatedRotationY + animatedTiltY
                rotationX = -animatedTiltX
                cameraDistance = 16 * density
            }
            .then(
                if (isInteractive) {
                    Modifier
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = {
                                    tiltX = 0f
                                    tiltY = 0f
                                },
                                onDragCancel = {
                                    tiltX = 0f
                                    tiltY = 0f
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    tiltY = (tiltY + dragAmount.x * 0.12f).coerceIn(-18f, 18f)
                                    tiltX = (tiltX + dragAmount.y * 0.12f).coerceIn(-18f, 18f)
                                }
                            )
                        }
                        .clickable { isFlipped = !isFlipped }
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        if (animatedRotationY <= 90f) {
            CardFront(
                userCard = userCard,
                accentColor = accentColor,
                rarityColor = rarityColor,
                tiltX = animatedTiltX,
                tiltY = animatedTiltY
            )
        } else {
            Box(modifier = Modifier.graphicsLayer { rotationY = 180f }) {
                CardBack(
                    userCard = userCard,
                    accentColor = accentColor,
                    rarityColor = rarityColor
                )
            }
        }

        if (showFlipHint && isInteractive) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xB80A0A0E))
                    .border(1.dp, Color(0x1EFFFFFF), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.RotateRight,
                    contentDescription = "Flip",
                    tint = RacingRed,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isFlipped) "Front" else "QR Back",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextWhite
                )
            }
        }
    }
}

@Composable
private fun CardFront(
    userCard: UserCard,
    accentColor: Color,
    rarityColor: Color,
    tiltX: Float,
    tiltY: Float
) {
    val car = userCard.carModel

    Card(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xE8161620),
                            Color(0xEE101018),
                            Color(0xF50A0A10)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color(0x28FFFFFF),
                            accentColor.copy(alpha = 0.45f),
                            rarityColor.copy(alpha = 0.35f),
                            Color(0x14FFFFFF)
                        )
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
                .drawBehind {
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                Color(0x26FFFFFF),
                                Color(0x1AEF4444),
                                Color.Transparent
                            )
                        ),
                        start = Offset(size.width * 0.15f, 1.5f),
                        end = Offset(size.width * 0.85f, 1.5f),
                        strokeWidth = 1.5f
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val shimmerX = size.width * (0.5f + (tiltY / 30f))
                val shimmerY = size.height * (0.5f + (tiltX / 30f))
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.08f),
                            RacingRed.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(shimmerX, shimmerY),
                        radius = size.width * 0.85f
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = car.make,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = RacingRed
                        )
                        Text(
                            text = car.model,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextWhite
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x12FFFFFF))
                            .border(1.dp, Color(0x20FFFFFF), RoundedCornerShape(8.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = RacingRed,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${userCard.performanceRating}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x0AFFFFFF))
                        .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(RacingRed.copy(alpha = 0.1f))
                                .border(1.dp, RacingRed.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FlashOn,
                                contentDescription = "Vehicle Art",
                                tint = RacingRed,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "${car.year} • ${car.engineType}",
                            fontSize = 11.sp,
                            color = TextGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = car.drivetrain,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextGray,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0x14FFFFFF))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    if (userCard.upgradeStage > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0x28EF4444))
                                .border(1.dp, Color(0x55EF4444), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Stage ${userCard.upgradeStage}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextWhite
                            )
                        }
                    }

                    if (userCard.status == CardInventoryStatus.UNVAULTED_FOR_SALE) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(LegendaryGold.copy(alpha = 0.16f))
                                .border(1.dp, LegendaryGold.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Unvaulted",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = LegendaryGold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MiniStatTile(
                        label = "Power",
                        value = "${userCard.currentHp} HP",
                        modifier = Modifier.weight(1f),
                        color = if (userCard.currentHp > car.baseHp) RacingRed else TextWhite
                    )
                    MiniStatTile(
                        label = "Top Speed",
                        value = "${userCard.currentTopSpeedMph} MPH",
                        modifier = Modifier.weight(1f),
                        color = if (userCard.currentTopSpeedMph > car.topSpeedMph) RacingRed else TextWhite
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MiniStatTile(
                        label = "0-60 MPH",
                        value = "${"%.2f".format(userCard.currentZeroToSixtySec)}s",
                        modifier = Modifier.weight(1f),
                        color = if (userCard.currentZeroToSixtySec < car.zeroToSixtySec) RacingRed else TextWhite
                    )
                    MiniStatTile(
                        label = "Lateral",
                        value = "${"%.2f".format(userCard.currentHandlingG)} G",
                        modifier = Modifier.weight(1f),
                        color = if (userCard.currentHandlingG > car.handlingG) RacingRed else TextWhite
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RarityBadge(rarity = car.rarity)

                    Text(
                        text = userCard.serialNumber,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextGray
                    )
                }
            }
        }
    }
}

@Composable
private fun CardBack(
    userCard: UserCard,
    accentColor: Color,
    rarityColor: Color
) {
    val car = userCard.carModel

    Card(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xE814141D),
                            Color(0xEE0E0E15),
                            Color(0xF509090E)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color(0x26FFFFFF),
                            accentColor.copy(alpha = 0.4f),
                            rarityColor.copy(alpha = 0.3f),
                            Color(0x14FFFFFF)
                        )
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "QuantumTCG Provenance",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = RacingRed
                    )

                    Text(
                        text = car.serialPrefix,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextGray
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val qrPayload = if (userCard.status == CardInventoryStatus.UNVAULTED_FOR_SALE) {
                        userCard.tradeTransferQrPayload
                    } else {
                        userCard.physicalQrPayload
                    }

                    QrCodeImage(
                        payload = qrPayload,
                        size = 148.dp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (userCard.status == CardInventoryStatus.UNVAULTED_FOR_SALE) "Trade Transfer Token" else "Physical Card QR",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (userCard.status == CardInventoryStatus.UNVAULTED_FOR_SALE) RacingRed else TextGray
                    )

                    Text(
                        text = userCard.serialNumber,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextWhite
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x0BFFFFFF))
                        .border(1.dp, Color(0x16FFFFFF), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Column {
                        Text(
                            text = "Registered",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = RacingRed
                        )
                        Text(
                            text = userCard.formattedScanDate,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    BackSpecRow(label = "Engine", value = car.engineType)
                    BackSpecRow(label = "Drivetrain", value = car.drivetrain)
                    BackSpecRow(label = "Weight", value = "${car.weightLbs} lbs")
                    BackSpecRow(label = "Est. Value", value = "$${car.baseMarketValueUsd.toInt()} USD")
                }
            }
        }
    }
}

@Composable
private fun BackSpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 10.sp, color = TextMuted)
        Text(text = value, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = TextGray)
    }
}

@Composable
private fun MiniStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    color: Color = Color.White
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0x0BFFFFFF))
            .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(10.dp))
            .padding(horizontal = 9.dp, vertical = 6.dp)
    ) {
        Column {
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                color = TextMuted
            )
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                color = color
            )
        }
    }
}

