package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardInventoryStatus
import com.example.model.PerformancePart
import com.example.model.UserCard
import com.example.ui.AutoTcgViewModel
import com.example.ui.components.HolographicCardView
import com.example.ui.components.LiquidBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.components.StatProgressBar
import com.example.ui.components.TachometerDial
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.LegendaryGold
import com.example.ui.theme.LiquidGlassBase
import com.example.ui.theme.LiquidGlassBorder
import com.example.ui.theme.LiquidGlassElevated
import com.example.ui.theme.LiquidGlassHighlight
import com.example.ui.theme.LiquidGlassRedBorder
import com.example.ui.theme.LiquidGlassRedTint
import com.example.ui.theme.LiquidGlassSpecular
import com.example.ui.theme.PitchDark
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceBorderRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun CardDetailScreen(
    userCard: UserCard,
    viewModel: AutoTcgViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler {
        viewModel.closeInspection()
    }

    var showUnvaultConfirmDialog by remember { mutableStateOf(false) }

    val car = userCard.carModel
    val isUnvaulted = userCard.status == CardInventoryStatus.UNVAULTED_FOR_SALE

    LiquidBackground(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x552A0A10),
                                    Color(0x35140709)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(Color(0x60FFFFFF), Color(0x15FFFFFF), Color.Transparent)
                            ),
                            shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                        )
                        .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.closeInspection() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Inventory",
                                    tint = Color.White
                                )
                            }
                            Text(
                                text = car.fullName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                        }

                        // Molded Liquid Glass Tier Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(car.tier.badgeColor.copy(alpha = 0.85f))
                                .border(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        listOf(Color(0x80FFFFFF), Color(0x20FFFFFF))
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "TIER ${car.tier.letter}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Interactive 3D Card View (Front with stats, back with real QR code)
            HolographicCardView(
                userCard = userCard,
                modifier = Modifier.padding(horizontal = 16.dp),
                isInteractive = true,
                showFlipHint = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Authenticated Scan Provenance Banner in Liquid Ruby Glass
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                backgroundColor = LiquidGlassRedTint,
                borderColor = LiquidGlassRedBorder
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.QrCode,
                                contentDescription = null,
                                tint = RacingRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "AUTHENTICATED SCAN PROVENANCE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                color = RacingRed
                            )
                        }
                        Text(
                            text = userCard.serialNumber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = TextGray
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Scanned Date: ${userCard.formattedScanDate}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Physical QR Key: ${userCard.physicalQrPayload}",
                        fontSize = 10.sp,
                        color = TextMuted,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Telemetry & Stats Gauge Section in Liquid Glass
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "TELEMETRY & PERFORMANCE INDEX",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = RacingRed
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TachometerDial(
                            rating = userCard.performanceRating,
                            modifier = Modifier.size(130.dp),
                            accentColor = RacingRed
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatProgressBar(
                                label = "Horsepower",
                                value = "${userCard.currentHp} HP",
                                progress = userCard.currentHp / 1600f,
                                barColor = RacingRed
                            )
                            StatProgressBar(
                                label = "Top Speed",
                                value = "${userCard.currentTopSpeedMph} MPH",
                                progress = userCard.currentTopSpeedMph / 320f,
                                barColor = CrimsonRed
                            )
                            StatProgressBar(
                                label = "0-60 MPH",
                                value = "${"%.2f".format(userCard.currentZeroToSixtySec)}s",
                                progress = (6.0f - userCard.currentZeroToSixtySec) / 4.5f,
                                barColor = RacingRed
                            )
                            StatProgressBar(
                                label = "Lateral Grip",
                                value = "${"%.2f".format(userCard.currentHandlingG)} G",
                                progress = userCard.currentHandlingG / 2.0f,
                                barColor = LegendaryGold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Digital Tuning Upgrades in Liquid Glass
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = null,
                                tint = RacingRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "DIGITAL PERFORMANCE UPGRADES",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                color = RacingRed
                            )
                        }

                        if (isUnvaulted) {
                            Text(
                                text = "LOCKED (UNVAULTED)",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = RacingRed
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    PerformancePart.entries.forEach { part ->
                        val currentLevel = when (part) {
                            PerformancePart.ECU_TUNING -> userCard.ecuLevel
                            PerformancePart.TURBO_INDUCTION -> userCard.turboLevel
                            PerformancePart.RACING_TIRES -> userCard.tireLevel
                            PerformancePart.AERO_PACKAGE -> userCard.aeroLevel
                            PerformancePart.WEIGHT_REDUCTION -> userCard.weightReductionLevel
                        }
                        val canUpgrade = !isUnvaulted && currentLevel < part.maxLevel

                        UpgradePartRow(
                            part = part,
                            currentLevel = currentLevel,
                            canUpgrade = canUpgrade,
                            isMax = currentLevel >= part.maxLevel,
                            onUpgrade = { viewModel.upgradeCard(userCard.instanceId, part) }
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Inventory Removal for Selling / Trading in Liquid Ruby Glass
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                backgroundColor = LiquidGlassRedTint,
                borderColor = LiquidGlassRedBorder
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Sell,
                            contentDescription = null,
                            tint = RacingRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SELLING & TRADING STATUS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            color = RacingRed
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isUnvaulted) {
                            "This physical card has been unvaulted from your inventory to be sold on 3rd party (eBay/Amazon) or traded P2P. Tap below to re-vault into inventory."
                        } else {
                            "Selling on 3rd-party marketplaces or trading requires removing the card from your active digital inventory to sync ownership."
                        },
                        fontSize = 12.sp,
                        color = TextGray,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (isUnvaulted) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(LiquidGlassElevated)
                                .border(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        listOf(Color(0x80FFFFFF), Color(0x20FFFFFF), RacingRed)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.revaultCardToGarage(userCard.instanceId) },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Restore, contentDescription = null, tint = RacingRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Re-Vault Card to Inventory", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(CrimsonRed, Color(0xFF6B0B13))
                                    )
                                )
                                .border(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        listOf(Color(0x80FFFFFF), Color(0x20FFFFFF), CrimsonRed)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { showUnvaultConfirmDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.LockOpen, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Remove from Inventory for Trade/Sale",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showUnvaultConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showUnvaultConfirmDialog = false },
            title = {
                Text(
                    text = "Remove from Inventory for Trade/Sale?",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Text(
                    text = "This will mark ${car.fullName} as unvaulted from your active inventory so it can be sold on 3rd party marketplaces (eBay, Amazon) or traded peer-to-peer.",
                    color = TextGray,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showUnvaultConfirmDialog = false
                        viewModel.unvaultCardForTradeOrSale(userCard.instanceId)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RacingRed)
                ) {
                    Text("Remove Card", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnvaultConfirmDialog = false }) {
                    Text("Cancel", color = TextGray)
                }
            },
            containerColor = Color(0xFF161622)
        )
    }
}
}

