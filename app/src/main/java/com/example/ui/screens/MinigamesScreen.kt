package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.LuckyBoxReward
import com.example.model.MinigameView
import com.example.model.RivalSquad
import com.example.model.StatBattleResult
import com.example.model.StatBattleRound
import com.example.model.UserCard
import com.example.ui.AutoTcgViewModel
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.LegendaryGold
import com.example.ui.theme.RacingRed
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun MinigamesScreen(
    viewModel: AutoTcgViewModel,
    modifier: Modifier = Modifier
) {
    val activeView by viewModel.activeMinigameView.collectAsStateWithLifecycle()
    val inventoryCards by viewModel.inventoryCards.collectAsStateWithLifecycle()
    val luckyBoxesOpened by viewModel.luckyBoxesOpenedCount.collectAsStateWithLifecycle()
    val battlesWon by viewModel.statBattlesWonCount.collectAsStateWithLifecycle()
    val battlesPlayed by viewModel.statBattlesPlayedCount.collectAsStateWithLifecycle()

    if (activeView != MinigameView.MENU) {
        BackHandler {
            viewModel.returnToMinigameMenu()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("minigames_screen")
    ) {
        // Subtle Minimalist Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            if (activeView == MinigameView.MENU) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Arcade",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextWhite
                        )
                        Text(
                            text = "Select a minigame",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x0DFFFFFF))
                            .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${battlesWon}W",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = LegendaryGold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "  ·  ",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                        Text(
                            text = "$luckyBoxesOpened Boxes",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextGray,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x0DFFFFFF))
                            .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(10.dp))
                            .clickable { viewModel.returnToMinigameMenu() }
                            .padding(horizontal = 12.dp)
                            .testTag("back_to_arcade_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Menu",
                                tint = RacingRed,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Menu",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextWhite
                            )
                        }
                    }

                    Text(
                        text = if (activeView == MinigameView.LUCKY_BOX) "Lucky Box" else "Stat Battle",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextWhite
                    )
                }
            }
        }

        HorizontalDivider(color = Color(0x10FFFFFF))

        Spacer(modifier = Modifier.height(10.dp))

        when (activeView) {
            MinigameView.MENU -> {
                MinigamesMenuSection(
                    viewModel = viewModel,
                    luckyBoxesOpened = luckyBoxesOpened,
                    battlesWon = battlesWon,
                    battlesPlayed = battlesPlayed
                )
            }
            MinigameView.LUCKY_BOX -> {
                LuckyBoxSection(viewModel = viewModel, inventoryCards = inventoryCards)
            }
            MinigameView.STAT_BATTLE -> {
                StatBattleSection(viewModel = viewModel, inventoryCards = inventoryCards)
            }
        }
    }
}

@Composable
private fun MinigamesMenuSection(
    viewModel: AutoTcgViewModel,
    luckyBoxesOpened: Int,
    battlesWon: Int,
    battlesPlayed: Int
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 4.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x0AFFFFFF))
                    .border(1.dp, Color(0x12FFFFFF), RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Career Record",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextWhite
                    )
                    Text(
                        text = "$battlesPlayed battles played",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "$luckyBoxesOpened",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace,
                            color = LegendaryGold
                        )
                        Text(text = "Boxes", fontSize = 10.sp, color = TextMuted)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "$battlesWon",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace,
                            color = RacingRed
                        )
                        Text(text = "Wins", fontSize = 10.sp, color = TextMuted)
                    }
                }
            }
        }

        item {
            MinigameSelectionCard(
                title = "Lucky Box",
                subtitle = "1 of 6 mystery crates",
                accentColor = LegendaryGold,
                icon = Icons.Default.CardGiftcard,
                description = "Pick a vehicle from your vault and open 1 of 6 crates for a permanent performance upgrade.",
                tags = listOf("+25 to +50 HP", "Permanent tuning", "6 crates"),
                buttonText = "Open Lucky Box",
                testTag = "menu_card_lucky_box",
                buttonTestTag = "play_lucky_box_button",
                onClick = { viewModel.openMinigame(MinigameView.LUCKY_BOX) }
            )
        }

        item {
            MinigameSelectionCard(
                title = "Stat Battle",
                subtitle = "3v3 telemetry duel",
                accentColor = RacingRed,
                icon = Icons.Default.Speed,
                description = "Select 3 vehicles and compete on horsepower, top speed, 0–60 acceleration, and grip.",
                tags = listOf("3-car squad", "4 rounds", "Rival crews"),
                buttonText = "Enter Stat Battle",
                testTag = "menu_card_stat_battle",
                buttonTestTag = "play_stat_battle_button",
                onClick = { viewModel.openMinigame(MinigameView.STAT_BATTLE) }
            )
        }
    }
}

