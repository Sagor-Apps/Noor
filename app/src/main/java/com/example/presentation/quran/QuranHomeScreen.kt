package com.example.presentation.quran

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.designsystem.ArabicUiFontFamily
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.GoldBadge
import com.example.core.designsystem.NoorThemeTokens
import com.example.domain.model.AppLanguage
import com.example.util.DigitFormatter

@Composable
fun QuranHomeScreen(
    modifier: Modifier = Modifier,
    viewModel: QuranViewModel = hiltViewModel(),
    onOpenSurah: (surahNumber: Int, initialAyah: Int) -> Unit,
    onOpenMemorizer: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = NoorThemeTokens.colors
    val isBn = state.settings.language == AppLanguage.BANGLA
    val useBnDigits = state.settings.useBanglaDigits
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Surahs, 1 = Juz, 2 = Bookmarks
    val surahsByNumber = remember(state.surahs) { state.surahs.associateBy { it.number } }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.quran_title),
                style = MaterialTheme.typography.headlineSmall,
                color = ext.textPrimary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Search Bar
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchQueryChanged,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_quran_hint),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.close_action))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_search_input"),
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (state.isSearching) {
                Text(
                    text = stringResource(R.string.search_results_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = ext.goldAccent,
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (state.searchResults.isEmpty()) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.no_search_results),
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.textSecondary,
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(
                            items = state.searchResults,
                            key = { it.id },
                            contentType = { "search_result" },
                        ) { ayah ->
                            val surah = surahsByNumber[ayah.surahNumber]
                            val surahTitle = if (isBn) surah?.nameBangla else surah?.nameTranslit
                            GlassCard(
                                cornerRadius = 18.dp,
                                onClick = { onOpenSurah(ayah.surahNumber, ayah.ayahNumber) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        GoldBadge(
                                            text = "${surahTitle ?: ""} : ${
                                                DigitFormatter.formatNumber(ayah.ayahNumber, useBnDigits)
                                            }",
                                        )
                                    }
                                    Text(
                                        text = ayah.textUthmani,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = ArabicUiFontFamily,
                                            fontSize = 20.sp,
                                            textDirection = TextDirection.Rtl,
                                        ),
                                        color = ext.textPrimary,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Text(
                                        text = if (isBn) ayah.textBangla else ayah.textEnglish,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.textSecondary,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Continue Reading Shortcut
                state.readingProgress?.let { progress ->
                    GlassCard(
                        cornerRadius = 18.dp,
                        highlighted = true,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        onClick = { onOpenSurah(progress.surahNumber, progress.ayahNumber) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = ext.goldAccent)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(stringResource(R.string.continue_reading_title), style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                                    val name = if (isBn) progress.surahNameBangla else progress.surahNameEnglish
                                    val num = DigitFormatter.formatNumber(progress.ayahNumber, useBnDigits)
                                    Text("$name • ${stringResource(R.string.ayah_short)} $num", style = MaterialTheme.typography.titleMedium, color = ext.textPrimary)
                                }
                            }
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = ext.goldAccent)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Quran Memorizer (Hifz) Card
                GlassCard(
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    onClick = onOpenMemorizer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_memorizer_card"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ext.trackerDotGlow)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.memorizer_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ext.textPrimary,
                                )
                                Text(
                                    text = stringResource(R.string.memorizer_subtitle),
                                    style = MaterialTheme.typography.labelSmall,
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
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                // Segmented Tabs
                val tabLabels = listOf(
                    stringResource(R.string.tab_surahs),
                    stringResource(R.string.tab_juz),
                    stringResource(R.string.tab_bookmarks),
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tabLabels.forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabLabels.size),
                            modifier = Modifier.testTag("quran_tab_$idx"),
                        ) {
                            Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                when (selectedTab) {
                    0 -> {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(
                                items = state.surahs,
                                key = { it.number },
                                contentType = { "surah" },
                            ) { surah ->
                                val revText = if (surah.revelationType.equals("Meccan", ignoreCase = true)) {
                                    stringResource(R.string.revelation_meccan)
                                } else {
                                    stringResource(R.string.revelation_medinan)
                                }
                                val ayahCountStr = stringResource(
                                    R.string.verses_count,
                                    DigitFormatter.formatNumber(surah.ayahCount, useBnDigits),
                                )
                                GlassCard(
                                    cornerRadius = 18.dp,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                    onClick = { onOpenSurah(surah.number, 1) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("surah_item_${surah.number}"),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Surface(
                                                shape = CircleShape,
                                                color = ext.goldContainer,
                                                modifier = Modifier.size(38.dp),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = DigitFormatter.formatNumber(surah.number, useBnDigits),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = ext.goldAccent,
                                                        fontWeight = FontWeight.Bold,
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = if (isBn) surah.nameBangla else surah.nameTranslit,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = ext.textPrimary,
                                                )
                                                Text(
                                                    text = "${if (isBn) surah.nameTranslit else surah.nameEnglish} • $revText • $ayahCountStr",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = ext.textSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                        Text(
                                            text = surah.nameArabic,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = ArabicUiFontFamily,
                                                fontSize = 20.sp,
                                            ),
                                            color = ext.goldAccent,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(
                                items = state.juzList,
                                key = { it.juzNumber },
                                contentType = { "juz" },
                            ) { juz ->
                                val startSurah = surahsByNumber[juz.startSurah]
                                val startSurahName = if (isBn) startSurah?.nameBangla else startSurah?.nameTranslit
                                GlassCard(
                                    cornerRadius = 18.dp,
                                    onClick = { onOpenSurah(juz.startSurah, juz.startAyah) },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                shape = CircleShape,
                                                color = ext.goldContainer,
                                                modifier = Modifier.size(38.dp),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = DigitFormatter.formatNumber(juz.juzNumber, useBnDigits),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = ext.goldAccent,
                                                        fontWeight = FontWeight.Bold,
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = "${stringResource(R.string.juz_short)} ${DigitFormatter.formatNumber(juz.juzNumber, useBnDigits)}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = ext.textPrimary,
                                                )
                                                Text(
                                                    text = "${startSurahName ?: ""} • ${stringResource(R.string.ayah_short)} ${DigitFormatter.formatNumber(juz.startAyah, useBnDigits)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = ext.textSecondary,
                                                )
                                            }
                                        }
                                        GoldBadge(
                                            text = stringResource(
                                                R.string.verses_count,
                                                DigitFormatter.formatNumber(juz.ayahCount, useBnDigits),
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        if (state.bookmarks.isEmpty()) {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = ext.goldAccent, modifier = Modifier.size(36.dp))
                                    Text(stringResource(R.string.no_bookmarks_title), style = MaterialTheme.typography.titleMedium, color = ext.textPrimary)
                                    Text(stringResource(R.string.no_bookmarks_desc), style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                                }
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(bottom = 18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(
                                    items = state.bookmarks,
                                    key = { it.id },
                                    contentType = { "bookmark" },
                                ) { bm ->
                                    GlassCard(
                                        cornerRadius = 18.dp,
                                        onClick = { onOpenSurah(bm.surahNumber, bm.ayahNumber) },
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = ext.goldAccent)
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = "${bm.surahName} • ${stringResource(R.string.ayah_short)} ${DigitFormatter.formatNumber(bm.ayahNumber, useBnDigits)}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = ext.textPrimary,
                                                )
                                            }
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = ext.textSecondary)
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
