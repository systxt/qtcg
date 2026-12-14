package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.findComponentActivity
import com.example.ui.AutoTcgViewModel
import com.example.ui.theme.BrightRed
import com.example.ui.theme.RacingRed
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun AuthScreen(
    viewModel: AutoTcgViewModel,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findComponentActivity() }

    val isAuthLoading by viewModel.isAuthLoading.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val pendingVerification by viewModel.pendingVerification.collectAsStateWithLifecycle()
    val statusMessage by viewModel.scannerMessage.collectAsStateWithLifecycle()

    // 0 = Sign In (First!), 1 = Create Account
    var selectedAuthMode by remember { mutableIntStateOf(0) }
    var useOtpCodeSignIn by remember { mutableStateOf(false) }

    var usernameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var verificationCodeInput by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var localErrorMessage by remember { mutableStateOf<String?>(null) }

    val activeError = localErrorMessage ?: authError
    val modalShape = RoundedCornerShape(22.dp)
    val modalBorderBrush = Brush.verticalGradient(
        listOf(
            Color(0x28FFFFFF),
            Color(0x10FFFFFF),
            Color(0x06FFFFFF)
        )
    )

    Dialog(
        onDismissRequest = { onDismiss?.invoke() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = onDismiss != null,
            dismissOnClickOutside = onDismiss != null
        )
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xA6040407))
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .then(
                    if (onDismiss != null) {
                        Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismiss
                        )
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 400.dp)
                    .clip(modalShape)
                    .background(Color(0xF50E0E15))
                    .border(1.dp, modalBorderBrush, modalShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .testTag("auth_popup_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0x0BFFFFFF))
                                    .border(1.dp, Color(0x18FFFFFF), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.quantum_tcg_logo),
                                    contentDescription = "QuantumTCG Logo",
                                    modifier = Modifier.size(38.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "QuantumTCG",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextWhite
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = when {
                                    pendingVerification != null -> "Enter the code sent to your email"
                                    selectedAuthMode == 0 -> "Sign in to access your vault"
                                    else -> "Create an account to sync your vault"
                                },
                                fontSize = 12.sp,
                                color = TextMuted,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (onDismiss != null) {
                            IconButton(
                                onClick = onDismiss,
                                enabled = !isAuthLoading,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .testTag("dismiss_auth_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = TextGray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    if (!viewModel.isAppwriteConfigured) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x0DFFFFFF))
                                .border(1.dp, Color(0x16FFFFFF), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Appwrite Project ID not configured in Secrets yet. Add APPWRITE_PROJECT_ID to enable sign-in.",
                                fontSize = 11.sp,
                                color = TextMuted,
                                textAlign = TextAlign.Center,
                                lineHeight = 15.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    if (statusMessage != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x14FFFFFF))
                                .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = statusMessage.orEmpty(),
                                fontSize = 11.sp,
                                color = TextGray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (pendingVerification != null) {
                        val targetEmail = pendingVerification?.email?.ifBlank { emailInput } ?: emailInput

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0x08FFFFFF))
                                .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0x14EF4444))
                                    .border(1.dp, Color(0x35EF4444), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MarkEmailRead,
                                    contentDescription = null,
                                    tint = RacingRed,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Text(
                                text = "Verification code sent to $targetEmail",
                                fontSize = 12.sp,
                                color = TextGray,
                                textAlign = TextAlign.Center
                            )

                            OutlinedTextField(
                                value = verificationCodeInput,
                                onValueChange = {
                                    verificationCodeInput = it.filter { ch -> ch.isDigit() || ch.isLetter() }.take(10)
                                    localErrorMessage = null
                                    viewModel.clearAuthError()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("verification_code_input"),
                                label = { Text("Verification Code", fontSize = 12.sp) },
                                placeholder = { Text("6-digit code", fontSize = 13.sp, color = TextMuted) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Pin,
                                        contentDescription = null,
                                        tint = TextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                colors = authFieldColors(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            if (activeError != null) {
                                Text(
                                    text = activeError,
                                    fontSize = 12.sp,
                                    color = BrightRed,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0x1CEF4444))
                                    .border(1.dp, Color(0x45EF4444), RoundedCornerShape(12.dp))
                                    .clickable(enabled = !isAuthLoading) {
                                        if (verificationCodeInput.trim().length < 4) {
                                            localErrorMessage = "Enter the verification code sent to your email."
                                        } else {
                                            viewModel.verifyAppwriteEmailCode(verificationCodeInput)
                                        }
                                    }
                                    .testTag("verify_code_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isAuthLoading) {
                                    CircularProgressIndicator(
                                        color = TextWhite,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Text(
                                        text = "Verify & Sign In",
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp,
                                        color = TextWhite
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TextButton(
                                    onClick = {
                                        verificationCodeInput = ""
                                        localErrorMessage = null
                                        viewModel.cancelPendingVerification()
                                    },
                                    enabled = !isAuthLoading
                                ) {
                                    Text("Back", fontSize = 12.sp, color = TextMuted)
                                }

                                TextButton(
                                    onClick = {
                                        localErrorMessage = null
                                        viewModel.resendAppwriteVerificationCode()
                                    },
                                    enabled = !isAuthLoading
                                ) {
                                    Text("Resend Code", fontSize = 12.sp, color = TextGray)
                                }
                            }
                        }
                    } else {
                    // Mode Segmented Control (Sign In first)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x08FFFFFF))
                            .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(12.dp))
                            .padding(4.dp)
                    ) {
                        AuthSegmentTab(
                            label = "Sign In",
                            selected = selectedAuthMode == 0,
                            onClick = {
                                selectedAuthMode = 0
                                localErrorMessage = null
                                viewModel.clearAuthError()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_sign_in")
                        )
                        AuthSegmentTab(
                            label = "Create Account",
                            selected = selectedAuthMode == 1,
                            onClick = {
                                selectedAuthMode = 1
                                useOtpCodeSignIn = false
                                localErrorMessage = null
                                viewModel.clearAuthError()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_create_account")
                        )
                    }

                        Spacer(modifier = Modifier.height(14.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0x08FFFFFF))
                                .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (selectedAuthMode == 1) {
                                OutlinedTextField(
                                    value = usernameInput,
                                    onValueChange = {
                                        usernameInput = it
                                        localErrorMessage = null
                                        viewModel.clearAuthError()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("username_input"),
                                    label = { Text("Username", fontSize = 12.sp) },
                                    placeholder = { Text("ApexDrifter99", fontSize = 13.sp, color = TextMuted) },
                                    singleLine = true,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    colors = authFieldColors(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }

                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = {
                                    emailInput = it
                                    localErrorMessage = null
                                    viewModel.clearAuthError()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("email_input"),
                                label = { Text("Email", fontSize = 12.sp) },
                                placeholder = { Text("pilot@quantumtcg.com", fontSize = 13.sp, color = TextMuted) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = if (useOtpCodeSignIn) ImeAction.Done else ImeAction.Next
                                ),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Email,
                                        contentDescription = null,
                                        tint = TextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                colors = authFieldColors(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            if (!useOtpCodeSignIn) {
                                OutlinedTextField(
                                    value = passwordInput,
                                    onValueChange = {
                                        passwordInput = it
                                        localErrorMessage = null
                                        viewModel.clearAuthError()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("password_input"),
                                    label = { Text("Password", fontSize = 12.sp) },
                                    placeholder = { Text("Minimum 8 characters", fontSize = 13.sp, color = TextMuted) },
                                    singleLine = true,
                                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Done
                                    ),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                            Icon(
                                                imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                contentDescription = if (isPasswordVisible) "Hide password" else "Show password",
                                                tint = TextMuted,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    },
                                    colors = authFieldColors(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }

                            if (activeError != null) {
                                Text(
                                    text = activeError,
                                    fontSize = 12.sp,
                                    color = BrightRed
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            if (selectedAuthMode == 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0x1CEF4444))
                                        .border(1.dp, Color(0x45EF4444), RoundedCornerShape(12.dp))
                                        .clickable(enabled = !isAuthLoading) {
                                            if (useOtpCodeSignIn) {
                                                if (!emailInput.contains("@") || !emailInput.contains(".")) {
                                                    localErrorMessage = "Please enter a valid email address."
                                                } else {
                                                    viewModel.sendAppwriteEmailCode(emailInput)
                                                }
                                            } else {
                                                if (emailInput.isBlank() || passwordInput.isBlank()) {
                                                    localErrorMessage = "Please enter your email and password."
                                                } else {
                                                    viewModel.signInWithAppwriteEmailPassword(emailInput, passwordInput)
                                                }
                                            }
                                        }
                                        .testTag("sign_in_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isAuthLoading) {
                                        CircularProgressIndicator(
                                            color = TextWhite,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Text(
                                            text = if (useOtpCodeSignIn) "Send Verification Code" else "Sign In",
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.sp,
                                            color = TextWhite
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    TextButton(
                                        onClick = {
                                            useOtpCodeSignIn = !useOtpCodeSignIn
                                            localErrorMessage = null
                                            viewModel.clearAuthError()
                                        },
                                        enabled = !isAuthLoading,
                                        modifier = Modifier.testTag("toggle_otp_signin_button")
                                    ) {
                                        Text(
                                            text = if (useOtpCodeSignIn) "Use password instead" else "Sign in with email code",
                                            fontSize = 12.sp,
                                            color = TextGray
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
                                        .clickable(enabled = !isAuthLoading) {
                                            when {
                                                usernameInput.trim().length < 2 ->
                                                    localErrorMessage = "Username must be at least 2 characters."
                                                !emailInput.contains("@") || !emailInput.contains(".") ->
                                                    localErrorMessage = "Please enter a valid email address."
                                                passwordInput.length < 8 ->
                                                    localErrorMessage = "Password must be at least 8 characters."
                                                else ->
                                                    viewModel.registerAppwriteAccount(
                                                        username = usernameInput,
                                                        email = emailInput,
                                                        password = passwordInput
                                                    )
                                            }
                                        }
                                        .testTag("create_account_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isAuthLoading) {
                                        CircularProgressIndicator(
                                            color = TextWhite,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Text(
                                            text = "Create Account",
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.sp,
                                            color = TextWhite
                                        )
                                    }
                                }
                            }
                        }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0x14FFFFFF))
                        Text(
                            text = "or continue with",
                            fontSize = 11.sp,
                            color = TextMuted,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0x14FFFFFF))
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SubtleSocialButton(
                                label = "Google",
                                iconRes = R.drawable.ic_google_logo,
                                testTag = "sign_in_google",
                                enabled = !isAuthLoading,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    activity?.let { viewModel.signInWithAppwriteOAuth(it, "Google") }
                                }
                            )
                            SubtleSocialButton(
                                label = "Apple",
                                iconRes = R.drawable.ic_apple_logo,
                                testTag = "sign_in_apple",
                                enabled = !isAuthLoading,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    activity?.let { viewModel.signInWithAppwriteOAuth(it, "Apple") }
                                }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SubtleSocialButton(
                                label = "Microsoft",
                                iconRes = R.drawable.ic_microsoft_logo,
                                testTag = "sign_in_microsoft",
                                enabled = !isAuthLoading,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    activity?.let { viewModel.signInWithAppwriteOAuth(it, "Microsoft") }
                                }
                            )
                            SubtleSocialButton(
                                label = "Discord",
                                iconRes = R.drawable.ic_discord_logo,
                                testTag = "sign_in_discord",
                                enabled = !isAuthLoading,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    activity?.let { viewModel.signInWithAppwriteOAuth(it, "Discord") }
                                }
                            )
                        }
                    }
                }

                    if (onDismiss != null) {
                        Spacer(modifier = Modifier.height(10.dp))

                        TextButton(
                            onClick = onDismiss,
                            enabled = !isAuthLoading,
                            modifier = Modifier.testTag("cancel_switch_account_button")
                        ) {
                            Text(
                                text = "Cancel",
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthSegmentTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) Color(0x16FFFFFF) else Color.Transparent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            color = if (selected) TextWhite else TextMuted
        )
    }
}

@Composable
private fun SubtleSocialButton(
    label: String,
    iconRes: Int,
    testTag: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x0BFFFFFF))
            .border(1.dp, Color(0x16FFFFFF), RoundedCornerShape(12.dp))
            .clickable(enabled = enabled) { onClick() }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = "$label Logo",
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextWhite
            )
        }
    }
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = RacingRed,
    unfocusedBorderColor = Color(0x18FFFFFF),
    focusedTextColor = TextWhite,
    unfocusedTextColor = TextWhite,
    focusedLabelColor = RacingRed,
    unfocusedLabelColor = TextMuted,
    focusedContainerColor = Color(0x08FFFFFF),
    unfocusedContainerColor = Color(0x06FFFFFF)
)

