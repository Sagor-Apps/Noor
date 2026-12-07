package com.example.presentation.quran

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.NoorCircularProgressRing
import com.example.core.designsystem.NoorThemeTokens
import com.example.core.designsystem.QuranArabicFontFamily
import com.example.data.local.db.quran.AyahEntity
import com.example.data.local.db.quran.SurahEntity
import com.example.data.local.db.user.MemorizedAyahEntity
import com.example.util.DigitFormatter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun MemorizerStatGrid(
    totalMemorized: Int,
    totalQuranAyahs: Int,
    completedSurahs: Int,
    completedJuz: Int,
    useBnDigits: Boolean,
    modifier: Modifier = Modifier,
) {
    val ext = NoorThemeTokens.colors
    val pctFloat = if (totalQuranAyahs > 0) {
        (totalMemorized.toFloat() / totalQuranAyahs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val pctFormattedRaw = String.format(Locale.ENGLISH, "%.2f", pctFloat * 100f)
    val pctFormatted = DigitFormatter.formatString(pctFormattedRaw, useBnDigits)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Card 1: Hifz Progress
            StatGridCard(
                title = stringResource(R.string.memorizer_hifz_progress),
                value = "$pctFormatted %",
                modifier = Modifier.weight(1f),
                trailing = {
                    DashedHifzProgressIcon(
                        progress = pctFloat,
                        tint = ext.iconLightTint,
                        activeTint = ext.trackerDotGlow,
                        modifier = Modifier.size(44.dp),
                    )
                },
            )

            // Card 2: Surah Hifz
            StatGridCard(
                title = stringResource(R.string.memorizer_surah_hifz),
                value = "${DigitFormatter.formatNumber(completedSurahs, useBnDigits)} / ${DigitFormatter.formatNumber(114, useBnDigits)}",
                modifier = Modifier.weight(1f),
                trailing = {
                    RehalQuranVectorIcon(
                        tint = ext.iconLightTint,
                        modifier = Modifier.size(44.dp),
                    )
                },
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Card 3: Juz Hifz
            StatGridCard(
                title = stringResource(R.string.memorizer_juz_hifz),
                value = "${DigitFormatter.formatNumber(completedJuz, useBnDigits)} / ${DigitFormatter.formatNumber(30, useBnDigits)}",
                modifier = Modifier.weight(1f),
                trailing = {
                    StackedJuzVectorIcon(
                        tint = ext.iconLightTint,
                        modifier = Modifier.size(44.dp),
                    )
                },
            )

            // Card 4: Ayah Hifz
            StatGridCard(
                title = stringResource(R.string.memorizer_ayah_hifz),
                value = "${DigitFormatter.formatNumber(totalMemorized, useBnDigits)} / ${DigitFormatter.formatNumber(totalQuranAyahs, useBnDigits)}",
                modifier = Modifier.weight(1f),
                trailing = {
                    Icon(
                        imageVector = Icons.Rounded.FormatListNumbered,
                        contentDescription = null,
                        tint = ext.iconLightTint,
                        modifier = Modifier.size(40.dp),
                    )
                },
            )
        }
    }
}

@Composable
private fun StatGridCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit,
) {
    val ext = NoorThemeTokens.colors
    GlassCard(
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.textSecondary,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = ext.textPrimary,
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            trailing()
        }
    }
}