@Composable
private fun MinigameSelectionCard(
    title: String,
    subtitle: String,
    accentColor: Color,
    icon: ImageVector,
    description: String,
    tags: List<String>,
    buttonText: String,
    testTag: String,
    buttonTestTag: String,
    onClick: () -> Unit
) {
    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.12f))
                        .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextWhite
                    )
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = description,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = TextGray
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tags.forEach { featureTag ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0x0BFFFFFF))
                            .border(1.dp, Color(0x12FFFFFF), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = featureTag,
                            fontSize = 10.sp,
                            color = TextGray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accentColor.copy(alpha = 0.14f))
                    .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(11.dp))
                    .clickable { onClick() }
                    .testTag(buttonTestTag),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = buttonText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextWhite
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyCardsPrompt(
    message: String,
    onScanClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            fontSize = 12.sp,
            color = TextMuted,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .height(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0x18EF4444))
                .border(1.dp, Color(0x38EF4444), RoundedCornerShape(10.dp))
                .clickable { onScanClick() }
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Open Digital Pack",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = TextWhite
            )
        }
    }
}

// =========================================================================
// SECTION 1: LUCKY BOX
// =========================================================================
@Composable
private fun LuckyBoxSection(
    viewModel: AutoTcgViewModel,
    inventoryCards: List<UserCard>
) {
    val targetCard by viewModel.luckyBoxTargetCard.collectAsStateWithLifecycle()
    val rewards by viewModel.luckyBoxRewards.collectAsStateWithLifecycle()
    val selectedBoxIndex by viewModel.selectedLuckyBoxIndex.collectAsStateWithLifecycle()
    val upgradedCard by viewModel.luckyBoxUpgradedCard.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Target Vehicle",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextWhite
                        )
                        if (inventoryCards.isNotEmpty()) {
                            Text(
                                text = "Tap to select",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (inventoryCards.isEmpty()) {
                        EmptyCardsPrompt(
                            message = "Open a digital pack first to unlock Lucky Box tuning.",
                            onScanClick = { viewModel.openDigitalPack() }
                        )
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp)
                        ) {
                            items(inventoryCards) { card ->
                                val isSelected = targetCard?.instanceId == card.instanceId
                                CarMiniSelectorChip(
                                    card = card,
                                    isSelected = isSelected,
                                    onClick = { viewModel.selectLuckyBoxCard(card.instanceId) }
                                )
                            }
                        }

                        targetCard?.let { activeCar ->
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x0BFFFFFF))
                                    .border(1.dp, Color(0x12FFFFFF), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = activeCar.carModel.fullName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${activeCar.currentHp} HP · Stg ${activeCar.upgradeStage}",
                                    fontSize = 11.sp,
                                    color = RacingRed,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedBoxIndex == null) "Choose 1 crate" else "Crate revealed",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextGray
                    )

                    if (selectedBoxIndex != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x12FFFFFF))
                                .border(1.dp, Color(0x1EFFFFFF), RoundedCornerShape(8.dp))
                                .clickable { viewModel.resetLuckyBoxes() }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("reset_lucky_boxes_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "New Round",
                                    tint = TextWhite,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Play Again",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextWhite
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (i in 0..2) {
                        LuckyBoxItem(
                            boxNumber = i + 1,
                            reward = rewards.getOrNull(i),
                            isChosen = selectedBoxIndex == i,
                            isRevealed = selectedBoxIndex != null,
                            onClick = { viewModel.chooseLuckyBox(i) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (i in 3..5) {
                        LuckyBoxItem(
                            boxNumber = i + 1,
                            reward = rewards.getOrNull(i),
                            isChosen = selectedBoxIndex == i,
                            isRevealed = selectedBoxIndex != null,
                            onClick = { viewModel.chooseLuckyBox(i) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (selectedBoxIndex != null && upgradedCard != null) {
            item {
                AnimatedVisibility(
                    visible = true,
                    enter = scaleIn() + fadeIn()
                ) {
                    val reward = rewards.getOrNull(selectedBoxIndex ?: 0)
                    val car = upgradedCard!!

                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lucky_box_result_card"),
                        shape = RoundedCornerShape(16.dp),
                        borderColor = RacingRed.copy(alpha = 0.45f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = LegendaryGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = reward?.title ?: "Stage Upgrade",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextWhite
                                    )
                                }

                                Text(
                                    text = "#0${(selectedBoxIndex ?: 0) + 1}",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = TextMuted
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = reward?.description ?: "Performance upgraded",
                                fontSize = 12.sp,
                                color = TextGray
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatPillBox(
                                    label = "Power",
                                    value = "${car.currentHp} HP",
                                    valueColor = RacingRed,
                                    modifier = Modifier.weight(1f)
                                )
                                StatPillBox(
                                    label = "Top Speed",
                                    value = "${car.currentTopSpeedMph} MPH",
                                    valueColor = TextWhite,
                                    modifier = Modifier.weight(1f)
                                )
                                StatPillBox(
                                    label = "0-60",
                                    value = "${"%.2f".format(car.currentZeroToSixtySec)}s",
                                    valueColor = TextWhite,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0x0EFFFFFF))
                                        .border(1.dp, Color(0x18FFFFFF), RoundedCornerShape(10.dp))
                                        .clickable { viewModel.resetLuckyBoxes() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Open Another", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextWhite)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0x1AEF4444))
                                        .border(1.dp, Color(0x40EF4444), RoundedCornerShape(10.dp))
                                        .clickable { viewModel.openMinigame(MinigameView.STAT_BATTLE) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Stat Battle", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextWhite)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPillBox(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0x0BFFFFFF))
            .border(1.dp, Color(0x12FFFFFF), RoundedCornerShape(10.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, fontSize = 10.sp, color = TextMuted)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            color = valueColor
        )
    }
}

@Composable
private fun LuckyBoxItem(
    boxNumber: Int,
    reward: LuckyBoxReward?,
    isChosen: Boolean,
    isRevealed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "box_pulse_$boxNumber")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "box_glow"
    )

    val boxShape = RoundedCornerShape(12.dp)
    val bgColor = when {
        isChosen -> Color(0x1AEF4444)
        isRevealed -> Color(0x08FFFFFF)
        else -> Color(0x0CFFFFFF)
    }
    val borderColor = when {
        isChosen -> RacingRed.copy(alpha = 0.55f)
        isRevealed -> Color(0x10FFFFFF)
        else -> Color.White.copy(alpha = pulseAlpha)
    }

    Box(
        modifier = modifier
            .height(98.dp)
            .clip(boxShape)
            .background(bgColor)
            .border(1.dp, borderColor, boxShape)
            .clickable(enabled = !isRevealed) { onClick() }
            .testTag("lucky_box_$boxNumber"),
        contentAlignment = Alignment.Center
    ) {
        if (!isRevealed) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0x0FFFFFFF))
                        .border(1.dp, Color(0x1EFFFFFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "?",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextWhite
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "#0$boxNumber",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextGray,
                    fontFamily = FontFamily.Monospace
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(6.dp)
            ) {
                if (isChosen) {
                    Text(
                        text = "Unlocked",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LegendaryGold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }

                Text(
                    text = reward?.title ?: "Upgrade",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isChosen) TextWhite else TextGray,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 12.sp
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = reward?.hpBonusDisplay ?: "+Stats",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace,
                    color = if (isChosen) LegendaryGold else TextMuted
                )
            }
        }
    }
}

@Composable
private fun CarMiniSelectorChip(
    card: UserCard,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val chipShape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .width(126.dp)
            .clip(chipShape)
            .background(if (isSelected) Color(0x18EF4444) else Color(0x0BFFFFFF))
            .border(
                1.dp,
                if (isSelected) RacingRed.copy(alpha = 0.55f) else Color(0x14FFFFFF),
                chipShape
            )
            .clickable { onClick() }
            .padding(9.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tier ${card.carModel.tier.letter}",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = card.carModel.tier.badgeColor
                )

                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = RacingRed,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = card.carModel.model,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${card.currentHp} HP",
                fontSize = 10.sp,
                color = if (isSelected) RacingRed else TextMuted,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

// =========================================================================
// SECTION 2: STAT BATTLE
// =========================================================================
@Composable
private fun StatBattleSection(
    viewModel: AutoTcgViewModel,
    inventoryCards: List<UserCard>
) {
    val battleCards by viewModel.battleCards.collectAsStateWithLifecycle()
    val selectedRival by viewModel.selectedRival.collectAsStateWithLifecycle()
    val battleResult by viewModel.battleResult.collectAsStateWithLifecycle()
    val isBattling by viewModel.isBattling.collectAsStateWithLifecycle()

    var cardPickerSlotIndex by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Battle Squad (3)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextWhite
                        )

                        if (inventoryCards.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x10FFFFFF))
                                    .border(1.dp, Color(0x18FFFFFF), RoundedCornerShape(8.dp))
                                    .clickable { viewModel.autoSelectTop3BattleCards() }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                    .testTag("auto_select_top_3_button")
                            ) {
                                Text(
                                    text = "Auto-Select",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextWhite
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (inventoryCards.isEmpty()) {
                        EmptyCardsPrompt(
                            message = "Open digital packs to assemble a 3-car Stat Battle squad.",
                            onScanClick = { viewModel.openDigitalPack() }
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (slot in 0..2) {
                                BattleSlotCard(
                                    slotNumber = slot + 1,
                                    userCard = battleCards.getOrNull(slot),
                                    onSelect = { cardPickerSlotIndex = slot },
                                    onRemove = { viewModel.setBattleSlotCard(slot, null) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        val activeTeam = battleCards.filterNotNull()
                        if (activeTeam.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))

                            val totalHp = activeTeam.sumOf { it.currentHp }
                            val totalSpeed = activeTeam.sumOf { it.currentTopSpeedMph }
                            val avgZeroSixty = activeTeam.map { it.currentZeroToSixtySec }.average().toFloat()
                            val avgGrip = activeTeam.map { it.currentHandlingG }.average().toFloat()

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x0BFFFFFF))
                                    .border(1.dp, Color(0x12FFFFFF), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                TeamStatMetric(label = "HP", value = "$totalHp", color = RacingRed)
                                TeamStatMetric(label = "MPH", value = "$totalSpeed", color = TextWhite)
                                TeamStatMetric(label = "0-60", value = "${"%.2f".format(avgZeroSixty)}s", color = LegendaryGold)
                                TeamStatMetric(label = "Grip", value = "${"%.2f".format(avgGrip)}G", color = Color(0xFF93C5FD))
                            }
                        }
                    }
                }
            }
        }

        item {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Rival Crew",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextWhite
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RivalSquad.ALL_RIVALS.forEach { rival ->
                            RivalSquadSelectorChip(
                                squad = rival,
                                isSelected = selectedRival.id == rival.id,
                                onClick = { viewModel.selectRivalSquad(rival) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x0BFFFFFF))
                            .border(1.dp, selectedRival.badgeColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = selectedRival.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextWhite
                            )
                            Text(
                                text = selectedRival.subtitle,
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }

                        Text(
                            text = "${selectedRival.totalHp} HP · ${selectedRival.totalTopSpeedMph} MPH",
                            fontSize = 11.sp,
                            color = selectedRival.badgeColor,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val canLaunch = battleCards.filterNotNull().size == 3
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (canLaunch) Color(0x1CEF4444) else Color(0x0AFFFFFF))
                            .border(
                                1.dp,
                                if (canLaunch) Color(0x45EF4444) else Color(0x14FFFFFF),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable(enabled = canLaunch && !isBattling) {
                                viewModel.launchStatBattle()
                            }
                            .testTag("launch_stat_battle_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.SportsEsports,
                                contentDescription = null,
                                tint = if (canLaunch) RacingRed else TextMuted,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (canLaunch) "Start Battle" else "Select 3 cards",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (canLaunch) TextWhite else TextMuted
                            )
                        }
                    }
                }
            }
        }

        battleResult?.let { result ->
            item {
                StatBattleResultCard(
                    result = result,
                    onBattleAgain = { viewModel.launchStatBattle() },
                    onReset = { viewModel.resetStatBattle() }
                )
            }
        }
    }

    cardPickerSlotIndex?.let { slotIndex ->
        CardSelectionDialog(
            slotIndex = slotIndex,
            inventoryCards = inventoryCards,
            currentlyChosenIds = battleCards.mapNotNull { it?.instanceId },
            onSelectCard = { card ->
                viewModel.setBattleSlotCard(slotIndex, card.instanceId)
                cardPickerSlotIndex = null
            },
            onDismiss = { cardPickerSlotIndex = null }
        )
    }
}

