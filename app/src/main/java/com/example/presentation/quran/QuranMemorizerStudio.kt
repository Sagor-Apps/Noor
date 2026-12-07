package com.example.presentation.quran

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.GoldBadge
import com.example.core.designsystem.NoorAnimatedProgressBar
import com.example.core.designsystem.NoorThemeTokens
import com.example.core.designsystem.QuranArabicFontFamily
import com.example.domain.model.AppLanguage
import com.example.util.DigitFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranMemorizerStudio(
    state: QuranMemorizerUiState,
    onBackToList: () -> Unit,
    onSelectAyah: (Int) -> Unit,
    onPrevAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onToggleMask: () -> Unit,
    onToggleTranslation: () -> Unit,
    onIncrementRepeat: () -> Unit,
    onMarkStatus: (Int) -> Unit,
    onResetSurah: () -> Unit,
    onPlayPauseAudio: () -> Unit,
) {
    val ext = NoorThemeTokens.colors
    val view = LocalView.current
    val surah = state.activeSurah
    val activeJuz = state.activeJuzNumber
    if (surah == null && activeJuz == null) return

    val isBn = state.settings.language == AppLanguage.BANGLA
    val useBnDigits = state.settings.useBanglaDigits
    val studioTitle = when {
        surah != null -> if (isBn) surah.nameBangla else surah.nameTranslit
        activeJuz != null -> "${stringResource(R.string.juz_short)} ${DigitFormatter.formatNumber(activeJuz, useBnDigits)}"
        else -> ""
    }
    val totalInScope = surah?.ayahCount ?: state.activeAyahs.size.coerceAtLeast(1)
    val memorizedInScope = state.activeAyahs.count { ayah ->
        state.activeAyahStatusMap[ayah.surahNumber to ayah.ayahNumber]?.status == 2
    }
    val scopeProgress = (memorizedInScope.toFloat() / totalInScope.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    val ayah = state.activeAyahs.getOrNull(state.activeAyahIndex)
    val ayahEntityStatus = ayah?.let { state.activeAyahStatusMap[it.surahNumber to it.ayahNumber] }
    val activeAyahSurah = ayah?.let { state.allSurahsByNumber[it.surahNumber] } ?: surah
    val rowListState = rememberLazyListState()
    var showResetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.activeAyahIndex) {
        if (state.activeAyahs.isNotEmpty()) {
            rowListState.animateScrollToItem(state.activeAyahIndex.coerceIn(0, state.activeAyahs.lastIndex))
        }
    }

    if (showResetDialog && surah != null) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(stringResource(R.string.memorizer_reset_title)) },
            text = { Text(stringResource(R.string.memorizer_reset_desc, studioTitle)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetSurah()
                    },
                ) {
                    Text(stringResource(R.string.memorizer_reset_confirm), color = ext.dangerTint)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.close_action))
                }
            },
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(studioTitle, maxLines = 1, color = ext.textPrimary, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${DigitFormatter.formatNumber(memorizedInScope, useBnDigits)} / ${DigitFormatter.formatNumber(totalInScope, useBnDigits)} ${stringResource(R.string.memorizer_stat_memorized)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.textSecondary,
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBackToList, modifier = Modifier.testTag("memorizer_studio_back")) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.close_action),
                        tint = ext.textPrimary,
                    )
                }
            },
            actions = {
                IconButton(onClick = onToggleTranslation) {
                    Icon(
                        Icons.Rounded.Translate,
                        contentDescription = stringResource(R.string.toggle_translation),
                        tint = if (state.showTranslationInStudio) ext.goldAccent else ext.textSecondary,
                    )
                }
                if (surah != null) {
                    IconButton(onClick = { showResetDialog = true }) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.memorizer_reset_title),
                            tint = ext.textSecondary,
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NoorAnimatedProgressBar(
                    progress = scopeProgress,
                    height = 7.dp,
                    startColor = ext.accentBlue,
                    endColor = ext.trackerGreen,
                )

                // Ayah Selector Strip
                LazyRow(
                    state = rowListState,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                ) {
                    itemsIndexed(state.activeAyahs, key = { _, item -> item.id }) { idx, item ->
                        val isCurrent = idx == state.activeAyahIndex
                        val status = state.activeAyahStatusMap[item.surahNumber to item.ayahNumber]?.status ?: 0
                        val chipBg = when {
                            isCurrent -> ext.accentBlue
                            status == 2 -> ext.trackerGreen.copy(alpha = 0.24f)
                            status == 1 -> ext.goldContainer
                            else -> ext.tileContainer
                        }
                        val chipTextColor = when {
                            isCurrent -> MaterialTheme.colorScheme.onPrimary
                            status == 2 -> ext.trackerDotGlow
                            status == 1 -> ext.goldAccent
                            else -> ext.textSecondary
                        }
                        val chipLabel = if (activeJuz != null) {
                            "${DigitFormatter.formatNumber(item.surahNumber, useBnDigits)}:${DigitFormatter.formatNumber(item.ayahNumber, useBnDigits)}"
                        } else {
                            DigitFormatter.formatNumber(item.ayahNumber, useBnDigits)
                        }
                        Surface(
                            shape = CircleShape,
                            color = chipBg,
                            border = if (isCurrent) BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)) else null,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 42.dp, minHeight = 36.dp)
                                .clip(CircleShape)
                                .clickable { onSelectAyah(idx) },
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = chipLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = chipTextColor,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                // Active Ayah Practice Card
                if (ayah == null) {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ext.goldAccent)
                    }
                } else {
                    val isMemorized = ayahEntityStatus?.status == 2
                    val isLearning = ayahEntityStatus?.status == 1
                    val reps = ayahEntityStatus?.repetitions ?: 0
                    val playingSurahNum = activeAyahSurah?.number ?: ayah.surahNumber
                    val isThisPlaying = state.playback.activeSurahNumber == playingSurahNum && state.playback.isPlaying
                    val isThisBuffering = state.playback.activeSurahNumber == playingSurahNum && state.playback.isBuffering

                    GlassCard(
                        cornerRadius = 26.dp,
                        highlighted = isMemorized,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val badgePrefix = if (activeJuz != null && activeAyahSurah != null) {
                                    val sName = if (isBn) activeAyahSurah.nameBangla else activeAyahSurah.nameTranslit
                                    "$sName • "
                                } else {
                                    ""
                                }
                                GoldBadge(
                                    text = "$badgePrefix${stringResource(R.string.ayah_short)} ${DigitFormatter.formatNumber(ayah.ayahNumber, useBnDigits)}",
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    if (isMemorized) {
                                        GoldBadge(text = stringResource(R.string.memorizer_badge_memorized))
                                    } else if (isLearning) {
                                        GoldBadge(text = stringResource(R.string.memorizer_badge_learning))
                                    }
                                    IconButton(onClick = onPlayPauseAudio) {
                                        if (isThisBuffering) {
                                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                        } else {
                                            Icon(
                                                imageVector = if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                contentDescription = stringResource(R.string.play_recitation),
                                                tint = ext.goldAccent,
                                            )
                                        }
                                    }
                                }
                            }

                            AnimatedContent(
                                targetState = Triple(ayah.surahNumber, ayah.ayahNumber, state.hideArabicRecall),
                                transitionSpec = {
                                    (fadeIn(tween(240)) + slideInHorizontally(tween(220)) { it / 12 })
                                        .togetherWith(fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { -it / 12 })
                                },
                                label = "hifz_ayah_reveal",
                            ) { (_, _, masked) ->
                                if (masked) {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = ext.tileContainer.copy(alpha = 0.85f),
                                        border = BorderStroke(1.dp, ext.glassBorder),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable(onClick = onToggleMask),
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 36.dp, horizontal = 16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.VisibilityOff,
                                                contentDescription = null,
                                                tint = ext.goldAccent,
                                                modifier = Modifier.size(32.dp),
                                            )
                                            Text(
                                                text = stringResource(R.string.memorizer_recall_hidden_title),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = ext.textPrimary,
                                                textAlign = TextAlign.Center,
                                            )
                                            Text(
                                                text = stringResource(R.string.memorizer_recall_hidden_hint),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ext.textSecondary,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        val arabicNum = DigitFormatter.toArabicDigits(ayah.ayahNumber)
                                        Text(
                                            text = "${ayah.textUthmani}  ﴿$arabicNum﴾",
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontFamily = QuranArabicFontFamily,
                                                fontSize = state.settings.arabicFontSizeSp.sp,
                                                lineHeight = (state.settings.arabicFontSizeSp * 1.8f).sp,
                                                textDirection = TextDirection.Rtl,
                                            ),
                                            color = ext.textPrimary,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                        if (state.showTranslationInStudio) {
                                            Text(
                                                text = if (isBn) ayah.textBangla else ayah.textEnglish,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = ext.textSecondary,
                                            )
                                        }
                                    }
                                }
                            }

                            // Recall Mask Toggle & Repeat Practice Counter
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedButton(
                                    onClick = onToggleMask,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("memorizer_recall_toggle"),
                                ) {
                                    Icon(
                                        imageVector = if (state.hideArabicRecall) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(
                                            if (state.hideArabicRecall) R.string.memorizer_reveal_arabic else R.string.memorizer_hide_arabic,
                                        ),
                                        maxLines = 1,
                                    )
                                }

                                FilledTonalButton(
                                    onClick = {
                                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                        onIncrementRepeat()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("memorizer_repeat_button"),
                                ) {
                                    Icon(Icons.Rounded.Repeat, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(
                                            R.string.memorizer_repeat_count,
                                            DigitFormatter.formatNumber(reps, useBnDigits),
                                        ),
                                        maxLines = 1,
                                    )
                                }
                            }

                            // Learning vs Memorized Action Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                        onMarkStatus(1)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("memorizer_mark_learning"),
                                ) {
                                    Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.memorizer_badge_learning), maxLines = 1)
                                }

                                Button(
                                    onClick = {
                                        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                                        onMarkStatus(2)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isMemorized) ext.trackerGreen else MaterialTheme.colorScheme.primary,
                                        contentColor = Color.White,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("memorizer_mark_memorized"),
                                ) {
                                    Icon(
                                        imageVector = if (isMemorized) Icons.Rounded.CheckCircle else Icons.Rounded.BookmarkAdded,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.memorizer_mark_memorized), maxLines = 1)
                                }
                            }
                        }
                    }

                    // Prev / Next Ayah Navigation Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onPrevAyah,
                            enabled = state.activeAyahIndex > 0,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.memorizer_prev_ayah))
                        }
                        Button(
                            onClick = onNextAyah,
                            enabled = state.activeAyahIndex < state.activeAyahs.lastIndex,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(R.string.memorizer_next_ayah))
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
