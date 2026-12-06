package com.example.presentation.tools

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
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
import com.example.core.designsystem.NoorThemeTokens
import com.example.core.designsystem.SectionHeader
import com.example.domain.model.AppLanguage
import com.example.domain.model.PrayerName
import com.example.presentation.common.prayerLabel
import com.example.util.DigitFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuasScreen(
    onBack: () -> Unit,
    viewModel: DuasViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = NoorThemeTokens.colors
    val isBn = state.settings.language == AppLanguage.BANGLA
    val useBnDigits = state.settings.useBanglaDigits
    val context = LocalContext.current

    val categories = listOf(
        "all" to R.string.dua_cat_all,
        "morning" to R.string.dua_cat_morning,
        "evening" to R.string.dua_cat_evening,
        "after_prayer" to R.string.dua_cat_after_prayer,
        "sleep" to R.string.dua_cat_sleep,
        "daily" to R.string.dua_cat_daily,
        "istighfar" to R.string.dua_cat_istighfar,
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.duas_title)) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("duas_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.close_action))
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(categories, key = { it.first }) { (key, resId) ->
                        FilterChip(
                            selected = state.selectedCategory == key,
                            onClick = { viewModel.selectCategory(key) },
                            label = { Text(stringResource(resId)) },
                        )
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.duas, key = { it.id }) { dua ->
                        val title = if (isBn) dua.titleBangla else dua.titleEnglish
                        val translation = if (isBn) dua.translationBangla else dua.translationEnglish
                        val reference = if (isBn) dua.referenceBangla else dua.referenceEnglish

                        GlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ext.goldAccent,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (dua.repeatCount > 1) {
                                        GoldBadge(
                                            text = stringResource(
                                                R.string.dua_repeat_badge,
                                                DigitFormatter.formatNumber(dua.repeatCount, useBnDigits),
                                            ),
                                        )
                                    }
                                }

                                Text(
                                    text = dua.textArabic,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = ArabicUiFontFamily,
                                        fontSize = 23.sp,
                                        lineHeight = 40.sp,
                                        textDirection = TextDirection.Rtl,
                                    ),
                                    color = ext.textPrimary,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                Text(
                                    text = dua.transliteration,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontStyle = FontStyle.Italic,
                                    color = ext.goldAccent.copy(alpha = 0.85f),
                                )

                                Text(
                                    text = translation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.textPrimary,
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${stringResource(R.string.dua_reference_prefix)} $reference",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.textSecondary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Row {
                                        IconButton(onClick = {
                                            val text = "$title\n\n${dua.textArabic}\n\n$translation\n($reference)"
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("Dua", text))
                                        }) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.copy_ayah), tint = ext.textSecondary)
                                        }
                                        IconButton(onClick = {
                                            val text = "$title\n\n${dua.textArabic}\n\n$translation\n($reference)"
                                            context.startActivity(
                                                Intent.createChooser(
                                                    Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_TEXT, text)
                                                    },
                                                    null,
                                                )
                                            )
                                        }) {
                                            Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.share_ayah), tint = ext.textSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTrackerScreen(
    onBack: () -> Unit,
    viewModel: PrayerTrackerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = NoorThemeTokens.colors
    val useBnDigits = state.settings.useBanglaDigits

    val fivePrayers = listOf(
        PrayerName.FAJR to state.todayLog.fajr,
        PrayerName.DHUHR to state.todayLog.dhuhr,
        PrayerName.ASR to state.todayLog.asr,
        PrayerName.MAGHRIB to state.todayLog.maghrib,
        PrayerName.ISHA to state.todayLog.isha,
    )
    val completedToday = fivePrayers.count { it.second }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.tracker_title)) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("tracker_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.close_action))
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    GlassCard(cornerRadius = 24.dp, highlighted = true, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(stringResource(R.string.tracker_today_progress), style = MaterialTheme.typography.titleMedium, color = ext.textPrimary)
                                GoldBadge(
                                    text = stringResource(
                                        R.string.tracker_completed_of,
                                        DigitFormatter.formatNumber(completedToday, useBnDigits),
                                        DigitFormatter.formatNumber(5, useBnDigits),
                                    ),
                                )
                            }
                            LinearProgressIndicator(
                                progress = { completedToday / 5f },
                                modifier = Modifier.fillMaxWidth(),
                                color = ext.trackerGreen,
                            )
                        }
                    }
                }

                items(fivePrayers.size) { index ->
                    val (prayer, done) = fivePrayers[index]
                    GlassCard(
                        cornerRadius = 20.dp,
                        highlighted = done,
                        onClick = { viewModel.togglePrayer(prayer) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tracker_prayer_${prayer.name}"),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = prayerLabel(prayer),
                                style = MaterialTheme.typography.titleMedium,
                                color = ext.textPrimary,
                                fontWeight = if (done) FontWeight.Bold else FontWeight.Medium,
                            )
                            Icon(
                                imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (done) ext.trackerGreen else ext.textSecondary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    SectionHeader(title = stringResource(R.string.tracker_weekly_overview))
                    Spacer(modifier = Modifier.height(8.dp))
                    GlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            state.weekly.forEach { day ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (day.completedCount == 5) ext.goldContainer else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                        modifier = Modifier.size(38.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = DigitFormatter.formatNumber(day.completedCount, useBnDigits),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (day.completedCount == 5) ext.goldAccent else ext.textPrimary,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                    Text(
                                        text = day.dayLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.textSecondary,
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