@Composable
private fun UpgradePartRow(
    part: PerformancePart,
    currentLevel: Int,
    canUpgrade: Boolean,
    isMax: Boolean,
    onUpgrade: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0x3520202F),
                        Color(0x1512121B)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(Color(0x40FFFFFF), Color(0x15FFFFFF), Color.Transparent)
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = part.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "LVL $currentLevel/${part.maxLevel}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = if (isMax) LegendaryGold else RacingRed
                )
            }
            Text(
                text = part.description,
                fontSize = 10.sp,
                color = TextGray,
                lineHeight = 13.sp
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (isMax) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(LegendaryGold.copy(alpha = 0.2f))
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(Color(0x80FFD700), Color(0x30FFD700))
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "MAXED",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = LegendaryGold
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (canUpgrade) {
                            Brush.verticalGradient(
                                listOf(Color(0xFFFF2244), Color(0xFFC0001E))
                            )
                        } else {
                            Brush.verticalGradient(
                                listOf(Color(0x302A2A38), Color(0x1522222E))
                            )
                        }
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            if (canUpgrade) listOf(Color(0x80FFFFFF), Color(0x20FFFFFF), RacingRed)
                            else listOf(Color(0x30FFFFFF), Color(0x10FFFFFF))
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable(enabled = canUpgrade) { onUpgrade() }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "+ UPGRADE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = if (canUpgrade) Color.White else TextGray,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}
