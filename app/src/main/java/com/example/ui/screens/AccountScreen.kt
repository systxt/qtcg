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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.example.data.findComponentActivity
import com.example.ui.AutoTcgViewModel
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCardElevated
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
    val activity = remember(context) { context.findComponentActivity() }
    val userAccount by viewModel.userAccount.collectAsStateWithLifecycle()
    val cards by viewModel.inventoryCards.collectAsStateWithLifecycle()

    val hapticsEnabled by viewModel.hapticsEnabled.collectAsStateWithLifecycle()
    val foilSheenEnabled by viewModel.foilSheenEnabled.collectAsStateWithLifecycle()
    val audioSfxEnabled by viewModel.audioSfxEnabled.collectAsStateWithLifecycle()
    val luckyBoxesOpened by viewModel.luckyBoxesOpenedCount.collectAsStateWithLifecycle()
    val statBattlesWon by viewModel.statBattlesWonCount.collectAsStateWithLifecycle()

    var showLogoutDialog by remember { mutableStateOf(false) }

    val account = userAccount

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("account_screen")
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0x0EFFFFFF))
                            .border(1.dp, Color(0x1CFFFFFF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (account?.username?.take(2) ?: "QT").uppercase(),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextWhite
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = account?.username ?: "Driver",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextWhite,
                            modifier = Modifier.testTag("account_username_display")
                        )
                        Text(
                            text = account?.email ?: "Synced Account",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }

                    Text(
                        text = account?.authProvider ?: "Email",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = RacingRed,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x14EF4444))
                            .border(1.dp, Color(0x30EF4444), RoundedCornerShape(8.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x0AFFFFFF))
                        .border(1.dp, Color(0x12FFFFFF), RoundedCornerShape(14.dp))
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    AccountStatCell(label = "Cards", value = "${cards.size}")
                    AccountStatCell(label = "Sync", value = "Active", valueColor = Color(0xFF10B981))
                    AccountStatCell(label = "Boxes", value = "$luckyBoxesOpened")
                    AccountStatCell(label = "Wins", value = "$statBattlesWon")
                }
            }
            HorizontalDivider(color = Color(0x10FFFFFF))
        }

        // Cloud Sync
        item {
            Spacer(modifier = Modifier.height(14.dp))
            SectionHeader(title = "Cloud Sync")
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .testTag("backup_card"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Inventory Backup",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextWhite
                        )
                        val lastBackup = account?.lastBackupTimestamp?.let {
                            SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(it))
                        } ?: "Active"
                        Text(
                            text = "Last synced: $lastBackup",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x16EF4444))
                            .border(1.dp, Color(0x38EF4444), RoundedCornerShape(10.dp))
                            .clickable { viewModel.triggerBackup() }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("backup_now_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = null,
                                tint = RacingRed,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Sync",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextWhite
                            )
                        }
                    }
                }
            }
        }

        // Linked SSO Identities
        item {
            Spacer(modifier = Modifier.height(14.dp))
            SectionHeader(title = "Linked Accounts")
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .testTag("sso_identities_card"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                    val currentProvider = account?.authProvider ?: "Email"

                    LinkedProviderRow(
                        name = "Google",
                        iconRes = R.drawable.ic_google_logo,
                        isActive = currentProvider.equals("Google", ignoreCase = true),
                        testTag = "link_google_btn",
                        onConnect = { activity?.let { viewModel.signInWithAppwriteOAuth(it, "Google") } }
                    )
                    HorizontalDivider(color = Color(0x10FFFFFF))
                    LinkedProviderRow(
                        name = "Apple",
                        iconRes = R.drawable.ic_apple_logo,
                        isActive = currentProvider.equals("Apple", ignoreCase = true),
                        testTag = "link_apple_btn",
                        onConnect = { activity?.let { viewModel.signInWithAppwriteOAuth(it, "Apple") } }
                    )
                    HorizontalDivider(color = Color(0x10FFFFFF))
                    LinkedProviderRow(
                        name = "Microsoft",
                        iconRes = R.drawable.ic_microsoft_logo,
                        isActive = currentProvider.equals("Microsoft", ignoreCase = true),
                        testTag = "link_microsoft_btn",
                        onConnect = { activity?.let { viewModel.signInWithAppwriteOAuth(it, "Microsoft") } }
                    )
                    HorizontalDivider(color = Color(0x10FFFFFF))
                    LinkedProviderRow(
                        name = "Discord",
                        iconRes = R.drawable.ic_discord_logo,
                        isActive = currentProvider.equals("Discord", ignoreCase = true),
                        testTag = "link_discord_btn",
                        onConnect = { activity?.let { viewModel.signInWithAppwriteOAuth(it, "Discord") } }
                    )
                }
            }
        }

        // Community
        item {
            Spacer(modifier = Modifier.height(14.dp))
            SectionHeader(title = "Community")
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                    SocialRow(
                        title = "Discord",
                        handle = "discord.gg/quantumtcg",
                        tag = "discord_link",
                        onClick = { openExternalUrl(context, "https://discord.gg/quantumtcg") }
                    )
                    HorizontalDivider(color = Color(0x10FFFFFF))
                    SocialRow(
                        title = "WhatsApp",
                        handle = "chat.whatsapp.com/quantumtcg",
                        tag = "whatsapp_link",
                        onClick = { openExternalUrl(context, "https://chat.whatsapp.com/quantumtcg") }
                    )
                    HorizontalDivider(color = Color(0x10FFFFFF))
                    SocialRow(
                        title = "Instagram",
                        handle = "@quantumtcg",
                        tag = "instagram_link",
                        onClick = { openExternalUrl(context, "https://instagram.com/quantumtcg") }
                    )
                }
            }
        }

        // Settings
        item {
            Spacer(modifier = Modifier.height(14.dp))
            SectionHeader(title = "Settings")
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .testTag("settings_card"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                    SettingSwitchRow(
                        icon = Icons.Default.Vibration,
                        title = "Haptic Feedback",
                        checked = hapticsEnabled,
                        onCheckedChange = { viewModel.toggleHaptics() },
                        testTag = "haptic_switch"
                    )
                    HorizontalDivider(color = Color(0x10FFFFFF))
                    SettingSwitchRow(
                        icon = Icons.Default.AutoAwesome,
                        title = "3D Foil Sheen",
                        checked = foilSheenEnabled,
                        onCheckedChange = { viewModel.toggleFoilSheen() },
                        testTag = "foil_sheen_switch"
                    )
                    HorizontalDivider(color = Color(0x10FFFFFF))
                    SettingSwitchRow(
                        icon = Icons.Default.GraphicEq,
                        title = "Audio SFX",
                        checked = audioSfxEnabled,
                        onCheckedChange = { viewModel.toggleAudioSfx() },
                        testTag = "audio_sfx_switch"
                    )
                }
            }
        }

        // Account Actions
        item {
            Spacer(modifier = Modifier.height(18.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x0DFFFFFF))
                        .border(1.dp, Color(0x16FFFFFF), RoundedCornerShape(12.dp))
                        .clickable { viewModel.openCreateAccount() }
                        .testTag("switch_account_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Switch Account",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextWhite
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x12EF4444))
                        .border(1.dp, Color(0x32EF4444), RoundedCornerShape(12.dp))
                        .clickable { showLogoutDialog = true }
                        .testTag("logout_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Sign Out",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFCA5A5)
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "QuantumTCG · v1.0.0",
                fontSize = 11.sp,
                color = TextMuted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(96.dp))
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    text = "Sign Out?",
                    fontWeight = FontWeight.SemiBold,
                    color = TextWhite
                )
            },
            text = {
                Text(
                    text = "Your inventory remains backed up. You can sign back in anytime.",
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
                    Text("Sign Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = TextGray)
                }
            },
            containerColor = SurfaceCardElevated,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun AccountStatCell(
    label: String,
    value: String,
    valueColor: Color = TextWhite
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            color = valueColor
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            color = TextMuted
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = TextMuted,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}

@Composable
private fun LinkedProviderRow(
    name: String,
    iconRes: Int,
    isActive: Boolean,
    testTag: String,
    onConnect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isActive) { onConnect() }
            .padding(vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = "$name logo",
            modifier = Modifier.size(18.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = name,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = TextWhite,
            modifier = Modifier.weight(1f)
        )

        if (isActive) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Connected",
                    tint = Color(0xFF10B981),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Connected",
                    fontSize = 11.sp,
                    color = Color(0xFF10B981)
                )
            }
        } else {
            Text(
                text = "Connect",
                fontSize = 11.sp,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun SocialRow(
    title: String,
    handle: String,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextWhite
            )
            Text(
                text = handle,
                fontSize = 11.sp,
                color = TextMuted,
                fontFamily = FontFamily.Monospace
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = "Open $title",
            tint = TextMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextGray,
            modifier = Modifier.size(18.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = TextWhite,
            modifier = Modifier.weight(1f)
        )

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

private fun openExternalUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        // Ignored
    }
}
