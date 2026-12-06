package com.example.presentation.quran

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.designsystem.ArabicUiFontFamily
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.GoldBadge
import com.example.core.designsystem.NoorAnimatedProgressBar
import com.example.core.designsystem.NoorThemeTokens
import com.example.domain.model.AppLanguage
import com.example.util.DigitFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranMemorizerScreen(
    onBack: () -> Unit,
    viewModel: QuranMemorizerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = NoorThemeTokens.colors
    val isBn = state.settings.language == AppLanguage.BANGLA
    val useBnDigits = state.settings.useBanglaDigits

    val inStudio = state.activeSurah != null
    BackHandler(enabled = inStudio) {
        viewModel.exitStudio()
    }

    AnimatedContent(
        targetState = inStudio,
        transitionSpec = {
            fadeIn(tween(220)).togetherWith(fadeOut(tween(180)))
        },
        label = "memorizer_mode_switch",
    ) { isStudio ->
        if (isStudio && state.activeSurah != null) {
            QuranMemorizerStudio(
                state = state,
                onBackToList = viewModel::exitStudio,
                onSelectAyah = viewModel::selectAyahIndex,
                onPrevAyah = viewModel::previousAyah,
                onNextAyah = viewModel::nextAyah,
                onToggleMask = viewModel::toggleRecallMask,
                onToggleTranslation = viewModel::toggleTranslationInStudio,
                onIncrementRepeat = viewModel::incrementRepeatCurrentAyah,
                onMarkStatus = viewModel::markCurrentAyahStatus,
                onResetSurah = viewModel::resetActiveSurahProgress,
                onPlayPauseAudio = viewModel::playOrPauseActiveSurah,
            )
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                TopAppBar(
                    title = { Text(stringResource(R.string.memorizer_title), color = ext.textPrimary) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("memorizer_back_button")) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.close_action),
                                tint = ext.textPrimary,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                )

                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxSize()
                            .testTag("memorizer_surah_list"),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Overall Hifz Progress Summary Card
                        item(key = "hifz_overview") {
                            val overallProgress = (state.totalMemorizedAyahs.toFloat() / state.totalQuranAyahs.coerceAtLeast(1).toFloat())
                                .coerceIn(0f, 1f)
                            val overallPct = ((overallProgress * 100f)).toInt()

                            GlassCard(cornerRadius = 24.dp, highlighted = true, modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                shape = CircleShape,
                                                color = ext.trackerGreen.copy(alpha = 0.16f),
                                                modifier = Modifier.size(38.dp),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        Icons.Rounded.AutoAwesome,
                                                        contentDescription = null,
                                                        tint = ext.trackerDotGlow,
                                                        modifier = Modifier.size(20.dp),
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = stringResource(R.string.memorizer_overall_progress),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = ext.textPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                                Text(
                                                    text = stringResource(R.string.memorizer_subtitle),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ext.textSecondary,
                                                )
                                            }
                                        }
                                        GoldBadge(text = "${DigitFormatter.formatNumber(overallPct, useBnDigits)}%")
                                    }

                                    NoorAnimatedProgressBar(
                                        progress = overallProgress,
                                        height = 9.dp,
                                        startColor = ext.accentBlue,
                                        endColor = ext.trackerGreen,
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        HifzStatPill(
                                            value = DigitFormatter.formatNumber(state.totalMemorizedAyahs, useBnDigits),
                                            label = stringResource(R.string.memorizer_stat_memorized),
                                            accent = ext.trackerDotGlow,
                                            modifier = Modifier.weight(1f),
                                        )
                                        HifzStatPill(
                                            value = DigitFormatter.formatNumber(state.totalLearningAyahs, useBnDigits),
                                            label = stringResource(R.string.memorizer_stat_learning),
                                            accent = ext.accentBlue,
                                            modifier = Modifier.weight(1f),
                                        )
                                        HifzStatPill(
                                            value = DigitFormatter.formatNumber(state.completedSurahsCount, useBnDigits),
                                            label = stringResource(R.string.memorizer_stat_surahs),
                                            accent = ext.goldAccent,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }

                        // Filter Tabs
                        item(key = "hifz_filters") {
                            val filters = listOf(
                                MemorizerFilter.ALL to stringResource(R.string.memorizer_filter_all),
                                MemorizerFilter.IN_PROGRESS to stringResource(R.string.memorizer_filter_in_progress),
                                MemorizerFilter.COMPLETED to stringResource(R.string.memorizer_filter_completed),
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                filters.forEachIndexed { idx, (filter, label) ->
                                    SegmentedButton(
                                        selected = state.filter == filter,
                                        onClick = { viewModel.setFilter(filter) },
                                        shape = SegmentedButtonDefaults.itemShape(idx, filters.size),
                                        modifier = Modifier.testTag("memorizer_filter_$idx"),
                                    ) {
                                        Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }

                        if (state.surahSummaries.isEmpty()) {
                            item(key = "empty_filter") {
                                GlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = stringResource(R.string.memorizer_empty_filter),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.textSecondary,
                                    )
                                }
                            }
                        } else {
                            items(
                                items = state.surahSummaries,
                                key = { it.surah.number },
                                contentType = { "hifz_surah" },
                            ) { item ->
                                val surah = item.surah
                                val surahName = if (isBn) surah.nameBangla else surah.nameTranslit
                                val progressText = "${DigitFormatter.formatNumber(item.memorizedCount, useBnDigits)} / ${DigitFormatter.formatNumber(surah.ayahCount, useBnDigits)}"

                                GlassCard(
                                    cornerRadius = 20.dp,
                                    highlighted = item.isCompleted,
                                    onClick = { viewModel.openSurahStudio(surah.number) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("memorizer_surah_${surah.number}"),
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                                    shape = CircleShape,
                                                    color = if (item.isCompleted) ext.trackerGreen.copy(alpha = 0.2f) else ext.goldContainer,
                                                    modifier = Modifier.size(38.dp),
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        if (item.isCompleted) {
                                                            Icon(
                                                                Icons.Rounded.CheckCircle,
                                                                contentDescription = null,
                                                                tint = ext.trackerDotGlow,
                                                                modifier = Modifier.size(20.dp),
                                                            )
                                                        } else {
                                                            Text(
                                                                text = DigitFormatter.formatNumber(surah.number, useBnDigits),
                                                                style = MaterialTheme.typography.labelLarge,
                                                                color = ext.goldAccent,
                                                                fontWeight = FontWeight.Bold,
                                                            )
                                                        }
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = surahName,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = ext.textPrimary,
                                                        fontWeight = FontWeight.SemiBold,
                                                    )
                                                    Text(
                                                        text = "$progressText • ${stringResource(R.string.verses_count, DigitFormatter.formatNumber(surah.ayahCount, useBnDigits))}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = ext.textSecondary,
                                                    )
                                                }
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = surah.nameArabic,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontFamily = ArabicUiFontFamily,
                                                        fontSize = 19.sp,
                                                    ),
                                                    color = ext.goldAccent,
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                    contentDescription = null,
                                                    tint = ext.textSecondary,
                                                )
                                            }
                                        }

                                        NoorAnimatedProgressBar(
                                            progress = item.progress,
                                            height = 6.dp,
                                            startColor = ext.accentBlue,
                                            endColor = ext.trackerGreen,
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "bottom_pad") { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun HifzStatPill(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val ext = NoorThemeTokens.colors
    Surface(
        shape = MaterialTheme.shapes.small,
        color = ext.tileContainer.copy(alpha = 0.78f),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ext.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
