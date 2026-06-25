package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AuthState
import com.example.ui.BankViewModel

@Composable
fun LoginScreen(
    viewModel: BankViewModel,
    modifier: Modifier = Modifier
) {
    val authState by viewModel.authState.collectAsState()
    val isScanning by viewModel.isBiometricScanning.collectAsState()

    var pinText by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FF))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        when (authState) {
            is AuthState.Locked -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Profile Header
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEEF2FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "User Avatar",
                            tint = Color(0xFF4F46E5),
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Welcome back,",
                        fontSize = 16.sp,
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Alex Rivers",
                        fontSize = 26.sp,
                        color = Color(0xFF1A1C1E),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 32.dp)
                    )

                    // Pin Code Input representation
                    Text(
                        text = "Enter secure App PIN",
                        fontSize = 14.sp,
                        color = if (pinError) Color.Red else Color(0xFF64748B),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Customized Code Row (dots representing digits entered)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(bottom = 32.dp)
                    ) {
                        repeat(4) { idx ->
                            val isFilled = pinText.length > idx
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isFilled) Color(0xFF4F46E5) else Color(0xFFE2E8F0)
                                    )
                            )
                        }
                    }

                    // Simulated Biometrics Overlay or Status
                    if (isScanning) {
                        BiometricScanningAnimation()
                    } else {
                        // Custom numeric keyboard
                        CustomNumericKeyboard(
                            onDigit = { digit ->
                                if (pinText.length < 4) {
                                    pinText += digit
                                    if (pinText.length == 4) {
                                        val success = viewModel.authenticateWithPin(pinText)
                                        if (!success) {
                                            pinError = true
                                            pinText = ""
                                        } else {
                                            pinError = false
                                        }
                                    }
                                }
                            },
                            onBackspace = {
                                if (pinText.isNotEmpty()) {
                                    pinText = pinText.dropLast(1)
                                    pinError = false
                                }
                            },
                            onBiometricClick = {
                                viewModel.authenticateWithBiometrics()
                            },
                            biometricIcon = if (viewModel.isPreferenceEnabled("biometrics_enabled", true)) {
                                Icons.Default.Fingerprint
                            } else {
                                null
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Demo PIN: 1234",
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            is AuthState.MfaRequired -> {
                val tempCode = (authState as AuthState.MfaRequired).tempCode
                var otpInput by remember { mutableStateOf("") }
                var otpError by remember { mutableStateOf(false) }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFEF2F2)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "MFA Lock",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Multi-Factor Authentication",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1C1E),
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "A secure verification code was sent. Fill it in below to proceed.",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { otpInput = it },
                        label = { Text("Verification Code") },
                        placeholder = { Text("4-digit OTP") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("otp_input")
                    )

                    if (otpError) {
                        Text(
                            text = "Incorrect verification code. Please try again.",
                            color = Color.Red,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    // Autofill Helper (High fidelity shortcut because we send SMS)
                    TextButton(
                        onClick = {
                            otpInput = tempCode
                        },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(
                            text = "Autofill Secure SMS Code ($tempCode)",
                            color = Color(0xFF4F46E5),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.logout() },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Text("Cancel", color = Color(0xFF64748B))
                        }
                        Button(
                            onClick = {
                                val ok = viewModel.verifyMfa(otpInput, tempCode)
                                if (!ok) {
                                    otpError = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("verify_mfa_button")
                        ) {
                            Text("Verify & Enter", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            else -> {}
        }
    }
}

@Composable
fun BiometricScanningAnimation() {
    val infiniteTransition = rememberInfiniteTransition()
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.height(280.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Ripple Circle
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(Color(0xFF4F46E5).copy(alpha = 0.15f))
            )
            // Biometrics Indicator Icon
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Face,
                    contentDescription = "Scanning",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Analyzing biometric credentials...",
            fontSize = 14.sp,
            color = Color(0xFF4F46E5),
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Keep your finger on the sensor or gaze at screen",
            fontSize = 12.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
fun CustomNumericKeyboard(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onBiometricClick: () -> Unit,
    biometricIcon: androidx.compose.ui.graphics.vector.ImageVector?
) {
    val buttons = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("BIOMETRIC", "0", "BACKSPACE")
    )

    Column(
        modifier = Modifier.width(280.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        buttons.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { char ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.2f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                            .clickable {
                                when (char) {
                                    "BIOMETRIC" -> if (biometricIcon != null) onBiometricClick()
                                    "BACKSPACE" -> onBackspace()
                                    else -> onDigit(char)
                                }
                            }
                            .testTag("key_$char"),
                        contentAlignment = Alignment.Center
                    ) {
                        when (char) {
                            "BIOMETRIC" -> {
                                if (biometricIcon != null) {
                                    Icon(
                                        imageVector = biometricIcon,
                                        contentDescription = "Biometric Login",
                                        tint = Color(0xFF4F46E5),
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            "BACKSPACE" -> {
                                Icon(
                                    imageVector = Icons.Default.Lock, // Simulating a backspace cleanly or back arrow
                                    contentDescription = "Backspace",
                                    tint = Color(0xFF64748B),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            else -> {
                                Text(
                                    text = char,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A1C1E)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
