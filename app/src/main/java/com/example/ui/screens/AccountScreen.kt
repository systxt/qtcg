package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.AutoTcgViewModel
import com.example.ui.theme.BrightRed
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.DeepRed
import com.example.ui.theme.PitchDark
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceBorderRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AccountScreen(
    viewModel: AutoTcgViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val userAccount by viewModel.userAccount.collectAsStateWithLifecycle()
    val cards by viewModel.inventoryCards.collectAsStateWithLifecycle()

    val hapticsEnabled by viewModel.hapticsEnabled.collectAsStateWithLifecycle()
    val foilSheenEnabled by viewModel.foilSheenEnabled.collectAsStateWithLifecycle()
    val audioSfxEnabled by viewModel.audioSfxEnabled.collectAsStateWithLifecycle()

    var showLogoutDialog by remember { mutableStateOf(false) }

    val account = userAccount

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PitchDark)
            .testTag("account_screen")
    ) {
        // TOP HEADER / PILOT BANNER
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF26080C), PitchDark)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Pilot Avatar / Emblem
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(RacingRed, CrimsonRed, DeepRed)
                                    )
                                )
                                .border(2.dp, BrightRed, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (account?.username?.take(2) ?: "QT").uppercase(),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = TextWhite
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "QUANTUM PILOT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp,
                                color = RacingRed
                            )
                            Text(
                                text = account?.username ?: "Pilot",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = TextWhite,
                                modifier = Modifier.testTag("account_username_display")
                            )
                            Text(
                                text = account?.email ?: "Synced User",
                                fontSize = 13.sp,
                                color = TextGray
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            val provider = account?.authProvider ?: "Email"
                            val (badgeIcon, badgeLabel, badgeColor) = when (provider.lowercase()) {
                                "google" -> Triple(R.drawable.ic_google_logo, "Google Linked", Color(0xFF4285F4))
                                "apple" -> Triple(R.drawable.ic_apple_logo, "Apple ID", Color.White)
                                "microsoft" -> Triple(R.drawable.ic_microsoft_logo, "Microsoft Live", Color(0xFF00A4EF))
                                "discord" -> Triple(R.drawable.ic_discord_logo, "Discord ID", Color(0xFF5865F2))
                                else -> Triple(null, "Email Registered", RacingRed)
                            }

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF14141E),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    if (badgeIcon != null) {
                                        Image(
                                            painter = painterResource(id = badgeIcon),
                                            contentDescription = null,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                    }
                                    Text(
                                        text = badgeLabel,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeColor
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stats & Status Strip - Liquid Glass Pods
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0x30FFFFFF),
                                            Color(0x20151522),
                                            Color(0x300D0D14)
                                        )
                                    )
                                )
                                .border(
                                    1.dp,
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0x45FFFFFF),
                                            Color(0x15FFFFFF),
                                            Color(0x40EF4444)
                                        )
                                    ),
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = "GARAGE SIZE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMuted
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${cards.size} Cards",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = TextWhite
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1.2f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0x30FFFFFF),
                                            Color(0x20151522),
                                            Color(0x300D0D14)
                                        )
                                    )
                                )
                                .border(
                                    1.dp,
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0x45FFFFFF),
                                            Color(0x15FFFFFF),
                                            Color(0x40EF4444)
                                        )
                                    ),
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = "CLOUD PERSISTENCE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMuted
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF10B981))
                                            .border(1.dp, Color(0x80FFFFFF), CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ACTIVE SYNC",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF10B981)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // CLOUD BACKUP SECTION - Liquid Glass Card
        item {
            SectionHeader(title = "CLOUD BACKUP & RESTORE")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x30FFFFFF),
                                Color(0x22161624),
                                Color(0x300D0D16)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            listOf(
                                Color(0x50FFFFFF),
                                Color(0x18FFFFFF),
                                Color(0x45EF4444),
                                Color(0x15FFFFFF)
                            )
                        ),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(18.dp)
                    .testTag("backup_card")
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF2A0D10)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = null,
                                tint = RacingRed,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Cross-Device Inventory Sync",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            val lastBackup = account?.lastBackupTimestamp?.let {
                                SimpleDateFormat("MMM d, yyyy • HH:mm", Locale.getDefault()).format(Date(it))
                            } ?: "Never"
                            Text(
                                text = "Last backed up: $lastBackup",
                                fontSize = 12.sp,
                                color = TextGray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Your physical QR cards, digital stage upgrades (Turbos, Aero, ECU), and unvaulted trade tokens are synchronized with your Quantum Pilot ID.",
                        fontSize = 12.sp,
                        color = TextGray,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.triggerBackup() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("backup_now_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonRed,
                            contentColor = Color.White
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "BACK UP NOW",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }
        }

        // LINKED SSO & SOCIAL IDENTITIES
        item {
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeader(title = "LINKED SSO & SOCIAL IDENTITIES")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x30FFFFFF),
                                Color(0x20161624),
                                Color(0x300D0D16)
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
                        RoundedCornerShape(18.dp)
                    )
                    .testTag("sso_identities_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val currentProvider = account?.authProvider ?: "Email"

                    // Google Row
                    LinkedProviderRow(
                        name = "Google Account",
                        subtitle = "Cloud card vault & Google Play sync",
                        iconRes = R.drawable.ic_google_logo,
                        isActive = currentProvider.equals("Google", ignoreCase = true),
                        testTag = "link_google_btn",
                        onConnect = {
                            viewModel.signInWithSocial("Google", account?.email, account?.username)
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = SurfaceBorder)

                    // Apple Row
                    LinkedProviderRow(
                        name = "Apple ID",
                        subtitle = "Apple Sign-In & Keychain authentication",
                        iconRes = R.drawable.ic_apple_logo,
                        isActive = currentProvider.equals("Apple", ignoreCase = true),
                        testTag = "link_apple_btn",
                        onConnect = {
                            viewModel.signInWithSocial("Apple", account?.email, account?.username)
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = SurfaceBorder)

                    // Microsoft Row
                    LinkedProviderRow(
                        name = "Microsoft Account",
                        subtitle = "Xbox Network & Live gamer profile",
                        iconRes = R.drawable.ic_microsoft_logo,
                        isActive = currentProvider.equals("Microsoft", ignoreCase = true),
                        testTag = "link_microsoft_btn",
                        onConnect = {
                            viewModel.signInWithSocial("Microsoft", account?.email, account?.username)
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = SurfaceBorder)

                    // Discord Row
                    LinkedProviderRow(
                        name = "Discord ID",
                        subtitle = "Quantum Drivers Club server role sync",
                        iconRes = R.drawable.ic_discord_logo,
                        isActive = currentProvider.equals("Discord", ignoreCase = true),
                        testTag = "link_discord_btn",
                        onConnect = {
                            viewModel.signInWithSocial("Discord", account?.email, account?.username)
                        }
                    )
                }
            }
        }

        // QUANTUM SOCIALS SECTION
        item {
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeader(title = "QUANTUM SOCIALS & COMMUNITY")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SocialItemCard(
                    title = "Discord Server",
                    handle = "discord.gg/quantumtcg",
                    description = "Official Quantum Drivers Club. Chat decks, trade strategies & join weekly events.",
                    buttonLabel = "JOIN SERVER",
                    tag = "discord_link",
                    onClick = { openExternalUrl(context, "https://discord.gg/quantumtcg") }
                )

                SocialItemCard(
                    title = "WhatsApp Community",
                    handle = "chat.whatsapp.com/quantumtcg",
                    description = "Instant physical drop alerts, local trading meetups & peer-to-peer exchanges.",
                    buttonLabel = "OPEN CHAT",
                    tag = "whatsapp_link",
                    onClick = { openExternalUrl(context, "https://chat.whatsapp.com/quantumtcg") }
                )

                SocialItemCard(
                    title = "Instagram Profile",
                    handle = "@quantumtcg",
                    description = "Visual card reveals, hypercar renders, collector unboxings & live community showoffs.",
                    buttonLabel = "FOLLOW",
                    tag = "instagram_link",
                    onClick = { openExternalUrl(context, "https://instagram.com/quantumtcg") }
                )
            }
        }

        // SETTINGS SECTION
        item {
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeader(title = "SETTINGS")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x30FFFFFF),
                                Color(0x20161624),
                                Color(0x300D0D16)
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
                        RoundedCornerShape(18.dp)
                    )
                    .testTag("settings_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Haptic Feedback
                    SettingSwitchRow(
                        icon = Icons.Default.Vibration,
                        title = "Haptic Feedback",
                        subtitle = "Vibrations on card scan, tilt, and stage tuning",
                        checked = hapticsEnabled,
                        onCheckedChange = { viewModel.toggleHaptics() },
                        testTag = "haptic_switch"
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = SurfaceBorder
                    )

                    // 3D Foil Sheen
                    SettingSwitchRow(
                        icon = Icons.Default.AutoAwesome,
                        title = "3D Foil Hologram Sheen",
                        subtitle = "Dynamic holographic reflection shaders on card tilt",
                        checked = foilSheenEnabled,
                        onCheckedChange = { viewModel.toggleFoilSheen() },
                        testTag = "foil_sheen_switch"
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = SurfaceBorder
                    )

                    // Audio SFX
                    SettingSwitchRow(
                        icon = Icons.Default.GraphicEq,
                        title = "Engine & Card Audio SFX",
                        subtitle = "V8/V12 revs on scan unboxing and stage upgrades",
                        checked = audioSfxEnabled,
                        onCheckedChange = { viewModel.toggleAudioSfx() },
                        testTag = "audio_sfx_switch"
                    )
                }
            }
        }

        // LOGOUT & SESSION CONTROL
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { viewModel.openCreateAccount() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("switch_account_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RacingRed,
                        contentColor = Color.White
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CREATE ANOTHER / SWITCH ACCOUNT",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                OutlinedButton(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("logout_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CrimsonRed),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = CrimsonRed
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "LOG OUT OF ACCOUNT",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }
        }

        // APP INFO FOOTER
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "QUANTUMTCG • SYSTEM v1.0.0",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Physical Card Vault • Cross-Device Sync Ready",
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }
        }

        // Dock padding
        item {
            Spacer(modifier = Modifier.height(96.dp))
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    text = "Log Out of Quantum?",
                    fontWeight = FontWeight.Black,
                    color = TextWhite
                )
            },
            text = {
                Text(
                    text = "Your card inventory will remain safely backed up in the cloud. You can log back in anytime with your registered credentials.",
                    color = TextGray,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                ) {
                    Text("LOG OUT", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("CANCEL", color = TextGray)
                }
            },
            containerColor = SurfaceCardElevated,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 1.5.sp,
        color = RacingRed,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}