@Composable
private fun DashedHifzProgressIcon(
    progress: Float,
    tint: Color,
    activeTint: Color,
    modifier: Modifier = Modifier,
) {
    val animProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
        label = "dashed_hifz_ring",
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokePx = 3.2.dp.toPx()
            val inset = strokePx / 2f + 2.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)
            val segments = 8
            val gap = 13f
            val sweep = (360f / segments) - gap
            val activeSegments = (segments * animProgress).toInt()
            for (i in 0 until segments) {
                val start = -90f + i * (360f / segments)
                drawArc(
                    color = if (i < activeSegments) activeTint else tint.copy(alpha = 0.85f),
                    startAngle = start,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = if (progress > 0f) activeTint else tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun RehalQuranVectorIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val leftPage = Path().apply {
            moveTo(w * 0.50f, h * 0.28f)
            lineTo(w * 0.14f, h * 0.16f)
            lineTo(w * 0.14f, h * 0.56f)
            lineTo(w * 0.50f, h * 0.68f)
            close()
        }
        val rightPage = Path().apply {
            moveTo(w * 0.50f, h * 0.28f)
            lineTo(w * 0.86f, h * 0.16f)
            lineTo(w * 0.86f, h * 0.56f)
            lineTo(w * 0.50f, h * 0.68f)
            close()
        }
        drawPath(leftPage, color = tint, style = stroke)
        drawPath(rightPage, color = tint, style = stroke)
        // Page inner text lines
        drawLine(tint.copy(alpha = 0.65f), Offset(w * 0.24f, h * 0.30f), Offset(w * 0.42f, h * 0.36f), 1.2.dp.toPx(), StrokeCap.Round)
        drawLine(tint.copy(alpha = 0.65f), Offset(w * 0.24f, h * 0.41f), Offset(w * 0.42f, h * 0.47f), 1.2.dp.toPx(), StrokeCap.Round)
        drawLine(tint.copy(alpha = 0.65f), Offset(w * 0.58f, h * 0.36f), Offset(w * 0.76f, h * 0.30f), 1.2.dp.toPx(), StrokeCap.Round)
        drawLine(tint.copy(alpha = 0.65f), Offset(w * 0.58f, h * 0.47f), Offset(w * 0.76f, h * 0.41f), 1.2.dp.toPx(), StrokeCap.Round)
        // Rehal stand
        drawLine(tint, Offset(w * 0.26f, h * 0.63f), Offset(w * 0.70f, h * 0.86f), 1.8.dp.toPx(), StrokeCap.Round)
        drawLine(tint, Offset(w * 0.74f, h * 0.63f), Offset(w * 0.30f, h * 0.86f), 1.8.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
private fun StackedJuzVectorIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.16f, h * 0.16f),
            size = Size(w * 0.68f, h * 0.19f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = stroke,
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.20f, h * 0.40f),
            size = Size(w * 0.60f, h * 0.19f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = stroke,
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.24f, h * 0.64f),
            size = Size(w * 0.52f, h * 0.19f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = stroke,
        )
    }
}

