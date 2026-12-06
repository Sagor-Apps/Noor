package com.example.presentation.prayer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.GoldBadge
import com.example.core.designsystem.NoorThemeTokens
import com.example.core.designsystem.SectionHeader
import com.example.domain.model.AppLanguage
import com.example.presentation.common.CityPickerDialog
import com.example.presentation.common.asrMethodLabel
import com.example.presentation.common.calculationMethodLabel
import com.example.presentation.common.prayerLabel
import com.example.util.DigitFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesScreen(
    onBack: () -> Unit,
    onOpenQibla: () -> Unit,
    viewModel: PrayerTimesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = NoorThemeTokens.colors
    val isBn = state.settings.language == AppLanguage.BANGLA
    val useBnDigits = state.settings.useBanglaDigits
    var showCityPicker by remember { mutableStateOf(false) }

    if (showCityPicker) {
        CityPickerDialog(
            cities = state.cities,
            selectedCityId = state.settings.selectedCityId,
            language = state.settings.language,
            onSelect = { viewModel.selectCity(it) },
            onDismiss = { showCityPicker = false },
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.prayer_times_title), color = ext.textPrimary) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("prayer_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.close_action), tint = ext.textPrimary)
                }
            },
            actions = {
                IconButton(onClick = { viewModel.refreshGpsLocation() }) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = stringResource(R.string.settings_refresh_gps), tint = ext.textPrimary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Location & Method Summary Card
                item {
                    GlassCard(
                        cornerRadius = 22.dp,
                        onClick = { showCityPicker = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ext.goldAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBn) state.settings.cachedLocationNameBn else state.settings.cachedLocationNameEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ext.textPrimary,
                                )
                            }
                            Text(
                                text = "${calculationMethodLabel(state.settings.calculationMethod)} • ${asrMethodLabel(state.settings.asrMethod)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.textSecondary,
                            )
                        }
                    }
                }

                // 5 Daily Prayers + Sunrise
                item {
                    val schedule = state.schedule ?: return@item
                    GlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            schedule.prayers.forEach { entry ->
                                val timeStr = DigitFormatter.formatTime(
                                    entry.epochMillis,
                                    schedule.timeZoneId,
                                    useBnDigits,
                                    isBn,
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = prayerLabel(entry.prayer),
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (entry.isCurrent) FontWeight.Bold else FontWeight.Medium,
                                            color = ext.textPrimary,
                                        )
                                        if (entry.isCurrent) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            GoldBadge(text = stringResource(R.string.current_prayer_badge))
                                        }
                                    }
                                    Text(
                                        text = timeStr,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (entry.isCurrent) ext.goldAccent else ext.textPrimary,
                                    )
                                }
                            }
                        }
                    }
                }

                // Sehri & Iftar Card (with Countdown in Ramadan)
                item {
                    val schedule = state.schedule ?: return@item
                    SectionHeader(title = stringResource(R.string.ramadan_fasting_title))
                    Spacer(modifier = Modifier.height(6.dp))
                    GlassCard(cornerRadius = 22.dp, highlighted = state.isRamadan, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.sehri_end_label), style = MaterialTheme.typography.labelMedium, color = ext.textSecondary)
                                Text(
                                    text = DigitFormatter.formatTime(schedule.sehriEndMillis, schedule.timeZoneId, useBnDigits, isBn),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ext.textPrimary,
                                )
                                if (state.isRamadan && state.sehriCountdown.isNotEmpty()) {
                                    Text(
                                        text = "${stringResource(R.string.sehri_countdown)}: ${state.sehriCountdown}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.goldAccent,
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text(stringResource(R.string.iftar_time_label), style = MaterialTheme.typography.labelMedium, color = ext.textSecondary)
                                Text(
                                    text = DigitFormatter.formatTime(schedule.iftarMillis, schedule.timeZoneId, useBnDigits, isBn),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ext.goldAccent,
                                )
                                if (state.isRamadan && state.iftarCountdown.isNotEmpty()) {
                                    Text(
                                        text = "${stringResource(R.string.iftar_countdown)}: ${state.iftarCountdown}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.goldAccent,
                                    )
                                }
                            }
                        }
                    }
                }

                // Sunnah & Extra Times (Ishraq, Chasht, Zawal, Tahajjud)
                item {
                    val schedule = state.schedule ?: return@item
                    SectionHeader(title = stringResource(R.string.sunnah_extra_times_title))
                    Spacer(modifier = Modifier.height(6.dp))
                    GlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            ExtraTimeRow(
                                icon = Icons.Rounded.WbSunny,
                                label = stringResource(R.string.ishraq_label),
                                value = DigitFormatter.formatTime(schedule.ishraqStartMillis, schedule.timeZoneId, useBnDigits, isBn),
                            )
                            ExtraTimeRow(
                                icon = Icons.Rounded.WbSunny,
                                label = stringResource(R.string.chasht_label),
                                value = "${DigitFormatter.formatTime(schedule.chashtStartMillis, schedule.timeZoneId, useBnDigits, isBn)} – ${DigitFormatter.formatTime(schedule.chashtEndMillis, schedule.timeZoneId, useBnDigits, isBn)}",
                            )
                            ExtraTimeRow(
                                icon = Icons.Rounded.WbSunny,
                                label = stringResource(R.string.zawal_label),
                                value = "${DigitFormatter.formatTime(schedule.zawalStartMillis, schedule.timeZoneId, useBnDigits, isBn)} – ${DigitFormatter.formatTime(schedule.zawalEndMillis, schedule.timeZoneId, useBnDigits, isBn)}",
                            )
                            ExtraTimeRow(
                                icon = Icons.Rounded.NightsStay,
                                label = stringResource(R.string.tahajjud_label),
                                value = "${DigitFormatter.formatTime(schedule.tahajjudStartMillis, schedule.timeZoneId, useBnDigits, isBn)} – ${DigitFormatter.formatTime(schedule.fajrForTomorrowMillis, schedule.timeZoneId, useBnDigits, isBn)}",
                            )
                        }
                    }
                }

                // Forbidden (Makruh) Times
                item {
                    val schedule = state.schedule ?: return@item
                    SectionHeader(title = stringResource(R.string.forbidden_times_title))
                    Spacer(modifier = Modifier.height(6.dp))
                    GlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            schedule.forbiddenWindows.forEach { win ->
                                val label = when (win.labelKey) {
                                    "makruh_sunrise" -> stringResource(R.string.makruh_sunrise)
                                    "makruh_zawal" -> stringResource(R.string.makruh_zawal)
                                    else -> stringResource(R.string.makruh_sunset)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Block, contentDescription = null, tint = ext.dangerTint, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(label, style = MaterialTheme.typography.bodyMedium, color = ext.textPrimary)
                                    }
                                    Text(
                                        text = "${DigitFormatter.formatTime(win.startMillis, schedule.timeZoneId, useBnDigits, isBn)} – ${DigitFormatter.formatTime(win.endMillis, schedule.timeZoneId, useBnDigits, isBn)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ext.dangerTint,
                                    )
                                }
                            }
                        }
                    }
                }

                // Qibla quick summary card
                item {
                    val schedule = state.schedule ?: return@item
                    GlassCard(
                        cornerRadius = 22.dp,
                        onClick = onOpenQibla,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = MaterialTheme.shapes.small, color = ext.goldContainer, modifier = Modifier.size(40.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Explore, contentDescription = null, tint = ext.goldAccent)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(stringResource(R.string.qibla_bearing_label), style = MaterialTheme.typography.labelMedium, color = ext.textSecondary)
                                    Text(
                                        text = "${DigitFormatter.formatDecimal(schedule.qiblaDegrees, 1, useBnDigits)}°",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ext.textPrimary,
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(stringResource(R.string.kaaba_distance_label), style = MaterialTheme.typography.labelMedium, color = ext.textSecondary)
                                Text(
                                    text = "${DigitFormatter.formatDecimal(schedule.distanceToKaabaKm, 0, useBnDigits)} ${stringResource(R.string.km_unit)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ext.goldAccent,
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
private fun ExtraTimeRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
) {
    val ext = NoorThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = ext.goldAccent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = ext.textPrimary)
        }
        Text(value, style = MaterialTheme.typography.labelLarge, color = ext.textSecondary)
    }
}