@Composable
private fun SocialItemCard(
    title: String,
    handle: String,
    description: String,
    buttonLabel: String,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0x30FFFFFF),
                        Color(0x20161624),
                        Color(0x300D0D16)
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
                RoundedCornerShape(16.dp)
            )
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = handle,
                        fontSize = 11.sp,
                        color = RacingRed,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = TextGray,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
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
                    .clickable { onClick() }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = buttonLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(SurfaceDark),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = RacingRed,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = TextGray
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextWhite,
                checkedTrackColor = CrimsonRed,
                uncheckedThumbColor = TextGray,
                uncheckedTrackColor = SurfaceBorder
            )
        )
    }
}

@Composable
private fun LinkedProviderRow(
    name: String,
    subtitle: String,
    iconRes: Int,
    isActive: Boolean,
    testTag: String,
    onConnect: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF14141E))
                .border(1.dp, if (isActive) Color(0xFF10B981) else SurfaceBorder, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = "$name logo",
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = TextGray
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (isActive) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF0D281E),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "CONNECTED",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF10B981),
                        letterSpacing = 0.5.sp
                    )
                }
            }
        } else {
            OutlinedButton(
                onClick = onConnect,
                modifier = Modifier
                    .height(36.dp)
                    .testTag(testTag),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextWhite),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp)
            ) {
                Text(
                    text = "LINK / SWITCH",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

private fun openExternalUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        // Ignored or handle fallback
    }
}
