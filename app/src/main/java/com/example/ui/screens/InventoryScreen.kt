package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.CardTier
import com.example.ui.AutoTcgViewModel
import com.example.ui.components.HolographicCardView
import com.example.ui.theme.RacingRed
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import kotlinx.coroutines.launch

@Composable
fun InventoryScreen(
    viewModel: AutoTcgViewModel,
    modifier: Modifier = Modifier
) {
    val allCards by viewModel.inventoryCards.collectAsStateWithLifecycle()
    val cards by viewModel.filteredInventoryCards.collectAsStateWithLifecycle()
    val selectedTier by viewModel.selectedTier.collectAsStateWithLifecycle()
    val foilSheenEnabled by viewModel.foilSheenEnabled.collectAsStateWithLifecycle()
    val hapticsEnabled by viewModel.hapticsEnabled.collectAsStateWithLifecycle()

    val haptics = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { cards.size }
    )

    LaunchedEffect(selectedTier, cards.size) {
        if (cards.isNotEmpty() && pagerState.currentPage >= cards.size) {
            pagerState.scrollToPage(0)
        }
    }

    val safeIndex = if (cards.isNotEmpty()) pagerState.currentPage.coerceIn(0, cards.size - 1) else 0
    val activeCard = cards.getOrNull(safeIndex)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Minimalist Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "QuantumTCG",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                    color = TextWhite
                )
                Text(
                    text = if (allCards.isEmpty()) {
                        "Digital Vault"
                    } else {
                        "${allCards.size} digital card${if (allCards.size == 1) "" else "s"}"
                    },
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x0CFFFFFF))
                        .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(10.dp))
                        .clickable { viewModel.openScanner() }
                        .testTag("scan_qr_plus_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "Import Card Code or QR",
                        tint = TextGray,
                        modifier = Modifier.size(17.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .height(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x18EF4444))
                        .border(1.dp, Color(0x38EF4444), RoundedCornerShape(10.dp))
                        .clickable {
                            if (hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            viewModel.openDigitalPack()
                        }
                        .padding(horizontal = 12.dp)
                        .testTag("open_pack_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Open Digital Pack",
                            tint = RacingRed,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Pack",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextWhite
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = Color(0x10FFFFFF))

        // Subtle Tier Filter Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val allLabel = if (allCards.isNotEmpty()) "All · ${allCards.size}" else "All"
            TierFilterChip(
                label = allLabel,
                selected = selectedTier == null,
                accentColor = RacingRed,
                hasCards = true,
                onClick = {
                    viewModel.selectTier(null)
                    coroutineScope.launch { pagerState.scrollToPage(0) }
                }
            )

            Spacer(modifier = Modifier.width(6.dp))

            CardTier.entries.forEach { tier ->
                val tierCount = allCards.count { it.carModel.tier == tier }
                TierFilterChip(
                    label = if (tierCount > 0) "${tier.letter} · $tierCount" else tier.letter,
                    selected = selectedTier == tier,
                    accentColor = tier.badgeColor,
                    hasCards = tierCount > 0,
                    onClick = {
                        viewModel.selectTier(tier)
                        coroutineScope.launch { pagerState.scrollToPage(0) }
                    }
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
        }

        // Empty State or Card Showcase
        if (activeCard == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 56.dp),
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
                            .background(Color(0x0AFFFFFF))
                            .border(1.dp, Color(0x16FFFFFF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0x99EF4444),
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = if (selectedTier != null) {
                            "No Tier ${selectedTier?.letter} cards"
                        } else {
                            "Your digital vault is empty"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextWhite,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (selectedTier != null) {
                            "Open a digital pack or switch to another tier."
                        } else {
                            "Open a digital pack to mint your first vehicle card, or import a share code."
                        },
                        fontSize = 13.sp,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x18EF4444))
                            .border(1.dp, Color(0x40EF4444), RoundedCornerShape(12.dp))
                            .clickable {
                                if (hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                viewModel.openDigitalPack()
                            }
                            .padding(horizontal = 22.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = RacingRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = "Open Digital Pack",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextWhite
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { viewModel.openScanner() }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Import QR / Code",
                            fontSize = 12.sp,
                            color = TextGray
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(activeCard.carModel.tier.badgeColor.copy(alpha = 0.18f))
                                .border(
                                    1.dp,
                                    activeCard.carModel.tier.badgeColor.copy(alpha = 0.42f),
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Tier ${activeCard.carModel.tier.letter}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextWhite
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = activeCard.carModel.tier.title,
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }

                    Text(
                        text = "${safeIndex + 1} / ${cards.size}",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextMuted
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 28.dp),
                    pageSpacing = 14.dp,
                    modifier = Modifier.fillMaxWidth()
                ) { pageIndex ->
                    val pageCard = cards[pageIndex]
                    HolographicCardView(
                        userCard = pageCard,
                        modifier = Modifier.fillMaxWidth(),
                        isInteractive = true,
                        showFlipHint = true,
                        foilSheenEnabled = foilSheenEnabled,
                        hapticsEnabled = hapticsEnabled,
                        enableDragTilt = false
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val prevEnabled = safeIndex > 0
                    IconButton(
                        onClick = {
                            if (safeIndex > 0) {
                                if (hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(safeIndex - 1)
                                }
                            }
                        },
                        enabled = prevEnabled,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (prevEnabled) Color(0x10FFFFFF) else Color(0x06FFFFFF))
                            .border(
                                1.dp,
                                if (prevEnabled) Color(0x18FFFFFF) else Color(0x08FFFFFF),
                                CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous Card",
                            tint = if (prevEnabled) TextWhite else Color(0x40FFFFFF),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val maxDots = 8
                        val visibleCount = minOf(cards.size, maxDots)
                        val activeDot = if (cards.size <= maxDots) {
                            safeIndex
                        } else {
                            ((safeIndex.toFloat() / (cards.size - 1).coerceAtLeast(1)) * (maxDots - 1)).toInt()
                        }
                        repeat(visibleCount) { i ->
                            val isSelected = i == activeDot
                            Box(
                                modifier = Modifier
                                    .size(if (isSelected) 7.dp else 5.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) RacingRed else Color(0x28FFFFFF))
                            )
                        }
                    }

                    val nextEnabled = safeIndex < cards.size - 1
                    IconButton(
                        onClick = {
                            if (safeIndex < cards.size - 1) {
                                if (hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(safeIndex + 1)
                                }
                            }
                        },
                        enabled = nextEnabled,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (nextEnabled) Color(0x10FFFFFF) else Color(0x06FFFFFF))
                            .border(
                                1.dp,
                                if (nextEnabled) Color(0x18FFFFFF) else Color(0x08FFFFFF),
                                CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next Card",
                            tint = if (nextEnabled) TextWhite else Color(0x40FFFFFF),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x16EF4444))
                        .border(1.dp, Color(0x38EF4444), RoundedCornerShape(12.dp))
                        .clickable { viewModel.inspectCard(activeCard) }
                        .testTag("review_upgrade_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = RacingRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Review & Upgrade",
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = TextWhite
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun TierFilterChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    hasCards: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) accentColor.copy(alpha = 0.18f) else Color(0x0AFFFFFF))
            .border(
                1.dp,
                if (selected) accentColor.copy(alpha = 0.5f) else Color(0x12FFFFFF),
                RoundedCornerShape(50)
            )
            .clickable { onClick() }
            .padding(horizontal = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = when {
                selected -> TextWhite
                hasCards -> TextGray
                else -> TextMuted.copy(alpha = 0.6f)
            }
        )
    }
}
