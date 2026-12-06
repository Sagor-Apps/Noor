package com.example.presentation.tools

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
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
import com.example.util.DigitFormatter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TasbihScreen(
    onBack: () -> Unit,
    viewModel: TasbihViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = NoorThemeTokens.colors
    val useBnDigits = state.settings.useBanglaDigits
    val view = LocalView.current

    val presets = listOf(
        stringResource(R.string.dhikr_subhanallah) to 33,
        stringResource(R.string.dhikr_alhamdulillah) to 33,
        stringResource(R.string.dhikr_allahuakbar) to 33,
        stringResource(R.string.dhikr_astaghfirullah) to 100,
        stringResource(R.string.dhikr_lailaha) to 100,
    )
    val currentLabel = presets.getOrNull(state.selectedPresetIndex)?.first ?: presets.first().first

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.tasbih_title), color = ext.textPrimary) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("tasbih_back_button")) {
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
                    .widthIn(max = 620.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        presets.forEachIndexed { idx, (label, defTarget) ->
                            FilterChip(
                                selected = state.selectedPresetIndex == idx,
                                onClick = { viewModel.selectPreset(idx, defTarget) },
                                label = { Text(label) },
                            )
                        }
                    }
                }

                // Target selector chips
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(stringResource(R.string.tasbih_target), style = MaterialTheme.typography.titleSmall, color = ext.textSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(33, 99, 100, 1000).forEach { t ->
                                FilterChip(
                                    selected = state.target == t,
                                    onClick = { viewModel.setTarget(t) },
                                    label = { Text(DigitFormatter.formatNumber(t, useBnDigits)) },
                                )
                            }
                        }
                    }
                }

                // Giant Tactile Tap Ring
                item {
                    val rawProgress = (state.count.toFloat() / state.target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                    val animatedProgress by animateFloatAsState(
                        targetValue = rawProgress,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                        label = "tasbih_ring_progress",
                    )
                    val ringBrush = remember(ext) {
                        Brush.sweepGradient(
                            colors = listOf(ext.accentBlue, ext.trackerGreen, ext.accentBlue),
                        )
                    }
                    GlassCard(
                        cornerRadius = 32.dp,
                        highlighted = true,
                        onClick = {
                            val reached = viewModel.increment()
                            view.performHapticFeedback(
                                if (reached) HapticFeedbackConstants.LONG_PRESS else HapticFeedbackConstants.KEYBOARD_TAP
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .testTag("tasbih_tap_area"),
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.size(204.dp)) {
                                drawArc(
                                    color = ext.dividerColor.copy(alpha = 0.65f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round),
                                )
                                if (animatedProgress > 0.002f) {
                                    drawArc(
                                        brush = ringBrush,
                                        startAngle = -90f,
                                        sweepAngle = 360f * animatedProgress,
                                        useCenter = false,
                                        style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round),
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = currentLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ext.goldAccent,
                                )
                                AnimatedContent(
                                    targetState = state.count,
                                    transitionSpec = {
                                        (fadeIn() + scaleIn(initialScale = 0.9f)).togetherWith(fadeOut())
                                    },
                                    label = "tasbih_count_anim",
                                ) { countVal ->
                                    Text(
                                        text = DigitFormatter.formatNumber(countVal, useBnDigits),
                                        style = MaterialTheme.typography.displaySmall,
                                        color = ext.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Text(
                                    text = "/ ${DigitFormatter.formatNumber(state.target, useBnDigits)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.textSecondary,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = stringResource(R.string.tasbih_tap_hint),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.textSecondary,
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { viewModel.saveAndReset(currentLabel) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tasbih_reset_button"),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.padding(4.dp))
                        Text(stringResource(R.string.tasbih_reset))
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionHeader(
                            title = stringResource(R.string.tasbih_history_title),
                            modifier = Modifier.weight(1f),
                        )
                        if (state.history.isNotEmpty()) {
                            IconButton(onClick = { viewModel.clearHistory() }) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = ext.textSecondary,
                                )
                            }
                        }
                    }
                }

                if (state.history.isEmpty()) {
                    item {
                        GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = stringResource(R.string.tasbih_no_history),
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.textSecondary,
                            )
                        }
                    }
                } else {
                    items(state.history, key = { it.id }) { rec ->
                        GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(rec.dhikrLabel, style = MaterialTheme.typography.titleSmall, color = ext.textPrimary)
                                GoldBadge(
                                    text = "${DigitFormatter.formatNumber(rec.count, useBnDigits)} / ${DigitFormatter.formatNumber(rec.target, useBnDigits)}",
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
