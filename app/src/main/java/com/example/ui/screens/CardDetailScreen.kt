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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.CardInventoryStatus
import com.example.model.PerformancePart
import com.example.model.UserCard
import com.example.ui.AutoTcgViewModel
import com.example.ui.components.HolographicCardView
import com.example.ui.components.LiquidBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.StatProgressBar
import com.example.ui.components.TachometerDial
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.LegendaryGold
import com.example.ui.theme.LiquidGlassBase
import com.example.ui.theme.LiquidGlassBorder
import com.example.ui.theme.LiquidGlassRedBorder
import com.example.ui.theme.LiquidGlassRedTint
import com.example.ui.theme.RacingRed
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

    val foilSheenEnabled by viewModel.foilSheenEnabled.collectAsStateWithLifecycle()
    val hapticsEnabled by viewModel.hapticsEnabled.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var showUnvaultConfirmDialog by remember { mutableStateOf(false) }
    var copiedPayload by remember { mutableStateOf(false) }

    LaunchedEffect(copiedPayload) {
        if (copiedPayload) {
            kotlinx.coroutines.delay(1800)
            copiedPayload = false
        }
    }

    val car = userCard.carModel
    val isUnvaulted = userCard.status == CardInventoryStatus.UNVAULTED_FOR_SALE
    val activePayload = if (isUnvaulted) userCard.tradeTransferQrPayload else userCard.physicalQrPayload

    LiquidBackground(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xD809090D))
                        .border(
                            width = 1.dp,
                            color = Color(0x12FFFFFF),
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
                            IconButton(
                                onClick = { viewModel.closeInspection() },
                                modifier = Modifier.testTag("detail_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Vault",
                                    tint = Color.White
                                )
                            }
                            Text(
                                text = car.fullName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextWhite
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(car.tier.badgeColor.copy(alpha = 0.2f))
                                .border(
                                    width = 1.dp,
                                    color = car.tier.badgeColor.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Tier ${car.tier.letter}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextWhite,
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
                HolographicCardView(
                    userCard = userCard,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    isInteractive = true,
                    showFlipHint = true,
                    foilSheenEnabled = foilSheenEnabled,
                    hapticsEnabled = hapticsEnabled,
                    enableDragTilt = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    backgroundColor = LiquidGlassBase,
                    borderColor = LiquidGlassBorder,
                    onClick = {
                        clipboard.setText(AnnotatedString(activePayload))
                        copiedPayload = true
                        if (hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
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
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Digital Provenance",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextGray
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (copiedPayload) "Copied" else userCard.serialNumber,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (copiedPayload) Color(0xFF10B981) else TextGray
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Icon(
                                    imageVector = if (copiedPayload) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = "Copy card code",
                                    tint = if (copiedPayload) Color(0xFF10B981) else TextMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Minted ${userCard.formattedScanDate}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextWhite
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = activePayload,
                            fontSize = 10.sp,
                            color = TextMuted,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Performance Index",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextGray
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TachometerDial(
                                rating = userCard.performanceRating,
                                modifier = Modifier.size(126.dp),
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

                Spacer(modifier = Modifier.height(14.dp))

                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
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
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Performance Upgrades",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextGray
                                )
                            }

                            if (isUnvaulted) {
                                Text(
                                    text = "Locked",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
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
                                onUpgrade = {
                                    if (hapticsEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    viewModel.upgradeCard(userCard.instanceId, part)
                                }
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    backgroundColor = if (isUnvaulted) LiquidGlassRedTint else LiquidGlassBase,
                    borderColor = if (isUnvaulted) LiquidGlassRedBorder else LiquidGlassBorder
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Sell,
                                contentDescription = null,
                                tint = RacingRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Digital Trading",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextGray
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (isUnvaulted) {
                                "This digital card is unvaulted for peer-to-peer transfer. Re-vault it to restore tuning and arcade eligibility."
                            } else {
                                "Unvault this digital card to generate a peer-to-peer transfer token for trading."
                            },
                            fontSize = 12.sp,
                            color = TextMuted,
                            lineHeight = 17.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (isUnvaulted) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0x14FFFFFF))
                                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(12.dp))
                                    .clickable { viewModel.revaultCardToGarage(userCard.instanceId) }
                                    .testTag("revault_card_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Restore,
                                        contentDescription = null,
                                        tint = RacingRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Re-Vault to Inventory",
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp,
                                        color = TextWhite
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0x1CEF4444))
                                    .border(1.dp, Color(0x45EF4444), RoundedCornerShape(12.dp))
                                    .clickable { showUnvaultConfirmDialog = true }
                                    .testTag("unvault_card_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LockOpen,
                                        contentDescription = null,
                                        tint = RacingRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Unvault for Trade",
                                        color = TextWhite,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp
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
                        text = "Unvault Digital Card?",
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                },
                text = {
                    Text(
                        text = "This generates a transfer token for ${car.fullName} so it can be traded peer-to-peer.",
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
                        Text("Unvault Card", fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showUnvaultConfirmDialog = false }) {
                        Text("Cancel", color = TextGray)
                    }
                },
                containerColor = Color(0xFF14141D)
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
    val boostPreview = remember(part) {
        buildList {
            if (part.hpBonusPerLevel > 0) add("+${part.hpBonusPerLevel} HP")
            if (part.topSpeedBonusPerLevel > 0) add("+${part.topSpeedBonusPerLevel} MPH")
            if (part.zeroToSixtyReductionPerLevel > 0f) add("-${"%.2f".format(part.zeroToSixtyReductionPerLevel)}s 0-60")
            if (part.handlingBonusPerLevel > 0f) add("+${"%.2f".format(part.handlingBonusPerLevel)}G")
        }.joinToString(" · ")
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x0BFFFFFF))
            .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = part.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextWhite
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Lv $currentLevel/${part.maxLevel}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace,
                    color = if (isMax) LegendaryGold else RacingRed
                )
            }
            Text(
                text = if (!isMax && boostPreview.isNotEmpty()) boostPreview else part.description,
                fontSize = 11.sp,
                color = TextMuted,
                lineHeight = 14.sp
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (isMax) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(LegendaryGold.copy(alpha = 0.14f))
                    .border(1.dp, LegendaryGold.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Max",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = LegendaryGold
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (canUpgrade) Color(0x22EF4444) else Color(0x0AFFFFFF))
                    .border(
                        width = 1.dp,
                        color = if (canUpgrade) Color(0x4AEF4444) else Color(0x14FFFFFF),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable(enabled = canUpgrade) { onUpgrade() }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Upgrade",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (canUpgrade) TextWhite else TextMuted
                )
            }
        }
    }
}

