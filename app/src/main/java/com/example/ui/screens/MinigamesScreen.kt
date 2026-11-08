package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.CarModel
import com.example.model.UserCard
import com.example.model.VehicleDatabase
import com.example.ui.AutoTcgViewModel
import com.example.ui.DragStripRecord
import com.example.ui.RadarTrapRecord
import com.example.ui.components.HolographicCardView
import com.example.ui.components.LiquidBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.theme.BrightRed
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.LegendaryGold
import com.example.ui.theme.LiquidGlassBase
import com.example.ui.theme.LiquidGlassBorder
import com.example.ui.theme.LiquidGlassElevated
import com.example.ui.theme.LiquidGlassHighlight
import com.example.ui.theme.LiquidGlassRedBorder
import com.example.ui.theme.LiquidGlassRedTint
import com.example.ui.theme.PitchDark
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceBorderRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class MinigameMode {
    DRAG_STRIP,
    RADAR_RUN,
    CARD_DUEL
}

@Composable
fun MinigamesScreen(
    viewModel: AutoTcgViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val inventoryCards by viewModel.inventoryCards.collectAsStateWithLifecycle()
    val dragRecord by viewModel.quarterMileRecord.collectAsStateWithLifecycle()
    val radarRecord by viewModel.radarRecord.collectAsStateWithLifecycle()
    val showdownWins by viewModel.showdownWins.collectAsStateWithLifecycle()

    var selectedMode by remember { mutableStateOf(MinigameMode.DRAG_STRIP) }
    var selectedCarIndex by remember { mutableIntStateOf(0) }

    val activeCard: UserCard? = if (inventoryCards.isNotEmpty()) {
        inventoryCards.getOrNull(selectedCarIndex.coerceIn(0, inventoryCards.size - 1))
    } else null

    fun triggerHaptic(durationMs: Long = 60) {
        try {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (_: Exception) {}
    }

    LiquidBackground(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 90.dp)
                .testTag("minigames_screen")
        ) {
            // Top Liquid Glass Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x40252538),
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
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "QUANTUM ARENA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.6.sp,
                            color = RacingRed
                        )
                        Text(
                            text = "Minigames & Telemetry",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black,
                            color = TextWhite
                        )
                    }

                    // Trophy Pill showing Wins
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x35FFD700), Color(0x1522222E))
                                )
                            )
                            .border(
                                1.dp,
                                Brush.linearGradient(
                                    listOf(Color(0x80FFD700), Color(0x20FFFFFF))
                                ),
                                RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = LegendaryGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$showdownWins WINS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = LegendaryGold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Game Mode Tabs: DRAG STRIP, RADAR RUN, CARD DUEL
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GameModePill(
                    title = "1/4 MILE DRAG",
                    icon = Icons.Default.Timer,
                    isSelected = selectedMode == MinigameMode.DRAG_STRIP,
                    testTag = "mode_drag_strip",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        selectedMode = MinigameMode.DRAG_STRIP
                        triggerHaptic(30)
                    }
                )

                GameModePill(
                    title = "RADAR TRAP",
                    icon = Icons.Default.Speed,
                    isSelected = selectedMode == MinigameMode.RADAR_RUN,
                    testTag = "mode_radar_run",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        selectedMode = MinigameMode.RADAR_RUN
                        triggerHaptic(30)
                    }
                )

                GameModePill(
                    title = "CARD DUEL",
                    icon = Icons.AutoMirrored.Filled.CompareArrows,
                    isSelected = selectedMode == MinigameMode.CARD_DUEL,
                    testTag = "mode_card_duel",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        selectedMode = MinigameMode.CARD_DUEL
                        triggerHaptic(30)
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Active Vehicle Selector Strip
            if (inventoryCards.isNotEmpty() && activeCard != null) {
                VehicleSelectorSection(
                    cards = inventoryCards,
                    selectedCard = activeCard,
                    onSelect = { index ->
                        selectedCarIndex = index
                        triggerHaptic(25)
                    }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Render selected game
            when (selectedMode) {
                MinigameMode.DRAG_STRIP -> {
                    DragStripMinigame(
                        activeCard = activeCard,
                        bestRecord = dragRecord,
                        onRecordRun = { viewModel.recordDragStripRun(it) },
                        onHaptic = { triggerHaptic(it) }
                    )
                }
                MinigameMode.RADAR_RUN -> {
                    RadarRunMinigame(
                        activeCard = activeCard,
                        bestRecord = radarRecord,
                        onRecordRun = { viewModel.recordRadarRun(it) },
                        onHaptic = { triggerHaptic(it) }
                    )
                }
                MinigameMode.CARD_DUEL -> {
                    CardShowdownMinigame(
                        activeCard = activeCard,
                        allCards = inventoryCards,
                        wins = showdownWins,
                        onWin = { viewModel.recordShowdownWin() },
                        onHaptic = { triggerHaptic(it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun GameModePill(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isSelected) {
                    Brush.verticalGradient(
                        listOf(Color(0xFFF43F5E), Color(0xFFDC2626), Color(0xFF881337))
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(Color(0x30FFFFFF), Color(0x18181826))
                    )
                }
            )
            .border(
                1.dp,
                Brush.linearGradient(
                    if (isSelected) listOf(Color(0x95FFFFFF), Color(0x60EF4444))
                    else listOf(Color(0x35FFFFFF), Color(0x12FFFFFF))
                ),
                RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 4.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color.White else TextGray,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                color = if (isSelected) Color.White else TextGray,
                letterSpacing = 0.5.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun VehicleSelectorSection(
    cards: List<UserCard>,
    selectedCard: UserCard,
    onSelect: (Int) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SELECTED PILOT VEHICLE",
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = RacingRed
            )
            Text(
                text = "Tier ${selectedCard.carModel.tier.letter} • ${selectedCard.currentHp} HP",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = TextWhite
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(cards.size) { index ->
                val card = cards[index]
                val isSelected = card.instanceId == selectedCard.instanceId

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) {
                                Brush.verticalGradient(
                                    listOf(Color(0x40FF2244), Color(0x25161624))
                                )
                            } else {
                                Brush.verticalGradient(
                                    listOf(Color(0x20FFFFFF), Color(0x10151522))
                                )
                            }
                        )
                        .border(
                            1.dp,
                            if (isSelected) Brush.verticalGradient(listOf(Color(0x90FFFFFF), RacingRed))
                            else Brush.verticalGradient(listOf(Color(0x25FFFFFF), Color.Transparent)),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelect(index) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("car_selector_$index")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(card.carModel.tier.badgeColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = card.carModel.fullName,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                            color = if (isSelected) Color.White else TextGray
                        )
                    }
                }
            }
        }
    }
}

/* =========================================================================================
   1. QUARTER-MILE DRAG STRIP MINIGAME
   ========================================================================================= */

private enum class DragRaceStage {
    READY,
    STAGING,
    COUNTDOWN_1,
    COUNTDOWN_2,
    COUNTDOWN_3,
    GREEN_LIGHT,
    RACING,
    FINISHED,
    FALSE_START
}

@Composable
private fun DragStripMinigame(
    activeCard: UserCard?,
    bestRecord: DragStripRecord?,
    onRecordRun: (DragStripRecord) -> Unit,
    onHaptic: (Long) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var stage by remember { mutableStateOf(DragRaceStage.READY) }
    var speedMph by remember { mutableFloatStateOf(0f) }
    var rpm by remember { mutableFloatStateOf(1000f) }
    var currentGear by remember { mutableIntStateOf(1) }
    var distanceFeet by remember { mutableFloatStateOf(0f) }
    var elapsedSeconds by remember { mutableFloatStateOf(0f) }
    var reactionTimeSec by remember { mutableFloatStateOf(0f) }
    var launchTimestamp by remember { mutableLongStateOf(0L) }
    var greenTimestamp by remember { mutableLongStateOf(0L) }
    var perfectShifts by remember { mutableIntStateOf(0) }
    var timeSlip by remember { mutableStateOf<DragStripRecord?>(null) }

    val baseHp = activeCard?.currentHp ?: 500
    val weightLbs = activeCard?.carModel?.weightLbs ?: 3200

    // Reset race
    fun resetRace() {
        stage = DragRaceStage.READY
        speedMph = 0f
        rpm = 1000f
        currentGear = 1
        distanceFeet = 0f
        elapsedSeconds = 0f
        reactionTimeSec = 0f
        perfectShifts = 0
        timeSlip = null
    }

    // Launch countdown flow
    fun startCountdown() {
        resetRace()
        stage = DragRaceStage.STAGING
        coroutineScope.launch {
            delay(600)
            stage = DragRaceStage.COUNTDOWN_1
            onHaptic(40)
            delay(500)
            stage = DragRaceStage.COUNTDOWN_2
            onHaptic(40)
            delay(500)
            stage = DragRaceStage.COUNTDOWN_3
            onHaptic(40)
            delay(500)
            stage = DragRaceStage.GREEN_LIGHT
            greenTimestamp = System.currentTimeMillis()
            onHaptic(100)
        }
    }

    // Engine physics loop while racing
    LaunchedEffect(stage) {
        if (stage == DragRaceStage.RACING) {
            val startTime = System.currentTimeMillis()
            while (stage == DragRaceStage.RACING && distanceFeet < 1320f) {
                delay(30)
                val dt = 0.030f
                elapsedSeconds += dt

                // RPM acceleration curve
                val hpFactor = baseHp / 500f
                val gearRatio = 4.2f / currentGear
                val rpmIncrease = (1600f * hpFactor * gearRatio + (perfectShifts * 200f)) * dt
                rpm = min(8800f, rpm + rpmIncrease)

                // Speed calculation based on RPM and gear
                val targetSpeed = (rpm / 8500f) * (60f * currentGear)
                speedMph = max(speedMph, targetSpeed)

                // Feet traveled = speed (mph to ft/s is * 1.46667)
                distanceFeet += (speedMph * 1.46667f) * dt

                // Finish line check (1/4 mile = 1320 feet)
                if (distanceFeet >= 1320f) {
                    stage = DragRaceStage.FINISHED
                    val finalEt = elapsedSeconds
                    val finalTrapSpeed = speedMph.toInt()
                    val record = DragStripRecord(
                        carName = activeCard?.carModel?.fullName ?: "Tuned Racer",
                        etSeconds = finalEt,
                        trapSpeedMph = finalTrapSpeed,
                        reactionTimeSec = reactionTimeSec
                    )
                    timeSlip = record
                    onRecordRun(record)
                    onHaptic(200)
                    break
                }
            }
        }
    }

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        // Christmas Tree Drag Lights in Liquid Glass
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "PROFESSIONAL 1/4 MILE CHRISTMAS TREE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = RacingRed
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Light row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DragLight(
                        color = Color(0xFFFBBF24),
                        isOn = stage == DragRaceStage.COUNTDOWN_1 || stage == DragRaceStage.COUNTDOWN_2 || stage == DragRaceStage.COUNTDOWN_3,
                        label = "AMBER 1"
                    )
                    DragLight(
                        color = Color(0xFFFBBF24),
                        isOn = stage == DragRaceStage.COUNTDOWN_2 || stage == DragRaceStage.COUNTDOWN_3,
                        label = "AMBER 2"
                    )
                    DragLight(
                        color = Color(0xFFFBBF24),
                        isOn = stage == DragRaceStage.COUNTDOWN_3,
                        label = "AMBER 3"
                    )
                    DragLight(
                        color = Color(0xFF10B981),
                        isOn = stage == DragRaceStage.GREEN_LIGHT || stage == DragRaceStage.RACING,
                        label = "GREEN"
                    )
                    DragLight(
                        color = BrightRed,
                        isOn = stage == DragRaceStage.FALSE_START,
                        label = "RED FOUL"
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Stage status label
                Text(
                    text = when (stage) {
                        DragRaceStage.READY -> "TAP 'STAGE & START COUNTDOWN' TO BEGIN"
                        DragRaceStage.STAGING -> "PRE-STAGE LIGHTS ACTIVE • GET READY"
                        DragRaceStage.COUNTDOWN_1 -> "PREPARE TO LAUNCH..."
                        DragRaceStage.COUNTDOWN_2 -> "STAGING BOOST..."
                        DragRaceStage.COUNTDOWN_3 -> "WATCH FOR GREEN..."
                        DragRaceStage.GREEN_LIGHT -> "GREEN LIGHT! LAUNCH NOW!"
                        DragRaceStage.RACING -> "1/4 MILE RUN IN PROGRESS • TIME YOUR SHIFTS!"
                        DragRaceStage.FINISHED -> "RUN COMPLETE! CHECK TIME SLIP BELOW"
                        DragRaceStage.FALSE_START -> "RED LIGHT FOUL! LAUNCHED BEFORE GREEN"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (stage) {
                        DragRaceStage.GREEN_LIGHT -> Color(0xFF10B981)
                        DragRaceStage.FALSE_START -> BrightRed
                        else -> TextWhite
                    },
                    letterSpacing = 0.5.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Race Telemetry & Gauge Display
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
                    Column {
                        Text(
                            text = "SPEED",
                            fontSize = 10.sp,
                            color = TextGray,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${speedMph.toInt()} MPH",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = TextWhite
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "GEAR",
                            fontSize = 10.sp,
                            color = TextGray,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(RacingRed)
                                .padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "G$currentGear",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "DISTANCE",
                            fontSize = 10.sp,
                            color = TextGray,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${distanceFeet.toInt()} / 1320 FT",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = LegendaryGold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // RPM Gauge Bar with Shift Zone Highlight (Green band between 6800 - 8200 RPM)
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "TACHOMETER: ${rpm.toInt()} RPM",
                            fontSize = 10.sp,
                            color = if (rpm in 6800f..8200f) Color(0xFF10B981) else TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        if (rpm in 6800f..8200f && stage == DragRaceStage.RACING) {
                            Text(
                                text = "SHIFT NOW! (PERFECT ZONE)",
                                fontSize = 10.sp,
                                color = Color(0xFF10B981),
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    val rpmFraction = (rpm / 8800f).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF151522))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(rpmFraction)
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF3B82F6),
                                            Color(0xFF10B981),
                                            if (rpm > 8200f) BrightRed else Color(0xFFF59E0B)
                                        )
                                    )
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Interactive Action Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (stage == DragRaceStage.READY || stage == DragRaceStage.FINISHED || stage == DragRaceStage.FALSE_START) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(RacingRed, CrimsonRed)
                                    )
                                )
                                .border(
                                    1.dp,
                                    Brush.verticalGradient(
                                        listOf(Color(0x80FFFFFF), Color(0x30FFFFFF), RacingRed)
                                    ),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { startCountdown() }
                                .testTag("start_drag_race_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (stage == DragRaceStage.READY) "STAGE & START COUNTDOWN" else "RACE AGAIN",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    } else if (stage == DragRaceStage.GREEN_LIGHT || stage == DragRaceStage.COUNTDOWN_1 || stage == DragRaceStage.COUNTDOWN_2 || stage == DragRaceStage.COUNTDOWN_3) {
                        // Launch Trigger Button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF10B981), Color(0xFF059669))
                                    )
                                )
                                .border(
                                    1.5.dp,
                                    Brush.verticalGradient(
                                        listOf(Color.White, Color(0x5010B981))
                                    ),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    if (stage == DragRaceStage.GREEN_LIGHT) {
                                        launchTimestamp = System.currentTimeMillis()
                                        reactionTimeSec = max(0.01f, (launchTimestamp - greenTimestamp) / 1000f)
                                        stage = DragRaceStage.RACING
                                        onHaptic(120)
                                    } else {
                                        stage = DragRaceStage.FALSE_START
                                        onHaptic(250)
                                    }
                                }
                                .testTag("launch_car_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "LAUNCH CAR NOW!",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                        }
                    } else if (stage == DragRaceStage.RACING) {
                        // Shifter Button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (rpm in 6800f..8200f) {
                                        Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF047857)))
                                    } else {
                                        Brush.horizontalGradient(listOf(RacingRed, CrimsonRed))
                                    }
                                )
                                .border(
                                    1.dp,
                                    Brush.verticalGradient(listOf(Color.White, Color(0x30FFFFFF))),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    if (currentGear < 6) {
                                        val isPerfect = rpm in 6800f..8200f
                                        if (isPerfect) perfectShifts++
                                        currentGear++
                                        rpm = max(4200f, rpm - 2400f)
                                        onHaptic(if (isPerfect) 80 else 40)
                                    }
                                }
                                .testTag("shift_gear_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (currentGear < 6) "SHIFT GEAR (+G${currentGear + 1})" else "FINAL GEAR (REDLINE)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Time Slip Record Card
        if (timeSlip != null) {
            val slip = timeSlip!!
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                backgroundColor = LiquidGlassRedTint,
                borderColor = LiquidGlassRedBorder
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "OFFICIAL NHRA-SPEC 1/4 MILE TIME SLIP",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = RacingRed,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = slip.carName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = TextWhite
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        TimeSlipStat(label = "1/4 MILE ET", value = "${"%.3f".format(slip.etSeconds)}s", highlight = true)
                        TimeSlipStat(label = "TRAP SPEED", value = "${slip.trapSpeedMph} MPH", highlight = false)
                        TimeSlipStat(label = "REACTION", value = "+${"%.3f".format(slip.reactionTimeSec)}s", highlight = false)
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // All-Time Best 1/4 Mile Record
        bestRecord?.let { record ->
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = null, tint = LegendaryGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(text = "PERSONAL BEST ET", fontSize = 10.sp, fontWeight = FontWeight.Black, color = LegendaryGold)
                            Text(text = record.carName, fontSize = 12.sp, color = TextWhite, fontWeight = FontWeight.Bold)
                        }
                    }

                    Text(
                        text = "${"%.3f".format(record.etSeconds)}s @ ${record.trapSpeedMph} MPH",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = LegendaryGold
                    )
                }
            }
        }
    }
}

