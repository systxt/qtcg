package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.AutoTcgViewModel
import com.example.ui.components.LiquidBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.theme.BrightRed
import com.example.ui.theme.CrimsonRed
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
fun AuthScreen(
    viewModel: AutoTcgViewModel,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null
) {
    var selectedAuthMode by remember { mutableIntStateOf(0) } // 0 = Create Account, 1 = Sign In
    var usernameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LiquidBackground(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        // Optional dismiss button if opened modally
        if (onDismiss != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("dismiss_auth_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextGray
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.height(16.dp))
        }

        // QuantumTCG Logo in Molded Liquid Glass Frame
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x35FF2244), Color(0x18000000))
                    )
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color(0x80FFFFFF), Color(0x40FF2244), Color(0x20FFFFFF))
                    ),
                    shape = RoundedCornerShape(22.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.quantum_tcg_logo),
                contentDescription = "QuantumTCG Logo",
                modifier = Modifier.size(80.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "QUANTUMTCG",
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp,
            color = RacingRed
        )

        Text(
            text = if (selectedAuthMode == 0) "Create an Account" else "Pilot Sign-In",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextWhite
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Cloud sync advantage banner in subtle liquid ruby glass
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            backgroundColor = LiquidGlassRedTint,
            borderColor = LiquidGlassRedBorder
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CloudDone,
                    contentDescription = null,
                    tint = RacingRed,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Create an account to synchronize your physical QR cards, digital performance tuning, and garage across all your devices.",
                    fontSize = 11.sp,
                    color = Color(0xFFFCA5A5),
                    lineHeight = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Auth Mode Tabs: Create Account vs Sign In in Liquid Glass
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(LiquidGlassElevated)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(LiquidGlassHighlight, LiquidGlassBorder)
                    ),
                    shape = RoundedCornerShape(14.dp)
                )
        ) {
            TabRow(
                selectedTabIndex = selectedAuthMode,
                containerColor = Color.Transparent,
                contentColor = RacingRed,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedAuthMode]),
                        color = RacingRed,
                        height = 3.dp
                    )
                },
                divider = {}
            ) {
                Tab(
                    selected = selectedAuthMode == 0,
                    onClick = {
                        selectedAuthMode = 0
                        errorMessage = null
                    },
                    text = {
                        Text(
                            text = "Create Account",
                            fontWeight = if (selectedAuthMode == 0) FontWeight.Black else FontWeight.Normal,
                            fontSize = 13.sp,
                            color = if (selectedAuthMode == 0) TextWhite else TextGray
                        )
                    },
                    modifier = Modifier.testTag("tab_create_account")
                )
                Tab(
                    selected = selectedAuthMode == 1,
                    onClick = {
                        selectedAuthMode = 1
                        errorMessage = null
                    },
                    text = {
                        Text(
                            text = "Sign In",
                            fontWeight = if (selectedAuthMode == 1) FontWeight.Black else FontWeight.Normal,
                            fontSize = 13.sp,
                            color = if (selectedAuthMode == 1) TextWhite else TextGray
                        )
                    },
                    modifier = Modifier.testTag("tab_sign_in")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Fast Social SSO Sign-In in Liquid Glass Card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "ONE-TAP SOCIAL CONNECT",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = RacingRed
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Sign in with Google
                SocialAuthButton(
                    providerName = "Google",
                    actionText = if (selectedAuthMode == 0) "Sign up with Google" else "Sign in with Google",
                    iconRes = R.drawable.ic_google_logo,
                    containerColor = Color.White,
                    contentColor = Color(0xFF1F1F1F),
                    borderColor = Color(0xFFE0E0E0),
                    testTag = "sign_in_google",
                    onClick = {
                        viewModel.signInWithSocial("Google", emailInput, usernameInput)
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Sign in with Apple
                SocialAuthButton(
                    providerName = "Apple",
                    actionText = if (selectedAuthMode == 0) "Sign up with Apple" else "Sign in with Apple",
                    iconRes = R.drawable.ic_apple_logo,
                    containerColor = Color.Black,
                    contentColor = Color.White,
                    borderColor = Color(0xFF333333),
                    testTag = "sign_in_apple",
                    onClick = {
                        viewModel.signInWithSocial("Apple", emailInput, usernameInput)
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Sign in with Microsoft
                SocialAuthButton(
                    providerName = "Microsoft",
                    actionText = if (selectedAuthMode == 0) "Sign up with Microsoft" else "Sign in with Microsoft",
                    iconRes = R.drawable.ic_microsoft_logo,
                    containerColor = Color(0xFF1B1B24),
                    contentColor = Color.White,
                    borderColor = Color(0xFF2E2E3A),
                    testTag = "sign_in_microsoft",
                    onClick = {
                        viewModel.signInWithSocial("Microsoft", emailInput, usernameInput)
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Sign in with Discord
                SocialAuthButton(
                    providerName = "Discord",
                    actionText = if (selectedAuthMode == 0) "Sign up with Discord" else "Sign in with Discord",
                    iconRes = R.drawable.ic_discord_logo,
                    containerColor = Color(0xFF5865F2),
                    contentColor = Color.White,
                    borderColor = Color(0xFF4752C4),
                    testTag = "sign_in_discord",
                    onClick = {
                        viewModel.signInWithSocial("Discord", emailInput, usernameInput)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Divider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(LiquidGlassBorder)
            )
            Text(
                text = if (selectedAuthMode == 0) "OR REGISTER WITH EMAIL" else "OR SIGN IN WITH EMAIL",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(LiquidGlassBorder)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Custom Credentials Form in Liquid Glass Card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {

                // Show Username field only for Create Account
                if (selectedAuthMode == 0) {
                    Text(
                        text = "USERNAME",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = RacingRed
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = {
                            usernameInput = it
                            errorMessage = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("username_input"),
                        placeholder = { Text("e.g. ApexDrifter99", fontSize = 13.sp, color = TextMuted) },
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = RacingRed, modifier = Modifier.size(18.dp))
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RacingRed,
                            unfocusedBorderColor = LiquidGlassBorder,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedContainerColor = LiquidGlassBase,
                            unfocusedContainerColor = LiquidGlassBase
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                }

                Text(
                    text = "EMAIL ADDRESS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = RacingRed
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = emailInput,
                    onValueChange = {
                        emailInput = it
                        errorMessage = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("email_input"),
                    placeholder = { Text("pilot@quantumtcg.com", fontSize = 13.sp, color = TextMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                    leadingIcon = {
                        Icon(Icons.Default.Email, contentDescription = null, tint = RacingRed, modifier = Modifier.size(18.dp))
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RacingRed,
                        unfocusedBorderColor = LiquidGlassBorder,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedContainerColor = LiquidGlassBase,
                        unfocusedContainerColor = LiquidGlassBase
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "PASSWORD",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = RacingRed
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = {
                        passwordInput = it
                        errorMessage = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input"),
                    placeholder = { Text("Minimum 6 characters", fontSize = 13.sp, color = TextMuted) },
                    singleLine = true,
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = RacingRed, modifier = Modifier.size(18.dp))
                    },
                    trailingIcon = {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (isPasswordVisible) "Hide password" else "Show password",
                                tint = TextGray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RacingRed,
                        unfocusedBorderColor = LiquidGlassBorder,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedContainerColor = LiquidGlassBase,
                        unfocusedContainerColor = LiquidGlassBase
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage ?: "",
                        fontSize = 12.sp,
                        color = BrightRed,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                if (selectedAuthMode == 0) {
                    // Create Account Action with Liquid Ruby finish
                    val isValid = emailInput.contains("@") && emailInput.contains(".") &&
                            usernameInput.trim().length >= 3 && passwordInput.length >= 6

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(RacingRed, CrimsonRed)
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    listOf(Color(0x80FFFFFF), Color(0x20FFFFFF), RacingRed)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                if (isValid) {
                                    viewModel.createAccount(
                                        email = emailInput,
                                        username = usernameInput,
                                        authProvider = "Email",
                                        password = passwordInput
                                    )
                                    onDismiss?.invoke()
                                } else {
                                    errorMessage = when {
                                        usernameInput.trim().length < 3 -> "Username must be at least 3 characters."
                                        !emailInput.contains("@") || !emailInput.contains(".") -> "Please enter a valid email address."
                                        passwordInput.length < 6 -> "Password must be at least 6 characters."
                                        else -> "Please complete all fields."
                                    }
                                }
                            }
                            .testTag("create_account_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "CREATE ACCOUNT & SYNC",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            letterSpacing = 0.5.sp,
                            color = Color.White
                        )
                    }
                } else {
                    // Sign In Action with Liquid Ruby finish
                    val isSignInValid = emailInput.isNotBlank() && passwordInput.isNotBlank()

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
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
                            .clickable {
                                if (isSignInValid) {
                                    val success = viewModel.signInWithCredentials(emailInput, passwordInput)
                                    if (success) {
                                        onDismiss?.invoke()
                                    }
                                } else {
                                    errorMessage = "Please enter your email and password."
                                }
                            }
                            .testTag("sign_in_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "SIGN IN",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            letterSpacing = 0.5.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Guest exploration option
        TextButton(
            onClick = {
                onDismiss?.invoke() ?: viewModel.closeCreateAccount()
            },
            modifier = Modifier.testTag("explore_as_guest_button")
        ) {
            Text(
                text = "Continue Exploring Deck as Guest",
                color = TextGray,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
private fun SocialAuthButton(
    providerName: String,
    actionText: String,
    iconRes: Int,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(Color(0x50FFFFFF), borderColor)
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = "$providerName Logo",
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = actionText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                letterSpacing = 0.3.sp
            )
        }
    }
}
