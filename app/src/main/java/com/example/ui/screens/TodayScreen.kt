package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CycleDate
import com.example.domain.CyclePhase
import com.example.domain.CyclePredictionResult
import com.example.domain.FlowLevel
import com.example.domain.IndiaRegion
import com.example.domain.IndianSeason
import com.example.domain.SeasonPreference
import com.example.ui.components.AllSeasonsStrip
import com.example.ui.components.CycleOrbitRing
import com.example.ui.components.EncryptionBadgePill
import com.example.ui.components.SeasonAtmosphereCanvas
import com.example.ui.components.SeasonBadgePill
import com.example.ui.components.SmallLegendDot
import com.example.ui.components.formatHoursCompact
import com.example.ui.theme.LocalPhaseColors
import com.example.ui.theme.LocalSeasonTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayScreen(
    prediction: CyclePredictionResult,
    discreetHeader: Boolean,
    displayName: String = "",
    activeSeason: IndianSeason = IndianSeason.WINTER,
    indiaRegion: IndiaRegion = IndiaRegion.ALL_INDIA,
    seasonPreference: SeasonPreference = SeasonPreference.AUTO,
    onSelectSeason: (SeasonPreference) -> Unit = {},
    onOpenLogEditor: (CycleDate) -> Unit,
    onQuickPeriodStart: () -> Unit,
    onQuickAddWater: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenInsights: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val phaseColors = LocalPhaseColors.current
    val seasonTheme = LocalSeasonTheme.current
    val today = prediction.today
    val greetingText = remember(displayName, discreetHeader) {
        if (discreetHeader) {
            ""
        } else {
            val base = timeOfDayGreeting()
            if (displayName.isNotBlank()) "$base, ${displayName.trim()}" else base
        }
    }
    val todayLog = prediction.logsByDate[today]
    val nextCycle = prediction.nextPredictedCycle

    val phaseTint = when (prediction.currentPhase) {
        CyclePhase.MENSTRUAL -> phaseColors.menstrual
        CyclePhase.FOLLICULAR -> phaseColors.follicular
        CyclePhase.FERTILE -> phaseColors.fertile
        CyclePhase.OVULATION -> phaseColors.ovulation
        CyclePhase.LUTEAL -> phaseColors.luteal
        CyclePhase.UNKNOWN -> cs.primary
    }
    val phaseBg = when (prediction.currentPhase) {
        CyclePhase.MENSTRUAL -> phaseColors.menstrualContainer
        CyclePhase.FOLLICULAR -> phaseColors.follicularContainer
        CyclePhase.FERTILE -> phaseColors.fertileContainer
        CyclePhase.OVULATION -> phaseColors.ovulationContainer
        CyclePhase.LUTEAL -> phaseColors.lutealContainer
        CyclePhase.UNKNOWN -> cs.primaryContainer
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Editorial Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (greetingText.isNotEmpty()) {
                            Text(
                                text = greetingText,
                                style = MaterialTheme.typography.labelLarge,
                                color = cs.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = if (discreetHeader) "HF" else "Happy Flow",
                            style = MaterialTheme.typography.headlineLarge,
                            color = cs.onBackground
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = today.formatFull(),
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            SeasonBadgePill(
                                season = activeSeason,
                                region = indiaRegion,
                                onClick = onOpenPrivacy
                            )
                        }
                    }
                    EncryptionBadgePill(
                        label = "Private",
                        onClick = onOpenPrivacy,
                        modifier = Modifier.testTag("today_encryption_pill")
                    )
                }
            }

            // Hero Cycle Orbit Card with Snowman & Indian Seasonal Atmosphere
            item {
                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = cs.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant.copy(alpha = 0.65f), MaterialTheme.shapes.extraLarge)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Cheerful snowman spreading snow + live seasonal particle overlay
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_happyflow_hero),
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
                                                seasonTheme.heroTintTop.copy(alpha = 0.3f),
                                                Color.Transparent,
                                                cs.surface
                                            )
                                        )
                                    )
                            )
                            SeasonAtmosphereCanvas(
                                season = activeSeason,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        CycleOrbitRing(prediction = prediction)

                        Spacer(modifier = Modifier.height(6.dp))

                        // Phase Legend strip
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SmallLegendDot(phaseColors.menstrual, "Period")
                            SmallLegendDot(phaseColors.follicular, "Follicular")
                            SmallLegendDot(phaseColors.fertile, "Fertile")
                            SmallLegendDot(phaseColors.luteal, "Luteal")
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // All 6 Indian seasons visible right inside the theme
                        AllSeasonsStrip(
                            activeSeason = activeSeason,
                            selectedPreference = seasonPreference,
                            onSelectSeason = onSelectSeason,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        ) {
                            Text(
                                text = prediction.currentPhase.tagline,
                                style = MaterialTheme.typography.headlineSmall,
                                color = cs.onSurface
                            )
                            if (nextCycle != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                val rangeText = when {
                                    prediction.isPeriodLateDays > 0 ->
                                        "Was expected ${nextCycle.startDate.formatMonthDay()} (${prediction.isPeriodLateDays}d late)"
                                    prediction.stats.uncertaintyDays > 0 ->
                                        "Expected ${nextCycle.earliestStart.formatMonthDay()} – ${nextCycle.latestStart.formatMonthDay()} (±${prediction.stats.uncertaintyDays}d)"
                                    else ->
                                        "Expected ${nextCycle.startDate.formatMonthDay()}"
                                }
                                Text(
                                    text = rangeText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        val isTodayPeriodLogged = todayLog?.flow?.isPeriodBleeding == true
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp)
                                .padding(bottom = 18.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onOpenLogEditor(today) },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = cs.primary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("today_log_button")
                            ) {
                                Icon(
                                    imageVector = if (todayLog?.hasContent == true) Icons.Rounded.Edit else Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (todayLog?.hasContent == true) "Edit Log" else "Log Today",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    if (isTodayPeriodLogged) onOpenLogEditor(today) else onQuickPeriodStart()
                                },
                                shape = RoundedCornerShape(50),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    phaseColors.menstrual.copy(alpha = 0.55f)
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isTodayPeriodLogged) phaseColors.menstrualContainer.copy(alpha = 0.65f) else Color.Transparent,
                                    contentColor = phaseColors.menstrual
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("today_period_start_button")
                            ) {
                                Icon(
                                    imageVector = if (isTodayPeriodLogged) Icons.Rounded.CheckCircle else Icons.Rounded.WaterDrop,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isTodayPeriodLogged) "Period Logged" else "Period Started",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Triple Stat Cards
            item {
                val stats = prediction.stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactStatCard(
                        label = "Typical Cycle",
                        value = "${stats.predictedCycleLength}d",
                        subtitle = if (stats.usedDefaultCycleFallback) "Default" else "Your avg",
                        accent = cs.primary,
                        onClick = onOpenInsights,
                        modifier = Modifier.weight(1f)
                    )
                    CompactStatCard(
                        label = "Period",
                        value = "${stats.predictedPeriodLength}d",
                        subtitle = if (stats.usedDefaultPeriodFallback) "Default" else "Avg flow",
                        accent = phaseColors.menstrual,
                        onClick = onOpenInsights,
                        modifier = Modifier.weight(1f)
                    )
                    CompactStatCard(
                        label = "Rhythm",
                        value = "${stats.confidencePercent}%",
                        subtitle = stats.regularity.label.split(" ").first(),
                        accent = phaseColors.fertile,
                        onClick = onOpenInsights,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Today's Encrypted Check-In Summary Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = cs.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant.copy(alpha = 0.6f), MaterialTheme.shapes.large)
                        .clickable { onOpenLogEditor(today) }
                        .testTag("today_summary_card")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Today's Cozy Check-in",
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(phaseColors.fertileContainer.copy(alpha = 0.8f))
                                        .clickable(onClick = onQuickAddWater)
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                        .testTag("today_quick_water_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalDrink,
                                        contentDescription = "Add one cup of water",
                                        tint = phaseColors.fertile,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "+1 cup",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = phaseColors.fertile,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = if (todayLog?.hasContent == true) "Saved" else "Add",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = phaseColors.verified,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        if (todayLog == null || !todayLog.hasContent) {
                            Text(
                                text = "Tap to note your flow, mood, symptoms, sleep, or a quick journal thought for today.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurfaceVariant
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (todayLog.flow != FlowLevel.NONE) {
                                    TagBadge("Flow: ${todayLog.flow.label}", phaseColors.menstrualContainer, phaseColors.menstrual)
                                }
                                todayLog.moods.forEach { mood ->
                                    TagBadge(mood.label, cs.secondaryContainer, cs.onSecondaryContainer)
                                }
                                todayLog.symptoms.forEach { sym ->
                                    TagBadge(sym.label, cs.primaryContainer, cs.onPrimaryContainer)
                                }
                                if (todayLog.waterGlasses > 0) {
                                    TagBadge(
                                        "${todayLog.waterGlasses} cup${if (todayLog.waterGlasses == 1) "" else "s"} water",
                                        cs.surfaceContainer,
                                        cs.onSurfaceVariant
                                    )
                                }
                                if (todayLog.sleepHours > 0f) {
                                    TagBadge("${formatHoursCompact(todayLog.sleepHours)} sleep", cs.surfaceContainer, cs.onSurfaceVariant)
                                }
                                todayLog.basalTempCelsius?.let { bbt ->
                                    TagBadge("${String.format(java.util.Locale.US, "%.2f", bbt)}°C", phaseColors.ovulationContainer, phaseColors.ovulation)
                                }
                            }
                            if (todayLog.notes.isNotBlank()) {
                                Text(
                                    text = "“${todayLog.notes}”",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Phase Wellness Guidance Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = phaseBg.copy(alpha = 0.52f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, phaseTint.copy(alpha = 0.25f), MaterialTheme.shapes.large)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = phaseTint, modifier = Modifier.size(18.dp))
                            Text(
                                text = "${prediction.currentPhase.title} Guidance",
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface
                            )
                        }
                        Text(
                            text = prediction.currentPhase.bodyNote,
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurface.copy(alpha = 0.85f)
                        )
                        GuidanceRow(
                            icon = Icons.Rounded.Spa,
                            tint = phaseTint,
                            label = "Self-care",
                            body = prediction.currentPhase.selfCareTip
                        )
                        GuidanceRow(
                            icon = Icons.Rounded.LocalDining,
                            tint = phaseTint,
                            label = "Nourish",
                            body = prediction.currentPhase.nutritionFocus
                        )
                    }
                }
            }

            // Quick link to trends & upcoming milestones
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = cs.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant.copy(alpha = 0.6f), MaterialTheme.shapes.large)
                        .clickable(onClick = onOpenInsights)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "See Cycle Trends",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = cs.onSurface
                                )
                                Text(
                                    text = "View upcoming dates, wellness averages & patterns",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = cs.primary
                            )
                        }
                        if (nextCycle != null) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                prediction.currentOvulationDate?.takeIf { it >= today }?.let { ov ->
                                    TagBadge(
                                        "Ovulation: ${ov.formatMonthDay()}",
                                        phaseColors.ovulationContainer,
                                        phaseColors.ovulation
                                    )
                                }
                                TagBadge(
                                    "Next period: ${nextCycle.startDate.formatMonthDay()}",
                                    phaseColors.menstrualContainer,
                                    phaseColors.menstrual
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun CompactStatCard(
    label: String,
    value: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .border(1.dp, cs.outlineVariant.copy(alpha = 0.6f), MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
fun TagBadge(text: String, bg: Color, contentColor: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun GuidanceRow(
    icon: ImageVector,
    tint: Color,
    label: String,
    body: String
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp).padding(top = 2.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = tint, fontWeight = FontWeight.SemiBold)
            Text(text = body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