@Composable
private fun DragLight(
    color: Color,
    isOn: Boolean,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (isOn) color else color.copy(alpha = 0.2f))
                .border(
                    width = 1.5.dp,
                    color = if (isOn) Color.White else Color(0x35FFFFFF),
                    shape = CircleShape
                )
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            color = if (isOn) Color.White else TextGray
        )
    }
}

@Composable
private fun TimeSlipStat(
    label: String,
    value: String,
    highlight: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 10.sp, color = TextGray, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = if (highlight) 20.sp else 16.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            color = if (highlight) Color(0xFF10B981) else TextWhite
        )
    }
}

/* =========================================================================================
   2. APEX RADAR RUN (TOP SPEED SPEED TRAP) MINIGAME
   ========================================================================================= */

@Composable
private fun RadarRunMinigame(
    activeCard: UserCard?,
    bestRecord: RadarTrapRecord?,
    onRecordRun: (RadarTrapRecord) -> Unit,
    onHaptic: (Long) -> Unit
) {
    var isAccelerating by remember { mutableStateOf(false) }
    var currentSpeed by remember { mutableFloatStateOf(0f) }
    var distanceTraveled by remember { mutableFloatStateOf(0f) }
    var boostHeat by remember { mutableFloatStateOf(0f) }
    var isTrapTriggered by remember { mutableStateOf(false) }
    var officialRadarTicket by remember { mutableStateOf<RadarTrapRecord?>(null) }
    var isCameraFlashing by remember { mutableStateOf(false) }

    val topSpeedCeiling = (activeCard?.currentTopSpeedMph ?: 215).toFloat()

    // Physics acceleration loop
    LaunchedEffect(isAccelerating) {
        if (isAccelerating && !isTrapTriggered) {
            while (isAccelerating && distanceTraveled < 10560f) { // 2 miles = 10560 ft
                delay(30)
                val dt = 0.030f
                val accel = max(3f, (topSpeedCeiling - currentSpeed) * 0.08f)
                currentSpeed = min(topSpeedCeiling + (boostHeat * 0.15f), currentSpeed + accel * dt)
                distanceTraveled += (currentSpeed * 1.46667f) * dt
                boostHeat = min(100f, boostHeat + 1.2f)

                if (distanceTraveled >= 10000f && !isTrapTriggered) {
                    // Trigger radar speed camera!
                    isTrapTriggered = true
                    isCameraFlashing = true
                    onHaptic(200)
                    val finalSpeed = currentSpeed.toInt()
                    val record = RadarTrapRecord(
                        carName = activeCard?.carModel?.fullName ?: "Apex Racer",
                        speedMph = finalSpeed
                    )
                    officialRadarTicket = record
                    onRecordRun(record)
                    delay(300)
                    isCameraFlashing = false
                    break
                }
            }
        }
    }

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        // Radar Trap Banner with Camera Flash Overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    if (isCameraFlashing) {
                        Brush.verticalGradient(listOf(Color.White, Color.White))
                    } else {
                        Brush.verticalGradient(listOf(Color(0x351F1424), Color(0x18100814)))
                    }
                )
                .border(
                    1.dp,
                    Brush.verticalGradient(listOf(Color(0x80FFFFFF), Color(0x30FF2244))),
                    RoundedCornerShape(18.dp)
                )
                .padding(18.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, tint = RacingRed, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "APEX 2-MILE RADAR SPEED TRAP",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = RacingRed
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "${currentSpeed.toInt()} MPH",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = if (currentSpeed > 200f) LegendaryGold else TextWhite
                )

                Text(
                    text = "RUNWAY DISTANCE: ${(distanceTraveled / 5280f).coerceIn(0f, 2f).let { "%.2f".format(it) }} / 2.00 MILES",
                    fontSize = 11.sp,
                    color = TextGray,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Boost Heat Gauge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "TURBO BOOST LOAD", fontSize = 10.sp, color = TextGray, fontWeight = FontWeight.Bold)
                    Text(text = "${boostHeat.toInt()}%", fontSize = 10.sp, color = if (boostHeat > 80f) BrightRed else TextWhite, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF151522))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(boostHeat / 100f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF3B82F6), Color(0xFFF59E0B), BrightRed)
                                )
                            )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hold-to-Throttle Boost Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (isTrapTriggered) {
                        Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF047857)))
                    } else if (isAccelerating) {
                        Brush.horizontalGradient(listOf(Color(0xFFF43F5E), Color(0xFFDC2626)))
                    } else {
                        Brush.horizontalGradient(listOf(RacingRed, CrimsonRed))
                    }
                )
                .border(
                    1.2.dp,
                    Brush.verticalGradient(listOf(Color.White, Color(0x30FFFFFF))),
                    RoundedCornerShape(16.dp)
                )
                .pointerInput(isTrapTriggered) {
                    if (!isTrapTriggered) {
                        detectTapGestures(
                            onPress = {
                                isAccelerating = true
                                onHaptic(50)
                                tryAwaitRelease()
                                isAccelerating = false
                            }
                        )
                    }
                }
                .testTag("radar_throttle_button"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isTrapTriggered) "RADAR TRAP TRIGGERED!"
                else if (isAccelerating) "HOLDING FULL THROTTLE..."
                else "PRESS & HOLD FULL THROTTLE",
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = 0.5.sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Reset Radar Run button if completed
        if (isTrapTriggered) {
            OutlinedButtonCustom(
                text = "Run Radar Trap Again",
                icon = Icons.Default.RestartAlt,
                onClick = {
                    isTrapTriggered = false
                    isAccelerating = false
                    currentSpeed = 0f
                    distanceTraveled = 0f
                    boostHeat = 0f
                    officialRadarTicket = null
                }
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Official Radar Speed Ticket Card
        officialRadarTicket?.let { ticket ->
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                backgroundColor = LiquidGlassRedTint,
                borderColor = LiquidGlassRedBorder
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "RADAR SPEED CITATION & RECORD",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = RacingRed,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = ticket.carName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = TextWhite
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${ticket.speedMph} MPH",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = LegendaryGold
                    )
                    Text(
                        text = "Verified by Apex Optical Speed Sensors",
                        fontSize = 11.sp,
                        color = TextGray
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // All-Time Top Speed Record
        bestRecord?.let { record ->
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Speed, contentDescription = null, tint = LegendaryGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(text = "RADAR TOP SPEED RECORD", fontSize = 10.sp, fontWeight = FontWeight.Black, color = LegendaryGold)
                            Text(text = record.carName, fontSize = 12.sp, color = TextWhite, fontWeight = FontWeight.Bold)
                        }
                    }

                    Text(
                        text = "${record.speedMph} MPH",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = LegendaryGold
                    )
                }
            }
        }
    }
}