@Composable
fun MemorizerTabBar(
    selectedTab: MemorizerTab,
    onSelectTab: (MemorizerTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = NoorThemeTokens.colors
    val tabs = listOf(
        MemorizerTab.SURAH to stringResource(R.string.memorizer_tab_surah),
        MemorizerTab.JUZ to stringResource(R.string.memorizer_tab_juz),
        MemorizerTab.AYAH to stringResource(R.string.memorizer_tab_ayah),
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ext.tileContainer.copy(alpha = 0.82f),
        border = BorderStroke(0.75.dp, ext.glassBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            tabs.forEach { (tab, label) ->
                val isSelected = selectedTab == tab
                val bg by animateColorAsState(
                    targetValue = if (isSelected) ext.bgGradientTop.copy(alpha = 0.7f) else Color.Transparent,
                    animationSpec = tween(200),
                    label = "mem_tab_bg_${tab.name}",
                )
                val border by animateColorAsState(
                    targetValue = if (isSelected) ext.textSecondary.copy(alpha = 0.7f) else Color.Transparent,
                    animationSpec = tween(200),
                    label = "mem_tab_border_${tab.name}",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 42.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(bg)
                        .border(1.dp, border, RoundedCornerShape(11.dp))
                        .clickable { onSelectTab(tab) }
                        .testTag("memorizer_tab_${tab.name}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isSelected) ext.textPrimary else ext.textSecondary,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun SurahHifzCard(
    item: SurahHifzSummary,
    isBn: Boolean,
    useBnDigits: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = NoorThemeTokens.colors
    val surah = item.surah
    val pct = (item.progress * 100f).toInt().coerceIn(0, 100)
    val numText = DigitFormatter.formatNumber(surah.number, useBnDigits)
    val titleText = if (isBn) {
        "$numText. ${surah.nameBangla} | ${surah.nameArabic}"
    } else {
        "$numText. ${surah.nameTranslit} | ${surah.nameEnglish}"
    }
    val ratioText = stringResource(
        R.string.memorizer_ayah_memorized_ratio,
        DigitFormatter.formatNumber(item.memorizedCount, useBnDigits),
        DigitFormatter.formatNumber(surah.ayahCount, useBnDigits),
    )
    val lastOpenedFormatted = formatLastOpenedDate(
        timestampMillis = item.lastOpenedMillis,
        isBn = isBn,
        useBnDigits = useBnDigits,
        neverLabel = stringResource(R.string.memorizer_never),
        todayLabel = stringResource(R.string.memorizer_today),
    )

    GlassCard(
        cornerRadius = 20.dp,
        highlighted = item.isCompleted,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("memorizer_surah_${surah.number}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            NoorCircularProgressRing(
                progress = item.progress,
                size = 58.dp,
                strokeWidth = 5.5.dp,
                startColor = ext.trackerGreen,
                endColor = ext.trackerDotGlow,
                trackColor = ext.dividerColor.copy(alpha = 0.72f),
            ) {
                Text(
                    text = "${DigitFormatter.formatNumber(pct, useBnDigits)}%",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = if (item.isCompleted) ext.trackerDotGlow else ext.textPrimary,
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.textPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = ratioText,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textSecondary,
                )
                Text(
                    text = "${stringResource(R.string.memorizer_last_opened)}: $lastOpenedFormatted",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textSecondary.copy(alpha = 0.85f),
                )
            }
        }
    }
}

@Composable
fun JuzHifzCard(
    item: JuzHifzSummary,
    isBn: Boolean,
    useBnDigits: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = NoorThemeTokens.colors
    val pct = (item.progress * 100f).toInt().coerceIn(0, 100)
    val startSurahName = if (isBn) item.startSurahNameBn else item.startSurahNameEn
    val juzTitle = "${stringResource(R.string.juz_short)} ${DigitFormatter.formatNumber(item.juzNumber, useBnDigits)}"
    val fullTitle = if (startSurahName.isNotBlank()) "$juzTitle | $startSurahName" else juzTitle

    GlassCard(
        cornerRadius = 20.dp,
        highlighted = item.isCompleted,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("memorizer_juz_${item.juzNumber}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            NoorCircularProgressRing(
                progress = item.progress,
                size = 58.dp,
                strokeWidth = 5.5.dp,
                startColor = ext.accentBlue,
                endColor = ext.trackerGreen,
                trackColor = ext.dividerColor.copy(alpha = 0.72f),
            ) {
                Text(
                    text = "${DigitFormatter.formatNumber(pct, useBnDigits)}%",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = if (item.isCompleted) ext.trackerDotGlow else ext.textPrimary,
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = fullTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.textPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        R.string.memorizer_ayah_memorized_ratio,
                        DigitFormatter.formatNumber(item.memorizedCount, useBnDigits),
                        DigitFormatter.formatNumber(item.totalAyahs, useBnDigits),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textSecondary,
                )
            }
        }
    }
}

@Composable
fun AyahHifzCard(
    ayah: AyahEntity,
    surah: SurahEntity?,
    memStatus: MemorizedAyahEntity?,
    isBn: Boolean,
    useBnDigits: Boolean,
    onToggleMemorized: () -> Unit,
    onOpenInStudio: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = NoorThemeTokens.colors
    val view = LocalView.current
    val isMemorized = memStatus?.status == 2
    val surahLabel = if (isBn) surah?.nameBangla.orEmpty() else surah?.nameTranslit.orEmpty()
    val refBadge = "$surahLabel ${DigitFormatter.formatNumber(ayah.surahNumber, useBnDigits)}:${DigitFormatter.formatNumber(ayah.ayahNumber, useBnDigits)}"

    GlassCard(
        cornerRadius = 20.dp,
        highlighted = isMemorized,
        contentPadding = PaddingValues(16.dp),
        onClick = onOpenInStudio,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = ext.goldContainer,
                ) {
                    Text(
                        text = refBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.onGoldContainer,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                            onToggleMemorized()
                        },
                    ) {
                        Icon(
                            imageVector = if (isMemorized) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = stringResource(R.string.memorizer_mark_memorized),
                            tint = if (isMemorized) ext.trackerDotGlow else ext.textSecondary,
                        )
                    }
                    IconButton(onClick = onOpenInStudio) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.memorizer_open_studio),
                            tint = ext.accentBlue,
                        )
                    }
                }
            }

            Text(
                text = ayah.textUthmani,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = QuranArabicFontFamily,
                    fontSize = 22.sp,
                    lineHeight = 36.sp,
                    textDirection = TextDirection.Rtl,
                ),
                color = ext.textPrimary,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = if (isBn) ayah.textBangla else ayah.textEnglish,
                style = MaterialTheme.typography.bodySmall,
                color = ext.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun formatLastOpenedDate(
    timestampMillis: Long?,
    isBn: Boolean,
    useBnDigits: Boolean,
    neverLabel: String,
    todayLabel: String,
): String {
    if (timestampMillis == null || timestampMillis <= 0L) return neverLabel
    val todayCal = Calendar.getInstance()
    val openedCal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
    if (todayCal.get(Calendar.YEAR) == openedCal.get(Calendar.YEAR) &&
        todayCal.get(Calendar.DAY_OF_YEAR) == openedCal.get(Calendar.DAY_OF_YEAR)
    ) {
        return todayLabel
    }
    val locale = if (isBn) Locale.forLanguageTag("bn-BD") else Locale.ENGLISH
    val formatted = SimpleDateFormat("dd MMM yyyy", locale).format(Date(timestampMillis))
    return DigitFormatter.formatString(formatted, useBnDigits)
}
