package com.example.presentation.home

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.NoorThemeTokens
import com.example.core.designsystem.PermissionRationaleCard
import com.example.domain.model.AppLanguage
import com.example.domain.model.PrayerName
import com.example.presentation.common.CityPickerDialog
import com.example.presentation.common.prayerLabel
import com.example.util.DigitFormatter

private data class QuickTileSpec(
    val labelRes: Int,
    val iconType: HomeTileIconType,
    val onClick: () -> Unit,
)

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
    onOpenPrayerSchedule: () -> Unit,
    onOpenQuran: () -> Unit,
    onContinueSurah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onOpenQibla: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenZakat: () -> Unit,
    onOpenDuas: () -> Unit,
    onOpenMirath: () -> Unit = {},
    onOpenCalendar: () -> Unit = {},
    onOpenTracker: () -> Unit = {},
    onOpenMemorizer: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = NoorThemeTokens.colors
    val isBn = state.settings.language == AppLanguage.BANGLA
    val useBnDigits = state.settings.useBanglaDigits

    var showCityDialog by remember { mutableStateOf(false) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.onLocationPermissionGranted()
        } else {
            viewModel.dismissLocationRationale()
        }
    }

    if (showCityDialog) {
        CityPickerDialog(
            cities = state.cities,
            selectedCityId = state.settings.selectedCityId,
            language = state.settings.language,
            onSelect = { viewModel.selectManualCity(it) },
            onDismiss = { showCityDialog = false },
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .testTag("home_list"),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Item 0: Clean Top Date + Location Chip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.headerDateFormatted.ifEmpty { state.gregorianFormatted },
                            fontSize = 18.sp,
                            lineHeight = 23.sp,
                            color = ext.accentBlue,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (state.hijriFormatted.isNotEmpty()) {
                            Text(
                                text = state.hijriFormatted,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { showCityDialog = true }
                            .testTag("home_location_chip"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = ext.tileContainer.copy(alpha = 0.9f),
                            border = BorderStroke(0.75.dp, ext.dividerColor),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = stringResource(R.string.settings_select_city),
                                    tint = ext.accentBlue,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isBn) state.settings.cachedLocationNameBn else state.settings.cachedLocationNameEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ext.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 128.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Item 1: Optional Location Permission Rationale
            item {
                AnimatedVisibility(
                    visible = state.settings.useAutoLocation &&
                        !state.hasLocationPermission &&
                        !state.locationRationaleDismissed,
                ) {
                    PermissionRationaleCard(
                        icon = Icons.Rounded.LocationOn,
                        title = stringResource(R.string.perm_location_title),
                        rationale = stringResource(R.string.perm_location_rationale),
                        allowLabel = stringResource(R.string.allow_action),
                        secondaryLabel = stringResource(R.string.manual_city_action),
                        onAllow = { locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
                        onSecondary = {
                            viewModel.dismissLocationRationale()
                            showCityDialog = true
                        },
                    )
                }
            }

            // Item 2: Hero Prayer Dashboard (Now : Prayer + Circular Countdown + 5-Prayer Strip)
            item {
                val schedule = state.schedule
                if (schedule != null) {
                    val currentObligatory = schedule.currentPrayer?.takeIf { it != PrayerName.SUNRISE }
                    val isCurrentObligatory = currentObligatory != null
                    val displayPrayer = currentObligatory ?: schedule.nextPrayer
                    val displayPrayerMillis = if (isCurrentObligatory) {
                        schedule.prayers.firstOrNull { it.prayer == displayPrayer }?.epochMillis
                            ?: schedule.nextPrayerMillis
                    } else {
                        schedule.nextPrayerMillis
                    }

                    val (timeMain, timePeriod) = DigitFormatter.formatTimeParts(
                        displayPrayerMillis,
                        schedule.timeZoneId,
                        useBnDigits,
                        isBn,
                    )
                    val sehriStr = DigitFormatter.formatCompactStripTime(
                        schedule.sehriEndMillis,
                        schedule.timeZoneId,
                        useBnDigits,
                        isBn,
                    )
                    val iftarStr = DigitFormatter.formatCompactStripTime(
                        schedule.iftarMillis,
                        schedule.timeZoneId,
                        useBnDigits,
                        isBn,
                    )
                    val fivePrayers = schedule.prayers.filter { it.prayer != PrayerName.SUNRISE }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(onClick = onOpenPrayerSchedule)
                            .padding(vertical = 4.dp)
                            .testTag("home_next_prayer_card"),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Left Column: Now : Prayer, Start Time, Suhur & Iftar
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                ) {
                                    val prefix = if (isCurrentObligatory) {
                                        stringResource(R.string.now_prefix)
                                    } else {
                                        stringResource(R.string.next_prefix)
                                    }
                                    Text(
                                        text = "$prefix ${prayerLabel(displayPrayer)}",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = ext.textPrimary,
                                    )
                                    val dotColor = if (isCurrentObligatory) ext.trackerDotGlow else ext.accentBlue
                                    val pulseTransition = rememberInfiniteTransition(label = "live_dot_pulse")
                                    val dotHaloScale by pulseTransition.animateFloat(
                                        initialValue = 0.85f,
                                        targetValue = 1.45f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                                            repeatMode = RepeatMode.Reverse,
                                        ),
                                        label = "live_dot_halo_scale",
                                    )
                                    Box(
                                        modifier = Modifier.size(16.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .graphicsLayer {
                                                    scaleX = dotHaloScale
                                                    scaleY = dotHaloScale
                                                }
                                                .background(dotColor.copy(alpha = 0.24f), CircleShape),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .background(dotColor, CircleShape),
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = timeMain,
                                        fontSize = 32.sp,
                                        lineHeight = 36.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ext.textPrimary,
                                    )
                                    Text(
                                        text = timePeriod,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ext.textPrimary,
                                        modifier = Modifier.padding(bottom = 4.dp),
                                    )
                                    Text(
                                        text = stringResource(R.string.start_time_note),
                                        fontSize = 11.5.sp,
                                        color = ext.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(bottom = 4.dp),
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = "${stringResource(R.string.suhur_short)} $sehriStr",
                                    fontSize = 13.5.sp,
                                    color = ext.textPrimary.copy(alpha = 0.88f),
                                    fontWeight = FontWeight.Normal,
                                )
                                Text(
                                    text = "${stringResource(R.string.iftar_short)} $iftarStr",
                                    fontSize = 13.5.sp,
                                    color = ext.textPrimary.copy(alpha = 0.88f),
                                    fontWeight = FontWeight.Normal,
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            // Right Column: Circular Countdown Arc
                            PrayerCountdownGauge(
                                progress = state.currentPrayerProgress,
                                countdownText = state.countdownText,
                                timeLabel = stringResource(R.string.gauge_time_top),
                                leftLabel = stringResource(R.string.gauge_left_bottom),
                            )
                        }

                        HorizontalDivider(
                            thickness = 1.dp,
                            color = ext.dividerColor,
                        )

                        // Horizontal 5-Prayer Strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            fivePrayers.forEach { entry ->
                                val isActive = entry.isCurrent
                                val timeStr = DigitFormatter.formatCompactStripTime(
                                    entry.epochMillis,
                                    schedule.timeZoneId,
                                    useBnDigits,
                                    isBn,
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.5.dp)
                                            .background(
                                                color = if (isActive) ext.textPrimary else ext.textSecondary.copy(alpha = 0.48f),
                                                shape = CircleShape,
                                            ),
                                    )
                                    Spacer(modifier = Modifier.height(1.dp))
                                    Text(
                                        text = prayerLabel(entry.prayer),
                                        fontSize = 12.5.sp,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isActive) ext.textPrimary else ext.textSecondary,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                    Text(
                                        text = timeStr,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (isActive) ext.textPrimary else ext.textSecondary.copy(alpha = 0.85f),
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Item 3: 4x2 Quick Access Icon Grid
            item {
                val tiles = listOf(
                    QuickTileSpec(R.string.tile_prayer_time, HomeTileIconType.PRAYER_TIME, onOpenPrayerSchedule),
                    QuickTileSpec(R.string.tile_quran, HomeTileIconType.QURAN, onOpenQuran),
                    QuickTileSpec(R.string.tile_duas, HomeTileIconType.DUA, onOpenDuas),
                    QuickTileSpec(R.string.tile_mirath, HomeTileIconType.MIRATH, onOpenMirath),
                    QuickTileSpec(R.string.tile_qibla, HomeTileIconType.QIBLA, onOpenQibla),
                    QuickTileSpec(R.string.tile_tasbih, HomeTileIconType.TASBIH, onOpenTasbih),
                    QuickTileSpec(R.string.tile_zakat, HomeTileIconType.ZAKAT, onOpenZakat),
                    QuickTileSpec(R.string.tile_hijri, HomeTileIconType.HIJRI, onOpenCalendar),
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (rowIndex in 0 until 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            for (colIndex in 0 until 4) {
                                val index = rowIndex * 4 + colIndex
                                val spec = tiles[index]
                                HomeQuickTileItem(
                                    label = stringResource(spec.labelRes),
                                    iconType = spec.iconType,
                                    onClick = spec.onClick,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("quick_tile_$index"),
                                )
                            }
                        }
                    }
                }
            }

            // Item 4: Interactive Prayer Tracker + Continue Reading Quran Shortcut
            item {
                val log = state.todayPrayerLog
                val doneCount = listOf(log.fajr, log.dhuhr, log.asr, log.maghrib, log.isha).count { it }
                val completedFormatted = "${DigitFormatter.formatNumber(doneCount, useBnDigits)} / ${DigitFormatter.formatNumber(5, useBnDigits)}"
                val progress = state.readingProgress

                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    HomePrayerTrackerSection(
                        todayLog = log,
                        onTogglePrayer = viewModel::togglePrayerTracked,
                        onOpenFullTracker = onOpenTracker,
                        completedFormatted = completedFormatted,
                        streakDays = state.prayerStreakDays,
                        streakBadgeText = DigitFormatter.formatNumber(state.prayerStreakDays, useBnDigits),
                    )

                    GlassCard(
                        cornerRadius = 18.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        onClick = {
                            if (progress != null) {
                                onContinueSurah(progress.surahNumber, progress.ayahNumber)
                            } else {
                                onOpenQuran()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_continue_reading_card"),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ext.tileContainer,
                                    modifier = Modifier.size(42.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                            contentDescription = null,
                                            tint = ext.accentBlue,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.continue_reading_title),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ext.textSecondary,
                                    )
                                    if (progress != null) {
                                        val surahTitle = if (isBn) progress.surahNameBangla else progress.surahNameEnglish
                                        val ayahNum = DigitFormatter.formatNumber(progress.ayahNumber, useBnDigits)
                                        Text(
                                            text = "$surahTitle • ${stringResource(R.string.ayah_short)} $ayahNum",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ext.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    } else {
                                        Text(
                                            text = stringResource(R.string.start_reading_hint),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ext.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = ext.accentBlue,
                                modifier = Modifier.size(34.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = stringResource(R.string.continue_reading_title),
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }

                    GlassCard(
                        cornerRadius = 18.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        onClick = onOpenMemorizer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_memorizer_card"),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ext.trackerGreen.copy(alpha = 0.16f),
                                    modifier = Modifier.size(42.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = ext.trackerDotGlow,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.memorizer_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ext.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val memorizedFormatted = DigitFormatter.formatNumber(state.memorizedAyahCount, useBnDigits)
                                    Text(
                                        text = if (state.memorizedAyahCount > 0) {
                                            "$memorizedFormatted ${stringResource(R.string.memorizer_stat_memorized)} • ${stringResource(R.string.memorizer_subtitle)}"
                                        } else {
                                            stringResource(R.string.memorizer_subtitle)
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ext.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = stringResource(R.string.memorizer_title),
                                tint = ext.textSecondary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}