/* =========================================================================================
   3. CARD STAT SHOWDOWN (TOP TRUMPS DUEL) MINIGAME
   ========================================================================================= */

private enum class DuelStatCategory(val label: String, val lowerIsBetter: Boolean) {
    HORSEPOWER("Horsepower (HP)", false),
    TOP_SPEED("Top Speed (MPH)", false),
    ACCELERATION("0-60 MPH (Sec)", true),
    LATERAL_GRIP("Lateral Grip (G)", false),
    PERFORMANCE_INDEX("Performance Index", false)
}

@Composable
private fun CardShowdownMinigame(
    activeCard: UserCard?,
    allCards: List<UserCard>,
    wins: Int,
    onWin: () -> Unit,
    onHaptic: (Long) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(DuelStatCategory.HORSEPOWER) }
    var rivalCar by remember { mutableStateOf<CarModel?>(null) }
    var isDuelRevealed by remember { mutableStateOf(false) }
    var duelOutcome by remember { mutableStateOf<String?>(null) } // "VICTORY", "DEFEAT", "DRAW"

    // Pick rival car if null
    LaunchedEffect(Unit) {
        if (rivalCar == null) {
            val allModels = VehicleDatabase.allModels
            rivalCar = allModels[Random.nextInt(allModels.size)]
        }
    }

    fun startNewDuel() {
        val allModels = VehicleDatabase.allModels
        rivalCar = allModels[Random.nextInt(allModels.size)]
        isDuelRevealed = false
        duelOutcome = null
    }

    fun resolveDuel() {
        if (activeCard == null || rivalCar == null) return
        isDuelRevealed = true

        val playerValue: Float = when (selectedCategory) {
            DuelStatCategory.HORSEPOWER -> activeCard.currentHp.toFloat()
            DuelStatCategory.TOP_SPEED -> activeCard.currentTopSpeedMph.toFloat()
            DuelStatCategory.ACCELERATION -> activeCard.currentZeroToSixtySec
            DuelStatCategory.LATERAL_GRIP -> activeCard.currentHandlingG
            DuelStatCategory.PERFORMANCE_INDEX -> activeCard.performanceRating.toFloat()
        }

        val rivalValue: Float = when (selectedCategory) {
            DuelStatCategory.HORSEPOWER -> rivalCar!!.baseHp.toFloat()
            DuelStatCategory.TOP_SPEED -> rivalCar!!.topSpeedMph.toFloat()
            DuelStatCategory.ACCELERATION -> rivalCar!!.zeroToSixtySec
            DuelStatCategory.LATERAL_GRIP -> rivalCar!!.handlingG
            DuelStatCategory.PERFORMANCE_INDEX -> rivalCar!!.baseRating.toFloat()
        }

        if (selectedCategory.lowerIsBetter) {
            if (playerValue < rivalValue) {
                duelOutcome = "VICTORY"
                onWin()
                onHaptic(120)
            } else if (playerValue > rivalValue) {
                duelOutcome = "DEFEAT"
                onHaptic(200)
            } else {
                duelOutcome = "DRAW"
            }
        } else {
            if (playerValue > rivalValue) {
                duelOutcome = "VICTORY"
                onWin()
                onHaptic(120)
            } else if (playerValue < rivalValue) {
                duelOutcome = "DEFEAT"
                onHaptic(200)
            } else {
                duelOutcome = "DRAW"
            }
        }
    }

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        // Duel Arena Header in Liquid Glass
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
                    Column {
                        Text(
                            text = "TOP TRUMPS STAT DUEL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            color = RacingRed
                        )
                        Text(
                            text = "Choose Battle Stat Category",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = TextWhite
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF201628))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$wins WINS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = LegendaryGold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Category selector chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    DuelStatCategory.entries.forEach { category ->
                        val isSelected = selectedCategory == category
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) {
                                        Brush.horizontalGradient(listOf(RacingRed, CrimsonRed))
                                    } else {
                                        Brush.horizontalGradient(listOf(Color(0x30252538), Color(0x15161622)))
                                    }
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) Brush.verticalGradient(listOf(Color.White, Color(0x40FFFFFF)))
                                    else Brush.verticalGradient(listOf(Color(0x20FFFFFF), Color.Transparent)),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    if (!isDuelRevealed) {
                                        selectedCategory = category
                                        onHaptic(20)
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("duel_category_${category.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = category.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                    color = if (isSelected) Color.White else TextGray
                                )

                                if (isSelected) {
                                    Text(
                                        text = "SELECTED",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Side-by-side card battle view
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Your Card Tile
            LiquidGlassCard(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "YOUR CARD", fontSize = 9.sp, fontWeight = FontWeight.Black, color = RacingRed)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = activeCard?.carModel?.fullName ?: "Pilot Car",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = TextWhite,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val playerDisplayVal = when (selectedCategory) {
                        DuelStatCategory.HORSEPOWER -> "${activeCard?.currentHp ?: 0} HP"
                        DuelStatCategory.TOP_SPEED -> "${activeCard?.currentTopSpeedMph ?: 0} MPH"
                        DuelStatCategory.ACCELERATION -> "${"%.2f".format(activeCard?.currentZeroToSixtySec ?: 0f)}s"
                        DuelStatCategory.LATERAL_GRIP -> "${"%.2f".format(activeCard?.currentHandlingG ?: 0f)} G"
                        DuelStatCategory.PERFORMANCE_INDEX -> "${activeCard?.performanceRating ?: 0}"
                    }

                    Text(
                        text = playerDisplayVal,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF10B981)
                    )
                }
            }

            // Rival Card Tile
            LiquidGlassCard(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "RIVAL CHALLENGER", fontSize = 9.sp, fontWeight = FontWeight.Black, color = LegendaryGold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isDuelRevealed) rivalCar?.fullName ?: "Opponent" else "??? (Hidden)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDuelRevealed) TextWhite else TextGray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val rivalDisplayVal = if (isDuelRevealed && rivalCar != null) {
                        when (selectedCategory) {
                            DuelStatCategory.HORSEPOWER -> "${rivalCar!!.baseHp} HP"
                            DuelStatCategory.TOP_SPEED -> "${rivalCar!!.topSpeedMph} MPH"
                            DuelStatCategory.ACCELERATION -> "${"%.2f".format(rivalCar!!.zeroToSixtySec)}s"
                            DuelStatCategory.LATERAL_GRIP -> "${"%.2f".format(rivalCar!!.handlingG)} G"
                            DuelStatCategory.PERFORMANCE_INDEX -> "${rivalCar!!.baseRating}"
                        }
                    } else "???"

                    Text(
                        text = rivalDisplayVal,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = if (isDuelRevealed) LegendaryGold else TextGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Outcome Banner
        if (duelOutcome != null) {
            val outcome = duelOutcome!!
            val isWin = outcome == "VICTORY"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isWin) Brush.horizontalGradient(listOf(Color(0xFF047857), Color(0xFF10B981)))
                        else Brush.horizontalGradient(listOf(Color(0xFF7F1D1D), BrightRed))
                    )
                    .border(
                        1.dp,
                        Brush.verticalGradient(listOf(Color.White, Color(0x40FFFFFF))),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isWin) "🏆 VICTORY! YOUR CAR OUTPERFORMED THE RIVAL" else "❌ DEFEAT! RIVAL TOOK THE ROUND",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 0.5.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Action Button: REVEAL DUEL or NEXT CHALLENGER
        if (!isDuelRevealed) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.horizontalGradient(listOf(RacingRed, CrimsonRed)))
                    .border(
                        1.dp,
                        Brush.verticalGradient(listOf(Color.White, Color(0x30FFFFFF))),
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { resolveDuel() }
                    .testTag("reveal_duel_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "REVEAL & BATTLE STATS",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF252538), Color(0xFF151522))))
                    .border(
                        1.dp,
                        Brush.verticalGradient(listOf(Color(0x60FFFFFF), Color(0x20FFFFFF))),
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { startNewDuel() }
                    .testTag("next_duel_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "NEXT CHALLENGER",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}

@Composable
private fun OutlinedButtonCustom(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(LiquidGlassElevated)
            .border(
                1.dp,
                Brush.verticalGradient(listOf(Color(0x60FFFFFF), Color(0x15FFFFFF))),
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = RacingRed, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = text, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextWhite)
        }
    }
}
