package com.example.presentation.home

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.designsystem.NoorAnimatedProgressBar
import com.example.core.designsystem.NoorThemeTokens
import com.example.data.local.db.user.PrayerLogEntity
import com.example.domain.model.PrayerName
import com.example.presentation.common.prayerLabel
import kotlin.math.cos
import kotlin.math.sin

enum class HomeTileIconType {
    PRAYER_TIME,
    QURAN,
    DUA,
    MIRATH,
    QIBLA,
    TASBIH,
    ZAKAT,
    HIJRI,
}

@Composable
fun PrayerCountdownGauge(
    progress: Float,
    countdownText: String,
    timeLabel: String,
    leftLabel: String,
    modifier: Modifier = Modifier,
) {
    val ext = NoorThemeTokens.colors
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = 0.85f,
            stiffness = Spring.StiffnessLow,
        ),
        label = "prayer_gauge_progress",
    )
    val pulseTransition = rememberInfiniteTransition(label = "countdown_pulse")
    val knobPulse by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "knob_pulse_scale",
    )
    val trackColor = ext.dividerColor.copy(alpha = 0.72f)
    val knobColor = if (ext.isDark) Color.White else ext.accentBlue
    val glowColor = if (ext.isDark) ext.accentBlue.copy(alpha = 0.34f) else ext.trackerGreen.copy(alpha = 0.24f)
    val arcBrush = remember(ext) {
        Brush.sweepGradient(
            colors = if (ext.isDark) {
                listOf(ext.accentBlue, ext.trackerDotGlow, Color.White, ext.accentBlue)
            } else {
                listOf(ext.accentBlue, ext.trackerGreen, ext.accentBlue)
            },
        )
    }

    Box(
        modifier = modifier.size(144.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 5.4.dp.toPx()
            val inset = 10.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)
            val startAngle = 130f
            val totalSweep = 280f
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = arcSize.width / 2f

            // Subtle inner dial guide ring
            drawCircle(
                color = trackColor.copy(alpha = 0.22f),
                radius = radius - 10.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )

            // Crisp micro-tick marks along the arc
            val tickCount = 28
            for (i in 0..tickCount) {
                val frac = i.toFloat() / tickCount.toFloat()
                val angleRad = Math.toRadians((startAngle + totalSweep * frac).toDouble())
                val isMajor = i % 7 == 0
                val rOuter = radius + strokePx * 0.85f
                val rInner = rOuter - if (isMajor) 4.dp.toPx() else 2.dp.toPx()
                val sx = center.x + (rInner * cos(angleRad)).toFloat()
                val sy = center.y + (rInner * sin(angleRad)).toFloat()
                val ex = center.x + (rOuter * cos(angleRad)).toFloat()
                val ey = center.y + (rOuter * sin(angleRad)).toFloat()
                drawLine(
                    color = if (frac <= animatedProgress) {
                        ext.accentBlue.copy(alpha = if (isMajor) 0.75f else 0.35f)
                    } else {
                        trackColor.copy(alpha = if (isMajor) 0.55f else 0.25f)
                    },
                    start = Offset(sx, sy),
                    end = Offset(ex, ey),
                    strokeWidth = if (isMajor) 1.6.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            // Base arc track
            drawArc(
                color = trackColor,
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            val activeSweep = totalSweep * animatedProgress
            if (activeSweep > 0.5f) {
                // Soft ambient outer glow arc
                drawArc(
                    color = glowColor,
                    startAngle = startAngle,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx * 2.2f, cap = StrokeCap.Round),
                )
                // Main luminous gradient arc
                drawArc(
                    brush = arcBrush,
                    startAngle = startAngle,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }

            val endAngleRad = Math.toRadians((startAngle + activeSweep).toDouble())
            val cx = center.x + (radius * cos(endAngleRad)).toFloat()
            val cy = center.y + (radius * sin(endAngleRad)).toFloat()
            val knobCenter = Offset(cx, cy)

            drawCircle(
                color = knobColor.copy(alpha = 0.24f),
                radius = 9.dp.toPx() * knobPulse,
                center = knobCenter,
            )
            drawCircle(
                color = knobColor,
                radius = 5.dp.toPx(),
                center = knobCenter,
            )
            drawCircle(
                color = ext.trackerGreen,
                radius = 2.dp.toPx(),
                center = knobCenter,
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = timeLabel,
                style = MaterialTheme.typography.labelMedium,
                color = ext.textSecondary,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = countdownText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = ext.textPrimary,
                maxLines = 1,
                softWrap = false,
            )
            Text(
                text = leftLabel,
                style = MaterialTheme.typography.labelMedium,
                color = ext.textSecondary,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
fun HomeQuickTileItem(
    label: String,
    iconType: HomeTileIconType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = NoorThemeTokens.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "tile_press_scale",
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ext.tileContainer,
            border = BorderStroke(0.75.dp, ext.dividerColor.copy(alpha = 0.65f)),
            modifier = Modifier.size(60.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                DuotoneHomeTileIcon(
                    type = iconType,
                    lightColor = ext.iconLightTint,
                    midColor = ext.iconMidTint,
                    contrastBg = ext.tileContainer,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        Text(
            text = label,
            fontSize = 12.sp,
            lineHeight = 15.sp,
            color = ext.textPrimary,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun HomePrayerTrackerSection(
    todayLog: PrayerLogEntity,
    onTogglePrayer: (PrayerName) -> Unit,
    onOpenFullTracker: () -> Unit,
    completedFormatted: String,
    streakDays: Int = 0,
    streakBadgeText: String? = null,
    modifier: Modifier = Modifier,
) {
    val ext = NoorThemeTokens.colors
    val view = LocalView.current
    val prayers = listOf(
        PrayerName.FAJR to todayLog.fajr,
        PrayerName.DHUHR to todayLog.dhuhr,
        PrayerName.ASR to todayLog.asr,
        PrayerName.MAGHRIB to todayLog.maghrib,
        PrayerName.ISHA to todayLog.isha,
    )
    val completedFraction = prayers.count { it.second } / 5f

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = ext.tileContainer.copy(alpha = 0.85f),
            border = BorderStroke(0.75.dp, ext.dividerColor.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenFullTracker),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.tracker_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ext.textPrimary,
                        )
                        if (streakDays > 0 && !streakBadgeText.isNullOrBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = ext.trackerGreen.copy(alpha = 0.16f),
                                border = BorderStroke(0.75.dp, ext.trackerGreen.copy(alpha = 0.45f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = ext.trackerDotGlow,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = streakBadgeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.trackerDotGlow,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = completedFormatted,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (completedFraction >= 1f) ext.trackerDotGlow else ext.accentBlue,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.tracker_title),
                            tint = ext.textSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                NoorAnimatedProgressBar(
                    progress = completedFraction,
                    height = 5.dp,
                    startColor = ext.accentBlue,
                    endColor = ext.trackerGreen,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            prayers.forEach { (prayer, checked) ->
                val label = prayerLabel(prayer)
                val bgColor by animateColorAsState(
                    targetValue = if (checked) ext.trackerGreen else ext.trackerUncheckedBg,
                    animationSpec = tween(220),
                    label = "tracker_bg_${prayer.name}",
                )
                val borderColor by animateColorAsState(
                    targetValue = if (checked) {
                        if (ext.isDark) Color.White else ext.trackerGreen
                    } else {
                        ext.trackerUncheckedBorder
                    },
                    animationSpec = tween(220),
                    label = "tracker_border_${prayer.name}",
                )
                val checkScale by animateFloatAsState(
                    targetValue = if (checked) 1f else 0.85f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "tracker_check_scale_${prayer.name}",
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(
                            role = Role.Checkbox,
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                onTogglePrayer(prayer)
                            },
                        )
                        .semantics { contentDescription = label }
                        .testTag("home_tracker_${prayer.name}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = bgColor,
                        border = BorderStroke(if (checked) 1.5.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            if (checked) {
                                Text(
                                    text = label,
                                    fontSize = if (label.length >= 6) 9.5.sp else 11.sp,
                                    lineHeight = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Clip,
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .graphicsLayer {
                                            scaleX = checkScale
                                            scaleY = checkScale
                                        }
                                        .background(Color.White, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = ext.trackerGreen,
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .background(ext.textSecondary.copy(alpha = 0.2f), CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = null,
                                        tint = ext.textPrimary.copy(alpha = 0.78f),
                                        modifier = Modifier.size(11.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = label,
                                    fontSize = if (label.length >= 6) 9.5.sp else 11.sp,
                                    lineHeight = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = ext.textSecondary,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Clip,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DuotoneHomeTileIcon(
    type: HomeTileIconType,
    lightColor: Color,
    midColor: Color,
    contrastBg: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        when (type) {
            HomeTileIconType.PRAYER_TIME -> {
                val r = w * 0.40f
                drawCircle(
                    color = midColor.copy(alpha = 0.42f),
                    radius = r,
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = lightColor,
                    radius = r,
                    center = Offset(cx, cy),
                    style = Stroke(width = w * 0.08f),
                )
                // Cardinal dot ticks
                val tickR = r * 0.72f
                listOf(
                    Offset(cx, cy - tickR),
                    Offset(cx + tickR, cy),
                    Offset(cx, cy + tickR),
                    Offset(cx - tickR, cy),
                ).forEach { pt ->
                    drawCircle(color = lightColor.copy(alpha = 0.85f), radius = w * 0.032f, center = pt)
                }
                // Clock hands
                drawLine(
                    color = Color.White,
                    start = Offset(cx, cy),
                    end = Offset(cx - w * 0.14f, cy - h * 0.12f),
                    strokeWidth = w * 0.075f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = lightColor,
                    start = Offset(cx, cy),
                    end = Offset(cx + w * 0.18f, cy - h * 0.20f),
                    strokeWidth = w * 0.065f,
                    cap = StrokeCap.Round,
                )
                drawCircle(color = Color.White, radius = w * 0.05f, center = Offset(cx, cy))
            }

            HomeTileIconType.QURAN -> {
                // Crescent above
                drawCircle(color = lightColor, radius = w * 0.12f, center = Offset(cx, h * 0.20f))
                drawCircle(color = contrastBg, radius = w * 0.10f, center = Offset(cx + w * 0.055f, h * 0.18f))
                // Small star
                drawCircle(color = lightColor, radius = w * 0.032f, center = Offset(cx + w * 0.08f, h * 0.19f))

                // Open Quran pages
                val leftPage = Path().apply {
                    moveTo(cx, h * 0.42f)
                    lineTo(w * 0.12f, h * 0.34f)
                    lineTo(w * 0.12f, h * 0.62f)
                    lineTo(cx, h * 0.70f)
                    close()
                }
                val rightPage = Path().apply {
                    moveTo(cx, h * 0.42f)
                    lineTo(w * 0.88f, h * 0.34f)
                    lineTo(w * 0.88f, h * 0.62f)
                    lineTo(cx, h * 0.70f)
                    close()
                }
                drawPath(leftPage, color = lightColor)
                drawPath(rightPage, color = midColor)

                // Rehal X-stand legs
                drawLine(
                    color = midColor,
                    start = Offset(w * 0.22f, h * 0.67f),
                    end = Offset(w * 0.74f, h * 0.88f),
                    strokeWidth = w * 0.085f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = lightColor,
                    start = Offset(w * 0.78f, h * 0.67f),
                    end = Offset(w * 0.26f, h * 0.88f),
                    strokeWidth = w * 0.085f,
                    cap = StrokeCap.Round,
                )
            }

            HomeTileIconType.DUA -> {
                // Sparkle dots above
                drawCircle(color = lightColor, radius = w * 0.038f, center = Offset(cx, h * 0.16f))
                drawCircle(color = midColor, radius = w * 0.03f, center = Offset(w * 0.34f, h * 0.23f))
                drawCircle(color = midColor, radius = w * 0.03f, center = Offset(w * 0.66f, h * 0.23f))

                // Left & right raised palms
                val leftHand = Path().apply {
                    moveTo(w * 0.18f, h * 0.74f)
                    lineTo(w * 0.14f, h * 0.44f)
                    quadraticTo(w * 0.20f, h * 0.34f, w * 0.29f, h * 0.40f)
                    lineTo(w * 0.46f, h * 0.56f)
                    lineTo(w * 0.46f, h * 0.78f)
                    close()
                }
                val rightHand = Path().apply {
                    moveTo(w * 0.82f, h * 0.74f)
                    lineTo(w * 0.86f, h * 0.44f)
                    quadraticTo(w * 0.80f, h * 0.34f, w * 0.71f, h * 0.40f)
                    lineTo(w * 0.54f, h * 0.56f)
                    lineTo(w * 0.54f, h * 0.78f)
                    close()
                }
                drawPath(leftHand, color = lightColor)
                drawPath(rightHand, color = lightColor)

                // Cuffs
                drawRoundRect(
                    color = midColor,
                    topLeft = Offset(w * 0.18f, h * 0.73f),
                    size = Size(w * 0.28f, h * 0.14f),
                    cornerRadius = CornerRadius(4f, 4f),
                )
                drawRoundRect(
                    color = midColor,
                    topLeft = Offset(w * 0.54f, h * 0.73f),
                    size = Size(w * 0.28f, h * 0.14f),
                    cornerRadius = CornerRadius(4f, 4f),
                )
            }

            HomeTileIconType.MIRATH -> {
                // Balance scale
                drawLine(
                    color = midColor,
                    start = Offset(cx, h * 0.18f),
                    end = Offset(cx, h * 0.84f),
                    strokeWidth = w * 0.08f,
                    cap = StrokeCap.Round,
                )
                drawRoundRect(
                    color = lightColor,
                    topLeft = Offset(w * 0.28f, h * 0.80f),
                    size = Size(w * 0.44f, h * 0.09f),
                    cornerRadius = CornerRadius(8f, 8f),
                )
                drawLine(
                    color = lightColor,
                    start = Offset(w * 0.18f, h * 0.30f),
                    end = Offset(w * 0.82f, h * 0.30f),
                    strokeWidth = w * 0.075f,
                    cap = StrokeCap.Round,
                )
                // Left pan
                drawLine(color = midColor, start = Offset(w * 0.22f, h * 0.30f), end = Offset(w * 0.12f, h * 0.54f), strokeWidth = w * 0.045f)
                drawLine(color = midColor, start = Offset(w * 0.22f, h * 0.30f), end = Offset(w * 0.34f, h * 0.54f), strokeWidth = w * 0.045f)
                drawArc(
                    color = lightColor,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.10f, h * 0.50f),
                    size = Size(w * 0.26f, h * 0.16f),
                )
                // Right pan
                drawLine(color = midColor, start = Offset(w * 0.78f, h * 0.30f), end = Offset(w * 0.66f, h * 0.54f), strokeWidth = w * 0.045f)
                drawLine(color = midColor, start = Offset(w * 0.78f, h * 0.30f), end = Offset(w * 0.90f, h * 0.54f), strokeWidth = w * 0.045f)
                drawArc(
                    color = lightColor,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.64f, h * 0.50f),
                    size = Size(w * 0.26f, h * 0.16f),
                )
            }

            HomeTileIconType.QIBLA -> {
                // Isometric Kaaba
                val topFace = Path().apply {
                    moveTo(cx, h * 0.14f)
                    lineTo(w * 0.86f, h * 0.30f)
                    lineTo(cx, h * 0.45f)
                    lineTo(w * 0.14f, h * 0.30f)
                    close()
                }
                val leftFace = Path().apply {
                    moveTo(w * 0.14f, h * 0.30f)
                    lineTo(cx, h * 0.45f)
                    lineTo(cx, h * 0.86f)
                    lineTo(w * 0.14f, h * 0.71f)
                    close()
                }
                val rightFace = Path().apply {
                    moveTo(cx, h * 0.45f)
                    lineTo(w * 0.86f, h * 0.30f)
                    lineTo(w * 0.86f, h * 0.71f)
                    lineTo(cx, h * 0.86f)
                    close()
                }
                drawPath(topFace, color = lightColor)
                drawPath(leftFace, color = midColor.copy(alpha = 0.78f))
                drawPath(rightFace, color = midColor)

                // Kiswah decorative band
                val bandLeft = Path().apply {
                    moveTo(w * 0.14f, h * 0.41f)
                    lineTo(cx, h * 0.56f)
                    lineTo(cx, h * 0.63f)
                    lineTo(w * 0.14f, h * 0.48f)
                    close()
                }
                val bandRight = Path().apply {
                    moveTo(cx, h * 0.56f)
                    lineTo(w * 0.86f, h * 0.41f)
                    lineTo(w * 0.86f, h * 0.48f)
                    lineTo(cx, h * 0.63f)
                    close()
                }
                drawPath(bandLeft, color = lightColor)
                drawPath(bandRight, color = lightColor)

                // Kaaba door
                val door = Path().apply {
                    moveTo(w * 0.64f, h * 0.62f)
                    lineTo(w * 0.74f, h * 0.58f)
                    lineTo(w * 0.74f, h * 0.77f)
                    lineTo(w * 0.64f, h * 0.81f)
                    close()
                }
                drawPath(door, color = lightColor)
            }

            HomeTileIconType.TASBIH -> {
                // Loop of prayer beads
                val beadCount = 11
                val loopCx = cx + w * 0.04f
                val loopCy = h * 0.44f
                val rx = w * 0.27f
                val ry = h * 0.28f
                for (i in 0 until beadCount) {
                    val angle = Math.toRadians((i * 360.0 / beadCount) - 90.0)
                    val bx = loopCx + (rx * cos(angle)).toFloat()
                    val by = loopCy + (ry * sin(angle)).toFloat()
                    drawCircle(
                        color = if (i % 2 == 0) lightColor else midColor,
                        radius = w * 0.068f,
                        center = Offset(bx, by),
                    )
                }
                // Imam bead + tassel
                drawLine(
                    color = lightColor,
                    start = Offset(w * 0.36f, h * 0.66f),
                    end = Offset(w * 0.24f, h * 0.82f),
                    strokeWidth = w * 0.09f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = midColor,
                    start = Offset(w * 0.24f, h * 0.82f),
                    end = Offset(w * 0.16f, h * 0.90f),
                    strokeWidth = w * 0.055f,
                    cap = StrokeCap.Round,
                )
            }

            HomeTileIconType.ZAKAT -> {
                // Money bag silhouette
                val bagTop = Path().apply {
                    moveTo(w * 0.36f, h * 0.18f)
                    lineTo(w * 0.64f, h * 0.18f)
                    lineTo(w * 0.57f, h * 0.33f)
                    lineTo(w * 0.43f, h * 0.33f)
                    close()
                }
                drawPath(bagTop, color = midColor)
                drawOval(
                    color = lightColor,
                    topLeft = Offset(w * 0.20f, h * 0.32f),
                    size = Size(w * 0.60f, h * 0.56f),
                )
                drawRoundRect(
                    color = midColor,
                    topLeft = Offset(w * 0.38f, h * 0.31f),
                    size = Size(w * 0.24f, h * 0.06f),
                    cornerRadius = CornerRadius(6f, 6f),
                )
                // Clean 2.5% bar/coin detail
                drawCircle(color = contrastBg, radius = w * 0.05f, center = Offset(w * 0.39f, h * 0.54f))
                drawCircle(color = contrastBg, radius = w * 0.05f, center = Offset(w * 0.61f, h * 0.68f))
                drawLine(
                    color = contrastBg,
                    start = Offset(w * 0.60f, h * 0.51f),
                    end = Offset(w * 0.40f, h * 0.71f),
                    strokeWidth = w * 0.065f,
                    cap = StrokeCap.Round,
                )
            }

            HomeTileIconType.HIJRI -> {
                // Calendar body
                drawRoundRect(
                    color = lightColor,
                    topLeft = Offset(w * 0.14f, h * 0.24f),
                    size = Size(w * 0.72f, h * 0.62f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                )
                // Header strip
                drawRoundRect(
                    color = midColor,
                    topLeft = Offset(w * 0.14f, h * 0.24f),
                    size = Size(w * 0.72f, h * 0.18f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                )
                // Binding rings
                drawLine(
                    color = lightColor,
                    start = Offset(w * 0.34f, h * 0.14f),
                    end = Offset(w * 0.34f, h * 0.29f),
                    strokeWidth = w * 0.075f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = lightColor,
                    start = Offset(w * 0.66f, h * 0.14f),
                    end = Offset(w * 0.66f, h * 0.29f),
                    strokeWidth = w * 0.075f,
                    cap = StrokeCap.Round,
                )
                // Crescent & star inside calendar
                drawCircle(color = contrastBg, radius = w * 0.14f, center = Offset(cx - w * 0.02f, h * 0.63f))
                drawCircle(color = lightColor, radius = w * 0.115f, center = Offset(cx + w * 0.045f, h * 0.60f))
                drawCircle(color = contrastBg, radius = w * 0.036f, center = Offset(cx + w * 0.09f, h * 0.59f))
            }
        }
    }
}
