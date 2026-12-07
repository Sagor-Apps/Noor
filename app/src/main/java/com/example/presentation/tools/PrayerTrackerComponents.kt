package com.example.presentation.tools

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.GoldLuminous
import com.example.core.designsystem.NoorAnimatedProgressBar
import com.example.core.designsystem.NoorCircularProgressRing
import com.example.core.designsystem.NoorThemeTokens
import com.example.domain.model.PrayerName
import com.example.presentation.common.prayerLabel
import com.example.util.DigitFormatter

@Composable
fun PrayerTrackerSummaryCard(
    state: PrayerTrackerUiState,
    useBnDigits: Boolean,
    modifier: Modifier = Modifier,
) {
    val ext = NoorThemeTokens.colors
    GlassCard(
        cornerRadius = 24.dp,
        highlighted = true,
        contentPadding = PaddingValues(0.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val ringColor = ext.iconLightTint.copy(alpha = 0.08f)
                val stroke = Stroke(width = 1.2.dp.toPx())
                val topRightCenter = Offset(size.width * 0.90f, size.height * 0.14f)
                listOf(34.dp.toPx(), 54.dp.toPx(), 74.dp.toPx()).forEach { radius ->
                    drawCircle(color = ringColor, radius = radius, center = topRightCenter, style = stroke)
                }
                val bottomLeftCenter = Offset(size.width * 0.08f, size.height * 0.88f)
                listOf(28.dp.toPx(), 46.dp.toPx(), 64.dp.toPx()).forEach { radius ->
                    drawCircle(color = ringColor, radius = radius, center = bottomLeftCenter, style = stroke)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    NoorCircularProgressRing(
                        progress = state.overallPercent / 100f,
                        size = 114.dp,
                        strokeWidth = 9.5.dp,
                        startColor = ext.trackerGreen,
                        endColor = ext.trackerDotGlow,
                        trackColor = ext.dividerColor.copy(alpha = 0.50f),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${DigitFormatter.formatNumber(state.overallPercent, useBnDigits)}%",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = ext.textPrimary,
                            )
                            Text(
                                text = stringResource(R.string.tracker_overall),
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.textSecondary,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        TrackerMetricRow(
                            icon = Icons.Rounded.LocalFireDepartment,
                            iconTint = ext.dangerTint,
                            label = stringResource(R.string.tracker_streak_label),
                            value = DigitFormatter.formatNumber(state.streakDays, useBnDigits),
                        )
                        TrackerMetricRow(
                            icon = Icons.Rounded.EmojiEvents,
                            iconTint = GoldLuminous,
                            label = stringResource(R.string.tracker_longest_label),
                            value = DigitFormatter.formatNumber(state.longestStreakDays, useBnDigits),
                        )
                        TrackerMetricRow(
                            icon = Icons.Rounded.Star,
                            iconTint = ext.trackerDotGlow,
                            label = stringResource(R.string.tracker_perfect_days_label),
                            value = "${DigitFormatter.formatNumber(state.perfectDaysCount, useBnDigits)}/${DigitFormatter.formatNumber(state.trackedDaysCount, useBnDigits)}",
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 15.dp),
                    color = ext.dividerColor.copy(alpha = 0.55f),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TrackerFooterStat(
                        value = DigitFormatter.formatNumber(state.totalDoneCount, useBnDigits),
                        label = stringResource(R.string.tracker_done_label),
                        valueColor = ext.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    VerticalDivider(color = ext.dividerColor.copy(alpha = 0.55f), modifier = Modifier.padding(vertical = 4.dp))
                    TrackerFooterStat(
                        value = DigitFormatter.formatNumber(state.totalMissedCount, useBnDigits),
                        label = stringResource(R.string.tracker_missed_label),
                        valueColor = ext.dangerTint,
                        modifier = Modifier.weight(1f),
                    )
                    VerticalDivider(color = ext.dividerColor.copy(alpha = 0.55f), modifier = Modifier.padding(vertical = 4.dp))
                    TrackerFooterStat(
                        value = DigitFormatter.formatNumber(state.trackedDaysCount, useBnDigits),
                        label = stringResource(R.string.tracker_days_label),
                        valueColor = ext.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    VerticalDivider(color = ext.dividerColor.copy(alpha = 0.55f), modifier = Modifier.padding(vertical = 4.dp))
                    TrackerFooterStat(
                        value = DigitFormatter.formatNumber(state.perfectDaysCount, useBnDigits),
                        label = stringResource(R.string.tracker_perfect_label),
                        valueColor = ext.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackerMetricRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
) {
    val ext = NoorThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = ext.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
            ),
            color = ext.textPrimary,
        )
    }
}

@Composable
private fun TrackerFooterStat(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    val ext = NoorThemeTokens.colors
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
            ),
            color = valueColor,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = ext.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun PrayerTrackerCalendarCard(
    state: PrayerTrackerUiState,
    useBnDigits: Boolean,
    onSelectDate: (String) -> Unit,
    onToggleExpand: () -> Unit,
    onPrevPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = NoorThemeTokens.colors
    GlassCard(
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = ext.iconLightTint,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = state.selectedDateFormatted,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ext.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPrevPeriod, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = ext.textSecondary,
                        )
                    }
                    IconButton(onClick = onNextPeriod, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = ext.textSecondary,
                        )
                    }
                    TextButton(
                        onClick = onToggleExpand,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = stringResource(
                                if (state.isCalendarExpanded) R.string.tracker_collapse else R.string.tracker_expand,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.accentBlue,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = state.isCalendarExpanded,
                transitionSpec = {
                    fadeIn(tween(220)).togetherWith(fadeOut(tween(180)))
                },
                label = "tracker_calendar_expand",
            ) { expanded ->
                if (!expanded) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        state.weekStrip.forEach { cell ->
                            CalendarDayItem(
                                cell = cell,
                                useBnDigits = useBnDigits,
                                showDayName = true,
                                onClick = { onSelectDate(cell.dateIso) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val weekdays = listOf(
                            stringResource(R.string.weekday_sun),
                            stringResource(R.string.weekday_mon),
                            stringResource(R.string.weekday_tue),
                            stringResource(R.string.weekday_wed),
                            stringResource(R.string.weekday_thu),
                            stringResource(R.string.weekday_fri),
                            stringResource(R.string.weekday_sat),
                        )
                        Row(modifier = Modifier.fillMaxWidth()) {
                            weekdays.forEach { wd ->
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = wd,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.textSecondary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                        state.monthGrid.chunked(7).forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                week.forEach { cell ->
                                    CalendarDayItem(
                                        cell = cell,
                                        useBnDigits = useBnDigits,
                                        showDayName = false,
                                        onClick = { onSelectDate(cell.dateIso) },
                                        modifier = Modifier.weight(1f),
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

@Composable
private fun CalendarDayItem(
    cell: TrackerCalendarCell,
    useBnDigits: Boolean,
    showDayName: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = NoorThemeTokens.colors
    val circleBg by animateColorAsState(
        targetValue = if (cell.isSelected) ext.iconLightTint else Color.Transparent,
        animationSpec = tween(180),
        label = "cal_day_bg",
    )
    val textColor = when {
        cell.isSelected -> if (ext.isDark) ext.bgGradientTop else Color.White
        else -> ext.textPrimary
    }

    Column(
        modifier = modifier
            .alpha(
                when {
                    !cell.isCurrentMonth -> 0.35f
                    cell.isFuture -> 0.48f
                    else -> 1f
                },
            )
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = !cell.isFuture, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (showDayName) {
            Text(
                text = cell.dayOfWeekShort,
                style = MaterialTheme.typography.labelSmall,
                color = if (cell.isSelected) ext.textPrimary else ext.textSecondary,
                fontWeight = if (cell.isSelected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
            )
        }
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(circleBg)
                .then(
                    if (cell.isToday && !cell.isSelected) {
                        Modifier.border(1.2.dp, ext.accentBlue, CircleShape)
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = DigitFormatter.formatNumber(cell.dayNumber, useBnDigits),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (cell.isSelected || cell.isToday) FontWeight.Bold else FontWeight.Medium,
                    fontFeatureSettings = "tnum",
                ),
                color = textColor,
            )
        }
        Box(
            modifier = Modifier
                .size(4.5.dp)
                .clip(CircleShape)
                .background(
                    when {
                        cell.completedCount == 5 -> ext.trackerDotGlow
                        cell.completedCount > 0 -> ext.accentBlue
                        else -> Color.Transparent
                    },
                ),
        )
    }
}

@Composable
fun PrayerTrackerDailyCard(
    state: PrayerTrackerUiState,
    useBnDigits: Boolean,
    onTogglePrayer: (PrayerName) -> Unit,
    onMarkAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = NoorThemeTokens.colors
    val view = LocalView.current
    val log = state.selectedLog
    val prayers = listOf(
        PrayerName.FAJR to log.fajr,
        PrayerName.DHUHR to log.dhuhr,
        PrayerName.ASR to log.asr,
        PrayerName.MAGHRIB to log.maghrib,
        PrayerName.ISHA to log.isha,
    )
    val completedCount = prayers.count { it.second }

    GlassCard(
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mosque,
                        contentDescription = null,
                        tint = ext.iconLightTint,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.tracker_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ext.textPrimary,
                    )
                }
                Text(
                    text = state.selectedDateFormatted,
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.textSecondary,
                )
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
                        label = "detail_tracker_bg_${prayer.name}",
                    )
                    val borderColor by animateColorAsState(
                        targetValue = if (checked) {
                            if (ext.isDark) Color.White else ext.trackerGreen
                        } else {
                            ext.trackerUncheckedBorder
                        },
                        animationSpec = tween(220),
                        label = "detail_tracker_border_${prayer.name}",
                    )
                    val checkScale by animateFloatAsState(
                        targetValue = if (checked) 1f else 0.85f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "detail_tracker_scale_${prayer.name}",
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
                            .testTag("tracker_prayer_${prayer.name}"),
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
                                            .background(ext.textSecondary.copy(alpha = 0.22f), CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = null,
                                            tint = ext.textPrimary.copy(alpha = 0.80f),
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

            NoorAnimatedProgressBar(
                progress = completedCount / 5f,
                height = 6.dp,
                startColor = ext.accentBlue,
                endColor = ext.trackerGreen,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (completedCount == 5) {
                        stringResource(R.string.tracker_all_done_msg)
                    } else {
                        stringResource(
                            R.string.tracker_completed_of,
                            DigitFormatter.formatNumber(completedCount, useBnDigits),
                            DigitFormatter.formatNumber(5, useBnDigits),
                        )
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (completedCount == 5) ext.trackerDotGlow else ext.textSecondary,
                    fontWeight = if (completedCount == 5) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.weight(1f),
                )

                AnimatedVisibility(visible = completedCount < 5) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ext.trackerGreen.copy(alpha = 0.16f),
                        border = BorderStroke(0.75.dp, ext.trackerGreen.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                                onMarkAll()
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DoneAll,
                                contentDescription = null,
                                tint = ext.trackerDotGlow,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = stringResource(R.string.tracker_mark_all),
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.trackerDotGlow,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTrackerHistorySheet(
    state: PrayerTrackerUiState,
    useBnDigits: Boolean,
    onDismiss: () -> Unit,
) {
    val ext = NoorThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (ext.isDark) ext.bgGradientBottom else ext.glassFillTop,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.tracker_weekly_overview),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ext.textPrimary,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("tracker_history_close"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.close_action),
                        tint = ext.textSecondary,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom,
            ) {
                state.weekly.forEachIndexed { idx, day ->
                    val isToday = idx == state.weekly.lastIndex
                    val barFraction by animateFloatAsState(
                        targetValue = (day.completedCount / 5f).coerceIn(0.06f, 1f),
                        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
                        label = "history_bar_${day.dateIso}",
                    )
                    val barBrush = if (day.completedCount == 5) {
                        Brush.verticalGradient(listOf(ext.trackerDotGlow, ext.trackerGreen))
                    } else {
                        Brush.verticalGradient(listOf(ext.accentBlue, ext.iconMidTint))
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = DigitFormatter.formatNumber(day.completedCount, useBnDigits),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (day.completedCount == 5) ext.trackerDotGlow else ext.textPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(86.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ext.dividerColor.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(barFraction)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(barBrush),
                            )
                        }
                        Text(
                            text = day.dayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isToday) ext.accentBlue else ext.textSecondary,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
            }

            HorizontalDivider(color = ext.dividerColor.copy(alpha = 0.5f))

            Text(
                text = stringResource(R.string.tracker_prayer_breakdown),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = ext.textPrimary,
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.prayerBreakdown.forEach { stat ->
                    val pct = (stat.ratio * 100f).toInt().coerceIn(0, 100)
                    NoorAnimatedProgressBar(
                        progress = stat.ratio,
                        height = 6.dp,
                        label = prayerLabel(stat.prayer),
                        trailingText = "${DigitFormatter.formatNumber(pct, useBnDigits)}%",
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
