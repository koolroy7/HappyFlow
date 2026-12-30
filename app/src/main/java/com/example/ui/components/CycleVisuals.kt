package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CyclePhase
import com.example.domain.CyclePredictionResult
import com.example.domain.LunarCalculator
import com.example.domain.MoonPhaseInfo
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalPhaseColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom Canvas lunar cycle orbit ring displaying all cycle phases as proportional arcs
 * with an animated glowing marker dot for the current cycle day.
 */
@Composable
fun CycleOrbitRing(
    prediction: CyclePredictionResult,
    modifier: Modifier = Modifier
) {
    val phaseColors = LocalPhaseColors.current
    val cs = MaterialTheme.colorScheme
    val cycleLen = prediction.stats.predictedCycleLength.coerceAtLeast(21)
    val periodLen = prediction.stats.predictedPeriodLength.coerceIn(1, cycleLen / 2)
    val luteal = prediction.stats.lutealPhaseLength.coerceIn(10, 16)
    val ovDay = (cycleLen - luteal).coerceIn(periodLen + 1, (cycleLen - 6).coerceAtLeast(periodLen + 1))
    val fertileStartDay = (ovDay - 5).coerceAtLeast(periodLen + 1)
    val fertileEndDay = (ovDay + 1).coerceAtMost(cycleLen)

    val dayProgressRaw = if (prediction.hasData && prediction.currentCycleDay != null) {
        ((prediction.currentCycleDay - 1).coerceIn(0, cycleLen)).toFloat() / cycleLen.toFloat()
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = dayProgressRaw,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "cycle_progress"
    )

    val centerHeadline = when {
        !prediction.hasData -> "Begin"
        prediction.isPeriodLateDays > 0 -> "+${prediction.isPeriodLateDays}d"
        prediction.currentCycleDay != null -> "Day ${prediction.currentCycleDay}"
        else -> "Day 1"
    }
    val centerSubtitle = when {
        !prediction.hasData -> "Log your last period"
        prediction.isPeriodLateDays > 0 -> "Past predicted start"
        prediction.daysUntilNextPeriod == 0 -> "Expected today"
        prediction.daysUntilNextPeriod != null && prediction.daysUntilNextPeriod > 0 ->
            "Next period in ${prediction.daysUntilNextPeriod}d"
        else -> prediction.currentPhase.shortTitle
    }
    val phaseColor = when (prediction.currentPhase) {
        CyclePhase.MENSTRUAL -> phaseColors.menstrual
        CyclePhase.FOLLICULAR -> phaseColors.follicular
        CyclePhase.FERTILE -> phaseColors.fertile
        CyclePhase.OVULATION -> phaseColors.ovulation
        CyclePhase.LUTEAL -> phaseColors.luteal
        CyclePhase.UNKNOWN -> cs.primary
    }

    Box(
        modifier = modifier.size(236.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokePx = 15.dp.toPx()
            val inset = strokePx / 2f + 14.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)
            val radius = arcSize.width / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val gapDeg = 3.5f

            // Subtle ambient inner glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(phaseColor.copy(alpha = 0.16f), Color.Transparent),
                    center = center,
                    radius = radius * 0.98f
                ),
                radius = radius * 0.98f,
                center = center
            )

            // Outer hairline constellation orbit
            drawCircle(
                color = cs.outlineVariant.copy(alpha = 0.55f),
                radius = radius + 16.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            // Delicate minimalist rose-petal crown topping the orbit halo
            val crownBaseR = radius + 14.dp.toPx()
            val petalDefs = listOf(
                Triple(-18f, 11f, 0.38f),
                Triple(18f, 11f, 0.38f),
                Triple(0f, 15f, 0.62f)
            )
            for ((offsetDeg, heightDp, alpha) in petalDefs) {
                val centerAngle = (-90f + offsetDeg) * PI / 180.0
                val leftAngle = (-90f + offsetDeg - 10f) * PI / 180.0
                val rightAngle = (-90f + offsetDeg + 10f) * PI / 180.0
                val h = heightDp.dp.toPx()
                val basePt = Offset(
                    center.x + crownBaseR * cos(centerAngle).toFloat(),
                    center.y + crownBaseR * sin(centerAngle).toFloat()
                )
                val tipPt = Offset(
                    center.x + (crownBaseR + h) * cos(centerAngle).toFloat(),
                    center.y + (crownBaseR + h) * sin(centerAngle).toFloat()
                )
                val ctrlL = Offset(
                    center.x + (crownBaseR + h * 0.65f) * cos(leftAngle).toFloat(),
                    center.y + (crownBaseR + h * 0.65f) * sin(leftAngle).toFloat()
                )
                val ctrlR = Offset(
                    center.x + (crownBaseR + h * 0.65f) * cos(rightAngle).toFloat(),
                    center.y + (crownBaseR + h * 0.65f) * sin(rightAngle).toFloat()
                )
                val petalPath = Path().apply {
                    moveTo(basePt.x, basePt.y)
                    quadraticTo(ctrlL.x, ctrlL.y, tipPt.x, tipPt.y)
                    quadraticTo(ctrlR.x, ctrlR.y, basePt.x, basePt.y)
                    close()
                }
                drawPath(path = petalPath, color = phaseColor.copy(alpha = alpha * 0.4f))
                drawPath(
                    path = petalPath,
                    color = phaseColor.copy(alpha = alpha),
                    style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Soft track background
            drawArc(
                color = cs.surfaceContainerHighest.copy(alpha = 0.65f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            fun dayToAngle(day: Int): Float = -90f + ((day - 1).toFloat() / cycleLen.toFloat()) * 360f
            fun drawSegment(startDay: Int, endDay: Int, color: Color, width: Float = strokePx) {
                val spanDays = (endDay - startDay + 1).coerceAtLeast(1)
                val sweep = (spanDays.toFloat() / cycleLen.toFloat()) * 360f - gapDeg
                if (sweep > 1f) {
                    drawArc(
                        color = color,
                        startAngle = dayToAngle(startDay) + gapDeg / 2f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = width, cap = StrokeCap.Round)
                    )
                }
            }

            // Draw cycle phase arcs
            drawSegment(1, periodLen, phaseColors.menstrual.copy(alpha = if (prediction.hasData) 0.95f else 0.45f))
            if (fertileStartDay > periodLen + 1) {
                drawSegment(periodLen + 1, fertileStartDay - 1, phaseColors.follicular.copy(alpha = if (prediction.hasData) 0.62f else 0.30f))
            }
            drawSegment(fertileStartDay, fertileEndDay, phaseColors.fertile.copy(alpha = if (prediction.hasData) 0.85f else 0.35f))
            if (fertileEndDay < cycleLen) {
                drawSegment(fertileEndDay + 1, cycleLen, phaseColors.luteal.copy(alpha = if (prediction.hasData) 0.58f else 0.25f))
            }

            // Ovulation star marker dot on ring
            val ovAngleRad = (dayToAngle(ovDay) + (180f / cycleLen)).toDouble() * PI / 180.0
            val ovPos = Offset(
                center.x + radius * cos(ovAngleRad).toFloat(),
                center.y + radius * sin(ovAngleRad).toFloat()
            )
            drawCircle(color = phaseColors.ovulation.copy(alpha = 0.28f), radius = 10.dp.toPx(), center = ovPos)
            drawCircle(color = phaseColors.ovulation, radius = 5.dp.toPx(), center = ovPos)

            // Current day glowing indicator bead
            if (prediction.hasData) {
                val markerAngleRad = (-90f + animatedProgress * 360f).toDouble() * PI / 180.0
                val markerPos = Offset(
                    center.x + radius * cos(markerAngleRad).toFloat(),
                    center.y + radius * sin(markerAngleRad).toFloat()
                )
                drawCircle(
                    color = phaseColor.copy(alpha = 0.28f),
                    radius = 16.dp.toPx(),
                    center = markerPos
                )
                drawCircle(
                    color = cs.surface,
                    radius = 10.dp.toPx(),
                    center = markerPos
                )
                drawCircle(
                    color = phaseColor,
                    radius = 6.dp.toPx(),
                    center = markerPos
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(phaseColor.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = prediction.currentPhase.shortTitle.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = phaseColor,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.9.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = centerHeadline,
                style = MaterialTheme.typography.displayLarge,
                color = cs.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = centerSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Small astronomical moon glyph drawn with accurate crescent/gibbous terminator curvature.
 */
@Composable
fun MoonPhaseGlyph(
    moonInfo: MoonPhaseInfo,
    size: Dp = 20.dp,
    litColor: Color = ChampagneGold,
    shadowColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest
) {
    val fraction = LunarCalculator.illuminationFraction(moonInfo)
    val waning = LunarCalculator.isWaning(moonInfo)

    Canvas(modifier = Modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(color = shadowColor, radius = r, center = c)

        val litPath = Path().apply {
            val top = Offset(c.x, c.y - r)
            moveTo(top.x, top.y)
            // Outer semi-circle on lit side
            val steps = 28
            for (i in 0..steps) {
                val angle = -PI / 2.0 + (PI * i / steps)
                val x = c.x + (if (waning) -1f else 1f) * r * cos(angle).toFloat()
                val y = c.y + r * sin(angle).toFloat()
                lineTo(x, y)
            }
            // Inner terminator curve
            val innerScale = (1f - 2f * fraction)
            for (i in steps downTo 0) {
                val angle = -PI / 2.0 + (PI * i / steps)
                val x = c.x + (if (waning) -1f else 1f) * r * innerScale * cos(angle).toFloat()
                val y = c.y + r * sin(angle).toFloat()
                lineTo(x, y)
            }
            close()
        }
        drawPath(path = litPath, color = litColor)
    }
}

@Composable
fun EncryptionBadgePill(
    label: String = "Private",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val verified = LocalPhaseColors.current.verified
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(verified.copy(alpha = 0.12f))
            .border(1.dp, verified.copy(alpha = 0.28f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = verified,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = verified,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun ConfidenceArcGauge(
    percent: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val animated by animateFloatAsState(
        targetValue = (percent.coerceIn(0, 100) / 100f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "confidence_arc"
    )
    Box(modifier = modifier.size(72.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = 7.dp.toPx()
            val inset = stroke / 2f + 2.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            drawArc(
                color = cs.surfaceContainerHighest,
                startAngle = -220f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = accentColor,
                startAngle = -220f,
                sweepAngle = 260f * animated,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.titleMedium,
                color = cs.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SmallLegendDot(color: Color, label: String, outlined: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .then(
                    if (outlined) Modifier.border(1.5.dp, color, CircleShape)
                    else Modifier.background(color)
                )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

fun formatHoursCompact(hours: Float): String {
    val rounded = kotlin.math.round(hours * 10f) / 10f
    return if (rounded % 1f == 0f) "${rounded.toInt()}h" else String.format(java.util.Locale.US, "%.1fh", rounded)
}

