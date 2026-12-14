package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.MinigameView
import com.example.ui.AutoTcgViewModel
import com.example.ui.QuantumScreen
import com.example.ui.QuantumTab
import com.example.ui.components.LiquidBackground
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CardDetailScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.MinigamesScreen
import com.example.ui.screens.RevealCelebrationSheet
import com.example.ui.screens.ScannerScreen
import com.example.ui.theme.AutoTcgTheme
import com.example.ui.theme.BrightRed
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.PitchDark
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SurfaceBorderRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextWhite

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AutoTcgTheme {
                AutoTcgApp()
            }
        }
    }
}

@Composable
fun AutoTcgApp(
    viewModel: AutoTcgViewModel = viewModel()
) {
    val isCheckingAuth by viewModel.isCheckingAuth.collectAsStateWithLifecycle()
    val userAccount by viewModel.userAccount.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val inspectedCard by viewModel.inspectedCard.collectAsStateWithLifecycle()
    val revealedCard by viewModel.revealedCard.collectAsStateWithLifecycle()
    val scannerMessage by viewModel.scannerMessage.collectAsStateWithLifecycle()
    val connectionToast by viewModel.appwriteConnectionToast.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(connectionToast) {
        connectionToast?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.clearConnectionToast()
        }
    }

    LaunchedEffect(scannerMessage) {
        scannerMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    val activeMinigameView by viewModel.activeMinigameView.collectAsStateWithLifecycle()
    val requiresSignInFirst = !isCheckingAuth && userAccount == null

    if (!requiresSignInFirst && !isCheckingAuth) {
        when (currentScreen) {
            QuantumScreen.SCANNER -> {
                BackHandler { viewModel.closeScanner() }
            }
            QuantumScreen.CARD_DETAIL -> {
                BackHandler { viewModel.closeInspection() }
            }
            QuantumScreen.CREATE_ACCOUNT -> {
                BackHandler { viewModel.closeCreateAccount() }
            }
            QuantumScreen.MAIN_DOCK -> {
                if (currentTab == QuantumTab.MINIGAMES && activeMinigameView != MinigameView.MENU) {
                    BackHandler { viewModel.returnToMinigameMenu() }
                }
            }
        }
    }

    LiquidBackground {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                val showDock = !isCheckingAuth && (
                    requiresSignInFirst ||
                        currentScreen == QuantumScreen.MAIN_DOCK ||
                        currentScreen == QuantumScreen.CREATE_ACCOUNT
                    )
                if (showDock) {
                    QuantumBottomDock(
                        currentTab = if (requiresSignInFirst) QuantumTab.INVENTORY else currentTab,
                        onSelectTab = {
                            if (!requiresSignInFirst) {
                                viewModel.selectTab(it)
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when {
                    isCheckingAuth -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            androidx.compose.material3.CircularProgressIndicator(
                                color = RacingRed,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    requiresSignInFirst -> {
                        InventoryScreen(viewModel = viewModel)
                        AuthScreen(
                            viewModel = viewModel,
                            onDismiss = null
                        )
                    }
                    else -> {
                        when (currentScreen) {
                            QuantumScreen.MAIN_DOCK,
                            QuantumScreen.CREATE_ACCOUNT -> {
                                when (currentTab) {
                                    QuantumTab.INVENTORY -> {
                                        InventoryScreen(viewModel = viewModel)
                                    }
                                    QuantumTab.MINIGAMES -> {
                                        MinigamesScreen(viewModel = viewModel)
                                    }
                                    QuantumTab.ACCOUNT -> {
                                        AccountScreen(viewModel = viewModel)
                                    }
                                }
                            }
                            QuantumScreen.SCANNER -> {
                                ScannerScreen(viewModel = viewModel)
                            }
                            QuantumScreen.CARD_DETAIL -> {
                                inspectedCard?.let { card ->
                                    CardDetailScreen(
                                        userCard = card,
                                        viewModel = viewModel
                                    )
                                } ?: run {
                                    InventoryScreen(viewModel = viewModel)
                                }
                            }
                        }

                        if (currentScreen == QuantumScreen.CREATE_ACCOUNT) {
                            AuthScreen(
                                viewModel = viewModel,
                                onDismiss = { viewModel.closeCreateAccount() }
                            )
                        }

                        revealedCard?.let { card ->
                            RevealCelebrationSheet(
                                userCard = card,
                                onDismiss = { viewModel.dismissReveal() },
                                onInspectCard = { viewModel.inspectCard(it) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuantumBottomDock(
    currentTab: QuantumTab,
    onSelectTab: (QuantumTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val dockShape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
    val glassBorderBrush = androidx.compose.ui.graphics.Brush.verticalGradient(
        listOf(
            Color(0x16FFFFFF),
            Color(0x06FFFFFF),
            Color.Transparent
        )
    )
    val glassBackground = androidx.compose.ui.graphics.Brush.verticalGradient(
        listOf(
            Color(0x2812121A),
            Color(0x8808080C)
        )
    )

    NavigationBar(
        modifier = modifier
            .clip(dockShape)
            .background(glassBackground)
            .border(1.dp, glassBorderBrush, dockShape)
            .testTag("bottom_dock"),
        containerColor = Color.Transparent,
        windowInsets = WindowInsets.navigationBars
    ) {
        val dockColors = NavigationBarItemDefaults.colors(
            selectedIconColor = RacingRed,
            selectedTextColor = TextWhite,
            indicatorColor = Color(0x18EF4444),
            unselectedIconColor = Color(0xFF71717A),
            unselectedTextColor = Color(0xFF71717A)
        )

        // Tab 1: Inventory
        NavigationBarItem(
            selected = currentTab == QuantumTab.INVENTORY,
            onClick = { onSelectTab(QuantumTab.INVENTORY) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Style,
                    contentDescription = "Inventory",
                    modifier = Modifier.size(20.dp)
                )
            },
            label = {
                Text(
                    text = "Inventory",
                    fontSize = 11.sp,
                    fontWeight = if (currentTab == QuantumTab.INVENTORY) FontWeight.SemiBold else FontWeight.Normal
                )
            },
            colors = dockColors,
            modifier = Modifier.testTag("tab_inventory")
        )

        // Tab 2: Minigames (Lucky Box & Stat Battle)
        NavigationBarItem(
            selected = currentTab == QuantumTab.MINIGAMES,
            onClick = { onSelectTab(QuantumTab.MINIGAMES) },
            icon = {
                Icon(
                    imageVector = Icons.Default.SportsEsports,
                    contentDescription = "Arcade",
                    modifier = Modifier.size(20.dp)
                )
            },
            label = {
                Text(
                    text = "Arcade",
                    fontSize = 11.sp,
                    fontWeight = if (currentTab == QuantumTab.MINIGAMES) FontWeight.SemiBold else FontWeight.Normal
                )
            },
            colors = dockColors,
            modifier = Modifier.testTag("tab_minigames")
        )

        // Tab 3: Account
        NavigationBarItem(
            selected = currentTab == QuantumTab.ACCOUNT,
            onClick = { onSelectTab(QuantumTab.ACCOUNT) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Account",
                    modifier = Modifier.size(20.dp)
                )
            },
            label = {
                Text(
                    text = "Account",
                    fontSize = 11.sp,
                    fontWeight = if (currentTab == QuantumTab.ACCOUNT) FontWeight.SemiBold else FontWeight.Normal
                )
            },
            colors = dockColors,
            modifier = Modifier.testTag("tab_account")
        )
    }
}
