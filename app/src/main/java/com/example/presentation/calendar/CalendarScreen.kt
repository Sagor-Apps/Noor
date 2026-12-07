package com.example.presentation.calendar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.GoldBadge
import com.example.core.designsystem.NoorThemeTokens
import com.example.core.designsystem.SectionHeader
import com.example.domain.model.AppLanguage
import com.example.util.DigitFormatter
import com.example.util.HijriCalendarEngine

@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    viewModel: CalendarViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = NoorThemeTokens.colors
    val isBn = state.settings.language == AppLanguage.BANGLA
    val useBnDigits = state.settings.useBanglaDigits
    val snackbarHostState = remember { SnackbarHostState() }
    val scheduledPrefix = stringResource(R.string.reminder_scheduled)

    LaunchedEffect(state.reminderMessage) {
        val msg = state.reminderMessage
        if (msg != null) {
            snackbarHostState.showSnackbar("$scheduledPrefix: $msg")
            viewModel.clearReminderMessage()
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(contentType = "header") {
                Text(
                    text = stringResource(R.string.calendar_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = ext.textPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }

            // Hijri vs Gregorian Mode Toggle
            item(contentType = "mode_toggle") {
                val modes = listOf(
                    CalendarViewMode.HIJRI to stringResource(R.string.calendar_mode_hijri),
                    CalendarViewMode.GREGORIAN to stringResource(R.string.calendar_mode_gregorian),
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    modes.forEachIndexed { idx, (mode, label) ->
                        SegmentedButton(
                            selected = state.mode == mode,
                            onClick = { viewModel.setMode(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = modes.size),
                            modifier = Modifier.testTag("calendar_mode_$idx"),
                        ) {
                            Text(label)
                        }
                    }
                }
            }

            // Month Grid Card
            item(contentType = "month_grid") {
                GlassCard(
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            IconButton(onClick = { viewModel.prevMonth() }) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = null,
                                    tint = ext.textPrimary,
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = state.displayMonthTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ext.goldAccent,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = state.secondaryRangeTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.textSecondary,
                                )
                            }
                            Row {
                                IconButton(onClick = { viewModel.jumpToToday() }) {
                                    Icon(
                                        Icons.Rounded.Today,
                                        contentDescription = stringResource(R.string.today_badge),
                                        tint = ext.textPrimary,
                                    )
                                }
                                IconButton(onClick = { viewModel.nextMonth() }) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = ext.textPrimary,
                                    )
                                }
                            }
                        }

                        // Weekday headers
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
                            weekdays.forEachIndexed { idx, dayName ->
                                Text(
                                    text = dayName,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (idx == 5) ext.goldAccent else ext.textSecondary,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        // 6-row grid
                        AnimatedContent(
                            targetState = Pair(state.displayMonthTitle, state.mode),
                            transitionSpec = {
                                fadeIn(tween(200)).togetherWith(fadeOut(tween(150)))
                            },
                            label = "calendar_month_transition",
                        ) { _ ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                val rows = state.dayCells.chunked(7)
                                rows.forEach { week ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                week.forEach { cell ->
                                    val isSelected = state.selectedCell?.let {
                                        it.gregorianYear == cell.gregorianYear &&
                                            it.gregorianMonth == cell.gregorianMonth &&
                                            it.gregorianDay == cell.gregorianDay
                                    } ?: false
                                    val primaryNum = if (state.mode == CalendarViewMode.HIJRI) {
                                        DigitFormatter.formatNumber(cell.hijriDate.day, useBnDigits)
                                    } else {
                                        DigitFormatter.formatNumber(cell.gregorianDay, useBnDigits)
                                    }
                                    val secondaryNum = if (state.mode == CalendarViewMode.HIJRI) {
                                        DigitFormatter.formatNumber(cell.gregorianDay, useBnDigits)
                                    } else {
                                        DigitFormatter.formatNumber(cell.hijriDate.day, useBnDigits)
                                    }

                                    val cellBg by animateColorAsState(
                                        targetValue = when {
                                            cell.isToday -> ext.goldContainer
                                            isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                            else -> Color.Transparent
                                        },
                                        animationSpec = tween(180),
                                        label = "cal_bg",
                                    )
                                    val cellBorder by animateColorAsState(
                                        targetValue = when {
                                            cell.isToday -> ext.goldAccent
                                            isSelected -> ext.glassHighlightBorder
                                            else -> Color.Transparent
                                        },
                                        animationSpec = tween(180),
                                        label = "cal_border",
                                    )

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(0.95f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(cellBg)
                                            .border(1.dp, cellBorder, RoundedCornerShape(12.dp))
                                            .alpha(if (cell.isCurrentMonth) 1f else 0.50f)
                                            .clickable { viewModel.selectDay(cell) }
                                            .padding(3.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = primaryNum,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (cell.isToday) FontWeight.Bold else FontWeight.Medium,
                                                color = if (cell.isToday) ext.goldAccent else ext.textPrimary,
                                            )
                                            Text(
                                                text = secondaryNum,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.textSecondary,
                                            )
                                            if (cell.events.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(1.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(ext.goldAccent),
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
                }
            }

            // Moon-Sighting Adjustment (-2 to +2 days) & Selected Day Card
            item(contentType = "selected_day") {
                GlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.hijri_offset_label),
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.textPrimary,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { viewModel.adjustHijriOffset(-1) },
                                    enabled = state.settings.hijriAdjustmentDays > -2,
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = null)
                                }
                                val offsetVal = state.settings.hijriAdjustmentDays
                                val offsetLabel = (if (offsetVal > 0) "+" else "") +
                                    DigitFormatter.formatNumber(offsetVal, useBnDigits)
                                GoldBadge(text = offsetLabel)
                                IconButton(
                                    onClick = { viewModel.adjustHijriOffset(1) },
                                    enabled = state.settings.hijriAdjustmentDays < 2,
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null)
                                }
                            }
                        }

                        state.selectedCell?.let { sel ->
                            val hMonth = if (isBn) {
                                HijriCalendarEngine.hijriMonthsBangla[sel.hijriDate.month - 1]
                            } else {
                                HijriCalendarEngine.hijriMonthsEnglish[sel.hijriDate.month - 1]
                            }
                            val gMonth = if (isBn) {
                                HijriCalendarEngine.gregorianMonthsBangla[sel.gregorianMonth - 1]
                            } else {
                                HijriCalendarEngine.gregorianMonthsEnglish[sel.gregorianMonth - 1]
                            }
                            val hStr = "${DigitFormatter.formatNumber(sel.hijriDate.day, useBnDigits)} $hMonth, ${DigitFormatter.formatNumber(sel.hijriDate.year, useBnDigits)}"
                            val gStr = "${DigitFormatter.formatNumber(sel.gregorianDay, useBnDigits)} $gMonth, ${DigitFormatter.formatNumber(sel.gregorianYear, useBnDigits)}"
                            Text(
                                text = "$hStr  •  $gStr",
                                style = MaterialTheme.typography.titleSmall,
                                color = ext.goldAccent,
                            )
                            sel.events.forEach { ev ->
                                Text(
                                    text = "• ${if (isBn) ev.titleBangla else ev.titleEnglish}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.textPrimary,
                                )
                            }
                        }
                    }
                }
            }

            // Upcoming Islamic Events
            item(contentType = "section_header") {
                SectionHeader(title = stringResource(R.string.upcoming_events_title))
            }

            items(
                items = state.upcomingEvents,
                key = { it.id },
                contentType = { "event" },
            ) { event ->
                val hMonth = if (isBn) {
                    HijriCalendarEngine.hijriMonthsBangla[event.hijriMonth - 1]
                } else {
                    HijriCalendarEngine.hijriMonthsEnglish[event.hijriMonth - 1]
                }
                val dateBadge = "${DigitFormatter.formatNumber(event.hijriDay, useBnDigits)} $hMonth"
                val countdownBadge = if (event.daysRemaining == 0) {
                    stringResource(R.string.today_badge)
                } else {
                    stringResource(
                        R.string.days_left,
                        DigitFormatter.formatNumber(event.daysRemaining, useBnDigits),
                    )
                }

                GlassCard(
                    cornerRadius = 20.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GoldBadge(text = dateBadge)
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            ) {
                                Text(
                                    text = countdownBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Text(
                            text = if (isBn) event.titleBangla else event.titleEnglish,
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.textPrimary,
                        )
                        Text(
                            text = if (isBn) event.descriptionBangla else event.descriptionEnglish,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textSecondary,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(onClick = { viewModel.scheduleEventReminder(event) }) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.set_reminder))
                            }
                        }
                    }
                }
            }

            item(contentType = "spacer") { Spacer(modifier = Modifier.height(14.dp)) }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