@Composable
private fun BattleSlotCard(
    slotNumber: Int,
    userCard: UserCard?,
    onSelect: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val slotShape = RoundedCornerShape(10.dp)

    if (userCard != null) {
        Box(
            modifier = modifier
                .height(110.dp)
                .clip(slotShape)
                .background(Color(0x0EFFFFFF))
                .border(1.dp, Color(0x1AFFFFFF), slotShape)
                .padding(8.dp)
                .testTag("battle_slot_$slotNumber")
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = userCard.carModel.tier.letter,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = userCard.carModel.tier.badgeColor
                    )

                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(0x14FFFFFF))
                            .clickable { onRemove() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove",
                            tint = TextGray,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }

                Column {
                    Text(
                        text = userCard.carModel.make,
                        fontSize = 9.sp,
                        color = TextMuted
                    )
                    Text(
                        text = userCard.carModel.model,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = "${userCard.currentHp} HP",
                    fontSize = 10.sp,
                    color = RacingRed,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    } else {
        Box(
            modifier = modifier
                .height(110.dp)
                .clip(slotShape)
                .background(Color(0x08FFFFFF))
                .border(1.dp, Color(0x12FFFFFF), slotShape)
                .clickable { onSelect() }
                .padding(8.dp)
                .testTag("battle_slot_${slotNumber}_empty"),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Card",
                    tint = TextGray,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Slot $slotNumber",
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun TeamStatMetric(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 10.sp, color = TextMuted)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun RivalSquadSelectorChip(
    squad: RivalSquad,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chipShape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .clip(chipShape)
            .background(if (isSelected) squad.badgeColor.copy(alpha = 0.16f) else Color(0x0AFFFFFF))
            .border(
                1.dp,
                if (isSelected) squad.badgeColor.copy(alpha = 0.55f) else Color(0x12FFFFFF),
                chipShape
            )
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = squad.difficulty,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                color = squad.badgeColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = squad.name,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextWhite,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatBattleResultCard(
    result: StatBattleResult,
    onBattleAgain: () -> Unit,
    onReset: () -> Unit
) {
    val victoryColor = if (result.isOverallWin) LegendaryGold else RacingRed

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stat_battle_result_card"),
        shape = RoundedCornerShape(16.dp),
        borderColor = victoryColor.copy(alpha = 0.45f)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (result.isOverallWin) Icons.Default.EmojiEvents else Icons.Default.MilitaryTech,
                        contentDescription = null,
                        tint = victoryColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (result.isOverallWin) "Victory" else "Defeat",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = victoryColor
                        )
                        Text(
                            text = "${result.playerWins} rounds won · ${result.rivalWins} rival",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            result.rounds.forEach { round ->
                RoundComparisonRow(round = round)
                Spacer(modifier = Modifier.height(6.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x0EFFFFFF))
                        .border(1.dp, Color(0x18FFFFFF), RoundedCornerShape(10.dp))
                        .clickable { onReset() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Change Squad", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextWhite)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x1AEF4444))
                        .border(1.dp, Color(0x40EF4444), RoundedCornerShape(10.dp))
                        .clickable { onBattleAgain() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Rematch", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextWhite)
                }
            }
        }
    }
}

@Composable
private fun RoundComparisonRow(round: StatBattleRound) {
    val winColor = if (round.isPlayerWin) Color(0xFF34D399) else CrimsonRed

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0x0AFFFFFF))
            .border(1.dp, Color(0x12FFFFFF), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = round.categoryName,
                fontSize = 10.sp,
                color = TextMuted
            )
            Text(
                text = "${round.playerValueFormatted}  vs  ${round.rivalValueFormatted}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextWhite,
                fontFamily = FontFamily.Monospace
            )
        }

        Text(
            text = if (round.isPlayerWin) "Win" else if (round.isTie) "Tie" else "Loss",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = winColor
        )
    }
}

@Composable
private fun CardSelectionDialog(
    slotIndex: Int,
    inventoryCards: List<UserCard>,
    currentlyChosenIds: List<String>,
    onSelectCard: (UserCard) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            shape = RoundedCornerShape(16.dp),
            backgroundColor = Color(0xF0121218)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Assign Slot ${slotIndex + 1}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextWhite
                        )
                        Text(
                            text = "Choose a card from inventory",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextGray)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(inventoryCards) { card ->
                        val isAlreadyChosen = currentlyChosenIds.contains(card.instanceId)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isAlreadyChosen) Color(0x08FFFFFF) else Color(0x10FFFFFF))
                                .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(10.dp))
                                .clickable { onSelectCard(card) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = card.carModel.tier.letter,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = card.carModel.tier.badgeColor
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = card.carModel.fullName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextWhite
                                    )
                                    Text(
                                        text = "${card.currentHp} HP · ${card.currentTopSpeedMph} MPH",
                                        fontSize = 11.sp,
                                        color = TextMuted,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            if (isAlreadyChosen) {
                                Text(text = "Assigned", fontSize = 11.sp, color = TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}
