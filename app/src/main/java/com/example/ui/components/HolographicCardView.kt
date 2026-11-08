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
import com.example.ui.theme.DeepRed
import com.example.ui.theme.LegendaryGold
import com.example.ui.theme.PitchDark
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceBorderRed
import com.example.ui.theme.SurfaceCard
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
            .aspectRatio(0.68f) // Standard TCG trading card ratio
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
            // FRONT OF CARD
            CardFront(
                userCard = userCard,
                accentColor = accentColor,
                rarityColor = rarityColor,
                tiltX = animatedTiltX,
                tiltY = animatedTiltY
            )
        } else {
            // BACK OF CARD (Flipped)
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
                    .background(Color.Black.copy(alpha = 0.75f))
                    .border(1.dp, SurfaceBorderRed, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.RotateRight,
                    contentDescription = "Flip",
                    tint = RacingRed,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isFlipped) "FRONT" else "VIEW QR BACK",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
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
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x3828283C),
                            Color(0x8511111A),
                            Color(0x95080810)
                        )
                    )
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color(0x90FFFFFF),
                            accentColor.copy(alpha = 0.85f),
                            rarityColor.copy(alpha = 0.7f),
                            Color(0x35FFFFFF)
                        )
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
                .drawBehind {
                    // Top specular highlight gleam
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                Color(0x80FFFFFF),
                                Color(0x40EF4444),
                                Color.Transparent
                            )
                        ),
                        start = Offset(size.width * 0.15f, 1.5f),
                        end = Offset(size.width * 0.85f, 1.5f),
                        strokeWidth = 2f
                    )
                }
        ) {
            // Holographic Foil Glare Overlay based on tilt
            Canvas(modifier = Modifier.fillMaxSize()) {
                val shimmerX = size.width * (0.5f + (tiltY / 30f))
                val shimmerY = size.height * (0.5f + (tiltX / 30f))
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.18f),
                            RacingRed.copy(alpha = 0.12f),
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
                    .padding(12.dp)
            ) {
                // Header: Make, Model, Rating
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = car.make.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp,
                            color = RacingRed
                        )
                        Text(
                            text = car.model,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = TextWhite
                        )
                    }

                    // Index Rating Pill - Molded Liquid Glass Lens
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x35FFFFFF),
                                        Color(0x403B0A11),
                                        Color(0x60160608)
                                    )
                                )
                            )
                            .border(
                                1.dp,
                                Brush.linearGradient(
                                    listOf(
                                        Color(0x80FFFFFF),
                                        Color(0x20FFFFFF),
                                        RacingRed
                                    )
                                ),
                                RoundedCornerShape(10.dp)
                            )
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
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Vehicle Hero Graphic Display Canvas - Liquid Viewport
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x20FFFFFF),
                                    Color(0x2819121E),
                                    Color(0x400A0710)
                                )
                            )
                        )
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                listOf(
                                    Color(0x45FFFFFF),
                                    Color(0x15FFFFFF),
                                    Color(0x35EF4444)
                                )
                            ),
                            RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(RacingRed.copy(alpha = 0.15f))
                                .border(1.5.dp, RacingRed, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FlashOn,
                                contentDescription = "Vehicle Art",
                                tint = RacingRed,
                                modifier = Modifier.size(40.dp)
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
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(DeepRed)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    // Upgrade Stage Chip
                    if (userCard.upgradeStage > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(CrimsonRed)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "STAGE ${userCard.upgradeStage} TUNED",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    // Status Badge (if unvaulted)
                    if (userCard.status == CardInventoryStatus.UNVAULTED_FOR_SALE) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(LegendaryGold.copy(alpha = 0.25f))
                                .border(1.dp, LegendaryGold, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "UNVAULTED FOR TRADE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = LegendaryGold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Stats Telemetry Grid in Red & White
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MiniStatTile(
                        label = "POWER",
                        value = "${userCard.currentHp} HP",
                        modifier = Modifier.weight(1f),
                        color = if (userCard.currentHp > car.baseHp) RacingRed else Color.White
                    )
                    MiniStatTile(
                        label = "TOP SPEED",
                        value = "${userCard.currentTopSpeedMph} MPH",
                        modifier = Modifier.weight(1f),
                        color = if (userCard.currentTopSpeedMph > car.topSpeedMph) RacingRed else Color.White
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
                        color = if (userCard.currentZeroToSixtySec < car.zeroToSixtySec) RacingRed else Color.White
                    )
                    MiniStatTile(
                        label = "CORNERING",
                        value = "${"%.2f".format(userCard.currentHandlingG)} G",
                        modifier = Modifier.weight(1f),
                        color = if (userCard.currentHandlingG > car.handlingG) RacingRed else Color.White
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Footer: Rarity Badge and Serial Edition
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
                        fontWeight = FontWeight.Bold,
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
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x38242436),
                            Color(0x850E0E16),
                            Color(0x9508080E)
                        )
                    )
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color(0x85FFFFFF),
                            accentColor.copy(alpha = 0.75f),
                            rarityColor.copy(alpha = 0.5f),
                            Color(0x30FFFFFF)
                        )
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Header: Authenticity Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "QUANTUMTCG AUTHENTICATED",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = RacingRed
                    )

                    Text(
                        text = car.serialPrefix,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextGray
                    )
                }

                // Center: Physical QR Code Emblem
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
                        text = if (userCard.status == CardInventoryStatus.UNVAULTED_FOR_SALE) "P2P TRADE TRANSFER TOKEN" else "PHYSICAL CARD QR EMBLEM",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp,
                        color = if (userCard.status == CardInventoryStatus.UNVAULTED_FOR_SALE) RacingRed else TextGray
                    )

                    Text(
                        text = userCard.serialNumber,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                }

                // Scanned Date Log (User requirement)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF190B0E))
                        .border(1.dp, SurfaceBorderRed, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Column {
                        Text(
                            text = "AUTHENTICATED SCAN DATE",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = RacingRed,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = userCard.formattedScanDate,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Vehicle Spec Sheet Summary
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
        Text(text = value, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextGray)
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
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0x30FFFFFF),
                        Color(0x22151524),
                        Color(0x350D0D16)
                    )
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        Color(0x45FFFFFF),
                        Color(0x15FFFFFF),
                        Color(0x30EF4444)
                    )
                ),
                RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 9.dp, vertical = 6.dp)
    ) {
        Column {
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 0.5.sp
            )
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                color = color
            )
        }
    }
}
