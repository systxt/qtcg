package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.CardTier
import com.example.model.UserCard
import com.example.ui.AutoTcgViewModel
import com.example.ui.components.HolographicCardView
import com.example.ui.theme.BrightRed
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.DeepRed
import com.example.ui.theme.PitchDark
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceBorderRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun InventoryScreen(
    viewModel: AutoTcgViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cards by viewModel.filteredInventoryCards.collectAsStateWithLifecycle()
    val allCards by viewModel.inventoryCards.collectAsStateWithLifecycle()
    val selectedTier by viewModel.selectedTier.collectAsStateWithLifecycle()
    val userAccount by viewModel.userAccount.collectAsStateWithLifecycle()
    var currentIndex by remember { mutableIntStateOf(0) }

    // Clamp current index if list size changes
    val safeIndex = if (cards.isNotEmpty()) currentIndex.coerceIn(0, cards.size - 1) else 0
    val activeCard = cards.getOrNull(safeIndex)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PitchDark)
            .verticalScroll(rememberScrollState())
    ) {
        // TOP BAR: Liquid Glass Header with Left [+] Scan QR & Right Shop Packs
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x3828283A),
                            Color(0x1812121C),
                            Color(0x0C080810)
                        )
                    )
                )
                .border(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(
                            Color(0x25FFFFFF),
                            Color(0x75EF4444),
                            Color(0x50FFFFFF),
                            Color(0x60DC2626),
                            Color(0x20FFFFFF)
                        )
                    ),
                    RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Top-Left Small Button with [+] icon - Molded Liquid Ruby Glass
                Box(
                    modifier = Modifier
                        .testTag("scan_qr_plus_button")
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFFF43F5E),
                                    Color(0xFFDC2626),
                                    Color(0xFF881337)
                                )
                            )
                        )
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                listOf(
                                    Color(0x95FFFFFF),
                                    Color(0x40FFFFFF),
                                    Color(0x60EF4444)
                                )
                            ),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { viewModel.openScanner() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Scan Physical Card",
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "SCAN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp,
                            color = Color.White
                        )
                    }
                }

                // Header Title
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "QUANTUMTCG",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.6.sp,
                        color = RacingRed
                    )
                    Text(
                        text = "Card Inventory",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = TextWhite
                    )
                }

                // Top-Right Minigames Button - Translucent Frosted Glass Pill
                Box(
                    modifier = Modifier
                        .testTag("minigames_quick_button")
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x30FFFFFF),
                                    Color(0x22181826)
                                )
                            )
                        )
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                listOf(
                                    Color(0x45FFFFFF),
                                    Color(0x18FFFFFF),
                                    Color(0x35EF4444)
                                )
                            ),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { viewModel.selectTab(com.example.ui.QuantumTab.MINIGAMES) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = "Minigames",
                            tint = RacingRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "MINIGAMES",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // TOP ACCOUNT BANNER (Guest vs Synced Pilot) - Liquid Glass Container
        if (userAccount == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x30FFFFFF),
                                Color(0x22221418),
                                Color(0x28190B10)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            listOf(
                                Color(0x50FFFFFF),
                                Color(0x18FFFFFF),
                                Color(0x50EF4444)
                            )
                        ),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEAB308))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Guest Mode • Sync cards across devices",
                            fontSize = 11.sp,
                            color = Color(0xFFFCA5A5),
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Box(
                        modifier = Modifier
                            .testTag("guest_banner_create_account")
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFFEF4444),
                                        Color(0xFF991B1B)
                                    )
                                )
                            )
                            .border(
                                1.dp,
                                Color(0x80FFFFFF),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { viewModel.openCreateAccount() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Create Account",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // TIERS OUTSIDE THE CARD (S, A, B, C, D) - Liquid Glass Droplets
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "TIER FILTER (OUTSIDE CARD)",
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // "ALL" Option - Liquid Glass Pill
                val isAllSelected = selectedTier == null
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (isAllSelected) {
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFFEF4444),
                                        Color(0xFF991B1B)
                                    )
                                )
                            } else {
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x26FFFFFF),
                                        Color(0x1F141420)
                                    )
                                )
                            }
                        )
                        .border(
                            1.dp,
                            if (isAllSelected) {
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xCCFFFFFF),
                                        RacingRed,
                                        Color(0x60FFFFFF)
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
                            },
                            RoundedCornerShape(50)
                        )
                        .clickable {
                            viewModel.selectTier(null)
                            currentIndex = 0
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "ALL",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Tiers S, A, B, C, D - Molded Liquid Glass Droplets
                CardTier.entries.forEach { tier ->
                    val isSelected = selectedTier == tier
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (isSelected) {
                                    Brush.verticalGradient(
                                        listOf(
                                            tier.badgeColor,
                                            tier.badgeColor.copy(alpha = 0.65f)
                                        )
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0x24FFFFFF),
                                            Color(0x1C12121C)
                                        )
                                    )
                                }
                            )
                            .border(
                                1.dp,
                                if (isSelected) {
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xDDFFFFFF),
                                            tier.badgeColor,
                                            Color(0x70FFFFFF)
                                        )
                                    )
                                } else {
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0x40FFFFFF),
                                            Color(0x12FFFFFF),
                                            tier.badgeColor.copy(alpha = 0.35f)
                                        )
                                    )
                                },
                                RoundedCornerShape(50)
                            )
                            .clickable {
                                viewModel.selectTier(tier)
                                currentIndex = 0
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = tier.letter,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // CENTER CARD SHOWCASE
        if (activeCard == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        tint = DeepRed,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (selectedTier != null) "No Tier ${selectedTier?.letter} Cards Yet" else "No Cards in Inventory",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Scan your physical card using the [+] button top-left to add it.",
                        fontSize = 12.sp,
                        color = TextGray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.openScanner() },
                        colors = ButtonDefaults.buttonColors(containerColor = RacingRed)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Scan Physical Card", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Tier Indicator Label outside the card
                Row(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(activeCard.carModel.tier.badgeColor)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "TIER ${activeCard.carModel.tier.letter}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = activeCard.carModel.tier.title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextGray
                        )
                    }

                    Text(
                        text = "${safeIndex + 1} of ${cards.size}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = TextGray
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // The Centered Interactive Card with Picture & Stats Inside
                AnimatedContent(
                    targetState = activeCard,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "center_card_anim"
                ) { card ->
                    HolographicCardView(
                        userCard = card,
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .padding(horizontal = 8.dp),
                        isInteractive = true,
                        showFlipHint = true
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Carousel Carousel Navigation (< >)
                Row(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val prevEnabled = safeIndex > 0
                    val prevModifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                    val styledPrevModifier = if (prevEnabled) {
                        prevModifier
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x35FFFFFF), Color(0x20151524))
                                )
                            )
                            .border(
                                1.dp,
                                Brush.linearGradient(
                                    listOf(Color(0x45FFFFFF), Color(0x15FFFFFF))
                                ),
                                CircleShape
                            )
                    } else {
                        prevModifier.background(Color(0x10FFFFFF))
                    }

                    IconButton(
                        onClick = {
                            if (safeIndex > 0) currentIndex = safeIndex - 1
                        },
                        enabled = prevEnabled,
                        modifier = styledPrevModifier
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous Card",
                            tint = if (prevEnabled) Color.White else Color(0xFF33333E),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Dot indicators with glass beads
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        cards.take(12).forEachIndexed { i, _ ->
                            val isSelected = i == safeIndex
                            val dotModifier = Modifier
                                .size(if (isSelected) 9.dp else 5.dp)
                                .clip(CircleShape)
                            val styledDot = if (isSelected) {
                                dotModifier
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xFFFF3366), Color(0xFFDC2626))
                                        )
                                    )
                                    .border(1.dp, Color(0x80FFFFFF), CircleShape)
                            } else {
                                dotModifier.background(Color(0x40FFFFFF))
                            }
                            Box(modifier = styledDot)
                        }
                    }

                    val nextEnabled = safeIndex < cards.size - 1
                    val nextModifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                    val styledNextModifier = if (nextEnabled) {
                        nextModifier
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x35FFFFFF), Color(0x20151524))
                                )
                            )
                            .border(
                                1.dp,
                                Brush.linearGradient(
                                    listOf(Color(0x45FFFFFF), Color(0x15FFFFFF))
                                ),
                                CircleShape
                            )
                    } else {
                        nextModifier.background(Color(0x10FFFFFF))
                    }

                    IconButton(
                        onClick = {
                            if (safeIndex < cards.size - 1) currentIndex = safeIndex + 1
                        },
                        enabled = nextEnabled,
                        modifier = styledNextModifier
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next Card",
                            tint = if (nextEnabled) Color.White else Color(0xFF33333E),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Primary Action Button: Molded Liquid Glass Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFFF43F5E),
                                    Color(0xFFDC2626),
                                    Color(0xFF881337)
                                )
                            )
                        )
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                listOf(
                                    Color(0x90FFFFFF),
                                    Color(0x40FFFFFF),
                                    Color(0x60EF4444)
                                )
                            ),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { viewModel.inspectCard(activeCard) }
                        .testTag("review_upgrade_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "REVIEW & UPGRADE STATS",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            letterSpacing = 0.6.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
