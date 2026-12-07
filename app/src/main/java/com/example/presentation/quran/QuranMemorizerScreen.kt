package com.example.presentation.quran

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.NoorThemeTokens
import com.example.domain.model.AppLanguage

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

    val inStudio = state.activeSurah != null || state.activeJuzNumber != null
    BackHandler(enabled = inStudio) {
        viewModel.exitStudio()
    }

    AnimatedContent(
        targetState = inStudio,
        transitionSpec = {
            if (targetState) {
                (slideInHorizontally(tween(260)) { it / 5 } + fadeIn(tween(220)))
                    .togetherWith(fadeOut(tween(180)))
            } else {
                fadeIn(tween(220))
                    .togetherWith(slideOutHorizontally(tween(220)) { it / 5 } + fadeOut(tween(180)))
            }
        },
        label = "memorizer_mode_switch",
    ) { isStudio ->
        if (isStudio && (state.activeSurah != null || state.activeJuzNumber != null)) {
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
                    title = {
                        Text(
                            text = stringResource(R.string.memorizer_title),
                            color = ext.textPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    },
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
                        // 2x2 Hifz Stat Grid
                        item(key = "hifz_stat_grid") {
                            MemorizerStatGrid(
                                totalMemorized = state.totalMemorizedAyahs,
                                totalQuranAyahs = state.totalQuranAyahs,
                                completedSurahs = state.completedSurahsCount,
                                completedJuz = state.completedJuzCount,
                                useBnDigits = useBnDigits,
                            )
                        }

                        // 3-Tab Switcher: Surah | Juz | Ayah
                        item(key = "hifz_tabs") {
                            MemorizerTabBar(
                                selectedTab = state.selectedTab,
                                onSelectTab = viewModel::selectTab,
                            )
                        }

                        // Optional Ayah search field on Ayah tab
                        if (state.selectedTab == MemorizerTab.AYAH) {
                            item(key = "ayah_search_bar") {
                                OutlinedTextField(
                                    value = state.ayahSearchQuery,
                                    onValueChange = viewModel::onAyahSearchChanged,
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    placeholder = {
                                        Text(
                                            text = stringResource(R.string.memorizer_search_ayah_hint),
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.Search,
                                            contentDescription = null,
                                            tint = ext.iconLightTint,
                                        )
                                    },
                                    trailingIcon = {
                                        if (state.ayahSearchQuery.isNotEmpty()) {
                                            IconButton(onClick = { viewModel.onAyahSearchChanged("") }) {
                                                Icon(
                                                    Icons.Rounded.Close,
                                                    contentDescription = stringResource(R.string.close_action),
                                                    tint = ext.textSecondary,
                                                )
                                            }
                                        }
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ext.accentBlue,
                                        unfocusedBorderColor = ext.glassBorder,
                                        focusedContainerColor = ext.tileContainer.copy(alpha = 0.65f),
                                        unfocusedContainerColor = ext.tileContainer.copy(alpha = 0.45f),
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }

                        // Sub-filter pills when user already started or wants quick filtering
                        if (state.totalMemorizedAyahs > 0 || state.totalLearningAyahs > 0) {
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
                        }

                        when (state.selectedTab) {
                            MemorizerTab.SURAH -> {
                                if (state.surahSummaries.isEmpty()) {
                                    item(key = "empty_surah_filter") {
                                        EmptyMemorizerFilterCard()
                                    }
                                } else {
                                    items(
                                        items = state.surahSummaries,
                                        key = { "surah_${it.surah.number}" },
                                        contentType = { "hifz_surah" },
                                    ) { item ->
                                        SurahHifzCard(
                                            item = item,
                                            isBn = isBn,
                                            useBnDigits = useBnDigits,
                                            onClick = { viewModel.openSurahStudio(item.surah.number) },
                                            modifier = Modifier.animateItem(),
                                        )
                                    }
                                }
                            }

                            MemorizerTab.JUZ -> {
                                if (state.juzSummaries.isEmpty()) {
                                    item(key = "empty_juz_filter") {
                                        EmptyMemorizerFilterCard()
                                    }
                                } else {
                                    items(
                                        items = state.juzSummaries,
                                        key = { "juz_${it.juzNumber}" },
                                        contentType = { "hifz_juz" },
                                    ) { item ->
                                        JuzHifzCard(
                                            item = item,
                                            isBn = isBn,
                                            useBnDigits = useBnDigits,
                                            onClick = { viewModel.openJuzStudio(item.juzNumber) },
                                            modifier = Modifier.animateItem(),
                                        )
                                    }
                                }
                            }

                            MemorizerTab.AYAH -> {
                                if (state.ayahTabItems.isEmpty()) {
                                    item(key = "empty_ayah_filter") {
                                        EmptyMemorizerFilterCard()
                                    }
                                } else {
                                    items(
                                        items = state.ayahTabItems,
                                        key = { "ayah_${it.id}" },
                                        contentType = { "hifz_ayah" },
                                    ) { ayah ->
                                        AyahHifzCard(
                                            ayah = ayah,
                                            surah = state.allSurahsByNumber[ayah.surahNumber],
                                            memStatus = state.allMemorizedMap[ayah.surahNumber to ayah.ayahNumber],
                                            isBn = isBn,
                                            useBnDigits = useBnDigits,
                                            onToggleMemorized = {
                                                viewModel.toggleQuickAyahMemorized(ayah.surahNumber, ayah.ayahNumber)
                                            },
                                            onOpenInStudio = {
                                                viewModel.openSurahStudio(ayah.surahNumber, ayah.ayahNumber)
                                            },
                                            modifier = Modifier.animateItem(),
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
private fun EmptyMemorizerFilterCard() {
    val ext = NoorThemeTokens.colors
    GlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.memorizer_empty_filter),
            style = MaterialTheme.typography.bodyMedium,
            color = ext.textSecondary,
        )
    }
}
