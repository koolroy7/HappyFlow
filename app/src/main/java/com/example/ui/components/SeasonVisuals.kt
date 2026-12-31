package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.IndiaRegion
import com.example.domain.IndianSeason
import com.example.domain.SeasonPreference
import com.example.ui.theme.LocalSeasonTheme
import com.example.ui.theme.seasonSecondarySwatchColor
import com.example.ui.theme.seasonSwatchColor
import kotlin.math.sin

fun seasonIcon(season: IndianSeason): ImageVector = when (season) {
    IndianSeason.SPRING -> Icons.Rounded.LocalFlorist
    IndianSeason.SUMMER -> Icons.Rounded.WbSunny
    IndianSeason.MONSOON -> Icons.Rounded.CloudQueue
    IndianSeason.AUTUMN -> Icons.Rounded.Eco
    IndianSeason.PRE_WINTER -> Icons.Rounded.NightsStay
    IndianSeason.WINTER -> Icons.Rounded.AcUnit
}

@Composable
fun SeasonBadgePill(
    season: IndianSeason,
    region: IndiaRegion,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val swatch = seasonSwatchColor(season)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(swatch.copy(alpha = 0.14f))
            .border(1.dp, swatch.copy(alpha = 0.38f), RoundedCornerShape(50))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Icon(
            imageVector = seasonIcon(season),
            contentDescription = null,
            tint = swatch,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = "${season.label} • ${region.label}",
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurface,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Ambient seasonal particles painted gently over hero banners:
 * drifting snowflakes (Winter), pink petals (Spring), golden sparkles (Summer),
 * diagonal raindrops (Monsoon), amber leaves (Autumn), soft mist motes (Pre-Winter).
 */
@Composable
fun SeasonAtmosphereCanvas(
    season: IndianSeason,
    modifier: Modifier = Modifier
) {
    val particleColor = LocalSeasonTheme.current.particleColor
    val transition = rememberInfiniteTransition(label = "season_particles")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (season == IndianSeason.MONSOON) 2400 else 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "season_progress"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val seeds = listOf(
            0.08f, 0.17f, 0.27f, 0.38f, 0.49f, 0.59f, 0.68f, 0.78f, 0.86f, 0.94f,
            0.13f, 0.32f, 0.54f, 0.73f, 0.89f
        )
        when (season) {
            IndianSeason.WINTER -> {
                seeds.forEachIndexed { idx, xFrac ->
                    val phase = (progress + idx * 0.17f) % 1f
                    val drift = sin((phase + idx) * 6.28f) * 10.dp.toPx()
                    val y = phase * h
                    val r = (1.6f + (idx % 3) * 1.1f).dp.toPx()
                    drawCircle(
                        color = particleColor.copy(alpha = 0.35f + (idx % 3) * 0.18f),
                        radius = r,
                        center = Offset(xFrac * w + drift, y)
                    )
                }
            }

            IndianSeason.MONSOON -> {
                seeds.forEachIndexed { idx, xFrac ->
                    val phase = (progress + idx * 0.21f) % 1f
                    val x = (xFrac * w - phase * 18.dp.toPx() + w) % w
                    val y = phase * h
                    val len = (9f + (idx % 3) * 4f).dp.toPx()
                    drawLine(
                        color = particleColor.copy(alpha = 0.42f),
                        start = Offset(x, y),
                        end = Offset(x - 4.dp.toPx(), y + len),
                        strokeWidth = 1.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            IndianSeason.SPRING, IndianSeason.AUTUMN -> {
                val petalTint = if (season == IndianSeason.SPRING) Color(0xFFFFB3CA) else Color(0xFFFFBA6B)
                seeds.take(10).forEachIndexed { idx, xFrac ->
                    val phase = (progress + idx * 0.19f) % 1f
                    val sway = sin((phase + idx) * 6.28f) * 14.dp.toPx()
                    val center = Offset(xFrac * w + sway, phase * h)
                    drawOval(
                        color = petalTint.copy(alpha = 0.62f),
                        topLeft = Offset(center.x - 4.dp.toPx(), center.y - 2.2.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(8.dp.toPx(), 4.4.dp.toPx())
                    )
                }
            }

            IndianSeason.SUMMER, IndianSeason.PRE_WINTER -> {
                seeds.take(10).forEachIndexed { idx, xFrac ->
                    val pulse = 0.35f + 0.55f * ((sin((progress * 6.28f) + idx * 1.1f) + 1f) * 0.5f)
                    val yFrac = (0.14f + (idx * 0.19f) % 0.68f)
                    drawCircle(
                        color = particleColor.copy(alpha = pulse * 0.65f),
                        radius = (1.8f + (idx % 3) * 1.2f).dp.toPx(),
                        center = Offset(xFrac * w, yFrac * h)
                    )
                }
            }
        }
    }
}

/**
 * Compact scrollable strip showing all 6 Indian seasons with their signature color dots
 * so every season is visible inside the theme and immediately selectable.
 */
@Composable
fun AllSeasonsStrip(
    activeSeason: IndianSeason,
    selectedPreference: SeasonPreference,
    onSelectSeason: (SeasonPreference) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IndianSeason.entries.forEach { season ->
            val swatch = seasonSwatchColor(season)
            val isActive = activeSeason == season
            val isAutoMatch = selectedPreference == SeasonPreference.AUTO && isActive
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (isActive) swatch.copy(alpha = 0.18f) else cs.surfaceContainerLow)
                    .border(
                        1.dp,
                        if (isActive) swatch else cs.outlineVariant.copy(alpha = 0.6f),
                        RoundedCornerShape(50)
                    )
                    .clickable {
                        val next = if (selectedPreference == SeasonPreference.fromSeason(season)) {
                            SeasonPreference.AUTO
                        } else {
                            SeasonPreference.fromSeason(season)
                        }
                        onSelectSeason(next)
                    }
                    .padding(horizontal = 11.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(swatch)
                )
                Text(
                    text = if (isAutoMatch) "${season.label} • Auto" else season.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isActive) cs.onSurface else cs.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Full 6-season India theme selector card for Privacy / Comfort & Look settings,
 * displaying Auto (Location), a coarse-location refresh button, and all 6 seasons.
 */
@Composable
fun IndiaSeasonSelectorSection(
    activeSeason: IndianSeason,
    region: IndiaRegion,
    selectedPreference: SeasonPreference,
    hasLocationPermission: Boolean,
    onSelectPreference: (SeasonPreference) -> Unit,
    onRequestLocation: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("India Season Theme", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                Text(
                    text = "${activeSeason.label} (${activeSeason.rituName}) • ${region.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
            OutlinedButton(
                onClick = onRequestLocation,
                shape = RoundedCornerShape(50),
                modifier = Modifier.height(36.dp)
            ) {
                Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (hasLocationPermission) "Update" else "Use Location",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
            }
        }

        // Auto mode chip
        val isAuto = selectedPreference == SeasonPreference.AUTO
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (isAuto) cs.primaryContainer else cs.surfaceContainerLow)
                .border(
                    1.dp,
                    if (isAuto) cs.primary else cs.outlineVariant.copy(alpha = 0.55f),
                    RoundedCornerShape(14.dp)
                )
                .clickable { onSelectPreference(SeasonPreference.AUTO) }
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = if (isAuto) cs.primary else cs.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Auto (Location & Date)",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isAuto) cs.onPrimaryContainer else cs.onSurface
                )
                Text(
                    text = if (hasLocationPermission) {
                        "Follows seasons for ${region.label}"
                    } else {
                        "Uses India's calendar — tap Use Location for regional timing"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isAuto) cs.onPrimaryContainer.copy(alpha = 0.8f) else cs.onSurfaceVariant
                )
            }
        }

        // All 6 Indian seasons in a clean 2-column grid
        val seasons = IndianSeason.entries
        for (i in seasons.indices step 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (j in 0..1) {
                    val season = seasons.getOrNull(i + j)
                    if (season != null) {
                        val pref = SeasonPreference.fromSeason(season)
                        val selected = selectedPreference == pref
                        val swatch = seasonSwatchColor(season)
                        val swatch2 = seasonSecondarySwatchColor(season)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) swatch.copy(alpha = 0.16f) else cs.surfaceContainerLow)
                                .border(
                                    1.dp,
                                    if (selected) swatch else cs.outlineVariant.copy(alpha = 0.5f),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectPreference(pref) }
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(swatch),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(swatch2)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = season.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = season.rituName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
