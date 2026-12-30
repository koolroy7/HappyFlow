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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CycleDate
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalPhaseColors

@Composable
fun OnboardingScreen(
    initialName: String = "",
    googleAccountEmail: String = "",
    onBack: (() -> Unit)? = null,
    onConnectGoogleBackup: () -> Unit = {},
    onComplete: (displayName: String, lastPeriodStart: CycleDate?, cycleLength: Int, periodLength: Int, lutealLength: Int) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val verified = LocalPhaseColors.current.verified
    val today = remember { CycleDate.today() }
    var displayName by remember { mutableStateOf(initialName) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var lastPeriodStart by remember { mutableStateOf<CycleDate?>(today.minusDays(12)) }
    var cycleLength by remember { mutableIntStateOf(28) }
    var periodLength by remember { mutableIntStateOf(5) }
    var lutealLength by remember { mutableIntStateOf(14) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .navigationBarsPadding()
                .padding(bottom = 28.dp)
        ) {
            // Editorial Hero Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(235.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_cat_hero_1797846553520),
                    contentDescription = stringResource(id = R.string.cd_moon_hero),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x551C131F),
                                    Color(0x221C131F),
                                    cs.background
                                )
                            )
                        )
                )
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .statusBarsPadding()
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_back),
                            tint = Color.White
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .statusBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "Personalize MoonPhase",
                        style = MaterialTheme.typography.displayMedium,
                        color = cs.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Just a few quick details so your greetings & forecasts feel like yours.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = cs.onSurfaceVariant
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Optional Display Name Card
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = cs.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant.copy(alpha = 0.7f), MaterialTheme.shapes.large)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "How should we greet you?",
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface
                        )
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = {
                                if (it.length <= 48) {
                                    displayName = it
                                    nameError = null
                                }
                            },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            label = { Text("Full Name *") },
                            supportingText = nameError?.let { err -> { Text(err) } },
                            isError = nameError != null,
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Optional Encrypted Google Backup Card
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = cs.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant.copy(alpha = 0.7f), MaterialTheme.shapes.large)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrivacyPointRow(
                            icon = Icons.Rounded.CloudDone,
                            tint = verified,
                            title = "Encrypted Google Backup (Optional)",
                            desc = if (googleAccountEmail.isNotBlank()) {
                                "Connected to $googleAccountEmail. You can set backup frequency in Privacy anytime."
                            } else {
                                "Back up your encrypted logs to your own Google account. You control the schedule and passphrase."
                            }
                        )
                        OutlinedButton(
                            onClick = onConnectGoogleBackup,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (googleAccountEmail.isNotBlank()) "Check for Existing Backup" else "Connect Google Account")
                        }
                    }
                }

                // Cycle Calibration Card
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = cs.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant.copy(alpha = 0.7f), MaterialTheme.shapes.large)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Personalize your cycle",
                            style = MaterialTheme.typography.headlineSmall,
                            color = cs.onSurface
                        )
                        Text(
                            text = "These defaults shape your first forecast. Every new period you log helps MoonPhase know your rhythm better.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )

                        // Last period start quick selector
                        val selDate = lastPeriodStart
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .background(cs.surfaceContainerLow)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = cs.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Last period start",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = cs.onSurfaceVariant
                                    )
                                    Text(
                                        text = selDate?.formatShort() ?: "Not set (start blank)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = cs.onSurface
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        lastPeriodStart = (lastPeriodStart ?: today).minusDays(1)
                                    }
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "One day earlier")
                                }
                                IconButton(
                                    onClick = {
                                        val candidate = (lastPeriodStart ?: today).plusDays(1)
                                        if (candidate <= today) lastPeriodStart = candidate
                                    }
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "One day later")
                                }
                            }
                        }

                        // Quick preset chips for last period
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(
                                "Today" to today,
                                "7d ago" to today.minusDays(7),
                                "14d ago" to today.minusDays(14),
                                "Skip" to null
                            ).forEach { (label, dateVal) ->
                                val selected = lastPeriodStart == dateVal
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) cs.primaryContainer else cs.surfaceContainerLow)
                                        .border(
                                            1.dp,
                                            if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.5f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable { lastPeriodStart = dateVal },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                    )
                                }
                            }
                        }

                        CalibrationStepperRow(
                            title = "Average cycle length",
                            subtitle = "First day of flow to next",
                            valueText = "$cycleLength days",
                            minusEnabled = cycleLength > 21,
                            plusEnabled = cycleLength < 45,
                            onMinus = { if (cycleLength > 21) cycleLength-- },
                            onPlus = { if (cycleLength < 45) cycleLength++ }
                        )
                        CalibrationStepperRow(
                            title = "Average period length",
                            subtitle = "Typical bleeding duration",
                            valueText = "$periodLength days",
                            minusEnabled = periodLength > 2,
                            plusEnabled = periodLength < 10,
                            onMinus = { if (periodLength > 2) periodLength-- },
                            onPlus = { if (periodLength < 10) periodLength++ }
                        )
                        CalibrationStepperRow(
                            title = "Luteal phase length",
                            subtitle = "Ovulation to next period",
                            valueText = "$lutealLength days",
                            minusEnabled = lutealLength > 10,
                            plusEnabled = lutealLength < 16,
                            onMinus = { if (lutealLength > 10) lutealLength-- },
                            onPlus = { if (lutealLength < 16) lutealLength++ }
                        )
                    }
                }

                Button(
                    onClick = {
                        if (displayName.trim().isEmpty()) {
                            nameError = "Please enter your name to continue."
                        } else {
                            onComplete(displayName.trim(), lastPeriodStart, cycleLength, periodLength, lutealLength)
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = cs.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("onboarding_begin_button")
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Start Tracking",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                TextButton(
                    onClick = {
                        if (displayName.trim().isEmpty()) {
                            nameError = "Please enter your name to continue."
                        } else {
                            onComplete(displayName.trim(), null, cycleLength, periodLength, lutealLength)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .testTag("onboarding_skip_button")
                ) {
                    Text(
                        text = "Start with an empty calendar",
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacyPointRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    desc: String
) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(text = desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun CalibrationStepperRow(
    title: String,
    subtitle: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    minusEnabled: Boolean = true,
    plusEnabled: Boolean = true
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(cs.surfaceContainerLow)
        ) {
            IconButton(onClick = onMinus, enabled = minusEnabled) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease $title", modifier = Modifier.size(18.dp))
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleSmall,
                color = cs.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            IconButton(onClick = onPlus, enabled = plusEnabled) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase $title", modifier = Modifier.size(18.dp))
            }
        }
    }
}
