package com.example.presentation.quran

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.designsystem.ArabicUiFontFamily
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.GoldBadge
import com.example.core.designsystem.IslamicPatternBackground
import com.example.core.designsystem.NoorAnimatedProgressBar
import com.example.core.designsystem.NoorTheme
import com.example.core.designsystem.NoorThemeTokens
import com.example.core.designsystem.QuranArabicFontFamily
import com.example.domain.model.AppLanguage
import com.example.util.DigitFormatter
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun SurahReaderScreen(
    onBack: () -> Unit,
    viewModel: SurahReaderViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    var showJumpDialog by remember { mutableStateOf(false) }
    var showReaderSettings by remember { mutableStateOf(false) }
    var scrolledInitially by remember { mutableStateOf(false) }

    val copiedMsg = stringResource(R.string.ayah_copied_msg)

    // Scroll to initial ayah once loaded
    LaunchedEffect(state.ayahs.size) {
        if (!scrolledInitially && state.ayahs.isNotEmpty()) {
            val targetIdx = (state.initialScrollAyah - 1).coerceIn(0, state.ayahs.lastIndex)
            if (targetIdx > 0) {
                listState.scrollToItem(targetIdx)
            }
            scrolledInitially = true
        }
    }

    // Auto-save reading position
    LaunchedEffect(listState, state.ayahs) {
        if (state.ayahs.isEmpty()) return@LaunchedEffect
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .debounce(400L)
            .collect { idx ->
                val ayah = state.ayahs.getOrNull(idx)
                if (ayah != null) {
                    viewModel.saveProgress(ayah.ayahNumber)
                }
            }
    }

    val isBn = state.settings.language == AppLanguage.BANGLA
    val useBnDigits = state.settings.useBanglaDigits

    if (showJumpDialog && state.ayahs.isNotEmpty()) {
        var ayahText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = { Text(stringResource(R.string.go_to_ayah)) },
            text = {
                OutlinedTextField(
                    value = ayahText,
                    onValueChange = { ayahText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(stringResource(R.string.ayah_number_hint)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val num = ayahText.toIntOrNull()
                        if (num != null) {
                            val idx = (num - 1).coerceIn(0, state.ayahs.lastIndex)
                            scope.launch { listState.animateScrollToItem(idx) }
                        }
                        showJumpDialog = false
                    },
                ) {
                    Text(stringResource(R.string.go_action))
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) {
                    Text(stringResource(R.string.close_action))
                }
            },
        )
    }

    // Override theme if Quran Night Reading Mode is enabled
    NoorTheme(
        themeMode = state.settings.themeMode,
        language = state.settings.language,
        forceDark = state.settings.quranNightMode,
    ) {
        val ext = NoorThemeTokens.colors

        if (showReaderSettings) {
            ModalBottomSheet(onDismissRequest = { showReaderSettings = false }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(stringResource(R.string.font_settings_title), style = MaterialTheme.typography.titleLarge)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(stringResource(R.string.toggle_translation))
                        Switch(checked = state.settings.showTranslation, onCheckedChange = { viewModel.toggleTranslation() })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(stringResource(R.string.toggle_tafsir))
                        Switch(checked = state.settings.showTafsir, onCheckedChange = { viewModel.toggleTafsir() })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(stringResource(R.string.night_reading_mode))
                        Switch(checked = state.settings.quranNightMode, onCheckedChange = { viewModel.toggleNightMode() })
                    }

                    Text("${stringResource(R.string.arabic_font_size)}: ${state.settings.arabicFontSizeSp.toInt()}sp")
                    Slider(
                        value = state.settings.arabicFontSizeSp,
                        onValueChange = viewModel::setArabicFontSize,
                        valueRange = 20f..42f,
                    )

                    Text("${stringResource(R.string.translation_font_size)}: ${state.settings.translationFontSizeSp.toInt()}sp")
                    Slider(
                        value = state.settings.translationFontSizeSp,
                        onValueChange = viewModel::setTranslationFontSize,
                        valueRange = 12f..22f,
                    )

                    Text(stringResource(R.string.reciter_label), style = MaterialTheme.typography.titleMedium)
                    state.reciters.forEach { reciter ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            RadioButton(
                                selected = state.settings.selectedReciterId == reciter.id,
                                onClick = { viewModel.selectReciter(reciter.id) },
                            )
                            Text(if (isBn) reciter.nameBangla else reciter.nameEnglish)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        IslamicPatternBackground {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    val surah = state.surah
                    val surahTitle = if (surah != null) {
                        if (isBn) surah.nameBangla else surah.nameTranslit
                    } else ""

                    TopAppBar(
                        title = {
                            Column {
                                Text(surahTitle, maxLines = 1, color = ext.textPrimary)
                                if (surah != null) {
                                    Text(
                                        text = "${surah.nameArabic} • ${
                                            stringResource(
                                                R.string.verses_count,
                                                DigitFormatter.formatNumber(surah.ayahCount, useBnDigits),
                                            )
                                        }",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.textSecondary,
                                    )
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_button")) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.close_action),
                                    tint = ext.textPrimary,
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = { showJumpDialog = true }) {
                                Icon(
                                    Icons.Rounded.Numbers,
                                    contentDescription = stringResource(R.string.go_to_ayah),
                                    tint = ext.textPrimary,
                                )
                            }
                            IconButton(onClick = { viewModel.toggleTranslation() }) {
                                Icon(
                                    Icons.Rounded.Translate,
                                    contentDescription = stringResource(R.string.toggle_translation),
                                    tint = if (state.settings.showTranslation) ext.goldAccent else ext.textSecondary,
                                )
                            }
                            IconButton(onClick = { viewModel.toggleNightMode() }) {
                                Icon(
                                    Icons.Rounded.DarkMode,
                                    contentDescription = stringResource(R.string.night_reading_mode),
                                    tint = if (state.settings.quranNightMode) ext.goldAccent else ext.textSecondary,
                                )
                            }
                            IconButton(onClick = { showReaderSettings = true }) {
                                Icon(
                                    Icons.Rounded.FormatSize,
                                    contentDescription = stringResource(R.string.font_settings_title),
                                    tint = ext.textPrimary,
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    )

                    // Audio Player & Offline Download Bar
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        val playback = state.playback
                        val surahNum = surah?.number ?: 1
                        val isThisPlaying = playback.activeSurahNumber == surahNum && playback.isPlaying
                        val isThisBuffering = playback.activeSurahNumber == surahNum && playback.isBuffering
                        val isDownloading = playback.downloadingSurahs.contains(surahNum)
                        val progress = playback.downloadProgress[surahNum] ?: 0f

                        GlassCard(
                            cornerRadius = 20.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        IconButton(
                                            onClick = { viewModel.playOrPauseSurah() },
                                            modifier = Modifier.testTag("reader_audio_play_pause"),
                                        ) {
                                            if (isThisBuffering) {
                                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                            } else {
                                                Icon(
                                                    imageVector = if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                    contentDescription = stringResource(
                                                        if (isThisPlaying) R.string.pause_recitation else R.string.play_recitation
                                                    ),
                                                    tint = ext.goldAccent,
                                                )
                                            }
                                        }
                                        val reciter = state.reciters.firstOrNull { it.id == state.settings.selectedReciterId }
                                        Column {
                                            Text(
                                                text = if (isThisPlaying) stringResource(R.string.pause_recitation) else stringResource(R.string.play_recitation),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = ext.textPrimary,
                                            )
                                            Text(
                                                text = if (isBn) reciter?.nameBangla ?: "" else reciter?.nameEnglish ?: "",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.textSecondary,
                                            )
                                        }
                                    }

                                    when {
                                        isDownloading -> {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                CircularProgressIndicator(
                                                    progress = { progress },
                                                    modifier = Modifier.size(20.dp),
                                                    strokeWidth = 2.dp,
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(stringResource(R.string.downloading_label), style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        state.isCurrentSurahDownloaded -> {
                                            FilterChip(
                                                selected = true,
                                                onClick = { viewModel.deleteSurahAudio() },
                                                label = { Text(stringResource(R.string.downloaded_badge), style = MaterialTheme.typography.labelSmall) },
                                                leadingIcon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                                trailingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = stringResource(R.string.delete_audio), modifier = Modifier.size(16.dp)) },
                                            )
                                        }
                                        else -> {
                                            TextButton(onClick = { viewModel.downloadSurahAudio() }) {
                                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(stringResource(R.string.download_surah_audio), style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                    }
                                }

                                AnimatedVisibility(visible = playback.activeSurahNumber == surahNum && playback.durationMs > 0L) {
                                    val ratio = (playback.positionMs.toFloat() / playback.durationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                                    NoorAnimatedProgressBar(
                                        progress = ratio,
                                        height = 6.dp,
                                        startColor = ext.accentBlue,
                                        endColor = ext.goldAccent,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (state.isLoading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = ext.goldAccent)
                        }
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .widthIn(max = 680.dp)
                                    .fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                // Bismillah header for Surahs 2..114 except Surah 9
                                if (surah != null && surah.number != 1 && surah.number != 9) {
                                    item(key = "bismillah_header", contentType = "bismillah") {
                                        GlassCard(
                                            cornerRadius = 20.dp,
                                            highlighted = true,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Text(
                                                text = stringResource(R.string.bismillah_arabic),
                                                style = MaterialTheme.typography.headlineSmall.copy(
                                                    fontFamily = QuranArabicFontFamily,
                                                    fontSize = (state.settings.arabicFontSizeSp * 0.9f).sp,
                                                    textDirection = TextDirection.Rtl,
                                                ),
                                                color = ext.goldAccent,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                    }
                                }

                                items(
                                    items = state.ayahs,
                                    key = { it.id },
                                    contentType = { "ayah" },
                                ) { ayah ->
                                    val isBookmarked = state.bookmarkedAyahs.contains(ayah.ayahNumber)
                                    val ayahBadge = DigitFormatter.toArabicDigits(ayah.ayahNumber)
                                    val translationText = if (isBn) ayah.textBangla else ayah.textEnglish

                                    GlassCard(
                                        cornerRadius = 20.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("ayah_card_${ayah.ayahNumber}"),
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            // Header row: Ayah number, Sajda badge, Bookmark/Copy/Share
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    GoldBadge(
                                                        text = DigitFormatter.formatNumber(ayah.ayahNumber, useBnDigits),
                                                    )
                                                    if (ayah.sajda > 0) {
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        GoldBadge(text = stringResource(R.string.sajda_badge))
                                                    }
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    IconButton(onClick = { viewModel.toggleBookmark(ayah) }) {
                                                        Icon(
                                                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                            contentDescription = stringResource(R.string.tab_bookmarks),
                                                            tint = if (isBookmarked) ext.goldAccent else ext.textSecondary,
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            val shareBody = "${ayah.textUthmani}\n\n$translationText\n— ${surahTitle} (${ayah.surahNumber}:${ayah.ayahNumber})"
                                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                            cm.setPrimaryClip(ClipData.newPlainText("Ayah", shareBody))
                                                            scope.launch { snackbarHostState.showSnackbar(copiedMsg) }
                                                        },
                                                    ) {
                                                        Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.copy_ayah), tint = ext.textSecondary)
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            val shareBody = "${ayah.textUthmani}\n\n$translationText\n— ${surahTitle} (${ayah.surahNumber}:${ayah.ayahNumber})"
                                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                                type = "text/plain"
                                                                putExtra(Intent.EXTRA_TEXT, shareBody)
                                                            }
                                                            context.startActivity(Intent.createChooser(intent, null))
                                                        },
                                                    ) {
                                                        Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.share_ayah), tint = ext.textSecondary)
                                                    }
                                                }
                                            }

                                            // Uthmani Arabic Text
                                            Text(
                                                text = "${ayah.textUthmani}  ﴿$ayahBadge﴾",
                                                style = MaterialTheme.typography.headlineSmall.copy(
                                                    fontFamily = QuranArabicFontFamily,
                                                    fontSize = state.settings.arabicFontSizeSp.sp,
                                                    lineHeight = (state.settings.arabicFontSizeSp * 1.75f).sp,
                                                    textDirection = TextDirection.Rtl,
                                                ),
                                                color = ext.textPrimary,
                                                textAlign = TextAlign.End,
                                                modifier = Modifier.fillMaxWidth(),
                                            )

                                            // Translation
                                            if (state.settings.showTranslation) {
                                                Text(
                                                    text = translationText,
                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                        fontSize = state.settings.translationFontSizeSp.sp,
                                                        lineHeight = (state.settings.translationFontSizeSp * 1.55f).sp,
                                                    ),
                                                    color = ext.textSecondary,
                                                )
                                            }

                                            // Optional Short Tafsir (Al-Muyassar)
                                            if (state.settings.showTafsir && ayah.textTafsirArabic.isNotBlank()) {
                                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text(
                                                        text = stringResource(R.string.toggle_tafsir),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = ext.goldAccent,
                                                        fontWeight = FontWeight.SemiBold,
                                                    )
                                                    Text(
                                                        text = ayah.textTafsirArabic,
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontFamily = ArabicUiFontFamily,
                                                            fontSize = 17.sp,
                                                            lineHeight = 28.sp,
                                                            textDirection = TextDirection.Rtl,
                                                        ),
                                                        color = ext.textSecondary,
                                                        textAlign = TextAlign.End,
                                                        modifier = Modifier.fillMaxWidth(),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                item(key = "bottom_pad", contentType = "pad") { Spacer(modifier = Modifier.height(24.dp)) }
                            }
                        }
                    }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}
