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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.MoonlitRosePrimary
import com.example.ui.theme.VaultDeepBg
import com.example.ui.theme.WarmMoonlight
import kotlinx.coroutines.delay

@Composable
fun LockScreen(
    discreetHeader: Boolean,
    errorMessage: String?,
    onUnlockAttempt: (String) -> Unit,
    onClearError: () -> Unit
) {
    var entered by remember { mutableStateOf("") }
    var failedAttempts by remember { mutableIntStateOf(0) }
    var cooldownSeconds by remember { mutableIntStateOf(0) }
    val haptic = LocalHapticFeedback.current
    val isCoolingDown = cooldownSeconds > 0

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            entered = ""
            failedAttempts += 1
            if (failedAttempts >= 5) {
                cooldownSeconds = 15
                failedAttempts = 0
            }
        }
    }

    LaunchedEffect(cooldownSeconds) {
        if (cooldownSeconds > 0) {
            delay(1000L)
            cooldownSeconds -= 1
            if (cooldownSeconds == 0 && errorMessage != null) {
                onClearError()
            }
        }
    }

    fun pushDigit(d: String) {
        if (isCoolingDown || entered.length >= 4) return
        if (errorMessage != null) onClearError()
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val next = entered + d
        entered = next
        if (next.length == 4) {
            onUnlockAttempt(next)
        }
    }

    val statusText = when {
        isCoolingDown -> "Too many tries. Wait ${cooldownSeconds}s to try again."
        errorMessage != null -> errorMessage
        else -> "Enter your 4-digit PIN to peek inside"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A121F), VaultDeepBg, Color(0xFF120D16))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .border(1.dp, MoonlitRosePrimary.copy(alpha = 0.25f), CircleShape)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_cat_guard_1797846552062),
                    contentDescription = stringResource(id = R.string.cd_vault_illustration),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (discreetHeader) "MP" else "MoonPhase",
                    style = MaterialTheme.typography.displaySmall,
                    color = WarmMoonlight
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isCoolingDown || errorMessage != null) Color(0xFFF2B8B5) else WarmMoonlight.copy(alpha = 0.68f)
                )
            }

            // 4 dot indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.semantics {
                    contentDescription = "${entered.length} of 4 digits entered"
                }
            ) {
                repeat(4) { idx ->
                    val filled = idx < entered.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (filled) MoonlitRosePrimary else Color.Transparent)
                            .border(1.5.dp, MoonlitRosePrimary.copy(alpha = 0.65f), CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Number keypad
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "DEL")
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.alpha(if (isCoolingDown) 0.45f else 1f)
            ) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        row.forEach { key ->
                            when (key) {
                                "" -> Spacer(modifier = Modifier.size(72.dp))
                                "DEL" -> Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .clickable(enabled = !isCoolingDown) {
                                            if (entered.isNotEmpty()) {
                                                entered = entered.dropLast(1)
                                            }
                                        }
                                        .testTag("pin_backspace"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                        contentDescription = stringResource(id = R.string.cd_backspace),
                                        tint = WarmMoonlight.copy(alpha = 0.85f),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                else -> Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                                        .clickable(enabled = !isCoolingDown) { pushDigit(key) }
                                        .semantics { contentDescription = "Digit $key" }
                                        .testTag("pin_key_$key"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = key,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = WarmMoonlight
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
